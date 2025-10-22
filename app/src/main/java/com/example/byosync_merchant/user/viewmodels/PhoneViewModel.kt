package com.example.byosync_merchant.user.viewmodels


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.util.Log
import com.example.byosync_merchant.user.models.OtpVerify
import com.example.byosync_merchant.user.models.PhoneOtpRequest
import com.example.byosync_merchant.user.retro.UserApiService
import javax.inject.Inject

@HiltViewModel
class PhoneViewModel @Inject constructor(
    private val api: UserApiService
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    private val _otpSent = MutableStateFlow(false)
    val otpSent: StateFlow<Boolean> get() = _otpSent

    private val _otpVerified = MutableStateFlow(false)
    val otpVerified: StateFlow<Boolean> get() = _otpVerified

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage

    private val _serverMessage = MutableStateFlow<String?>(null)
    val serverMessage: StateFlow<String?> get() = _serverMessage

    /** ✅ Step 1: Request OTP */
    fun sendOtp(phone: String) {
        val fullNumber = if (phone.startsWith("+91")) phone else "+91$phone"

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = api.requestOtp(PhoneOtpRequest(number = fullNumber))
                if (response.isSuccessful) {
                    _otpSent.value = true
                    _serverMessage.value = response.body()?.message ?: "OTP sent successfully"
                    Log.d("API_CALL", " OTP sent to $fullNumber")
                } else {
                    _errorMessage.value = "Failed to send OTP: ${response.message()}"
                    Log.e("API_CALL", " OTP send failed: ${response.code()}")
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.localizedMessage}"
                Log.e("API_CALL", " Exception: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**  Step 2: Verify OTP */
    fun verifyOtp(phone: String, otp: String) {
        val fullNumber = if (phone.startsWith("+91")) phone else "+91$phone"

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = api.verifyOtp(OtpVerify(otp = otp, number = fullNumber))
                if (response.isSuccessful) {
                    _otpVerified.value = true
                    _serverMessage.value = response.body()?.message ?: "OTP verified successfully"
                    Log.d("API_CALL", " OTP verified for $fullNumber")
                } else {
                    _errorMessage.value = "Verification failed: ${response.message()}"
                    Log.e("API_CALL", " OTP verify failed: ${response.code()}")
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.localizedMessage}"
                Log.e("API_CALL", " Exception: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }
    fun resetOtpState() {
        _otpVerified.value = false
    }

}
