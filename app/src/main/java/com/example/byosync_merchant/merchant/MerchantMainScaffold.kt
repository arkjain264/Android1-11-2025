package com.example.byosync_merchant.merchant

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
import com.example.byosync_merchant.common.ViewModel.LogoutViewModel
import com.example.byosync_merchant.common.ViewModel.ProfileUpdateViewModel
import com.example.byosync_merchant.common.ViewModel.ReconsViewModel
import com.example.byosync_merchant.common.presentation.LinkedDevicesScreen
import com.example.byosync_merchant.common.presentation.TransactionHistoryScreen
import com.example.byosync_merchant.common.utils.dataStore
import com.example.byosync_merchant.merchant.ViewModels.*
import com.example.byosync_merchant.merchant.components.MerchantBottomNavBar
import com.example.byosync_merchant.merchant.navigation.Screen
import com.example.byosync_merchant.merchant.presentation.*

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MerchantMainScaffold(rootNavController: NavHostController) {
    val innerNavController = rememberNavController()
    val context = LocalContext.current
    val navBackStackEntry by innerNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    var backPressedTime by remember { mutableStateOf(0L) }
    val tag = "MerchantMainScaffold"

    val sessionManager = remember { SessionManager(context.dataStore) }

    AppLogger.screen(tag, "MerchantMainScaffold", "Opened")

    // 🔙 BackHandler
    BackHandler(enabled = true) {
        if (currentRoute != Screen.Dashboard.route) {
            AppLogger.screen(tag, "Navigation", "Back pressed — going to Dashboard")
            innerNavController.navigate(Screen.Dashboard.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            if (System.currentTimeMillis() - backPressedTime < 2000) {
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
                backPressedTime = System.currentTimeMillis()
                AppLogger.d(tag, "Back pressed once at Dashboard — waiting for confirmation")
            }
        }
    }

    val routesWithBottomBar = listOf(
        Screen.Dashboard.route,
        Screen.Transaction.route,
        Screen.Scan.route
    )

    val merchantProfileVM: MerchantProfileViewModel = hiltViewModel()
    val linkedDevicesVM: LinkedDevicesViewModel = hiltViewModel()

    val reconsVM : ReconsViewModel = hiltViewModel()


    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        containerColor = Color.White,
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
            if (currentRoute in routesWithBottomBar) {
                AppLogger.d(tag, "BottomBar visible on $currentRoute")
                MerchantBottomNavBar(innerNavController)
            } else {
                AppLogger.d(tag, "BottomBar hidden on $currentRoute")
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = innerNavController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                AppLogger.screen(tag, "DashboardScreen", "Opened")
                val logoutViewModel: LogoutViewModel = hiltViewModel()
                HomeScreen(
                    reconsVM = reconsVM,
                    navController = innerNavController,
                    rootNavController = rootNavController,
                    logoutViewModel = logoutViewModel,
                    merchantProfileViewModel = merchantProfileVM,
                    linkedDevicesViewModel = linkedDevicesVM,
                    sessionManager = sessionManager  // ✅ ADD THIS,
                )
            }

            composable(Screen.Transaction.route) {
                AppLogger.screen(tag, "TransactionHistoryScreen", "Opened")
                TransactionHistoryScreen(navController = rootNavController)
            }

            composable(Screen.Scan.route) { backStackEntry ->
                val amountString = backStackEntry.arguments?.getString("amount") ?: "0.0"
                val amount = amountString.toDoubleOrNull() ?: 0.0
                val scanVM: CreateOrderViewModel = hiltViewModel(backStackEntry) // 🟢 Scoped to this screen
                AppLogger.screen(tag, "ScanScreen", "Opened with amount=$amount")
                ScanScreen(
                    navController = innerNavController,
                    amount = amount,
                    createOrderVM = scanVM
                )
            }

            composable(Screen.ConfirmPayment.route) { backStackEntry ->
                val amountString = backStackEntry.arguments?.getString("amount") ?: "0.0"
                val amount = amountString.toDoubleOrNull() ?: 0.0
                val confirmVM: CreateOrderViewModel = hiltViewModel(backStackEntry) // 🟢 Scoped to this screen
                AppLogger.screen(tag, "ConfirmPaymentScreen", "Opened with amount=$amount")
                ConfirmPaymentScreen(
                    navController = innerNavController,
                    amount = amount,
                    createOrderVM = confirmVM
                )
            }



            composable(Screen.PaymentSuccess.route) { backStackEntry ->
                val amount = backStackEntry.arguments?.getString("amount")?.toDoubleOrNull() ?: 0.0
                val userName = backStackEntry.arguments?.getString("userName") ?: "Customer"
                AppLogger.screen(tag, "PaymentSuccessScreen", "Opened for $userName, amount=$amount")
                PaymentSuccessScreen(
                    navController = innerNavController,
                    amount = amount,
                    userName = userName
                )
            }

            composable(Screen.Profile.route) {
                AppLogger.screen(tag, "ProfileScreen", "Opened")
                val merchantProfileUpdateVM: ProfileUpdateViewModel = hiltViewModel()
                ProfileScreen(
                    navController = innerNavController,
                    merchantProfileViewModel = merchantProfileVM,
                    profileUpdateViewModel = merchantProfileUpdateVM
                )
            }

            composable(Screen.LinkedDevices.route) {
                AppLogger.screen(tag, "LinkedDevicesScreen", "Opened")
                LinkedDevicesScreen(
                    navController = innerNavController,
                    viewModel = linkedDevicesVM
                )
            }
        }
    }
}
