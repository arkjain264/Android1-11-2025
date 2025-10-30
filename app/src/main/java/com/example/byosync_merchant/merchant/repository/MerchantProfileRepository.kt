package com.example.byosync_merchant.merchant.repository

import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.retro.CommonApiService
import com.example.byosync_merchant.merchant.models.MerchantAddress
import com.example.byosync_merchant.merchant.models.MerchantProfileData
import com.example.byosync_merchant.merchant.models.MerchantProfileResponse
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import com.example.byosync_merchant.merchant.utility.AppConfig
import com.example.byosync_merchant.merchant.utility.SecurityUtils
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject

class MerchantProfileRepository @Inject constructor(
    private val apiService: CommonApiService
) {
    private val gson = Gson()
    private val tag = "MerchantProfileRepository"
    private val CACHE_VALIDITY_MS = 5 * 60 * 1000L

    /**
     * Fetches merchant profile with intelligent caching:
     * 1. Check if cache exists and is fresh → return cached data
     * 2. If cache is stale or missing → fetch from API and update cache
     * 3. On API failure → return stale cache if available
     */


    /**
     * Fetch merchant profile from backend and safely parse + decrypt (if enabled)
     */
    suspend fun getMerchantProfile(): Result<MerchantProfileResponse> = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/api/v1/users/get-user-data", null, "Started fetching merchant profile")

        try {
            val response: Response<MerchantProfileResponse> = apiService.getUserData()
            val elapsed = System.currentTimeMillis() - start

            if (response.isSuccessful && response.body() != null) {
                var responseBody = response.body()!!
                AppLogger.d(tag, "✅ Response received (${elapsed}ms). Checking encryption...")

                // 🔐 Optional field decryption
                if (AppConfig.ENCRYPTION_ENABLED) {
                    try {
                        responseBody = withContext(Dispatchers.Default) {
                            val decryptedMap = SecurityUtils.decryptFields(responseBody)
                            val decryptedJson = gson.toJson(decryptedMap)
                            gson.fromJson(decryptedJson, MerchantProfileResponse::class.java)
                        }
                        AppLogger.i(tag, "Decryption successful for merchant profile data")
                    } catch (e: Exception) {
                        AppLogger.e(tag, "⚠️ Failed to decrypt profile data", e)
                    }
                }

                // ✅ Sanitize address structure
                val jsonObject = gson.toJsonTree(responseBody).asJsonObject
                val dataObject = jsonObject["data"]?.asJsonObject
                val addressElement = dataObject?.get("address")

                val fixedAddress: MerchantAddress? = when {
                    addressElement == null || addressElement.isJsonNull -> null
                    addressElement.isJsonObject ->
                        gson.fromJson(addressElement, MerchantAddress::class.java)
                    addressElement.isJsonArray && addressElement.asJsonArray.size() > 0 ->
                        gson.fromJson(addressElement.asJsonArray[0], MerchantAddress::class.java)
                    else -> null
                }

                // ✅ Ensure all fields (including new ones) map correctly
                val parsedData = gson.fromJson(dataObject, MerchantProfileData::class.java)
                    .copy(address = fixedAddress)

                val finalResponse = MerchantProfileResponse(
                    statusCode = responseBody.statusCode,
                    data = parsedData,
                    message = responseBody.message,
                    success = responseBody.success
                )

                AppLogger.api(tag, "/api/v1/users/get-user-data", null, "Profile fetch successful", elapsed)
                Result.success(finalResponse)

            } else {
                val error = response.errorBody()?.string() ?: "Unknown error"
                AppLogger.e(tag, "❌ Profile fetch failed: $error")
                Result.failure(Exception(error))
            }

        } catch (e: Exception) {
            AppLogger.e(tag, "💥 Exception during profile fetch", e)
            Result.failure(e)
        }
    }
}
