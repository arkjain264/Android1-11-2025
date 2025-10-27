package com.example.byosync_merchant.merchant.ViewModels


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.models.MerchantProfileResponse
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
    private val tag = "MerchantProfileVM"

    fun fetchUserData() {
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/profile/getMerchantProfile", null, "Started")
            _userState.value = MerchantProfileDataState.Loading

            val result = repository.getMerchantProfile()
            result.onSuccess { profile ->
                val time = System.currentTimeMillis() - start
                AppLogger.api(tag, "/profile/getMerchantProfile", null, "Fetched successfully", time)
                _userState.value = MerchantProfileDataState.Success(profile)
            }.onFailure { error ->
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "Failed to fetch merchant profile in ${time}ms", error)
                _userState.value = MerchantProfileDataState.Error(error.message ?: "Unknown error")
            }
        }
    }
}
