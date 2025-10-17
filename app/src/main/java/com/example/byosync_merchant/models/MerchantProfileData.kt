package com.example.byosync_merchant.models

import com.google.gson.annotations.SerializedName

data class MerchantProfileResponse(
    @SerializedName("statusCode") val statusCode: Int,
    @SerializedName("data") val data: MerchantProfileData,
    @SerializedName("message") val message: String
)

data class MerchantProfileData(
    @SerializedName("address") val address: MerchantAddress,
    @SerializedName("_id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("firstName") val firstName: String,
    @SerializedName("lastName") val lastName: String,
    @SerializedName("phoneNumber") val phoneNumber: String,
    @SerializedName("pattern") val pattern: List<String>,
    @SerializedName("profilePic") val profilePic: String,   // ✅ kept same as API
    @SerializedName("devices") val devices: List<String>,
    @SerializedName("faceId") val faceId: List<String>,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String,
    @SerializedName("__v") val v: Int,
    @SerializedName("emailVerified") val emailVerified: Boolean,
    @SerializedName("merchantName") val merchantName: String,
    @SerializedName("gstNumber") val gstNumber: String,
    @SerializedName("isMerchant") val isMerchant: Boolean
)

data class MerchantAddress(
    @SerializedName("address1") val address1: String,
    @SerializedName("address2") val address2: String,
    @SerializedName("city") val city: String,
    @SerializedName("state") val state: String,
    @SerializedName("pincode") val pincode: String
)
