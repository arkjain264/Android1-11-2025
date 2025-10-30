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
import com.example.byosync_merchant.SessionManager
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.ViewModel.LinkedDevicesViewModel
import com.example.byosync_merchant.common.ViewModel.ProfileUpdateViewModel
import com.example.byosync_merchant.common.ViewModel.LogoutViewModel
import com.example.byosync_merchant.common.presentation.LinkedDevicesScreen
import com.example.byosync_merchant.common.presentation.TransactionHistoryScreen
import com.example.byosync_merchant.common.utils.dataStore
import com.example.byosync_merchant.user.components.UserBottomNavBar
import com.example.byosync_merchant.user.navigation.Screen_User
import com.example.byosync_merchant.user.viewmodels.UserProfileViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun UserMainScaffold(rootNavController: NavHostController) {
    val innerNavController = rememberNavController()
    val context = LocalContext.current
    val navBackStackEntry by innerNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    var backPressedTime by remember { mutableStateOf(0L) }
    val tag = "UserMainScaffold"

    val sessionManager = remember { SessionManager(context.dataStore) }  // ✅ ADD THIS


    AppLogger.screen(tag, "UserMainScaffold", "Opened")

    // 🔙 Handle back presses with double-tap exit
    BackHandler(enabled = true) {
        if (currentRoute != Screen_User.Home.route) {
            AppLogger.screen(tag, "Navigation", "Back pressed — going to HomeScreen")
            innerNavController.navigate(Screen_User.Home.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            val now = System.currentTimeMillis()
            if (now - backPressedTime < 2000) {
                AppLogger.screen(tag, "App", "Exit confirmed via double back")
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
                backPressedTime = now
                AppLogger.d(tag, "Back pressed once at Home — waiting for confirmation")
            }
        }
    }

    // 🧭 Routes where BottomNavBar is visible
    val routesWithBottomBar = listOf(
        Screen_User.Home.route,
        Screen_User.Transaction.route,
        Screen_User.Scan.route // include Scan so bottom bar shows
    )

    // ✅ Scaffold setup
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        containerColor = Color.White,
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
            if (currentRoute in routesWithBottomBar) {
                AppLogger.d(tag, "BottomBar visible on $currentRoute")
                UserBottomNavBar(innerNavController)
            } else {
                AppLogger.d(tag, "BottomBar hidden on $currentRoute")
            }
        }
    ) { innerPadding ->
        val userProfileViewModel: UserProfileViewModel = hiltViewModel()
        val linkedDevicesVM: LinkedDevicesViewModel = hiltViewModel()



        // 🧩 Nested navigation (user inner graph)
        NavHost(
            navController = innerNavController,
            startDestination = Screen_User.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {


            // 🏠 Home
            composable(Screen_User.Home.route) {
                AppLogger.screen(tag, "HomeScreen", "Opened")
                val logoutViewModel: LogoutViewModel = hiltViewModel()
                HomeScreen(
                    navController = innerNavController,
                    rootNavController = rootNavController,
                    logoutViewModel = logoutViewModel,
                    userProfileViewModel = userProfileViewModel,
                    linkedDevicesViewModel = linkedDevicesVM,
                    sessionManager = sessionManager
                )
            }

            // 📸 Scan (CameraX)
            composable(Screen_User.Scan.route) {
                AppLogger.screen(tag, "ScanScreen", "Opened")
                ScanScreen(navController = innerNavController)
            }

            // 💳 Transactions
            composable(Screen_User.Transaction.route) {
                AppLogger.screen(tag, "TransactionHistoryScreen", "Opened")
                TransactionHistoryScreen(navController = innerNavController)
            }

            // 👤 Profile
            composable(Screen_User.Profile.route) {
                val tag = "ProfileScreen"
                AppLogger.screen(tag, "ProfileScreen", "Opened")

                val userProfileUpdateViewModel: ProfileUpdateViewModel = hiltViewModel()


                UserProfileScreen(
                    navController = innerNavController,
                    userProfileViewModel = userProfileViewModel,
                    userProfileUpdateViewModel = userProfileUpdateViewModel
                )
            }


            // 🔗 Linked Devices
            composable(Screen_User.LinkedDevices.route) {
                AppLogger.screen(tag, "LinkedDevicesScreen", "Opened")
                LinkedDevicesScreen(
                    navController = innerNavController,
                    viewModel = linkedDevicesVM
                )
            }
        }
    }
}
