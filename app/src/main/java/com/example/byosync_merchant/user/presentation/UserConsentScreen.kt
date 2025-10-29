package com.example.byosync_merchant.user.presentation

import android.annotation.SuppressLint
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import androidx.navigation.NavController
import com.example.byosync_merchant.R
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.utils.LocaleManager
import com.example.byosync_merchant.user.navigation.Screen_User
import kotlinx.coroutines.launch

@SuppressLint("LocalContextConfigurationRead")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserConsentScreen(navController: NavController) {
    val TAG = "UserConsentScreen"
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // ✅ Single checkbox state like MerchantConsentScreen
    var checked by rememberSaveable { mutableStateOf(false) }
    var showLangDialog by remember { mutableStateOf(false) }

    val languages = listOf(
        "English" to "en",
        "हिन्दी" to "hi",
        "বাংলা" to "bn",
        "தமிழ்" to "ta",
        "मराठी" to "mr",
        "മലയാളം" to "ml"
    )

    // 🔹 Lifecycle logs
    LaunchedEffect(Unit) { AppLogger.screen(TAG, "UserConsentScreen", "Opened") }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "UserConsentScreen", "Closed") } }

    Scaffold(
        containerColor = Color(0xFFF9FAFB),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(64.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF1C1F3B), Color(0xFF3C4CA3))
                        )
                    )
                    .padding(horizontal = 12.dp)
                    .shadow(3.dp, RoundedCornerShape(bottomStart = 0.dp, bottomEnd = 0.dp)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    AppLogger.i(TAG, "[UI] Back button clicked → popBackStack()")
                    navController.popBackStack()
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Text(
                    text = stringResource(R.string.consent_screen_title),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    maxLines = 1
                )

                IconButton(onClick = { showLangDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Change Language",
                        tint = Color.White
                    )
                }
            }
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                    Text(
                        "ByoSync – User Registration Consent & Terms",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1C1F3B)
                        )
                    )
                    Text("Your trusted app for secure face-based UPI payments.", color = Color.Gray)

                    Spacer(Modifier.height(10.dp))

                    // --- Content sections (condensed into bullets like Merchant) ---
                    ConsentSection("Before You Begin") {
                        Bullet("Please review and accept our Terms of Service and Data Consent to continue.")
                    }

                    ConsentSection("Eligibility") {
                        Bullet("You confirm that you are 18 years or older and legally competent to use ByoSync.")
                    }

                    ConsentSection("What You Agree To") {
                        Bullet("We collect and process your name, mobile number, UPI ID, and device information to enable payments.")
                        Bullet("If you enable face recognition, we process your biometric data for verification and payment authorization.")
                        Bullet("Your data is encrypted in transit and at rest, and stored only in India per RBI, NPCI, and government policies.")
                    }

                    ConsentSection("Your Rights & Data Storage") {
                        Bullet("You can access, correct, or delete your data anytime.")
                        Bullet("You can withdraw consent anytime, but doing so will deactivate your account.")
                        Bullet("Legally required data will be retained for 7 years before deletion or anonymization.")
                    }

                    ConsentSection("Security & Breach Notice") {
                        Bullet("We use end-to-end encryption, device binding, and audit logs to protect your data.")
                        Bullet("Any data breach will be reported per CERT-In/RBI/NPCI guidelines.")
                    }

                    ConsentSection("Data Localization") {
                        Bullet("All payment, KYC, and biometric data are stored and processed only in India.")
                        Bullet("Any third-party processors are India-based and DPDP Act compliant.")
                    }

                    ConsentSection("Quick Summary") {
                        Bullet("We process your biometrics and KYC to enable secure face-based UPI payments.")
                        Bullet("Your data stays in India.")
                        Bullet("You can view, correct, or delete it anytime.")
                        Bullet("Withdrawing consent disables your account.")
                    }

                    Spacer(Modifier.height(10.dp))

                    // ✅ Single Checkbox (like Merchant)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = checked,
                                onClick = { checked = !checked },
                                role = Role.Checkbox
                            )
                            .padding(vertical = 8.dp)
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { checked = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color(0xFF3C4CA3),
                                uncheckedColor = Color.Gray
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "I am 18 years or older and I give explicit consent to ByoSync to process my biometric and KYC data as per the Terms & Conditions.",
                            fontSize = 13.sp,
                            color = Color(0xFF1F2937)
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    // 🔘 Action Buttons (like Merchant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                AppLogger.i(TAG, "[UI] Decline clicked → popBackStack()")
                                navController.popBackStack()
                            },
                            border = BorderStroke(1.dp, Color(0xFF1C1F3B)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Decline")
                        }

                        Button(
                            onClick = {
                                if (checked) {
                                    AppLogger.screen(TAG, "UserConsentScreen", "Proceed → user_register")
                                    navController.navigate(Screen_User.Register.route) {
                                        popUpTo(Screen_User.Consent.route) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            enabled = checked,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF3C4CA3),
                                disabledContainerColor = Color.LightGray
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Accept & Continue", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // 🌐 Language dialog
    if (showLangDialog) {
        AlertDialog(
            onDismissRequest = { showLangDialog = false },
            title = { Text("Select Language") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    languages.forEach { (name, code) ->
                        Text(
                            text = name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = false,
                                    onClick = {
                                        scope.launch {
                                            LocaleManager.saveLanguage(context, code)
                                            AppCompatDelegate.setApplicationLocales(
                                                LocaleListCompat.forLanguageTags(code)
                                            )
                                        }
                                        showLangDialog = false
                                    },
                                    role = Role.RadioButton
                                )
                                .padding(8.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLangDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

/* ========= Helpers ========= */

@Composable
fun ConsentSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1C1F3B)
            )
        )
        content()
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
fun Bullet(text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text("• ", color = Color(0xFF3C4CA3))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(color = Color.DarkGray)
        )
    }
}
