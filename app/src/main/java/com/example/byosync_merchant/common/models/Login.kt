package com.example.byosync_merchant.common.models


data class LoginRequest(
    val name: String,
    val deviceId: String = "123456" // default device ID
)
