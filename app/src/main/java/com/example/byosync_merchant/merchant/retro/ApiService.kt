package com.example.byosync_merchant.merchant.retro

import com.example.byosync_merchant.merchant.models.MerchantRegisterResponse
import retrofit2.Response
import retrofit2.http.*

interface MerchantApiService {

    // -------------------------------------
    // Merchant Registration & Profile APIs
    // -------------------------------------

    @POST("api/v1/users/merchant-register")
    suspend fun createMerchant(
        @Body body: com.google.gson.JsonObject,
        @HeaderMap headers: Map<String, String>
    ): Response<MerchantRegisterResponse>


}