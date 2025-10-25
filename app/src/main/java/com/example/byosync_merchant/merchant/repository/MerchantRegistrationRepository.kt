package com.example.byosync_merchant.merchant.repository

import android.util.Log
import com.example.byosync_merchant.common.logging.AppLogger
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
    private val tag = "MerchantRegisterRepo"

    suspend fun registerMerchant(merchant: Merchant): Result<MerchantRegisterResponse> {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/merchant/register", "Started registration", "Preparing payload")
        return withContext(Dispatchers.IO) {
            try {
                val encryptedMerchant = if (AppConfig.ENCRYPTION_ENABLED) {
                    AppLogger.i(tag, "Encrypting merchant data before registration")
                    SecurityUtils.encryptFields(merchant)
                } else {
                    val type = object : com.google.gson.reflect.TypeToken<Map<String, Any?>>() {}.type
                    Gson().fromJson(Gson().toJson(merchant), type)
                }

                val jsonEncryptedBody = Gson().toJsonTree(encryptedMerchant).asJsonObject
                val headers = HmacUtils.generateHeaders(Gson().toJson(encryptedMerchant))
                AppLogger.api(tag, "/merchant/register", null, "Sending request to backend")

                val response = api.createMerchant(jsonEncryptedBody, headers)
                val time = System.currentTimeMillis() - start
                if (response.isSuccessful && response.body() != null) {
                    var responseBody = response.body()!!
                    if (AppConfig.ENCRYPTION_ENABLED) {
                        try {
                            val decryptedMap = SecurityUtils.decryptFields(responseBody)
                            val json = Gson().toJson(decryptedMap)
                            responseBody = Gson().fromJson(json, MerchantRegisterResponse::class.java)
                            AppLogger.i(tag, "Decrypted registration response successfully")
                        } catch (e: Exception) {
                            AppLogger.e(tag, "Failed to decrypt registration response", e)
                        }
                    }
                    AppLogger.api(tag, "/merchant/register", null, "Success", time)
                    Result.success(responseBody)
                } else {
                    val error = response.errorBody()?.string() ?: "Unknown registration error"
                    AppLogger.e(tag, "Registration failed: $error")
                    Result.failure(Exception(error))
                }
            } catch (e: Exception) {
                AppLogger.e(tag, "Registration exception", e)
                Result.failure(e)
            }
        }
    }
}
