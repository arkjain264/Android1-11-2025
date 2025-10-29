package com.example.byosync_merchant.common.presentation

import android.annotation.SuppressLint
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import androidx.navigation.NavController
import com.example.byosync_merchant.R
import com.example.byosync_merchant.SessionManager
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.utils.LocaleManager
import com.example.byosync_merchant.common.utils.dataStore
import com.example.byosync_merchant.merchant.navigation.Screen
import com.example.byosync_merchant.ui.theme.primaryBlue
import com.example.byosync_merchant.user.navigation.Screen_User
import kotlinx.coroutines.launch

private const val TAG = "RoleSelection"

@SuppressLint("LocalContextConfigurationRead")
@Composable
fun RoleSelectionScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showLangDialog by remember { mutableStateOf(false) }
    var checkedSession by remember { mutableStateOf(false) }
    val sessionManager = remember { SessionManager(context.dataStore) }

    // Color palette based on primaryBlue
    val bgDark = primaryBlue.copy(alpha = 0.95f)
    val bgLight = primaryBlue.copy(alpha = 0.7f)
    val accentLight = primaryBlue.copy(red = 0.65f, green = 0.7f, blue = 0.95f)

    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "RoleSelectionScreen", "Loaded")
        checkedSession = true
    }

    if (!checkedSession) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgDark),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White)
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background with logo watermark
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(bgDark, bgLight, accentLight),
                            startY = 0f,
                            endY = 2000f
                        )
                    )
            ) {
                // Large background logo with subtle animation
                val infiniteTransition = rememberInfiniteTransition(label = "logo_pulse")
                val logoAlpha by infiniteTransition.animateFloat(
                    initialValue = 0.12f,
                    targetValue = 0.18f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(3000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "logo_alpha"
                )

                Image(
                    painter = painterResource(id = R.drawable.byosync),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(logoAlpha)
                        .padding(40.dp),
                    contentScale = ContentScale.Fit
                )
            }

            // Language toggle - absolute top right
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 16.dp, end = 24.dp)
                    .clickable {
                        showLangDialog = true
                        AppLogger.d(TAG, "Language picker opened")
                    },
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.2f),
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "A",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "/",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                    Text(
                        text = "अ",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Main content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 32.dp)
            ) {

                // Logo
                Image(
                    painter = painterResource(id = R.drawable.byosync),
                    contentDescription = "ByoSync Logo",
                    modifier = Modifier
                        .size(100.dp)
                        .padding(bottom = 16.dp),
                    contentScale = ContentScale.Fit
                )

                // Title
                Text(
                    text = stringResource(R.string.role_select_title),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Subtitle
                Text(
                    text = "Choose your path",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(bottom = 48.dp)
                )

                // User Button
                EnhancedRoleButton(
                    title = stringResource(R.string.role_user),
                    icon = Icons.Default.Person,
                    primaryColor = accentLight,
                    secondaryColor = primaryBlue.copy(red = 0.7f, green = 0.75f, blue = 1f),
                    onClick = {
                        AppLogger.screen(TAG, "RoleSelectionScreen", "User selected")
                        scope.launch { sessionManager.saveUserRole("USER") }
                        navController.navigate(Screen_User.Auth.route) {
                            launchSingleTop = true
                            popUpTo("role_selection") { inclusive = false }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Merchant Button
                EnhancedRoleButton(
                    title = stringResource(R.string.role_merchant),
                    icon = Icons.Default.Store,
                    primaryColor = primaryBlue.copy(red = 0.4f, green = 0.45f, blue = 0.75f),
                    secondaryColor = primaryBlue,
                    onClick = {
                        AppLogger.screen(TAG, "RoleSelectionScreen", "Merchant selected")
                        scope.launch { sessionManager.saveUserRole("MERCHANT") }
                        navController.navigate(Screen.Auth.route) {
                            launchSingleTop = true
                            popUpTo("role_selection") { inclusive = false }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(60.dp))

                // Tagline
                Text(
                    text = "Face • Pay • Sync — Securely",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier.alpha(0.9f)
                )
            }
        }
    }

    if (showLangDialog) {
        AlertDialog(
            onDismissRequest = {
                showLangDialog = false
                AppLogger.d(TAG, "Language picker closed (dismiss)")
            },
            confirmButton = {},
            title = { Text(stringResource(R.string.change_language)) },
            text = {
                Column {
                    val languages = listOf(
                        "en" to "English",
                        "hi" to "हिन्दी",
                        "bn" to "বাংলা",
                        "ta" to "தமிழ்",
                        "mr" to "मराठी",
                        "ml" to "മലയാളം"
                    )
                    languages.forEach { (code, name) ->
                        TextButton(onClick = {
                            scope.launch {
                                AppLogger.d(TAG, "Language selected: $code")
                                LocaleManager.saveLanguage(context, code)
                                AppCompatDelegate.setApplicationLocales(
                                    LocaleListCompat.forLanguageTags(code)
                                )
                                val applied =
                                    AppCompatDelegate.getApplicationLocales().toLanguageTags()
                                AppLogger.i(TAG, "Locale applied: $applied")
                                showLangDialog = false
                            }
                        }) {
                            Text(name)
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun EnhancedRoleButton(
    title: String,
    icon: ImageVector,
    primaryColor: Color,
    secondaryColor: Color,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "button_scale"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .scale(scale)
            .clickable(
                onClick = onClick,
                onClickLabel = "Continue as $title"
            ),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(primaryColor, secondaryColor),
                        startX = 0f,
                        endX = 1000f
                    )
                )
        ) {
            // Subtle overlay shine
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.1f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.05f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    // Icon background
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = "Continue as $title",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Arrow indicator
                Icon(
                    painter = painterResource(android.R.drawable.arrow_down_float),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(-90f)
                )
            }
        }
    }
}