package com.example.byosync_merchant.user.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.byosync_merchant.R
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.navigation.Screen
import com.example.byosync_merchant.merchant.utility.AnimatedCheckmark
import kotlinx.coroutines.delay

@Composable
fun PaymentSuccessScreen(
    navController: NavController,
    amount: Double,
    userName: String
) {
    val TAG = "PaymentSuccessScreen"
    var animationPlayed by remember { mutableStateOf(false) }
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // 🔹 Lifecycle logging
    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "PaymentSuccessScreen", "Opened")
        animationPlayed = true
        AppLogger.i(TAG, "[UI] Animated checkmark started")

        delay(2500L)
        AppLogger.i(TAG, "[NAV] Redirecting to Dashboard after success")

        navController.navigate(Screen.Dashboard.route) {
            popUpTo(Screen.Main.route)
        }
    }

    DisposableEffect(Unit) {
        onDispose { AppLogger.screen(TAG, "PaymentSuccessScreen", "Closed") }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF0F7FF),
                        Color.White
                    )
                )
            )
            .statusBarsPadding()
            .padding(bottom = bottomInset + 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // ✅ Animated Checkmark
        Box(
            modifier = Modifier
                .padding(top = 30.dp)
                .size(120.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF10B981).copy(alpha = 0.15f),
                            Color(0xFF10B981).copy(alpha = 0.05f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedCheckmark(isPlayed = animationPlayed)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // ✅ Success Message
        Text(
            text = stringResource(R.string.payment_success_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2D3748)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ✅ Transaction Details
        Text(
            text = stringResource(
                R.string.payment_success_amount_text,
                amount,
                userName
            ),
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF4B548D),
            textAlign = TextAlign.Center,
            lineHeight = 26.sp
        )

        Spacer(modifier = Modifier.weight(1f))

        // ✅ Redirecting text
        Text(
            text = stringResource(R.string.payment_success_redirecting),
            fontSize = 14.sp,
            color = Color(0xFF64748B)
        )
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PaymentSuccessPreview() {
    val navController = rememberNavController()
    PaymentSuccessScreen(navController = navController , amount = 100.0, userName = "John Doe")
}
