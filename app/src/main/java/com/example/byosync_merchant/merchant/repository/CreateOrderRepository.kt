package com.example.byosync_merchant.merchant.repository

import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.models.CreateOrderRequest
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import org.json.JSONObject
import javax.inject.Inject

class CreateOrderRepository @Inject constructor(
    private val apiService: MerchantApiService
) {
    suspend fun createOrder(orderRequest: CreateOrderRequest): Result<String> {
        return try {
            AppLogger.api(
                "CreateOrderRepository",
                "Requesting order creation",
                orderRequest.toString()
            )
            val response = apiService.createOrder(orderRequest)

            if (response.isSuccessful) {
                val responseBody = response.body()
                val message = responseBody?.message ?: "Order created successfully"
                AppLogger.api("CreateOrderRepository", "Order creation success", message)
                Result.success(message)
            } else {
                // Parse backend error JSON safely
                val errorBody = response.errorBody()?.string()
                val parsedMessage = try {
                    JSONObject(errorBody ?: "{}").optString("message", "Unknown error")
                } catch (e: Exception) {
                    "Unknown error"
                }

                AppLogger.api("CreateOrderRepository", "Order creation failed", parsedMessage)
                Result.failure(Exception(parsedMessage)) // ✅ only message goes to ViewModel
            }
        } catch (e: Exception) {
            AppLogger.api("CreateOrderRepository", "Exception", e.message ?: "Unknown exception")
            Result.failure(e)
        }
    }
}