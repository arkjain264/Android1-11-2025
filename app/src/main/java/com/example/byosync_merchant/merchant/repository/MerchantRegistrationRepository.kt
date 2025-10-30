package com.example.byosync_merchant.merchant.repository

import androidx.datastore.dataStore
import com.example.byosync_merchant.common.InformationStore
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.models.Merchant
import com.example.byosync_merchant.merchant.models.MerchantRegisterResponse
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import com.example.byosync_merchant.merchant.utility.HmacUtils
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject

class MerchantRegistrationRepository @Inject constructor(
    private val apiService: MerchantApiService,
) {
    private val gson = Gson()
    private val tag = "MerchantRegisterRepo"

    /**
     * Registers a new merchant securely using HMAC headers.
     */
    suspend fun registerMerchant(merchant: Merchant): Result<MerchantRegisterResponse> {
        val startTime = System.currentTimeMillis()
        AppLogger.api(tag, "/api/v1/users/merchant-register", "Started merchant registration", null)

        return withContext(Dispatchers.IO) {
            try {
                // 1️⃣ Convert Merchant object → JSON
                val jsonBody = gson.toJson(merchant)
                val bodyJson = gson.toJsonTree(merchant).asJsonObject

                // 2️⃣ Generate HMAC-secured headers
                val headers = HmacUtils.generateHeaders(jsonBody)

                // 3️⃣ Send POST request
                val response: Response<MerchantRegisterResponse> =
                    apiService.createMerchant(bodyJson, headers)

                val elapsed = System.currentTimeMillis() - startTime

                // 4️⃣ Handle response
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    AppLogger.api(
                        tag,
                        "/api/v1/users/merchant-register",
                        null,
                        "✅ Registration successful: ${body.message}",
                        elapsed
                    )
                    Result.success(body)
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                    AppLogger.e(tag, "❌ Registration failed: $errorMsg")
                    Result.failure(Exception(errorMsg))
                }

            } catch (e: Exception) {
                AppLogger.e(tag, "💥 Exception during registration", e)
                Result.failure(e)
            }
        }
    }
}
