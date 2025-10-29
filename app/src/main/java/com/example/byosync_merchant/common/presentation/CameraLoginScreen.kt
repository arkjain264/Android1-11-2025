package com.example.byosync_merchant.common.presentation

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.byosync_merchant.R
import com.example.byosync_merchant.common.ViewModel.LoginState
import com.example.byosync_merchant.common.ViewModel.LoginViewModel
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.merchant.utility.CameraXPreview
import com.example.byosync_merchant.ui.theme.primaryBlue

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