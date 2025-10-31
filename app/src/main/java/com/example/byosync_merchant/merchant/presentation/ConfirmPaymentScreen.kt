package com.example.byosync_merchant.merchant.presentation


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmPaymentScreen(
    navController: NavController,
    amount: Double,
    createOrderVM: CreateOrderViewModel
) {
    val TAG = "ConfirmPaymentScreen"
    val context = LocalContext.current
    val orderState by createOrderVM.state.collectAsState()

    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "Opened", "Amount=$amount")
        createOrderVM.resetState()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFF0F7FF), Color.White)
                )
            )
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 🔹 Header
            Text(
                text = stringResource(R.string.confirm_payment_title),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2D3748)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 🔹 Amount
            Text(
                text = stringResource(R.string.confirm_payment_about_to_pay),
                fontSize = 16.sp,
                color = Color(0xFF64748B)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = context.getString(R.string.confirm_payment_amount, String.format("%.2f", amount)),
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4B548D)
            )

            Spacer(modifier = Modifier.height(40.dp))

            // 🔹 Confirm & Cancel buttons
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        AppLogger.i(TAG, "[UI] Cancel clicked → popBackStack()")
                        navController.popBackStack()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .padding(end = 8.dp)
                ) {
                    Text(stringResource(R.string.confirm_payment_cancel), fontSize = 16.sp)
                }

                Button(
                    onClick = {
                        AppLogger.i(TAG, "[UI] Confirm clicked → createOrder() called")
                        createOrderVM.createOrder(amount = amount, currency = "INR")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .padding(start = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    listOf(Color(0xFF4B548D), Color(0xFF5B6DAF))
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
                                stringResource(R.string.confirm_payment_confirm),
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            // 🔹 Handle response
            when (val state = orderState) {
                is CreateOrderState.Success -> {
                    LaunchedEffect(state) {
                        AppLogger.i(TAG, "[SUCCESS] → ${state.message}")
                        navController.navigate(
                            Screen.PaymentSuccess.createRoute(
                                amount,
                                context.getString(R.string.confirm_payment_customer_param)
                            )
                        ) {
                            popUpTo(Screen.ConfirmPayment.route) { inclusive = true }
                        }
                    }
                }
                is CreateOrderState.Error -> {
                    LaunchedEffect(state) {
                        AppLogger.e(TAG, "[ERROR] ${state.error}")
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = state.error,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
                else -> Unit
            }
        }
    }
}