package com.example.byosync_merchant.user.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import kotlinx.coroutines.delay
import com.example.byosync_merchant.user.navigation.Screen_User
// import com.example.byosync_merchant.SessionManager // optional for later session restore

@Composable
fun UserSplashScreen(navController: NavController) {
    var isNavigated by remember { mutableStateOf(false) }

    // 🌈 Background gradient (user theme: teal → blue)
    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF00BFA5),  // teal
            Color(0xFF2196F3)   // blue
        )
    )

    // 🕒 Delay & navigate to Auth
    LaunchedEffect(Unit) {
        delay(1500)
        if (!isNavigated) {
            isNavigated = true
            navController.navigate(Screen_User.Auth.route) {
                popUpTo(Screen_User.Splash.route) { inclusive = true }
            }
        }
    }

    // 🧩 Splash UI
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "ByoSync User",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            CircularProgressIndicator(
                color = Color.White.copy(alpha = 0.85f),
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
