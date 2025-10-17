package com.example.byosync_merchant.ViewModels

import MerchantAddress
import MerchantProfileData
import MerchantProfileResponse
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.retro.ApiService
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParser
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
    private val apiService: ApiService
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

                    // Convert response body to Json for flexible parsing
                    val jsonBody = gson.toJsonTree(response.body())
                    val dataElement = jsonBody.asJsonObject["data"]
                    val addressElement: JsonElement? = dataElement?.asJsonObject?.get("address")

                    // Safely parse address regardless of shape
                    val fixedAddress = when {
                        addressElement == null || addressElement.isJsonNull -> null
                        addressElement.isJsonObject -> gson.fromJson(addressElement, MerchantAddress::class.java)
                        addressElement.isJsonArray && addressElement.asJsonArray.size() > 0 -> {
                            gson.fromJson(addressElement.asJsonArray[0], MerchantAddress::class.java)
                        }
                        else -> null
                    }

                    // Deserialize the main data
                    val safeData = gson.fromJson(dataElement, MerchantProfileData::class.java)
                        .copy(address = fixedAddress)

                    // Build safe final response
                    val safeResponse = MerchantProfileResponse(
                        statusCode = response.body()!!.statusCode,
                        data = safeData,
                        message = response.body()!!.message
                    )

                    _userState.value = MerchantProfileDataState.Success(safeResponse)
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                    _userState.value = MerchantProfileDataState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _userState.value = MerchantProfileDataState.Error(
                    e.localizedMessage ?: "Network error"
                )
            }
        }
    }
}
