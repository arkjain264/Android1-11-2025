package com.example.byosync_merchant.retro

import com.example.byosync_merchant.models.Merchant
import com.example.byosync_merchant.models.MerchantRegisterResponse
import com.example.byosync_merchant.models.OtpVerify
import com.example.byosync_merchant.models.Phone
import com.example.byosync_merchant.models.PhoneResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.HeaderMap
import retrofit2.http.POST

interface ApiService {
    // Merchant
    @POST("api/v1/users/merchantRegister")
    suspend fun createMerchant(
        @Body merchant: Merchant,
        @HeaderMap headers: Map<String, String>
    ): Response<MerchantRegisterResponse>

    // Phone OTP
    @POST("api/v1/users/phoneOTP")
    suspend fun requestOtp(@Body phone: Phone): Response<PhoneResponse>

    @POST("api/v1/users/verifyotp")
    suspend fun verifyOtp(@Body otpVerify: OtpVerify): Response<PhoneResponse>
}