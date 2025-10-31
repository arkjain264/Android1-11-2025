package com.example.byosync_merchant.merchant.presentation

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.byosync_merchant.R
import com.example.byosync_merchant.common.ViewModel.ProfileUpdateState
import com.example.byosync_merchant.common.ViewModel.ProfileUpdateViewModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.utils.LocaleManager
import com.example.byosync_merchant.merchant.ViewModels.*
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    navController: NavController,
    merchantProfileViewModel: MerchantProfileViewModel,
    profileUpdateViewModel: ProfileUpdateViewModel
) {
    val TAG = "ProfileScreen"
    val userState by merchantProfileViewModel.userState.collectAsState()
    val updateState by profileUpdateViewModel.updateState.collectAsState()
    val context = LocalContext.current

    var profileUri by remember { mutableStateOf<Uri?>(null) }
    var showOtpDialog by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }
    val isUploading = updateState is ProfileUpdateState.Uploading

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            AppLogger.i(TAG, "[UI] Profile photo picker opened")
            profileUri = uri
        }
    )

    DisposableEffect(Unit) {
        AppLogger.screen(TAG, "ProfileScreen", "Opened")
        onDispose {
            AppLogger.screen(TAG, "ProfileScreen", "Closed")
        }
    }

    LaunchedEffect(updateState) {
        when (val state = updateState) {
            is ProfileUpdateState.Uploading -> {
                Toast.makeText(context, context.getString(R.string.profile_uploading_photo), Toast.LENGTH_SHORT).show()
                AppLogger.i(TAG, "[UI] Uploading profile photo")
            }
            is ProfileUpdateState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                AppLogger.i(TAG, "[UI] Profile update success → refreshing user data")
                merchantProfileViewModel.fetchUserData()
                profileUpdateViewModel.resetState()
            }
            is ProfileUpdateState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                AppLogger.e(TAG, "[UI] Profile update error: ${state.message}")
                profileUpdateViewModel.resetState()
            }
            else -> {}
        }
    }

    when (val state = userState) {
        is MerchantProfileDataState.Loading -> {
            AppLogger.i(TAG, "[UI] LoadingScreen displayed")
            LoadingScreen()
        }
        is MerchantProfileDataState.Error -> {
            AppLogger.e(TAG, "[UI] ErrorScreen displayed: ${state.message}")
            ErrorScreen(state.message)
        }
        is MerchantProfileDataState.Success -> {
            val user = state.user.data
            val addressText = user.address?.let {
                "${it.address1}, ${it.city}, ${it.state} - ${it.pincode}"
            } ?: "No address available"

            val phoneNumber by remember { mutableStateOf(user.phoneNumber) }
            var firstName by remember { mutableStateOf(user.firstName) }
            var lastName by remember { mutableStateOf(user.lastName) }
            var email by remember { mutableStateOf(user.email) }
            var emailVerified by remember { mutableStateOf(user.emailVerified) }
            var isEditing by remember { mutableStateOf(false) }

            if (profileUri != null) {
                AppLogger.i(TAG, "[UI] Upload triggered from profile photo picker")
                profileUpdateViewModel.uploadProfileImageAndUpdate(context, profileUri!!)
                profileUri = null
            }

            ProfileContent(
                navController = navController,
                merchantProfileViewModel = merchantProfileViewModel,
                merchantName = user.merchantName ?: "Merchant",
                gstNumber = user.gstNumber ?: "N/A",
                address = addressText,
                profilePicUrl = user.profilePic,
                firstName = firstName,
                lastName = lastName,
                email = email,
                phoneNumber = phoneNumber,
                emailVerified = emailVerified,
                isEditing = isEditing,
                onFirstNameChange = { firstName = it },
                onLastNameChange = { lastName = it },
                onEmailChange = { email = it },
                onPickImage = { launcher.launch("image/*") },
                onEditToggle = {
                    isEditing = !isEditing
                    AppLogger.i(TAG, "[UI] Edit toggled → $isEditing")
                },
                onSaveChanges = {
                    AppLogger.i(TAG, "[UI] Save clicked → updating profile")
                    profileUpdateViewModel.updateProfileDetails(firstName, lastName, email)
                    isEditing = false
                },
                onCancelEdit = {
                    AppLogger.i(TAG, "[UI] Edit canceled → reverting fields")
                    firstName = user.firstName
                    lastName = user.lastName
                    email = user.email
                    isEditing = false
                },
                onSendOtp = {
                    AppLogger.i(TAG, "[UI] Send OTP clicked for email=$email")
                    profileUpdateViewModel.sendEmailOtp(email)
                    showOtpDialog = true
                    AppLogger.i(TAG, "[UI] OTP dialog opened")
                },
                isUploading = isUploading
            )

            if (showOtpDialog) {
                OtpDialog(
                    otpInput = otpInput,
                    onOtpChange = { otpInput = it },
                    onVerifyClick = {
                        AppLogger.i(TAG, "[UI] Verifying OTP via ViewModel")
                        profileUpdateViewModel.verifyEmailOtp(otpInput)
                        showOtpDialog = false
                        emailVerified = true
                    },
                    onDismiss = {
                        AppLogger.i(TAG, "[UI] OTP dialog dismissed")
                        showOtpDialog = false
                    }
                )
            }
        }
        else -> {}
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileContent(
    navController: NavController,
    merchantProfileViewModel: MerchantProfileViewModel,
    merchantName: String,
    gstNumber: String,
    address: String,
    profilePicUrl: String?,
    firstName: String,
    lastName: String,
    email: String,
    emailVerified: Boolean,
    isEditing: Boolean,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPickImage: () -> Unit,
    onEditToggle: () -> Unit,
    onSaveChanges: () -> Unit,
    onCancelEdit: () -> Unit,
    onSendOtp: () -> Unit,
    isUploading: Boolean,
    phoneNumber: String
) {
    val TAG = "ProfileContent"
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    val refreshState = rememberSwipeRefreshState(isRefreshing)
    val skyBlue = Color(0xFF60A5FA)
    val deepSkyBlue = Color(0xFF3B82F6)

    DisposableEffect(Unit) {
        AppLogger.screen(TAG, "ProfileContent", "Opened")
        onDispose {
            AppLogger.screen(TAG, "ProfileContent", "Closed")
        }
    }

    SwipeRefresh(
        state = refreshState,
        onRefresh = {
            AppLogger.i(TAG, "[UI] Pull-to-refresh triggered")
            isRefreshing = true
            scope.launch {
                // ✅ Force a backend refresh
                merchantProfileViewModel.fetchUserData(forceRefresh = true)
                delay(1000)
                isRefreshing = false
                AppLogger.i(TAG, "[UI] Refresh completed")
            }
        },
        modifier = Modifier.fillMaxSize()
    )
    {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF0F9FF))
                .verticalScroll(rememberScrollState())
        ) {
            HeaderSection(navController)
            ProfilePhotoSection(profilePicUrl, onPickImage, isUploading)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-30).dp)
                    .shadow(12.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.profile_section_personal_details),
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = deepSkyBlue,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                AppLogger.i(TAG, "[UI] Edit button pressed → calling onEditToggle()")
                                onEditToggle()
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFEFF6FF), RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = stringResource(R.string.profile_button_edit),
                                tint = skyBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ModernTextField(firstName, onFirstNameChange, stringResource(R.string.profile_label_first_name), Modifier.weight(1f), isEditing)
                        ModernTextField(lastName, onLastNameChange, stringResource(R.string.profile_label_last_name), Modifier.weight(1f), isEditing)
                    }

                    Spacer(Modifier.height(16.dp))
                    // Phone Number Field (Non-editable)
                    ModernTextField(
                        value = phoneNumber,
                        onValueChange = {},
                        label = stringResource(R.string.profile_label_phone_number),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false // Always non-editable
                    )

                    Spacer(Modifier.height(16.dp))
                    ModernTextField(
                        email, onEmailChange, stringResource(R.string.profile_label_email),
                        Modifier.fillMaxWidth(), isEditing
                    )

                    Spacer(Modifier.height(6.dp))
                    VerificationStatus(emailVerified)

                    if (isEditing) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    AppLogger.i(TAG, "[UI] Cancel clicked → reverting changes")
                                    onCancelEdit()
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = skyBlue)
                            ) {
                                Text(stringResource(R.string.profile_button_cancel), fontWeight = FontWeight.SemiBold)
                            }

                            Button(
                                onClick = {
                                    AppLogger.i(TAG, "[UI] Save clicked → updating profile")
                                    onSaveChanges()
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = skyBlue)
                            ) {
                                Text(stringResource(R.string.profile_button_save_changes), color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    if (!emailVerified) {
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                AppLogger.i(TAG, "[UI] Verify email clicked → launching OTP send flow")
                                onSendOtp()
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24))
                        ) {
                            Icon(Icons.Default.Warning, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.profile_button_verify_email), color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    Divider(color = Color(0xFFE5E7EB))
                    Spacer(Modifier.height(24.dp))

                    Text(stringResource(R.string.profile_section_business_info), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = deepSkyBlue)
                    Spacer(Modifier.height(16.dp))

                    InfoCard(stringResource(R.string.profile_label_merchant_name), merchantName, Icons.Default.Store)
                    Spacer(Modifier.height(12.dp))
                    InfoCard(stringResource(R.string.profile_label_gst_number), gstNumber, Icons.Default.AccountBalance)
                    Spacer(Modifier.height(12.dp))
                    InfoCard(stringResource(R.string.profile_label_address), address, Icons.Default.LocationOn)
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}


@Composable
private fun ModernTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val skyBlue = Color(0xFF60A5FA)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color(0xFF1F2937),
            unfocusedTextColor = Color(0xFF1F2937),
            disabledTextColor = Color(0xFF6B7280),
            focusedContainerColor = Color(0xFFF0F9FF),
            unfocusedContainerColor = Color(0xFFF9FAFB),
            disabledContainerColor = Color(0xFFF3F4F6),
            focusedBorderColor = skyBlue,
            unfocusedBorderColor = Color(0xFFE5E7EB),
            disabledBorderColor = Color(0xFFE5E7EB),
            focusedLabelColor = skyBlue,
            unfocusedLabelColor = Color(0xFF6B7280),
            disabledLabelColor = Color(0xFF9CA3AF),
            cursorColor = skyBlue
        ),
        trailingIcon = trailingIcon
    )
}

@Composable
private fun HeaderSection(navController: NavController) {
    val TAG = "HeaderSection"
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showLangDialog by remember { mutableStateOf(false) }

    val languages = listOf(
        "English" to "en",
        "हिन्दी" to "hi",
        "বাংলা" to "bn",
        "தமிழ்" to "ta",
        "मराठी" to "mr",
        "മലയാളം" to "ml"
    )

    val skyBlue = Color(0xFF60A5FA)
    val lightSkyBlue = Color(0xFF93C5FD)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(lightSkyBlue, skyBlue)
                )
            )
            .padding(vertical = 50.dp, horizontal = 20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        AppLogger.i(TAG, "[NAV] Back pressed → popBackStack()")
                        navController.popBackStack()
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.profile_screen_title),
                        tint = Color.White
                    )
                }

                Text(
                    text = stringResource(R.string.profile_screen_title),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }

            IconButton(onClick = {
                AppLogger.i(TAG, "[UI] Language dialog opened")
                showLangDialog = true
            }) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = stringResource(R.string.language_button_description),
                    tint = Color.White
                )
            }
        }
    }

    if (showLangDialog) {
        AlertDialog(
            onDismissRequest = {
                AppLogger.i(TAG, "[UI] Language dialog dismissed")
                showLangDialog = false
            },
            title = { Text(stringResource(R.string.language_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    languages.forEach { (name, code) ->
                        Text(
                            text = name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    AppLogger.i(TAG, "[UI] Language selected: $name ($code)")
                                    scope.launch {
                                        LocaleManager.saveLanguage(context, code)
                                        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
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
                    Text(stringResource(R.string.language_dialog_close))
                }
            }
        )
    }
}

@Composable
private fun ProfilePhotoSection(
    profilePicUrl: String?,
    onPickImage: () -> Unit,
    isUploading: Boolean
) {
    val TAG = "ProfilePhotoSection"
    val skyBlue = Color(0xFF60A5FA)
    val lightSkyBlue = Color(0xFF93C5FD)

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.offset(y = (-50).dp)) {
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .background(
                        brush = Brush.linearGradient(colors = listOf(lightSkyBlue, skyBlue)),
                        shape = CircleShape
                    )
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                val painter = rememberAsyncImagePainter(model = profilePicUrl ?: R.drawable.byosync)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painter,
                        contentDescription = "Profile Picture",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    if (isUploading) {
                        Box(
                            modifier = Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp)
                        }
                    }
                }
            }

            IconButton(
                onClick = {
                    if (!isUploading) {
                        AppLogger.i(TAG, "[UI] Edit (image picker) clicked")
                        onPickImage()
                    } else {
                        AppLogger.i(TAG, "[UI] Edit disabled during upload")
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-4).dp, y = (-4).dp)
                    .size(42.dp)
                    .shadow(8.dp, CircleShape)
                    .background(if (isUploading) Color.Gray else skyBlue, CircleShape),
                enabled = !isUploading
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun OtpDialog(
    otpInput: String,
    onOtpChange: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val TAG = "OtpDialog"
    val skyBlue = Color(0xFF60A5FA)

    AppLogger.i(TAG, "[UI] OTP dialog opened")

    AlertDialog(
        onDismissRequest = {
            AppLogger.i(TAG, "[UI] OTP dialog dismissed")
            onDismiss()
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = stringResource(R.string.profile_verify_email_title),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = skyBlue
            )
        },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.profile_otp_instruction),
                    color = Color(0xFF6B7280),
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = otpInput,
                    onValueChange = {
                        onOtpChange(it)
                        AppLogger.i(TAG, "[UI] OTP input changed")
                    },
                    label = { Text(stringResource(R.string.profile_otp_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = skyBlue,
                        focusedLabelColor = skyBlue,
                        cursorColor = skyBlue,
                        focusedContainerColor = Color(0xFFF0F9FF)
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    AppLogger.i(TAG, "[UI] Verify button clicked → invoking ViewModel verifyEmailOtp()")
                    onVerifyClick()
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = skyBlue),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Text(
                    text = stringResource(R.string.profile_verify_button),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = {
                AppLogger.i(TAG, "[UI] Cancel button clicked → closing OTP dialog")
                onDismiss()
            }) {
                Text(
                    text = stringResource(R.string.profile_cancel_button),
                    color = Color(0xFF6B7280),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}

@Composable
private fun VerificationStatus(isVerified: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(
                    color = if (isVerified) Color(0xFF10B981) else Color(0xFFEF4444),
                    shape = CircleShape
                )
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = stringResource(
                if (isVerified) R.string.profile_email_verified
                else R.string.profile_email_not_verified
            ),            color = if (isVerified) Color(0xFF10B981) else Color(0xFFEF4444),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun InfoCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    val skyBlue = Color(0xFF60A5FA)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF0F9FF)
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = skyBlue,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    label,
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280),
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    value,
                    fontSize = 15.sp,
                    color = Color(0xFF111827),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    val skyBlue = Color(0xFF60A5FA)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F9FF)),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = skyBlue, strokeWidth = 3.dp)
    }
}

@Composable
private fun ErrorScreen(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F9FF)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = Color(0xFFEF4444),
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = message,
                color = Color(0xFFEF4444),
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                fontSize = 16.sp
            )
        }
    }
}


