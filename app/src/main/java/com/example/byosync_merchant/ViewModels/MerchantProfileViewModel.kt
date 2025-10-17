package com.example.byosync_merchant.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.models.MerchantProfileResponse
import com.example.byosync_merchant.retro.ApiService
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

    /**
     * Fetch merchant profile data from the backend
     */
    fun fetchUserData() {
        viewModelScope.launch {
            _userState.value = MerchantProfileDataState.Loading
            try {
                val response: Response<MerchantProfileResponse> = apiService.getUserData()
                when {
                    response.isSuccessful && response.body() != null -> {
                        _userState.value = MerchantProfileDataState.Success(response.body()!!)
                    }
                    else -> {
                        val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                        _userState.value = MerchantProfileDataState.Error(errorMsg)
                    }
                }
            } catch (e: Exception) {
                _userState.value = MerchantProfileDataState.Error(
                    e.localizedMessage ?: "Network error"
                )
            }
        }
    }
}
