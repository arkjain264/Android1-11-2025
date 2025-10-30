package com.example.byosync_merchant.merchant.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    val primaryBlue = Color(0xFF4B548D)
    val unselectedGray = Color(0xFF9CA3AF)

    // 🔹 Lifecycle log
    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "BottomNavBar", "Rendered")
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(65.dp + bottomInset)
            .navigationBarsPadding(),
        color = Color.White,
        shadowElevation = 12.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 🩶 Top border divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0x1A000000))
            )

            // Navigation content
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .padding(top = 8.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 🏠 Home tab
                BottomNavItem(
                    label = stringResource(R.string.bottom_nav_home),
                    iconSelected = Icons.Filled.Home,
                    iconUnselected = Icons.Outlined.Home,
                    selected = currentRoute == Screen.Dashboard.route,
                    primaryColor = primaryBlue,
                    unselectedColor = unselectedGray,
                    onClick = {
                        AppLogger.i(TAG, "[NAV] Home clicked → navigating to Dashboard")
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = false }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                // 📜 History tab
                BottomNavItem(
                    label = stringResource(R.string.bottom_nav_history),
                    iconSelected = Icons.Filled.Receipt,
                    iconUnselected = Icons.Outlined.Receipt,
                    selected = currentRoute == Screen.Transaction.route,
                    primaryColor = primaryBlue,
                    unselectedColor = unselectedGray,
                    onClick = {
                        AppLogger.i(TAG, "[NAV] History clicked → navigating to Transaction")
                        navController.navigate(Screen.Transaction.route) {
                            popUpTo(Screen.Main.route)
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // 🪄 Debug active route
    LaunchedEffect(currentRoute) {
        AppLogger.d(TAG, "Active route: ${currentRoute ?: "null"}")
    }
}

@Composable
fun BottomNavItem(
    label: String,
    iconSelected: ImageVector,
    iconUnselected: ImageVector,
    selected: Boolean,
    primaryColor: Color,
    unselectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .then(
                if (selected) {
                    Modifier.background(
                        color = primaryColor.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(16.dp)
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 2.dp)
        ) {
            Icon(
                imageVector = if (selected) iconSelected else iconUnselected,
                contentDescription = label,
                modifier = Modifier.size(26.dp),
                tint = if (selected) primaryColor else unselectedColor
            )

            Spacer(modifier = Modifier.height(1.dp))

            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) primaryColor else unselectedColor,
                maxLines = 1
            )
        }
    }
}