package com.example.byosync_merchant.merchant

import com.example.byosync_merchant.common.models.MerchantInfo
import com.example.byosync_merchant.common.models.ReconsTransaction
import com.example.byosync_merchant.common.models.UserInfo
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import java.lang.reflect.Type

class ReconsTransactionDeserializer : JsonDeserializer<ReconsTransaction> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): ReconsTransaction {
        val obj = json.asJsonObject

        // Handle merchantId as either String or Object
        val merchantIdElement = obj.get("merchantId")
        val merchantId: String
        val merchantName: String?

        if (merchantIdElement.isJsonObject) {
            val merchantObj = merchantIdElement.asJsonObject
            merchantId = merchantObj.get("_id").asString
            merchantName = merchantObj.get("merchantName")?.asString
        } else {
            merchantId = merchantIdElement.asString
            merchantName = null
        }

        // Parse user
        val userObj = obj.getAsJsonObject("user")
        val user = UserInfo(
            _id = userObj.get("_id").asString,
            firstName = userObj.get("firstName").asString,
            lastName = userObj.get("lastName").asString
        )

        return ReconsTransaction(
            _id = obj.get("_id").asString,
            merchantId = merchantId,
            merchantName = merchantName,
            amount = obj.get("amount").asDouble,
            currency = obj.get("currency").asString,
            status = obj.get("status").asString,
            user = user,
            payerDevice = obj.get("payerDevice").asString,
            createdAt = obj.get("createdAt").asString,
            updatedAt = obj.get("updatedAt").asString,
            __v = obj.get("__v")?.asInt ?: 0,
            transactionRef = obj.get("transactionRef")?.asString ?: ""
        )
    }
}