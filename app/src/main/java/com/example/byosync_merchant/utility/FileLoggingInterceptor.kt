package com.example.byosync_merchant.utility

import android.content.Context
import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber
import java.io.File
import java.io.FileWriter
import java.io.IOException

class FileLoggingInterceptor(private val context: Context) : Interceptor {

    private val logFile: File by lazy {
        File(context.filesDir, "network_logs.txt")
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startTime = System.currentTimeMillis()

        // Log request
        logToFile("REQUEST -> ${request.method} ${request.url}\nHeaders: ${request.headers}\nBody: ${request.body}")

        val response = try {
            chain.proceed(request)
        } catch (e: Exception) {
            logToFile("EXCEPTION -> $e")
            throw e
        }

        val endTime = System.currentTimeMillis()
        val duration = endTime - startTime

        // Log response
        val responseBodyString = response.peekBody(Long.MAX_VALUE).string()
        logToFile("RESPONSE <- ${response.code} ${response.request.url} ($duration ms)\nBody: $responseBodyString\n")

        return response
    }

    private fun logToFile(message: String) {
        try {
            FileWriter(logFile, true).use { it.write("${System.currentTimeMillis()} : $message\n\n") }
            Timber.i(message) // Also print in Logcat if you want
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}
