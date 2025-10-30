package com.example.byosync_merchant.merchant.ViewModels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.SessionManager
import com.example.byosync_merchant.common.InformationStore
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.utils.DeviceUtils
import com.example.byosync_merchant.merchant.models.Address
import com.example.byosync_merchant.merchant.models.Merchant
import com.example.byosync_merchant.merchant.repository.MerchantRegistrationRepository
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
class MerchantRegisterViewModel @Inject constructor(
    private val repository: MerchantRegistrationRepository,
    private val informationStore: InformationStore,
    private val sessionManager: SessionManager,
    @ApplicationContext private val context: Context
) : ViewModel() {


    // --- FORM FIELDS ---
    val merchantName = MutableStateFlow("")
    val firstName = MutableStateFlow("")
    val lastName = MutableStateFlow("")
    val email = MutableStateFlow("")
    val phoneNumber = MutableStateFlow("")
    val gstNumber = MutableStateFlow("")
    val address1 = MutableStateFlow("")
    val address2 = MutableStateFlow("")
    val city = MutableStateFlow("")
    val state = MutableStateFlow("")
    val pincode = MutableStateFlow("")
    val upiId = MutableStateFlow("")


    // --- VALIDATION ---
    val emailError = MutableStateFlow<String?>(null)
    val phoneError = MutableStateFlow<String?>(null)
    val gstError = MutableStateFlow<String?>(null)
    val upiError = MutableStateFlow<String?>(null)



    // --- UI STATE ---
    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState = _registerState.asStateFlow()


    // ============================================================
    // VALIDATION + FORM HELPERS
    // ============================================================

    fun onMerchantNameChange(name: String) { merchantName.value = name }
    fun onFirstNameChange(name: String) { firstName.value = name }
    fun onLastNameChange(name: String) { lastName.value = name }
    fun onAddress1Change(address: String) { address1.value = address }
    fun onAddress2Change(address: String) { address2.value = address }
    fun onCityChange(cityText: String) { city.value = cityText }
    fun onStateChange(stateText: String) { state.value = stateText }
    fun onPincodeChange(code: String) { if (code.length <= 6) pincode.value = code.filter { it.isDigit() } }

    fun onEmailChange(newEmail: String) {
        email.value = newEmail
        emailError.value = if (!newEmail.endsWith("@gmail.com") || newEmail.length <= 10) "Invalid email" else null
    }

    fun onPhoneChange(phone: String) {
        if (phone.length <= 10) phoneNumber.value = phone.filter { it.isDigit() }

        // ✅ use regex to validate Indian mobile number (must start 6–9, 10 digits)
        val phoneRegex = Regex("^[6-9][0-9]{9}$")

        phoneError.value = when {
            phoneNumber.value.isEmpty() -> "Phone number cannot be empty"
            !phoneNumber.value.matches(phoneRegex) -> "Phone must start from 6 and be 10 digits long"
            else -> null
        }
    }

    fun onGstChange(gst: String) {
        if (gst.length <= 15) gstNumber.value = gst.uppercase()

        // 🚫 temporarily disable regex check for GST
        // val gstRegex = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$".toRegex()
        // gstError.value = if (!gstNumber.value.matches(gstRegex)) "Invalid GST format" else null

        // ✅ temporary placeholder (no regex validation)
        gstError.value = null
    }

    fun onUpiChange(upi: String) {
        upiId.value = upi.trim()

        // ✅ Simple regex for UPI ID validation
        val upiRegex = Regex("^[a-zA-Z0-9._-]{2,256}@[a-zA-Z]{2,64}$")

        upiError.value = when {
            upiId.value.isBlank() -> "UPI ID cannot be empty"
            !upiId.value.contains("@") -> "Missing '@' in UPI ID"
            !upiId.value.matches(upiRegex) -> "Invalid UPI format (e.g. name@okaxis)"
            else -> null
        }
    }



    private val tag = "MerchantRegisterVM"

    private fun validateForm(): Boolean {
        onEmailChange(email.value)
        onPhoneChange(phoneNumber.value)
        onGstChange(gstNumber.value)

        val valid = emailError.value == null && phoneError.value == null && gstError.value == null && upiError.value == null &&
                merchantName.value.isNotBlank() && firstName.value.isNotBlank() && lastName.value.isNotBlank() &&
                address1.value.isNotBlank() && city.value.isNotBlank() && state.value.isNotBlank() && pincode.value.isNotBlank()

        AppLogger.d(tag, "Form validation result: $valid")
        return valid
    }

    // ============================================================
    // SUBMIT REGISTRATION (REPOSITORY CALL)
    // ============================================================

    fun submitRegistration() {
        if (!validateForm()){
            AppLogger.d(tag, "Registration blocked — invalid form inputs")
            return
        }

        _registerState.value = RegisterState.Loading
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/merchant/register", "Registration started", null)

            val deviceId = DeviceUtils.getDeviceId(context = context )
            val deviceName = DeviceUtils.getDeviceName()


            val merchant = Merchant(
                merchantName = merchantName.value,
                firstName = firstName.value,
                lastName = lastName.value,
                email = email.value,
                phoneNumber = phoneNumber.value,
                gstNumber = gstNumber.value,
                address = Address(
                    address1 = address1.value,
                    address2 = address2.value.takeIf { it.isNotBlank() },
                    city = city.value,
                    state = state.value,
                    pincode = pincode.value
                ),
                deviceId = deviceId,
                deviceName = deviceName,
                upiId = upiId.value
            )

            val result = repository.registerMerchant(merchant)
            result.onSuccess { response ->
                val time = System.currentTimeMillis() - start
                val deviceMongoId = response.data.newDevice._id
                val userMongoId = response.data.newMerchant._id
                val role = response.data.newMerchant.role
                viewModelScope.launch {
                    informationStore.saveDeviceMongoId(deviceMongoId)
                    informationStore.saveUserMongoId(userMongoId)
                    sessionManager.saveUserRole(role)
                    sessionManager.markRegistered() // 🔧 mark as registered as well
                    AppLogger.d(tag, "Saved MongoIds & Role → $role")
                }
                AppLogger.api(tag, "/merchant/register", null, "Success: ${response.message}", time)
                _registerState.value = RegisterState.Success("✅ Registration success: ${response.message}")
            }.onFailure { e ->
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "Registration failed in ${time}ms", e)
                _registerState.value = RegisterState.Error(e.message ?: "Network error")
            }
        }
    }

    fun resetRegisterState() {
        AppLogger.d(tag, "Resetting register state to Idle")
        _registerState.value = RegisterState.Idle
    }
}
