package com.example.byosync_merchant.merchant.repository

import com.example.byosync_merchant.common.InformationStore
import com.example.byosync_merchant.common.database.MerchantProfileDao
import com.example.byosync_merchant.common.database.entities.toCached
import com.example.byosync_merchant.common.database.entities.toApiModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.mappers.toMerchantCompatible
import com.example.byosync_merchant.common.retro.CommonApiService
import com.example.byosync_merchant.merchant.models.MerchantProfileResponse
import com.example.byosync_merchant.merchant.retro.MerchantApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MerchantProfileRepository @Inject constructor(
    private val apiService: CommonApiService,
    private val profileDao: MerchantProfileDao, // ✅ Room DAO
    private val informationStore: InformationStore
) {
    private val tag = "MerchantProfileRepo"

    // ✅ Cache validity: 5 minutes (adjustable)
    private val CACHE_VALIDITY_MS = 5 * 60 * 1000L

    /**
     * Fetches merchant profile with intelligent caching:
     * 1. Check if cache exists and is fresh → return cached data
     * 2. If cache is stale or missing → fetch from API and update cache
     * 3. On API failure → return stale cache if available
     */
    suspend fun getMerchantProfile(forceRefresh: Boolean = false): Result<MerchantProfileResponse> =
        withContext(Dispatchers.IO) {
            val start = System.currentTimeMillis()
            val userId = informationStore.userMongoId.first()
                ?: return@withContext Result.failure(Exception("User ID not found"))

            try {
                // ✅ STEP 1: Try cache if allowed
                if (!forceRefresh) {
                    val cachedProfile = profileDao.getProfile(userId)
                    val isCacheFresh = profileDao.isCacheFresh(
                        userId,
                        System.currentTimeMillis(),
                        CACHE_VALIDITY_MS
                    ) ?: false

                    if (cachedProfile != null && isCacheFresh) {
                        val cacheAge = System.currentTimeMillis() - cachedProfile.lastFetched
                        AppLogger.d(tag, "✅ Returning fresh cached profile (age: ${cacheAge}ms)")
                        return@withContext Result.success(
                            MerchantProfileResponse(
                                statusCode = 200,
                                data = cachedProfile.toApiModel(),
                                message = "Loaded from cache",
                                success = true
                            )
                        )
                    }

                    AppLogger.d(tag, "⚠️ Cache miss or stale, fetching from API...")
                }

                // ✅ STEP 2: Fetch from API (dynamic JSON)
                AppLogger.api(tag, "/profile/getMerchantProfile", null, "Started")
                val response = apiService.getUserData()  // Now returns JsonObject
                val time = System.currentTimeMillis() - start

                if (!response.isSuccessful || response.body() == null) {
                    val errorMsg = response.errorBody()?.string() ?: "Unknown API error"
                    AppLogger.e(tag, "❌ API error: $errorMsg")
                    return@withContext fallbackToCache(userId, errorMsg)
                }

                // ✅ STEP 3: Detect & parse role dynamically
                val gson = com.google.gson.Gson()
                val json = response.body()!!
                val role = json["data"]?.asJsonObject?.get("role")?.asString?.uppercase()

                when (role) {
                    "MERCHANT" -> {
                        val merchantResponse = gson.fromJson(
                            json,
                            com.example.byosync_merchant.merchant.models.MerchantProfileResponse::class.java
                        )

                        // Cache
                        profileDao.insertProfile(merchantResponse.data.toCached())
                        AppLogger.d(tag, "💾 Merchant profile cached successfully")

                        AppLogger.api(tag, "/profile/getMerchantProfile", null, "Success (Merchant)", time)
                        Result.success(merchantResponse)
                    }

                    "USER" -> {
                        val userResponse = gson.fromJson(
                            json,
                            com.example.byosync_merchant.user.models.UserProfileResponse::class.java
                        )

                        // Convert UserProfile → MerchantProfileResponse wrapper (same format)
                        val converted = MerchantProfileResponse(
                            statusCode = userResponse.statusCode,
                            data = userResponse.data.toMerchantCompatible(), // temporary bridge
                            message = userResponse.message,
                            success = userResponse.success
                        )

                        profileDao.insertProfile(converted.data.toCached())
                        AppLogger.d(tag, "💾 User profile cached as generic merchant-compatible entity")

                        AppLogger.api(tag, "/profile/getMerchantProfile", null, "Success (User)", time)
                        Result.success(converted)
                    }

                    else -> {
                        AppLogger.i(tag, "⚠️ Unknown role type in API payload")
                        fallbackToCache(userId, "Unknown role in payload")
                    }
                }
            } catch (e: Exception) {
                AppLogger.e(tag, "💥 Exception during profile fetch", e)
                fallbackToCache(userId, e.message ?: "Network error")
            }
        }


    /**
     * Invalidate cache (call after profile updates)
     */
    suspend fun invalidateCache() {
        val userId = informationStore.userMongoId.first()
        if (userId != null) {
            profileDao.deleteProfile(userId)
            AppLogger.d(tag, "🗑️ Profile cache invalidated")
        }
    }

    /**
     * Clear all cached data (call on logout)
     */
    suspend fun clearCache() {
        profileDao.clearAllProfiles()
        AppLogger.d(tag, "🗑️ All merchant profiles cleared from cache")
    }

    private suspend fun fallbackToCache(
        userId: String,
        message: String
    ): Result<MerchantProfileResponse> {
        val staleCache = profileDao.getProfile(userId)
        return if (staleCache != null) {
            AppLogger.d(tag, "⚠️ Returning stale cached profile due to: $message")
            Result.success(
                MerchantProfileResponse(
                    statusCode = 200,
                    data = staleCache.toApiModel(),
                    message = "Loaded from stale cache: $message",
                    success = true
                )
            )
        } else {
            Result.failure(Exception(message))
        }
    }

}