package com.example.byosync_merchant.common.utils

import com.example.byosync_merchant.common.logging.AppLogger
import javax.net.ssl.SSLPeerUnverifiedException
import java.io.IOException

/**
 * Certificate Pinning Error Handler for ByoSync Payment App
 * 
 * Provides utilities to:
 * - Detect certificate pinning failures
 * - Extract user-friendly error messages
 * - Log security violations appropriately
 */
object CertificatePinningErrorHandler {
    
    private const val TAG = "CertPinningErrorHandler"
    
    /**
     * User-friendly error message for certificate pinning failures
     */
    const val USER_ERROR_MESSAGE = "Unable to connect due to an insecure certificate."
    
    /**
     * Determines if an exception is related to certificate pinning failure
     * 
     * @param exception The exception to check
     * @return true if the exception is a certificate pinning failure
     */
    fun isCertificatePinningFailure(exception: Throwable): Boolean {
        return when (exception) {
            is SSLPeerUnverifiedException -> {
                // SSLPeerUnverifiedException is thrown by OkHttp CertificatePinner
                true
            }
            is IOException -> {
                val message = exception.message ?: ""
                message.contains("Certificate pinning", ignoreCase = true) ||
                message.contains("CertificatePinner", ignoreCase = true) ||
                message.contains("PINNING", ignoreCase = true) ||
                message.contains("pinned", ignoreCase = true) ||
                (message.contains("certificate", ignoreCase = true) && 
                 (message.contains("match", ignoreCase = true) || 
                  message.contains("verify", ignoreCase = true)))
            }
            else -> false
        }
    }
    
    /**
     * Handles certificate pinning failure exception
     * Logs the error and returns user-friendly error message
     * 
     * @param exception The certificate pinning exception
     * @param contextTag Tag for logging context (e.g., repository name)
     * @return User-friendly error message
     */
    fun handleCertificatePinningFailure(
        exception: Throwable,
        contextTag: String = "Unknown"
    ): String {
        AppLogger.e(
            TAG,
            "[$contextTag] Certificate pinning failure detected",
            exception
        )
        
        AppLogger.e(
            TAG,
            "[$contextTag] Certificate presented by server does not match pinned SPKI hash. " +
            "Connection blocked for security. Possible causes: " +
            "MITM attack, certificate mismatch, or certificate rotation without hash update."
        )
        
        // Return user-friendly message (as requested)
        return USER_ERROR_MESSAGE
    }
    
    /**
     * Creates a user-friendly error message from an exception
     * Handles certificate pinning failures specifically
     * 
     * @param exception The exception to convert
     * @param contextTag Tag for logging context
     * @return User-friendly error message
     */
    fun getErrorMessage(exception: Throwable, contextTag: String = "Unknown"): String {
        return when {
            isCertificatePinningFailure(exception) -> {
                handleCertificatePinningFailure(exception, contextTag)
            }
            exception is IOException -> {
                "Network error: Please check your connection."
            }
            exception is javax.net.ssl.SSLException -> {
                // Other SSL errors (not pinning specific)
                "Unable to connect due to a security error. Please try again."
            }
            exception.message != null && exception.message!!.contains("certificate", ignoreCase = true) -> {
                USER_ERROR_MESSAGE
            }
            else -> {
                exception.message ?: "An error occurred. Please try again."
            }
        }
    }
}

/**
 * Extension function to safely handle exceptions in repositories
 * Returns user-friendly error message, checking for certificate pinning failures first
 * 
 * Usage in repositories:
 * ```kotlin
 * catch (e: Exception) {
 *     val errorMessage = e.getUserFriendlyErrorMessage(contextTag)
 *     Result.failure(Exception(errorMessage))
 * }
 * ```
 */
fun Throwable.getUserFriendlyErrorMessage(contextTag: String = "Unknown"): String {
    return when {
        CertificatePinningErrorHandler.isCertificatePinningFailure(this) -> {
            CertificatePinningErrorHandler.handleCertificatePinningFailure(this, contextTag)
        }
        this is IOException -> {
            "Network error: Please check your connection."
        }
        this is javax.net.ssl.SSLException -> {
            CertificatePinningErrorHandler.USER_ERROR_MESSAGE
        }
        else -> {
            CertificatePinningErrorHandler.getErrorMessage(this, contextTag)
        }
    }
}
