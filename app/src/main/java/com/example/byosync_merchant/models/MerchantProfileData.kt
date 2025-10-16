package com.example.byosync_merchant.models

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialInfo

data class MerchantProfileResponse(
    @SerializedName("statusCode") val statusCode: Int,
    @SerializedName("data") val data: MerchantProfileData,
    @SerializedName("message") val message: String
)

data class MerchantProfileData(
    @SerializedName("address") val address: List<String>,
    @SerializedName("_id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("firstName") val firstName: String,
    @SerializedName("lastName") val lastName: String,
    @SerializedName("phoneNumber") val phoneNumber: String,
    @SerializedName("pattern") val pattern: List<String>,
    @SerializedName("profilePic") val profilePic: String,
    @SerializedName("devices") val devices: List<String>,
    @SerializedName("faceId") val faceId: List<String>,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String,
    @SerializedName("__v") val v: Int,
    @SerializedName("isMerchant") val isMerchant: Boolean,
    @SerializedName("emailVerified") val emailVerified: Boolean,
    @SerializedName("merchantName") val merchantName: String,
    @SerializedName("gstNumber") val gstNumber : String

)
