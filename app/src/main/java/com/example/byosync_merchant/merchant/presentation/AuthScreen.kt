package com.example.byosync_merchant.merchant.presentation

import android.Manifest
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.byosync_merchant.R
import com.example.byosync_merchant.common.ViewModel.LoginState
import com.example.byosync_merchant.common.ViewModel.LoginViewModel
import com.example.byosync_merchant.common.ViewModel.PhoneOtpViewModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.ViewModels.MerchantRegisterViewModel
import com.example.byosync_merchant.merchant.ViewModels.RegisterState
import com.example.byosync_merchant.merchant.utility.CameraXPreview
import com.example.byosync_merchant.ui.theme.primaryBlue
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    navController: NavController,
    phoneOtpViewModel: PhoneOtpViewModel,
    merchantRegisterViewModel: MerchantRegisterViewModel,
    loginViewModel: LoginViewModel,
    onRegisterSuccess: () -> Unit,
    onLoginSuccess: () -> Unit,
    onRegisterRequested: () -> Unit
) {
    val TAG = "AuthScreen"
    var showLogin by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { AppLogger.screen(TAG, "AuthScreen", "Opened") }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "AuthScreen", "Closed") } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Back button at top left
        IconButton(
            onClick = {
                AppLogger.i(TAG, "[UI] AuthScreen back clicked → popBackStack()")
                navController.popBackStack()
            },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = primaryBlue,
                modifier = Modifier.size(28.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(top = 80.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with animated visibility
            AnimatedVisibility(
                visible = !showLogin,
                enter = fadeIn(animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)) +
                        scaleIn(initialScale = 0.9f, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)),
                exit = fadeOut(animationSpec = tween(200)) +
                        scaleOut(targetScale = 0.95f, animationSpec = tween(200))
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 48.dp)
                ) {
                    // Icon circle
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(primaryBlue.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = primaryBlue,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = stringResource(R.string.auth_welcome_to),
                        color = Color(0xFF6B7280),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.auth_app_name),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryBlue
                    )
                }
            }

            // Choice buttons (Login / Register)
            AnimatedVisibility(
                visible = !showLogin,
                enter = fadeIn(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ) + expandVertically(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
                exit = fadeOut(animationSpec = tween(150)) +
                        shrinkVertically(animationSpec = tween(150))
            ) {
                AuthChoiceSection(
                    onLoginClick = {
                        AppLogger.i(TAG, "[UI] Button clicked: Login")
                        showLogin = true
                    },
                    onRegisterClick = {
                        AppLogger.i(TAG, "[UI] Button clicked: Register → navigate to Consent")
                        onRegisterRequested()
                    }
                )
            }

            // Login Flow
            AnimatedVisibility(
                visible = showLogin,
                enter = fadeIn(animationSpec = tween(250, easing = FastOutSlowInEasing)) +
                        slideInVertically(
                            initialOffsetY = { it / 4 },
                            animationSpec = tween(250, easing = FastOutSlowInEasing)
                        ),
                exit = fadeOut(animationSpec = tween(200)) +
                        slideOutVertically(
                            targetOffsetY = { it / 4 },
                            animationSpec = tween(200)
                        )
            ) {
                LoginSection(
                    onBack = {
                        AppLogger.i(TAG, "[UI] Back clicked in LoginSection")
                        showLogin = false
                    },
                    onLoginSuccess = {
                        AppLogger.i(TAG, "[NAV] Login success → HomeScreen")
                        onLoginSuccess()
                    },
                    loginViewModel = loginViewModel
                )
            }
        }
    }
}

@Composable
fun AuthChoiceSection(onLoginClick: () -> Unit, onRegisterClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = stringResource(R.string.auth_get_started),
            fontSize = 22.sp,
            color = Color(0xFF1F2937),
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.auth_choose_continue),
            color = Color(0xFF6B7280),
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Login button - filled
        Button(
            onClick = onLoginClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryBlue,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 2.dp
            )
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.auth_login_button),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Register button - outlined
        Button(
            onClick = onRegisterClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = primaryBlue
            ),
            border = BorderStroke(2.dp, primaryBlue),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp
            )
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.auth_register_button),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun LoginSection(
    onBack: () -> Unit,
    onLoginSuccess: () -> Unit,
    loginViewModel: LoginViewModel
) {
    val TAG = "LoginSection"
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    LaunchedEffect(Unit) { AppLogger.screen(TAG, "LoginSection", "Opened") }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "LoginSection", "Closed") } }

    if (cameraPermissionState.status.isGranted) {
        AppLogger.i(TAG, "[PERMISSION] Camera granted")
        CameraLoginScreen(onBack, onLoginSuccess, loginViewModel)
    } else {
        AppLogger.i(TAG, "[PERMISSION] Camera not granted")
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Permission icon
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(primaryBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = primaryBlue,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = stringResource(R.string.login_permission_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.login_permission_description),
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                color = Color(0xFF6B7280),
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(40.dp))
            Button(
                onClick = {
                    AppLogger.i(TAG, "[UI] Requesting camera permission")
                    cameraPermissionState.launchPermissionRequest()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlue,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 2.dp
                )
            ) {
                Text(
                    text = stringResource(R.string.login_permission_grant_button),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = {
                AppLogger.i(TAG, "[UI] Go Back clicked")
                onBack
            }) {
                Text(
                    text = stringResource(R.string.login_permission_go_back_button),
                    color = primaryBlue,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
fun RegisterFlow(
    onBack: () -> Unit,
    onRegisterSuccess: () -> Unit,
    phoneOtpViewModel: PhoneOtpViewModel,
    merchantRegisterViewModel: MerchantRegisterViewModel
) {
    val TAG = "RegisterFlow"
    var registrationStep by remember { mutableStateOf("otp_step") }

    LaunchedEffect(Unit) { AppLogger.screen(TAG, "RegisterFlow", "Opened") }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "RegisterFlow", "Closed") } }

    val uiState by phoneOtpViewModel.uiState.collectAsStateWithLifecycle()
    val phoneNumber by phoneOtpViewModel.phoneNumber.collectAsStateWithLifecycle()
    val otp by phoneOtpViewModel.otp.collectAsStateWithLifecycle()

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        phoneOtpViewModel.navigationEvent.collect {
            AppLogger.i(TAG, "[NAV] OTP verified → Form Step")
            registrationStep = "form_step"
        }
    }

    uiState.error?.let { message ->
        LaunchedEffect(message) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            phoneOtpViewModel.clearError()
        }
    }

    when (registrationStep) {
        "otp_step" -> {
            OtpScreen(
                phone = phoneNumber,
                onPhoneChange = {
                    AppLogger.i(TAG, "[UI] Phone changed → $it")
                    phoneOtpViewModel.onPhoneNumberChanged(it)
                },
                otp = otp,
                onOtpChange = {
                    AppLogger.i(TAG, "[UI] OTP input changed → $it")
                    phoneOtpViewModel.onOtpChanged(it)
                },
                onRequestOtp = {
                    AppLogger.i(TAG, "[UI] Request OTP clicked")
                    phoneOtpViewModel.requestOtp()
                },
                onVerifyOtp = {
                    AppLogger.i(TAG, "[UI] Verify OTP clicked")
                    phoneOtpViewModel.verifyOtp()
                },
                onBack = {
                    AppLogger.i(TAG, "[UI] Back clicked (OTP step)")
                    onBack()
                },
                otpRequested = uiState.currentStage == 2,
                isLoading = uiState.isLoading
            )
        }

        "form_step" -> {
            AppLogger.screen(TAG, "RegisterForm", "Opened")
            RegisterForm(
                phoneNumber = phoneNumber,
                onRegisterSuccess = {
                    AppLogger.i(TAG, "[NAV] Registration success → Home")
                    onRegisterSuccess()
                },
                merchantRegisterViewModel = merchantRegisterViewModel
            )
        }
    }
}

@Composable
fun OtpScreen(
    phone: String,
    onPhoneChange: (String) -> Unit,
    otp: String,
    onOtpChange: (String) -> Unit,
    onRequestOtp: () -> Unit,
    onVerifyOtp: () -> Unit,
    onBack: () -> Unit,
    otpRequested: Boolean,
    isLoading: Boolean
) {
    val TAG = "OtpScreen"

    var resendTimer by remember { mutableStateOf(60) }
    var isResendEnabled by remember { mutableStateOf(false) }

    LaunchedEffect(otpRequested) {
        if (otpRequested) {
            isResendEnabled = false
            resendTimer = 60
            while (resendTimer > 0) {
                delay(1000)
                resendTimer--
            }
            isResendEnabled = true
        }
    }

    LaunchedEffect(Unit) { AppLogger.screen(TAG, "OtpScreen", "Opened") }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "OtpScreen", "Closed") } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Back button at top left
        IconButton(
            onClick = {
                AppLogger.i(TAG, "[UI] Back clicked")
                onBack()
            },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = primaryBlue,
                modifier = Modifier.size(28.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(top = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(primaryBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = primaryBlue,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = if (!otpRequested)
                    stringResource(R.string.otp_screen_title_phone_verification)
                else
                    stringResource(R.string.otp_screen_title_enter_otp),
                fontSize = 28.sp,
                color = Color(0xFF1F2937),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (!otpRequested)
                    stringResource(R.string.otp_screen_subtitle_request)
                else
                    stringResource(R.string.otp_screen_subtitle_verify),
                color = Color(0xFF6B7280),
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Phone input
            OutlinedTextField(
                value = phone,
                onValueChange = {
                    if (!otpRequested && it.length <= 10) {
                        AppLogger.i(TAG, "[UI] Phone input changed")
                        onPhoneChange(it.filter { c -> c.isDigit() })
                    }
                },
                label = { Text(stringResource(R.string.otp_screen_label_phone_number)) },
                placeholder = { Text(stringResource(R.string.otp_screen_placeholder_phone_number)) },
                prefix = { Text("+91 ", color = Color(0xFF6B7280)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                enabled = !otpRequested,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFF1F2937),
                    unfocusedTextColor = Color(0xFF1F2937),
                    disabledTextColor = Color(0xFF6B7280),
                    focusedBorderColor = primaryBlue,
                    unfocusedBorderColor = Color(0xFFE5E7EB),
                    disabledBorderColor = Color(0xFFE5E7EB),
                    focusedLabelColor = primaryBlue,
                    unfocusedLabelColor = Color(0xFF6B7280),
                    disabledLabelColor = Color(0xFF6B7280),
                    cursorColor = primaryBlue,
                    disabledContainerColor = Color(0xFFF9FAFB)
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // OTP input
            if (otpRequested) {
                OutlinedTextField(
                    value = otp,
                    onValueChange = {
                        if (it.length <= 6) {
                            AppLogger.i(TAG, "[UI] OTP input changed")
                            onOtpChange(it.filter { c -> c.isDigit() })
                        }
                    },
                    label = { Text(stringResource(R.string.otp_screen_label_verification_code)) },
                    placeholder = { Text(stringResource(R.string.otp_screen_placeholder_verification_code)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1F2937),
                        unfocusedTextColor = Color(0xFF1F2937),
                        focusedBorderColor = primaryBlue,
                        unfocusedBorderColor = Color(0xFFE5E7EB),
                        focusedLabelColor = primaryBlue,
                        unfocusedLabelColor = Color(0xFF6B7280),
                        cursorColor = primaryBlue
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Resend OTP
                TextButton(
                    onClick = {
                        if (isResendEnabled) {
                            AppLogger.i(TAG, "[UI] Resend OTP clicked → requestOtp()")
                            onRequestOtp()
                            isResendEnabled = false
                            resendTimer = 60
                        }
                    },
                    enabled = isResendEnabled
                ) {
                    Text(
                        text = if (isResendEnabled)
                            "Resend OTP"
                        else
                            "Resend OTP in ${resendTimer}s",
                        color = if (isResendEnabled) primaryBlue else Color(0xFF9CA3AF),
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Action button
            Button(
                onClick = {
                    if (!otpRequested) {
                        AppLogger.i(TAG, "[UI] Request OTP clicked")
                        onRequestOtp()
                    } else {
                        AppLogger.i(TAG, "[UI] Verify OTP clicked")
                        onVerifyOtp()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = !isLoading && (if (!otpRequested) phone.length == 10 else otp.length == 6),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlue,
                    contentColor = Color.White,
                    disabledContainerColor = primaryBlue.copy(alpha = 0.4f),
                    disabledContentColor = Color.White.copy(alpha = 0.7f)
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 2.dp
                )
            ) {
                if (isLoading) {
                    AppLogger.i(TAG, "[STATE] Loading OTP action")
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        text = if (!otpRequested)
                            stringResource(R.string.otp_screen_button_send_otp)
                        else
                            stringResource(R.string.otp_screen_button_verify_code),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun CameraLoginScreen(
    onBack: () -> Unit,
    onLoginSuccess: () -> Unit,
    loginViewModel: LoginViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val TAG = "CameraLoginScreen"
    var userName by remember { mutableStateOf("") }
    val context = LocalContext.current
    val loginState by loginViewModel.loginState.collectAsState()

    LaunchedEffect(Unit) { AppLogger.screen(TAG, "CameraLoginScreen", "Opened") }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "CameraLoginScreen", "Closed") } }

    val emptyNameToast = context.getString(R.string.camera_login_empty_name_toast)
    val successToast = context.getString(R.string.camera_login_success_toast)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Back button at top left
        IconButton(
            onClick = {
                AppLogger.i(TAG, "[UI] Back clicked")
                onBack()
            },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = primaryBlue,
                modifier = Modifier.size(28.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(top = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.camera_login_title),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.camera_login_subtitle),
                color = Color(0xFF6B7280),
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Camera preview with modern border
            Surface(
                modifier = Modifier.size(280.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(3.dp, primaryBlue.copy(alpha = 0.2f))
            ) {
                CameraXPreview(
                    lifecycleOwner = LocalLifecycleOwner.current,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            OutlinedTextField(
                value = userName,
                onValueChange = {
                    AppLogger.i(TAG, "[UI] Typing username: $it")
                    userName = it
                },
                label = { Text(stringResource(R.string.camera_login_enter_name_label)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFF1F2937),
                    unfocusedTextColor = Color(0xFF1F2937),
                    focusedBorderColor = primaryBlue,
                    unfocusedBorderColor = Color(0xFFE5E7EB),
                    focusedLabelColor = primaryBlue,
                    unfocusedLabelColor = Color(0xFF6B7280),
                    cursorColor = primaryBlue
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    AppLogger.i(TAG, "[UI] Login button clicked")
                    if (userName.isNotBlank()) {
                        loginViewModel.loginUser(userName)
                    } else {
                        AppLogger.e(TAG, "[UI] Empty username error")
                        Toast.makeText(context, emptyNameToast, Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlue,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 2.dp
                )
            ) {
                Text(
                    text = stringResource(R.string.auth_login_button),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            when (val state = loginState) {
                is LoginState.Loading -> {
                    AppLogger.i(TAG, "[STATE] Loading")
                    CircularProgressIndicator(color = primaryBlue)
                }
                is LoginState.Success -> {
                    AppLogger.i(TAG, "[STATE] Success")
                    Toast.makeText(context, successToast, Toast.LENGTH_SHORT).show()
                    onLoginSuccess()
                    loginViewModel.resetState()
                }
                is LoginState.Error -> {
                    AppLogger.e(TAG, "[STATE] Error: ${state.message}")
                    Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                    loginViewModel.resetState()
                }
                else -> {}
            }
        }
    }
}

@Composable
fun RegisterForm(
    phoneNumber: String,
    onRegisterSuccess: () -> Unit,
    merchantRegisterViewModel: MerchantRegisterViewModel
) {
    val TAG = "RegisterForm"
    val merchantName by merchantRegisterViewModel.merchantName.collectAsStateWithLifecycle()
    val firstName by merchantRegisterViewModel.firstName.collectAsStateWithLifecycle()
    val lastName by merchantRegisterViewModel.lastName.collectAsStateWithLifecycle()
    val email by merchantRegisterViewModel.email.collectAsStateWithLifecycle()
    val gstNumber by merchantRegisterViewModel.gstNumber.collectAsStateWithLifecycle()
    val address1 by merchantRegisterViewModel.address1.collectAsStateWithLifecycle()
    val address2 by merchantRegisterViewModel.address2.collectAsStateWithLifecycle()
    val city by merchantRegisterViewModel.city.collectAsStateWithLifecycle()
    val state by merchantRegisterViewModel.state.collectAsStateWithLifecycle()
    val pincode by merchantRegisterViewModel.pincode.collectAsStateWithLifecycle()
    val emailError by merchantRegisterViewModel.emailError.collectAsStateWithLifecycle()
    val gstError by merchantRegisterViewModel.gstError.collectAsStateWithLifecycle()
    val registerState by merchantRegisterViewModel.registerState.collectAsStateWithLifecycle()
    val upiError by merchantRegisterViewModel.upiError.collectAsStateWithLifecycle()
    val upiId by merchantRegisterViewModel.upiId.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val successToast = context.getString(R.string.register_form_success_toast)

    LaunchedEffect(Unit) { AppLogger.screen(TAG, "RegisterForm", "Opened") }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "RegisterForm", "Closed") } }

    LaunchedEffect(phoneNumber) {
        AppLogger.i(TAG, "[STATE] Pre-fill phone: $phoneNumber")
        merchantRegisterViewModel.onPhoneChange(phoneNumber)
    }

    LaunchedEffect(registerState) {
        when (registerState) {
            is RegisterState.Success -> {
                AppLogger.i(TAG, "[STATE] Registration success")
                Toast.makeText(context, successToast, Toast.LENGTH_SHORT).show()
                onRegisterSuccess()
                merchantRegisterViewModel.resetRegisterState()
            }
            is RegisterState.Error -> {
                AppLogger.e(TAG, "[STATE] Registration error")
            }
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with icon
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(primaryBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = primaryBlue,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.register_form_title),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.register_form_subtitle),
                fontSize = 15.sp,
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(40.dp))

            SectionTitle(stringResource(R.string.register_form_business_info_title))
            SimpleTextField(
                value = merchantName,
                onValueChange = {
                    AppLogger.i(TAG, "[UI] Merchant name changed → $it")
                    merchantRegisterViewModel.onMerchantNameChange(it)
                },
                label = stringResource(R.string.register_form_merchant_name_label)
            )

            SimpleTextField(
                value = gstNumber,
                onValueChange = {
                    AppLogger.i(TAG, "[UI] GST number changed → $it")
                    merchantRegisterViewModel.onGstChange(it)
                },
                label = stringResource(R.string.register_form_gst_number_label),
                isError = gstError != null,
                errorMessage = gstError
            )

            SimpleTextField(
                value = upiId,
                onValueChange = {
                    AppLogger.i(TAG, "[UI] UpiId changed → $it")
                    merchantRegisterViewModel.onUpiChange(it)
                },
                label = "UPI ID",
                isError = upiError != null,
                errorMessage = upiError
            )

            Spacer(modifier = Modifier.height(24.dp))

            SectionTitle(stringResource(R.string.register_form_personal_info_title))

            SimpleTextField(
                value = firstName,
                onValueChange = {
                    AppLogger.i(TAG, "[UI] First name changed → $it")
                    merchantRegisterViewModel.onFirstNameChange(it)
                },
                label = stringResource(R.string.register_form_first_name_label)
            )

            SimpleTextField(
                value = lastName,
                onValueChange = {
                    AppLogger.i(TAG, "[UI] Last name changed → $it")
                    merchantRegisterViewModel.onLastNameChange(it)
                },
                label = stringResource(R.string.register_form_last_name_label)
            )

            SimpleTextField(
                value = email,
                onValueChange = {
                    AppLogger.i(TAG, "[UI] Email changed → $it")
                    merchantRegisterViewModel.onEmailChange(it)
                },
                label = stringResource(R.string.register_form_email_label),
                isError = emailError != null,
                errorMessage = emailError
            )

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = {},
                label = { Text(stringResource(R.string.register_form_phone_verified_label)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
                readOnly = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = primaryBlue,
                    disabledBorderColor = Color(0xFFE5E7EB),
                    disabledLabelColor = Color(0xFF6B7280),
                    disabledContainerColor = Color(0xFFF9FAFB)
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            SectionTitle(stringResource(R.string.register_form_address_title))

            SimpleTextField(
                value = address1,
                onValueChange = {
                    AppLogger.i(TAG, "[UI] Address line 1 changed → $it")
                    merchantRegisterViewModel.onAddress1Change(it)
                },
                label = stringResource(R.string.register_form_address1_label)
            )

            SimpleTextField(
                value = address2,
                onValueChange = {
                    AppLogger.i(TAG, "[UI] Address line 2 changed → $it")
                    merchantRegisterViewModel.onAddress2Change(it)
                },
                label = stringResource(R.string.register_form_address2_label)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SimpleTextField(
                    value = city,
                    onValueChange = {
                        AppLogger.i(TAG, "[UI] City changed → $it")
                        merchantRegisterViewModel.onCityChange(it)
                    },
                    label = stringResource(R.string.register_form_city_label),
                    modifier = Modifier.weight(1f)
                )

                SimpleTextField(
                    value = state,
                    onValueChange = {
                        AppLogger.i(TAG, "[UI] State changed → $it")
                        merchantRegisterViewModel.onStateChange(it)
                    },
                    label = stringResource(R.string.register_form_state_label),
                    modifier = Modifier.weight(1f)
                )
            }

            SimpleTextField(
                value = pincode,
                onValueChange = {
                    AppLogger.i(TAG, "[UI] Pincode changed → $it")
                    merchantRegisterViewModel.onPincodeChange(it)
                },
                label = stringResource(R.string.register_form_pincode_label),
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = { merchantRegisterViewModel.submitRegistration() },
                enabled = registerState !is RegisterState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlue,
                    contentColor = Color.White,
                    disabledContainerColor = primaryBlue.copy(alpha = 0.4f)
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 2.dp
                )
            ) {
                if (registerState is RegisterState.Loading)
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                else
                    Text(
                        text = stringResource(R.string.register_form_button_text),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(primaryBlue)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937)
        )
    }
}

@Composable
fun SimpleTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        isError = isError,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color(0xFF1F2937),
            unfocusedTextColor = Color(0xFF1F2937),
            focusedBorderColor = primaryBlue,
            unfocusedBorderColor = Color(0xFFE5E7EB),
            errorBorderColor = Color(0xFFEF4444),
            focusedLabelColor = primaryBlue,
            unfocusedLabelColor = Color(0xFF6B7280),
            errorLabelColor = Color(0xFFEF4444),
            cursorColor = primaryBlue
        ),
        supportingText = {
            if (isError && errorMessage != null) {
                Text(errorMessage, color = Color(0xFFEF4444), fontSize = 12.sp)
            }
        }
    )
    Spacer(modifier = Modifier.height(16.dp))
}