package com.example.byosync_merchant.merchant.repository

import com.example.byosync_merchant.merchant.models.ChangePrimaryDeviceOrUnlinkDevice
import com.example.byosync_merchant.merchant.models.DeviceItem
import com.example.byosync_merchant.merchant.models.DeviceResponse
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class LinkedDevicesRepository @Inject constructor(
    private val apiService: MerchantApiService
) {

    /**
     * Fetch all linked devices for the merchant
     */
    suspend fun fetchDevices(): Result<List<DeviceItem>> {
        return try {
            val response = apiService.getUserDevices()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                val msg = response.errorBody()?.string() ?: "Unable to fetch devices"
                Result.failure(Exception(msg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network error: Please check your connection."))
        } catch (e: HttpException) {
            Result.failure(Exception("Server error: Please try again later."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Change the primary device.
     */
    suspend fun changePrimaryDevice(deviceId: String): Result<String> {
        return try {
            val response = apiService.changePrimaryDevice(ChangePrimaryDeviceOrUnlinkDevice(deviceId))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                val msg = response.errorBody()?.string() ?: "Failed to change primary device"
                Result.failure(Exception(msg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network error"))
        } catch (e: HttpException) {
            Result.failure(Exception("Server error"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Unlink another device.
     */
    suspend fun unlinkDevice(deviceId: String): Result<String> {
        return try {
            val response = apiService.unlinkOtherDevices(ChangePrimaryDeviceOrUnlinkDevice(deviceId))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                val msg = response.errorBody()?.string() ?: "Failed to unlink device"
                Result.failure(Exception(msg))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network error"))
        } catch (e: HttpException) {
            Result.failure(Exception("Server error"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
