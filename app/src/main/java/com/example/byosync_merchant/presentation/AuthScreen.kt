package com.example.byosync_merchant.presentation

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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.byosync_merchant.ViewModels.MerchantViewModel
import com.example.byosync_merchant.ViewModels.PhoneOtpViewModel
import com.example.byosync_merchant.utility.AuthChoiceSection
import com.example.byosync_merchant.utility.LoginSection
import com.example.byosync_merchant.utility.RegisterFlow
import com.example.byosync_merchant.R
import com.example.byosync_merchant.ViewModels.LoginState
import com.example.byosync_merchant.ViewModels.LoginViewModel
import com.example.byosync_merchant.ViewModels.RegisterState
import com.example.byosync_merchant.navigation.Screen
import com.example.byosync_merchant.utility.CameraXPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.time.delay


@Composable
fun AuthScreen(
    phoneOtpViewModel: PhoneOtpViewModel,
    merchantViewModel: MerchantViewModel,
    loginViewModel: LoginViewModel,
    onRegisterSuccess: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    var showLogin by remember { mutableStateOf(false) }
    var showRegister by remember { mutableStateOf(false) }

    // Rich vibrant colors
    val deepPurple = Color(0xFF7C3AED)
    val vibrantPink = Color(0xFFEC4899)
    val electricBlue = Color(0xFF3B82F6)
    val richCyan = Color(0xFF06B6D4)
    val deepIndigo = Color(0xFF4F46E5)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E1B4B),
                        Color(0xFF312E81)
                    )
                )
            )
    ) {
        // Ambient glow effects
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        deepPurple.copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    radius = size.width * 0.5f
                ),
                center = Offset(size.width * 0.3f, size.height * 0.25f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        vibrantPink.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    radius = size.width * 0.6f
                ),
                center = Offset(size.width * 0.75f, size.height * 0.65f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        richCyan.copy(alpha = 0.1f),
                        Color.Transparent
                    ),
                    radius = size.width * 0.45f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.85f)
            )
        }

        // Main content container
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Content card with seamless design
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.03f)
                            )
                        )
                    )
                    .padding(32.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Title section
                    AnimatedVisibility(
                        visible = !showLogin && !showRegister,
                        enter = fadeIn(animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)) +
                                scaleIn(initialScale = 0.9f, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)),
                        exit = fadeOut(animationSpec = tween(200)) +
                                scaleOut(targetScale = 0.95f, animationSpec = tween(200))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 40.dp)
                        ) {
                            Text(
                                text = "Welcome to",
                                color = Color.White.copy(alpha = 0.6f),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    letterSpacing = 2.sp,
                                    fontWeight = FontWeight.Light
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "ByoSync",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.White,
                                            deepPurple,
                                            vibrantPink
                                        )
                                    )
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .width(80.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(deepPurple, vibrantPink, richCyan)
                                        )
                                    )
                            )
                        }
                    }

                    // Auth choice buttons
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

                    // Login section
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

                    // Register section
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
                            merchantViewModel = merchantViewModel
                        )
                    }
                }
            }
        }

        // Bottom accent - subtle and clean
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                deepPurple.copy(alpha = 0.6f),
                                vibrantPink.copy(alpha = 0.6f),
                                richCyan.copy(alpha = 0.6f),
                                Color.Transparent
                            )
                        )
                    )
            )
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Text("← Back", color = Color.White)
        }

        Text("Face Scan Login", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Align your face with the frame", color = Color.White.copy(alpha = 0.8f))

        Spacer(modifier = Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .size(250.dp)
                .clip(RoundedCornerShape(20.dp))
        ) {
            CameraXPreview(
                lifecycleOwner = LocalLifecycleOwner.current,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = userName,
            onValueChange = { userName = it },
            label = { Text("Enter Name") },
            modifier = Modifier.fillMaxWidth(0.9f),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.White,
                unfocusedBorderColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (userName.isNotBlank()) {
                    loginViewModel.loginUser(userName)
                } else {
                    Toast.makeText(context, "Please enter your name", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5B6BC4))
        ) {
            Text("Login", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        when (val state = loginState) {
            is LoginState.Loading -> CircularProgressIndicator(color = Color.White)
            is LoginState.Success -> {
                Toast.makeText(context, "Login Successful", Toast.LENGTH_SHORT).show()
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


@Composable
fun RegisterForm(
    phoneNumber: String,
    onRegisterSuccess: () -> Unit,
    merchantViewModel: MerchantViewModel
) {
    // --- Collect State ---
    val merchantName by merchantViewModel.merchantName.collectAsStateWithLifecycle()
    val firstName by merchantViewModel.firstName.collectAsStateWithLifecycle()
    val lastName by merchantViewModel.lastName.collectAsStateWithLifecycle()
    val email by merchantViewModel.email.collectAsStateWithLifecycle()
    val gstNumber by merchantViewModel.gstNumber.collectAsStateWithLifecycle()
    val address1 by merchantViewModel.address1.collectAsStateWithLifecycle()
    val address2 by merchantViewModel.address2.collectAsStateWithLifecycle()
    val city by merchantViewModel.city.collectAsStateWithLifecycle()
    val state by merchantViewModel.state.collectAsStateWithLifecycle()
    val pincode by merchantViewModel.pincode.collectAsStateWithLifecycle()
    val emailError by merchantViewModel.emailError.collectAsStateWithLifecycle()
    val gstError by merchantViewModel.gstError.collectAsStateWithLifecycle()
    val registerState by merchantViewModel.registerState.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // --- Sync verified phone number ---
    LaunchedEffect(phoneNumber) {
        merchantViewModel.onPhoneChange(phoneNumber)
    }

    // --- Navigate on success ---
    LaunchedEffect(registerState) {
        if (registerState is RegisterState.Success) {
            Toast.makeText(context, "Merchant registered successfully!", Toast.LENGTH_SHORT).show()
            onRegisterSuccess()
            merchantViewModel.resetRegisterState()
        }
    }

    // --- Colors ---
    val accent = Brush.horizontalGradient(listOf(Color(0xFF6366F1), Color(0xFF3B82F6)))

    // --- UI ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Merchant Registration",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Fill in your business and personal details to get started.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(24.dp))

        // --- Business Info ---
        SectionTitle("Business Information")
        SimpleTextField(
            value = merchantName,
            onValueChange = merchantViewModel::onMerchantNameChange,
            label = "Merchant Name *"
        )
        SimpleTextField(
            value = gstNumber,
            onValueChange = merchantViewModel::onGstChange,
            label = "GST Number *",
            isError = gstError != null,
            errorMessage = gstError
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- Personal Info ---
        SectionTitle("Personal Information")
        SimpleTextField(value = firstName, onValueChange = merchantViewModel::onFirstNameChange, label = "First Name *")
        SimpleTextField(value = lastName, onValueChange = merchantViewModel::onLastNameChange, label = "Last Name *")
        SimpleTextField(
            value = email,
            onValueChange = merchantViewModel::onEmailChange,
            label = "Email *",
            isError = emailError != null,
            errorMessage = emailError
        )

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = {},
            label = { Text("Phone Number (verified)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            readOnly = true,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color(0xFF1E3A8A),
                disabledBorderColor = Color(0xFF1E3A8A),
                disabledLabelColor = Color(0xFF1E3A8A)
            )
        )
        Spacer(modifier = Modifier.height(8.dp))

        // --- Address ---
        SectionTitle("Business Address")
        SimpleTextField(value = address1, onValueChange = merchantViewModel::onAddress1Change, label = "Address Line 1 *")
        SimpleTextField(value = address2, onValueChange = merchantViewModel::onAddress2Change, label = "Address Line 2 (optional)")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SimpleTextField(value = city, onValueChange = merchantViewModel::onCityChange, label = "City *", modifier = Modifier.weight(1f))
            SimpleTextField(value = state, onValueChange = merchantViewModel::onStateChange, label = "State *", modifier = Modifier.weight(1f))
        }
        SimpleTextField(
            value = pincode,
            onValueChange = merchantViewModel::onPincodeChange,
            label = "Pincode *",
            keyboardType = KeyboardType.Number
        )

        Spacer(modifier = Modifier.height(28.dp))

        // --- Register Button ---
        Button(
            onClick = { merchantViewModel.submitRegistration() },
            enabled = registerState !is RegisterState.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues()
        ) {
            Box(
                modifier = Modifier
                    .background(accent)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (registerState is RegisterState.Loading)
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
                else
                    Text("Register", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// --- Components ---

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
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
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        isError = isError,
        supportingText = {
            if (isError && errorMessage != null) {
                Text(errorMessage, color = Color(0xFFD32F2F), fontSize = 12.sp)
            }
        }
    )
    Spacer(modifier = Modifier.height(12.dp))
}



