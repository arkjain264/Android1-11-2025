package com.example.byosync_merchant.common.models

data class Phone(
    val number : String
)

data class PhoneResponse(
    val message: String
)

data class OtpVerify(
    val otp : String,
    val number : String
)

