package com.example.byosync_merchant.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    // It now receives ViewModels and an action lambda. No NavController!
    phoneOtpViewModel: PhoneOtpViewModel,
    merchantViewModel: MerchantViewModel,
    onRegisterSuccess: () -> Unit,
    onLoginSuccess: () -> Unit
){

    var showLogin by remember { mutableStateOf(false) }
    var showRegister by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1A237E), Color(0xFF283593), Color(0xFF3949AB))
                )
            )
    ) {
        // Background logo (faint, stamped look)
        Image(
            painter = painterResource(id = R.drawable.byosync_logo),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize(0.8f)
                .alpha(0.08f)
                .blur(16.dp), // Adds soft blur behind the logo
            contentScale = ContentScale.Fit
        )

        // Glass effect overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.08f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(visible = !showLogin && !showRegister) {
                AuthChoiceSection(
                    onLoginClick = { showLogin = true },
                    onRegisterClick = { showRegister = true }
                )
            }

            AnimatedVisibility(visible = showLogin) {
                LoginSection(
                    onBack = { showLogin = false },
                    onLoginSuccess = onLoginSuccess
                )
            }

            AnimatedVisibility(visible = showRegister) {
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