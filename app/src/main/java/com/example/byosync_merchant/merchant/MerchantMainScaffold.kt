package com.example.byosync_merchant.merchant

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.byosync_merchant.merchant.ViewModels.*
import com.example.byosync_merchant.merchant.components.MerchantBottomNavBar
import com.example.byosync_merchant.merchant.navigation.Screen
import com.example.byosync_merchant.merchant.presentation.*

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MerchantMainScaffold(rootNavController: NavHostController) {

    // 🧭 Create a local nav controller for merchant main screens
    val innerNavController = rememberNavController()

    Scaffold(
        bottomBar = { MerchantBottomNavBar(innerNavController) } // ✅ persistent bottom nav
    ) { innerPadding ->

        // 🗺️ Merchant main navigation
        NavHost(
            navController = innerNavController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {

            // 🏠 Dashboard / Home
            composable(Screen.Dashboard.route) {
                val logoutViewModel: LogoutViewModel = hiltViewModel()
                HomeScreen(
                    navController = innerNavController,
                    logoutViewModel = logoutViewModel
                )
            }

            // 📜 Transaction History
            composable(Screen.Transaction.route) {
                TransactionHistoryScreen(navController = rootNavController)
            }

            // 📷 Scan
            composable(Screen.Scan.route) { backStackEntry ->
                val amountString = backStackEntry.arguments?.getString("amount") ?: "0.0"
                val amount = amountString.toDoubleOrNull() ?: 0.0
                ScanScreen(
                    navController = innerNavController,
                    amount = amount
                )
            }

            // ✅ Payment Success
            composable(Screen.PaymentSuccess.route) { backStackEntry ->
                val amount = backStackEntry.arguments?.getString("amount")?.toDoubleOrNull() ?: 0.0
                val userName = backStackEntry.arguments?.getString("userName") ?: "Customer"
                PaymentSuccessScreen(
                    navController = innerNavController,
                    amount = amount,
                    userName = userName
                )
            }

            // 👤 Profile (no bottom bar)
            composable(Screen.Profile.route) {
                val merchantProfileVM: MerchantProfileViewModel = hiltViewModel()
                val merchantProfileUpdateVM: MerchantProfileUpdateViewModel = hiltViewModel()
                ProfileScreen(
                    navController = innerNavController,
                    merchantProfileViewModel = merchantProfileVM,
                    merchantProfileUpdateViewModel = merchantProfileUpdateVM
                )
            }

            // 🔗 Linked Devices (no bottom bar)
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
