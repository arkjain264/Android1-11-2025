package com.example.byosync_merchant.merchant.ViewModels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import com.example.byosync_merchant.merchant.utility.PersistentCookieJar
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LogoutViewModel @Inject constructor(
    private val apiService: MerchantApiService
) : ViewModel() {

    private val _logoutMessage = MutableStateFlow<String?>(null)
    val logoutMessage: StateFlow<String?> = _logoutMessage

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isLoggedOut = MutableStateFlow(false)
    val isLoggedOut: StateFlow<Boolean> = _isLoggedOut

    /**
     * Logout user: calls backend, clears cookies, and updates state.
     */
    fun logout(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = apiService.logoutUser()

                if (response.isSuccessful) {
                    val message = response.body()?.message ?: "Logged out successfully"

                    if (message.contains("primary", ignoreCase = true)) {
                        _logoutMessage.value = message
                        _isLoggedOut.value = false
                    } else {
                        // ✅ Backend logout success → clear local cookies securely
                        PersistentCookieJar(context).clearCookies()

                        // Clear EncryptedSharedPreferences store too
                        val masterKey = MasterKey.Builder(context)
                            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                            .build()

                        val encryptedPrefs = EncryptedSharedPreferences.create(
                            context,
                            "byosync_cookie_store",
                            masterKey,
                            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                        )

                        encryptedPrefs.edit().clear().apply()

                        _logoutMessage.value = message
                        _isLoggedOut.value = true
                    }
                } else {
                    _logoutMessage.value =
                        "Logout failed: ${response.errorBody()?.string() ?: "Unknown error"}"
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
