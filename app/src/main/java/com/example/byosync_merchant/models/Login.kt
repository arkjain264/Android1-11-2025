package com.example.byosync_merchant.models


data class LoginRequest(
    val name: String,
    val deviceId: String = "123456z" // default device ID
)
