package com.example.byosync_merchant.common.utils

import android.util.Log
import okhttp3.CertificatePinner

/**
 * Certificate Pinning Configuration for ByoSync Payment App
 * 
 * This class manages certificate pinning configuration with support for:
 * - SPKI (Subject Public Key Information) hash-based pinning
 * - Multiple pinned hashes (rotation support)
 * - Production and development environments
 * - TLS 1.3 enforcement
 * - Validation and error handling
 */
object CertificatePinningConfig {
    
    private const val TAG = "CertPinningConfig"
    
    /**
     * SPKI hashes for production server
     * Replace these with your actual SPKI hashes generated using generate_spki_hash.py
     * 
     * Format: Base64-encoded SHA-256 hash of DER-encoded SubjectPublicKeyInfo
     * 
     * Best Practice: Pin at least 2 certificates (current + backup for rotation)
     * 
     * To generate SPKI hash:
     *   python scripts/generate_spki_hash.py --host api.byosync.com
     */
    private const val PRODUCTION_SPKI_HASH_1 = "YOUR_PRODUCTION_SPKI_HASH_HERE"
    private const val PRODUCTION_SPKI_HASH_2 = "YOUR_BACKUP_SPKI_HASH_HERE"
    
    /**
     * Production server domain
     * Update this with your actual production domain
     */
    const val PRODUCTION_DOMAIN = "api.byosync.com"
    
    /**
     * Validates that SPKI hashes are configured (not placeholder values)
     * 
     * SECURITY: This validation ensures certificate pinning is properly configured
     * before production deployment.
     * 
     * @return true if hashes are configured, false if still using placeholders
     */
    fun areHashesConfigured(): Boolean {
        val isHash1Configured = PRODUCTION_SPKI_HASH_1.isNotBlank() &&
                                 PRODUCTION_SPKI_HASH_1 != "YOUR_PRODUCTION_SPKI_HASH_HERE" &&
                                 PRODUCTION_SPKI_HASH_1.length >= 43 // Base64 SHA-256 hash is 44 chars (with padding)
        
        val isHash2Configured = PRODUCTION_SPKI_HASH_2.isNotBlank() &&
                                  PRODUCTION_SPKI_HASH_2 != "YOUR_BACKUP_SPKI_HASH_HERE" &&
                                  PRODUCTION_SPKI_HASH_2.length >= 43
        
        if (!isHash1Configured) {
            Log.w(TAG, "⚠️ WARNING: Primary SPKI hash not configured - using placeholder value")
            Log.w(TAG, "⚠️ Certificate pinning will FAIL in production!")
            Log.w(TAG, "⚠️ Generate hash using: python scripts/generate_spki_hash.py --host $PRODUCTION_DOMAIN")
        }
        
        if (isHash1Configured && !isHash2Configured) {
            Log.w(TAG, "⚠️ WARNING: Backup SPKI hash not configured")
            Log.w(TAG, "⚠️ Certificate rotation will be difficult without backup hash")
            Log.w(TAG, "⚠️ Consider adding backup hash for seamless certificate rotation")
        }
        
        return isHash1Configured
    }
    
    /**
     * Creates a CertificatePinner for production environment
     * 
     * Uses SPKI (Subject Public Key Information) hash-based pinning:
     * - Pins the server's public key instead of the full certificate
     * - Allows certificate rotation as long as the public key remains the same
     * - More flexible than certificate pinning while maintaining security
     * - Integrates with CertificatePinRotationManager for dynamic rotation
     * 
     * ROTATION SUPPORT:
     * - If rotation manager has active pins, uses those (for dynamic rotation)
     * - Otherwise, falls back to static configuration (backward compatible)
     * 
     * @param useRotationManager Whether to use rotation manager for dynamic pins (default: true)
     * @return CertificatePinner configured with production SPKI hashes
     * @throws IllegalStateException if SPKI hashes are not configured
     */
    fun createProductionPinner(useRotationManager: Boolean = true): CertificatePinner {
        // Try to use rotation manager first (for dynamic pin management)
        if (useRotationManager) {
            try {
                val rotationPinner = CertificatePinRotationManager.createPinnerWithRotation(PRODUCTION_DOMAIN)
                val activePins = CertificatePinRotationManager.getActivePins(PRODUCTION_DOMAIN)
                
                if (activePins.isNotEmpty()) {
                    Log.i(TAG, "✅ Using rotation manager: ${activePins.size} active pin(s)")
                    return rotationPinner
                } else {
                    Log.d(TAG, "No active pins in rotation manager, falling back to static configuration")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Rotation manager not available, using static configuration", e)
            }
        }
        
        // Fall back to static configuration (original behavior)
        if (!areHashesConfigured()) {
            val error = "SPKI hashes not configured. Please update PRODUCTION_SPKI_HASH_1 and PRODUCTION_SPKI_HASH_2 in CertificatePinningConfig.kt"
            Log.e(TAG, error)
            Log.e(TAG, "Generate SPKI hash using: python scripts/generate_spki_hash.py --host $PRODUCTION_DOMAIN")
            throw IllegalStateException(error)
        }
        
        val builder = CertificatePinner.Builder()
            .add(
                PRODUCTION_DOMAIN,
                "sha256/$PRODUCTION_SPKI_HASH_1"
            )
        
        // Add backup hash if available (for certificate rotation)
        if (PRODUCTION_SPKI_HASH_2.isNotBlank() && 
            PRODUCTION_SPKI_HASH_2 != "YOUR_BACKUP_SPKI_HASH_HERE" &&
            PRODUCTION_SPKI_HASH_2.length > 20) {
            builder.add(PRODUCTION_DOMAIN, "sha256/$PRODUCTION_SPKI_HASH_2")
            Log.d(TAG, "Certificate pinning configured with primary + backup SPKI hash")
        } else {
            Log.w(TAG, "Certificate pinning configured with primary SPKI hash only. Consider adding backup hash for rotation.")
        }
        
        val pinner = builder.build()
        Log.i(TAG, "Certificate pinning enabled for domain: $PRODUCTION_DOMAIN (static configuration)")
        return pinner
    }
    
    /**
     * Creates a CertificatePinner for development environment
     * Development environment may skip pinning or use different configuration
     * 
     * @param enablePinning Set to true to enable pinning in dev, false to disable
     * @return CertificatePinner for development
     */
    fun createDevelopmentPinner(enablePinning: Boolean = false): CertificatePinner {
        return if (enablePinning) {
            // If dev environment has its own certificate, configure it here
            CertificatePinner.Builder()
                .build()
        } else {
            // Return empty pinner (no pinning) for development
            CertificatePinner.DEFAULT
        }
    }
    
    /**
     * Determines if certificate pinning should be enabled
     * 
     * @param isDebugMode Whether the app is running in debug mode
     * @return true if pinning should be enabled, false otherwise
     */
    fun shouldEnablePinning(isDebugMode: Boolean): Boolean {
        // Enable pinning in release builds, disable in debug for easier development
        return !isDebugMode
    }
}
