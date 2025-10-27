package com.example.byosync_merchant.merchant.models

import com.google.gson.annotations.SerializedName

// 🔹 Top-level response
data class MerchantProfileResponse(
    @SerializedName("statusCode") val statusCode: Int,
    @SerializedName("data") val data: MerchantProfileData,
    @SerializedName("message") val message: String,
    @SerializedName("success") val success: Boolean
)

// 🔹 Data payload
data class MerchantProfileData(
    @SerializedName("address") val address: MerchantAddress? = null,
    @SerializedName("_id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("firstName") val firstName: String,
    @SerializedName("lastName") val lastName: String,
    @SerializedName("phoneNumber") val phoneNumber: String,
    @SerializedName("pattern") val pattern: List<String> = emptyList(),
    @SerializedName("profilePic") val profilePic: String? = null,
    @SerializedName("devices") val devices: List<String> = emptyList(),
    @SerializedName("faceId") val faceId: List<String> = emptyList(),
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String,
    @SerializedName("__v") val v: Int = 0,
    @SerializedName("emailVerified") val emailVerified: Boolean,
    @SerializedName("role") val role: String,
    @SerializedName("faceToken") val faceToken: String? = null,
    @SerializedName("gstNumber") val gstNumber: String? = null,
    @SerializedName("merchantName") val merchantName: String? = null,

    // 🆕 Newly added fields from latest response
    @SerializedName("isMerchant") val isMerchant: Boolean = false,
    @SerializedName("salt") val salt: String? = null
)

// 🔹 Address structure
data class MerchantAddress(
    @SerializedName("address1") val address1: String? = "",
    @SerializedName("address2") val address2: String? = "",
    @SerializedName("city") val city: String? = "",
    @SerializedName("state") val state: String? = "",
    @SerializedName("pincode") val pincode: String? = ""
)
