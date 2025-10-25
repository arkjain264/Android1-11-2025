package com.example.byosync_merchant.merchant.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.byosync_merchant.R
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.navigation.Screen

@Composable
fun MerchantBottomNavBar(navController: NavController) {
    val TAG = "MerchantBottomNavBar"
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // 🔹 Lifecycle log
    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "BottomNavBar", "Rendered")
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .height(70.dp + bottomInset)
            .navigationBarsPadding()
    ) {
        // 🩶 Top border divider
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0x33000000))
        )

        // 🧊 Bottom bar surface
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .height(70.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            NavigationBar(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White, shape = RectangleShape),
                containerColor = Color.Transparent,
                tonalElevation = 0.dp,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                // 🏠 Home tab
                BottomNavItem(
                    label = stringResource(R.string.bottom_nav_home),
                    iconSelected = Icons.Filled.Home,
                    iconUnselected = Icons.Outlined.Home,
                    selected = currentRoute == Screen.Dashboard.route,
                    onClick = {
                        AppLogger.i(TAG, "[NAV] Home clicked → navigating to Dashboard")
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = false }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )

                Spacer(modifier = Modifier.width(80.dp))

                // 📜 History tab
                BottomNavItem(
                    label = stringResource(R.string.bottom_nav_history),
                    iconSelected = Icons.Filled.Receipt,
                    iconUnselected = Icons.Outlined.Receipt,
                    selected = currentRoute == Screen.Transaction.route,
                    onClick = {
                        AppLogger.i(TAG, "[NAV] History clicked → navigating to Transaction")
                        navController.navigate(Screen.Transaction.route) {
                            popUpTo(Screen.Main.route)
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        // 🟣 Floating Scan Button
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-28).dp)
                .size(66.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
                .clickable {
                    AppLogger.i(TAG, "[NAV] Scan clicked → navigating to ScanScreen")
                    navController.navigate(Screen.Scan.createRoute("0.0"))
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_scan),
                contentDescription = stringResource(R.string.bottom_nav_scan_content_description),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(30.dp)
            )
        }

        // 🪄 Debug active route
        LaunchedEffect(currentRoute) {
            AppLogger.d(TAG, "Active route: ${currentRoute ?: "null"}")
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    label: String,
    iconSelected: ImageVector,
    iconUnselected: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = if (selected) iconSelected else iconUnselected,
                contentDescription = label,
                modifier = Modifier.size(26.dp)
            )
        },
        label = { Text(text = label) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        )
    )
}

