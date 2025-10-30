package com.example.byosync_merchant

import android.app.Activity
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.byosync_merchant.common.ViewModel.LoginViewModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.presentation.CameraLoginScreen
import com.example.byosync_merchant.common.presentation.RoleSelectionScreen
import com.example.byosync_merchant.merchant.navigation.Screen
import com.example.byosync_merchant.merchant.navigation.merchantNavGraph
import com.example.byosync_merchant.merchant.presentation.MerchantConsentScreen
import com.example.byosync_merchant.ui.theme.primaryBlue
import com.example.byosync_merchant.user.navigation.Screen_User
import com.example.byosync_merchant.user.navigation.userNavGraph
import com.example.byosync_merchant.user.presentation.UserConsentScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainAppScaffold(
    rootNavController: NavHostController,
    sessionManager: SessionManager
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tag = "MainAppScaffold"

    // 🔹 Session state
    var isCheckingSession by remember { mutableStateOf(true) }
    var startDestination by remember { mutableStateOf("role_selection") }

    // 🔹 Back press handling
    var backPressTime by remember { mutableStateOf(0L) }
    val navBackStackEntry by rootNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // ✅ Check session on app start
    LaunchedEffect(Unit) {
        AppLogger.i(tag, "[SESSION] Checking session state...")

        val isLoggedIn = sessionManager.isLoggedInFlow().first()
        val userRole = sessionManager.getUserRole()

        AppLogger.i(tag, "[SESSION] isLoggedIn=$isLoggedIn, role=$userRole")

        startDestination = when {
            isLoggedIn && userRole != null -> {
                // User is logged in → Go directly to CameraLogin
                AppLogger.i(tag, "[SESSION] User logged in → CameraLoginScreen")
                when (userRole) {
                    "USER" -> "user_camera_login"
                    "MERCHANT" -> "merchant_camera_login"
                    else -> "role_selection"
                }
            }
            else -> {
                // Not logged in → Show role selection
                AppLogger.i(tag, "[SESSION] No active session → RoleSelectionScreen")
                "role_selection"
            }
        }

        isCheckingSession = false
    }

    // 🔙 Handle back press at root screens
    val rootScreens = listOf("role_selection", "user_camera_login", "merchant_camera_login")
    BackHandler(enabled = currentRoute in rootScreens) {
        if (System.currentTimeMillis() - backPressTime < 2000) {
            AppLogger.screen(tag, "App", "Exit via BackPress")
            (context as? Activity)?.finish()
        } else {
            Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
            backPressTime = System.currentTimeMillis()
            AppLogger.d(tag, "Back press detected (waiting for confirm)")
        }
    }

    // 🔄 Show loading while checking session
    if (isCheckingSession) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = primaryBlue)
        }
        return
    }

    // 🧩 Scaffold + Navigation
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = rootNavController,
                startDestination = startDestination
            ) {
                // 🔹 Role selection (root for new users)
                composable("role_selection") {
                    AppLogger.screen(tag, "RoleSelectionScreen", "Opened")
                    RoleSelectionScreen(navController = rootNavController)
                }

                // 🔹 Camera Login for USER (returning user)
                composable("user_camera_login") {
                    AppLogger.screen(tag, "UserCameraLogin", "Opened")
                    val loginVM: LoginViewModel = hiltViewModel()

                    CameraLoginScreen(
                        onBack = {
                            scope.launch {
                                sessionManager.clearSession()
                                rootNavController.navigate("role_selection") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                        onLoginSuccess = {
                            scope.launch {
                                sessionManager.markLoggedIn()
                                rootNavController.navigate(Screen_User.Main.route) {
                                    popUpTo("user_camera_login") { inclusive = true }
                                }
                            }
                        },
                        loginViewModel = loginVM,
                        expectedRole = "USER"
                    )
                }

                // 🔹 Camera Login for MERCHANT (returning user)
                composable("merchant_camera_login") {
                    AppLogger.screen(tag, "MerchantCameraLogin", "Opened")
                    val loginVM: LoginViewModel = hiltViewModel()

                    CameraLoginScreen(
                        onBack = {
                            scope.launch {
                                sessionManager.clearSession()
                                rootNavController.navigate("role_selection") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                        onLoginSuccess = {
                            scope.launch {
                                sessionManager.markLoggedIn()
                                rootNavController.navigate(Screen.Main.route) {
                                    popUpTo("merchant_camera_login") { inclusive = true }
                                }
                            }
                        },
                        loginViewModel = loginVM,
                        expectedRole = "MERCHANT"
                    )
                }

                // 🔹 Merchant Consent
                composable("merchant_consent") {
                    AppLogger.screen(tag, "MerchantConsentScreen", "Opened")
                    MerchantConsentScreen(navController = rootNavController)
                }

                // 🔹 User Consent
                composable("user_consent") {
                    AppLogger.screen(tag, "UserConsentScreen", "Opened")
                    UserConsentScreen(navController = rootNavController)
                }

                // 🔹 Nested Graphs
                merchantNavGraph(
                    rootNavController = rootNavController,
                    startDestination = Screen.Auth.route
                )

                userNavGraph(
                    rootNavController = rootNavController,
                    startDestination = Screen_User.Auth.route
                )
            }
        }
    }
}