package com.example.byosync_merchant.user.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.byosync_merchant.user.viewmodels.PhoneViewModel
import com.example.byosyncuser.navigation.Screen_User
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(navController: NavController, phoneViewModel: PhoneViewModel) {
    var mobileNumber by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    val scaleAnim = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    // 👇 New state: Whether user selected Login or Register
    var showAuthOptions by remember { mutableStateOf(true) }
    var isRegisterFlow by remember { mutableStateOf(false) }

    val isLoading by phoneViewModel.isLoading.collectAsState()
    val otpSent by phoneViewModel.otpSent.collectAsState()
    val otpVerified by phoneViewModel.otpVerified.collectAsState()
    val errorMessage by phoneViewModel.errorMessage.collectAsState()
    val serverMessage by phoneViewModel.serverMessage.collectAsState()

    // Navigate to Register screen when OTP verified
    LaunchedEffect(otpVerified) {
        if (otpVerified && isRegisterFlow) {
            val fullNumber = "+91$mobileNumber"
            navController.navigate(Screen_User.Registration.createRoute(fullNumber)) {
                popUpTo(Screen_User.Auth.route) { inclusive = true }
                launchSingleTop = true
            }
            phoneViewModel.resetOtpState() // prevent re-trigger
        }
    }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Text(
            text = "Welcome to ByoSync",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(20.dp))

        // ✅ Login/Register selection
        if (showAuthOptions) {
            Text(
                text = "Select an option to continue",
                color = Color.Gray,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = {
                    showAuthOptions = false
                    isRegisterFlow = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7D6AFD)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Register", color = Color.White, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = {
                    showAuthOptions = false
                    isRegisterFlow = false
                    navController.navigate("login") // Future: add LoginScreen
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF7D6AFD))
            ) {
                Text("Login", fontWeight = FontWeight.SemiBold)
            }
        }

        AnimatedVisibility(
            visible = !showAuthOptions && isRegisterFlow,
            enter = fadeIn(tween(400)),
            exit = fadeOut(tween(400))
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    "Verify your phone number",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Enter your number to receive an OTP",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(24.dp))

                MobileNumberField(
                    value = mobileNumber,
                    onValueChange = { if (it.length <= 10) mobileNumber = it }
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (!otpSent) {
                    Button(
                        onClick = { phoneViewModel.sendOtp(mobileNumber) },
                        enabled = mobileNumber.length == 10 && !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isLoading) "Sending..." else "Send OTP")
                    }
                }

                AnimatedVisibility(
                    visible = otpSent,
                    enter = fadeIn(tween(400)),
                    exit = fadeOut(tween(400))
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(24.dp))
                        Text("Enter OTP", fontSize = 14.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))

                        OtpInputSection(
                            otpCode = otpCode,
                            onOtpChange = { if (it.length <= 6) otpCode = it },
                            onSubmit = {
                                scope.launch {
                                    scaleAnim.animateTo(0.9f, tween(100))
                                    scaleAnim.animateTo(1f, tween(100))
                                }
                                if (otpCode.length == 6) {
                                    phoneViewModel.verifyOtp(mobileNumber, otpCode)
                                }
                            },
                            scaleAnim = scaleAnim.value
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        TextButton(onClick = { phoneViewModel.sendOtp(mobileNumber) }) {
                            Text(
                                "Resend Code",
                                color = Color(0xFF7D6AFD),
                                textDecoration = TextDecoration.Underline
                            )
                        }
                    }
                }

                // Feedback messages
                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = Color.Red,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else if (serverMessage != null) {
                    Text(
                        text = serverMessage ?: "",
                        color = Color(0xFF4CAF50),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun MobileNumberField(
    value: String,
    onValueChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .background(Color(0xFFF7F7F7), RoundedCornerShape(8.dp))
                .clickable { }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("+91", color = Color.Black, fontWeight = FontWeight.Medium, fontSize = 16.sp)
            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
        }

        Spacer(modifier = Modifier.width(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text("Enter mobile number") },
            modifier = Modifier
                .weight(1f)
                .height(56.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF7D6AFD),
                unfocusedBorderColor = Color.LightGray
            ),
            singleLine = true
        )
    }
}

@Composable
private fun OtpInputSection(
    otpCode: String,
    onOtpChange: (String) -> Unit,
    onSubmit: () -> Unit,
    scaleAnim: Float
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.weight(1f).height(56.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                repeat(6) { i ->
                    OtpDigitBox(if (i < otpCode.length) otpCode[i].toString() else "—")
                }
            }

            BasicTextField(
                value = otpCode,
                onValueChange = onOtpChange,
                modifier = Modifier.fillMaxSize().background(Color.Transparent),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                decorationBox = {}
            )
        }

        FloatingActionButton(
            onClick = onSubmit,
            modifier = Modifier.size(56.dp).scale(scaleAnim),
            containerColor = Color(0xFF7D6AFD)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
        }
    }
}

@Composable
private fun OtpDigitBox(digit: String) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(
                if (digit == "—") Color.Transparent else Color(0xFFF5F5F5),
                RoundedCornerShape(8.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            fontSize = 28.sp,
            fontWeight = if (digit == "—") FontWeight.Light else FontWeight.SemiBold,
            color = if (digit == "—") Color.LightGray else Color.Black
        )
    }
}


