package com.example.byosync_merchant.common.presentation

import android.content.Intent
import com.example.byosync_merchant.common.models.ReconsTransaction
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.byosync_merchant.common.models.ReconsUiState
import com.example.byosync_merchant.common.ViewModel.ReconsViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TransactionHistoryScreen(
    navController: NavController,
    viewModel: ReconsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state: ReconsUiState by viewModel.state.collectAsState(initial = ReconsUiState.Idle)

    // 🔘 Report type selector (VIEW / EMAIL / DOWNLOAD)
    var selectedType by remember { mutableStateOf("VIEW") }

    // 📆 Time filter selector (Today / This Month / Custom)
    var selectedFilter by remember { mutableStateOf("Today") }

    // 📅 Custom date range (for Custom filter)
    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var endDate by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectingStart by remember { mutableStateOf(true) }
    val snackbarHostState = remember { SnackbarHostState() }


    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    if (state is ReconsUiState.Downloaded) {
        val file = File((state as ReconsUiState.Downloaded).filePath)

        LaunchedEffect(file) {
            val result = snackbarHostState.showSnackbar(
                message = "Report downloaded: ${file.name}",
                actionLabel = "Open"
            )

            if (result == SnackbarResult.ActionPerformed) {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    file
                )
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(context, "No PDF viewer found", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF0F7FF), Color.White)))
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomInset + 32.dp)
        ) {

            // --- HEADER ---
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        "Reconciliation Reports",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2D3748)
                    )
                    Text(
                        when (state) {
                            is ReconsUiState.Loading -> "Loading..."
                            is ReconsUiState.Success ->
                                "${(state as ReconsUiState.Success).data.size} transactions"
                            is ReconsUiState.Error ->
                                (state as ReconsUiState.Error).message
                            else -> "Choose filters below"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF64748B)
                    )
                }
            }

            // --- FILTERS (Today / Month / Custom) ---
            item {
                val filters = listOf("Today", "This Month", "Custom")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filters) { filter ->
                        GlassmorphicChip(
                            label = filter,
                            selected = selectedFilter == filter,
                            onClick = {
                                selectedFilter = filter
                                if (filter == "Custom") showDatePicker = true
                            }
                        )
                    }
                }
            }

            // --- TYPE SELECTOR (VIEW / EMAIL / DOWNLOAD) ---
            item {
                val types = listOf("VIEW", "EMAIL", "DOWNLOAD")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(types) { type ->
                        GlassmorphicChip(
                            label = type,
                            selected = selectedType == type,
                            onClick = { selectedType = type }
                        )
                    }
                }
            }

            // --- FETCH BUTTON ---
            item {
                Button(
                    onClick = {
                        scope.launch {
                            when (selectedFilter) {
                                "Today" -> viewModel.getDailyReport(
                                    date = LocalDate.now().toString(),
                                    type = selectedType
                                )
                                "This Month" -> viewModel.getMonthlyReport(
                                    month = LocalDate.now().monthValue.toString(),
                                    year = LocalDate.now().year.toString(),
                                    type = selectedType
                                )
                                "Custom" -> viewModel.getCustomReport(
                                    startDate = startDate.toString(),
                                    endDate = endDate.toString(),
                                    type = selectedType
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4B548D))
                ) {
                    Text("Fetch ${selectedFilter} Report ($selectedType)", color = Color.White)
                }
            }

            val currentState = state  // 👈 copy the delegated value to a local variable

            when (currentState) {


                is ReconsUiState.Success -> {
                    val grouped = currentState.data.groupBy { it.createdAt.substring(0, 10) }
                    grouped.forEach { (date, transactions) ->
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF0F7FF))
                                    .padding(horizontal = 24.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = date,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF4B548D)
                                )
                            }
                        }
                        items(transactions, key = { it._id }) { txn ->
                            TransactionItem(
                                txn,
                                Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                is ReconsUiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF4B548D))
                        }
                    }
                }

                is ReconsUiState.Error -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentState.message,
                                color = Color(0xFFD32F2F),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                is ReconsUiState.Idle -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Select filters and tap Fetch Report",
                                color = Color(0xFF64748B),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                is ReconsUiState.Downloaded -> {
                    item {
                        val file = File((state as ReconsUiState.Downloaded).filePath)
                        Text(
                            "Report downloaded successfully: ${file.name}",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            color = Color(0xFF4B548D)
                        )
                    }
                }
            }

        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        )
    }

    // --- Custom Date Picker Dialog ---
    if (showDatePicker) {
        DateRangePickerDialog(
            startDate = startDate,
            endDate = endDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { s, e ->
                startDate = s
                endDate = e
                showDatePicker = false
            },
            selectingStart = selectingStart
        )
    }
}

@Composable
fun GlassmorphicChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Color(0xFF4B548D) else Color.White,
        tonalElevation = if (selected) 3.dp else 1.dp
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) Color.White else Color(0xFF64748B),
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TransactionItem(transaction: ReconsTransaction, modifier: Modifier = Modifier) {
    val zonedDateTime = ZonedDateTime.parse(transaction.createdAt)
    val formattedTime = zonedDateTime.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH))

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF4B548D).copy(alpha = 0.15f),
                                Color(0xFF5B6DAF).copy(alpha = 0.25f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Transaction",
                    tint = Color(0xFF4B548D),
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.user.firstName + " " + transaction.user.lastName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF2D3748)
                )
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF64748B),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Text(
                text = "₹${transaction.amount}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4B548D)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DateRangePickerDialog(
    startDate: LocalDate,
    endDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, LocalDate) -> Unit,
    selectingStart: Boolean
) {
    var tempStart by remember { mutableStateOf(startDate) }
    var tempEnd by remember { mutableStateOf(endDate) }
    var showStartPicker by remember { mutableStateOf(selectingStart) }
    var showEndPicker by remember { mutableStateOf(!selectingStart) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(tempStart, tempEnd) }) {
                Text("OK", color = Color(0xFF4B548D))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
        },
        title = { Text("Select Date Range") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Start Date Picker
                OutlinedButton(onClick = { showStartPicker = true }) {
                    Text("Start Date: $tempStart")
                }

                // End Date Picker
                OutlinedButton(onClick = { showEndPicker = true }) {
                    Text("End Date: $tempEnd")
                }
            }
        }
    )

    if (showStartPicker) {
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = { showStartPicker = false }) {
                    Text("OK", color = Color(0xFF4B548D))
                }
            }
        ) {
            DatePicker(
                state = rememberDatePickerState(
                    initialSelectedDateMillis = tempStart.toEpochDay() * 86_400_000
                ),
                showModeToggle = false
            )
        }
    }

    if (showEndPicker) {
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = { showEndPicker = false }) {
                    Text("OK", color = Color(0xFF4B548D))
                }
            }
        ) {
            DatePicker(
                state = rememberDatePickerState(
                    initialSelectedDateMillis = tempEnd.toEpochDay() * 86_400_000
                ),
                showModeToggle = false
            )
        }
    }
}

