package com.example.byosync_merchant.user.models

data class UserProfileResponse(
    val statusCode: Int,
    val data: UserProfileData,
    val message: String,
    val success: Boolean
)

data class UserProfileData(
    val address: UserAddress? = null,
    val _id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val pattern: List<String> = emptyList(),
    val profilePic: String? = null,
    val devices: List<String> = emptyList(),
    val faceId: List<String> = emptyList(),
    val createdAt: String,
    val updatedAt: String,
    val __v: Int,
    val emailVerified: Boolean,
    val role: String,
    val faceToken: String? = null,
    val salt: String? = null
)

data class UserAddress(
    val address1: String? = "",
    val address2: String? = "",
    val city: String? = "",
    val state: String? = "",
    val pincode: String? = ""
)
