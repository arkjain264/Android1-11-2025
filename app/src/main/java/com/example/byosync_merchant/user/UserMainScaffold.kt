package com.example.byosync_merchant.user.presentation

import android.app.Activity
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.byosync_merchant.user.AppLogger
import com.example.byosync_merchant.user.components.UserBottomNavBar
import com.example.byosync_merchant.user.viewmodels.*
import com.example.byosync_merchant.user.presentation.*
import com.example.byosyncuser.navigation.Screen_User

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun UserMainScaffold(rootNavController: NavHostController) {
    val TAG = "UserMainScaffold"
    val innerNavController = rememberNavController()
    val context = LocalContext.current
    val navBackStackEntry by innerNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    var backPressedTime by remember { mutableStateOf(0L) }

    AppLogger.d(TAG, "✅ UserMainScaffold initialized.")
    AppLogger.d(TAG, "Current route: $currentRoute")

    /** 🔙 Handle back presses — double tap to exit */
    BackHandler(enabled = true) {
        AppLogger.d(TAG, "Back pressed at route: $currentRoute")

        if (currentRoute != Screen_User.HomeScreen.route) {
            AppLogger.d(TAG, "Navigating back to HomeScreen.")
            innerNavController.navigate(Screen_User.HomeScreen.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            val currentTime = System.currentTimeMillis()
            if (currentTime - backPressedTime < 2000) {
                AppLogger.d(TAG, "Exiting app on double press.")
                (context as? Activity)?.finish()
            } else {
                Toast.makeText(context, "Press again to exit", Toast.LENGTH_SHORT).show()
                val vibrator = context.getSystemService(Vibrator::class.java)
                vibrator?.let {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        it.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        it.vibrate(50)
                    }
                }
                AppLogger.d(TAG, "Prompted double press exit.")
                backPressedTime = currentTime
            }
        }
    }

    /** 🎯 Routes with bottom bar visible */
    val routesWithBottomBar = listOf(
        Screen_User.HomeScreen.route,
        Screen_User.Transaction.route,
        Screen_User.Profile.route
    )

    /** ✅ Scaffold (identical to Merchant) */
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        containerColor = Color.White,
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
            if (currentRoute in routesWithBottomBar) {
                AppLogger.d(TAG, "Displaying BottomNavBar for route: $currentRoute")
                UserBottomNavBar(innerNavController)
            } else {
                AppLogger.d(TAG, "BottomNavBar hidden for route: $currentRoute")
            }
        }
    ) { innerPadding ->

        /** 🧭 Nested Navigation for user area */
        NavHost(
            navController = innerNavController,
            startDestination = Screen_User.HomeScreen.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen_User.HomeScreen.route) {
                AppLogger.d(TAG, "➡️ Entered HomeScreen")
                HomeScreen(navController = innerNavController)
            }

            composable(Screen_User.Transaction.route) {
                AppLogger.d(TAG, "➡️ Entered TransactionScreen")
                TransactionHistoryScreen(navController = innerNavController)
            }

            composable(Screen_User.Profile.route) {
                AppLogger.d(TAG, "➡️ Entered ProfileScreen")
                val profileVM: ProfileViewModel = hiltViewModel()
                ProfileScreen(
                    navController = innerNavController,
                    viewModel = profileVM
                )
            }
        }

    }
}
