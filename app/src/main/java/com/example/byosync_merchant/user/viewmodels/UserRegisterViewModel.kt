
package com.example.byosync_merchant.user.viewmodels

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.utils.DeviceUtils
import com.example.byosync_merchant.user.models.UserRegister
import com.example.byosync_merchant.user.repository.UserRegistrationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegistrationState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class UserRegisterViewModel @Inject constructor(
    private val repository: UserRegistrationRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val TAG = "UserRegisterVM"

    private val _state = MutableStateFlow(RegistrationState())
    val state: StateFlow<RegistrationState> = _state

    fun registerUser(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String
    ) {
        viewModelScope.launch {
            AppLogger.i(TAG, "Starting user registration")
            _state.value = RegistrationState(isLoading = true)

            val deviceId = DeviceUtils.getDeviceId(context)
            val deviceName = DeviceUtils.getDeviceName()


            try {
                val user = UserRegister(
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    phoneNumber = phoneNumber,
                    deviceId = deviceId,
                    deviceName = deviceName
                )

                val result = repository.registerUser(user)

                if (result.isSuccess) {
                    val body = result.getOrNull()
                    _state.value = RegistrationState(
                        isSuccess = true,
                        successMessage = body?.message ?: "Registration successful"
                    )
                    AppLogger.api(TAG, "/users/user-register", null, "✅ Registration successful")
                } else {
                    val errorMsg = result.exceptionOrNull()?.message ?: "Unknown error"
                    _state.value = RegistrationState(errorMessage = errorMsg)
                    AppLogger.e(TAG, "❌ Registration failed: $errorMsg")
                }
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Network error"
                _state.value = RegistrationState(errorMessage = "Network error: $msg")
                AppLogger.e(TAG, "💥 Exception during registration", e)
            }
        }
    }

    fun resetState() {
        _state.value = RegistrationState()
        AppLogger.i(TAG, "State reset to default")
    }
}


