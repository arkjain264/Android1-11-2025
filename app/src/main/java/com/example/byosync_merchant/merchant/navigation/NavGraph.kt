package com.example.byosync_merchant.merchant.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.example.byosync_merchant.merchant.MerchantMainScaffold
import com.example.byosync_merchant.merchant.ViewModels.*
import com.example.byosync_merchant.merchant.presentation.*

@RequiresApi(Build.VERSION_CODES.O)
fun NavGraphBuilder.merchantNavGraph(
    rootNavController: NavHostController,
    startDestination: String = Screen.Auth.route // default fallback
) {
    navigation(
        startDestination = startDestination,
        route = "merchant_nav"
    ) {
        // Splash
        composable(Screen.Splash.route) {
            SplashScreen(navController = rootNavController)
        }

        // Auth
        composable(Screen.Auth.route) {
            val phoneOtpVM: PhoneOtpViewModel = hiltViewModel()
            val merchantVM: MerchantRegisterViewModel = hiltViewModel()
            val loginVM: LoginViewModel = hiltViewModel()
            val linkedDevicesVM: LinkedDevicesViewModel = hiltViewModel()

            AuthScreen(
                phoneOtpViewModel = phoneOtpVM,
                merchantRegisterViewModel = merchantVM,
                loginViewModel = loginVM,
                onRegisterSuccess = {
                    linkedDevicesVM.fetchDevices()
                    rootNavController.navigate(Screen.FaceRegistration.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onLoginSuccess = {
                    rootNavController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        // Face Registration
        composable(Screen.FaceRegistration.route) {
            FaceRegistrationScreen(
                navController = rootNavController,
                onFinish = {
                    rootNavController.navigate(Screen.Main.route) {
                        popUpTo(Screen.FaceRegistration.route) { inclusive = true }
                    }
                }
            )
        }

        // Main Merchant Area
        composable(Screen.Main.route) {
            MerchantMainScaffold(rootNavController)
        }
    }
}
