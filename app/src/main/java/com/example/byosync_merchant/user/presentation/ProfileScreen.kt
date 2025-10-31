package com.example.byosync_merchant.user.presentation

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.byosync_merchant.R
import com.example.byosync_merchant.common.ViewModel.ProfileUpdateState
import com.example.byosync_merchant.common.ViewModel.ProfileUpdateViewModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.user.viewmodels.UserProfileViewModel
import com.example.byosync_merchant.user.viewmodels.UserProfileDataState
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun UserProfileScreen(
    navController: NavController,
    userProfileViewModel: UserProfileViewModel,
    userProfileUpdateViewModel: ProfileUpdateViewModel
) {
    val TAG = "UserProfileScreen"
    val userState by userProfileViewModel.userState.collectAsState()
    val updateState by userProfileUpdateViewModel.updateState.collectAsState()
    val context = LocalContext.current

    var profileUri by remember { mutableStateOf<Uri?>(null) }
    var showOtpDialog by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }
    val isUploading = updateState is ProfileUpdateState.Uploading

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri -> profileUri = uri }
    )

    DisposableEffect(Unit) {
        AppLogger.screen(TAG, "UserProfileScreen", "Opened")
        onDispose { AppLogger.screen(TAG, "UserProfileScreen", "Closed") }
    }

    LaunchedEffect(updateState) {
        when (val state = updateState) {
            is ProfileUpdateState.Uploading -> Toast.makeText(
                context,
                context.getString(R.string.user_profile_uploading_photo),
                Toast.LENGTH_SHORT
            ).show()
            is ProfileUpdateState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                userProfileViewModel.fetchUserData()
                userProfileUpdateViewModel.resetState()
            }
            is ProfileUpdateState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                userProfileUpdateViewModel.resetState()
            }
            else -> {}
        }
    }

    when (val state = userState) {
        is UserProfileDataState.Loading -> LoadingScreen()
        is UserProfileDataState.Error -> ErrorScreen(state.message)
        is UserProfileDataState.Success -> {
            val user = state.data
            var firstName by remember { mutableStateOf(user.firstName) }
            var lastName by remember { mutableStateOf(user.lastName) }
            var email by remember { mutableStateOf(user.email) }
            var emailVerified by remember { mutableStateOf(user.emailVerified) }
            val phoneNumber = user.phoneNumber
            var isEditing by remember { mutableStateOf(false) }

            if (profileUri != null) {
                userProfileUpdateViewModel.uploadProfileImageAndUpdate(context, profileUri!!)
                profileUri = null
            }

            UserProfileContent(
                navController = navController,
                userProfileViewModel = userProfileViewModel,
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
                onEditToggle = { isEditing = !isEditing },
                onSaveChanges = {
                    userProfileUpdateViewModel.updateProfileDetails(firstName, lastName, email)
                    isEditing = false
                },
                onCancelEdit = {
                    firstName = user.firstName
                    lastName = user.lastName
                    email = user.email
                    isEditing = false
                },
                onSendOtp = {
                    userProfileUpdateViewModel.sendEmailOtp(email)
                    showOtpDialog = true
                },
                isUploading = isUploading
            )

            if (showOtpDialog) {
                OtpDialog(
                    otpInput = otpInput,
                    onOtpChange = { otpInput = it },
                    onVerifyClick = {
                        userProfileUpdateViewModel.verifyEmailOtp(otpInput)
                        showOtpDialog = false
                        emailVerified = true
                    },
                    onDismiss = { showOtpDialog = false }
                )
            }
        }
        else -> {}
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserProfileContent(
    navController: NavController,
    userProfileViewModel: UserProfileViewModel,
    profilePicUrl: String?,
    firstName: String,
    lastName: String,
    email: String,
    phoneNumber: String,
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
    isUploading: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    val refreshState = rememberSwipeRefreshState(isRefreshing)
    val skyBlue = Color(0xFF60A5FA)
    val deepSkyBlue = Color(0xFF3B82F6)

    SwipeRefresh(
        state = refreshState,
        onRefresh = {
            isRefreshing = true
            scope.launch {
                userProfileViewModel.fetchUserData(forceRefresh = true)
                delay(1000)
                isRefreshing = false
            }
        },
        modifier = Modifier.fillMaxSize()
    ) {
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.user_profile_personal_details),
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = deepSkyBlue,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onEditToggle,
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFEFF6FF), RoundedCornerShape(10.dp))
                        ) {
                            Icon(Icons.Default.Edit, null, tint = skyBlue)
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ModernTextField(
                            firstName,
                            onFirstNameChange,
                            stringResource(R.string.user_profile_first_name),
                            Modifier.weight(1f),
                            isEditing
                        )
                        ModernTextField(
                            lastName,
                            onLastNameChange,
                            stringResource(R.string.user_profile_last_name),
                            Modifier.weight(1f),
                            isEditing
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    ModernTextField(
                        email,
                        onEmailChange,
                        stringResource(R.string.user_profile_email),
                        Modifier.fillMaxWidth(),
                        isEditing
                    )
                    Spacer(Modifier.height(6.dp))
                    VerificationStatus(emailVerified)

                    Spacer(Modifier.height(16.dp))
                    ModernTextField(
                        phoneNumber,
                        {},
                        stringResource(R.string.user_profile_phone_number),
                        Modifier.fillMaxWidth(),
                        enabled = false
                    )

                    if (isEditing) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 20.dp)
                        ) {
                            OutlinedButton(
                                onClick = onCancelEdit,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = skyBlue)
                            ) {
                                Text(
                                    stringResource(R.string.user_profile_cancel),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Button(
                                onClick = onSaveChanges,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = skyBlue)
                            ) {
                                Text(
                                    stringResource(R.string.user_profile_save_changes),
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    if (!emailVerified) {
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onSendOtp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24))
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                stringResource(R.string.user_profile_verify_email),
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

// ---------- Shared Composables (same as Merchant) ----------
@Composable private fun LoadingScreen() =
    Box(Modifier.fillMaxSize().background(Color(0xFFF0F9FF)), Alignment.Center) {
        CircularProgressIndicator(color = Color(0xFF60A5FA), strokeWidth = 3.dp)
    }

@Composable private fun ErrorScreen(message: String) =
    Box(Modifier.fillMaxSize().background(Color(0xFFF0F9FF)), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Icon(Icons.Default.Warning, null, tint = Color(0xFFEF4444), modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(16.dp))
            Text(message, color = Color(0xFFEF4444), fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, fontSize = 16.sp)
        }
    }

@Composable private fun VerificationStatus(isVerified: Boolean) {
    val context = LocalContext.current
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp)) {
        Box(Modifier.size(8.dp).background(if (isVerified) Color(0xFF10B981) else Color(0xFFEF4444), CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(
            context.getString(
                if (isVerified) R.string.user_profile_email_verified
                else R.string.user_profile_email_not_verified
            ),
            color = if (isVerified) Color(0xFF10B981) else Color(0xFFEF4444),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable private fun ProfilePhotoSection(profilePicUrl: String?, onPickImage: () -> Unit, isUploading: Boolean) {
    val context = LocalContext.current
    val skyBlue = Color(0xFF60A5FA)
    val lightSkyBlue = Color(0xFF93C5FD)
    Box(Modifier.fillMaxWidth(), Alignment.Center) {
        Box(Modifier.offset(y = (-50).dp)) {
            Box(
                Modifier
                    .size(130.dp)
                    .background(
                        brush = Brush.linearGradient(listOf(lightSkyBlue, skyBlue)),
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
                        contentDescription = context.getString(R.string.user_profile_picture_desc),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    if (isUploading) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Color.Black.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp)
                        }
                    }
                }

            }
            IconButton(
                onClick = { if (!isUploading) onPickImage() },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-4).dp, y = (-4).dp)
                    .size(42.dp)
                    .shadow(8.dp, CircleShape)
                    .background(if (isUploading) Color.Gray else skyBlue, CircleShape),
                enabled = !isUploading
            ) { Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(20.dp)) }
        }
    }
}

@Composable private fun OtpDialog(
    otpInput: String,
    onOtpChange: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val skyBlue = Color(0xFF60A5FA)
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = Color.White,
        title = {
            Text(
                stringResource(R.string.user_profile_otp_dialog_title),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = skyBlue
            )
        },
        text = {
            Column {
                Text(
                    stringResource(R.string.user_profile_otp_dialog_message),
                    color = Color(0xFF6B7280),
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = otpInput,
                    onValueChange = onOtpChange,
                    label = { Text(stringResource(R.string.user_profile_otp_label)) },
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
                onClick = onVerifyClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = skyBlue)
            ) {
                Text(
                    stringResource(R.string.user_profile_otp_verify),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    stringResource(R.string.user_profile_otp_cancel),
                    color = Color(0xFF6B7280)
                )
            }
        }
    )
}

@Composable private fun HeaderSection(navController: NavController) {
    val context = LocalContext.current
    val skyBlue = Color(0xFF60A5FA)
    val lightSkyBlue = Color(0xFF93C5FD)
    Box(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(lightSkyBlue, skyBlue)))
            .padding(vertical = 50.dp, horizontal = 20.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = context.getString(R.string.user_profile_back_desc),
                        tint = Color.White
                    )
                }
                Text(
                    stringResource(R.string.user_profile_title),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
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