package com.example.byosync_merchant.user

import android.util.Log

object AppLogging {
    private const val DEBUG_MODE = true  // 🔹 Toggle off in production

    fun d(tag: String, message: String) {
        if (DEBUG_MODE) Log.d(tag, message)
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        if (DEBUG_MODE) Log.e(tag, message, throwable)
    }

    fun i(tag: String, message: String) {
        if (DEBUG_MODE) Log.i(tag, message)
    }
}
