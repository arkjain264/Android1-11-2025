package com.example.byosync_merchant.common.models


data class LoginRequest(
    val name: String,
    val deviceId: String // default device ID
)


data class LoginResponse(
    val statusCode: Int,
    val data: LoginData,
    val message: String,
    val success: Boolean
)

data class LoginData(
    val user: LoginUser,
    val device: LoginDevice
)

data class LoginUser(
    val address: Address,
    val _id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val pattern: List<String>,
    val salt: String,
    val faceToken: String,
    val role: String,
    val merchantName: String,
    val gstNumber: String,
    val profilePic: String,
    val devices: List<String>,
    val emailVerified: Boolean,
    val faceId: List<String>,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int
)


data class LoginDevice(
    val _id: String,
    val deviceId: String,
    val deviceName: String,
    val user: String,
    val isPrimary: Boolean,
    val createdAt: String,
    val updatedAt: String?,
    val __v: Int?,
    val token: String
)

data class Address(
    val address1: String?,
    val address2: String?,
    val city: String?,
    val state: String?,
    val pincode: String?
)

