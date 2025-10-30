package com.example.byosync_merchant.common.database

import androidx.room.*
import com.example.byosync_merchant.common.database.entities.CachedDevice
import com.example.byosync_merchant.common.database.entities.CachedMerchantProfile
import com.example.byosync_merchant.common.database.entities.CachedUserProfile
import kotlinx.coroutines.flow.Flow

/**
 * DAO for Merchant Profile caching operations
 */
@Dao
interface MerchantProfileDao {

    @Query("SELECT * FROM merchant_profiles WHERE id = :userId LIMIT 1")
    suspend fun getProfile(userId: String): CachedMerchantProfile?

    @Query("SELECT * FROM merchant_profiles WHERE id = :userId LIMIT 1")
    fun getProfileFlow(userId: String): Flow<CachedMerchantProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: CachedMerchantProfile)

    @Update
    suspend fun updateProfile(profile: CachedMerchantProfile)

    @Query("DELETE FROM merchant_profiles WHERE id = :userId")
    suspend fun deleteProfile(userId: String)

    @Query("DELETE FROM merchant_profiles")
    suspend fun clearAllProfiles()

    /**
     * Check if cache is fresh (less than cacheValidityMs old)
     */
    @Query("SELECT ((:currentTime - lastFetched) < :cacheValidityMs) FROM merchant_profiles WHERE id = :userId")
    suspend fun isCacheFresh(userId: String, currentTime: Long, cacheValidityMs: Long): Boolean?

    /**
     * Get cache age in milliseconds
     */
    @Query("SELECT (:currentTime - lastFetched) FROM merchant_profiles WHERE id = :userId")
    suspend fun getCacheAge(userId: String, currentTime: Long): Long?
}

/**
 * DAO for User Profile caching operations
 */
@Dao
interface UserProfileDao {

    @Query("SELECT * FROM user_profiles WHERE id = :userId LIMIT 1")
    suspend fun getProfile(userId: String): CachedUserProfile?

    @Query("SELECT * FROM user_profiles WHERE id = :userId LIMIT 1")
    fun getProfileFlow(userId: String): Flow<CachedUserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: CachedUserProfile)

    @Update
    suspend fun updateProfile(profile: CachedUserProfile)

    @Query("DELETE FROM user_profiles WHERE id = :userId")
    suspend fun deleteProfile(userId: String)

    @Query("DELETE FROM user_profiles")
    suspend fun clearAllProfiles()

    @Query("SELECT ((:currentTime - lastFetched) < :cacheValidityMs) FROM user_profiles WHERE id = :userId")
    suspend fun isCacheFresh(userId: String, currentTime: Long, cacheValidityMs: Long): Boolean?

    @Query("SELECT (:currentTime - lastFetched) FROM user_profiles WHERE id = :userId")
    suspend fun getCacheAge(userId: String, currentTime: Long): Long?
}


@Dao
interface LinkedDevicesDao {
    @Query("SELECT * FROM linked_devices ORDER BY isPrimary DESC, createdAt DESC")
    suspend fun getAllDevices(): List<CachedDevice>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevices(devices: List<CachedDevice>)

    @Query("DELETE FROM linked_devices")
    suspend fun clearAll()

    @Query("SELECT MAX(lastFetched) FROM linked_devices")
    suspend fun getLastFetchedTime(): Long?
}