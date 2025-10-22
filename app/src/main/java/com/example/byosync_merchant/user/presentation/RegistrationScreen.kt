package com.example.byosync_merchant.user.presentation

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.byosync_merchant.user.viewmodels.RegistrationViewModel
import com.example.byosyncuser.navigation.Screen_User

@Composable
fun RegistrationScreen(
    navController: NavController,
    registrationViewModel: RegistrationViewModel = hiltViewModel(),
    phoneNumber: String
)
{
    val context = LocalContext.current

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    val state by registrationViewModel.state.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Register Your Account",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Complete your profile to continue",
            fontSize = 14.sp,
            color = Color.Gray

        )

        Spacer(modifier = Modifier.height(32.dp))

        CustomTextField("First Name", firstName) { firstName = it }
        Spacer(modifier = Modifier.height(16.dp))

        CustomTextField("Last Name", lastName) { lastName = it }
        Spacer(modifier = Modifier.height(16.dp))

        CustomTextField("Email", email, KeyboardType.Email) { email = it }

        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Registered Mobile Number",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.Black,
                disabledContainerColor = Color(0xFFF7F7F7),
                disabledBorderColor = Color.LightGray
            ),
            singleLine = true
        )



        Button(
            onClick = {
                if (firstName.isNotEmpty() && lastName.isNotEmpty() && email.isNotEmpty()) {
                    registrationViewModel.registerUser(
                        firstName = firstName.trim(),
                        lastName = lastName.trim(),
                        email = email.trim(),
                        phoneNumber = phoneNumber // ✅ dynamic from Auth screen
                    )

                } else {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = !state.isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF7D6AFD),
                disabledContainerColor = Color.LightGray
            )
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Continue", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }

        // ✅ Show messages
        when {
            state.isSuccess -> {
                LaunchedEffect(state.isSuccess) {
                    Toast.makeText(
                        context,
                        state.successMessage ?: "Registration successful ✅",
                        Toast.LENGTH_SHORT
                    ).show()
                    registrationViewModel.resetState()
                    navController.navigate("user_main") {
                        popUpTo("user_auth") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            state.errorMessage != null -> {
                Text(
                    text = "⚠️ ${state.errorMessage}",
                    color = Color.Red,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun CustomTextField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    Column {
        Text(label, fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF7D6AFD),
                unfocusedBorderColor = Color.LightGray
            ),
            singleLine = true
        )
    }
}
