package com.example.byosync_merchant.common.repository

import android.content.Context
import android.os.Environment
import android.util.Log
import com.example.byosync_merchant.common.models.ReconsReportResponse
import com.example.byosync_merchant.common.models.ReconsTransaction
import com.example.byosync_merchant.common.retro.CommonApiService
import com.example.byosync_merchant.merchant.ReconsTransactionDeserializer
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import okhttp3.ResponseBody
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

class ReconsRepository @Inject constructor(
    private val api: CommonApiService,
    @ApplicationContext private val context: Context
) {

    private val _transactionsFlow = MutableStateFlow<List<ReconsTransaction>>(emptyList())
    val transactionsFlow: StateFlow<List<ReconsTransaction>> = _transactionsFlow

    private val gson = GsonBuilder()
        .registerTypeAdapter(ReconsTransaction::class.java, ReconsTransactionDeserializer())
        .create()


    suspend fun getDailyReport(date: String, type: String): Result<Any> =
        safeApiCall { api.getDailyReport(date, type) }

    suspend fun getMonthlyReport(month: String, year: String, type: String): Result<Any> =
        safeApiCall { api.getMonthlyReport(month, year, type) }

    suspend fun getCustomReport(startDate: String, endDate: String, type: String): Result<Any> =
        safeApiCall { api.getCustomReport(startDate, endDate, type) }

    /**
     * Generic API wrapper — supports both JSON and binary (PDF)
     */
    private inline fun safeApiCall(apiCall: () -> Response<ResponseBody>): Result<Any> {
        return try {
            val response = apiCall()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val contentType = body.contentType()?.toString() ?: ""
                if (contentType.contains("application/pdf")) {
                    val file = savePdfToStorage(body, "recons-${System.currentTimeMillis()}.pdf")
                    Result.success(file)
                } else {
                    val json = body.string()
                    Log.d("ReconsRepo", "API Response: $json") // ✅ Add this
                    val type = object : TypeToken<ReconsReportResponse>() {}.type
                    val parsed: ReconsReportResponse = gson.fromJson(json, type) // ✅ Use custom gson
                    Log.d("ReconsRepo", "Parsed ${parsed.data.size} transactions") // ✅ Add this
                    _transactionsFlow.value = parsed.data
                    Result.success(parsed)
                }
            } else {
                val msg = response.errorBody()?.string() ?: "Unknown server error"
                Result.failure(Exception("HTTP ${response.code()}: $msg"))
            }
        } catch (e: Exception) {
            Log.e("ReconsRepo", "API call failed", e)
            Result.failure(e)
        }
    }


    /**
     * Save PDF response stream to a local file
     */
    private fun savePdfToStorage(body: ResponseBody, filename: String): File {
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "ReconsReports")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, filename)

        body.byteStream().use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }

        Log.i("ReconsRepo", "PDF saved to ${file.absolutePath}")
        return file
    }
}
