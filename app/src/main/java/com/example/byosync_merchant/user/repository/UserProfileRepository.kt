package com.example.byosync_merchant.user.repository

import com.example.byosync_merchant.common.InformationStore
import com.example.byosync_merchant.common.database.UserProfileDao
import com.example.byosync_merchant.common.database.entities.toCached
import com.example.byosync_merchant.common.database.entities.toApiModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.user.models.UserProfileResponse
import com.example.byosync_merchant.user.retro.UserApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserProfileRepository @Inject constructor(
    private val apiService: UserApiService,
    private val profileDao: UserProfileDao, // ✅ Room DAO
    private val informationStore: InformationStore
) {
    private val tag = "UserProfileRepo"

    // ✅ Cache validity: 5 minutes
    private val CACHE_VALIDITY_MS = 5 * 60 * 1000L

    /**
     * Intelligent caching strategy for user profile
     */
    suspend fun getUserProfile(forceRefresh: Boolean = false): Result<UserProfileResponse> =
        withContext(Dispatchers.IO) {
            val start = System.currentTimeMillis()
            val userId = informationStore.userMongoId.first() ?: return@withContext Result.failure(
                Exception("User ID not found")
            )

            try {
                // ✅ STEP 1: Check cache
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
                            UserProfileResponse(
                                statusCode = 200,
                                data = cachedProfile.toApiModel(),
                                message = "Loaded from cache",
                                success = true
                            )
                        )
                    }

                    AppLogger.d(tag, "⚠️ Cache miss or stale, fetching from API...")
                }

                // ✅ STEP 2: Fetch from API
                AppLogger.api(tag, "/users/get-user-data", null, "Started")
                val response = apiService.getUserData()
                val time = System.currentTimeMillis() - start

                if (response.isSuccessful && response.body() != null) {
                    val profileResponse = response.body()!!

                    // ✅ STEP 3: Cache the result
                    profileDao.insertProfile(profileResponse.data.toCached())
                    AppLogger.d(tag, "💾 User profile cached successfully")

                    AppLogger.api(tag, "/users/get-user-data", null, "Success", time)
                    Result.success(profileResponse)
                } else {
                    // ✅ STEP 4: Fallback to stale cache
                    val staleCache = profileDao.getProfile(userId)
                    if (staleCache != null) {
                        AppLogger.d(tag, "⚠️ API failed, returning stale cache")
                        Result.success(
                            UserProfileResponse(
                                statusCode = 200,
                                data = staleCache.toApiModel(),
                                message = "Loaded from stale cache (offline)",
                                success = true
                            )
                        )
                    } else {
                        val errorMsg = response.errorBody()?.string() ?: "Failed to fetch profile"
                        AppLogger.e(tag, "❌ API failed and no cache: $errorMsg")
                        Result.failure(Exception(errorMsg))
                    }
                }
            } catch (e: Exception) {
                AppLogger.e(tag, "💥 Exception during profile fetch", e)
                val staleCache = profileDao.getProfile(userId)
                if (staleCache != null) {
                    AppLogger.d(tag, "⚠️ Returning stale cache due to exception")
                    Result.success(
                        UserProfileResponse(
                            statusCode = 200,
                            data = staleCache.toApiModel(),
                            message = "Loaded from cache (offline mode)",
                            success = true
                        )
                    )
                } else {
                    Result.failure(e)
                }
            }
        }

    suspend fun invalidateCache() {
        val userId = informationStore.userMongoId.first()
        if (userId != null) {
            profileDao.deleteProfile(userId)
            AppLogger.d(tag, "🗑️ User profile cache invalidated")
        }
    }

    suspend fun clearCache() {
        profileDao.clearAllProfiles()
        AppLogger.d(tag, "🗑️ All user profiles cleared from cache")
    }
}