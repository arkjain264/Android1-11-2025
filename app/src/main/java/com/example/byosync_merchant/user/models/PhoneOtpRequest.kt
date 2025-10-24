package com.example.byosync_merchant.user.models


data class PhoneOtpRequest(
    val number: String
)

data class OtpVerify(
    val otp : String,
    val number : String
)
