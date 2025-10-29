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
