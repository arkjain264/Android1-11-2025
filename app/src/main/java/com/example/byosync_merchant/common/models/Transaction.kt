package com.example.byosync_merchant.common.models


data class ReconsReportResponse(
    val statusCode: Int,
    val data: List<ReconsTransaction>,
    val message: String
)

data class ReconsTransaction(
    val _id: String,
    val merchantId: MerchantInfo,
    val amount: Double,
    val currency: String,
    val status: String,
    val user: UserInfo,
    val payerDevice: String,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int,
    val transactionRef: String,

    // 👇 Derived field (not from backend)
    var transactionType: TransactionType = TransactionType.UNKNOWN
)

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
    data class Success(val data: List<ReconsTransaction>) : ReconsUiState()
    data class Downloaded(val filePath: String) : ReconsUiState()
    data class Error(val message: String) : ReconsUiState()
}


