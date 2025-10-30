package com.example.byosync_merchant.common.repository

import com.example.byosync_merchant.common.database.LinkedDevicesDao
import com.example.byosync_merchant.common.database.entities.toCached
import com.example.byosync_merchant.common.database.entities.toApiModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.models.ChangePrimaryDeviceOrUnlinkDevice
import com.example.byosync_merchant.common.models.DeviceItem
import com.example.byosync_merchant.common.retro.CommonApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class LinkedDevicesRepository @Inject constructor(
    private val apiService: CommonApiService,
    private val linkedDevicesDao: LinkedDevicesDao
) {
    private val tag = "LinkedDevicesRepo"
    private val CACHE_VALIDITY_MS = 10 * 60 * 1000L // 10 min

    suspend fun fetchDevices(forceRefresh: Boolean = false): Result<List<DeviceItem>> =
        withContext(Dispatchers.IO) {
            try {
                val lastFetched = linkedDevicesDao.getLastFetchedTime() ?: 0L
                val now = System.currentTimeMillis()
                val isCacheFresh = (now - lastFetched) < CACHE_VALIDITY_MS

                if (!forceRefresh && isCacheFresh) {
                    val cached = linkedDevicesDao.getAllDevices()
                    if (cached.isNotEmpty()) {
                        AppLogger.d(tag, "✅ Returning ${cached.size} cached devices")
                        return@withContext Result.success(cached.map { it.toApiModel() })
                    }
                }

                // 🌐 Fetch from API
                AppLogger.api(tag, "/device/list", null, "Fetching from network")
                val response = apiService.getUserDevices()
                if (response.isSuccessful && response.body() != null) {
                    val devices = response.body()!!.data
                    linkedDevicesDao.clearAll()
                    linkedDevicesDao.insertDevices(devices.map { it.toCached() })
                    AppLogger.d(tag, "💾 Cached ${devices.size} devices")
                    Result.success(devices)
                } else {
                    val msg = response.errorBody()?.string() ?: "Unable to fetch devices"
                    AppLogger.e(tag, "❌ API failed: $msg")
                    val fallback = linkedDevicesDao.getAllDevices()
                    if (fallback.isNotEmpty()) {
                        Result.success(fallback.map { it.toApiModel() })
                    } else {
                        Result.failure(Exception(msg))
                    }
                }
            } catch (e: IOException) {
                AppLogger.e(tag, "Network error", e)
                fallbackFromCache("Network error: ${e.message}")
            } catch (e: HttpException) {
                AppLogger.e(tag, "Server error", e)
                fallbackFromCache("Server error: ${e.message}")
            } catch (e: Exception) {
                AppLogger.e(tag, "Unexpected exception", e)
                fallbackFromCache("Error: ${e.message}")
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

    private suspend fun fallbackFromCache(message: String): Result<List<DeviceItem>> {
        val cached = linkedDevicesDao.getAllDevices()
        return if (cached.isNotEmpty()) {
            AppLogger.d(tag, "⚠️ Returning stale cached devices due to $message")
            Result.success(cached.map { it.toApiModel() })
        } else {
            Result.failure(Exception(message))
        }
    }

    suspend fun clearCache() = linkedDevicesDao.clearAll()
}
