package com.example.byosync_merchant.common.repository

import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.models.LoginRequest
import com.example.byosync_merchant.common.models.LoginResponse
import com.example.byosync_merchant.common.retro.CommonApiService
import com.example.byosync_merchant.common.utils.CertificatePinningErrorHandler
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.net.ssl.SSLPeerUnverifiedException

class LoginRepository @Inject constructor(
    private val apiService: CommonApiService
) {

    private val tag = "LoginRepo"

    suspend fun loginUser(name: String, deviceId: String): Result<LoginResponse> {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/login", "name=$name, deviceId=$deviceId", "Started")

        return try {
            val request = LoginRequest(name = name, deviceId = deviceId)
            val response = apiService.loginUser(request)
            val time = System.currentTimeMillis() - start

            if (response.isSuccessful && response.body() != null) {
                AppLogger.api(tag, "/login", null, "Login successful", time)
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Login failed"
                AppLogger.e(tag, "Login API failed: $errorMsg")
                Result.failure(Exception(errorMsg))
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
                AppLogger.e(tag, "Network error", e)
                Result.failure(Exception("Network error: Please check your connection."))
            }
        } catch (e: HttpException) {
            AppLogger.e(tag, "Server error", e)
            Result.failure(Exception("Server error: Please try again later."))
        } catch (e: Exception) {
            // Check if exception is related to certificate pinning
            if (CertificatePinningErrorHandler.isCertificatePinningFailure(e)) {
                val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
                Result.failure(Exception(errorMessage))
            } else {
                AppLogger.e(tag, "Unexpected error during login", e)
                Result.failure(e)
            }
        }
    }
}
