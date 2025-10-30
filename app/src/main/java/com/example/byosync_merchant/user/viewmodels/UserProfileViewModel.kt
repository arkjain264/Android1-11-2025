package com.example.byosync_merchant.user.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.user.models.UserProfileData
import com.example.byosync_merchant.user.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class UserProfileDataState {
    object Idle : UserProfileDataState()
    object Loading : UserProfileDataState()
    data class Success(val data: UserProfileData, val fromCache: Boolean = false) : UserProfileDataState()
    data class Error(val message: String) : UserProfileDataState()
}

@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val repository: UserProfileRepository
) : ViewModel() {

    private val tag = "UserProfileVM"
    private val _userState = MutableStateFlow<UserProfileDataState>(UserProfileDataState.Idle)
    val userState: StateFlow<UserProfileDataState> = _userState

    /**
     * Fetch user profile with caching support
     * @param forceRefresh If true, bypass cache and fetch from API
     */
    fun fetchUserData(forceRefresh: Boolean = false) {
        AppLogger.d(tag, if (forceRefresh) "Force refreshing user profile..." else "Fetching user profile...")
        _userState.value = UserProfileDataState.Loading

        viewModelScope.launch {
            val start = System.currentTimeMillis()
            val action = if (forceRefresh) "Force refresh" else "Standard fetch"
            AppLogger.api(tag, "/api/v1/users/get-user-data", null, action)

            val result = repository.getUserProfile(forceRefresh)
            result.onSuccess { response ->
                val time = System.currentTimeMillis() - start
                val source = if (response.message.contains("cache", ignoreCase = true)) "cache" else "API"
                AppLogger.api(tag, "/api/v1/users/get-user-data", null, "Success from $source", time)

                _userState.value = UserProfileDataState.Success(
                    data = response.data,
                    fromCache = source == "cache"
                )
            }.onFailure { e ->
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "Fetch failed in ${time}ms", e)
                _userState.value = UserProfileDataState.Error(e.message ?: "Network error")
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