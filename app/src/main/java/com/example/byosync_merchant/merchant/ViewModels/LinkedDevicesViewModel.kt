package com.example.byosync_merchant.merchant.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

    /**
     * Fetch all linked devices
     */
    fun fetchDevices() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.fetchDevices()
            result.onSuccess { deviceList ->
                val sorted = deviceList.sortedWith(
                    compareByDescending<DeviceItem> { it.isPrimary }
                        .thenByDescending { it._id == newDeviceId }
                )
                _devices.value = sorted
            }.onFailure { e ->
                _errorMessage.value = e.message ?: "Unable to fetch devices"
            }
            _isLoading.value = false
        }
    }

    /**
     * Change the primary device
     */
    fun changePrimaryDevice(deviceId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.changePrimaryDevice(deviceId)
            result.onSuccess { msg ->
                _successMessage.value = msg
                fetchDevices()
            }.onFailure { e ->
                _errorMessage.value = e.message ?: "Failed to change primary device"
            }
            _isLoading.value = false
        }
    }

    /**
     * Unlink a specific device
     */
    fun unlinkDevice(deviceId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.unlinkDevice(deviceId)
            result.onSuccess { msg ->
                _successMessage.value = msg
                fetchDevices()
            }.onFailure { e ->
                _errorMessage.value = e.message ?: "Failed to unlink device"
            }
            _isLoading.value = false
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
