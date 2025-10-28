package com.example.byosync_merchant.common.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.byosync_merchant.common.models.ReconsReportResponse
import com.example.byosync_merchant.common.models.ReconsUiState
import com.example.byosync_merchant.SessionManager
import com.example.byosync_merchant.common.repository.ReconsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import kotlin.fold

@HiltViewModel
class ReconsViewModel @Inject constructor(
    private val repository: ReconsRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _role = MutableStateFlow<String?>(null)
    val role: StateFlow<String?> = _role


    private val _state = MutableStateFlow<ReconsUiState>(ReconsUiState.Idle)
    val state: StateFlow<ReconsUiState> = _state

    init {
        viewModelScope.launch {
            sessionManager.getUserRoleFlow().collect { savedRole ->
                _role.value = savedRole
            }
        }
    }

    // 🗓️ Daily Report
    fun getDailyReport(date: String, type: String) {
        viewModelScope.launch {
            _state.value = ReconsUiState.Loading
            val result = repository.getDailyReport(date, type)
            handleResult(result)
        }
    }

    // 📆 Monthly Report
    fun getMonthlyReport(month: String, year: String, type: String) {
        viewModelScope.launch {
            _state.value = ReconsUiState.Loading
            val result = repository.getMonthlyReport(month, year, type)
            handleResult(result)
        }
    }

    // 🧮 Custom Date Range Report
    fun getCustomReport(startDate: String, endDate: String, type: String) {
        viewModelScope.launch {
            _state.value = ReconsUiState.Loading
            val result = repository.getCustomReport(startDate, endDate, type)
            handleResult(result)
        }
    }

    // --- Common handler for all report calls ---
    private fun handleResult(result: Result<Any>) {
        result.fold(
            onSuccess = { response ->
                when (response) {
                    is ReconsReportResponse -> {
                        if (response.statusCode == 200)
                            _state.value = ReconsUiState.Success(response.data)
                        else
                            _state.value = ReconsUiState.Error("Unexpected status: ${response.statusCode}")
                    }
                    is File -> {
                        _state.value = ReconsUiState.Downloaded(response.absolutePath)
                    }
                    else -> _state.value = ReconsUiState.Error("Unknown response type")
                }
            },
            onFailure = { e ->
                _state.value = ReconsUiState.Error(e.message ?: "Network error")
            }
        )
    }

}
