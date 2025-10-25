package com.example.byosync_merchant.merchant.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.common.logging.AppLogger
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

    private val _uiState = MutableStateFlow(PhoneOtpUiState())
    val uiState = _uiState.asStateFlow()

    val phoneNumber = MutableStateFlow("")
    val otp = MutableStateFlow("")

    private val _navigationEvent = MutableSharedFlow<Unit>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    private val tag = "PhoneOtpVM"

    fun onPhoneNumberChanged(number: String) {
        phoneNumber.value = number
        AppLogger.d(tag, "Phone number input changed: ${number.takeLast(4).padStart(number.length, '*')}")
    }

    fun onOtpChanged(otpCode: String) {
        otp.value = otpCode
        AppLogger.d(tag, "OTP input changed (len=${otpCode.length})")
    }

    fun requestOtp() {
        val number = "+91${phoneNumber.value.trim()}"
        AppLogger.api(tag, "/otp/request", "number=$number", "Started")
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            _uiState.value = PhoneOtpUiState(isLoading = true)
            val result = repository.requestOtp(number)
            result.onSuccess {
                val time = System.currentTimeMillis() - start
                AppLogger.api(tag, "/otp/request", null, "OTP sent successfully", time)
                _uiState.value = PhoneOtpUiState(currentStage = 2)
            }.onFailure { e ->
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "OTP request failed in ${time}ms", e)
                _uiState.value = PhoneOtpUiState(error = e.message)
            }
        }
    }

    fun verifyOtp() {
        val otpCode = otp.value.trim()
        val number = "+91${phoneNumber.value.trim()}"

        if (otpCode.length != 6) {
            AppLogger.d(tag, "Invalid OTP length (${otpCode.length}) — skipping verification")
            _uiState.value = _uiState.value.copy(error = "OTP must be 6 digits")
            return
        }

        viewModelScope.launch {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/otp/verify", "number=$number, otp=******", "Started")
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = repository.verifyOtp(number, otpCode)
            result.onSuccess {
                val time = System.currentTimeMillis() - start
                AppLogger.api(tag, "/otp/verify", null, "OTP verified successfully", time)
                _uiState.value = _uiState.value.copy(isLoading = false)
                _navigationEvent.emit(Unit)
            }.onFailure { e ->
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "OTP verification failed in ${time}ms", e)
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun clearError() {
        AppLogger.d(tag, "Clearing OTP error state")
        _uiState.value = _uiState.value.copy(error = null)
    }
}

