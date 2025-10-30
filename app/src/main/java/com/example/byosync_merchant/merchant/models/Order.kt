package com.example.byosync_merchant.merchant.models

import com.google.gson.annotations.SerializedName

data class CreateOrderRequest(
    @SerializedName("merchantId")
    val merchantId: String,

    @SerializedName("payerDevice")
    val payerDevice: String = "68fbb6a10a410c2c017a4c71",

    @SerializedName("amount")
    val amount: Double,

    @SerializedName("currency")
    val currency: String,

    @SerializedName("user")
    val userId: String = "68e764416b64c06ed92ba908"
)


data class CreateOrderResponse(
    @SerializedName("statusCode")
    val statusCode: Int,

    @SerializedName("data")
    val data: OrderData? = null,

    @SerializedName("message")
    val message: String,

    @SerializedName("success")
    val success: Boolean
)

data class OrderData(
    @SerializedName("merchantId")
    val merchantId: String,

    @SerializedName("amount")
    val amount: Double,

    @SerializedName("currency")
    val currency: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("user")
    val user: String,

    @SerializedName("payerDevice")
    val payerDevice: String,

    @SerializedName("_id")
    val orderId: String,

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("updatedAt")
    val updatedAt: String,

    @SerializedName("__v")
    val v: Int
)


