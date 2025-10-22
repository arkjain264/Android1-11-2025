package com.example.byosync_merchant.merchant.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.example.byosync_merchant.merchant.ViewModels.*
import com.example.byosync_merchant.merchant.presentation.*

@RequiresApi(Build.VERSION_CODES.O)
fun NavGraphBuilder.merchantNavGraph(rootNavController: NavHostController) {

    navigation(
        startDestination = Screen.Auth.route,
        route = "merchant_nav"
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController = rootNavController)
        }

        composable(Screen.Auth.route) {
            val phoneOtpViewModel: PhoneOtpViewModel = hiltViewModel()
            val merchantViewModel: MerchantViewModel = hiltViewModel()
            val loginViewModel: LoginViewModel = hiltViewModel()
            val linkedDevicesViewModel: LinkedDevicesViewModel = hiltViewModel()

            AuthScreen(
                phoneOtpViewModel = phoneOtpViewModel,
                merchantViewModel = merchantViewModel,
                loginViewModel = loginViewModel,
                onRegisterSuccess = {
                    linkedDevicesViewModel.fetchDevices()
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

        navigation(
            startDestination = Screen.Dashboard.route,
            route = Screen.Main.route
        ) {
            composable(Screen.Dashboard.route) {
                val logoutViewModel: LogoutViewModel = hiltViewModel()
                HomeScreen(navController = rootNavController, logoutViewModel = logoutViewModel)
            }

            composable(Screen.Profile.route) {
                val merchantProfileViewModel: MerchantProfileViewModel = hiltViewModel()
                val merchantProfileUpdateViewModel: MerchantProfileUpdateViewModel = hiltViewModel()
                ProfileScreen(
                    navController = rootNavController,
                    merchantProfileViewModel = merchantProfileViewModel,
                    merchantProfileUpdateViewModel = merchantProfileUpdateViewModel,
                )
            }

            composable(Screen.LinkedDevices.route) {
                val linkedDevicesViewModel: LinkedDevicesViewModel = hiltViewModel()
                LinkedDevicesScreen(
                    navController = rootNavController,
                    viewModel = linkedDevicesViewModel
                )
            }
        }
    }
}
