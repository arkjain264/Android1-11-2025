package com.example.byosync_merchant.merchant.presentation


import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.byosync_merchant.common.ViewModel.LogoutViewModel
import com.example.byosync_merchant.merchant.ViewModels.MerchantProfileDataState
import com.example.byosync_merchant.merchant.ViewModels.MerchantProfileViewModel
import com.example.byosync_merchant.merchant.navigation.Screen
import com.example.byosync_merchant.merchant.utility.FilterChip
import kotlinx.coroutines.delay
import com.example.byosync_merchant.R
import com.example.byosync_merchant.SessionManager
import com.example.byosync_merchant.common.ViewModel.LinkedDevicesViewModel
import com.example.byosync_merchant.common.ViewModel.ReconsViewModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.models.ReconsUiState
import com.example.byosync_merchant.merchant.models.MerchantProfileData
import com.example.byosync_merchant.merchant.utility.BarChart
import kotlinx.coroutines.launch
import java.time.LocalDate


@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    rootNavController: NavController,
    logoutViewModel: LogoutViewModel,
    merchantProfileViewModel: MerchantProfileViewModel,
    linkedDevicesViewModel: LinkedDevicesViewModel,
    sessionManager: SessionManager,  // ✅ ADD THIS PARAMETER
    reconsVM: ReconsViewModel
) {
    val TAG = "HomeScreen"
    val context = LocalContext.current
    val scope = rememberCoroutineScope()  // ✅ ADD THIS

    var amount by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(context.getString(R.string.analytics_filter_today)) }


    val logoutMessage by logoutViewModel.logoutMessage.collectAsState()
    val isLoggedOut by logoutViewModel.isLoggedOut.collectAsState()
    val isLogoutLoading by logoutViewModel.isLoading.collectAsState()
    val userState by merchantProfileViewModel.userState.collectAsState()

    // 🔹 Fetch devices to check if current is primary
    // 🔹 Fetch devices and current device info
    val devices by linkedDevicesViewModel.devices.collectAsState()
    val currentDeviceMongoId by linkedDevicesViewModel.currentDeviceMongoId.collectAsState() // ✅ from DataStore

// ✅ Determine if current device is the primary one
    val isPrimaryDevice = remember(devices, currentDeviceMongoId) {
        devices.any { it.isPrimary && it._id == currentDeviceMongoId }
    }


    var drawerOpen by remember { mutableStateOf(false) }
    val primaryBlue = Color(0xFF4B548D)

    /* =========================================================
       🔹 Lifecycle & Logout Listeners (same as before)
       ========================================================= */
    LaunchedEffect(true) {
        AppLogger.screen(TAG, "HomeScreen", "Opened")
        merchantProfileViewModel.fetchUserData(forceRefresh = false)
        linkedDevicesViewModel.fetchDevices(forceRefresh = false)
    }

    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "HomeScreen", "Closed") } }

    LaunchedEffect(logoutMessage) {
        logoutMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            logoutViewModel.clearMessage()
        }
    }

    LaunchedEffect(isLoggedOut) {
        if (isLoggedOut) {
            scope.launch {
                sessionManager.clearSession()  // ✅ ADD THIS
                AppLogger.i(TAG, "[SESSION] Cleared on logout")
            }
            Toast.makeText(context, "Logout successful", Toast.LENGTH_SHORT).show()
            rootNavController.navigate("role_selection") {  // ✅ CHANGE THIS
                popUpTo(0) { inclusive = true }
            }
        }
    }



     Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF0F7FF), Color.White)
                    )
                )
        ) {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.home_app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = primaryBlue
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { AppLogger.i(TAG, "[UI] Drawer opened")
                        drawerOpen = true }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = stringResource(R.string.drawer_menu_icon_description),
                            tint = primaryBlue
                        )
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { AppLogger.i(TAG, "[UI] Notifications clicked") }) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = stringResource(R.string.home_notifications_content_description),
                                tint = primaryBlue
                            )
                        }
                        Badge(
                            containerColor = Color(0xFFEF4444),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-8).dp, y = 8.dp)
                        ) {
                            Text(
                                stringResource(R.string.home_notifications_badge_count),
                                fontSize = 9.sp,
                                color = Color.White
                            )
                        }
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
                Spacer(Modifier.height(16.dp))
                PaymentCard(navController ,amount = amount, onAmountChange = {
                    AppLogger.i(TAG, "[UI] Payment amount changed: $it")
                    amount = it
                }) {
                    val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                    AppLogger.i(TAG, "[NAV] Proceed to Scan with amount: $parsedAmount")
                    navController.navigate(Screen.Scan.createRoute(parsedAmount.toString()))
                }
                Spacer(Modifier.height(20.dp))
                AnalyticsCard(reconsVM =reconsVM ,selectedFilter = selectedFilter, onFilterSelected = {
                    AppLogger.i(TAG, "[UI] Filter changed to: $it")
                    selectedFilter = it
                })
                Spacer(Modifier.height(32.dp))
            }
        }

        // 🩶 Drawer Background Overlay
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

        // 🧭 Modern Drawer
         ModernDrawer(
             isOpen = drawerOpen,
             onClose = { drawerOpen = false },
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
                     AppLogger.i(TAG, "[UI] Logout clicked")
                     logoutViewModel.logout(context)
                 }
             },
             isLogoutLoading = isLogoutLoading,
             merchantData = (userState as? MerchantProfileDataState.Success)?.user?.data,
             isPrimaryDevice = isPrimaryDevice // ✅ NEW PARAM
         )

    }
}



/* ================================
   MODERN DRAWER WITH MERCHANT INFO
   ================================ */
@Composable
fun ModernDrawer(
    isOpen: Boolean,
    onClose: () -> Unit,
    navController: NavController,
    onLogout: () -> Unit,
    isLogoutLoading: Boolean,
    merchantData: MerchantProfileData?,
    isPrimaryDevice: Boolean // ✅ NEW FLAG
) {
    val TAG = "ModernDrawer"
    val drawerWidth = 300.dp
    val primaryBlue = Color(0xFF4B548D)
    val context = LocalContext.current

    val offsetX by animateDpAsState(
        targetValue = if (isOpen) 0.dp else -drawerWidth,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "drawer_animation"
    )

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(drawerWidth)
            .offset(x = offsetX)
            .shadow(16.dp, RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp))
            .background(Color.White, RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            DrawerHeader(
                name = "${merchantData?.firstName ?: ""} ${merchantData?.lastName ?: ""}",
                email = merchantData?.email ?: "merchant@byosync.com",
                profileImageUrl = merchantData?.profilePic
            )

            Spacer(modifier = Modifier.height(32.dp))

            DrawerMenuItem(
                icon = Icons.Filled.Person,
                title = "Profile",
                subtitle = "Manage your account",
                onClick = {
                    navController.navigate(Screen.Profile.route)
                    onClose()
                }
            )

            DrawerMenuItem(
                icon = Icons.Filled.Devices,
                title = "Linked Devices",
                subtitle = "Manage access",
                onClick = {
                    navController.navigate(Screen.LinkedDevices.route)
                    onClose()
                }
            )

            Spacer(modifier = Modifier.weight(1f))
            Divider(color = Color(0xFFE5E7EB))

            // 🔴 Updated Logout Button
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




// ============================================
// UPDATED DRAWER HEADER WITH LIVE DATA
// ============================================

@Composable
fun DrawerHeader(
    name: String?,
    email: String?,
    profileImageUrl: String?
) {
    val primaryBlue = Color(0xFF4B548D)
    val skyBlue = Color(0xFF60A5FA)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🟦 Profile Picture
        Box(
            modifier = Modifier
                .size(82.dp)
                .background(
                    brush = Brush.linearGradient(colors = listOf(skyBlue, primaryBlue)),
                    shape = CircleShape
                )
                .padding(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF0F7FF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (!profileImageUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = profileImageUrl,
                        contentDescription = "Profile",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),

                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Profile",
                        modifier = Modifier.size(42.dp),
                        tint = primaryBlue
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = name?.takeIf { it.isNotBlank() } ?: "Merchant",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = primaryBlue
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = email ?: "",
            fontSize = 13.sp,
            color = Color(0xFF6B7280)
        )
    }
}



// ============================================
// MODERN DRAWER MENU ITEM
// ============================================

@Composable
fun DrawerMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    isSelected: Boolean = false,
    iconTint: Color = Color(0xFF4B548D),
    onClick: () -> Unit,
    modifier: Modifier = Modifier // ✅ added this
) {
    val TAG = "DrawerMenuItem"
    var isPressed by remember { mutableStateOf(false) }
    val primaryBlue = Color(0xFF4B548D)

    LaunchedEffect(isPressed) {
        if (isPressed) {
            AppLogger.i(TAG, "[UI] Menu item pressed: $title")
            delay(100)
            isPressed = false
        }
    }

    val backgroundColor by animateColorAsState(
        targetValue = when {
            isPressed -> Color(0xFFF0F7FF)
            isSelected -> Color(0xFFEBF4FF)
            else -> Color.Transparent
        },
        animationSpec = tween(200),
        label = "background_color"
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    // ✅ apply passed modifier here
    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                onClick = {
                    AppLogger.i(TAG, "[UI] Clicked: $title")
                    isPressed = true
                    onClick()
                }
            )
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        color = if (isSelected)
                            iconTint.copy(alpha = 0.15f)
                        else
                            Color(0xFFF0F7FF),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    modifier = Modifier.size(22.dp),
                    tint = iconTint,
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = Color(0xFF1F2937)
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                }
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = primaryBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}


/* ============================
   PAYMENT CARD
   ============================ */
@Composable
fun PaymentCard(
    navController: NavController,
    amount: String,
    onAmountChange: (String) -> Unit,
    onProceed: () -> Unit
) {
    val TAG = "PaymentCard"
    val primaryBlue = Color(0xFF4B548D)

    LaunchedEffect(Unit) { AppLogger.screen(TAG, "PaymentCard", "Opened") }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "PaymentCard", "Closed") } }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = primaryBlue.copy(alpha = 0.1f)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.payment_card_title),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = primaryBlue
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ✅ FIXED CALLBACK INVOCATION
            PaymentInput(
                value = amount,
                onValueChange = {
                    AppLogger.i(TAG, "[UI] Payment input changed: $it")
                    onAmountChange(it) // <- properly calling
                }
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ✅ FIXED CALLBACK INVOCATION
            GradientButton(
                text = stringResource(R.string.payment_card_button),
                onClick = {
                    AppLogger.i(TAG, "[UI] Proceed payment clicked")
                    val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                    // clear possible old VM state
                    navController.navigate(Screen.Scan.createRoute(parsedAmount.toString())) {
                        popUpTo(Screen.Dashboard.route)
                    }
                }
            )
        }
    }
}

@Composable
fun PaymentInput(
    value: String,
    onValueChange: (String) -> Unit
) {
    val primaryBlue = Color(0xFF4B548D)

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = primaryBlue,
            textAlign = TextAlign.Center
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.payment_input_currency_symbol),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = primaryBlue
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier.animateContentSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = stringResource(R.string.payment_input_placeholder_zero),
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 48.sp),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD1D5DB)
                        )
                    }
                    innerTextField()
                }
            }
        }
    )
}

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit
) {
    val primaryBlue = Color(0xFF4B548D)

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            ),
            color = Color.White
        )
    }
}



/* ============================
   ANALYTICS CARD
   ============================ */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AnalyticsCard(
    reconsVM: ReconsViewModel,
    selectedFilter: String,
    onFilterSelected: (String) -> Unit
) {
    val chartData by reconsVM.chartDataFlow.collectAsState()
    val state by reconsVM.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(selectedFilter) {
        when (selectedFilter) {
            context.getString(R.string.analytics_filter_today) ->
                reconsVM.getDailyReport(LocalDate.now().toString(), "VIEW")

            context.getString(R.string.analytics_filter_week) ->
                reconsVM.getMonthlyReport(
                    LocalDate.now().monthValue.toString(),
                    LocalDate.now().year.toString(),
                    "VIEW"
                )
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                "Analytics",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
            Spacer(Modifier.height(16.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    text = context.getString(R.string.analytics_filter_today),
                    isSelected = selectedFilter == context.getString(R.string.analytics_filter_today),
                    onClick = { onFilterSelected(context.getString(R.string.analytics_filter_today)) }
                )
                FilterChip(
                    text = context.getString(R.string.analytics_filter_week),
                    isSelected = selectedFilter == context.getString(R.string.analytics_filter_week),
                    onClick = { onFilterSelected(context.getString(R.string.analytics_filter_week)) }
                )
            }

            Spacer(Modifier.height(20.dp))

            when (state) {
                is ReconsUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF4B548D),
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                "Loading analytics...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
                is ReconsUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(
                                color = Color(0xFFFEF2F2),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Failed to load analytics",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFFDC2626),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                (state as ReconsUiState.Error).message,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF991B1B),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }
                }
                else -> {
                    if (chartData.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .background(
                                    color = Color(0xFFF8F9FC),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "📊",
                                    fontSize = 40.sp
                                )
                                Text(
                                    "No transaction data",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFF64748B),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "Data will appear here once you have transactions",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF94A3B8),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        BarChart(data = chartData)
                    }
                }
            }
        }
    }
}




