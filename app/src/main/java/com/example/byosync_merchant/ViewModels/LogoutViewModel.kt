package com.example.byosync_merchant.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.retro.ApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LogoutViewModel @Inject constructor(
    private val apiService: ApiService
) : ViewModel() {

    private val _logoutMessage = MutableStateFlow<String?>(null)
    val logoutMessage: StateFlow<String?> = _logoutMessage

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isLoggedOut = MutableStateFlow(false)
    val isLoggedOut: StateFlow<Boolean> = _isLoggedOut

    fun logout() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = apiService.logoutUser()
                if (response.isSuccessful) {
                    val message = response.body()?.message ?: "No message from server"

                    if (message.contains("primary", ignoreCase = true)) {
                        // Device is primary; cannot logout
                        _logoutMessage.value = message
                        _isLoggedOut.value = false
                    } else {
                        // Normal logout success
                        _logoutMessage.value = message
                        _isLoggedOut.value = true
                    }
                } else {
                    _logoutMessage.value = "Logout failed: ${response.errorBody()?.string() ?: "Unknown error"}"
                }
            } catch (e: Exception) {
                _logoutMessage.value = e.localizedMessage ?: "Something went wrong"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessage() {
        _logoutMessage.value = null
    }
}
