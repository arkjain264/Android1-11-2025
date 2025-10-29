package com.example.byosync_merchant.common.ViewModel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.common.InformationStore
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.models.LoginResponse
import com.example.byosync_merchant.common.repository.LoginRepository
import com.example.byosync_merchant.common.utils.DeviceUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val response: LoginResponse) : LoginState()
    data class Error(val message: String) : LoginState()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: LoginRepository,
    private val informationStore: InformationStore,        // ✅ DataStore injection
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    private val tag = "LoginVM"
    private val currentDeviceId: String = DeviceUtils.getDeviceId(context)

    fun loginUser(name: String) {
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/login", "name=$name", "Started")
            _loginState.value = LoginState.Loading

            val result = repository.loginUser(name, currentDeviceId)
            result.onSuccess { response ->
                val deviceMongoId = response.data.device._id
                val userMongoId = response.data.user._id
                AppLogger.d(tag, "Saving current device Mongo _id: $deviceMongoId")
                informationStore.saveDeviceMongoId(deviceMongoId) // ✅ Persist locally

                AppLogger.d(tag, "Saving User Mongo _id: $userMongoId")
                informationStore.saveUserMongoId(userMongoId)

                val time = System.currentTimeMillis() - start
                AppLogger.api(tag, "/login", "Login success", "time=${time}ms")
                _loginState.value = LoginState.Success(response)
            }.onFailure { e ->
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "Login failed in ${time}ms", e)
                _loginState.value = LoginState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun resetState() {
        AppLogger.d(tag, "Resetting login state to Idle")
        _loginState.value = LoginState.Idle
    }
}
