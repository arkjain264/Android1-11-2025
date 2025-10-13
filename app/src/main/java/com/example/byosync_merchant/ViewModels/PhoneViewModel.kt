package com.example.byosync_merchant.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.models.*
import com.example.byosync_merchant.retro.ApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

/**
 * Represents all the state for the Phone/OTP screen.
 * Using a single data class prevents impossible states (e.g., being in a loading
 * state and an error state simultaneously).
 */
data class PhoneOtpUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentStage: Int = 1 // 1=phone, 2=otp
)

@HiltViewModel
class PhoneOtpViewModel @Inject constructor(private val api: ApiService) : ViewModel() {

    // --- STATE ---

    // UI state holder for loading, errors, and screen stage.
    private val _uiState = MutableStateFlow(PhoneOtpUiState())
    val uiState = _uiState.asStateFlow()

    // Separate state for user input fields.
    val phoneNumber = MutableStateFlow("")
    val otp = MutableStateFlow("")

    // --- EVENTS ---

    // A SharedFlow for one-time events like navigation.
    // This prevents re-navigation on screen rotation.
    private val _navigationEvent = MutableSharedFlow<Unit>()
    val navigationEvent = _navigationEvent.asSharedFlow()


    // --- USER ACTIONS ---

    fun onPhoneNumberChanged(number: String) {
        phoneNumber.value = number
    }

    fun onOtpChanged(otpCode: String) {
        otp.value = otpCode
    }

    fun requestOtp() {
        val number = "+91${phoneNumber.value.trim()}"
        viewModelScope.launch {
            // Set loading state
            _uiState.value = PhoneOtpUiState(isLoading = true)
            try {
                val response = api.requestOtp(Phone(number))
                if (response.isSuccessful) {
                    // On success, move to the OTP stage
                    _uiState.value = PhoneOtpUiState(currentStage = 2)
                } else {
                    val errorMessage = response.errorBody()?.string() ?: "Failed to send OTP"
                    _uiState.value = PhoneOtpUiState(error = errorMessage)
                }
            } catch (e: IOException) {
                _uiState.value = PhoneOtpUiState(error = "Network Error: Please check your connection.")
            } catch (e: HttpException) {
                _uiState.value = PhoneOtpUiState(error = "Server Error: Please try again later.")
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
            // Set loading state, preserving the current stage
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val response = api.verifyOtp(OtpVerify(otpCode, number))
                if (response.isSuccessful) {
                    // On success, stop loading and send a navigation event
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    _navigationEvent.emit(Unit)
                } else {
                    val errorMessage = response.errorBody()?.string() ?: "Invalid OTP"
                    _uiState.value = _uiState.value.copy(isLoading = false, error = errorMessage)
                }
            } catch (e: IOException) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "Network Error")
            } catch (e: HttpException) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "Server Error")
            }
        }
    }

    /**
     * Call this from the UI to consume an error message after it has been shown.
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}