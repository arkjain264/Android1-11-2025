package com.example.byosync_merchant.merchant.repository

import com.example.byosync_merchant.merchant.models.LoginRequest
import com.example.byosync_merchant.merchant.models.MerchantRegisterResponse
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class LoginRepository @Inject constructor(
    private val apiService: MerchantApiService
) {

    /**
     * Performs merchant login and returns a Result.
     */
    suspend fun loginUser(name: String): Result<MerchantRegisterResponse> {
        return try {
            val response = apiService.loginUser(LoginRequest(name = name))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Login failed"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network error: Please check your connection."))
        } catch (e: HttpException) {
            Result.failure(Exception("Server error: Please try again later."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
