package com.example.byosync_merchant.merchant.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.common.InformationStore
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.models.CreateOrderRequest
import com.example.byosync_merchant.merchant.repository.CreateOrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class CreateOrderState {
    object Idle : CreateOrderState()
    object Loading : CreateOrderState()
    data class Success(val message: String) : CreateOrderState()
    data class Error(val error: String) : CreateOrderState()
}

@HiltViewModel
class CreateOrderViewModel @Inject constructor(
    private val repository: CreateOrderRepository,
    private val informationStore: InformationStore,        // ✅ Injected
) : ViewModel() {
    private val TAG = "CreateOrderVM"


    private val _state = MutableStateFlow<CreateOrderState>(CreateOrderState.Idle)
    val state = _state.asStateFlow()

    private val _currentUserMongoId = MutableStateFlow<String?>(null)
    val currentUserMongoId: StateFlow<String?> = _currentUserMongoId.asStateFlow()

    init {
        // ✅ Collect userMongoId reactively from DataStore
        viewModelScope.launch {
            informationStore.userMongoId.collect { id ->
                _currentUserMongoId.value = id
                AppLogger.d(TAG, "Loaded current user Mongo _id: $id")
            }
        }
    }




    fun createOrder( amount: Double, currency: String) {
        viewModelScope.launch {
            _state.value = CreateOrderState.Loading

            val userMongoId = currentUserMongoId.value
            if (userMongoId.isNullOrEmpty()) {
                _state.value = CreateOrderState.Error("User ID not found in DeviceStore")
                AppLogger.api(TAG, "UserMongoId is null → aborting createOrder()")
                return@launch
            }

            _state.value = CreateOrderState.Loading
            AppLogger.api(TAG, "Initiating createOrder() call with merchantId=$userMongoId")




            val request = CreateOrderRequest(
                merchantId = userMongoId,
                amount = amount,
                currency = currency
            )

            val result = repository.createOrder(request)
            result
                .onSuccess { message ->
                    _state.value = CreateOrderState.Success(message)
                    AppLogger.api("CreateOrderVM", "Order created successfully", message)
                }
                .onFailure { e ->
                    _state.value = CreateOrderState.Error(e.message ?: "Unknown error")
                    AppLogger.api("CreateOrderVM", "Order creation failed", e.message ?: "Error")
                }
        }
    }
    fun resetState() {
        _state.value = CreateOrderState.Idle
        AppLogger.d(TAG, "[STATE] Reset to Idle")
    }
}
