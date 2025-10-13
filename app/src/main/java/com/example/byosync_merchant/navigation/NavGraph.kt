package com.example.byosync_merchant.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.example.byosync_merchant.ViewModels.MerchantViewModel
import com.example.byosync_merchant.ViewModels.PhoneOtpViewModel
import com.example.byosync_merchant.presentation.AuthScreen
import com.example.byosync_merchant.presentation.HomeScreen
import com.example.byosync_merchant.presentation.PaymentSuccessScreen
import com.example.byosync_merchant.presentation.ProfileScreen
import com.example.byosync_merchant.presentation.ScanScreen
import com.example.byosync_merchant.presentation.TransactionHistoryScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Auth.route, // 👈 Start directly from Auth
        modifier = modifier
    ) {
        // ✅ Auth screen (first screen now)
        composable(Screen.Auth.route) {
            // 1. Ask Hilt for the ViewModels right here
            val phoneOtpViewModel: PhoneOtpViewModel = hiltViewModel()
            val merchantViewModel: MerchantViewModel = hiltViewModel()

            // 2. Pass the ViewModels and navigation ACTIONS to your screen
            AuthScreen(
                phoneOtpViewModel = phoneOtpViewModel,
                merchantViewModel = merchantViewModel,
                onAuthSuccess = {
                    // Navigate away when auth is done
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        // ✅ Main App Navigation Graph (Nested)
        navigation(
            startDestination = Screen.Dashboard.route,
            route = Screen.Main.route
        ) {
            composable(Screen.Dashboard.route) {
                HomeScreen(navController = navController)
            }

            composable(
                route = Screen.Scan.route,
                arguments = listOf(navArgument("amount") { type = NavType.StringType })
            ) { backStackEntry ->
                val amount = backStackEntry.arguments?.getString("amount")?.toDoubleOrNull() ?: 0.0
                ScanScreen(navController = navController, amount = amount)
            }

            composable(
                route = Screen.PaymentSuccess.route,
                arguments = listOf(
                    navArgument("amount") { type = NavType.StringType },
                    navArgument("userName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val amount = backStackEntry.arguments?.getString("amount")?.toDoubleOrNull() ?: 0.0
                val userName = backStackEntry.arguments?.getString("userName") ?: ""
                PaymentSuccessScreen(
                    navController = navController,
                    amount = amount,
                    userName = userName
                )
            }

            composable(Screen.Transaction.route) {
                TransactionHistoryScreen(navController = navController)
            }

            composable(Screen.Profile.route) {
                ProfileScreen(navController = navController)
            }
        }
    }
}
