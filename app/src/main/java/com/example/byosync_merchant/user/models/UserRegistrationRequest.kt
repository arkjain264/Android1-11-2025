package com.example.byosync_merchant.user.models

data class UserRegistrationRequest_User(
    val firstName: String,
    val lastName: String,
    val email: String,
    val phoneNumber: String,
    val deviceId: String = "1237aqsdsjas902",
    val deviceName: String = "s3223"
)
