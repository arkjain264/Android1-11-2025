package com.example.byosync_merchant.user.models



data class UserRegistrationResponse(
    val statusCode: Int,
    val data: RegistrationData,
    val message: String
)

data class RegistrationData(
    val newUser: NewUser,
    val newDevice: NewDevice
)

data class NewUser(
    val email: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val pattern: List<String>,
    val salt: String,
    val faceToken: String,
    val isMerchant: Boolean,
    val profilePic: String,
    val devices: List<String>,
    val emailVerified: Boolean,
    val _id: String,
    val faceId: List<String>,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int
)

data class NewDevice(
    val deviceId: String,
    val deviceName: String,
    val user: String,
    val isPrimary: Boolean,
    val _id: String,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int,
    val token: String
)
