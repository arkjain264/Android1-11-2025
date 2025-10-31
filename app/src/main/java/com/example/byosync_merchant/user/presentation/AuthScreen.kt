package com.example.byosync_merchant.user.presentation

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.byosync_merchant.R
import com.example.byosync_merchant.common.ViewModel.PhoneOtpViewModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.ViewModel.LoginViewModel
import com.example.byosync_merchant.merchant.presentation.AuthChoiceSection
import com.example.byosync_merchant.merchant.presentation.LoginSection
import com.example.byosync_merchant.merchant.presentation.OtpScreen
import com.example.byosync_merchant.merchant.presentation.SimpleTextField
import com.example.byosync_merchant.user.viewmodels.RegisterState
import com.example.byosync_merchant.user.viewmodels.UserRegisterViewModel
import kotlin.math.exp

/**
 * USER AuthScreen (separate from Merchant AuthScreen)
 * Reuses Merchant sub-composables but uses UserRegisterViewModel in the register flow.
 */
@Composable
fun AuthScreen(
    navController: NavController,
    phoneOtpViewModel: PhoneOtpViewModel,
    userRegisterViewModel: UserRegisterViewModel,
    loginViewModel: LoginViewModel,
    onRegisterSuccess: () -> Unit, // not used here anymore
    onLoginSuccess: () -> Unit,
    onRegisterRequested: () -> Unit // 👈 new param (like merchant)
) {
    val TAG = "AuthScreen_User"
    var showLogin by remember { mutableStateOf(false) }
    val primaryBlue = Color(0xFF4B548D)

    LaunchedEffect(Unit) { AppLogger.screen(TAG, "AuthScreen_User", "Opened") }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "AuthScreen_User", "Closed") } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 5.dp)
            .statusBarsPadding()
    ) {
        // Back arrow on top left
        IconButton(
            onClick = {
                if (showLogin) {
                    // 👈 inside login flow → go back to AuthChoiceSection
                    AppLogger.i(TAG, "[UI] AuthScreen back clicked while in login → show choice section")
                    showLogin = false
                } else {
                    // 👈 on main choice screen → go back to RoleSelection
                    AppLogger.i(TAG, "[UI] AuthScreen back clicked → popBackStack()")
                    navController.popBackStack()
                }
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
                .padding(top = 80.dp), // Reduced from 60dp to bring content down a bit
            verticalArrangement = Arrangement.Top, // Changed from Center to Top
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(14.dp))
                    .padding(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header (unchanged)
                    AnimatedVisibility(
                        visible = !showLogin,
                        enter = fadeIn(animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)) +
                                scaleIn(initialScale = 0.9f, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 32.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.user_auth_welcome_to),
                                color = Color(0xFF6B7280),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    letterSpacing = 1.5.sp,
                                    fontWeight = FontWeight.Normal
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(id = R.string.user_auth_app_name),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = primaryBlue
                                )
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .width(60.dp)
                                    .height(3.dp)
                                    .background(primaryBlue, RoundedCornerShape(2.dp))
                            )
                        }
                    }

                    // Choice buttons
                    AnimatedVisibility(visible = !showLogin) {
                        AuthChoiceSection(
                            onLoginClick = {
                                AppLogger.i(TAG, "[UI] Button clicked: Login")
                                showLogin = true
                            },
                            onRegisterClick = {
                                AppLogger.i(TAG, "[UI] Button clicked: Register → Navigate to ConsentScreen")
                                onRegisterRequested() // 👈 hand off control to NavGraph
                            }
                        )
                    }

                    // Login Section
                    AnimatedVisibility(visible = showLogin) {
                        LoginSection(
                            onBack = {
                                AppLogger.i(TAG, "[UI] Back clicked in LoginSection")
                                showLogin = false
                            },
                            onLoginSuccess = {
                                AppLogger.i(TAG, "[NAV] Login success → Home")
                                onLoginSuccess()
                            },
                            loginViewModel = loginViewModel,
                            expectedRole = "USER"
                        )
                    }
                }
            }
        }
    }
}


/** USER RegisterFlow: OTP → UserRegisterForm */
@Composable
fun RegisterFlow_User(
    onBack: () -> Unit,
    onRegisterSuccess: () -> Unit,
    phoneOtpViewModel: PhoneOtpViewModel,
    userRegisterViewModel: UserRegisterViewModel
) {
    val TAG = "RegisterFlow_User"
    var step by remember { mutableStateOf("otp") }

    LaunchedEffect(Unit) { AppLogger.screen(TAG, "RegisterFlow_User", "Opened") }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "RegisterFlow_User", "Closed") } }

    val uiState by phoneOtpViewModel.uiState.collectAsStateWithLifecycle()
    val phoneNumber by phoneOtpViewModel.phoneNumber.collectAsStateWithLifecycle()
    val otp by phoneOtpViewModel.otp.collectAsStateWithLifecycle()
    val ctx = LocalContext.current

    // Move to form once OTP verified
    LaunchedEffect(Unit) {
        phoneOtpViewModel.navigationEvent.collect {
            AppLogger.i(TAG, "[NAV] OTP verified → UserRegisterForm")
            step = "form"
        }
    }

    uiState.error?.let { msg ->
        LaunchedEffect(msg) {
            Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
            phoneOtpViewModel.clearError()
        }
    }

    when (step) {
        "otp" -> {
            OtpScreen(
                phone = phoneNumber,
                onPhoneChange = phoneOtpViewModel::onPhoneNumberChanged,
                otp = otp,
                onOtpChange = phoneOtpViewModel::onOtpChanged,
                onRequestOtp = phoneOtpViewModel::requestOtp,
                onVerifyOtp = phoneOtpViewModel::verifyOtp,
                onBack = onBack,
                otpRequested = uiState.currentStage == 2,
                isLoading = uiState.isLoading
            )
        }
        "form" -> {
            UserRegisterForm(
                phoneNumber = phoneNumber,
                onRegisterSuccess = onRegisterSuccess,
                userRegisterViewModel = userRegisterViewModel
            )
        }
    }
}

/** USER Register Form — only 4 fields; phone is disabled (from OTP) */
@Composable
private fun UserRegisterForm(
    phoneNumber: String,
    onRegisterSuccess: () -> Unit,
    userRegisterViewModel: UserRegisterViewModel
) {
    val TAG = "UserRegisterForm"
    val registerState by userRegisterViewModel.registerState.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val primaryBlue = Color(0xFF4B548D)

    // observe fields & validation
    val email by userRegisterViewModel.email.collectAsState()
    val upiId by userRegisterViewModel.upiId.collectAsState()
    val emailError by userRegisterViewModel.emailError.collectAsState()
    val upiError by userRegisterViewModel.upiError.collectAsState()

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { AppLogger.screen(TAG, "UserRegisterForm", "Opened") }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "UserRegisterForm", "Closed") } }

    // handle success & error states
    LaunchedEffect(registerState) {
        when (registerState) {
            is RegisterState.Success -> {
                Toast.makeText(ctx, "User Registered Successfully!", Toast.LENGTH_SHORT).show()
                onRegisterSuccess()
                userRegisterViewModel.resetState()
            }
            is RegisterState.Error -> {
                Toast.makeText(ctx, (registerState as RegisterState.Error).message, Toast.LENGTH_SHORT).show()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.user_register_form_title),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = primaryBlue
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.user_register_form_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF6B7280)
        )
        Spacer(modifier = Modifier.height(24.dp))

        // --- First name
        SimpleTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = stringResource(R.string.user_register_form_first_name_label)
        )

        // --- Last name
        SimpleTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = stringResource(R.string.user_register_form_last_name_label)
        )

        // --- Email (validated)
        SimpleTextField(
            value = email,
            onValueChange = { userRegisterViewModel.onEmailChange(it) },
            label = stringResource(R.string.user_register_form_email_label),
            keyboardType = KeyboardType.Email,
            isError = emailError != null,
            errorMessage = emailError
        )

        // --- UPI ID (validated)
        SimpleTextField(
            value = upiId,
            onValueChange = { userRegisterViewModel.onUpiChange(it) },
            label = stringResource(R.string.user_register_form_upi_label),
            keyboardType = KeyboardType.Email,
            isError = upiError != null,
            errorMessage = upiError
        )

        // --- Phone (disabled)
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = {},
            label = { Text(stringResource(R.string.user_register_form_phone_label)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            readOnly = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = primaryBlue,
                disabledBorderColor = Color(0xFFE5E7EB),
                disabledLabelColor = Color(0xFF6B7280),
                disabledContainerColor = Color(0xFFF9FAFB)
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        // --- Submit button
        Button(
            onClick = {
                AppLogger.i(TAG, "[UI] Submit registration clicked")
                userRegisterViewModel.registerUser(
                    firstName = firstName.trim(),
                    lastName = lastName.trim(),
                    email = email.trim(),
                    phoneNumber = phoneNumber,
                    upiId = upiId.trim()
                )
            },
            enabled = registerState !is RegisterState.Loading &&
                    firstName.isNotBlank() &&
                    lastName.isNotBlank() &&
                    email.isNotBlank() &&
                    upiId.isNotBlank() &&
                    emailError == null &&
                    upiError == null,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryBlue,
                contentColor = Color.White,
                disabledContainerColor = primaryBlue.copy(alpha = 0.5f)
            )
        ) {
            if (registerState is RegisterState.Loading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = stringResource(R.string.user_register_form_button_text),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}