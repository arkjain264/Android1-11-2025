package com.example.byosync_merchant.retro

import com.example.byosync_merchant.models.DeviceResponse
import com.example.byosync_merchant.models.Merchant
import com.example.byosync_merchant.models.MerchantRegisterResponse
import com.example.byosync_merchant.models.OtpVerify
import com.example.byosync_merchant.models.Phone
import com.example.byosync_merchant.models.PhoneResponse
import com.example.byosync_merchant.models.MerchantProfileResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HeaderMap
import retrofit2.http.POST

interface ApiService {
    // Merchant
    @POST("api/v1/users/merchantRegister")
    suspend fun createMerchant(
        @Body merchant: Merchant,
        @HeaderMap headers: Map<String, String>
    ): Response<MerchantRegisterResponse>

//    Devices
    @GET("/api/v1/users/getUserDevices")
    suspend fun getUserDevices(): Response<DeviceResponse>

    @GET("/api/v1/users/getUserData")
    suspend fun getUserData(): Response<MerchantProfileResponse>

    // Phone OTP
    @POST("api/v1/users/phoneOTP")
    suspend fun requestOtp(@Body phone: Phone): Response<PhoneResponse>

    @POST("api/v1/users/verifyotp")
    suspend fun verifyOtp(@Body otpVerify: OtpVerify): Response<PhoneResponse>
}