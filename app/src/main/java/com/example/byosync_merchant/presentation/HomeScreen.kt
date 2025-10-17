package com.example.byosync_merchant.presentation

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.byosync_merchant.ViewModels.LogoutViewModel
import com.example.byosync_merchant.navigation.Screen
import com.example.byosync_merchant.utility.FilterChip
import com.example.byosync_merchant.utility.SampleLineChart
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    logoutViewModel: LogoutViewModel
) {
    val context = LocalContext.current
    val logoutMessage by logoutViewModel.logoutMessage.collectAsState()
    val isLoggedOut by logoutViewModel.isLoggedOut.collectAsState()
    val isLogoutLoading by logoutViewModel.isLoading.collectAsState()

    var amount by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Today") }
    var drawerOpen by remember { mutableStateOf(false) }

    // ✅ Handle logout results
    LaunchedEffect(logoutMessage) {
        logoutMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()

            if (isLoggedOut) {
                // Clear local session
                context.getSharedPreferences("ByoSyncPrefs", android.content.Context.MODE_PRIVATE)
                    .edit().clear().apply()

                // Navigate to Auth screen and clear backstack
                navController.navigate(Screen.Auth.route) {
                    popUpTo(0) { inclusive = true }
                }
            }

            logoutViewModel.clearMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // --- MAIN CONTENT ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .statusBarsPadding()
        ) {
            // Top App Bar
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "ByoSync",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { drawerOpen = true }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Notifications */ }) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.error,
                            modifier = Modifier.offset(x = (-4).dp, y = 4.dp)
                        ) {
                            Text("3", fontSize = 10.sp, color = Color.White)
                        }
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )

            // Scrollable Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                PaymentCard(amount = amount, onAmountChange = { amount = it }) {
                    val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                    navController.navigate(Screen.Scan.createRoute(parsedAmount.toString()))
                }
                Spacer(modifier = Modifier.height(24.dp))
                AnalyticsCard(
                    selectedFilter = selectedFilter,
                    onFilterSelected = { selectedFilter = it }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // --- SCRIM OVERLAY ---
        AnimatedVisibility(
            visible = drawerOpen,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .pointerInput(Unit) { detectTapGestures { drawerOpen = false } }
            )
        }

        // --- UPDATED DRAWER ---
        ModernDrawer(
            isOpen = drawerOpen,
            onClose = { drawerOpen = false },
            navController = navController,
            onLogout = { logoutViewModel.logout() },
            isLogoutLoading = isLogoutLoading
        )
    }
}

// ============================================
// MODERN SIDEBAR WITH BEAUTIFUL UI
// ============================================

@Composable
fun ModernDrawer(
    isOpen: Boolean,
    onClose: () -> Unit,
    navController: NavController,
    onLogout: () -> Unit,
    isLogoutLoading: Boolean
) {
    val drawerWidth = 300.dp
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
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
            )
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1E3A8A), Color(0xFF1E293B))
                ),
                shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            DrawerHeader()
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

            Spacer(modifier = Modifier.height(12.dp))

            DrawerMenuItem(
                icon = Icons.Filled.Devices,
                title = "Linked Devices",
                subtitle = "Manage your devices",
                onClick = {
                    navController.navigate(Screen.LinkedDevices.route)
                    onClose()
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            Divider(
                color = Color.White.copy(alpha = 0.1f),
                modifier = Modifier.padding(vertical = 16.dp)
            )

            // ✅ Logout button with spinner
            DrawerMenuItem(
                icon = Icons.Filled.Logout,
                title = if (isLogoutLoading) "Logging out..." else "Logout",
                subtitle = if (!isLogoutLoading) "Sign out of account" else null,
                iconTint = Color(0xFFEF4444),
                onClick = {
                    if (!isLogoutLoading) {
                        onLogout()
                    }
                }
            )

            if (isLogoutLoading) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Version 1.0.0",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.4f),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

// ============================================
// DRAWER HEADER WITH PROFILE
// ============================================

@Composable
fun DrawerHeader() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Profile Picture with gradient border
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF3B82F6),
                            Color(0xFF8B5CF6)
                        )
                    ),
                    shape = CircleShape
                )
                .padding(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1E293B), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Profile",
                    modifier = Modifier.size(40.dp),
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Merchant Name
        Text(
            text = "John's Store",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Email
        Text(
            text = "john@example.com",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f)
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
    iconTint: Color = Color.White,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            delay(100)
            isPressed = false
        }
    }

    val backgroundColor by animateColorAsState(
        targetValue = when {
            isPressed -> Color.White.copy(alpha = 0.3f)
            isSelected -> Color.White.copy(alpha = 0.15f)
            else -> Color.Transparent
        },
        animationSpec = tween(200),
        label = "background_color"
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                onClick = {
                    isPressed = true
                    onClick()
                }
            )
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Icon with background
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = if (isSelected)
                            iconTint.copy(alpha = 0.2f)
                        else
                            Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    modifier = Modifier.size(24.dp),
                    tint = iconTint
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = Color.White
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }

            // Arrow indicator for selected
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ============================================
// EXISTING COMPOSABLES (Keep as is)
// ============================================

@Composable
fun PaymentCard(
    amount: String,
    onAmountChange: (String) -> Unit,
    onProceed: () -> Unit
) {
    GlassmorphicCard {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Enter Amount",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            PaymentInput(
                value = amount,
                onValueChange = onAmountChange
            )
            Spacer(modifier = Modifier.height(24.dp))
            GradientButton(
                text = "Proceed to Scan",
                onClick = onProceed
            )
        }
    }
}

@Composable
fun PaymentInput(
    value: String,
    onValueChange: (String) -> Unit
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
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
                    text = "₹",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier.animateContentSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = "0",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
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
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
fun AnalyticsCard(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit
) {
    GlassmorphicCard {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "Analytics",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilterChip(
                    text = "Today",
                    isSelected = selectedFilter == "Today",
                    onClick = { onFilterSelected("Today") }
                )
                FilterChip(
                    text = "This Week",
                    isSelected = selectedFilter == "This Week",
                    onClick = { onFilterSelected("This Week") }
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            SampleLineChart()
        }
    }
}

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer(
                alpha = 0.9f,
                clip = true,
                shape = RoundedCornerShape(20.dp)
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
    ) {
        content()
    }
}