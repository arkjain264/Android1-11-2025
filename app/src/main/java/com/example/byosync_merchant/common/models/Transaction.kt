package com.example.byosync_merchant.common.models


import com.google.gson.*
import java.lang.reflect.Type

data class ReconsReportResponse(
    val statusCode: Int,
    val data: List<ReconsTransaction>,
    val message: String
) {
    // Derived fields — computed on demand
    val totalAmount: Double
        get() = data.sumOf { it.amount }

    val totalCount: Int
        get() = data.size

    val totalSuccessful: Int
        get() = data.count { it.status.equals("SUCCESS", ignoreCase = true) }
}


// Update your ReconsTransaction model
data class ReconsTransaction(
    val _id: String,
    val merchantId: String,  // ✅ Change to String
    val merchantName: String? = null,  // ✅ Optional for when object is returned
    val amount: Double,
    val currency: String,
    val status: String,
    val user: UserInfo,
    val payerDevice: String,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int = 0,
    val transactionRef: String = "",
    var transactionType: TransactionType = TransactionType.UNKNOWN
)

// Remove MerchantInfo data class or keep it separate if needed elsewhere

data class MerchantInfo(
    val _id: String,
    val merchantName: String
)

data class UserInfo(
    val _id: String,
    val firstName: String,
    val lastName: String
)

enum class TransactionType {
    CREDIT,
    DEBIT,
    UNKNOWN
}


sealed class ReconsUiState {
    object Idle : ReconsUiState()
    object Loading : ReconsUiState()

    data class Success(
        val data: List<ReconsTransaction>,
        val totalAmount: Double,
        val totalCount: Int,
        val totalSuccessful: Int
    ) : ReconsUiState()

    data class Downloaded(val filePath: String) : ReconsUiState()
    data class Error(val message: String) : ReconsUiState()
}





class MerchantInfoDeserializer : JsonDeserializer<MerchantInfo> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): MerchantInfo {
        return if (json.isJsonPrimitive) {
            // merchantId is just a string ID
            MerchantInfo(_id = json.asString, merchantName = "")
        } else {
            // merchantId is an object { _id, merchantName }
            val obj = json.asJsonObject
            MerchantInfo(
                _id = obj["_id"]?.asString ?: "",
                merchantName = obj["merchantName"]?.asString ?: ""
            )
        }
    }
}



