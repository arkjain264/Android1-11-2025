package com.example.byosync_merchant.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.models.DeviceItem
import com.example.byosync_merchant.models.DeviceResponse
import com.example.byosync_merchant.retro.ApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Response
import javax.inject.Inject

@HiltViewModel
class LinkedDevicesViewModel @Inject constructor(
    private val apiService: ApiService
) : ViewModel() {

    private val _devices = MutableStateFlow<List<DeviceItem>>(emptyList())
    val devices: StateFlow<List<DeviceItem>> = _devices

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    // Store the id of the newly registered device
    var newDeviceId: String? = null
    fun fetchDevices() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = apiService.getUserDevices()
                if (response.isSuccessful && response.body() != null) {
                    val allDevices = response.body()!!.data

                    // Move new primary device to top if it matches
                    val primaryDevice = allDevices.find { it._id == newDeviceId && it.isPrimary }
                    val otherDevices = allDevices.filter { it._id != newDeviceId || !it.isPrimary }

                    _devices.value = listOfNotNull(primaryDevice) + otherDevices
                }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Unknown error"
            } finally {
                _isLoading.value = false
            }
        }
    }

}

