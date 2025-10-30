package com.example.byosync_merchant.user.navigation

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
import com.example.byosync_merchant.user.presentation.*
import com.example.byosync_merchant.user.viewmodels.UserRegisterViewModel
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
fun NavGraphBuilder.userNavGraph(
    rootNavController: NavHostController,
    startDestination: String = Screen_User.Auth.route
) {
    val tag = "UserNavGraph"
    AppLogger.screen(tag, "NavigationGraph", "User graph initialized with start=$startDestination")

    navigation(
        startDestination = startDestination,
        route = "user_nav"
    ) {

        // 🟦 Splash
        composable(Screen_User.Splash.route) {
            AppLogger.screen(tag, "UserSplashScreen", "Opened")
            UserSplashScreen(navController = rootNavController)
        }

        // 🟩 Auth Screen (Login or Register → goes to Consent)
        composable(Screen_User.Auth.route) {
            AppLogger.screen(tag, "AuthScreen_User", "Opened — Initializing ViewModels")

            val phoneOtpVM: PhoneOtpViewModel = hiltViewModel()
            val userRegisterVM: UserRegisterViewModel = hiltViewModel()
            val loginVM: LoginViewModel = hiltViewModel()
            val linkedDevicesVM: LinkedDevicesViewModel = hiltViewModel()
            val sessionManager = remember { SessionManager(context.dataStore) }
            val scope = rememberCoroutineScope()

            AuthScreen(
                navController = rootNavController,
                phoneOtpViewModel = phoneOtpVM,
                userRegisterViewModel = userRegisterVM,
                loginViewModel = loginVM,
                onRegisterSuccess = {
                    // Not used
                },
                onLoginSuccess = {
                    AppLogger.screen(tag, "AuthScreen", "Login success → Navigating to Main")
                    scope.launch {
                        sessionManager.markLoggedIn() // ✅ Mark logged in
                    }
                    rootNavController.navigate(Screen_User.Main.route) {
                        AppLogger.screen(tag, "Navigation", "Auth → Main")
                        popUpTo(Screen_User.Auth.route) { inclusive = true }
                    }
                },
                onRegisterRequested = {
                    AppLogger.screen(tag, "AuthScreen", "Register clicked → UserConsentScreen")
                    rootNavController.navigate(Screen_User.Consent.route)
                }
            )
        }


        // 🟨 User Consent Screen (after clicking Register)
        composable(Screen_User.Consent.route) {
            AppLogger.screen(tag, "UserConsentScreen", "Opened")
            UserConsentScreen(navController = rootNavController)
        }

        // 🟧 Register Flow (after Accept on Consent)
        composable(Screen_User.Register.route) {
            AppLogger.screen(tag, "UserRegisterFlow", "Opened via Consent")

            val phoneOtpVM: PhoneOtpViewModel = hiltViewModel()
            val userRegisterVM: UserRegisterViewModel = hiltViewModel()
            val linkedDevicesVM: LinkedDevicesViewModel = hiltViewModel()
            val sessionManager = remember { SessionManager(context.dataStore) }
            val scope = rememberCoroutineScope()

            RegisterFlow_User(
                onBack = { rootNavController.popBackStack() },
                onRegisterSuccess = {
                    AppLogger.screen(tag, "RegisterFlow_User", "Register success → FaceRegistration")
                    scope.launch {
                        sessionManager.markRegistered() // ✅ Mark registered
                    }
                    linkedDevicesVM.fetchDevices()

                    rootNavController.navigate(Screen_User.FaceRegistration.route) {
                        AppLogger.screen(tag, "Navigation", "RegisterFlow → FaceRegistration")
                        popUpTo(Screen_User.Register.route) { inclusive = true }
                    }
                },
                phoneOtpViewModel = phoneOtpVM,
                userRegisterViewModel = userRegisterVM
            )
        }

        // 🟦 Face Registration Screen (after successful registration)
        composable(Screen_User.FaceRegistration.route) {
            AppLogger.screen(tag, "FaceRegistrationScreen", "Opened")

            FaceRegistrationScreen(
                navController = rootNavController,
                onFinish = {
                    AppLogger.screen(tag, "FaceRegistrationScreen", "Completed → Navigating to Main")
                    rootNavController.navigate(Screen_User.Main.route) {
                        popUpTo(Screen_User.FaceRegistration.route) { inclusive = true }
                    }
                }
            )
        }

        // 🟩 Main User Area (home + bottom nav)
        composable(Screen_User.Main.route) {
            AppLogger.screen(tag, "UserMainScaffold", "Opened — entering main user area")
            UserMainScaffold(rootNavController)
        }
    }
}

