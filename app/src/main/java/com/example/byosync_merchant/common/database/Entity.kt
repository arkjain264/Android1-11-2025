package com.example.byosync_merchant.common.database.entities

import androidx.datastore.preferences.protobuf.LazyStringArrayList.emptyList
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.byosync_merchant.common.models.DeviceItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Cached Merchant Profile Entity
 * Stores the complete merchant profile to avoid unnecessary API calls
 */
@Entity(tableName = "merchant_profiles")
data class CachedMerchantProfile(
    @PrimaryKey val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val profilePic: String? = null,
    val role: String,
    val merchantName: String? = null,
    val gstNumber: String? = null,
    val emailVerified: Boolean,
    val faceToken: String? = null,
    val salt: String? = null,
    val isMerchant: Boolean = false,
    @Embedded(prefix = "addr_") val address: CachedAddress? = null,
    val patterns: String, // JSON string of List<String>
    val devices: String, // JSON string of List<String>
    val faceIds: String, // JSON string of List<String>
    val createdAt: String,
    val updatedAt: String,
    val lastFetched: Long = System.currentTimeMillis() // ✅ Cache timestamp
)

/**
 * Cached User Profile Entity (for regular users, not merchants)
 */
@Entity(tableName = "user_profiles")
data class CachedUserProfile(
    @PrimaryKey val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val profilePic: String? = null,
    val role: String,
    val emailVerified: Boolean,
    val faceToken: String? = null,
    val salt: String? = null,
    @Embedded(prefix = "addr_") val address: CachedAddress? = null,
    val patterns: String, // JSON string
    val devices: String, // JSON string
    val faceIds: String, // JSON string
    val createdAt: String,
    val updatedAt: String,
    val lastFetched: Long = System.currentTimeMillis()
)

/**
 * Address embedded entity (used in both merchant and user profiles)
 */
data class CachedAddress(
    val address1: String? = null,
    val address2: String? = null,
    val city: String? = null,
    val state: String? = null,
    val pincode: String? = null
)

@Entity(tableName = "linked_devices")
data class CachedDevice(
    @PrimaryKey val _id: String,
    val deviceName: String,
    val isPrimary: Boolean,
    val createdAt: String,
    val lastFetched: Long // ✅ timestamp for cache freshness
)

fun DeviceItem.toCached(): CachedDevice =
    CachedDevice(
        _id = _id,
        deviceName = deviceName,
        isPrimary = isPrimary,
        createdAt = createdAt,
        lastFetched = System.currentTimeMillis()
    )

fun CachedDevice.toApiModel(): DeviceItem =
    DeviceItem(
        _id = _id,
        deviceName = deviceName,
        isPrimary = isPrimary,
        createdAt = createdAt
    )

/**
 * Type Converters for Room (converts complex types to/from strings)
 */
class ProfileTypeConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: String?): List<String> {
        if (value.isNullOrEmpty()) return emptyList()
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun toStringList(list: List<String>?): String {
        return gson.toJson(list ?: emptyList())
    }
}

// ==========================================
// Extension Functions for Easy Conversion
// ==========================================

/**
 * Convert API MerchantProfileData to cached entity
 */
fun com.example.byosync_merchant.merchant.models.MerchantProfileData.toCached(): CachedMerchantProfile {
    val gson = Gson()
    return CachedMerchantProfile(
        id = this.id,
        email = this.email,
        firstName = this.firstName,
        lastName = this.lastName,
        phoneNumber = this.phoneNumber,
        profilePic = this.profilePic,
        role = this.role,
        merchantName = this.merchantName,
        gstNumber = this.gstNumber,
        emailVerified = this.emailVerified,
        faceToken = this.faceToken,
        salt = this.salt,
        isMerchant = this.isMerchant,
        address = this.address?.let {
            CachedAddress(
                address1 = it.address1,
                address2 = it.address2,
                city = it.city,
                state = it.state,
                pincode = it.pincode
            )
        },
        patterns = gson.toJson(this.pattern),
        devices = gson.toJson(this.devices),
        faceIds = gson.toJson(this.faceId),
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        lastFetched = System.currentTimeMillis()
    )
}

/**
 * Convert cached entity back to API model
 */
fun CachedMerchantProfile.toApiModel(): com.example.byosync_merchant.merchant.models.MerchantProfileData {
    val gson = Gson()
    val listType = object : TypeToken<List<String>>() {}.type

    return com.example.byosync_merchant.merchant.models.MerchantProfileData(
        id = this.id,
        email = this.email,
        firstName = this.firstName,
        lastName = this.lastName,
        phoneNumber = this.phoneNumber,
        profilePic = this.profilePic,
        role = this.role,
        merchantName = this.merchantName,
        gstNumber = this.gstNumber,
        emailVerified = this.emailVerified,
        faceToken = this.faceToken,
        salt = this.salt,
        isMerchant = this.isMerchant,
        address = this.address?.let {
            com.example.byosync_merchant.merchant.models.MerchantAddress(
                address1 = it.address1,
                address2 = it.address2,
                city = it.city,
                state = it.state,
                pincode = it.pincode
            )
        },
        pattern = gson.fromJson(this.patterns, listType),
        devices = gson.fromJson(this.devices, listType),
        faceId = gson.fromJson(this.faceIds, listType),
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        v = 0
    )
}

/**
 * Convert API UserProfileData to cached entity
 */
fun com.example.byosync_merchant.user.models.UserProfileData.toCached(): CachedUserProfile {
    val gson = Gson()
    return CachedUserProfile(
        id = this._id,
        email = this.email,
        firstName = this.firstName,
        lastName = this.lastName,
        phoneNumber = this.phoneNumber,
        profilePic = this.profilePic,
        role = this.role,
        emailVerified = this.emailVerified,
        faceToken = this.faceToken,
        salt = this.salt,
        address = this.address?.let {
            CachedAddress(
                address1 = it.address1,
                address2 = it.address2,
                city = it.city,
                state = it.state,
                pincode = it.pincode
            )
        },
        patterns = gson.toJson(this.pattern),
        devices = gson.toJson(this.devices),
        faceIds = gson.toJson(this.faceId),
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        lastFetched = System.currentTimeMillis()
    )
}

/**
 * Convert cached entity back to API model
 */
fun CachedUserProfile.toApiModel(): com.example.byosync_merchant.user.models.UserProfileData {
    val gson = Gson()
    val listType = object : TypeToken<List<String>>() {}.type

    return com.example.byosync_merchant.user.models.UserProfileData(
        _id = this.id,
        email = this.email,
        firstName = this.firstName,
        lastName = this.lastName,
        phoneNumber = this.phoneNumber,
        profilePic = this.profilePic,
        role = this.role,
        emailVerified = this.emailVerified,
        faceToken = this.faceToken,
        salt = this.salt,
        address = this.address?.let {
            com.example.byosync_merchant.user.models.UserAddress(
                address1 = it.address1,
                address2 = it.address2,
                city = it.city,
                state = it.state,
                pincode = it.pincode
            )
        },
        pattern = gson.fromJson(this.patterns, listType),
        devices = gson.fromJson(this.devices, listType),
        faceId = gson.fromJson(this.faceIds, listType),
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        __v = 0
    )
}