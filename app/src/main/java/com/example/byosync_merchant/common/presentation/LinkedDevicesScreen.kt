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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.ViewModel.LinkedDevicesViewModel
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

    val currentDeviceId = viewModel.newDeviceId
    val primaryDevice = devices.find { it.isPrimary }
    val currentDevice = devices.find { it._id == currentDeviceId }
    val isCurrentPrimary = primaryDevice?._id == currentDeviceId

    // 🔹 Lifecycle
    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "LinkedDevicesScreen", "Opened")
        viewModel.fetchDevices()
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
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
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
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF1E3A8A))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Manage your connected devices and change the primary device if needed.",
                        fontSize = 14.sp,
                        color = Color(0xFF1E3A8A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 🔘 Quick Summary Header
            if (devices.isNotEmpty()) {
                SummarySection(
                    primaryName = primaryDevice?.deviceName ?: "N/A",
                    currentName = currentDevice?.deviceName ?: "Unknown Device",
                    isSame = isCurrentPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 🔄 Device List
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF1E3A8A))
                    }
                }

                devices.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No linked devices found.", color = Color.Gray)
                    }
                }

                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(devices) { device ->
                            val isPrimary = device.isPrimary
                            val isCurrent = device._id == currentDeviceId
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

/* 🔹 New Quick Summary Section */
@Composable
fun SummarySection(primaryName: String, currentName: String, isSame: Boolean) {
    val primaryBlue = Color(0xFF1E3A8A)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Device Summary",
                fontWeight = FontWeight.Bold,
                color = primaryBlue,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (isSame) {
                Text(
                    text = "✅ This device is your Primary Device ($primaryName)",
                    color = Color(0xFF16A34A),
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            } else {
                Text(
                    text = "Primary Device: $primaryName",
                    color = primaryBlue,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Current Device: $currentName",
                    color = Color(0xFF2563EB),
                    fontSize = 14.sp
                )
            }
        }
    }
}

/* 🔹 Device Card (with combined Primary + Current badges) */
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = "Device",
                    tint = if (isPrimary) Color(0xFF1E3A8A) else Color.Gray,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(deviceName, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text("Last active: $lastActive", color = Color.Gray, fontSize = 12.sp)
                }

                if (!isPrimary) {
                    IconButton(onClick = {
                        AppLogger.i(TAG, "[UI] Unlink clicked → $deviceId")
                        onUnlink()
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Unlink", tint = Color(0xFFEF4444))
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
                    when {
                        isPrimary && isCurrent -> {
                            Surface(
                                color = Color(0xFF2563EB).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    "Primary (This Device)",
                                    color = Color(0xFF2563EB),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        isPrimary -> {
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

                        isCurrent -> {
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
                }

                if (!isPrimary) {
                    TextButton(onClick = {
                        AppLogger.i(TAG, "[UI] Make Primary clicked → $deviceId")
                        onChangePrimary()
                    }) {
                        Text("Make Primary", color = Color(0xFF1E3A8A), fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
