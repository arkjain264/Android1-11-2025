package com.example.byosync_merchant.merchant.models


data class Merchant(
    val merchantName: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phoneNumber: String,
    val role: String = "MERCHANT",
    val gstNumber: String,
    val address: Address,
    val deviceId: String = "",
    val deviceName: String = "",
    val upiId: String = ""
)


data class MerchantRegisterResponse(
    val statusCode: Int,
    val data: MerchantDataWrapper,
    val message: String,
    val success: Boolean
)

data class MerchantDataWrapper(
    val newMerchant: MerchantData,
    val newDevice: DeviceData
)

data class MerchantData(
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
    val address: Address,
    val profilePic: String,
    val devices: List<String>,
    val emailVerified: Boolean,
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

data class Address(
    val address1: String,
    val address2: String?,
    val city: String,
    val state: String,
    val pincode: String
)

