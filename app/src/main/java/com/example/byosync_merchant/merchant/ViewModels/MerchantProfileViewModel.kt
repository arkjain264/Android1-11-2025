package com.example.byosync_merchant.merchant.ViewModels

import MerchantProfileResponse
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.merchant.repository.MerchantProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ✅ UI state class stays unchanged
sealed class MerchantProfileDataState {
    object Idle : MerchantProfileDataState()
    object Loading : MerchantProfileDataState()
    data class Success(val user: MerchantProfileResponse) : MerchantProfileDataState()
    data class Error(val message: String) : MerchantProfileDataState()
}

@HiltViewModel
class MerchantProfileViewModel @Inject constructor(
    private val repository: MerchantProfileRepository
) : ViewModel() {

    private val _userState = MutableStateFlow<MerchantProfileDataState>(MerchantProfileDataState.Idle)
    val userState: StateFlow<MerchantProfileDataState> get() = _userState

    /**
     * Fetch merchant profile via Repository
     */
    fun fetchUserData() {
        viewModelScope.launch {
            _userState.value = MerchantProfileDataState.Loading

            val result = repository.getMerchantProfile()
            result.onSuccess { profile ->
                _userState.value = MerchantProfileDataState.Success(profile)
            }.onFailure { error ->
                _userState.value = MerchantProfileDataState.Error(error.message ?: "Unknown error")
            }
        }
    }
}
