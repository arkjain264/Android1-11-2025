package com.example.byosync_merchant.user.retro



import com.example.byosync_merchant.user.models.UserProfileResponse
import com.example.byosync_merchant.user.models.UserRegister
import com.example.byosync_merchant.user.models.UserRegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HeaderMap
import retrofit2.http.POST


interface UserApiService {


    // 🟢 Step 3: Register user after OTP verification
    @POST("api/v1/users/user-register")
    suspend fun createUser(
        @Body body: UserRegister,
        @HeaderMap headers: Map<String, String>
    ): Response<UserRegisterResponse>

    @GET("/api/v1/users/get-user-data")
    suspend fun getUserData(): Response<UserProfileResponse>


}
