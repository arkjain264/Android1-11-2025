package com.example.byosync_merchant.merchant.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.models.DeviceItem
import com.example.byosync_merchant.merchant.repository.LinkedDevicesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LinkedDevicesViewModel @Inject constructor(
    private val repository: LinkedDevicesRepository
) : ViewModel() {

    private val _devices = MutableStateFlow<List<DeviceItem>>(emptyList())
    val devices: StateFlow<List<DeviceItem>> = _devices

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    var newDeviceId: String? = null
    private val tag = "LinkedDevicesVM"

    fun fetchDevices() {
        viewModelScope.launch {
            AppLogger.api(tag, "/device/list", "Fetching linked devices started")
            _isLoading.value = true
            _errorMessage.value = null
            val start = System.currentTimeMillis()

            val result = repository.fetchDevices()

            result.onSuccess { deviceList ->
                val sorted = deviceList.sortedWith(
                    compareByDescending<DeviceItem> { it.isPrimary }
                        .thenByDescending { it._id == newDeviceId }
                )
                _devices.value = sorted
                val time = System.currentTimeMillis() - start
                AppLogger.api(tag, "/device/list", null, "Fetched ${sorted.size} devices", time)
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
                fetchDevices()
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
                fetchDevices()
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
