package com.example.byosync_merchant.merchant.ViewModels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.SessionManager
import com.example.byosync_merchant.merchant.repository.LogoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LogoutViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: LogoutRepository
) : ViewModel() {

    private val _logoutMessage = MutableStateFlow<String?>(null)
    val logoutMessage: StateFlow<String?> = _logoutMessage

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isLoggedOut = MutableStateFlow(false)
    val isLoggedOut: StateFlow<Boolean> = _isLoggedOut

    val sessionManager = SessionManager(context)


    /**
     * Logs out user → calls API → clears session → updates state
     */
    fun logout(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.performRemoteLogout()
                result.onSuccess { message ->
                    if (message.contains("primary", ignoreCase = true)) {
                        // Cannot log out primary device
                        _logoutMessage.value = message
                        _isLoggedOut.value = false
                    } else {
                        // Successful logout
                        repository.clearLocalSession(context)
                        sessionManager.logout() // ✅ Clears cookies & session flags
                        _logoutMessage.value = message
                        _isLoggedOut.value = true
                    }
                }.onFailure { e ->
                    _logoutMessage.value = e.message ?: "Logout failed"
                    _isLoggedOut.value = false
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessage() {
        _logoutMessage.value = null
    }
}
