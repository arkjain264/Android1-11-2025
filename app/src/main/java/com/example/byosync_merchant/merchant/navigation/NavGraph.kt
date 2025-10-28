package com.example.byosync_merchant.merchant.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.example.byosync_merchant.common.ViewModel.LoginViewModel
import com.example.byosync_merchant.common.ViewModel.PhoneOtpViewModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.ViewModel.LinkedDevicesViewModel
import com.example.byosync_merchant.common.presentation.FaceRegistrationScreen
import com.example.byosync_merchant.merchant.MerchantMainScaffold
import com.example.byosync_merchant.merchant.ViewModels.*
import com.example.byosync_merchant.merchant.presentation.*

@RequiresApi(Build.VERSION_CODES.O)
fun NavGraphBuilder.merchantNavGraph(
    rootNavController: NavHostController,
    startDestination: String = Screen.Auth.route // default fallback
) {
    val tag = "MerchantNavGraph"
    AppLogger.screen(tag, "NavigationGraph", "Merchant graph initialized with start=$startDestination")

    navigation(
        startDestination = startDestination,
        route = "merchant_nav"
    ) {

        // 🟦 Splash Screen
        composable(Screen.Splash.route) {
            AppLogger.screen(tag, "SplashScreen", "Opened")
            MerchantSplashScreen(navController = rootNavController)
        }

        // 🟩 Auth Screen
        composable(Screen.Auth.route) {
            AppLogger.screen(tag, "AuthScreen", "Opened — Initializing ViewModels")

            // ViewModel initialization logs
            val phoneOtpVM: PhoneOtpViewModel = hiltViewModel()
            AppLogger.d(tag, "PhoneOtpViewModel initialized")

            val merchantVM: MerchantRegisterViewModel = hiltViewModel()
            AppLogger.d(tag, "MerchantRegisterViewModel initialized")

            val loginVM: LoginViewModel = hiltViewModel()
            AppLogger.d(tag, "LoginViewModel initialized")

            val linkedDevicesVM: LinkedDevicesViewModel = hiltViewModel()
            AppLogger.d(tag, "LinkedDevicesViewModel initialized")

            AuthScreen(
                phoneOtpViewModel = phoneOtpVM,
                merchantRegisterViewModel = merchantVM,
                loginViewModel = loginVM,
                onRegisterSuccess = {
                    AppLogger.screen(tag, "AuthScreen", "Register success → Going to FaceRegisteration")
                    linkedDevicesVM.fetchDevices()
                    AppLogger.d(tag, "LinkedDevicesViewModel.fetchDevices() triggered")

                    rootNavController.navigate(Screen.FaceRegistration.route) {
                        AppLogger.screen(tag, "Navigation", "Auth → FaceRegistration")
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onLoginSuccess = {
                    AppLogger.screen(tag, "AuthScreen", "Login success → Navigating to Main")
                    rootNavController.navigate(Screen.Main.route) {
                        AppLogger.screen(tag, "Navigation", "Auth → Main")
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        // 🟧 Face Registration Screen
        composable(Screen.FaceRegistration.route) {
            AppLogger.screen(tag, "FaceRegistrationScreen", "Opened")

            FaceRegistrationScreen(
                navController = rootNavController,
                onFinish = {
                    AppLogger.screen(
                        tag,
                        "FaceRegistrationScreen",
                        "Completed → Navigating to Main"
                    )
                    rootNavController.navigate(Screen.Main.route) {
                        popUpTo(Screen.FaceRegistration.route) { inclusive = true }
                    }
                }
            )
        }

        // 🟨 Main Merchant Area
        composable(Screen.Main.route) {
            AppLogger.screen(tag, "MerchantMainScaffold", "Opened — entering main merchant area")
            MerchantMainScaffold(rootNavController)
        }
    }
}
