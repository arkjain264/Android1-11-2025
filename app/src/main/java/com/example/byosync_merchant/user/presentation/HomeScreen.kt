package com.example.byosync_merchant.user.presentation

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.byosync_merchant.SessionManager
import com.example.byosync_merchant.common.ViewModel.LinkedDevicesViewModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.ViewModel.LogoutViewModel
import com.example.byosync_merchant.merchant.presentation.DrawerMenuItem
import com.example.byosync_merchant.ui.theme.primaryBlue
import com.example.byosync_merchant.user.navigation.Screen_User
import com.example.byosync_merchant.user.viewmodels.UserProfileDataState
import com.example.byosync_merchant.user.viewmodels.UserProfileViewModel
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    rootNavController: NavController,
    logoutViewModel: LogoutViewModel,
    userProfileViewModel: UserProfileViewModel,
    linkedDevicesViewModel: LinkedDevicesViewModel, // ✅ added
    sessionManager: SessionManager
) {
    val TAG = "UserHomeScreen"
    val context = LocalContext.current
    val scope = rememberCoroutineScope()


    val logoutMessage by logoutViewModel.logoutMessage.collectAsState()
    val isLoggedOut by logoutViewModel.isLoggedOut.collectAsState()
    val isLogoutLoading by logoutViewModel.isLoading.collectAsState()
    val userState by userProfileViewModel.userState.collectAsState()

    // ✅ Device primary check
// 🔹 Fetch devices and current device info
    val devices by linkedDevicesViewModel.devices.collectAsState()
    val currentDeviceMongoId by linkedDevicesViewModel.currentDeviceMongoId.collectAsState() // ✅ from DataStore

// ✅ Determine if current device is the primary one
    val isPrimaryDevice = remember(devices, currentDeviceMongoId) {
        devices.any { it.isPrimary && it._id == currentDeviceMongoId }
    }


    var drawerOpen by remember { mutableStateOf(false) }
    val primaryBlue = primaryBlue

    // 🟦 Lifecycle
    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "HomeScreen", "Opened")
        userProfileViewModel.fetchUserData(forceRefresh = false)
        linkedDevicesViewModel.fetchDevices(forceRefresh = false)
    }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "HomeScreen", "Closed") } }

    // 🟨 Toast messages
    LaunchedEffect(logoutMessage) {
        logoutMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            logoutViewModel.clearMessage()
        }
    }

    // 🟥 Handle logout success
    LaunchedEffect(isLoggedOut) {
        if (isLoggedOut) {
            scope.launch {
                sessionManager.clearSession()  // ✅ ADD THIS
                AppLogger.i(TAG, "[SESSION] Cleared on logout")
            }
            Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
            rootNavController.navigate("role_selection") {  // ✅ CHANGE THIS
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val isRefreshing = userState is UserProfileDataState.Loading
    val swipeState = rememberSwipeRefreshState(isRefreshing)

    Box(modifier = Modifier.fillMaxSize()) {
        SwipeRefresh(
            state = swipeState,
            onRefresh = {
                AppLogger.i(TAG, "[UI] Pull-to-refresh triggered")
                userProfileViewModel.fetchUserData()
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFEFF4FF), Color.White)
                        )
                    )
            ) {
                // 🔹 Top Bar
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "ByoSync User",
                            fontWeight = FontWeight.Bold,
                            color = primaryBlue,
                            fontSize = 22.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            AppLogger.i(TAG, "[UI] Drawer opened")
                            drawerOpen = true
                        }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu",
                                tint = primaryBlue
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            Toast.makeText(context, "Coming soon!", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = primaryBlue
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(24.dp))

                    when (userState) {
                        is UserProfileDataState.Loading -> {
                            CircularProgressIndicator(
                                color = primaryBlue,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }

                        is UserProfileDataState.Success -> {
                            val data = (userState as UserProfileDataState.Success).data
                            Text(
                                text = "Welcome back, ${data.firstName} 👋",
                                color = primaryBlue,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 20.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Card: Scan & Pay
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(
                                        elevation = 6.dp,
                                        shape = RoundedCornerShape(20.dp),
                                        spotColor = primaryBlue.copy(alpha = 0.08f)
                                    ),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "Scan & Pay instantly",
                                        color = primaryBlue,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(20.dp))
                                    Button(
                                        onClick = {
                                            AppLogger.i(TAG, "[NAV] Navigating to Scan screen")
                                            navController.navigate(Screen_User.Scan.createRoute("0"))
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                                    ) {
                                        Icon(Icons.Default.QrCodeScanner, null, tint = Color.White)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Start Scan", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }

                        is UserProfileDataState.Error -> {
                            Text(
                                text = "⚠️ Failed to load profile. Please try again.",
                                color = Color.Red,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }

                        else -> Unit
                    }
                }
            }
        }

        // 🩶 Drawer overlay
        AnimatedVisibility(
            visible = drawerOpen,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .pointerInput(Unit) { detectTapGestures { drawerOpen = false } }
            )
        }

        // 🧭 Modern Drawer (same UX as Merchant)
        val profile = (userState as? UserProfileDataState.Success)?.data
        ModernUserDrawer(
            isOpen = drawerOpen,
            onClose = { AppLogger.i(TAG, "[UI] Drawer closed"); drawerOpen = false },
            navController = navController,
            onLogout = {
                if (isPrimaryDevice) {
                    Toast.makeText(
                        context,
                        "Cannot logout from the primary device. Please change your primary device first.",
                        Toast.LENGTH_LONG
                    ).show()
                    AppLogger.d(TAG, "[UI] Logout blocked — current device is primary")
                } else {
                    logoutViewModel.logout(context)
                }
            },
            isLogoutLoading = isLogoutLoading,
            userName = "${profile?.firstName ?: "User"} ${profile?.lastName ?: ""}",
            email = profile?.email ?: "user@byosync.com",
            profilePic = profile?.profilePic,
            isPrimaryDevice = isPrimaryDevice // ✅ added param
        )
    }
}

/* ==================================================
   REUSABLE MODERN DRAWER (same style as Merchant)
   ================================================== */
@Composable
fun ModernUserDrawer(
    isOpen: Boolean,
    onClose: () -> Unit,
    navController: NavController,
    onLogout: () -> Unit,
    isLogoutLoading: Boolean,
    userName: String,
    email: String,
    profilePic: String?,
    isPrimaryDevice: Boolean // ✅ new flag
) {
    val drawerWidth = 300.dp
    val primaryBlue = Color(0xFF4B548D)
    val context = LocalContext.current

    val offsetX by animateDpAsState(
        targetValue = if (isOpen) 0.dp else -drawerWidth,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "drawer_animation_user"
    )

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(drawerWidth)
            .offset(x = offsetX)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp)
            )
            .background(Color.White, shape = RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            DrawerHeader_User(userName, email, profilePic)
            Spacer(modifier = Modifier.height(32.dp))

            DrawerMenuItem(
                icon = Icons.Filled.Person,
                title = "My Profile",
                subtitle = "Manage your account",
                onClick = {
                    navController.navigate(Screen_User.Profile.route)
                    onClose()
                }
            )
            DrawerMenuItem(
                icon = Icons.Filled.Devices,
                title = "Linked Devices",
                subtitle = "Manage device access",
                onClick = {
                    navController.navigate(Screen_User.LinkedDevices.route)
                    onClose()
                }
            )

            Spacer(modifier = Modifier.weight(1f))
            Divider(color = Color(0xFFE5E7EB))

            // 🔴 Updated logout button
            val logoutAlpha = if (isPrimaryDevice) 0.5f else 1f

            DrawerMenuItem(
                icon = if (isLogoutLoading) Icons.Default.HourglassTop else Icons.Filled.Logout,
                title = when {
                    isLogoutLoading -> "Logging out..."
                    isPrimaryDevice -> "Logout (Disabled)"
                    else -> "Logout"
                },
                subtitle = if (isPrimaryDevice)
                    "Cannot logout from primary device"
                else if (!isLogoutLoading)
                    "Securely sign out"
                else null,
                iconTint = Color(0xFFEF4444).copy(alpha = logoutAlpha),
                onClick = {
                    if (!isLogoutLoading) onLogout()
                },
                modifier = Modifier.alpha(logoutAlpha) // visually dimmed
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "v1.0.0",
                fontSize = 11.sp,
                color = Color(0xFF9CA3AF),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun DrawerHeader_User(name: String, email: String, profilePic: String?) {
    val primaryBlue = Color(0xFF4B548D)
    val gradient = Brush.linearGradient(listOf(Color(0xFF6F86D6), Color(0xFFA6B5FF)))

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(82.dp)
                .background(brush = gradient, shape = RoundedCornerShape(50))
                .padding(3.dp)
        ) {
            if (!profilePic.isNullOrEmpty()) {
                AsyncImage(
                    model = profilePic,
                    contentDescription = "User Profile",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(50)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = primaryBlue,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(name, color = primaryBlue, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(email, color = Color(0xFF6B7280), fontSize = 13.sp)
    }
}
