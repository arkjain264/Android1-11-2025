package com.example.byosync_merchant.merchant.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.example.byosync_merchant.MyApp.Companion.context
import com.example.byosync_merchant.SessionManager
import com.example.byosync_merchant.common.ViewModel.LinkedDevicesViewModel
import com.example.byosync_merchant.common.ViewModel.LoginViewModel
import com.example.byosync_merchant.common.ViewModel.PhoneOtpViewModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.presentation.FaceRegistrationScreen
import com.example.byosync_merchant.common.utils.dataStore
import com.example.byosync_merchant.merchant.MerchantMainScaffold
import com.example.byosync_merchant.merchant.ViewModels.MerchantRegisterViewModel
import com.example.byosync_merchant.merchant.presentation.*
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
fun NavGraphBuilder.merchantNavGraph(
    rootNavController: NavHostController,
    startDestination: String = Screen.Auth.route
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

        // 🟩 Auth Screen (Login or Register → goes to Consent)
        composable(Screen.Auth.route) {
            AppLogger.screen(tag, "AuthScreen", "Opened — Initializing ViewModels")

            val phoneOtpVM: PhoneOtpViewModel = hiltViewModel()
            val merchantVM: MerchantRegisterViewModel = hiltViewModel()
            val loginVM: LoginViewModel = hiltViewModel()
            val linkedDevicesVM: LinkedDevicesViewModel = hiltViewModel()
            val sessionManager = remember { SessionManager(context.dataStore) }
            val scope = rememberCoroutineScope()

            AuthScreen(
                phoneOtpViewModel = phoneOtpVM,
                merchantRegisterViewModel = merchantVM,
                loginViewModel = loginVM,
                onRegisterSuccess = {
                    // Not used anymore
                },
                onLoginSuccess = {
                    AppLogger.screen(tag, "AuthScreen", "Login success → Main")
                    scope.launch {
                        sessionManager.markLoggedIn() // ✅ Mark logged in
                    }
                    rootNavController.navigate(Screen.Main.route) {
                        AppLogger.screen(tag, "Navigation", "Auth → Main")
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onRegisterRequested = {
                    AppLogger.screen(tag, "AuthScreen", "Register clicked → ConsentScreen")
                    rootNavController.navigate(Screen.Consent.route)
                },
                navController = rootNavController
            )
        }

        // 🟨 Merchant Consent Screen (comes after clicking Register)
        composable(Screen.Consent.route) {
            AppLogger.screen(tag, "MerchantConsentScreen", "Opened")
            MerchantConsentScreen(navController = rootNavController)
        }

        // 🟧 Merchant Register Screen (after Accept on Consent)
        composable(Screen.Register.route) {
            AppLogger.screen(tag, "MerchantRegisterFlow", "Opened via Consent")
            val phoneOtpVM: PhoneOtpViewModel = hiltViewModel()
            val merchantVM: MerchantRegisterViewModel = hiltViewModel()
            val linkedDevicesVM: LinkedDevicesViewModel = hiltViewModel()
            val sessionManager = remember { SessionManager(context.dataStore) }
            val scope = rememberCoroutineScope()

            RegisterFlow(
                onBack = { rootNavController.popBackStack() },
                onRegisterSuccess = {
                    AppLogger.screen(tag, "RegisterFlow", "Register success → FaceRegistration")
                    scope.launch {
                        sessionManager.markRegistered() // ✅ Mark registered
                    }
                    linkedDevicesVM.fetchDevices()

                    rootNavController.navigate(Screen.FaceRegistration.route) {
                        AppLogger.screen(tag, "Navigation", "RegisterFlow → FaceRegistration")
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                phoneOtpViewModel = phoneOtpVM,
                merchantRegisterViewModel = merchantVM
            )
        }

        // 🟦 Face Registration Screen (after successful registration)
        composable(Screen.FaceRegistration.route) {
            AppLogger.screen(tag, "FaceRegistrationScreen", "Opened")

            FaceRegistrationScreen(
                navController = rootNavController,
                onFinish = {
                    AppLogger.screen(tag, "FaceRegistrationScreen", "Completed → Navigating to Main")
                    rootNavController.navigate(Screen.Main.route) {
                        popUpTo(Screen.FaceRegistration.route) { inclusive = true }
                    }
                }
            )
        }

        // 🟩 Main Merchant Area (dashboard + bottom nav)
        composable(Screen.Main.route) {
            AppLogger.screen(tag, "MerchantMainScaffold", "Opened — entering main merchant area")
            MerchantMainScaffold(rootNavController)
        }
    }
}
