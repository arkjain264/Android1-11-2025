package com.example.byosync_merchant

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.byosync_merchant.common.utils.CertificatePinningErrorHandler
import okhttp3.CertificatePinner
import okhttp3.OkHttpClient
import okhttp3.Request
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
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLPeerUnverifiedException

/**
 * Instrumented test to simulate certificate pinning failure.
 * 
 * This test verifies that:
 * 1. The app properly rejects connections when certificate pinning fails
 * 2. The app logs errors indicating pinning failure
 * 3. The error handling provides appropriate user-friendly messages
 * 
 * Test Scenario:
 * - Creates a MockWebServer with a self-signed certificate
 * - Configures OkHttpClient with certificate pinning to a DIFFERENT hash (invalid certificate)
 * - Attempts to connect and verifies the connection is rejected
 * - Verifies that SSLPeerUnverifiedException is thrown
 * - Verifies that error detection logic identifies the pinning failure
 */
@RunWith(AndroidJUnit4::class)
class CertificatePinningFailureTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var heldCertificate: HeldCertificate
    private lateinit var serverCertificates: HandshakeCertificates
    private val testHost = "localhost"

    /**
     * Setup test environment:
     * - Creates MockWebServer
     * - Generates a self-signed certificate for the server
     * - Configures the server to use HTTPS with the certificate
     */
    @Before
    fun setup() {
        // Create MockWebServer
        mockWebServer = MockWebServer()
        
        // Generate a self-signed certificate for the test server
        // This certificate will NOT match the pinned hash
        heldCertificate = HeldCertificate.Builder()
            .commonName(testHost)
            .build()
        
        // Configure server certificates
        serverCertificates = HandshakeCertificates.Builder()
            .heldCertificate(heldCertificate)
            .build()
        
        // Configure MockWebServer to use HTTPS
        mockWebServer.useHttps(serverCertificates.sslSocketFactory(), false)
        
        // Start the server
        mockWebServer.start()
        
        // Configure a mock response
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setBody("{\"status\":\"ok\"}"))
    }

    /**
     * Cleanup after test:
     * - Shutdown MockWebServer
     */
    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    /**
     * Test: Simulates certificate pinning failure by using an invalid certificate
     * 
     * Steps:
     * 1. Create OkHttpClient with certificate pinning to a hash that doesn't match the server's certificate
     * 2. Attempt to connect to the server
     * 3. Verify that SSLPeerUnverifiedException is thrown (pinning failure)
     * 4. Verify that the error handler correctly identifies this as a pinning failure
     * 5. Verify that the error message is user-friendly
     */
    @Test
    fun testCertificatePinningFailure_InvalidCertificate() {
        // Get the actual SPKI hash of the server's certificate
        val serverSpkiHash = heldCertificate.certificate().getSpkiHash()
        
        // Create an INVALID pin (different hash that won't match)
        // This simulates the scenario where the server presents a certificate not in the pin set
        val invalidSpkiHash = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=" // Invalid hash
        
        // Configure OkHttpClient with certificate pinning to the INVALID hash
        val certificatePinner = CertificatePinner.Builder()
            .add(testHost, "sha256/$invalidSpkiHash")
            .build()
        
        val client = OkHttpClient.Builder()
            .certificatePinner(certificatePinner)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
        
        // Get the server URL
        val serverUrl = mockWebServer.url("/test")
        val request = Request.Builder()
            .url(serverUrl)
            .build()
        
        // Attempt to connect - this should fail with certificate pinning error
        var exceptionThrown: Exception? = null
        var isPinningFailure = false
        var userFriendlyMessage: String? = null
        
        try {
            client.newCall(request).execute()
            fail("Expected SSLPeerUnverifiedException but connection succeeded")
        } catch (e: SSLPeerUnverifiedException) {
            // ✅ Expected: Certificate pinning should reject the connection
            exceptionThrown = e
            isPinningFailure = CertificatePinningErrorHandler.isCertificatePinningFailure(e)
            userFriendlyMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(
                e,
                "CertificatePinningFailureTest"
            )
        } catch (e: IOException) {
            // Also check IOException (pinning failures can be wrapped)
            exceptionThrown = e
            isPinningFailure = CertificatePinningErrorHandler.isCertificatePinningFailure(e)
            if (isPinningFailure) {
                userFriendlyMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(
                    e,
                    "CertificatePinningFailureTest"
                )
            }
        } catch (e: Exception) {
            fail("Unexpected exception type: ${e.javaClass.name} - ${e.message}")
        }
        
        // ✅ Verify that an exception was thrown
        assertNotNull("Exception should be thrown for invalid certificate", exceptionThrown)
        
        // ✅ Verify that it's specifically a certificate pinning failure
        assertTrue(
            "Exception should be identified as certificate pinning failure",
            isPinningFailure
        )
        
        // ✅ Verify that SSLPeerUnverifiedException is thrown (or IOException wrapping it)
        assertTrue(
            "Exception should be SSLPeerUnverifiedException or IOException",
            exceptionThrown is SSLPeerUnverifiedException || 
            (exceptionThrown is IOException && isPinningFailure)
        )
        
        // ✅ Verify that the error handler provides a user-friendly message
        assertNotNull("User-friendly error message should be provided", userFriendlyMessage)
        assertEquals(
            "Error message should match expected user message",
            CertificatePinningErrorHandler.USER_ERROR_MESSAGE,
            userFriendlyMessage
        )
        
        // ✅ Verify that the exception message contains pinning-related keywords
        val exceptionMessage = exceptionThrown.message ?: ""
        assertTrue(
            "Exception message should indicate certificate pinning failure",
            exceptionMessage.contains("Certificate", ignoreCase = true) ||
            exceptionMessage.contains("pinning", ignoreCase = true) ||
            exceptionMessage.contains("PINNING", ignoreCase = true) ||
            exceptionMessage.contains("verify", ignoreCase = true)
        )
    }

    /**
     * Test: Verifies that valid certificate (matching pinned hash) allows connection
     * 
     * This is a positive test to ensure pinning works correctly when the certificate matches
     */
    @Test
    fun testCertificatePinningSuccess_ValidCertificate() {
        // Get the actual SPKI hash of the server's certificate
        val serverSpkiHash = heldCertificate.certificate().getSpkiHash()
        
        // Configure OkHttpClient with certificate pinning to the CORRECT hash
        val certificatePinner = CertificatePinner.Builder()
            .add(testHost, "sha256/$serverSpkiHash")
            .build()
        
        val client = OkHttpClient.Builder()
            .certificatePinner(certificatePinner)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
        
        // Get the server URL
        val serverUrl = mockWebServer.url("/test")
        val request = Request.Builder()
            .url(serverUrl)
            .build()
        
        // Attempt to connect - this should succeed because the certificate matches
        val response = client.newCall(request).execute()
        
        // ✅ Verify that connection succeeds with valid certificate
        assertTrue("Connection should succeed with valid certificate", response.isSuccessful)
        assertEquals("Response code should be 200", 200, response.code)
    }

    /**
     * Test: Verifies error detection for various pinning-related exceptions
     */
    @Test
    fun testCertificatePinningErrorDetection() {
        // Test SSLPeerUnverifiedException (primary pinning failure exception)
        val sslException = SSLPeerUnverifiedException("Certificate pinning verification failed")
        assertTrue(
            "SSLPeerUnverifiedException should be detected as pinning failure",
            CertificatePinningErrorHandler.isCertificatePinningFailure(sslException)
        )
        
        // Test IOException with pinning-related message
        val ioExceptionWithPinning = IOException("CertificatePinner verification failed")
        assertTrue(
            "IOException with pinning message should be detected",
            CertificatePinningErrorHandler.isCertificatePinningFailure(ioExceptionWithPinning)
        )
        
        // Test generic IOException (should not be detected as pinning failure)
        val genericIoException = IOException("Connection timeout")
        assertFalse(
            "Generic IOException should not be detected as pinning failure",
            CertificatePinningErrorHandler.isCertificatePinningFailure(genericIoException)
        )
    }
}

/**
 * Extension function to get SPKI hash from X.509 certificate
 * 
 * Calculates SHA-256 hash of DER-encoded SubjectPublicKeyInfo (SPKI)
 * This matches the format used by OkHttp CertificatePinner.
 * 
 * In production, use the generate_spki_hash.py script to generate hashes.
 */
private fun java.security.cert.X509Certificate.getSpkiHash(): String {
    try {
        // Get the public key's encoded form (DER-encoded SubjectPublicKeyInfo)
        // The publicKey.encoded already contains the DER-encoded SPKI structure
        val spkiBytes = this.publicKey.encoded
        
        // Calculate SHA-256 hash of SPKI bytes
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(spkiBytes)
        
        // Base64 encode (Android format, no wrapping)
        return android.util.Base64.encodeToString(hash, android.util.Base64.NO_WRAP)
    } catch (e: Exception) {
        throw RuntimeException("Failed to calculate SPKI hash: ${e.message}", e)
    }
}

