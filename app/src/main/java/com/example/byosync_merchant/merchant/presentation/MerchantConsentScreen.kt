@file:SuppressLint("LocalContextConfigurationRead")

package com.example.byosync_merchant.merchant.presentation

import android.annotation.SuppressLint
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.navigation.NavController
import com.example.byosync_merchant.R
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.utils.LocaleManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MerchantConsentScreen(navController: NavController) {
    val TAG = "MerchantConsentScreen"
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var checked by remember { mutableStateOf(false) }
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
    LaunchedEffect(Unit) { AppLogger.screen(TAG, "MerchantConsentScreen", "Opened") }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "MerchantConsentScreen", "Closed") } }

    // 🌐 Debug locale info
    LaunchedEffect(Unit) {
        val localeTags = context.resources.configuration.locales.toLanguageTags()
        AppLogger.i(TAG, "[DEBUG] Current locales: $localeTags")
    }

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

                IconButton(onClick = {
                    AppLogger.i(TAG, "[UI] Language change button clicked")
                    showLangDialog = true
                }) {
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
                        text = stringResource(R.string.consent_welcome_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1C1F3B)
                        )
                    )
                    Text(
                        text = stringResource(R.string.consent_subtitle),
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                    )

                    Spacer(Modifier.height(10.dp))
                    // 🔹 Consent sections (unchanged for readability)
                    ConsentSection(stringResource(R.string.consent_before_begin_title)) {
                        Bullet(stringResource(R.string.consent_before_begin_text))
                    }
                    ConsentSection(stringResource(R.string.consent_eligibility_title)) {
                        Bullet(stringResource(R.string.consent_eligibility_text))
                    }
                    ConsentSection(stringResource(R.string.consent_agree_title)) {
                        Bullet(stringResource(R.string.consent_agree_point1))
                        Bullet(stringResource(R.string.consent_agree_point2))
                        Bullet(stringResource(R.string.consent_agree_point3))
                        Bullet(stringResource(R.string.consent_agree_point4))
                        Bullet(stringResource(R.string.consent_agree_point5))
                        Bullet(stringResource(R.string.consent_agree_point6))
                    }
                    ConsentSection(stringResource(R.string.consent_kyc_title)) {
                        Bullet(stringResource(R.string.consent_kyc_text1))
                        Bullet(stringResource(R.string.consent_kyc_text2))
                        Bullet(stringResource(R.string.consent_kyc_text3))
                    }
                    ConsentSection(stringResource(R.string.consent_settlement_title)) {
                        Bullet(stringResource(R.string.consent_settlement_text1))
                        Bullet(stringResource(R.string.consent_settlement_text2))
                    }
                    ConsentSection(stringResource(R.string.consent_rights_title)) {
                        Bullet(stringResource(R.string.consent_rights_text1))
                        Bullet(stringResource(R.string.consent_rights_text2))
                        Bullet(stringResource(R.string.consent_rights_text3))
                    }
                    ConsentSection(stringResource(R.string.consent_liability_title)) {
                        Bullet(stringResource(R.string.consent_liability_text1))
                        Bullet(stringResource(R.string.consent_liability_text2))
                        Bullet(stringResource(R.string.consent_liability_text3))
                        Bullet(stringResource(R.string.consent_liability_text4))
                    }
                    ConsentSection(stringResource(R.string.consent_processing_title)) {
                        Bullet(stringResource(R.string.consent_processing_text2))
                        Bullet(stringResource(R.string.consent_processing_text3))
                        Bullet(stringResource(R.string.consent_processing_text4))
                        Text(
                            text = stringResource(R.string.consent_processing_footer),
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                        )
                    }
                    ConsentSection(stringResource(R.string.consent_support_title)) {
                        Bullet(stringResource(R.string.consent_support_text1))
                        Bullet(stringResource(R.string.consent_support_text2))
                        Bullet(stringResource(R.string.consent_support_text3))
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.consent_explicit_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = stringResource(R.string.consent_explicit_text),
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.DarkGray)
                    )

                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = {
                                checked = it
                                AppLogger.i(
                                    TAG,
                                    "[UI] Checkbox toggled: checked=$checked"
                                )
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.consent_checkbox_text),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                AppLogger.i(TAG, "[UI] Decline clicked → popBackStack()")
                                navController.popBackStack()
                            },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, Color(0xFF1C1F3B))
                        ) {
                            Text(stringResource(R.string.consent_decline))
                        }

                        Button(
                            onClick = {
                                AppLogger.i(TAG, "[UI] Accept clicked (checked=$checked)")
                                if (checked) {
                                    navController.navigate("merchant_nav")
                                    AppLogger.screen(TAG, "MerchantConsentScreen", "Proceed to merchant_nav")
                                } else {
                                    AppLogger.i(TAG, "[WARN] Accept clicked without consent checkbox")
                                }
                            },
                            enabled = checked,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF3C4CA3),
                                disabledContainerColor = Color.LightGray
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.consent_accept))
                        }
                    }
                }
            }
        }
    }

    if (showLangDialog) {
        AlertDialog(
            onDismissRequest = {
                showLangDialog = false
                AppLogger.i(TAG, "[UI] Language dialog dismissed")
            },
            title = { Text("Select Language") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    languages.forEach { (name, code) ->
                        Text(
                            text = name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    AppLogger.i(TAG, "[UI] Language selected: $code ($name)")
                                    scope.launch {
                                        LocaleManager.saveLanguage(context, code)
                                        AppCompatDelegate.setApplicationLocales(
                                            LocaleListCompat.forLanguageTags(code)
                                        )
                                    }
                                    showLangDialog = false
                                }
                                .padding(8.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    AppLogger.i(TAG, "[UI] Language dialog closed manually")
                    showLangDialog = false
                }) {
                    Text("Close")
                }
            }
        )
    }
}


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
