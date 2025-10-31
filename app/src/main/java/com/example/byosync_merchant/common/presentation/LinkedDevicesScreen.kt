package com.example.byosync_merchant.common.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.byosync_merchant.R
import com.example.byosync_merchant.common.ViewModel.LinkedDevicesViewModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkedDevicesScreen(
    navController: NavController,
    viewModel: LinkedDevicesViewModel
) {
    val TAG = "LinkedDevicesScreen"
    val context = LocalContext.current

    val devices by viewModel.devices.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val isRefreshing = remember { mutableStateOf(false) }


    // ✅ Get current device ID (from VM → DeviceUtils or test fallback)
    val currentDeviceMongoId by viewModel.currentDeviceMongoId.collectAsState()
    AppLogger.d(TAG, "Current Device ID: $currentDeviceMongoId")


    // 🔹 Lifecycle
    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "LinkedDevicesScreen", "Opened")
        viewModel.fetchDevices(forceRefresh =false )
    }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "LinkedDevicesScreen", "Closed") } }

    // 🔹 Snackbars
    LaunchedEffect(successMessage, errorMessage) {
        successMessage?.let {
            AppLogger.i(TAG, "[UI] Success: $it")
            scope.launch {
                snackbarHostState.showSnackbar(it)
                viewModel.clearMessages()
            }
        }
        errorMessage?.let {
            AppLogger.e(TAG, "[UI] Error: $it")
            scope.launch {
                snackbarHostState.showSnackbar(it)
                viewModel.clearMessages()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.linked_devices_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        AppLogger.i(TAG, "[UI] Back pressed → navigateUp()")
                        navController.navigateUp()
                    }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.linked_devices_back),
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF1E3A8A))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF1E3A8A), Color(0xFFF8FAFC))
                    )
                )
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF1E3A8A))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.linked_devices_info),
                        fontSize = 14.sp,
                        color = Color(0xFF1E3A8A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            SwipeRefresh(
                state = rememberSwipeRefreshState(isRefreshing.value),
                onRefresh = {
                    AppLogger.i(TAG, "[UI] Swipe-to-refresh triggered")
                    isRefreshing.value = true
                    scope.launch {
                        viewModel.fetchDevices(forceRefresh = true)
                        isRefreshing.value = false
                    }
                },
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    isLoading && devices.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF1E3A8A))
                        }
                    }

                    devices.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(stringResource(R.string.linked_devices_empty), color = Color.Gray)
                        }
                    }

                    else -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(devices) { device ->
                                val isPrimary = device.isPrimary
                                val isCurrent = device._id == currentDeviceMongoId
                                AppLogger.d(
                                    "LinkedDevicesScreen",
                                    "Compare → list=${device._id}, current=$currentDeviceMongoId, match=$isCurrent"
                                )

                                DeviceCard(
                                    deviceName = device.deviceName,
                                    deviceId = device._id,
                                    isPrimary = isPrimary,
                                    isCurrent = isCurrent,
                                    lastActive = device.createdAt,
                                    onChangePrimary = { viewModel.changePrimaryDevice(device._id) },
                                    onUnlink = { viewModel.unlinkDevice(device._id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/* 🔹 Device Card */
@Composable
fun DeviceCard(
    deviceName: String,
    deviceId: String,
    isPrimary: Boolean,
    isCurrent: Boolean,
    lastActive: String,
    onChangePrimary: () -> Unit,
    onUnlink: () -> Unit
) {
    val TAG = "DeviceCard"
    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = stringResource(R.string.linked_devices_device_icon),
                    tint = if (isPrimary) Color(0xFF1E3A8A) else Color.Gray,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(deviceName, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(
                        context.getString(R.string.linked_devices_last_active, lastActive),
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }

                if (!isPrimary) {
                    IconButton(onClick = {
                        AppLogger.i(TAG, "[UI] Unlink clicked → $deviceId")
                        onUnlink()
                    }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = stringResource(R.string.linked_devices_unlink),
                            tint = Color(0xFFEF4444)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row {
                    if (isPrimary) {
                        ChipLabel(
                            stringResource(R.string.linked_devices_primary_chip),
                            Color(0xFF10B981)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    if (isCurrent) {
                        ChipLabel(
                            stringResource(R.string.linked_devices_current_chip),
                            Color(0xFF2563EB)
                        )
                    }
                }

                if (!isPrimary) {
                    TextButton(onClick = {
                        AppLogger.i(TAG, "[UI] Make Primary clicked → $deviceId")
                        onChangePrimary()
                    }) {
                        Text(
                            stringResource(R.string.linked_devices_make_primary),
                            color = Color(0xFF1E3A8A),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

/* 🟦 Reusable chip composable */
@Composable
private fun ChipLabel(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}