package com.example.byosync_merchant.common.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import android.util.Log
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken

/**
 * Certificate Pin Rotation Configuration Storage
 * 
 * Manages persistent storage of pin rotation state using EncryptedSharedPreferences.
 * This allows pin rotation configuration to persist across app restarts.
 * 
 * SECURITY: Uses EncryptedSharedPreferences to securely store pin hashes and states.
 */
object PinRotationConfig {
    
    private const val TAG = "PinRotationConfig"
    private const val PREFS_NAME = "byosync_pin_rotation"
    private const val KEY_PIN_CONFIGS = "pin_configurations"
    
    // Gson instance with proper configuration for data classes
    private val gson = GsonBuilder()
        .serializeNulls()
        .create()
    
    /**
     * Get encrypted preferences for pin rotation storage
     */
    private fun getEncryptedPrefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            
            EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create EncryptedSharedPreferences", e)
            throw RuntimeException("Cannot store pin rotation config securely", e)
        }
    }
    
    /**
     * Save pin configurations to secure storage
     * 
     * @param context Application context
     * @param pinConfigs Map of pin hash to PinConfiguration
     */
    fun savePinConfigurations(
        context: Context,
        pinConfigs: Map<String, CertificatePinRotationManager.PinConfiguration>
    ) {
        try {
            val prefs = getEncryptedPrefs(context)
            val json = gson.toJson(pinConfigs)
            prefs.edit().putString(KEY_PIN_CONFIGS, json).apply()
            Log.d(TAG, "✅ Saved ${pinConfigs.size} pin configuration(s) to secure storage")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save pin configurations", e)
        }
    }
    
    /**
     * Load pin configurations from secure storage
     * 
     * @param context Application context
     * @return Map of pin hash to PinConfiguration, or empty map if none stored
     */
    fun loadPinConfigurations(context: Context): Map<String, CertificatePinRotationManager.PinConfiguration> {
        return try {
            val prefs = getEncryptedPrefs(context)
            val json = prefs.getString(KEY_PIN_CONFIGS, null)
            
            if (json.isNullOrBlank()) {
                Log.d(TAG, "No pin configurations found in storage")
                return emptyMap()
            }
            
            val type = object : TypeToken<Map<String, CertificatePinRotationManager.PinConfiguration>>() {}.type
            val configs = gson.fromJson<Map<String, CertificatePinRotationManager.PinConfiguration>>(json, type)
            
            Log.d(TAG, "✅ Loaded ${configs.size} pin configuration(s) from secure storage")
            configs ?: emptyMap()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load pin configurations", e)
            emptyMap()
        }
    }
    
    /**
     * Clear all pin configurations (for testing or reset)
     * 
     * @param context Application context
     */
    fun clearPinConfigurations(context: Context) {
        try {
            val prefs = getEncryptedPrefs(context)
            prefs.edit().remove(KEY_PIN_CONFIGS).apply()
            Log.d(TAG, "✅ Cleared pin configurations")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to clear pin configurations", e)
        }
    }
}

