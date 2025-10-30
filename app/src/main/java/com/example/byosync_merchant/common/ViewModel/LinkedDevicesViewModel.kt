package com.example.byosync_merchant.common.ViewModel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.common.InformationStore
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.repository.LinkedDevicesRepository
import com.example.byosync_merchant.common.models.DeviceItem
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LinkedDevicesViewModel @Inject constructor(
    private val repository: LinkedDevicesRepository,
    private val informationStore: InformationStore,        // ✅ Injected
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val tag = "LinkedDevicesVM"

    private val _devices = MutableStateFlow<List<DeviceItem>>(emptyList())
    val devices: StateFlow<List<DeviceItem>> = _devices

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    // ✅ Hold the current device Mongo _id (from login)
    private val _currentDeviceMongoId = MutableStateFlow<String?>(null)
    val currentDeviceMongoId: StateFlow<String?> = _currentDeviceMongoId

    init {
        // 🔹 Collect stored device Mongo _id from DataStore
        viewModelScope.launch {
            informationStore.deviceMongoId.collect { id ->
                _currentDeviceMongoId.value = id
                AppLogger.d(tag, "Loaded current device Mongo _id: $id")
            }
        }
    }

    fun fetchDevices(forceRefresh : Boolean) {
        viewModelScope.launch {
            AppLogger.api(tag, "/device/list", "Fetching linked devices started")
            _isLoading.value = true
            _errorMessage.value = null
            val start = System.currentTimeMillis()

            val result = repository.fetchDevices(forceRefresh)
            result.onSuccess { deviceList ->
                _devices.value = deviceList.sortedByDescending { it.isPrimary }
                val time = System.currentTimeMillis() - start
                AppLogger.api(tag, "/device/list", null, "Fetched ${deviceList.size} devices", time)
            }.onFailure { e ->
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "Fetch devices failed in ${time}ms", e)
                _errorMessage.value = e.message ?: "Unable to fetch devices"
            }
            _isLoading.value = false
        }
    }

    fun changePrimaryDevice(deviceId: String) {
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/device/changePrimary", "deviceId=$deviceId", "Started")
            _isLoading.value = true
            _errorMessage.value = null

            val result = repository.changePrimaryDevice(deviceId)
            result.onSuccess { msg ->
                val time = System.currentTimeMillis() - start
                AppLogger.api(tag, "/device/changePrimary", "deviceId=$deviceId", msg, time)
                _successMessage.value = msg
                fetchDevices(forceRefresh = true)
            }.onFailure { e ->
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "Failed to change primary device in ${time}ms", e)
                _errorMessage.value = e.message ?: "Failed to change primary device"
            }
            _isLoading.value = false
        }
    }

    fun unlinkDevice(deviceId: String) {
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            AppLogger.api(tag, "/device/unlink", "deviceId=$deviceId", "Started")
            _isLoading.value = true
            _errorMessage.value = null

            val result = repository.unlinkDevice(deviceId)
            result.onSuccess { msg ->
                val time = System.currentTimeMillis() - start
                AppLogger.api(tag, "/device/unlink", "deviceId=$deviceId", msg, time)
                _successMessage.value = msg
                fetchDevices(forceRefresh = true)
            }.onFailure { e ->
                val time = System.currentTimeMillis() - start
                AppLogger.e(tag, "Failed to unlink device in ${time}ms", e)
                _errorMessage.value = e.message ?: "Failed to unlink device"
            }
            _isLoading.value = false
        }
    }

    fun clearMessages() {
        AppLogger.d(tag, "Clearing all toast messages")
        _errorMessage.value = null
        _successMessage.value = null
    }
}