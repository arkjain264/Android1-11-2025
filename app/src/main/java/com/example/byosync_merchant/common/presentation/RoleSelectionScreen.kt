package com.example.byosync_merchant.common.presentation

import android.annotation.SuppressLint
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.SessionManager
// import com.example.byosync_merchant.SessionManager // 🔕 Disabled for now
import com.example.byosync_merchant.common.utils.LocaleManager
import com.example.byosync_merchant.common.utils.dataStore
import com.example.byosync_merchant.merchant.navigation.Screen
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
    val sessionManager = remember { SessionManager(context.dataStore) } // If using Hilt, inject via ViewModel


    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "RoleSelectionScreen", "Loaded")
        checkedSession = true
    }

    if (!checkedSession) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1C1F3B)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White)
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1C1F3B), Color(0xFF3C4CA3))
                    )
                )
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .statusBarsPadding()
            ) {
                // 🌐 Language toggle
                Box(
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 24.dp, end = 16.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .padding(10.dp)
                        .clickable {
                            showLangDialog = true
                            AppLogger.d(TAG, "Language picker opened")
                        }
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Change Language",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))

                Image(
                    painter = painterResource(id = R.drawable.byosync_logo),
                    contentDescription = "ByoSync Logo",
                    modifier = Modifier
                        .size(120.dp)
                        .padding(bottom = 32.dp),
                    contentScale = ContentScale.Fit
                )

                Text(
                    text = stringResource(R.string.role_select_title),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 36.dp)
                )

                // 👤 User
                // 👤 User
                RoleButton(
                    title = stringResource(R.string.role_user),
                    gradient = Brush.horizontalGradient(listOf(Color(0xFF6C63FF), Color(0xFF8F84FF))),
                    onClick = {
                        AppLogger.screen(TAG, "RoleSelectionScreen", "User selected")
                        scope.launch { sessionManager.saveUserRole("USER") }
                        navController.navigate(Screen_User.Auth.route) {
                            launchSingleTop = true
                            popUpTo("role_selection") { inclusive = false }
                        }
                    }
                )



                Spacer(modifier = Modifier.height(24.dp))

                // 🏪 Merchant
                RoleButton(
                    title = stringResource(R.string.role_merchant),
                    gradient = Brush.horizontalGradient(listOf(Color(0xFF00BFA5), Color(0xFF00E0C0))),
                    onClick = {
                        AppLogger.screen(TAG, "RoleSelectionScreen", "Merchant selected")
                        scope.launch { sessionManager.saveUserRole("MERCHANT") }

                        navController.navigate(Screen.Auth.route) {
                            launchSingleTop = true
                            popUpTo("role_selection") { inclusive = false }
                        }
                    }
                )


                Spacer(modifier = Modifier.height(48.dp))

                Text(
                    text = "Face • Pay • Sync — Securely",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    modifier = Modifier.alpha(0.8f)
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
fun RoleButton(
    title: String,
    gradient: Brush,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .height(60.dp)
            .shadow(8.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(gradient)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Continue as $title",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
