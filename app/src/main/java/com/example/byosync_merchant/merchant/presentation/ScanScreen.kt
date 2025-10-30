package com.example.byosync_merchant.merchant.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.byosync_merchant.R
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.ViewModels.CreateOrderState
import com.example.byosync_merchant.merchant.ViewModels.CreateOrderViewModel
import com.example.byosync_merchant.merchant.navigation.Screen
import com.example.byosync_merchant.merchant.utility.CameraXPreview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    navController: NavController,
    amount: Double,
    createOrderVM: CreateOrderViewModel
) {
    val TAG = "ScanScreen"
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val dummyCustomer = stringResource(R.string.scan_screen_dummy_customer)
    val lifecycleOwner = LocalLifecycleOwner.current

    // ✅ Clear previous state when entering screen
    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "ScanScreen", "Opened with amount=$amount")
        createOrderVM.resetState() // ✅ IMPORTANT: Clear previous success state
    }

    DisposableEffect(Unit) {
        onDispose {
            AppLogger.screen(TAG, "ScanScreen", "Closed")
            createOrderVM.resetState() // ✅ Also clear on exit
        }
    }

    val orderState by createOrderVM.state.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF0F7FF), Color.White)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = bottomInset + 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 🔹 Top App Bar
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.scan_screen_title),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2D3748)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        AppLogger.i(TAG, "[NAV] Back pressed → popBackStack()")
                        navController.popBackStack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.scan_screen_back_desc),
                            tint = Color(0xFF4B548D)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ✅ Camera Preview (replaces icon placeholder)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                CameraXPreview(
                    lifecycleOwner = lifecycleOwner,
                    modifier = Modifier.fillMaxSize()
                )

                // Optional: Overlay guide for face positioning
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // You can add face guide overlay here if needed
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 🔹 Amount Section
            Text(
                text = stringResource(R.string.scan_screen_amount_label),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF64748B)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "₹${String.format("%.2f", amount)}",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4B548D)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 🔹 Instructions
            Text(
                text = stringResource(R.string.scan_screen_instruction),
                fontSize = 15.sp,
                color = Color(0xFF64748B),
                modifier = Modifier.padding(horizontal = 40.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 🔹 Complete Scan Button
            Button(
                onClick = {
                    AppLogger.i(TAG, "[UI] Complete Scan clicked → createOrder() called")
                    createOrderVM.createOrder(
                        merchantId = "68e9efd36e83b17238b9f2a4",
                        amount = amount,
                        currency = "INR"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(56.dp),
                enabled = orderState !is CreateOrderState.Loading,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF4B548D), Color(0xFF5B6DAF))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (orderState is CreateOrderState.Loading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.scan_screen_button_text),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }

            // 🔹 Handle Success / Error State
            when (val state = orderState) {
                is CreateOrderState.Success -> {
                    LaunchedEffect(state) {
                        AppLogger.i(TAG, "[SUCCESS] Order created → Navigating to PaymentSuccessScreen")
                        navController.navigate(Screen.PaymentSuccess.createRoute(amount, dummyCustomer)) {
                            // ✅ Remove ScanScreen from backstack
                            popUpTo(Screen.Scan.route) { inclusive = true }
                        }
                    }
                }
                is CreateOrderState.Error -> {
                    LaunchedEffect(state) {
                        AppLogger.e(TAG, "[ERROR] Order creation failed → ${state.error}")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = state.error,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 20.dp),
                        textAlign = TextAlign.Center
                    )
                }
                else -> Unit
            }
        }
    }
}