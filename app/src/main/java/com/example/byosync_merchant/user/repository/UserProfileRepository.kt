package com.example.byosync_merchant.user.repository

import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.user.models.UserAddress
import com.example.byosync_merchant.user.models.UserProfileData
import com.example.byosync_merchant.user.models.UserProfileResponse
import com.example.byosync_merchant.user.retro.UserApiService
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject

class UserProfileRepository @Inject constructor(
    private val apiService: UserApiService
) {
    private val gson = Gson()
    private val tag = "UserProfileRepo"

    suspend fun getUserProfile(): Result<UserProfileResponse> = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/api/v1/users/get-user-data", null, "Started")

        try {
            val response: Response<UserProfileResponse> = apiService.getUserData()
            val time = System.currentTimeMillis() - start

            if (response.isSuccessful && response.body() != null) {
                val responseBody = response.body()!!
                AppLogger.d(tag, "✅ Profile response received (${time}ms)")

                // Defensive JSON fix in case backend sends inconsistent address structure
                val jsonBody = gson.toJsonTree(responseBody)
                val dataElement = jsonBody.asJsonObject["data"]
                val addressElement = dataElement?.asJsonObject?.get("address")

                val fixedAddress = when {
                    addressElement == null || addressElement.isJsonNull -> null
                    addressElement.isJsonObject ->
                        gson.fromJson(addressElement, UserAddress::class.java)
                    addressElement.isJsonArray && addressElement.asJsonArray.size() > 0 ->
                        gson.fromJson(addressElement.asJsonArray[0], UserAddress::class.java)
                    else -> null
                }

                val safeData = gson.fromJson(dataElement, UserProfileData::class.java)
                    .copy(address = fixedAddress)

                val safeResponse = UserProfileResponse(
                    statusCode = responseBody.statusCode,
                    data = safeData,
                    message = responseBody.message,
                    success = responseBody.success
                )

                AppLogger.api(tag, "/api/v1/users/get-user-data", null, "Success", time)
                Result.success(safeResponse)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                AppLogger.e(tag, "❌ Profile fetch failed: $errorMsg")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            AppLogger.e(tag, "💥 Exception during user profile fetch", e)
            Result.failure(e)
        }
    }
}
