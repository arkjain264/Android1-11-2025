package com.example.byosync_merchant.user.retro



import com.example.byosync_merchant.user.models.NewUser
import com.example.byosync_merchant.user.models.OtpVerify
import com.example.byosync_merchant.user.models.PhoneOtpRequest
import com.example.byosync_merchant.user.models.PhoneOtpResponse_User
import com.example.byosync_merchant.user.models.UserRegistrationRequest_User
import com.example.byosync_merchant.user.models.UserRegistrationResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HeaderMap
import retrofit2.http.POST
import retrofit2.http.Path


interface UserApiService {

    // 🟣 Step 1: Request OTP for phone verification
    @POST("api/v1/users/phone-otp")
    suspend fun requestOtp(
        @Body phoneOtpRequest: PhoneOtpRequest
    ): Response<PhoneOtpResponse_User>

    // 🟡 Step 2: Verify the received OTP
    @POST("api/v1/users/verify-otp")
    suspend fun verifyOtp(
        @Body otpVerify: OtpVerify
    ): Response<PhoneOtpResponse_User>

    // 🟢 Step 3: Register user after OTP verification
    @POST("api/v1/users/user-register")
    suspend fun createUserRegister(
        @Body userRequest: UserRegistrationRequest_User,
        @HeaderMap headers: Map<String, String> = emptyMap()
    ): Response<UserRegistrationResponse>

    @GET("api/v1/users/profile/{userId}")
    suspend fun getUserProfile(
        @Path("userId") userId: String,
        @HeaderMap headers: Map<String, String> = emptyMap()
    ): Response<NewUser>
}
