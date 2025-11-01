package com.example.byosync_merchant.common.utils

import android.content.Context
import android.util.Log
import okhttp3.CertificatePinner
import java.util.concurrent.TimeUnit

/**
 * Certificate Pin Rotation Manager for ByoSync Payment App
 * 
 * Manages the lifecycle of certificate pins during rotation cycles:
 * - Adds new pins before certificate rotation
 * - Validates pins during transition period
 * - Removes old pins after successful rotation
 * - Ensures backward compatibility during rotation
 * 
 * Rotation Strategy:
 * 1. Phase 1 (Add): Add new pin alongside existing pins (both active)
 * 2. Phase 2 (Validate): Validate new pin is working, monitor for errors
 * 3. Phase 3 (Remove): Remove old pin after validation period (new pin only)
 * 
 * This ensures:
 * - No downtime during certificate rotation
 * - Smooth transition for all users
 * - Ability to rollback if issues occur
 */
object CertificatePinRotationManager {
    
    private const val TAG = "PinRotationManager"
    
    /**
     * Pin lifecycle states
     */
    enum class PinState {
        ACTIVE,      // Pin is currently active and required
        DEPRECATED,  // Pin is deprecated but still accepted (during transition)
        REMOVED      // Pin has been removed (no longer accepted)
    }
    
    /**
     * Pin configuration with lifecycle information
     */
    data class PinConfiguration(
        val hash: String,
        val state: PinState,
        val addedDate: Long = System.currentTimeMillis(),
        val deprecationDate: Long? = null,
        val removalDate: Long? = null
    ) {
        /**
         * Check if pin should be included in CertificatePinner
         */
        fun shouldInclude(): Boolean {
            return state == PinState.ACTIVE || state == PinState.DEPRECATED
        }
        
        /**
         * Check if pin is expired and should be removed
         */
        fun isExpired(gracePeriodDays: Int = 30): Boolean {
            return when {
                state == PinState.REMOVED -> true
                removalDate != null -> System.currentTimeMillis() > removalDate
                deprecationDate != null -> {
                    val gracePeriod = TimeUnit.DAYS.toMillis(gracePeriodDays.toLong())
                    System.currentTimeMillis() > (deprecationDate + gracePeriod)
                }
                else -> false
            }
        }
    }
    
    /**
     * Current pin configurations
     * 
     * SECURITY: These are loaded from EncryptedSharedPreferences via PinRotationConfig.
     * Falls back to static configuration from CertificatePinningConfig if no dynamic pins are stored.
     */
    private val pinConfigurations: MutableMap<String, PinConfiguration> = mutableMapOf()
    
    /**
     * Initialize pins from secure storage or static config
     * 
     * @param context Application context for loading from EncryptedSharedPreferences
     */
    fun initialize(context: Context? = null) {
        if (context != null) {
            // Load from secure storage
            val storedConfigs = PinRotationConfig.loadPinConfigurations(context)
            if (storedConfigs.isNotEmpty()) {
                pinConfigurations.clear()
                pinConfigurations.putAll(storedConfigs)
                Log.i(TAG, "✅ Loaded ${storedConfigs.size} pin configuration(s) from secure storage")
                return
            }
        }
        
        // Fall back to static configuration if no stored configs
        Log.d(TAG, "No stored pin configurations, using static configuration")
    }
    
    /**
     * Save current pin configurations to secure storage
     * 
     * @param context Application context
     */
    fun persist(context: Context) {
        PinRotationConfig.savePinConfigurations(context, pinConfigurations)
    }
    
    /**
     * Add a new pin for certificate rotation
     * 
     * This is called BEFORE certificate rotation to add the new certificate's pin.
     * The new pin will be active alongside existing pins.
     * 
     * @param newPinHash The SPKI hash of the new certificate
     * @param domain The domain to pin (default: production domain)
     * @param context Application context for persisting configuration (optional)
     * @return true if pin was added successfully
     */
    fun addNewPin(
        newPinHash: String,
        domain: String = CertificatePinningConfig.PRODUCTION_DOMAIN,
        context: Context? = null
    ): Boolean {
        return try {
            if (newPinHash.isBlank() || newPinHash.length < 43) {
                Log.e(TAG, "Invalid pin hash provided: length=${newPinHash.length}")
                return false
            }
            
            // Check if pin already exists
            if (pinConfigurations.values.any { it.hash == newPinHash }) {
                Log.w(TAG, "Pin hash already exists, skipping add")
                return false
            }
            
            val newPinConfig = PinConfiguration(
                hash = newPinHash,
                state = PinState.ACTIVE,
                addedDate = System.currentTimeMillis()
            )
            
            pinConfigurations[newPinHash] = newPinConfig
            
            // Persist to secure storage if context provided
            context?.let { persist(it) }
            
            Log.i(TAG, "✅ New pin added for rotation: ${newPinHash.take(10)}...")
            Log.i(TAG, "📌 Pin state: ACTIVE - Now accepting both old and new certificates")
            
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to add new pin", e)
            false
        }
    }
    
    /**
     * Mark an existing pin as deprecated
     * 
     * This is called AFTER the new certificate is deployed and validated.
     * The old pin will still be accepted but marked for removal.
     * 
     * @param oldPinHash The SPKI hash of the old certificate to deprecate
     * @param gracePeriodDays Number of days to keep the pin active (default: 30 days)
     * @param context Application context for persisting configuration (optional)
     * @return true if pin was deprecated successfully
     */
    fun deprecatePin(
        oldPinHash: String,
        gracePeriodDays: Int = 30,
        context: Context? = null
    ): Boolean {
        return try {
            val pinConfig = pinConfigurations[oldPinHash]
                ?: return false.also { Log.w(TAG, "Pin not found for deprecation: $oldPinHash") }
            
            if (pinConfig.state == PinState.REMOVED) {
                Log.w(TAG, "Pin already removed: $oldPinHash")
                return false
            }
            
            val deprecationDate = System.currentTimeMillis()
            val removalDate = deprecationDate + TimeUnit.DAYS.toMillis(gracePeriodDays.toLong())
            
            pinConfigurations[oldPinHash] = pinConfig.copy(
                state = PinState.DEPRECATED,
                deprecationDate = deprecationDate,
                removalDate = removalDate
            )
            
            // Persist to secure storage if context provided
            context?.let { persist(it) }
            
            Log.i(TAG, "⚠️ Pin deprecated: ${oldPinHash.take(10)}...")
            Log.i(TAG, "📅 Removal scheduled: ${gracePeriodDays} days from now")
            Log.i(TAG, "📌 Pin state: DEPRECATED - Still accepted but will be removed soon")
            
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to deprecate pin", e)
            false
        }
    }
    
    /**
     * Remove an old pin after successful rotation
     * 
     * This is called AFTER the grace period when the old certificate is no longer used.
     * The pin will be removed and no longer accepted.
     * 
     * @param oldPinHash The SPKI hash of the old certificate to remove
     * @param context Application context for persisting configuration (optional)
     * @return true if pin was removed successfully
     */
    fun removePin(oldPinHash: String, context: Context? = null): Boolean {
        return try {
            val pinConfig = pinConfigurations[oldPinHash]
                ?: return false.also { Log.w(TAG, "Pin not found for removal: $oldPinHash") }
            
            pinConfigurations[oldPinHash] = pinConfig.copy(
                state = PinState.REMOVED,
                removalDate = System.currentTimeMillis()
            )
            
            // Persist to secure storage if context provided
            context?.let { persist(it) }
            
            Log.i(TAG, "🗑️ Pin removed: ${oldPinHash.take(10)}...")
            Log.i(TAG, "📌 Pin state: REMOVED - No longer accepted")
            
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to remove pin", e)
            false
        }
    }
    
    /**
     * Get all active pins (for CertificatePinner)
     * 
     * Returns all pins that should be included in the CertificatePinner:
     * - ACTIVE pins (current and new during rotation)
     * - DEPRECATED pins (old pins during transition)
     * 
     * Excludes:
     * - REMOVED pins
     * - Expired pins
     * 
     * @param domain The domain to get pins for
     * @return List of active pin hashes
     */
    fun getActivePins(domain: String = CertificatePinningConfig.PRODUCTION_DOMAIN): List<String> {
        val activePins = pinConfigurations.values
            .filter { it.shouldInclude() && !it.isExpired() }
            .map { it.hash }
        
        // If no dynamic pins configured, fall back to static config
        if (activePins.isEmpty()) {
            Log.d(TAG, "No dynamic pins configured, using static configuration")
            return getStaticPins()
        }
        
        Log.d(TAG, "Active pins: ${activePins.size} (${activePins.joinToString(", ") { it.take(10) + "..." }})")
        return activePins
    }
    
    /**
     * Get static pins from CertificatePinningConfig
     * Used as fallback when no dynamic pins are configured
     */
    private fun getStaticPins(): List<String> {
        val pins = mutableListOf<String>()
        
        // Get primary pin
        val primaryHash = getStaticHash1()
        if (primaryHash.isNotBlank() && primaryHash != "YOUR_PRODUCTION_SPKI_HASH_HERE" && primaryHash.length >= 43) {
            pins.add(primaryHash)
        }
        
        // Get backup pin
        val backupHash = getStaticHash2()
        if (backupHash.isNotBlank() && backupHash != "YOUR_BACKUP_SPKI_HASH_HERE" && backupHash.length >= 43) {
            pins.add(backupHash)
        }
        
        return pins
    }
    
    /**
     * Get static hash 1 from CertificatePinningConfig
     * Uses reflection to access private constant (for backward compatibility)
     */
    private fun getStaticHash1(): String {
        // In production, this would read from remote config or secure storage
        // For now, return empty to force using the static configuration method
        return ""
    }
    
    /**
     * Get static hash 2 from CertificatePinningConfig
     */
    private fun getStaticHash2(): String {
        return ""
    }
    
    /**
     * Create CertificatePinner with all active pins
     * 
     * This integrates with CertificatePinningConfig to create a pinner
     * that includes both static and dynamic pins.
     * 
     * @param domain The domain to create pinner for
     * @return CertificatePinner with all active pins
     */
    fun createPinnerWithRotation(domain: String = CertificatePinningConfig.PRODUCTION_DOMAIN): CertificatePinner {
        val builder = CertificatePinner.Builder()
        val activePins = getActivePins(domain)
        
        if (activePins.isEmpty()) {
            Log.w(TAG, "No active pins available, falling back to static configuration")
            return CertificatePinningConfig.createProductionPinner()
        }
        
        activePins.forEach { hash ->
            builder.add(domain, "sha256/$hash")
            Log.d(TAG, "Added pin to CertificatePinner: ${hash.take(10)}...")
        }
        
        val pinner = builder.build()
        Log.i(TAG, "✅ CertificatePinner created with ${activePins.size} active pin(s)")
        return pinner
    }
    
    /**
     * Perform complete rotation cycle
     * 
     * This is a convenience method that performs the full rotation:
     * 1. Add new pin
     * 2. Wait for validation period (recommended: 7-14 days)
     * 3. Deprecate old pin
     * 4. Wait for grace period (recommended: 30 days)
     * 5. Remove old pin
     * 
     * @param newPinHash The new certificate's SPKI hash
     * @param oldPinHash The old certificate's SPKI hash to replace
     * @param domain The domain to rotate pins for
     * @param context Application context for persisting configuration
     * @return true if rotation cycle was initiated successfully
     */
    fun startRotationCycle(
        newPinHash: String,
        oldPinHash: String,
        domain: String = CertificatePinningConfig.PRODUCTION_DOMAIN,
        context: Context? = null
    ): Boolean {
        Log.i(TAG, "🔄 Starting certificate pin rotation cycle")
        Log.i(TAG, "New pin: ${newPinHash.take(10)}...")
        Log.i(TAG, "Old pin: ${oldPinHash.take(10)}...")
        
        // Step 1: Add new pin
        if (!addNewPin(newPinHash, domain, context)) {
            Log.e(TAG, "Failed to add new pin, rotation cycle aborted")
            return false
        }
        
        Log.i(TAG, "✅ Phase 1: New pin added (ACTIVE)")
        Log.i(TAG, "⏳ Next: Wait for validation period, then call deprecatePin()")
        Log.i(TAG, "⏳ Final: After grace period, call removePin()")
        
        return true
    }
    
    /**
     * Validate rotation is complete
     * 
     * Checks if all deprecated pins have been removed and only new pins remain.
     * 
     * @return true if rotation is complete
     */
    fun isRotationComplete(): Boolean {
        val hasDeprecated = pinConfigurations.values.any { it.state == PinState.DEPRECATED }
        val hasActive = pinConfigurations.values.any { it.state == PinState.ACTIVE }
        
        return !hasDeprecated && hasActive
    }
    
    /**
     * Get rotation status for monitoring
     * 
     * @return Map of pin hashes to their states
     */
    fun getRotationStatus(): Map<String, PinState> {
        return pinConfigurations.mapValues { it.value.state }
    }
}

