package com.example.byosync_merchant.merchant.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.merchant.models.ChangePrimaryDeviceOrUnlinkDevice
import com.example.byosync_merchant.merchant.models.DeviceItem
import com.example.byosync_merchant.merchant.models.DeviceResponse
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Response
import javax.inject.Inject

@HiltViewModel
class LinkedDevicesViewModel @Inject constructor(
    private val apiService: MerchantApiService
) : ViewModel() {

    private val _devices = MutableStateFlow<List<DeviceItem>>(emptyList())
    val devices: StateFlow<List<DeviceItem>> = _devices

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    // Store the id of the newly registered or current device
    var newDeviceId: String? = null

    /**
     * Fetch all linked devices for the merchant
     */
    fun fetchDevices() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response: Response<DeviceResponse> = apiService.getUserDevices()
                if (response.isSuccessful && response.body() != null) {
                    val allDevices = response.body()!!.data

                    // Move the current (this device) to top and mark the primary visually
                    val sortedDevices = allDevices.sortedWith(compareByDescending<DeviceItem> { it.isPrimary }
                        .thenByDescending { it._id == newDeviceId })

                    _devices.value = sortedDevices
                } else {
                    _errorMessage.value = response.errorBody()?.string() ?: "Unable to fetch devices"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Network error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Change the primary device.
     * Backend will validate whether this device is allowed to perform the action.
     */
    fun changePrimaryDevice(deviceId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = apiService.changePrimaryDevice(
                    ChangePrimaryDeviceOrUnlinkDevice(
                        deviceId
                    )
                )
                if (response.isSuccessful && response.body() != null) {
                    _successMessage.value = response.body()!!.message
                    fetchDevices() // refresh list
                } else {
                    _errorMessage.value = response.errorBody()?.string() ?: "Failed to change primary device"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Network error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Unlink a specific device.
     * Backend handles validation (only allowed from primary).
     */
    fun unlinkDevice(deviceId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = apiService.unlinkOtherDevices(ChangePrimaryDeviceOrUnlinkDevice(deviceId))
                if (response.isSuccessful && response.body() != null) {
                    _successMessage.value = response.body()!!.message
                    fetchDevices() // refresh list
                } else {
                    _errorMessage.value = response.errorBody()?.string() ?: "Failed to unlink device"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Network error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Clear messages after showing Toast/Snackbar
     */
    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
