package com.example.byosync_merchant.common.logging

import android.os.Environment
import android.util.Log
import com.example.byosync_merchant.MyApp
import timber.log.Timber
import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Unified App Logger for ByoSync.
 *
 * ✅ Dual Output:
 *   - Logcat via Timber
 *   - Local File (/sdcard/ByoSyncLogs/byosync_log_YYYY-MM-DD.txt)
 *
 * ✅ Handles:
 *   - General logs (info, debug, error)
 *   - Screen navigation events
 *   - API calls (with request/response + latency)
 *   - Camera events (open/close/timing)
 *
 * ✅ Thread-safe + lightweight
 */
object AppLogger {

    private val logDir: File by lazy {
        val context = MyApp.context // use the real initialized context
        val dir = File(context.getExternalFilesDir(null), "ByoSyncLogs")
        if (!dir.exists()) dir.mkdirs()
        Log.d("AppLoggerCheck", "📁 Using log directory: ${dir.absolutePath}")
        dir
    }

    private val lock = ReentrantLock()

    // Date formatter for timestamps and filenames
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())
    private val fileDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    init {
        try {
            if (!logDir.exists()) {
                logDir.mkdirs()
            }
        } catch (e: Exception) {
            Log.e("AppLogger", "Failed to create log directory: ${e.message}")
        }

    }

    // region === Core Logging ===
    fun d(tag: String, message: String) {
        Timber.tag(tag).d(message)
        writeToFile("DEBUG", tag, message)
    }

    fun i(tag: String, message: String) {
        Timber.tag(tag).i(message)
        writeToFile("INFO", tag, message)
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        Timber.tag(tag).e(throwable, message)
        writeToFile("ERROR", tag, "$message ${throwable?.stackTraceToString() ?: ""}")
    }
    // endregion

    // region === Specialized Helpers ===

    /** Logs a camera event (open/close/focus/time etc.) */
    fun camera(tag: String, event: String, timeTakenMs: Long? = null) {
        val msg = if (timeTakenMs != null)
            "$event | timeTaken=${timeTakenMs}ms"
        else event
        i(tag, "[CAMERA] $msg")
    }

    /** Logs a screen navigation or lifecycle event */
    fun screen(tag: String, screenName: String, event: String) {
        i(tag, "[SCREEN] $screenName → $event")
    }

    /** Logs API calls with latency + request/response bodies */
    fun api(
        tag: String,
        url: String,
        requestBody: String? = null,
        responseBody: String? = null,
        timeTakenMs: Long? = null
    ) {
        val msg = buildString {
            append("[API] $url")
            timeTakenMs?.let { append(" | timeTaken=${it}ms") }
            requestBody?.let { append("\n→ Request: $it") }
            responseBody?.let { append("\n← Response: $it") }
        }
        i(tag, msg)
    }
    // endregion

    // region === File Writer ===
    private fun writeToFile(level: String, tag: String, message: String) {
        val timestamp = dateFormat.format(Date())
        val line = "[$timestamp] [$level] [$tag] $message\n"

        lock.withLock {
            try {
                val fileName = "byosync_log_${fileDateFormat.format(Date())}.txt"
                val logFile = File(logDir, fileName)
                FileWriter(logFile, true).use { fw ->
                    fw.append(line)
                }
            } catch (ioe: IOException) {
                Log.e("AppLogger", "Failed to write log: ${ioe.message}")
            }
        }
    }

    // region === Debug Self-Check ===
    fun verifyLoggingPath() {
        try {
            Log.d("AppLoggerCheck", "🔍 Log directory absolute path: ${logDir.absolutePath}")
            if (!logDir.exists()) {
                logDir.mkdirs()
                Log.d("AppLoggerCheck", "📁 Log directory created at: ${logDir.absolutePath}")
            } else {
                Log.d("AppLoggerCheck", "✅ Log directory already exists.")
            }

            // Write a quick test line
            val testFile = File(logDir, "byosync_log_test.txt")
            FileWriter(testFile, true).use { fw ->
                fw.append("[${dateFormat.format(Date())}] [TEST] AppLogger path verification successful.\n")
            }

            Log.d("AppLoggerCheck", "📝 Test log written to: ${testFile.absolutePath}")
        } catch (e: Exception) {
            Log.e("AppLoggerCheck", "❌ Log path verification failed: ${e.message}")
        }
    }
// endregion

    // endregion
}
