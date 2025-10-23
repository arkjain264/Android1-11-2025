package com.example.byosync_merchant.merchant.ViewModels

import MerchantAddress
import MerchantProfileData
import MerchantProfileResponse
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.merchant.utility.SecurityUtils
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import com.example.byosync_merchant.merchant.utility.AppConfig
import com.google.gson.Gson
import com.google.gson.JsonElement
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Response
import javax.inject.Inject

// UI State holder for the Profile screen
sealed class MerchantProfileDataState {
    object Idle : MerchantProfileDataState()
    object Loading : MerchantProfileDataState()
    data class Success(val user: MerchantProfileResponse) : MerchantProfileDataState()
    data class Error(val message: String) : MerchantProfileDataState()
}

@HiltViewModel
class MerchantProfileViewModel @Inject constructor(
    private val apiService: MerchantApiService
) : ViewModel() {

    private val _userState = MutableStateFlow<MerchantProfileDataState>(MerchantProfileDataState.Idle)
    val userState: StateFlow<MerchantProfileDataState> get() = _userState

    private val gson = Gson()

    /**
     * Fetch merchant profile data safely (handles address as {} or [])
     */
    fun fetchUserData() {
        viewModelScope.launch {
            _userState.value = MerchantProfileDataState.Loading
            try {
                val response: Response<MerchantProfileResponse> = apiService.getUserData()

                if (response.isSuccessful && response.body() != null) {
                    var responseBody = response.body()!!

                    // 🔐 Step 1: Decrypt all fields recursively
                    if (AppConfig.ENCRYPTION_ENABLED) {
                        try {
                            val decryptedMap = SecurityUtils.decryptFields(responseBody)
                            val decryptedJson = if (decryptedMap is Map<*, *>) {
                                Gson().toJson(decryptedMap)
                            } else {
                                Gson().toJson(responseBody) // fallback
                            }
                            responseBody = Gson().fromJson(decryptedJson, MerchantProfileResponse::class.java)
                        } catch (e: Exception) {
                            Log.e("DECRYPT_FLOW", "Failed to decrypt: ${e.message}")
                        }
                    }


                    Log.d("DECRYPT_FLOW", "Decrypted JSON:\n${Gson().toJson(responseBody)}")


                    // 🔎 Step 2: Parse address safely
                    val jsonBody = gson.toJsonTree(responseBody)
                    val dataElement = jsonBody.asJsonObject["data"]
                    val addressElement: JsonElement? = dataElement?.asJsonObject?.get("address")

                    val fixedAddress = when {
                        addressElement == null || addressElement.isJsonNull -> null
                        addressElement.isJsonObject -> gson.fromJson(addressElement, MerchantAddress::class.java)
                        addressElement.isJsonArray && addressElement.asJsonArray.size() > 0 -> {
                            gson.fromJson(addressElement.asJsonArray[0], MerchantAddress::class.java)
                        }
                        else -> null
                    }

                    // ✅ Step 3: Rebuild safe, decrypted model
                    val safeData = gson.fromJson(dataElement, MerchantProfileData::class.java)
                        .copy(address = fixedAddress)

                    val safeResponse = MerchantProfileResponse(
                        statusCode = responseBody.statusCode,
                        data = safeData,
                        message = responseBody.message
                    )

                    _userState.value = MerchantProfileDataState.Success(safeResponse)
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                    _userState.value = MerchantProfileDataState.Error(errorMsg)
                }

            } catch (e: Exception) {
                _userState.value = MerchantProfileDataState.Error(e.localizedMessage ?: "Network error")
            }
        }
    }


}
