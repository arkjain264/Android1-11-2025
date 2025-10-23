package com.example.byosync_merchant.merchant

import android.app.Activity
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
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

    // 🔙 Custom back handling logic
    BackHandler(enabled = true) {
        if (currentRoute != Screen.Dashboard.route) {
            innerNavController.navigate(Screen.Dashboard.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            if (System.currentTimeMillis() - backPressedTime < 2000) {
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
            }
        }
    }

    // 🎯 define which routes should show the bottom bar
    val routesWithBottomBar = listOf(
        Screen.Dashboard.route,
        Screen.Transaction.route,
        Screen.Scan.route
    )

    Scaffold(
        bottomBar = {
            if (currentRoute in routesWithBottomBar) {
                MerchantBottomNavBar(innerNavController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = innerNavController,
            startDestination = Screen.Dashboard.route
        ) {

            composable(Screen.Dashboard.route) {
                val logoutViewModel: LogoutViewModel = hiltViewModel()
                HomeScreen(
                    navController = innerNavController,
                    logoutViewModel = logoutViewModel
                )
            }

            composable(Screen.Transaction.route) {
                TransactionHistoryScreen(navController = rootNavController)
            }

            composable(Screen.Scan.route) { backStackEntry ->
                val amountString = backStackEntry.arguments?.getString("amount") ?: "0.0"
                val amount = amountString.toDoubleOrNull() ?: 0.0
                ScanScreen(
                    navController = innerNavController,
                    amount = amount
                )
            }

            composable(Screen.PaymentSuccess.route) { backStackEntry ->
                val amount = backStackEntry.arguments?.getString("amount")?.toDoubleOrNull() ?: 0.0
                val userName = backStackEntry.arguments?.getString("userName") ?: "Customer"
                PaymentSuccessScreen(
                    navController = innerNavController,
                    amount = amount,
                    userName = userName
                )
            }

            composable(Screen.Profile.route) {
                val merchantProfileVM: MerchantProfileViewModel = hiltViewModel()
                val merchantProfileUpdateVM: MerchantProfileUpdateViewModel = hiltViewModel()
                ProfileScreen(
                    navController = innerNavController,
                    merchantProfileViewModel = merchantProfileVM,
                    merchantProfileUpdateViewModel = merchantProfileUpdateVM
                )
            }

            composable(Screen.LinkedDevices.route) {
                val linkedDevicesVM: LinkedDevicesViewModel = hiltViewModel()
                LinkedDevicesScreen(
                    navController = innerNavController,
                    viewModel = linkedDevicesVM
                )
            }
        }
    }
}
