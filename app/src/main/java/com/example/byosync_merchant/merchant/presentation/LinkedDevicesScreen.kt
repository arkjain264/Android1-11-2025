package com.example.byosync_merchant.merchant.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.ViewModels.LinkedDevicesViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkedDevicesScreen(
    navController: NavController,
    viewModel: LinkedDevicesViewModel
) {
    val TAG = "LinkedDevicesScreen"
    val devices by viewModel.devices.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // 🔹 Lifecycle Logging
    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "LinkedDevicesScreen", "Opened")
        AppLogger.api(TAG, "/device/list", requestBody = null, responseBody = null)
        viewModel.fetchDevices()
    }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "LinkedDevicesScreen", "Closed") } }

    // 🔹 Handle Snackbars (Success + Error)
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
                        text = "Linked Devices",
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
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF1E3A8A)
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E3A8A), Color(0xFFF8FAFC))
                    )
                )
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFF1E3A8A)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Manage and unlink your connected devices.",
                        fontSize = 14.sp,
                        color = Color(0xFF1E3A8A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            when {
                isLoading -> {
                    AppLogger.i(TAG, "[STATE] Loading devices list")
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF1E3A8A))
                    }
                }
                devices.isEmpty() -> {
                    AppLogger.i(TAG, "[STATE] No linked devices found")
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No linked devices found.",
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                else -> {
                    AppLogger.i(TAG, "[STATE] Loaded ${devices.size} linked devices")
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(devices) { device ->
                            DeviceCard(
                                deviceName = device.deviceName,
                                deviceId = device._id,
                                isPrimary = device.isPrimary,
                                isCurrent = device._id == viewModel.newDeviceId,
                                lastActive = device.createdAt,
                                onChangePrimary = {
                                    AppLogger.i(
                                        TAG,
                                        "[ACTION] Changing primary device → ${device._id}"
                                    )
                                    viewModel.changePrimaryDevice(device._id)
                                },
                                onUnlink = {
                                    AppLogger.i(
                                        TAG,
                                        "[ACTION] Unlinking device → ${device._id}"
                                    )
                                    viewModel.unlinkDevice(device._id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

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

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = "Device Icon",
                    tint = if (isPrimary) Color(0xFF1E3A8A) else Color.Gray,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = deviceName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF111827)
                    )
                    Text(
                        text = "Last active: $lastActive",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                if (!isPrimary) {
                    IconButton(onClick = {
                        AppLogger.i(TAG, "[UI] Unlink button clicked for deviceId=$deviceId")
                        onUnlink()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Unlink Device",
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
                        Surface(
                            color = Color(0xFF10B981).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                "Primary Device",
                                color = Color(0xFF10B981),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (isCurrent) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = Color(0xFF2563EB).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                "This Device",
                                color = Color(0xFF2563EB),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                if (!isPrimary) {
                    TextButton(onClick = {
                        AppLogger.i(TAG, "[UI] Make Primary clicked for deviceId=$deviceId")
                        onChangePrimary()
                    }) {
                        Text("Make Primary", color = Color(0xFF1E3A8A), fontSize = 13.sp)
                    }
                }
            }
        }
    }
}



