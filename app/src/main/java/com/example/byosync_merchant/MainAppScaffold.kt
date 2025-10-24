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
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.byosync_merchant.common.presentation.RoleSelectionScreen
import com.example.byosync_merchant.merchant.navigation.Screen
import com.example.byosync_merchant.merchant.navigation.merchantNavGraph
import com.example.byosync_merchant.merchant.presentation.MerchantConsentScreen
import com.example.byosync_merchant.user.navigation.userNavGraph

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainAppScaffold(rootNavController: NavHostController) {

    val context = LocalContext.current
    var backPressTime by remember { mutableStateOf(0L) }

    val navBackStackEntry by rootNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
//    val sessionManager = remember { SessionManager(context) }


    // 🔙 Back press logic
    BackHandler {
        when (currentRoute) {
            "role_selection" -> {
                if (System.currentTimeMillis() - backPressTime < 2000) {
                    (context as? Activity)?.finish()
                } else {
                    Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
                    backPressTime = System.currentTimeMillis()
                }
            }
            else -> rootNavController.popBackStack()
        }
    }


    // 🧩 Scaffold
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
                startDestination = "role_selection"
            ) {
                composable("role_selection") {
                    RoleSelectionScreen(navController = rootNavController)
                }

                // 🆕 Consent screen route
                composable("merchant_consent") {
                    MerchantConsentScreen(navController = rootNavController)
                }

                val merchantStartDestination =  Screen.Auth.route
//                    if (sessionManager.isLoggedIn()) Screen.Main.route else Screen.Auth.route

                merchantNavGraph(
                    rootNavController = rootNavController,
                    startDestination = merchantStartDestination
                )

                userNavGraph(rootNavController)
            }

        }
    }
}
