package com.example.byosync_merchant.presentation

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.ContentScale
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
import com.example.byosync_merchant.ViewModels.RegisterState
import com.example.byosync_merchant.navigation.Screen
import com.example.byosync_merchant.utility.CameraXPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.time.delay


@Composable
fun AuthScreen(
    phoneOtpViewModel: PhoneOtpViewModel,
    merchantViewModel: MerchantViewModel,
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
                            onLoginSuccess = onLoginSuccess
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
    // It is now fully decoupled from navigation!
    onBack: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    var userName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize(),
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
                // TODO: Send name + face data to backend
                onLoginSuccess()
            },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5B6BC4))
        ) {
            Text("Login", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun RegisterForm(
    // This signature is now correct: fully decoupled.
    onRegisterSuccess: () -> Unit,
    merchantViewModel: MerchantViewModel
) {
    // --- STEP 1: COLLECT ALL STATE FROM THE VIEWMODEL ---
    // The UI no longer holds any state. It just observes.
    val merchantName by merchantViewModel.merchantName.collectAsStateWithLifecycle()
    val firstName by merchantViewModel.firstName.collectAsStateWithLifecycle()
    val lastName by merchantViewModel.lastName.collectAsStateWithLifecycle()
    val email by merchantViewModel.email.collectAsStateWithLifecycle()
    val phoneNumber by merchantViewModel.phoneNumber.collectAsStateWithLifecycle()
    val gstNumber by merchantViewModel.gstNumber.collectAsStateWithLifecycle()
    val address1 by merchantViewModel.address1.collectAsStateWithLifecycle()
    val address2 by merchantViewModel.address2.collectAsStateWithLifecycle()
    val city by merchantViewModel.city.collectAsStateWithLifecycle()
    val state by merchantViewModel.state.collectAsStateWithLifecycle()
    val pincode by merchantViewModel.pincode.collectAsStateWithLifecycle()

    // Collect validation errors
    val emailError by merchantViewModel.emailError.collectAsStateWithLifecycle()
    val phoneError by merchantViewModel.phoneError.collectAsStateWithLifecycle()
    val gstError by merchantViewModel.gstError.collectAsStateWithLifecycle()

    // Collect the overall registration state (Idle, Loading, Success, Error)
    val registerState by merchantViewModel.registerState.collectAsStateWithLifecycle()

    // --- STEP 2: HANDLE SIDE EFFECTS (like navigation) ---
    // This block runs when `registerState` changes.
    LaunchedEffect(registerState) {
        if (registerState is RegisterState.Success) {
            delay(2000) // Wait for 2 seconds to show the success message
            onRegisterSuccess() // Event flows up! This triggers navigation.
            merchantViewModel.resetRegisterState() // Reset for next time
        }
    }

    // --- STEP 3: BUILD THE UI ---
    // The UI is now "dumb." It displays the state and calls ViewModel functions on user interaction.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        // Success Message Display
        if (registerState is RegisterState.Success) {
            val successMessage = (registerState as RegisterState.Success).message
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("✓", fontSize = 24.sp, color = Color(0xFF2E7D32), modifier = Modifier.padding(end = 12.dp))
                    Text(successMessage, color = Color(0xFF2E7D32), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Error Message Display
        if (registerState is RegisterState.Error) {
            val errorMessage = (registerState as RegisterState.Error).message
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("✕", fontSize = 24.sp, color = Color(0xFFD32F2F), modifier = Modifier.padding(end = 12.dp))
                    Text(errorMessage, color = Color(0xFFD32F2F), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Create Merchant Account", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4A5568))
                Text("Fill in your details to register", fontSize = 14.sp, color = Color(0xFF64748B))
                Spacer(modifier = Modifier.height(24.dp))

                // --- Business Details Section ---
                Text("Business Information", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF5B6BC4))
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = merchantName,
                    onValueChange = merchantViewModel::onMerchantNameChange, // Call ViewModel
                    label = { Text("Merchant Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = gstNumber,
                    onValueChange = merchantViewModel::onGstChange, // Call ViewModel
                    label = { Text("GST Number *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = gstError != null,
                    supportingText = { gstError?.let { Text(it, color = MaterialTheme.colorScheme.error) } }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // --- Personal Details Section ---
                Text("Personal Information", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF5B6BC4))
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = firstName,
                    onValueChange = merchantViewModel::onFirstNameChange, // Call ViewModel
                    label = { Text("First Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = lastName,
                    onValueChange = merchantViewModel::onLastNameChange, // Call ViewModel
                    label = { Text("Last Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = merchantViewModel::onEmailChange, // Call ViewModel
                    label = { Text("Email *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = emailError != null,
                    supportingText = { emailError?.let { Text(it, color = MaterialTheme.colorScheme.error) } }
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = merchantViewModel::onPhoneChange, // Call ViewModel
                    label = { Text("Phone Number *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = phoneError != null,
                    supportingText = { phoneError?.let { Text(it, color = MaterialTheme.colorScheme.error) } }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // --- Address Section ---
                Text("Address Details", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF5B6BC4))
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = address1,
                    onValueChange = merchantViewModel::onAddress1Change, // Call ViewModel
                    label = { Text("Address Line 1 *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = address2,
                    onValueChange = merchantViewModel::onAddress2Change, // Call ViewModel
                    label = { Text("Address Line 2") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = merchantViewModel::onCityChange, // Call ViewModel
                        label = { Text("City *") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = state,
                        onValueChange = merchantViewModel::onStateChange, // Call ViewModel
                        label = { Text("State *") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = pincode,
                    onValueChange = merchantViewModel::onPincodeChange, // Call ViewModel
                    label = { Text("Pincode *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { merchantViewModel.submitRegistration() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5B6BC4)),
                    shape = RoundedCornerShape(12.dp),
                    enabled = registerState !is RegisterState.Loading
                ) {
                    if (registerState is RegisterState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    } else {
                        Text("Register Merchant", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

            }
        }
    }
}