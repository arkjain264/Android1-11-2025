package com.example.byosync_merchant.merchant.models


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

data class Merchant(
    val merchantName: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phoneNumber: String,
    val isMerchant: Boolean,
    val gstNumber: String,
    val address: Address,
    val deviceId: String = "1237as3sadakk6ds2227a",   // static for now
    val deviceName: String = "s609"      // static for now
)

data class MerchantRegisterResponse(
    val statusCode: Int,
    val data: MerchantDataWrapper,
    val message: String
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
    val isMerchant: Boolean,
    val gstNumber: String,
    val address: Address,
    val profilePic: String,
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

data class Address(
    val address1: String,
    val address2: String?,
    val city: String,
    val state: String,
    val pincode: String
)

