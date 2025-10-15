package com.example.byosync_merchant.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.byosync_merchant.ViewModels.MerchantProfileDataState
import com.example.byosync_merchant.ViewModels.MerchantProfileViewModel

@Composable
fun ProfileScreen(
    navController: NavController,
    merchantProfileViewModel: MerchantProfileViewModel
) {

    LaunchedEffect(Unit) {
        merchantProfileViewModel.fetchUserData()
    }

    val userState by merchantProfileViewModel.userState.collectAsState()
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") } // For simplicity, single field

    // Profile pic upload
    var profileUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri -> profileUri = uri }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .padding(bottom = 16.dp)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF6366F1),
                            Color(0xFF8B5CF6)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Profile",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Profile Picture
        Box(
            modifier = Modifier
                .size(120.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            if (profileUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(profileUri),
                    contentDescription = "Profile Pic",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                )
            } else if (userState is com.example.byosync_merchant.ViewModels.MerchantProfileDataState.Success) {
                val profileUrl = (userState as com.example.byosync_merchant.ViewModels.MerchantProfileDataState.Success)
                    .user.data.profilePic
                Image(
                    painter = rememberAsyncImagePainter(profileUrl),
                    contentDescription = "Profile Pic",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(Color.Gray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile Pic",
                        tint = Color.White,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            // Edit icon
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF6366F1))
                    .clickable { launcher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Profile Pic",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Names Editable
        if (userState is com.example.byosync_merchant.ViewModels.MerchantProfileDataState.Success) {
            val user = (userState as com.example.byosync_merchant.ViewModels.MerchantProfileDataState.Success).user.data
            firstName = firstName.ifBlank { user.firstName }
            lastName = lastName.ifBlank { user.lastName }
            address = address.ifBlank { user.address.joinToString(", ") }
        }

        OutlinedTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = { Text("First Name") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = { Text("Last Name") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Merchant Name - non-editable
        OutlinedTextField(
            value = (userState as? MerchantProfileDataState.Success)?.user?.data?.merchantName
                ?: "",
            onValueChange = {},
            label = { Text("Merchant Name") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            enabled = false
        )

        Spacer(modifier = Modifier.height(8.dp))

//        // GST Number - non-editable
        OutlinedTextField(
            value = (userState as? com.example.byosync_merchant.ViewModels.UserDataState.Success)?.user?.data?.gstNumber
                ?: "",
            onValueChange = {},
            label = { Text("GST Number") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            enabled = false
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Address Editable
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Address") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Email section
        val userEmail = (userState as? com.example.byosync_merchant.ViewModels.MerchantProfileDataState.Success)?.user?.data?.email ?: ""
        val emailVerified = (userState as? com.example.byosync_merchant.ViewModels.MerchantProfileDataState.Success)?.user?.data?.emailVerified ?: false
        var emailOtp by remember { mutableStateOf("") }
        var isVerifying by remember { mutableStateOf(false) }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = userEmail,
                onValueChange = {},
                label = { Text("Email") },
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (emailVerified) "Verified" else "Not Verified",
                color = if (emailVerified) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (!emailVerified) {
                if (!isVerifying) {
                    Button(
                        onClick = { isVerifying = true }, // Start OTP flow
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Verify Email")
                    }
                } else {
                    OutlinedTextField(
                        value = emailOtp,
                        onValueChange = { emailOtp = it },
                        label = { Text("Enter OTP") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { /* Verify OTP logic later */ },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Verify")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { /* Save profile changes */ },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
