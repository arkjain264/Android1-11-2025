package com.example.byosync_merchant.user.models


data class UserRegister(
    val firstName: String,
    val lastName: String,
    val email: String,
    val phoneNumber: String,
    val deviceId: String = "1237as3a6ds2227a",   // static for now
    val deviceName: String = "s229"      // static for now
)

data class UserRegisterResponse(
    val statusCode: Int,
    val data: UserDataWrapper,
    val message: String,
    val success: Boolean
)

data class UserDataWrapper(
    val newUser: UserData,
    val newDevice: DeviceData
)

data class UserData(
    val email: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val pattern: List<String>,
    val profilePic: String,
    val role : String,
    val devices: List<String>,
    val _id: String,
    val faceId: List<String>,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int
)

data class DeviceData(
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
