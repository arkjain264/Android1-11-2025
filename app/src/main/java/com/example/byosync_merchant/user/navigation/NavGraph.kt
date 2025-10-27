package com.example.byosync_merchant.user.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.example.byosync_merchant.common.ViewModel.PhoneOtpViewModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.presentation.FaceRegistrationScreen
import com.example.byosync_merchant.common.ViewModel.LinkedDevicesViewModel
import com.example.byosync_merchant.user.presentation.*
import com.example.byosync_merchant.user.viewmodels.*
import com.example.byosync_merchant.common.ViewModel.LoginViewModel // shared for now

@RequiresApi(Build.VERSION_CODES.O)
fun NavGraphBuilder.userNavGraph(
    rootNavController: NavHostController,
    startDestination: String = Screen_User.Auth.route // default
) {
    val tag = "UserNavGraph"
    AppLogger.screen(tag, "NavigationGraph", "User graph initialized with start=$startDestination")

    navigation(
        startDestination = startDestination,
        route = "user_nav"
    ) {

        // 🟦 Splash Screen
        composable(Screen_User.Splash.route) {
            AppLogger.screen(tag, "SplashScreen", "Opened")
            UserSplashScreen(navController = rootNavController)
        }

        // 🟩 Auth Screen
        composable(Screen_User.Auth.route) {
            AppLogger.screen(tag, "AuthScreen", "Opened — Initializing ViewModels")

            // Initialize shared viewmodels
            val phoneOtpVM: PhoneOtpViewModel = hiltViewModel()
            AppLogger.d(tag, "PhoneOtpViewModel initialized")

            val userRegisterVM: UserRegisterViewModel = hiltViewModel()
            AppLogger.d(tag, "UserRegisterViewModel initialized")

            val loginVM: LoginViewModel = hiltViewModel()
            AppLogger.d(tag, "LoginViewModel initialized")

            val linkedDevicesVM: LinkedDevicesViewModel = hiltViewModel()
            AppLogger.d(tag, "LinkedDevicesViewModel initialized")

            AuthScreen(
                phoneOtpViewModel = phoneOtpVM,
                userRegisterViewModel = userRegisterVM,
                loginViewModel = loginVM,
                onRegisterSuccess = {
                    AppLogger.screen(tag, "AuthScreen", "Register success → Fetching linked devices")
                    linkedDevicesVM.fetchDevices()
                    AppLogger.d(tag, "LinkedDevicesViewModel.fetchDevices() triggered")

                    rootNavController.navigate(Screen_User.FaceRegistration.route) {
                        AppLogger.screen(tag, "Navigation", "Auth → FaceRegistration")
                        popUpTo(Screen_User.Auth.route) { inclusive = true }
                    }
                },
                onLoginSuccess = {
                    AppLogger.screen(tag, "AuthScreen", "Login success → Navigating to Main")
                    rootNavController.navigate(Screen_User.Main.route) {
                        AppLogger.screen(tag, "Navigation", "Auth → Main")
                        popUpTo(Screen_User.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        // 🟧 Face Registration Screen
        composable(Screen_User.FaceRegistration.route) {
            AppLogger.screen(tag, "FaceRegistrationScreen", "Opened")

            FaceRegistrationScreen(
                navController = rootNavController,
                onFinish = {
                    AppLogger.screen(
                        tag,
                        "FaceRegistrationScreen",
                        "Completed → Navigating to Main"
                    )
                    rootNavController.navigate(Screen_User.Main.route) {
                        popUpTo(Screen_User.FaceRegistration.route) { inclusive = true }
                    }
                }
            )
        }

        // 🟨 Main User Area
        composable(Screen_User.Main.route) {
            AppLogger.screen(tag, "UserMainScaffold", "Opened — entering main user area")
            UserMainScaffold(rootNavController)
        }
    }
}
