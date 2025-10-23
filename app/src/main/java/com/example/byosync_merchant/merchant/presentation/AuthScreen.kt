package com.example.byosync_merchant.merchant.presentation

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
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.byosync_merchant.merchant.ViewModels.LoginState
import com.example.byosync_merchant.merchant.ViewModels.LoginViewModel
import com.example.byosync_merchant.merchant.ViewModels.MerchantRegisterViewModel
import com.example.byosync_merchant.merchant.ViewModels.PhoneOtpViewModel
import com.example.byosync_merchant.merchant.ViewModels.RegisterState
import com.example.byosync_merchant.merchant.utility.AuthChoiceSection
import com.example.byosync_merchant.merchant.utility.CameraXPreview
import com.example.byosync_merchant.merchant.utility.LoginSection
import com.example.byosync_merchant.merchant.utility.RegisterFlow
import com.example.byosync_merchant.R


@Composable
fun AuthScreen(
    phoneOtpViewModel: PhoneOtpViewModel,
    merchantRegisterViewModel: MerchantRegisterViewModel,
    loginViewModel: LoginViewModel,
    onRegisterSuccess: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    var showLogin by remember { mutableStateOf(false) }
    var showRegister by remember { mutableStateOf(false) }

    val primaryBlue = Color(0xFF4B548D)
    val lightBlue = Color(0xFF7B82B8)
    val deepIndigo = Color(0xFF3D4470)
    val accentBlue = Color(0xFF5B6BC4)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryBlue.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    radius = size.width * 0.7f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.3f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color.White)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(14.dp),
                        spotColor = primaryBlue.copy(alpha = 0.05f)
                    )
                    .padding(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedVisibility(
                        visible = !showLogin && !showRegister,
                        enter = fadeIn(animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)) +
                                scaleIn(initialScale = 0.9f, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)),
                        exit = fadeOut(animationSpec = tween(200)) +
                                scaleOut(targetScale = 0.95f, animationSpec = tween(200))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 32.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.auth_welcome_to),
                                color = Color(0xFF6B7280),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    letterSpacing = 1.5.sp,
                                    fontWeight = FontWeight.Normal
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.auth_app_name),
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
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(primaryBlue)
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = !showLogin && !showRegister,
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
                            onLoginClick = { showLogin = true },
                            onRegisterClick = { showRegister = true }
                        )
                    }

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
                            onBack = { showLogin = false },
                            onLoginSuccess = onLoginSuccess,
                            loginViewModel = loginViewModel
                        )
                    }

                    AnimatedVisibility(
                        visible = showRegister,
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
                        RegisterFlow(
                            onBack = { showRegister = false },
                            onRegisterSuccess = onRegisterSuccess,
                            phoneOtpViewModel = phoneOtpViewModel,
                            merchantRegisterViewModel = merchantRegisterViewModel
                        )
                    }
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
    var userName by remember { mutableStateOf("") }
    val context = LocalContext.current
    val loginState by loginViewModel.loginState.collectAsState()

    val primaryBlue = Color(0xFF4B548D)
    val emptyNameToast = context.getString(R.string.camera_login_empty_name_toast)
    val successToast = context.getString(R.string.camera_login_success_toast)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.Start)
            ) {
                Text(
                    text = stringResource(R.string.camera_login_back_button),
                    color = primaryBlue,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.camera_login_title),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = primaryBlue
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.camera_login_subtitle),
                color = Color(0xFF6B7280),
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            Box(
                modifier = Modifier
                    .size(280.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        width = 3.dp,
                        color = primaryBlue.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                CameraXPreview(
                    lifecycleOwner = LocalLifecycleOwner.current,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = userName,
                onValueChange = { userName = it },
                label = { Text(stringResource(R.string.camera_login_enter_name_label)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFF1F2937),
                    unfocusedTextColor = Color(0xFF1F2937),
                    focusedBorderColor = primaryBlue,
                    unfocusedBorderColor = Color(0xFFE5E7EB),
                    focusedLabelColor = primaryBlue,
                    unfocusedLabelColor = Color(0xFF6B7280)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (userName.isNotBlank()) {
                        loginViewModel.loginUser(userName)
                    } else {
                        Toast.makeText(context, emptyNameToast, Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlue,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
            ) {
                Text(
                    text = stringResource(R.string.auth_login_button),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            when (val state = loginState) {
                is LoginState.Loading -> CircularProgressIndicator(color = primaryBlue)
                is LoginState.Success -> {
                    Toast.makeText(context, successToast, Toast.LENGTH_SHORT).show()
                    onLoginSuccess()
                    loginViewModel.resetState()
                }
                is LoginState.Error -> {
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

    val context = LocalContext.current
    val successToast = context.getString(R.string.register_form_success_toast)
    val primaryBlue = Color(0xFF4B548D)

    LaunchedEffect(phoneNumber) {
        merchantRegisterViewModel.onPhoneChange(phoneNumber)
    }

    LaunchedEffect(registerState) {
        if (registerState is RegisterState.Success) {
            Toast.makeText(context, successToast, Toast.LENGTH_SHORT).show()
            onRegisterSuccess()
            merchantRegisterViewModel.resetRegisterState()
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
            Text(
                text = stringResource(R.string.register_form_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = primaryBlue
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.register_form_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF6B7280)
            )
            Spacer(modifier = Modifier.height(32.dp))

            SectionTitle(stringResource(R.string.register_form_business_info_title))
            SimpleTextField(
                value = merchantName,
                onValueChange = merchantRegisterViewModel::onMerchantNameChange,
                label = stringResource(R.string.register_form_merchant_name_label)
            )
            SimpleTextField(
                value = gstNumber,
                onValueChange = merchantRegisterViewModel::onGstChange,
                label = stringResource(R.string.register_form_gst_number_label),
                isError = gstError != null,
                errorMessage = gstError
            )

            Spacer(modifier = Modifier.height(24.dp))

            SectionTitle(stringResource(R.string.register_form_personal_info_title))
            SimpleTextField(
                value = firstName,
                onValueChange = merchantRegisterViewModel::onFirstNameChange,
                label = stringResource(R.string.register_form_first_name_label)
            )
            SimpleTextField(
                value = lastName,
                onValueChange = merchantRegisterViewModel::onLastNameChange,
                label = stringResource(R.string.register_form_last_name_label)
            )
            SimpleTextField(
                value = email,
                onValueChange = merchantRegisterViewModel::onEmailChange,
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
                shape = RoundedCornerShape(12.dp),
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
                onValueChange = merchantRegisterViewModel::onAddress1Change,
                label = stringResource(R.string.register_form_address1_label)
            )
            SimpleTextField(
                value = address2,
                onValueChange = merchantRegisterViewModel::onAddress2Change,
                label = stringResource(R.string.register_form_address2_label)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SimpleTextField(
                    value = city,
                    onValueChange = merchantRegisterViewModel::onCityChange,
                    label = stringResource(R.string.register_form_city_label),
                    modifier = Modifier.weight(1f)
                )
                SimpleTextField(
                    value = state,
                    onValueChange = merchantRegisterViewModel::onStateChange,
                    label = stringResource(R.string.register_form_state_label),
                    modifier = Modifier.weight(1f)
                )
            }

            SimpleTextField(
                value = pincode,
                onValueChange = merchantRegisterViewModel::onPincodeChange,
                label = stringResource(R.string.register_form_pincode_label),
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { merchantRegisterViewModel.submitRegistration() },
                enabled = registerState !is RegisterState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlue,
                    contentColor = Color.White,
                    disabledContainerColor = primaryBlue.copy(alpha = 0.5f)
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
            ) {
                if (registerState is RegisterState.Loading)
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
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



// Components

@Composable
fun SectionTitle(title: String) {
    val primaryBlue = Color(0xFF4B548D)

    Text(
        text = title,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = primaryBlue,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    )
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
    val primaryBlue = Color(0xFF4B548D)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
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
    Spacer(modifier = Modifier.height(12.dp))
}

