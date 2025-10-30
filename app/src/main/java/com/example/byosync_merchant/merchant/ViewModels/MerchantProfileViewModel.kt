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

sealed class MerchantProfileDataState {
    object Idle : MerchantProfileDataState()
    object Loading : MerchantProfileDataState()
    data class Success(val user: MerchantProfileResponse, val fromCache: Boolean = false) : MerchantProfileDataState()
    data class Error(val message: String) : MerchantProfileDataState()
}

@HiltViewModel
class MerchantProfileViewModel @Inject constructor(
    private val repository: MerchantProfileRepository
) : ViewModel() {

    private var hasFetchedOnce = false

    private val _userState = MutableStateFlow<MerchantProfileDataState>(MerchantProfileDataState.Idle)
    val userState: StateFlow<MerchantProfileDataState> get() = _userState
    private val tag = "MerchantProfileVM"

    /**
     * Fetch merchant profile with caching support
     * @param forceRefresh If true, bypass cache and fetch from API
     */
    fun fetchUserData(forceRefresh: Boolean = false) {
        if (hasFetchedOnce && !forceRefresh) {
            AppLogger.d("MerchantProfileVM", "⚡ Skipping redundant fetch — already fetched once.")
            return
        }
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            val action = if (forceRefresh) "Force refresh" else "Standard fetch"
            AppLogger.api(tag, "/profile/getMerchantProfile", null, action)
            _userState.value = MerchantProfileDataState.Loading

            val result = repository.getMerchantProfile(forceRefresh)
            result.onSuccess { profile ->
                val time = System.currentTimeMillis() - start
                val source = if (profile.message.contains("cache", ignoreCase = true)) "cache" else "API"
                AppLogger.api(tag, "/profile/getMerchantProfile", null, "Fetched from $source", time)

                _userState.value = MerchantProfileDataState.Success(
                    user = profile,
                    fromCache = source == "cache"
                )
            }.onFailure { error ->
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "Failed to fetch merchant profile in ${time}ms", error)
                _userState.value = MerchantProfileDataState.Error(error.message ?: "Unknown error")
            }
        }
    }

    /**
     * Clear cache (call on logout)
     */
    fun clearCache() {
        viewModelScope.launch {
            repository.clearCache()
            AppLogger.d(tag, "🗑️ Cache cleared")
        }
    }
}