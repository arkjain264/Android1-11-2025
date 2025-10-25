package com.example.byosync_merchant.merchant.repository


import MerchantAddress
import MerchantProfileData
import MerchantProfileResponse
import android.util.Log
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import com.example.byosync_merchant.merchant.utility.AppConfig
import com.example.byosync_merchant.merchant.utility.SecurityUtils
import com.google.gson.Gson
import com.google.gson.JsonElement
import retrofit2.Response
import javax.inject.Inject

class MerchantProfileRepository @Inject constructor(
    private val apiService: MerchantApiService
) {
    private val gson = Gson()
    private val tag = "MerchantProfileRepo"

    suspend fun getMerchantProfile(): Result<MerchantProfileResponse> {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/merchant/profile", null, "Started")
        return try {
            val response = apiService.getUserData()
            val time = System.currentTimeMillis() - start

            if (response.isSuccessful && response.body() != null) {
                var responseBody = response.body()!!

                AppLogger.d(tag, "Profile response received (${time}ms). Starting decryption process.")
                if (AppConfig.ENCRYPTION_ENABLED) {
                    try {
                        val decryptedMap = SecurityUtils.decryptFields(responseBody)
                        val decryptedJson = if (decryptedMap is Map<*, *>) gson.toJson(decryptedMap)
                        else gson.toJson(responseBody)
                        responseBody = gson.fromJson(decryptedJson, MerchantProfileResponse::class.java)
                        AppLogger.i(tag, "Decryption successful for merchant profile")
                    } catch (e: Exception) {
                        AppLogger.e(tag, "Failed to decrypt profile fields", e)
                    }
                }

                val jsonBody = gson.toJsonTree(responseBody)
                val dataElement = jsonBody.asJsonObject["data"]
                val addressElement = dataElement?.asJsonObject?.get("address")

                val fixedAddress = when {
                    addressElement == null || addressElement.isJsonNull -> null
                    addressElement.isJsonObject -> gson.fromJson(addressElement, MerchantAddress::class.java)
                    addressElement.isJsonArray && addressElement.asJsonArray.size() > 0 ->
                        gson.fromJson(addressElement.asJsonArray[0], MerchantAddress::class.java)
                    else -> null
                }

                val safeData = gson.fromJson(dataElement, MerchantProfileData::class.java)
                    .copy(address = fixedAddress)

                val safeResponse = MerchantProfileResponse(
                    statusCode = responseBody.statusCode,
                    data = safeData,
                    message = responseBody.message
                )

                AppLogger.api(tag, "/merchant/profile", null, "Success", time)
                Result.success(safeResponse)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                AppLogger.e(tag, "Profile fetch failed: $errorMsg")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            AppLogger.e(tag, "Unexpected exception during profile fetch", e)
            Result.failure(e)
        }
    }
}
