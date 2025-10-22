package com.example.byosync_merchant.merchant.models

import com.google.gson.annotations.SerializedName

/**
 * Contains request and response models for all PATCH/POST operations
 * related to merchant profile updates and email verification.
 */

// 1️⃣ Change Profile Picture
data class ChangeProfilePicRequest(
    @SerializedName("profilePicUrl") val profilePicUrl: String
)

data class ChangeProfilePicResponse(
    @SerializedName("statusCode") val statusCode: Int,
    @SerializedName("data") val data: Map<String, Any>?, // ✅ empty object or null
    @SerializedName("message") val message: String
)


// 2️⃣ Change Merchant Details (first name, last name, email)
data class ChangeMerchantDetailsRequest(
    @SerializedName("firstName") val firstName: String,
    @SerializedName("lastName") val lastName: String,
    @SerializedName("email") val email: String
)

// 3️⃣ Send Email OTP (trigger sending OTP to email)
data class SendEmailOtpRequest(
    @SerializedName("email") val email: String
)

// 4️⃣ Verify Email OTP (user enters the OTP received)
data class VerifyEmailOtpRequest(
    @SerializedName("otp") val otp: String
)

// 5️⃣ Generic success message response
data class MessageResponse(
    @SerializedName("message") val message: String
)
