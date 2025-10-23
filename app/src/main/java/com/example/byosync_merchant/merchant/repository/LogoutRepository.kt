package com.example.byosync_merchant.merchant.repository

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import com.example.byosync_merchant.merchant.utility.PersistentCookieJar
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class LogoutRepository @Inject constructor(
    private val apiService: MerchantApiService
) {

    /**
     * Calls backend logout endpoint.
     */
    suspend fun performRemoteLogout(): Result<String> {
        return try {
            val response = apiService.logoutUser()
            if (response.isSuccessful) {
                val message = response.body()?.message ?: "Logged out successfully"
                Result.success(message)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                Result.failure(Exception("Logout failed: $errorMsg"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network error: Please check your connection."))
        } catch (e: HttpException) {
            Result.failure(Exception("Server error: Please try again later."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Clears cookies and encrypted shared preferences securely.
     */
    fun clearLocalSession(context: Context) {
        try {
            // Clear cookies
            PersistentCookieJar(context).clearCookies()

            // Clear EncryptedSharedPreferences
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            val encryptedPrefs = EncryptedSharedPreferences.create(
                context,
                "byosync_cookie_store",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )

            encryptedPrefs.edit().clear().apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
