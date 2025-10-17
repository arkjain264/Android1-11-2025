package com.example.byosync_merchant.utility

import android.Manifest
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.byosync_merchant.ViewModels.LoginViewModel
import com.example.byosync_merchant.ViewModels.MerchantViewModel
import com.example.byosync_merchant.ViewModels.PhoneOtpViewModel
import com.example.byosync_merchant.presentation.CameraLoginScreen
import com.example.byosync_merchant.presentation.RegisterForm
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState


@Composable
fun AnimatedCheckmark(
    isPlayed: Boolean,
    size: Int = 100,
    strokeWidth: Float = 10f,
    color: Color = Color(0xFF34D399)
) {
    val animationProgress by animateFloatAsState(
        targetValue = if (isPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "CheckmarkAnimation"
    )

    Canvas(
        modifier = Modifier.size(size.dp)
    ) {
        val center = Offset(this.size.width / 2, this.size.height / 2)
        val radius = this.size.width / 2

        // Draw the circle
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360 * animationProgress,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Draw the checkmark
        if (animationProgress > 0.5f) {
            val checkmarkProgress = (animationProgress - 0.5f) * 2
            val start = Offset(center.x - radius / 2, center.y)
            val mid = Offset(center.x - radius / 6, center.y + radius / 2)
            val end = Offset(center.x + radius / 2, center.y - radius / 3)

            if (checkmarkProgress <= 0.5f) {
                val currentEnd = Offset(
                    x = start.x + (mid.x - start.x) * (checkmarkProgress * 2),
                    y = start.y + (mid.y - start.y) * (checkmarkProgress * 2)
                )
                drawLine(
                    color = color,
                    start = start,
                    end = currentEnd,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            } else {
                val secondPartProgress = (checkmarkProgress - 0.5f) * 2
                drawLine(
                    color = color,
                    start = start,
                    end = mid,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                val currentEnd = Offset(
                    x = mid.x + (end.x - mid.x) * secondPartProgress,
                    y = mid.y + (end.y - mid.y) * secondPartProgress
                )
                drawLine(
                    color = color,
                    start = mid,
                    end = currentEnd,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun FilterChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .height(40.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}
data class ChartData(
    val label: String,
    val value: Float,
    val currency: String
)

@Composable
fun LineChart(
    data: List<ChartData>
) {
    val transitionProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        transitionProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column {
        val totalAmount = data.sumOf { it.value.toDouble() }.toFloat()
        Text(
            text = "₹${"%.2f".format(totalAmount)}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Total earnings",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val path = Path()
            val fillPath = Path()
            val strokeWidth = 6f
            val pointRadius = 8f
            val maxValue = data.maxOfOrNull { it.value } ?: 0f

            data.forEachIndexed { index, chartData ->
                val x = size.width * (index.toFloat() / (data.size - 1))
                val y = size.height - (size.height * (chartData.value / maxValue) * transitionProgress.value)

                if (index == 0) {
                    path.moveTo(x, y)
                    fillPath.moveTo(x, size.height)
                    fillPath.lineTo(x, y)
                } else {
                    val prevX = size.width * ((index - 1).toFloat() / (data.size - 1))
                    val prevY = size.height - (size.height * (data[index - 1].value / maxValue) * transitionProgress.value)
                    val controlPoint1 = Offset(prevX + (x - prevX) / 2, prevY)
                    val controlPoint2 = Offset(prevX + (x - prevX) / 2, y)
                    path.cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, x, y)
                    fillPath.cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, x, y)
                }
            }

            // Draw gradient fill
            fillPath.lineTo(size.width, size.height)
            fillPath.close()
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.3f),
                        Color.Transparent
                    )
                )
            )

            // Draw line
            drawPath(
                path = path,
                color = primaryColor,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Draw points
            data.forEachIndexed { index, chartData ->
                val x = size.width * (index.toFloat() / (data.size - 1))
                val y = size.height - (size.height * (chartData.value / maxValue) * transitionProgress.value)
                drawCircle(
                    color = primaryColor,
                    radius = pointRadius * transitionProgress.value,
                    center = Offset(x, y)
                )
                drawCircle(
                    color = surfaceColor,
                    radius = (pointRadius * 0.6f) * transitionProgress.value,
                    center = Offset(x, y)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEach {
                Text(
                    text = it.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SampleLineChart() {
    val data = listOf(
        ChartData("Mon", 1220f, "₹"),
        ChartData("Tue", 1580f, "₹"),
        ChartData("Wed", 1350f, "₹"),
        ChartData("Thu", 2150f, "₹"),
        ChartData("Fri", 1880f, "₹"),
        ChartData("Sat", 2300f, "₹"),
        ChartData("Sun", 1750f, "₹")
    )
    LineChart(data = data)
}

@Composable
fun AuthChoiceSection(onLoginClick: () -> Unit, onRegisterClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(Color.White.copy(alpha = 0.15f)),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Welcome to ByoSync", fontSize = 26.sp, color = Color.White, fontWeight = FontWeight.Bold)
            Text("Choose how you’d like to continue", color = Color.White.copy(alpha = 0.8f))

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onLoginClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5B6BC4))
            ) { Text("Login") }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onRegisterClick,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, Color.White),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) { Text("Register") }
        }
    }
}



@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun LoginSection(
    onBack: () -> Unit,
    onLoginSuccess: () -> Unit,
    loginViewModel: LoginViewModel
)
 {
    // This requires the Accompanist Permissions library
    // implementation "com.google.accompanist:accompanist-permissions:0.31.5-beta"
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    if (cameraPermissionState.status.isGranted) {
        // If permission is granted, show the camera screen
        // and pass the onLoginSuccess event down to it.
        CameraLoginScreen(
            onBack = onBack,
            onLoginSuccess = onLoginSuccess,
            loginViewModel = loginViewModel
        )

    } else {
        // If permission is not granted, show a rationale and a button
        // to request the permission.
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Camera Access Required",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "We need camera access to scan your face for a secure login. Please grant the permission to continue.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                Text("Grant Permission")
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onBack) {
                Text("Go Back", color = Color.White)
            }
        }
    }
}





// In a file like RegisterFlow.kt



@Composable
fun RegisterFlow(
    onBack: () -> Unit,
    onRegisterSuccess: () -> Unit,
    phoneOtpViewModel: PhoneOtpViewModel,
    merchantViewModel: MerchantViewModel
) {
    // --- STEP 1: ADD LOCAL STATE TO MANAGE THE FLOW ---
    // This state determines whether we show the OTP screen or the Register Form.
    var registrationStep by remember { mutableStateOf("otp_step") }

    // --- STATE COLLECTION (from ViewModels) ---
    val uiState by phoneOtpViewModel.uiState.collectAsStateWithLifecycle()
    val phoneNumber by phoneOtpViewModel.phoneNumber.collectAsStateWithLifecycle()
    val otp by phoneOtpViewModel.otp.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // --- EVENT HANDLING ---
    // This LaunchedEffect listens for the successful OTP verification event.
    LaunchedEffect(Unit) {
        phoneOtpViewModel.navigationEvent.collect {
            // STEP 2: INSTEAD OF NAVIGATING, CHANGE THE LOCAL STEP
            // When the OTP is verified, we change our local state to show the form.
            registrationStep = "form_step"
        }
    }

    // This LaunchedEffect handles showing error toasts from the OTP ViewModel.
    uiState.error?.let { message ->
        LaunchedEffect(message) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            phoneOtpViewModel.clearError() // Consume the error
        }
    }

    // --- UI LOGIC ---
    // STEP 3: SWITCH THE UI BASED ON THE CURRENT STEP
    when (registrationStep) {
        "otp_step" -> {
            // If we are in the "otp_step", show the OTP screen.
            OtpScreen(
                phone = phoneNumber,
                onPhoneChange = phoneOtpViewModel::onPhoneNumberChanged,
                otp = otp,
                onOtpChange = phoneOtpViewModel::onOtpChanged,
                onRequestOtp = phoneOtpViewModel::requestOtp,
                onVerifyOtp = phoneOtpViewModel::verifyOtp,
                onBack = onBack, // The back button in OTP screen goes all the way back
                otpRequested = uiState.currentStage == 2,
                isLoading = uiState.isLoading
            )
        }
        "form_step" -> {
            // If we are in the "form_step", show the Register Form.
            RegisterForm(
                // We pass the main onRegisterSuccess lambda here.
                // When the form is successfully submitted, this will be called.
                phoneNumber = phoneNumber,
                onRegisterSuccess = onRegisterSuccess,
                merchantViewModel = merchantViewModel
            )
            // Note: We don't need a back handler here because the RegisterForm is the final step.
            // A back press would naturally go back to the previous screen in the stack (AuthChoice).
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
    otpRequested: Boolean, // true if OTP has been requested
    isLoading: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Back button
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Text("← Back", color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (!otpRequested) "Enter Phone Number" else "Enter OTP",
            fontSize = 22.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Phone input (disabled after OTP requested)
        OutlinedTextField(
            value = phone,
            onValueChange = { if (!otpRequested && it.length <= 10) onPhoneChange(it.filter { c -> c.isDigit() }) },
            label = { Text("Phone Number (+91)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            enabled = !otpRequested
        )

        Spacer(modifier = Modifier.height(16.dp))

        // OTP input (visible only after OTP requested)
        if (otpRequested) {
            OutlinedTextField(
                value = otp,
                onValueChange = { if (it.length <= 6) onOtpChange(it.filter { c -> c.isDigit() }) },
                label = { Text("Enter 6-digit OTP") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Button
        Button(
            onClick = {
                if (!otpRequested) onRequestOtp() else onVerifyOtp()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading && (if (!otpRequested) phone.length == 10 else otp.length == 6)
        ) {
            Text(
                text = if (!otpRequested) "Request OTP" else "Verify OTP"
            )
        }

        // Optional loading indicator
        if (isLoading) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator(color = Color.White)
        }
    }
}



