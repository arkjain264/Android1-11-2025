package com.example.byosync_merchant.user.retro


import com.example.byosync_merchant.user.models.UserRegistrationRequest_User
import com.example.byosync_merchant.user.models.UserRegistrationResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface UserApi {
    @POST("user-register")
    suspend fun registerUser(
        @Header("signature") signature: String,
        @Header("timestamp") timestamp: String,
        @Body request: UserRegistrationRequest_User
    ): Response<UserRegistrationResponse>
}
