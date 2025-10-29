package com.example.byosync_merchant.merchant.repository

import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.models.CreateOrderRequest
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import javax.inject.Inject

class CreateOrderRepository @Inject constructor(
    private val apiService: MerchantApiService
) {
    suspend fun createOrder(orderRequest: CreateOrderRequest): Result<String> {
        return try {
            AppLogger.api("CreateOrderRepository", "Requesting order creation", orderRequest.toString())
            val response = apiService.createOrder(orderRequest)

            if (response.isSuccessful) {
                AppLogger.api("CreateOrderRepository", "Order created successfully", response.body().toString())
                Result.success(response.body()?.toString() ?: "Order created successfully")
            } else {
                val errorBody = response.errorBody()?.string()
                AppLogger.api("CreateOrderRepository", "Order creation failed", errorBody ?: "Unknown error")
                Result.failure(Exception("Error creating order: ${response.code()}"))
            }
        } catch (e: Exception) {
            AppLogger.api("CreateOrderRepository", "Exception", e.message ?: "Unknown exception")
            Result.failure(e)
        }
    }
}
