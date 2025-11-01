package com.example.byosync_merchant.common.utils

import com.example.byosync_merchant.common.logging.AppLogger
import okhttp3.Interceptor
import okhttp3.Response
import javax.net.ssl.SSLPeerUnverifiedException
import java.io.IOException

/**
 * Certificate Pinning Interceptor for ByoSync Payment App
 * 
 * Handles certificate pinning failures gracefully by:
 * - Detecting CertificatePinner/SSLPeerUnverifiedException
 * - Providing clear error messages
 * - Logging security violations
 * - Ensuring exceptions are properly handled by repositories
 * 
 * Note: OkHttp's CertificatePinner throws SSLPeerUnverifiedException when
 * certificate pinning fails, which extends IOException.
 */
class CertificatePinningInterceptor : Interceptor {
    
    private val tag = "CertPinningInterceptor"
    
    override fun intercept(chain: Interceptor.Chain): Response {
        return try {
            chain.proceed(chain.request())
        } catch (e: SSLPeerUnverifiedException) {
            // This is the exception thrown by OkHttp CertificatePinner when pinning fails
            handleCertificatePinningFailure(e)
            throw e
        } catch (e: IOException) {
            // Check if this is a certificate pinning related failure
            val message = e.message ?: ""
            if (isCertificatePinningFailure(e, message)) {
                handleCertificatePinningFailure(e)
            }
            throw e
        }
    }
    
    /**
     * Determines if the exception is due to certificate pinning failure
     */
    private fun isCertificatePinningFailure(e: IOException, message: String): Boolean {
        // OkHttp CertificatePinner throws SSLPeerUnverifiedException
        // Also check for common error messages
        return e is SSLPeerUnverifiedException ||
               message.contains("Certificate pinning", ignoreCase = true) ||
               message.contains("CertificatePinner", ignoreCase = true) ||
               message.contains("PINNING", ignoreCase = true) ||
               message.contains("pinned", ignoreCase = true) ||
               message.contains("certificate", ignoreCase = true) && 
               (message.contains("match", ignoreCase = true) || 
                message.contains("verify", ignoreCase = true))
    }
    
    /**
     * Handles certificate pinning failure gracefully
     * Logs security violation and provides clear error message
     * 
     * SECURITY: Sanitizes error messages to prevent information leakage.
     * Does not log full exception messages or certificate details.
     * 
     * The exception will be propagated to repositories, which can catch it
     * and show appropriate error messages to users.
     */
    private fun handleCertificatePinningFailure(e: Throwable) {
        // ✅ SECURITY: Sanitize error message to prevent information leakage
        // Extract only relevant information without exposing internal details
        val exceptionType = e.javaClass.simpleName
        val sanitizedMessage = sanitizeErrorMessage(e.message)
        
        // Log security alert without exposing sensitive details
        AppLogger.e(
            tag,
            "🚨 SECURITY ALERT: Certificate pinning failure detected"
        )
        
        AppLogger.e(
            tag,
            "Certificate presented by server does not match pinned SPKI hash. " +
            "Possible causes: " +
            "MITM attack, certificate mismatch, or certificate rotation without hash update. " +
            "Connection blocked for security."
        )
        
        // Log exception type and sanitized message only (no stack trace with certificate details)
        AppLogger.e(
            tag,
            "Exception type: $exceptionType | Sanitized message: $sanitizedMessage"
        )
        
        // Exception will be caught by repositories and handled appropriately
        // Repositories should show user-friendly error messages
    }
    
    /**
     * Sanitizes error messages to prevent information leakage
     * Removes sensitive details like certificate fingerprints, hostnames, etc.
     */
    private fun sanitizeErrorMessage(message: String?): String {
        if (message == null) return "No error message"
        
        // Remove potentially sensitive patterns
        var sanitized = message
            // Remove certificate fingerprints/hashes (base64-like strings)
            .replace(Regex("[A-Za-z0-9+/]{20,}={0,2}"), "[REDACTED_HASH]")
            // Remove hostnames/IPs (basic pattern)
            .replace(Regex("\\b([0-9]{1,3}\\.){3}[0-9]{1,3}\\b"), "[REDACTED_IP]")
            .replace(Regex("\\b[a-z0-9.-]+\\.[a-z]{2,}\\b"), "[REDACTED_HOST]")
            // Keep general structure but remove specifics
            .take(200) // Limit message length
        
        // If message was heavily redacted, provide generic description
        if (sanitized.contains("[REDACTED")) {
            return "Certificate validation failed - details redacted for security"
        }
        
        return sanitized
    }
}
