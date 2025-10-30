package com.example.byosync_merchant.common.mappers


import com.example.byosync_merchant.merchant.models.MerchantAddress
import com.example.byosync_merchant.merchant.models.MerchantProfileData
import com.example.byosync_merchant.user.models.UserProfileData

/**
 * Bridge mapper: Converts UserProfileData → MerchantProfileData
 * for unified profile handling in shared layers (UI, cache, etc.)
 */
fun UserProfileData.toMerchantCompatible(): MerchantProfileData {
    return MerchantProfileData(
        address = this.address?.let {
            MerchantAddress(
                address1 = it.address1,
                address2 = it.address2,
                city = it.city,
                state = it.state,
                pincode = it.pincode
            )
        },
        id = this._id,
        email = this.email,
        firstName = this.firstName,
        lastName = this.lastName,
        phoneNumber = this.phoneNumber,
        pattern = this.pattern,
        profilePic = this.profilePic,
        devices = this.devices,
        faceId = this.faceId,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        v = this.__v,
        emailVerified = this.emailVerified,
        role = this.role,
        faceToken = this.faceToken,
        gstNumber = null,
        merchantName = null,
        isMerchant = false,
        salt = this.salt
    )
}
