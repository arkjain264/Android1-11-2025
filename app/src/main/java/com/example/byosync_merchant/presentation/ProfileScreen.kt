package com.example.byosync_merchant.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    val userState by merchantProfileViewModel.userState.collectAsState()
    var profileUri by remember { mutableStateOf<Uri?>(null) }

    // Image picker launcher
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri -> profileUri = uri }
    )

    // Fetch profile data on entry
    LaunchedEffect(Unit) {
        merchantProfileViewModel.fetchUserData()
    }

    when (val state = userState) {
        is MerchantProfileDataState.Loading -> LoadingScreen()
        is MerchantProfileDataState.Error -> ErrorScreen(state.message)
        is MerchantProfileDataState.Success -> {
            val user = state.user.data
            val address =
                "${user.address.address1}, ${user.address.city}, ${user.address.state} - ${user.address.pincode}"

            ProfileContent(
                navController = navController,
                firstName = user.firstName,
                lastName = user.lastName,
                merchantName = user.merchantName,
                gstNumber = user.gstNumber,
                email = user.email,
                emailVerified = user.emailVerified,
                profileUri = profileUri ?: Uri.parse(user.profilePic),
                address = address,
                onPickImage = { launcher.launch("image/*") }
            )
        }
        else -> {} // Idle or undefined state
    }
}

@Composable
private fun ProfileContent(
    navController: NavController,
    firstName: String,
    lastName: String,
    merchantName: String,
    gstNumber: String,
    email: String,
    emailVerified: Boolean,
    profileUri: Uri,
    address: String,
    onPickImage: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .verticalScroll(rememberScrollState())
    ) {
        // Header section
        HeaderSection(navController)

        // Profile photo with edit button
        ProfilePhotoSection(profileUri, onPickImage)

        // Information card
        InfoCard(
            firstName = firstName,
            lastName = lastName,
            merchantName = merchantName,
            gstNumber = gstNumber,
            email = email,
            emailVerified = emailVerified,
            address = address
        )

        Spacer(Modifier.height(24.dp))

        // Save changes button
        Button(
            onClick = { /* TODO: Add save logic */ },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
        ) {
            Text(
                "Save Changes",
                fontSize = 16.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun HeaderSection(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))
                )
            )
            .padding(vertical = 40.dp, horizontal = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "Profile",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Composable
private fun ProfilePhotoSection(profileUri: Uri, onPickImage: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset(y = (-40).dp)
        ) {
            Image(
                painter = rememberAsyncImagePainter(model = profileUri),
                contentDescription = "Profile picture",
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentScale = ContentScale.Crop
            )

            IconButton(
                onClick = onPickImage,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF6366F1))
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
            }
        }
    }

}

@Composable
private fun InfoCard(
    firstName: String,
    lastName: String,
    merchantName: String,
    gstNumber: String,
    email: String,
    emailVerified: Boolean,
    address: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .offset(y = (-20).dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "$firstName $lastName",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color(0xFF1F2937)
            )
            Text(
                text = merchantName,
                fontSize = 16.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(12.dp))

            InfoRow("GST Number", gstNumber)
            InfoRow("Email", email)
            VerificationStatus(emailVerified)
            Spacer(Modifier.height(12.dp))
            InfoRow("Address", address)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, fontSize = 13.sp, color = Color.Gray)
        Text(
            value,
            fontSize = 15.sp,
            color = Color(0xFF1F2937),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun VerificationStatus(isVerified: Boolean) {
    Text(
        text = if (isVerified) "Verified" else "Not Verified",
        color = if (isVerified) Color(0xFF2E7D32) else Color(0xFFD32F2F),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
    )
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Color(0xFF6366F1))
    }
}

@Composable
private fun ErrorScreen(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Error: $message",
            color = Color(0xFFD32F2F),
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}
