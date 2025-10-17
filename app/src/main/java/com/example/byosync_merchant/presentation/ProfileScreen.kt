package com.example.byosync_merchant.presentation

import android.net.Uri
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.byosync_merchant.R
import com.example.byosync_merchant.ViewModels.*
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    navController: NavController,
    merchantProfileViewModel: MerchantProfileViewModel,
    merchantProfileUpdateViewModel: MerchantProfileUpdateViewModel
) {
    val userState by merchantProfileViewModel.userState.collectAsState()
    val updateState by merchantProfileUpdateViewModel.updateState.collectAsState()

    val context = LocalContext.current
    var profileUri by remember { mutableStateOf<Uri?>(null) }
    var showOtpDialog by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri -> profileUri = uri }
    )

    // Fetch profile data once
    LaunchedEffect(Unit) {
        merchantProfileViewModel.fetchUserData()
    }

    // Handle profile updates
    LaunchedEffect(updateState) {
        when (val state = updateState) {
            is ProfileUpdateState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                merchantProfileViewModel.fetchUserData()
                merchantProfileUpdateViewModel.resetState()
            }
            is ProfileUpdateState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                merchantProfileUpdateViewModel.resetState()
            }
            else -> {}
        }
    }

    when (val state = userState) {
        is MerchantProfileDataState.Loading -> LoadingScreen()
        is MerchantProfileDataState.Error -> ErrorScreen(state.message)
        is MerchantProfileDataState.Success -> {
            val user = state.user.data
            val address =
                "${user.address.address1}, ${user.address.city}, ${user.address.state} - ${user.address.pincode}"

            var firstName by remember { mutableStateOf(user.firstName) }
            var lastName by remember { mutableStateOf(user.lastName) }
            var email by remember { mutableStateOf(user.email) }
            var emailVerified by remember { mutableStateOf(user.emailVerified) }
            var isEditing by remember { mutableStateOf(false) }

            if (profileUri != null) {
                merchantProfileUpdateViewModel.uploadProfileImageAndUpdate(context, profileUri!!)
                profileUri = null
            }

            ProfileContent(
                navController = navController,
                merchantProfileViewModel = merchantProfileViewModel,
                merchantName = user.merchantName,
                gstNumber = user.gstNumber,
                address = address,
                profilePicUrl = user.profilePic,
                firstName = firstName,
                lastName = lastName,
                email = email,
                emailVerified = emailVerified,
                isEditing = isEditing,
                onFirstNameChange = { firstName = it },
                onLastNameChange = { lastName = it },
                onEmailChange = { email = it },
                onPickImage = { launcher.launch("image/*") },
                onEditToggle = { isEditing = !isEditing },
                onSaveChanges = {
                    merchantProfileUpdateViewModel.updateMerchantDetails(firstName, lastName, email)
                    isEditing = false
                },
                onCancelEdit = {
                    firstName = user.firstName
                    lastName = user.lastName
                    email = user.email
                    isEditing = false
                },
                onSendOtp = {
                    merchantProfileUpdateViewModel.sendEmailOtp(email)
                    showOtpDialog = true
                }
            )

            if (showOtpDialog) {
                OtpDialog(
                    otpInput = otpInput,
                    onOtpChange = { otpInput = it },
                    onVerifyClick = {
                        merchantProfileUpdateViewModel.verifyEmailOtp(otpInput)
                        showOtpDialog = false
                        emailVerified = true
                    },
                    onDismiss = { showOtpDialog = false }
                )
            }
        }
        else -> {}
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileContent(
    navController: NavController,
    merchantProfileViewModel: MerchantProfileViewModel,
    merchantName: String,
    gstNumber: String,
    address: String,
    profilePicUrl: String?,
    firstName: String,
    lastName: String,
    email: String,
    emailVerified: Boolean,
    isEditing: Boolean,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPickImage: () -> Unit,
    onEditToggle: () -> Unit,
    onSaveChanges: () -> Unit,
    onCancelEdit: () -> Unit,
    onSendOtp: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    val refreshState = rememberSwipeRefreshState(isRefreshing)

    SwipeRefresh(
        state = refreshState,
        onRefresh = {
            isRefreshing = true
            scope.launch {
                merchantProfileViewModel.fetchUserData()
                delay(1000)
                isRefreshing = false
            }
        },
        modifier = Modifier.fillMaxSize(),
        indicatorPadding = PaddingValues(top = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F7FA))
                .verticalScroll(rememberScrollState())
        ) {
            HeaderSection(navController)
            ProfilePhotoSection(profilePicUrl, onPickImage)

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

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Personal Details",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onEditToggle) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = firstName,
                            onValueChange = onFirstNameChange,
                            label = { Text("First Name") },
                            modifier = Modifier.weight(1f),
                            enabled = isEditing
                        )
                        OutlinedTextField(
                            value = lastName,
                            onValueChange = onLastNameChange,
                            label = { Text("Last Name") },
                            modifier = Modifier.weight(1f),
                            enabled = isEditing
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = onEmailChange,
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = isEditing
                    )

                    Spacer(Modifier.height(4.dp))
                    VerificationStatus(emailVerified)

                    if (isEditing) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onCancelEdit,
                                modifier = Modifier.weight(1f)
                            ) { Text("Cancel") }

                            Button(
                                onClick = onSaveChanges,
                                modifier = Modifier.weight(1f)
                            ) { Text("Save Changes") }
                        }
                    }

                    if (!emailVerified) {
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = onSendOtp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Send OTP to Verify Email")
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    InfoRow("Merchant Name", merchantName)
                    InfoRow("GST Number", gstNumber)
                    InfoRow("Address", address)
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}


@Composable
private fun ProfilePhotoSection(profilePicUrl: String?, onPickImage: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.offset(y = (-40).dp)) {
            val painter = rememberAsyncImagePainter(
                model = profilePicUrl ?: R.drawable.byosync_logo
            )
            Image(
                painter = painter,
                contentDescription = "Profile Picture",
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
private fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, fontSize = 13.sp, color = Color.Gray)
        Text(value, fontSize = 15.sp, color = Color(0xFF1F2937), fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun LoadingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Color(0xFF6366F1))
    }
}

@Composable
private fun ErrorScreen(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = "Error: $message",
            color = Color(0xFFD32F2F),
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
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
private fun OtpDialog(
    otpInput: String,
    onOtpChange: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Verify Email") },
        text = {
            Column {
                Text("Enter the 6-digit OTP sent to your email.")
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = otpInput,
                    onValueChange = onOtpChange,
                    label = { Text("OTP") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = onVerifyClick) { Text("Verify") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
