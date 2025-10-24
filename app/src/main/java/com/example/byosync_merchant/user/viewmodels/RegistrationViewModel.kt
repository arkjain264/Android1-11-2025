
package com.example.byosync_merchant.user.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.merchant.utility.HmacUtils
import com.example.byosync_merchant.user.models.UserRegistrationRequest_User
import com.example.byosync_merchant.user.retro.UserApiService
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

data class RegistrationState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val apiService: UserApiService
) : ViewModel() {

    private val _state = MutableStateFlow(RegistrationState())
    val state: StateFlow<RegistrationState> = _state

    fun registerUser(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String
    ) {
        viewModelScope.launch {
            _state.value = RegistrationState(isLoading = true)

            try {
                val request = UserRegistrationRequest_User(
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    phoneNumber = phoneNumber,
                    deviceId = "ANDROID_${System.currentTimeMillis()}",
                    deviceName = "Android"
                )

                val headers = HmacUtils.generateHeaders(Gson().toJson(request))
                val response = apiService.createUserRegister(request, headers)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()
                    if (body?.statusCode == 200) {
                        _state.value = RegistrationState(
                            isSuccess = true,
                            successMessage = body.message
                        )
                        Log.d("REGISTER_API", "✅ Registered successfully")
                    } else {
                        _state.value = RegistrationState(
                            errorMessage = body?.message ?: "Unexpected server response"
                        )
                        Log.w("REGISTER_API", "⚠️ Status: ${body?.statusCode}, msg: ${body?.message}")
                    }
                } else {
                    // Handle backend error response (400, 401, 500, etc.)
                    val errorMsg = try {
                        val errorJson = response.errorBody()?.string()
                        val json = JSONObject(errorJson ?: "{}")
                        json.optString("message", "Unknown error from server")
                    } catch (e: Exception) {
                        "Error: ${response.message()}"
                    }

                    _state.value = RegistrationState(errorMessage = errorMsg)
                    Log.e("REGISTER_API", "❌ ${response.code()} - $errorMsg")
                }

            } catch (e: Exception) {
                Log.e("REGISTER_API", "💥 Exception: ${e.localizedMessage}")
                _state.value = RegistrationState(errorMessage = "Network error: ${e.localizedMessage}")
            }
        }
    }

    fun resetState() {
        _state.value = RegistrationState()
    }
}
