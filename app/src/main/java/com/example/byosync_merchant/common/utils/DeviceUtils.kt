package com.example.byosync_merchant.common.utils

import android.content.Context

object DeviceUtils {

    fun getDeviceId(context: Context): String {
        // 🔒 production
        // return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown_device"

        // 🧪 testing
        return "1237aadkoa2227a"
    }

    fun getDeviceName(): String {
        // 🔒 production
        // val manufacturer = Build.MANUFACTURER
        // val model = Build.MODEL
        // return "${manufacturer}_${model}"

        // 🧪 testing
        return "s289"
    }
}
