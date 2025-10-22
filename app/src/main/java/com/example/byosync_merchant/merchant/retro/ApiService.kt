package com.example.byosync_merchant.merchant.retro

import MerchantProfileResponse
import com.example.byosync_merchant.merchant.models.ChangeMerchantDetailsRequest
import com.example.byosync_merchant.merchant.models.ChangePrimaryDeviceOrUnlinkDevice
import com.example.byosync_merchant.merchant.models.ChangePrimaryDeviceOrUnlinkDeviceResponse
import com.example.byosync_merchant.merchant.models.ChangeProfilePicRequest
import com.example.byosync_merchant.merchant.models.ChangeProfilePicResponse
import com.example.byosync_merchant.merchant.models.DeviceResponse
import com.example.byosync_merchant.merchant.models.GenericMessageResponse
import com.example.byosync_merchant.merchant.models.LoginRequest
import com.example.byosync_merchant.merchant.models.Merchant
import com.example.byosync_merchant.merchant.models.MerchantRegisterResponse
import com.example.byosync_merchant.merchant.models.MessageResponse
import com.example.byosync_merchant.merchant.models.OtpVerify
import com.example.byosync_merchant.merchant.models.Phone
import com.example.byosync_merchant.merchant.models.PhoneResponse
import com.example.byosync_merchant.merchant.models.SendEmailOtpRequest
import com.example.byosync_merchant.merchant.models.VerifyEmailOtpRequest
import retrofit2.Response
import retrofit2.http.*

interface MerchantApiService {

    // -------------------------------------
    // Merchant Registration & Profile APIs
    // -------------------------------------

    @POST("api/v1/users/merchant-register")
    suspend fun createMerchant(
        @Body merchant: Merchant,
        @HeaderMap headers: Map<String, String>
    ): Response<MerchantRegisterResponse>

    @GET("/api/v1/users/get-user-link-devices")
    suspend fun getUserDevices(): Response<DeviceResponse>

    @GET("/api/v1/users/get-user-data")
    suspend fun getUserData(): Response<MerchantProfileResponse>


    // -------------------------------------
    // Phone OTP APIs
    // -------------------------------------

    @POST("api/v1/users/phone-otp")
    suspend fun requestOtp(@Body phone: Phone): Response<PhoneResponse>

    @POST("api/v1/users/verify-otp")
    suspend fun verifyOtp(@Body otpVerify: OtpVerify): Response<PhoneResponse>


    // -------------------------------------
    // Profile Management APIs
    // -------------------------------------

    // 1️⃣ Change Profile Picture
    @PATCH("/api/v1/users/change-profile-pic")
    suspend fun changeProfilePic(
        @Body body: ChangeProfilePicRequest
    ): Response<ChangeProfilePicResponse>

    // 2️⃣ Change Merchant Details (first name, last name, email)
    @PATCH("/api/v1/users/change-details")
    suspend fun changeMerchantDetails(
        @Body body: ChangeMerchantDetailsRequest
    ): Response<MerchantProfileResponse>

    // 3️⃣ Send Email OTP (when email is changed)
    @POST("/api/v1/users/send-email")
    suspend fun sendEmailOtp(
        @Body body: SendEmailOtpRequest
    ): Response<MessageResponse>

    // 4️⃣ Verify Email OTP
    @POST("/api/v1/users/email-otp-verification")
    suspend fun verifyEmailOtp(
        @Body body: VerifyEmailOtpRequest
    ): Response<MessageResponse>


    // -------------------------------------
    // Auth APIs
    // -------------------------------------

    // 🔐 Login
    @POST("/api/v1/users/login")
    suspend fun loginUser(
        @Body body: LoginRequest
    ): Response<MerchantRegisterResponse>

    // 🔒 Logout
    @POST("/api/v1/users/logout")
    suspend fun logoutUser(): Response<GenericMessageResponse>


    // -------------------------------------
    // Device Management APIs
    // -------------------------------------

    // 🧩 Unlink other devices (only from primary device)
    @POST("/api/v1/users/unlink-other-devices")
    suspend fun unlinkOtherDevices(
        @Body body: ChangePrimaryDeviceOrUnlinkDevice
    ): Response<ChangePrimaryDeviceOrUnlinkDeviceResponse>

    // 🔁 Change primary device (only from primary device)
    @POST("/api/v1/users/change-primary-devices")
    suspend fun changePrimaryDevice(
        @Body body: ChangePrimaryDeviceOrUnlinkDevice
    ): Response<ChangePrimaryDeviceOrUnlinkDeviceResponse>
}
