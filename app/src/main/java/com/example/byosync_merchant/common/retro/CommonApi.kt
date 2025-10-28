package com.example.byosync_merchant.common.retro


import com.example.byosync_merchant.common.models.ChangePrimaryDeviceOrUnlinkDevice
import com.example.byosync_merchant.common.models.ChangePrimaryDeviceOrUnlinkDeviceResponse
import com.example.byosync_merchant.common.models.DeviceResponse
import com.example.byosync_merchant.common.models.LoginRequest
import com.example.byosync_merchant.common.models.OtpVerify
import com.example.byosync_merchant.common.models.Phone
import com.example.byosync_merchant.common.models.PhoneResponse
import com.example.byosync_merchant.common.models.ChangeProfileDetailsRequest
import com.example.byosync_merchant.common.models.ChangeProfilePicRequest
import com.example.byosync_merchant.common.models.ChangeProfilePicResponse
import com.example.byosync_merchant.merchant.models.GenericMessageResponse
import com.example.byosync_merchant.merchant.models.MerchantProfileResponse
import com.example.byosync_merchant.merchant.models.MerchantRegisterResponse
import com.example.byosync_merchant.common.models.MessageResponse
import com.example.byosync_merchant.common.models.ReconsReportResponse
import com.example.byosync_merchant.common.models.SendEmailOtpRequest
import com.example.byosync_merchant.common.models.VerifyEmailOtpRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface CommonApiService {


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
        @Body body: ChangeProfileDetailsRequest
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



//    Transaction API
@GET("api/v1/recons/daily-report")
suspend fun getDailyReport(
    @Query("date") date: String,
    @Query("type") type: String
): Response<ResponseBody>

    @GET("api/v1/recons/monthly-report")
    suspend fun getMonthlyReport(
        @Query("month") month: String,
        @Query("year") year: String,
        @Query("type") type: String
    ): Response<ResponseBody>

    @GET("api/v1/recons/custom-report")
    suspend fun getCustomReport(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("type") type: String
    ): Response<ResponseBody>
}
