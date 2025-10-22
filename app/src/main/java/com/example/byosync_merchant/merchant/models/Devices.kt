package com.example.byosync_merchant.merchant.models

data class DeviceResponse(
    val statusCode: Int,
    val data: List<DeviceItem>,
    val message: String
)

data class DeviceItem(
    val _id: String,
    val deviceName: String,
    val isPrimary: Boolean,
    val createdAt: String
)

data class ChangePrimaryDeviceOrUnlinkDevice(
    val deviceId : String
)

data class ChangePrimaryDeviceOrUnlinkDeviceResponse(
    val message : String
)


