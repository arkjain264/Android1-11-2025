package com.example.byosync_merchant

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.byosync_merchant.common.utils.CertificatePinRotationManager
import com.example.byosync_merchant.common.utils.CertificatePinningConfig
import com.example.byosync_merchant.common.utils.CertificatePinningErrorHandler
import okhttp3.CertificatePinner
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.TlsVersion
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLPeerUnverifiedException
import kotlinx.coroutines.runBlocking

/**
 * Instrumented test for certificate rotation with zero downtime validation.
 * 
 * This test verifies that:
 * 1. Both old and new certificates work during rotation (Phase 1-2)
 * 2. Certificate validation works correctly for both certificates
 * 3. Pinning failover works correctly (old rejected, new accepted)
 * 4. Zero downtime during certificate transition
 * 5. Invalid certificates are properly rejected
 * 
 * Test Scenarios:
 * - Scenario 1: Both certificates active (old + new pins)
 * - Scenario 2: Old certificate only (during Phase 1)
 * - Scenario 3: New certificate only (after Phase 2)
 * - Scenario 4: Invalid certificate rejected
 * - Scenario 5: Failover (old rejected, new accepted after Phase 4)
 * - Scenario 6: Zero downtime transition
 */
@RunWith(AndroidJUnit4::class)
class CertificateRotationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var oldCertificate: HeldCertificate
    private lateinit var newCertificate: HeldCertificate
    private lateinit var invalidCertificate: HeldCertificate
    private lateinit var oldHandshakeCertificates: HandshakeCertificates
    private lateinit var newHandshakeCertificates: HandshakeCertificates
    private lateinit var invalidHandshakeCertificates: HandshakeCertificates
    private val testHost = "localhost"
    private val testPath = "/api/test"
    private val testResponse = "{\"status\":\"success\",\"message\":\"Certificate validated\"}"
    private val appContext: Context = InstrumentationRegistry.getInstrumentation().targetContext

    /**
     * Setup test environment with three certificates:
     * - Old certificate (for rotation testing)
     * - New certificate (for rotation testing)
     * - Invalid certificate (for rejection testing)
     */
    @Before
    fun setup() {
        // Create old certificate
        oldCertificate = HeldCertificate.Builder()
            .commonName("old.byosync.com")
            .addSubjectAlternativeName(testHost)
            .duration(365, TimeUnit.DAYS)
            .build()
        
        // Create new certificate (different key pair)
        newCertificate = HeldCertificate.Builder()
            .commonName("new.byosync.com")
            .addSubjectAlternativeName(testHost)
            .duration(365, TimeUnit.DAYS)
            .build()
        
        // Create invalid certificate (third-party, not in pin set)
        invalidCertificate = HeldCertificate.Builder()
            .commonName("invalid.example.com")
            .addSubjectAlternativeName(testHost)
            .duration(365, TimeUnit.DAYS)
            .build()
        
        // Setup handshake certificates for each
        oldHandshakeCertificates = HandshakeCertificates.Builder()
            .heldCertificate(oldCertificate)
            .build()
        
        newHandshakeCertificates = HandshakeCertificates.Builder()
            .heldCertificate(newCertificate)
            .build()
        
        invalidHandshakeCertificates = HandshakeCertificates.Builder()
            .heldCertificate(invalidCertificate)
            .build()
        
        // Initialize MockWebServer
        mockWebServer = MockWebServer()
    }

    @After
    fun teardown() {
        mockWebServer.shutdown()
        // Clear rotation manager state
        CertificatePinRotationManager.initialize(null)
    }

    /**
     * Helper function to get SPKI hash from certificate
     */
    private fun X509Certificate.getSpkiHash(): String {
        val publicKey = this.publicKey
        val keyInfo = publicKey.encoded
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        digest.update(keyInfo)
        val hash = digest.digest()
        return android.util.Base64.encodeToString(hash, android.util.Base64.NO_WRAP)
    }

    /**
     * Helper function to create OkHttpClient with specific pin configuration
     */
    private fun createOkHttpClient(vararg pinHashes: String): OkHttpClient {
        val builder = CertificatePinner.Builder()
        pinHashes.forEach { hash ->
            builder.add(testHost, "sha256/$hash")
        }
        val pinner = builder.build()
        
        // TLS 1.3 enforcement
        val tls13ConnectionSpec = ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS)
            .tlsVersions(TlsVersion.TLS_1_3)
            .build()
        
        return OkHttpClient.Builder()
            .certificatePinner(pinner)
            .connectionSpecs(listOf(tls13ConnectionSpec))
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Test Scenario 1: Both Certificates Active (Phase 1-2)
     * 
     * During rotation, both old and new pins should be active.
     * App should accept both certificates.
     */
    @Test
    fun testBothCertificatesActive_DuringRotation() = runBlocking {
        val oldHash = oldCertificate.certificate.getSpkiHash()
        val newHash = newCertificate.certificate.getSpkiHash()
        
        // Configure client with both pins (rotation scenario)
        val client = createOkHttpClient(oldHash, newHash)
        
        // Test with old certificate
        mockWebServer.useHttps(oldHandshakeCertificates.sslSocketFactory(), false)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setBody(testResponse))
        
        mockWebServer.start()
        val url = mockWebServer.url(testPath)
        
        val request = Request.Builder()
            .url(url)
            .build()
        
        // Old certificate should work
        val response1 = try {
            client.newCall(request).execute()
        } catch (e: SSLPeerUnverifiedException) {
            fail("Old certificate should be accepted when both pins are active. Error: ${e.message}")
            return@runBlocking
        }
        
        assertEquals(200, response1.code)
        assertEquals(testResponse, response1.body?.string())
        response1.close()
        
        // Restart server with new certificate
        mockWebServer.shutdown()
        mockWebServer = MockWebServer()
        mockWebServer.useHttps(newHandshakeCertificates.sslSocketFactory(), false)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setBody(testResponse))
        mockWebServer.start()
        val url2 = mockWebServer.url(testPath)
        
        val request2 = Request.Builder()
            .url(url2)
            .build()
        
        // New certificate should also work
        val response2 = try {
            client.newCall(request2).execute()
        } catch (e: SSLPeerUnverifiedException) {
            fail("New certificate should be accepted when both pins are active. Error: ${e.message}")
            return@runBlocking
        }
        
        assertEquals(200, response2.code)
        assertEquals(testResponse, response2.body?.string())
        response2.close()
        
        // ✅ Test passed: Both certificates work during rotation
    }

    /**
     * Test Scenario 2: Old Certificate Only (Phase 1)
     * 
     * Before new certificate is deployed, old certificate should work.
     */
    @Test
    fun testOldCertificateOnly_Phase1() = runBlocking {
        val oldHash = oldCertificate.certificate.getSpkiHash()
        val newHash = newCertificate.certificate.getSpkiHash()
        
        // Configure client with both pins (but server serves only old)
        val client = createOkHttpClient(oldHash, newHash)
        
        mockWebServer.useHttps(oldHandshakeCertificates.sslSocketFactory(), false)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setBody(testResponse))
        
        mockWebServer.start()
        val url = mockWebServer.url(testPath)
        
        val request = Request.Builder()
            .url(url)
            .build()
        
        // Old certificate should work
        val response = try {
            client.newCall(request).execute()
        } catch (e: SSLPeerUnverifiedException) {
            fail("Old certificate should work during Phase 1. Error: ${e.message}")
            return@runBlocking
        }
        
        assertEquals(200, response.code)
        assertEquals(testResponse, response.body?.string())
        response.close()
        
        // ✅ Test passed: Old certificate works during Phase 1
    }

    /**
     * Test Scenario 3: New Certificate Only (After Phase 2)
     * 
     * After new certificate is deployed, it should work.
     */
    @Test
    fun testNewCertificateOnly_AfterPhase2() = runBlocking {
        val oldHash = oldCertificate.certificate.getSpkiHash()
        val newHash = newCertificate.certificate.getSpkiHash()
        
        // Configure client with both pins (but server serves only new)
        val client = createOkHttpClient(oldHash, newHash)
        
        mockWebServer.useHttps(newHandshakeCertificates.sslSocketFactory(), false)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setBody(testResponse))
        
        mockWebServer.start()
        val url = mockWebServer.url(testPath)
        
        val request = Request.Builder()
            .url(url)
            .build()
        
        // New certificate should work
        val response = try {
            client.newCall(request).execute()
        } catch (e: SSLPeerUnverifiedException) {
            fail("New certificate should work after Phase 2. Error: ${e.message}")
            return@runBlocking
        }
        
        assertEquals(200, response.code)
        assertEquals(testResponse, response.body?.string())
        response.close()
        
        // ✅ Test passed: New certificate works after Phase 2
    }

    /**
     * Test Scenario 4: Invalid Certificate Rejected
     * 
     * A certificate not in the pin set should be rejected.
     */
    @Test
    fun testInvalidCertificateRejected() = runBlocking {
        val oldHash = oldCertificate.certificate.getSpkiHash()
        val newHash = newCertificate.certificate.getSpkiHash()
        val invalidHash = invalidCertificate.certificate.getSpkiHash()
        
        // Ensure invalid hash is different
        assertNotEquals(oldHash, invalidHash)
        assertNotEquals(newHash, invalidHash)
        
        // Configure client with old and new pins (but NOT invalid)
        val client = createOkHttpClient(oldHash, newHash)
        
        mockWebServer.useHttps(invalidHandshakeCertificates.sslSocketFactory(), false)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setBody(testResponse))
        
        mockWebServer.start()
        val url = mockWebServer.url(testPath)
        
        val request = Request.Builder()
            .url(url)
            .build()
        
        // Invalid certificate should be rejected
        try {
            val response = client.newCall(request).execute()
            response.close()
            fail("Invalid certificate should be rejected. Expected SSLPeerUnverifiedException")
        } catch (e: SSLPeerUnverifiedException) {
            // ✅ Expected: Invalid certificate rejected
            assertTrue("Certificate pinning failure detected", 
                CertificatePinningErrorHandler.isCertificatePinningFailure(e))
        }
    }

    /**
     * Test Scenario 5: Failover to New Certificate (After Phase 4)
     * 
     * After old pin is removed, old certificate should fail, new should work.
     */
    @Test
    fun testFailover_OldRejectedNewAccepted() = runBlocking {
        val oldHash = oldCertificate.certificate.getSpkiHash()
        val newHash = newCertificate.certificate.getSpkiHash()
        
        // Configure client with ONLY new pin (Phase 4 complete)
        val client = createOkHttpClient(newHash)
        
        // Test 1: Old certificate should be rejected
        mockWebServer.useHttps(oldHandshakeCertificates.sslSocketFactory(), false)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setBody(testResponse))
        
        mockWebServer.start()
        val url1 = mockWebServer.url(testPath)
        
        val request1 = Request.Builder()
            .url(url1)
            .build()
        
        try {
            val response1 = client.newCall(request1).execute()
            response1.close()
            fail("Old certificate should be rejected after Phase 4. Expected SSLPeerUnverifiedException")
        } catch (e: SSLPeerUnverifiedException) {
            // ✅ Expected: Old certificate rejected
            assertTrue("Certificate pinning failure detected", 
                CertificatePinningErrorHandler.isCertificatePinningFailure(e))
        }
        
        // Test 2: New certificate should work
        mockWebServer.shutdown()
        mockWebServer = MockWebServer()
        mockWebServer.useHttps(newHandshakeCertificates.sslSocketFactory(), false)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setBody(testResponse))
        
        mockWebServer.start()
        val url2 = mockWebServer.url(testPath)
        
        val request2 = Request.Builder()
            .url(url2)
            .build()
        
        val response2 = try {
            client.newCall(request2).execute()
        } catch (e: SSLPeerUnverifiedException) {
            fail("New certificate should work after Phase 4. Error: ${e.message}")
            return@runBlocking
        }
        
        assertEquals(200, response2.code)
        assertEquals(testResponse, response2.body?.string())
        response2.close()
        
        // ✅ Test passed: Failover works correctly
    }

    /**
     * Test Scenario 6: Zero Downtime Transition
     * 
     * During rotation, switching from old to new certificate should be seamless.
     */
    @Test
    fun testZeroDowntimeTransition() = runBlocking {
        val oldHash = oldCertificate.certificate.getSpkiHash()
        val newHash = newCertificate.certificate.getSpkiHash()
        
        // Configure client with both pins (rotation scenario)
        val client = createOkHttpClient(oldHash, newHash)
        
        // Step 1: Connect with old certificate
        mockWebServer.useHttps(oldHandshakeCertificates.sslSocketFactory(), false)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setBody("{\"status\":\"old_cert\"}"))
        
        mockWebServer.start()
        var url = mockWebServer.url(testPath)
        
        var request = Request.Builder()
            .url(url)
            .build()
        
        val response1 = try {
            client.newCall(request).execute()
        } catch (e: SSLPeerUnverifiedException) {
            fail("Old certificate should work during transition. Error: ${e.message}")
            return@runBlocking
        }
        
        assertEquals(200, response1.code)
        response1.close()
        
        // Step 2: Switch to new certificate (simulating server certificate rotation)
        mockWebServer.shutdown()
        mockWebServer = MockWebServer()
        mockWebServer.useHttps(newHandshakeCertificates.sslSocketFactory(), false)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setBody("{\"status\":\"new_cert\"}"))
        
        mockWebServer.start()
        url = mockWebServer.url(testPath)
        
        request = Request.Builder()
            .url(url)
            .build()
        
        val response2 = try {
            client.newCall(request).execute()
        } catch (e: SSLPeerUnverifiedException) {
            fail("New certificate should work during transition. Error: ${e.message}")
            return@runBlocking
        }
        
        assertEquals(200, response2.code)
        assertEquals("{\"status\":\"new_cert\"}", response2.body?.string())
        response2.close()
        
        // ✅ Test passed: Zero downtime transition successful
    }

    /**
     * Test: Certificate validation works correctly
     * 
     * Verifies that certificate validation (not just pinning) works correctly.
     */
    @Test
    fun testCertificateValidation() = runBlocking {
        val oldHash = oldCertificate.certificate.getSpkiHash()
        val newHash = newCertificate.certificate.getSpkiHash()
        
        // Configure client with both pins
        val client = createOkHttpClient(oldHash, newHash)
        
        // Test with new certificate
        mockWebServer.useHttps(newHandshakeCertificates.sslSocketFactory(), false)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setBody(testResponse))
        
        mockWebServer.start()
        val url = mockWebServer.url(testPath)
        
        val request = Request.Builder()
            .url(url)
            .build()
        
        val response = try {
            client.newCall(request).execute()
        } catch (e: Exception) {
            fail("Certificate validation should pass. Error: ${e.message}")
            return@runBlocking
        }
        
        assertEquals(200, response.code)
        
        // Verify certificate chain is valid
        val handshake = response.handshake
        assertNotNull("Handshake should not be null", handshake)
        assertNotNull("Peer certificates should not be null", handshake?.peerCertificates())
        
        response.close()
        
        // ✅ Test passed: Certificate validation works correctly
    }
}


