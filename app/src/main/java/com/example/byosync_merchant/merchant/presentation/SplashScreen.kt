package com.example.byosync_merchant.merchant.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import com.example.byosync_merchant.merchant.navigation.Screen
// import com.example.byosync_merchant.SessionManager // 🔕 disabled for now

@Composable
fun SplashScreen(navController: NavController) {
    val context = LocalContext.current
    // val sessionManager = remember { SessionManager(context) } // 🔕 temporarily disabled
    var isNavigated by remember { mutableStateOf(false) }

    // 🌈 Background Gradient Colors
    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF4C5BD4), Color(0xFF6F7AF8))
    )

    // 🕒 Run once to decide where to navigate
    LaunchedEffect(Unit) {
        delay(1500) // smoother delay for branding
        if (!isNavigated) {
            isNavigated = true

            // 🔕 Disabled session check — always go to Auth for now
            // if (sessionManager.isLoggedIn()) {
            //     // ✅ Go to main dashboard if cookies exist
            //     navController.navigate(Screen.Main.route) {
            //         popUpTo(Screen.Splash.route) { inclusive = true }
            //     }
            // } else {
            //     // 🚪 Go to auth screen if no cookies
            //     navController.navigate(Screen.Auth.route) {
            //         popUpTo(Screen.Splash.route) { inclusive = true }
            //     }
            // }

            // 🚪 Always start fresh
            navController.navigate(Screen.Auth.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        }
    }

    // 🧩 Simple Splash UI
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "ByoSync Merchant",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            CircularProgressIndicator(
                color = Color.White.copy(alpha = 0.8f),
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
