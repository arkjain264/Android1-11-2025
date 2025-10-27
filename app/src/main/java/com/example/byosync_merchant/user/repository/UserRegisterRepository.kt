package com.example.byosync_merchant.user.repository

import android.util.Log
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.utility.HmacUtils
import com.example.byosync_merchant.user.models.UserRegister
import com.example.byosync_merchant.user.models.UserRegisterResponse
import com.example.byosync_merchant.user.retro.UserApiService
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject


class UserRegistrationRepository @Inject constructor(
    private val api: UserApiService
) {
    private val tag = "UserRegisterRepo"
    private val gson = Gson()

    /**
     * Registers a new user (face-based user app)
     */
    suspend fun registerUser(user: UserRegister): Result<UserRegisterResponse> {
        val startTime = System.currentTimeMillis()
        AppLogger.api(tag, "/users/user-register", "Start", "Preparing user registration payload")

        return withContext(Dispatchers.IO) {
            try {
                // 🔹 Generate HMAC headers for secure integrity validation
                val headers = HmacUtils.generateHeaders(gson.toJson(user))
                AppLogger.i(tag, "HMAC headers generated successfully")

                // 🔹 Make API request
                AppLogger.api(tag, "/users/user-register", null, "Sending request to backend")
                val response = api.createUser(user, headers)
                val duration = System.currentTimeMillis() - startTime

                // ✅ Success Case
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    AppLogger.api(
                        tag,
                        "/users/user-register",
                        null,
                        "Registration success (${body.message})",
                        duration
                    )
                    Result.success(body)
                } else {
                    // ❌ Failure Case: Parse backend message if possible
                    val errorText = response.errorBody()?.string() ?: "Unknown registration error"
                    AppLogger.e(tag, "Registration failed: $errorText")
                    Result.failure(Exception(errorText))
                }
            } catch (e: Exception) {
                // 💥 Network or parsing exception
                AppLogger.e(tag, "Registration exception", e)
                Result.failure(e)
            }
        }
    }
}

