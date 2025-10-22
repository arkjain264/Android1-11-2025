package com.example.byosync_merchant.merchant.models


data class LoginRequest(
    val name: String,
    val deviceId: String = "123456s" // default device ID
)
