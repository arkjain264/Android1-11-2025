package com.example.byosync_merchant.user.presentation

import coil.compose.rememberAsyncImagePainter
import com.example.byosync_merchant.user.viewmodels.ProfileViewModel
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.byosync_merchant.R
import com.example.byosync_merchant.user.models.NewUser
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    // Fetch profile once when screen opens
    LaunchedEffect(Unit) {
        // TODO: Replace hardcoded ID with locally stored user ID
        viewModel.loadProfile("USER_ID_FROM_STORAGE")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF4B548D), Color(0xFF6E76B5)))
            )
    ) {
        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }

            state.error != null -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text(
                    text = state.error ?: "Error",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }

            state.user != null -> ProfileContent(
                navController = navController,
                user = state.user!!
            )
        }
    }
}

@Composable
private fun ProfileContent(
    navController: NavController,
    user: NewUser
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🔙 Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                "Profile",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.weight(1f))
        }

        // 🧍 User Card
        UserCard(user)

        Spacer(modifier = Modifier.height(20.dp))

        // White rounded background (lower section)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                HomeRewardsInviteRow()

                MenuRow(
                    icon = Icons.Default.Help,
                    title = "Help & Feedback"
                )

                MenuRow(
                    icon = Icons.Default.Settings,
                    title = "Settings"
                )

                MenuRow(
                    icon = Icons.Default.Settings,
                    title = "Send API Request",
                    onClick = {
                        Toast.makeText(context, "🚀 API Request sent!", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
private fun UserCard(user: NewUser) {
    Box(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.25f),
                shape = RoundedCornerShape(28.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 18.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("${user.firstName} ${user.lastName}", color = Color.White, fontWeight = FontWeight.Bold)
                Text(user.phoneNumber, color = Color.White.copy(alpha = 0.85f))
                Text(user.email, color = Color.White.copy(alpha = 0.85f))
            }

            Box(contentAlignment = Alignment.BottomStart) {
                Image(
                    painter = rememberAsyncImagePainter(model = user.profilePic.ifEmpty { R.drawable.ic_scan }),
                    contentDescription = "Profile Picture",
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .offset(x = (-18).dp, y = 0.dp)
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4B548D)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_scan),
                        contentDescription = "QR",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeRewardsInviteRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(120.dp)
                .background(Color(0xFFF5F5F5), RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_scan),
                    contentDescription = null,
                    modifier = Modifier.size(100.dp)
                )
                Column {
                    Text("₹1066", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("Rewards Earned!", color = Color.Gray, fontSize = 12.sp)
                }
            }
        }

        Column(
            modifier = Modifier
                .width(100.dp)
                .height(120.dp)
                .background(Color(0xFFF5F5F5), RoundedCornerShape(22.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_scan),
                contentDescription = "Invite",
                tint = Color(0xFF4B548D),
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "Invite\nfriends",
                textAlign = TextAlign.Center,
                color = Color.Black,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(Color.White, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(Color.Black.copy(alpha = 0.06f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = Color.Black)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            color = Color.Black,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color.Gray
        )
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun ProfileScreenPreview() {
    MaterialTheme {
        val fakeUser = NewUser(
            email = "test@byosync.com",
            firstName = "Bruno",
            lastName = "Mars",
            phoneNumber = "09876588778",
            pattern = emptyList(),
            salt = "",
            faceToken = "",
            isMerchant = false,
            profilePic = "",
            devices = emptyList(),
            emailVerified = true,
            _id = "1",
            faceId = emptyList(),
            createdAt = "",
            updatedAt = "",
            __v = 0
        )
        ProfileContent(navController = rememberNavController(), user = fakeUser)
    }
}