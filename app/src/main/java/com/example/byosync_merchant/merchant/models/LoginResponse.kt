package com.example.byosync_merchant.merchant.models

data class LoginResponse(
    val `data`: Data,
    val message: String,
    val statusCode: Int
)

data class Data(
    val device: Device,
    val user: User
)

data class Device(
    val __v: Int,
    val _id: String,
    val createdAt: String,
    val deviceId: String,
    val deviceName: String,
    val isPrimary: Boolean,
    val token: String,
    val updatedAt: String,
    val user: String
)

data class User(
    val __v: Int,
    val _id: String,
    val address: List<Any?>,
    val createdAt: String,
    val devices: List<Device>,
    val email: String,
    val emailVerified: Boolean,
    val faceId: List<Any?>,
    val firstName: String,
    val isMerchant: Boolean,
    val lastName: String,
    val pattern: List<Any?>,
    val phoneNumber: String,
    val profilePic: String,
    val updatedAt: String
)