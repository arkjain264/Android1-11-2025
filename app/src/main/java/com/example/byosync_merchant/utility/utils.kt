package com.example.byosync_merchant.utility

import android.Manifest
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.OutlinedTextFieldDefaults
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

    val primaryBlue = Color(0xFF4B548D)
    val surfaceColor = Color.White

    Column {
        val totalAmount = data.sumOf { it.value.toDouble() }.toFloat()
        Text(
            text = "₹${"%.2f".format(totalAmount)}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = primaryBlue
        )
        Text(
            text = "Total earnings",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF6B7280)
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
                        primaryBlue.copy(alpha = 0.15f),
                        Color.Transparent
                    )
                )
            )

            // Draw line
            drawPath(
                path = path,
                color = primaryBlue,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Draw points
            data.forEachIndexed { index, chartData ->
                val x = size.width * (index.toFloat() / (data.size - 1))
                val y = size.height - (size.height * (chartData.value / maxValue) * transitionProgress.value)
                drawCircle(
                    color = primaryBlue,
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
                    color = Color(0xFF6B7280)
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
    val primaryBlue = Color(0xFF4B548D)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Get Started",
            fontSize = 20.sp,
            color = primaryBlue,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            "Choose how you'd like to continue",
            color = Color(0xFF6B7280),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onLoginClick,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryBlue,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp
            )
        ) {
            Text("Login", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        Button(
            onClick = onRegisterClick,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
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
            Text("Register", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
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
    val primaryBlue = Color(0xFF4B548D)
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    if (cameraPermissionState.status.isGranted) {
        CameraLoginScreen(
            onBack = onBack,
            onLoginSuccess = onLoginSuccess,
            loginViewModel = loginViewModel
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Camera Access Required",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = primaryBlue
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "We need camera access to scan your face for a secure login. Please grant the permission to continue.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = Color(0xFF6B7280)
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { cameraPermissionState.launchPermissionRequest() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlue,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp
                )
            ) {
                Text("Grant Permission", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onBack) {
                Text("Go Back", color = primaryBlue, fontWeight = FontWeight.Medium)
            }
        }
    }
}


@Composable
fun RegisterFlow(
    onBack: () -> Unit,
    onRegisterSuccess: () -> Unit,
    phoneOtpViewModel: PhoneOtpViewModel,
    merchantViewModel: MerchantViewModel
) {
    var registrationStep by remember { mutableStateOf("otp_step") }

    val uiState by phoneOtpViewModel.uiState.collectAsStateWithLifecycle()
    val phoneNumber by phoneOtpViewModel.phoneNumber.collectAsStateWithLifecycle()
    val otp by phoneOtpViewModel.otp.collectAsStateWithLifecycle()

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        phoneOtpViewModel.navigationEvent.collect {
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
        "form_step" -> {
            RegisterForm(
                phoneNumber = phoneNumber,
                onRegisterSuccess = onRegisterSuccess,
                merchantViewModel = merchantViewModel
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
    val primaryBlue = Color(0xFF4B548D)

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
            // Back button
            TextButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.Start)
            ) {
                Text("← Back", color = primaryBlue, fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (!otpRequested) "Phone Verification" else "Enter OTP",
                fontSize = 28.sp,
                color = primaryBlue,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (!otpRequested)
                    "We'll send you a verification code"
                else
                    "Enter the 6-digit code sent to your phone",
                color = Color(0xFF6B7280),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Phone input
            OutlinedTextField(
                value = phone,
                onValueChange = {
                    if (!otpRequested && it.length <= 10)
                        onPhoneChange(it.filter { c -> c.isDigit() })
                },
                label = { Text("Phone Number") },
                placeholder = { Text("Enter 10-digit number") },
                prefix = { Text("+91 ") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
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

            Spacer(modifier = Modifier.height(16.dp))

            // OTP input
            if (otpRequested) {
                OutlinedTextField(
                    value = otp,
                    onValueChange = {
                        if (it.length <= 6)
                            onOtpChange(it.filter { c -> c.isDigit() })
                    },
                    label = { Text("Verification Code") },
                    placeholder = { Text("000000") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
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
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Button
            Button(
                onClick = {
                    if (!otpRequested) onRequestOtp() else onVerifyOtp()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !isLoading && (if (!otpRequested) phone.length == 10 else otp.length == 6),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlue,
                    contentColor = Color.White,
                    disabledContainerColor = primaryBlue.copy(alpha = 0.5f),
                    disabledContentColor = Color.White.copy(alpha = 0.7f)
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = if (!otpRequested) "Send OTP" else "Verify Code",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}


