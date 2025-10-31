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
import androidx.compose.ui.platform.LocalContext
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
    val context = LocalContext.current
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val dummyCustomer = stringResource(R.string.scan_screen_dummy_customer)
    val lifecycleOwner = LocalLifecycleOwner.current

    // ✅ CRITICAL FIX: Reset state immediately when screen is composed
    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "ScanScreen", "Opened with amount=$amount")
        createOrderVM.resetState() // Clear any previous state
    }

    // ✅ Also clear on dispose
    DisposableEffect(Unit) {
        onDispose {
            AppLogger.screen(TAG, "ScanScreen", "Closed")
            createOrderVM.resetState()
        }
    }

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
                        createOrderVM.resetState() // Clear before going back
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

            // ✅ Camera Preview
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
                text = context.getString(R.string.scan_screen_amount_format, String.format("%.2f", amount)),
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

            // 🔹 Complete Scan Button - Just navigate to confirm, don't create order here
            Button(
                onClick = {
                    AppLogger.i(TAG, "[UI] Complete Scan clicked → Navigate to ConfirmPayment")
                    navController.navigate(Screen.ConfirmPayment.createRoute(amount))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(56.dp),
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
                    Text(
                        text = stringResource(R.string.scan_screen_button_text),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}