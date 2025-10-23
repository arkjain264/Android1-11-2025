package com.example.byosync_merchant.merchant.ViewModels


import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.merchant.utility.SecurityUtils
import com.example.byosync_merchant.merchant.models.Address
import com.example.byosync_merchant.merchant.models.Merchant
import com.example.byosync_merchant.merchant.models.MerchantRegisterResponse
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import com.example.byosync_merchant.merchant.utility.AppConfig
import com.example.byosync_merchant.merchant.utility.HmacUtils
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

// In MerchantViewModel.kt

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    data class Success(val message: String) : RegisterState()
    data class Error(val message: String) : RegisterState()
}
@HiltViewModel
class MerchantViewModel @Inject constructor(private val api: MerchantApiService) : ViewModel() {

    // --- STATE FOR THE REGISTRATION FORM ---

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

    // --- VALIDATION STATE ---

    val emailError = MutableStateFlow<String?>(null)
    val phoneError = MutableStateFlow<String?>(null)
    val gstError = MutableStateFlow<String?>(null)

    // --- UI STATE (Loading, Success, Error) ---

    // Using the same sealed class pattern as before
    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState = _registerState.asStateFlow()




    // --- USER ACTIONS ---

    // Functions to update state from the UI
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
        phoneError.value = if (phoneNumber.value.length != 10) "Must be 10 digits" else null
    }

    fun onGstChange(gst: String) {
        if (gst.length <= 15) gstNumber.value = gst.uppercase()
        val gstRegex = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$".toRegex()
        gstError.value = if (!gstNumber.value.matches(gstRegex)) "Invalid GST format" else null
    }

    var lastRegisteredDeviceId: String? = null
        private set

    fun handleRegistrationResponse(responseBody: MerchantRegisterResponse) {
        lastRegisteredDeviceId = responseBody.data.newDevice._id
        _registerState.value = RegisterState.Success(responseBody.message)
    }


    private fun validateForm(): Boolean {
        // Trigger final validation checks
        onEmailChange(email.value)
        onPhoneChange(phoneNumber.value)
        onGstChange(gstNumber.value)

        return emailError.value == null && phoneError.value == null && gstError.value == null &&
                merchantName.value.isNotBlank() && firstName.value.isNotBlank() && lastName.value.isNotBlank() &&
                address1.value.isNotBlank() && city.value.isNotBlank() && state.value.isNotBlank() && pincode.value.isNotBlank()
    }

    fun submitRegistration() {
        if (!validateForm()) return

        viewModelScope.launch(Dispatchers.IO) {
            _registerState.value = RegisterState.Loading
            try {
                Log.d("REGISTER_FLOW", "Step 1: Building merchant")

                val merchant = Merchant(
                    merchantName = merchantName.value,
                    firstName = firstName.value,
                    lastName = lastName.value,
                    email = email.value,
                    phoneNumber = phoneNumber.value,
                    isMerchant = true,
                    gstNumber = gstNumber.value,
                    address = Address(
                        address1 = address1.value,
                        address2 = address2.value.takeIf { it.isNotBlank() },
                        city = city.value,
                        state = state.value,
                        pincode = pincode.value
                    )
                )

                Log.d("REGISTER_FLOW", "Step 2: Encrypting fields")
                val encryptedMerchant = if (AppConfig.ENCRYPTION_ENABLED) {
                    SecurityUtils.encryptFields(merchant)
                } else {
                    val type = object : com.google.gson.reflect.TypeToken<Map<String, Any?>>() {}.type
                    Gson().fromJson(Gson().toJson(merchant), type)
                }

                Log.d("REGISTER_FLOW", "Step 3: Generating HMAC")
                val jsonEncryptedBody = Gson().toJsonTree(encryptedMerchant).asJsonObject
                val headers = HmacUtils.generateHeaders(Gson().toJson(encryptedMerchant))

                Log.d("REGISTER_FLOW", "Step 4: Calling API")
                val encryptedBody = encryptedMerchant as? Map<String, Any?>
                    ?: throw IllegalStateException("Encryption failed to produce a valid map")
                val response = api.createMerchant(jsonEncryptedBody, headers)

                Log.d("REGISTER_FLOW", "Step 5: Response received ${response.code()}")

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        Log.d("REGISTER_FLOW", "API success: ${response.code()} body: ${response.body()}")
                        val body = response.body()!!
                        val finalResponse: MerchantRegisterResponse =
                            if (AppConfig.ENCRYPTION_ENABLED) {
                                val decryptedMap = SecurityUtils.decryptFields(body)
                                val json = Gson().toJson(decryptedMap)
                                Gson().fromJson(json, MerchantRegisterResponse::class.java)
                            } else {
                                body
                            }

                        _registerState.value =
                            RegisterState.Success("✅ Registration success: ${finalResponse.message}")
                    } else {
                        val error = response.errorBody()?.string() ?: "Unknown registration error"
                        _registerState.value = RegisterState.Error(error)
                    }
                }

            } catch (e: Exception) {
                Log.e("REGISTER_FLOW", "Exception: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _registerState.value = RegisterState.Error(e.message ?: "Network error")
                }
            }
        }
    }




    fun resetRegisterState() {
        _registerState.value = RegisterState.Idle
    }
}
