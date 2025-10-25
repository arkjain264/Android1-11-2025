package com.example.byosync_merchant.merchant.repository

import com.example.byosync_merchant.common.logging.AppLogger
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

    private val tag = "LinkedDevicesRepo"

    suspend fun fetchDevices(): Result<List<DeviceItem>> {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/device/list", null, "Started")
        return try {
            val response = apiService.getUserDevices()
            val time = System.currentTimeMillis() - start
            if (response.isSuccessful && response.body() != null) {
                AppLogger.api(tag, "/device/list", null, "Success (${response.body()!!.data.size} devices)", time)
                Result.success(response.body()!!.data)
            } else {
                val msg = response.errorBody()?.string() ?: "Unable to fetch devices"
                AppLogger.e(tag, "Fetch devices failed: $msg")
                Result.failure(Exception(msg))
            }
        } catch (e: IOException) {
            AppLogger.e(tag, "Network error", e)
            Result.failure(Exception("Network error: Please check your connection."))
        } catch (e: HttpException) {
            AppLogger.e(tag, "Server error", e)
            Result.failure(Exception("Server error: Please try again later."))
        } catch (e: Exception) {
            AppLogger.e(tag, "Unexpected exception", e)
            Result.failure(e)
        }
    }

    suspend fun changePrimaryDevice(deviceId: String): Result<String> {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/device/changePrimary", "deviceId=$deviceId", "Started")
        return try {
            val response = apiService.changePrimaryDevice(ChangePrimaryDeviceOrUnlinkDevice(deviceId))
            val time = System.currentTimeMillis() - start
            if (response.isSuccessful && response.body() != null) {
                AppLogger.api(tag, "/device/changePrimary", null, response.body()!!.message, time)
                Result.success(response.body()!!.message)
            } else {
                val msg = response.errorBody()?.string() ?: "Failed to change primary device"
                AppLogger.e(tag, "Failed response: $msg")
                Result.failure(Exception(msg))
            }
        } catch (e: IOException) {
            AppLogger.e(tag, "Network error during primary change", e)
            Result.failure(Exception("Network error"))
        } catch (e: HttpException) {
            AppLogger.e(tag, "Server error during primary change", e)
            Result.failure(Exception("Server error"))
        } catch (e: Exception) {
            AppLogger.e(tag, "Unexpected error in changePrimaryDevice", e)
            Result.failure(e)
        }
    }

    suspend fun unlinkDevice(deviceId: String): Result<String> {
        val start = System.currentTimeMillis()
        AppLogger.api(tag, "/device/unlink", "deviceId=$deviceId", "Started")
        return try {
            val response = apiService.unlinkOtherDevices(ChangePrimaryDeviceOrUnlinkDevice(deviceId))
            val time = System.currentTimeMillis() - start
            if (response.isSuccessful && response.body() != null) {
                AppLogger.api(tag, "/device/unlink", null, response.body()!!.message, time)
                Result.success(response.body()!!.message)
            } else {
                val msg = response.errorBody()?.string() ?: "Failed to unlink device"
                AppLogger.e(tag, "Unlink failed: $msg")
                Result.failure(Exception(msg))
            }
        } catch (e: IOException) {
            AppLogger.e(tag, "Network error during unlink", e)
            Result.failure(Exception("Network error"))
        } catch (e: HttpException) {
            AppLogger.e(tag, "Server error during unlink", e)
            Result.failure(Exception("Server error"))
        } catch (e: Exception) {
            AppLogger.e(tag, "Unexpected error during unlink", e)
            Result.failure(e)
        }
    }
}
