package com.example.byosync_merchant.merchant.repository

import android.util.Log
import com.example.byosync_merchant.merchant.models.Address
import com.example.byosync_merchant.merchant.models.Merchant
import com.example.byosync_merchant.merchant.models.MerchantRegisterResponse
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import com.example.byosync_merchant.merchant.utility.AppConfig
import com.example.byosync_merchant.merchant.utility.HmacUtils
import com.example.byosync_merchant.merchant.utility.SecurityUtils
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MerchantRegistrationRepository @Inject constructor(
    private val api: MerchantApiService
) {

    suspend fun registerMerchant(merchant: Merchant): Result<MerchantRegisterResponse> {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("REGISTER_FLOW", "Step 1: Encrypting merchant data")

                val encryptedMerchant = if (AppConfig.ENCRYPTION_ENABLED) {
                    SecurityUtils.encryptFields(merchant)
                } else {
                    val type = object : com.google.gson.reflect.TypeToken<Map<String, Any?>>() {}.type
                    Gson().fromJson(Gson().toJson(merchant), type)
                }

                Log.d("REGISTER_FLOW", "Step 2: Generating HMAC")
                val jsonEncryptedBody = Gson().toJsonTree(encryptedMerchant).asJsonObject
                val headers = HmacUtils.generateHeaders(Gson().toJson(encryptedMerchant))

                Log.d("REGISTER_FLOW", "Step 3: Calling API")
                val response = api.createMerchant(jsonEncryptedBody, headers)

                Log.d("REGISTER_FLOW", "Step 4: Response received ${response.code()}")

                if (response.isSuccessful && response.body() != null) {
                    var responseBody = response.body()!!

                    if (AppConfig.ENCRYPTION_ENABLED) {
                        try {
                            val decryptedMap = SecurityUtils.decryptFields(responseBody)
                            val json = Gson().toJson(decryptedMap)
                            responseBody = Gson().fromJson(json, MerchantRegisterResponse::class.java)
                        } catch (e: Exception) {
                            Log.e("REGISTER_FLOW", "Failed to decrypt response: ${e.message}")
                        }
                    }

                    Result.success(responseBody)
                } else {
                    val error = response.errorBody()?.string() ?: "Unknown registration error"
                    Result.failure(Exception(error))
                }

            } catch (e: Exception) {
                Log.e("REGISTER_FLOW", "Exception during registration: ${e.message}", e)
                Result.failure(e)
            }
        }
    }
}
