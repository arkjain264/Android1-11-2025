package com.example.byosync_merchant.models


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
    val deviceId: String = "1234s",   // static for now
    val deviceName: String = "s25"      // static for now
)

data class MerchantRegisterResponse(
    val statusCode: Int,
    val data: MerchantData,
    val message: String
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

data class Address(
    val address1: String,
    val address2: String?,
    val city: String,
    val state: String,
    val pincode: String
)
