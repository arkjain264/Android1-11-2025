package com.example.byosync_merchant.merchant.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.merchant.repository.PhoneOtpRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PhoneOtpUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentStage: Int = 1 // 1=phone, 2=otp
)

@HiltViewModel
class PhoneOtpViewModel @Inject constructor(
    private val repository: PhoneOtpRepository
) : ViewModel() {

    // --- STATE ---
    private val _uiState = MutableStateFlow(PhoneOtpUiState())
    val uiState = _uiState.asStateFlow()

    val phoneNumber = MutableStateFlow("")
    val otp = MutableStateFlow("")

    // One-time navigation event
    private val _navigationEvent = MutableSharedFlow<Unit>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    // --- USER INPUT ---
    fun onPhoneNumberChanged(number: String) {
        phoneNumber.value = number
    }

    fun onOtpChanged(otpCode: String) {
        otp.value = otpCode
    }

    // --- MAIN ACTIONS ---
    fun requestOtp() {
        val number = "+91${phoneNumber.value.trim()}"
        viewModelScope.launch {
            _uiState.value = PhoneOtpUiState(isLoading = true)
            val result = repository.requestOtp(number)
            result.onSuccess {
                _uiState.value = PhoneOtpUiState(currentStage = 2)
            }.onFailure { e ->
                _uiState.value = PhoneOtpUiState(error = e.message)
            }
        }
    }

    fun verifyOtp() {
        val otpCode = otp.value.trim()
        val number = "+91${phoneNumber.value.trim()}"

        if (otpCode.length != 6) {
            _uiState.value = _uiState.value.copy(error = "OTP must be 6 digits")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = repository.verifyOtp(number, otpCode)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(isLoading = false)
                _navigationEvent.emit(Unit)
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
