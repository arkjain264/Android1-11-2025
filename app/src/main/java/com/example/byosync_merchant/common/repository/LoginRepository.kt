package com.example.byosync_merchant.common.repository

import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.models.LoginRequest
import com.example.byosync_merchant.common.retro.CommonApiService
import com.example.byosync_merchant.merchant.models.MerchantRegisterResponse
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class LoginRepository @Inject constructor(
    private val apiService: CommonApiService
) {

    private val tag = "LoginRepo"

    suspend fun loginUser(name: String , deviceId : String): Result<MerchantRegisterResponse> {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/login", "name=$name", "Started")
        return try {
            val request = LoginRequest(
                name = name,
                deviceId = deviceId // ✅ include here
            )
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
        } catch (e: IOException) {
            AppLogger.e(tag, "Network error", e)
            Result.failure(Exception("Network error: Please check your connection."))
        } catch (e: HttpException) {
            AppLogger.e(tag, "Server error", e)
            Result.failure(Exception("Server error: Please try again later."))
        } catch (e: Exception) {
            AppLogger.e(tag, "Unexpected error during login", e)
            Result.failure(e)
        }
    }
}