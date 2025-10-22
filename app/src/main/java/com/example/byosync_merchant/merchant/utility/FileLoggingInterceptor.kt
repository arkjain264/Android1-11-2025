package com.example.byosync_merchant.merchant.utility

import android.content.Context
import okhttp3.Interceptor
import okhttp3.Response
import okio.Buffer
import org.json.JSONException
import org.json.JSONObject
import timber.log.Timber
import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class FileLoggingInterceptor(private val context: Context) : Interceptor {

    private val logFile: File by lazy { File(context.filesDir, "network_logs.txt") }
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startTime = System.currentTimeMillis()
        val startDate = dateFormat.format(Date(startTime))

        val requestBodyString = request.body?.let { bodyToString(it) } ?: "No Body"
        val prettyRequestBody = prettyPrintJson(requestBodyString)

        logToFile(
            "[$startDate] REQUEST -> ${request.method} ${request.url}\n" +
                    "Headers:\n${request.headers}\n" +
                    "Body:\n$prettyRequestBody\n"
        )

        val response = try {
            chain.proceed(request)
        } catch (e: Exception) {
            logToFile("[$startDate] EXCEPTION -> $e\n")
            throw e
        }

        val endTime = System.currentTimeMillis()
        val duration = endTime - startTime
        val endDate = dateFormat.format(Date(endTime))

        val responseBodyString = response.peekBody(Long.MAX_VALUE).string()
        val prettyResponseBody = prettyPrintJson(responseBodyString)

        logToFile(
            "[$endDate] RESPONSE <- ${response.code} ${response.request.url} (${duration}ms)\n" +
                    "Body:\n$prettyResponseBody\n" +
                    "------------------------------\n"
        )

        return response
    }

    private fun bodyToString(body: okhttp3.RequestBody): String {
        return try {
            val buffer = Buffer()
            body.writeTo(buffer)
            val charset = body.contentType()?.charset(Charsets.UTF_8) ?: Charsets.UTF_8
            buffer.readString(charset)
        } catch (e: Exception) {
            "Could not read body"
        }
    }

    private fun prettyPrintJson(json: String): String {
        return try {
            if (json.trim().startsWith("{")) {
                JSONObject(json).toString(4)
            } else {
                json
            }
        } catch (e: JSONException) {
            json
        }
    }

    private fun logToFile(message: String) {
        try {
            FileWriter(logFile, true).use { it.write("$message\n") }
            Timber.i(message)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}
