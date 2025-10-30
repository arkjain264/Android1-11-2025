package com.example.byosync_merchant.common.presentation

import android.annotation.SuppressLint
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    val sessionManager = remember { SessionManager(context.dataStore) }

    // Subtle animation for background logo
    val infiniteTransition = rememberInfiniteTransition(label = "logo_pulse")
//    val logoAlpha by infiniteTransition.animateFloat(
//        initialValue = 0.03f,
//        targetValue = 0.08f,
//        animationSpec = infiniteRepeatable(
//            animation = tween(4000, easing = LinearEasing),
//            repeatMode = RepeatMode.Reverse
//        ),
//        label = "logo_alpha"
//    )

    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "RoleSelectionScreen", "Loaded")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White) // Pure white background
    ) {
        // Background logo watermark (very subtle)
        Image(
            painter = painterResource(id = R.drawable.byosync),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.12f)
                .padding(40.dp),
            contentScale = ContentScale.Fit
        )

        // Language picker button (top-right)
        Box(        // ✅ Use Box instead of IconButton
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable {
                    showLangDialog = true
                    AppLogger.d(TAG, "Language picker opened")
                }
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = primaryBlue.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, primaryBlue.copy(alpha = 0.25f)),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .wrapContentSize() // ✅ ensures button wraps tightly
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "A",
                        color = primaryBlue,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "/",
                        color = primaryBlue.copy(alpha = 0.5f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "अ",
                        color = primaryBlue,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }



        // Main content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
        ) {
            // App Logo
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape),
//                    .background(primaryBlue.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.byosync),
                    contentDescription = "ByoSync Logo",
                    modifier = Modifier.size(70.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Welcome Text
            Text(
                text = stringResource(R.string.role_select_title),
                color = primaryBlue,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Choose your account type to continue",
                color = Color(0xFF6B7280),
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // User Button
            RoleButton(
                title = stringResource(R.string.role_user),
                subtitle = "Access your account and make payments",
                icon = Icons.Default.Person,
                onClick = {
                    scope.launch {
                        sessionManager.clearSession()
                        sessionManager.saveUserRole("USER")
                        AppLogger.screen(TAG, "RoleSelectionScreen", "User selected")
                    }
                    navController.navigate(Screen_User.Auth.route) {
                        launchSingleTop = true
                        popUpTo("role_selection") { inclusive = false }
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Merchant Button
            RoleButton(
                title = stringResource(R.string.role_merchant),
                subtitle = "Manage your business and accept payments",
                icon = Icons.Default.Store,
                onClick = {
                    scope.launch {
                        sessionManager.clearSession()
                        sessionManager.saveUserRole("MERCHANT")
                        AppLogger.screen(TAG, "RoleSelectionScreen", "Merchant selected")
                    }
                    navController.navigate(Screen.Auth.route) {
                        launchSingleTop = true
                        popUpTo("role_selection") { inclusive = false }
                    }
                }
            )

            Spacer(modifier = Modifier.height(60.dp))

            // Footer tagline
            Text(
                text = "Face • Pay • Sync — Securely",
                color = Color(0xFF9CA3AF),
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }

    // Language Dialog
    if (showLangDialog) {
        AlertDialog(
            onDismissRequest = {
                showLangDialog = false
                AppLogger.d(TAG, "Language picker closed")
            },
            title = {
                Text(
                    stringResource(R.string.change_language),
                    fontWeight = FontWeight.Bold,
                    color = primaryBlue
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val languages = listOf(
                        "en" to "English",
                        "hi" to "हिन्दी",
                        "bn" to "বাংলা",
                        "ta" to "தமிழ்",
                        "mr" to "मराठी",
                        "ml" to "മലയാളം"
                    )
                    languages.forEach { (code, name) ->
                        TextButton(
                            onClick = {
                                scope.launch {
                                    AppLogger.d(TAG, "Language selected: $code")
                                    LocaleManager.saveLanguage(context, code)
                                    AppCompatDelegate.setApplicationLocales(
                                        LocaleListCompat.forLanguageTags(code)
                                    )
                                    showLangDialog = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                name,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLangDialog = false }) {
                    Text("Close", color = primaryBlue)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun RoleButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "button_scale"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                onClick = {
                    isPressed = true
                    onClick()
                },
                onClickLabel = "Select $title"
            ),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        tonalElevation = 0.dp,
        shadowElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.5.dp,
            color = primaryBlue.copy(alpha = 0.2f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            // Icon Container
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(primaryBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = primaryBlue,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text Content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color(0xFF1F2937),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    color = Color(0xFF6B7280),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Arrow indicator
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = primaryBlue,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}