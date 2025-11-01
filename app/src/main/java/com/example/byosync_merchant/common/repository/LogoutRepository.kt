package com.example.byosync_merchant.common.repository

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.retro.CommonApiService
import com.example.byosync_merchant.common.utils.CertificatePinningErrorHandler
import com.example.byosync_merchant.merchant.utility.PersistentCookieJar
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.net.ssl.SSLPeerUnverifiedException

class LogoutRepository @Inject constructor(
    private val apiService: CommonApiService
) {

    private val tag = "LogoutRepo"

    suspend fun performRemoteLogout(): Result<String> {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/logout", null, "Started")
        return try {
            val response = apiService.logoutUser()
            val time = System.currentTimeMillis() - start
            if (response.isSuccessful) {
                val message = response.body()?.message ?: "Logged out successfully"
                AppLogger.api(tag, "/logout", null, message, time)
                Result.success(message)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                AppLogger.e(tag, "Logout failed: $errorMsg")
                Result.failure(Exception("Logout failed: $errorMsg"))
            }
        } catch (e: SSLPeerUnverifiedException) {
            // Certificate pinning failure
            val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
            Result.failure(Exception(errorMessage))
        } catch (e: IOException) {
            // Check if it's a certificate pinning error wrapped in IOException
            if (CertificatePinningErrorHandler.isCertificatePinningFailure(e)) {
                val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
                Result.failure(Exception(errorMessage))
            } else {
                AppLogger.e(tag, "Network error during logout", e)
                Result.failure(Exception("Network error: Please check your connection."))
            }
        } catch (e: HttpException) {
            AppLogger.e(tag, "Server error during logout", e)
            Result.failure(Exception("Server error: Please try again later."))
        } catch (e: Exception) {
            if (CertificatePinningErrorHandler.isCertificatePinningFailure(e)) {
                val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
                Result.failure(Exception(errorMessage))
            } else {
                AppLogger.e(tag, "Unexpected error during logout", e)
                Result.failure(e)
            }
        }
    }

    fun clearLocalSession(context: Context) {
        try {
            AppLogger.screen(tag, "Security", "Clearing local session data")
            PersistentCookieJar(context).clearCookies()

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
            AppLogger.i(tag, "Local session cleared successfully")
        } catch (e: Exception) {
            AppLogger.e(tag, "Error clearing local session", e)
        }
    }
}