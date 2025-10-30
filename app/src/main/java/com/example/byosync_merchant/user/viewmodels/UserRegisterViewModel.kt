package com.example.byosync_merchant.user.viewmodels

import android.content.Context
import android.print.PrinterCapabilitiesInfo
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.SessionManager
import com.example.byosync_merchant.common.InformationStore
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.utils.DeviceUtils
import com.example.byosync_merchant.user.models.UserRegister
import com.example.byosync_merchant.user.repository.UserRegistrationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    data class Success(val message: String) : RegisterState()
    data class Error(val message: String) : RegisterState()
}

@HiltViewModel
class UserRegisterViewModel @Inject constructor(
    private val repository: UserRegistrationRepository,
    private val informationStore: InformationStore,                     // ✅ Add this line
    @ApplicationContext private val context: Context,
    private val sessionManager: SessionManager
    ) : ViewModel() {


    private val tag = "UserRegisterVM"

    // --- FORM FIELDS ---
    val firstName = MutableStateFlow("")
    val lastName = MutableStateFlow("")
    val email = MutableStateFlow("")
    val upiId = MutableStateFlow("")
    val phoneNumber = MutableStateFlow("")

    // --- VALIDATION ERRORS ---
    val emailError = MutableStateFlow<String?>(null)
    val upiError = MutableStateFlow<String?>(null)

    // --- STATE ---
    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState = _registerState.asStateFlow()

    // ============================================================
    // VALIDATION HELPERS
    // ============================================================

    fun onEmailChange(newEmail: String) {
        email.value = newEmail
        emailError.value = if (!newEmail.endsWith("@gmail.com") || newEmail.length <= 10)
            "Invalid email format" else null
    }

    fun onUpiChange(newUpi: String) {
        upiId.value = newUpi.trim()
        val upiRegex = Regex("^[a-zA-Z0-9._-]{2,256}@[a-zA-Z]{2,64}$")
        upiError.value = when {
            upiId.value.isBlank() -> "UPI ID cannot be empty"
            !upiId.value.contains("@") -> "Missing '@' in UPI ID"
            !upiId.value.matches(upiRegex) -> "Invalid UPI format (e.g. name@okaxis)"
            else -> null
        }
    }

    private fun validateForm(): Boolean {
        onEmailChange(email.value)
        onUpiChange(upiId.value)
        val valid = firstName.value.isNotBlank() &&
                lastName.value.isNotBlank() &&
                emailError.value == null &&
                upiError.value == null
        AppLogger.d(tag, "Form validation result: $valid")
        return valid
    }

    // ============================================================
    // REGISTER CALL — via Repository
    // ============================================================

    fun registerUser(firstName: String, lastName: String, email: String, phoneNumber: String, upiId: String) {
        this.firstName.value = firstName
        this.lastName.value = lastName
        this.email.value = email
        this.phoneNumber.value = phoneNumber
        this.upiId.value = upiId

        if (!validateForm()) {
            AppLogger.d(tag, "❌ Registration blocked — invalid inputs")
            _registerState.value = RegisterState.Error("Invalid form fields")
            return
        }

        _registerState.value = RegisterState.Loading
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/users/user-register", "Start", "Initiating registration")

            try {
                val deviceId = DeviceUtils.getDeviceId(context)
                val deviceName = DeviceUtils.getDeviceName()

                val user = UserRegister(
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    phoneNumber = phoneNumber,
                    upiId = upiId,
                    deviceId = deviceId,
                    deviceName = deviceName
                )

                val result = repository.registerUser(user)
                val duration = System.currentTimeMillis() - start

                result.onSuccess { resp ->
                    val newDeviceId = resp.data.newDevice._id     // ✅ assuming same structure as merchant
                    val userMongoId = resp.data.newDevice._id
                    val role = resp.data.newUser.role
                    viewModelScope.launch {
                        informationStore.saveDeviceMongoId(newDeviceId)
                        informationStore.saveUserMongoId(userMongoId)
                        sessionManager.saveUserRole(role)
                        sessionManager.markRegistered()
                        AppLogger.d(tag, "Saved Device/User IDs & Role → $role")

                    }
                    AppLogger.api(tag, "/users/user-register", null, "✅ Success: ${resp.message}", duration)
                    _registerState.value = RegisterState.Success(resp.message)
                }.onFailure { e ->
                    AppLogger.e(tag, "❌ Registration failed", e)
                    _registerState.value = RegisterState.Error(e.message ?: "Registration failed")
                }

            } catch (e: Exception) {
                AppLogger.e(tag, "❌ Exception during registration", e)
                _registerState.value = RegisterState.Error(e.message ?: "Unexpected error")
            }
        }
    }

    fun resetState() {
        _registerState.value = RegisterState.Idle
    }
}
