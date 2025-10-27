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
    data class Success(val data: UserProfileData) : UserProfileDataState()
    data class Error(val message: String) : UserProfileDataState()
}

@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val repository: UserProfileRepository
) : ViewModel() {

    private val tag = "UserProfileVM"
    private val _userState = MutableStateFlow<UserProfileDataState>(UserProfileDataState.Idle)
    val userState: StateFlow<UserProfileDataState> = _userState

    fun fetchUserData() {
        AppLogger.d(tag, "Fetching user profile data...")
        _userState.value = UserProfileDataState.Loading

        viewModelScope.launch {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/api/v1/users/get-user-data", null, "Fetch started")

            val result = repository.getUserProfile()
            result.onSuccess { response ->
                val time = System.currentTimeMillis() - start
                AppLogger.api(tag, "/api/v1/users/get-user-data", null, "Success", time)
                _userState.value = UserProfileDataState.Success(response.data)
            }.onFailure { e ->
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "Fetch failed in ${time}ms", e)
                _userState.value = UserProfileDataState.Error(e.message ?: "Network error")
            }
        }
    }
}

