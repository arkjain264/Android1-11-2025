package com.example.byosync_merchant.common.ViewModel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.common.models.ReconsReportResponse
import com.example.byosync_merchant.common.models.ReconsUiState
import com.example.byosync_merchant.SessionManager
import com.example.byosync_merchant.common.models.ReconsTransaction
import com.example.byosync_merchant.common.repository.ReconsRepository
import com.example.byosync_merchant.common.utils.DateTimeUtils
import com.example.byosync_merchant.merchant.utility.ChartData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class ReconsViewModel @Inject constructor(
    private val repository: ReconsRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _role = MutableStateFlow<String?>(null)
    val role: StateFlow<String?> = _role

    private val _state = MutableStateFlow<ReconsUiState>(ReconsUiState.Idle)
    val state: StateFlow<ReconsUiState> = _state

    // 🔹 Direct access to live transactions
    val transactionsFlow: StateFlow<List<ReconsTransaction>> =
        repository.transactionsFlow

    // 🔹 Chart data flow with IST conversion
    val chartDataFlow: StateFlow<List<ChartData>> = repository.transactionsFlow
        .map { txns ->
            if (txns.isEmpty()) return@map emptyList()

            // ✅ Group by IST date (not UTC)
            val grouped = txns.groupBy {
                DateTimeUtils.formatDate(it.createdAt) // Convert to IST date
            }
                .map { (date, list) ->
                    ChartData(
                        label = formatDateLabel(date),
                        value = list.sumOf { it.amount }.toFloat(),
                        currency = "₹"
                    )
                }
                .sortedBy { it.label }

            // ✅ For single day, break down by hour (IST)
            if (grouped.size == 1) {
                return@map breakDownByHour(txns)
            }

            grouped
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // ✅ Format date labels nicely
    private fun formatDateLabel(date: String): String {
        return try {
            val parts = date.split("-")
            "${parts[1]}/${parts[2]}" // MM/DD format
        } catch (e: Exception) {
            date.substring(5) // Fallback to substring
        }
    }

    // ✅ Break down single day by hour (in IST)
    private fun breakDownByHour(transactions: List<ReconsTransaction>): List<ChartData> {
        return transactions
            .groupBy { txn ->
                // ✅ Extract IST hour (not UTC)
                DateTimeUtils.extractHour(txn.createdAt)
            }
            .map { (hour, list) ->
                ChartData(
                    label = String.format("%02d:00", hour),
                    value = list.sumOf { it.amount }.toFloat(),
                    currency = "₹"
                )
            }
            .sortedBy { it.label }
    }

    init {
        viewModelScope.launch {
            sessionManager.getUserRoleFlow().collect { savedRole ->
                _role.value = savedRole
            }
        }
    }

    // Fetchers — unified pattern
    fun getDailyReport(date: String, type: String = "VIEW") = viewModelScope.launch {
        _state.value = ReconsUiState.Loading
        val result = repository.getDailyReport(date, type)
        handleResult(result)
    }

    fun getMonthlyReport(month: String, year: String, type: String = "VIEW") = viewModelScope.launch {
        _state.value = ReconsUiState.Loading
        val result = repository.getMonthlyReport(month, year, type)
        handleResult(result)
    }

    fun getCustomReport(startDate: String, endDate: String, type: String = "VIEW") = viewModelScope.launch {
        _state.value = ReconsUiState.Loading
        val result = repository.getCustomReport(startDate, endDate, type)
        handleResult(result)
    }

    private fun handleResult(result: Result<Any>) {
        result.fold(
            onSuccess = { response ->
                when (response) {
                    is ReconsReportResponse -> {
                        if (response.statusCode == 200) {
                            val sortedList = response.data.sortedByDescending {
                                it.createdAt
                            }
                            _state.value = ReconsUiState.Success(
                                data = sortedList,
                                totalAmount = response.totalAmount,
                                totalCount = response.totalCount,
                                totalSuccessful = response.totalSuccessful
                            )
                        } else {
                            _state.value = ReconsUiState.Error("Unexpected status: ${response.statusCode}")
                        }
                    }
                    is File -> _state.value = ReconsUiState.Downloaded(response.absolutePath)
                    else -> _state.value = ReconsUiState.Error("Unknown response type")
                }
            },
            onFailure = { e ->
                _state.value = ReconsUiState.Error(e.message ?: "Network error")
            }
        )
    }
}