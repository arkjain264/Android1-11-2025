package com.example.byosync_merchant.merchant.repository


import MerchantAddress
import MerchantProfileData
import MerchantProfileResponse
import android.util.Log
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

    /**
     * Fetch merchant profile safely and handle decryption + address parsing
     */
    suspend fun getMerchantProfile(): Result<MerchantProfileResponse> {
        return try {
            val response: Response<MerchantProfileResponse> = apiService.getUserData()

            if (response.isSuccessful && response.body() != null) {
                var responseBody = response.body()!!

                // 🔐 Step 1: Decrypt all fields recursively
                if (AppConfig.ENCRYPTION_ENABLED) {
                    try {
                        val decryptedMap = SecurityUtils.decryptFields(responseBody)
                        val decryptedJson = if (decryptedMap is Map<*, *>) {
                            gson.toJson(decryptedMap)
                        } else {
                            gson.toJson(responseBody)
                        }
                        responseBody = gson.fromJson(decryptedJson, MerchantProfileResponse::class.java)
                    } catch (e: Exception) {
                        Log.e("DECRYPT_FLOW", "Failed to decrypt: ${e.message}")
                    }
                }

                Log.d("DECRYPT_FLOW", "Decrypted JSON:\n${gson.toJson(responseBody)}")

                // 🔎 Step 2: Parse address safely
                val jsonBody = gson.toJsonTree(responseBody)
                val dataElement = jsonBody.asJsonObject["data"]
                val addressElement: JsonElement? = dataElement?.asJsonObject?.get("address")

                val fixedAddress = when {
                    addressElement == null || addressElement.isJsonNull -> null
                    addressElement.isJsonObject -> gson.fromJson(addressElement, MerchantAddress::class.java)
                    addressElement.isJsonArray && addressElement.asJsonArray.size() > 0 -> {
                        gson.fromJson(addressElement.asJsonArray[0], MerchantAddress::class.java)
                    }
                    else -> null
                }

                // ✅ Step 3: Rebuild safe, decrypted model
                val safeData = gson.fromJson(dataElement, MerchantProfileData::class.java)
                    .copy(address = fixedAddress)

                val safeResponse = MerchantProfileResponse(
                    statusCode = responseBody.statusCode,
                    data = safeData,
                    message = responseBody.message
                )

                Result.success(safeResponse)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
