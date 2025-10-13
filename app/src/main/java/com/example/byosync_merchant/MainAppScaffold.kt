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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.byosync_merchant.components.BottomNavBar
import com.example.byosync_merchant.navigation.NavGraph
import com.example.byosync_merchant.navigation.Screen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainAppScaffold(
    navController: NavHostController
) {

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.parent?.route == Screen.Main.route

    val context = LocalContext.current
    var backPressTime by remember { mutableStateOf(0L) }

    BackHandler(enabled = showBottomBar) {
        if (currentDestination?.route == Screen.Dashboard.route) {
            if (System.currentTimeMillis() - backPressTime < 2000) {
                (context as? Activity)?.finish()
            } else {
                Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
                backPressTime = System.currentTimeMillis()
            }
        } else {
            navController.navigate(Screen.Dashboard.route) {
                popUpTo(Screen.Main.route) {
                    inclusive = false
                }
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(navController)
            }
        },
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        // This Box now applies the correct padding from the Scaffold to all screens
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) // <-- This is the crucial fix
        ) {
            NavGraph(
                navController = navController
            )
        }
    }
}

