package com.example.byosync_merchant.merchant.ViewModels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.common.logging.AppLogger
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

    private val tag = "LogoutVM"

    fun logout(context: Context) {
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/logout", null, "Started")
            _isLoading.value = true
            try {
                val result = repository.performRemoteLogout()
                result.onSuccess { message ->
                    val time = System.currentTimeMillis() - start
                    AppLogger.api(tag, "/logout", null, message, time)

                    if (message.contains("primary", ignoreCase = true)) {
                        AppLogger.d(tag, "Logout blocked — primary device cannot log out")
                        _logoutMessage.value = message
                        _isLoggedOut.value = false
                    } else {
                        repository.clearLocalSession(context)
                        AppLogger.screen(tag, "Logout", "Session cleared locally")
                        _logoutMessage.value = message
                        _isLoggedOut.value = true
                    }
                }.onFailure { e ->
                    val time = System.currentTimeMillis() - start
                    AppLogger.e(tag, "Logout failed in ${time}ms", e)
                    _logoutMessage.value = e.message ?: "Logout failed"
                    _isLoggedOut.value = false
                }
            } finally {
                _isLoading.value = false
                AppLogger.d(tag, "Logout process completed — loading stopped")
            }
        }
    }

    fun clearMessage() {
        AppLogger.d(tag, "Clearing logout message")
        _logoutMessage.value = null
    }
}
