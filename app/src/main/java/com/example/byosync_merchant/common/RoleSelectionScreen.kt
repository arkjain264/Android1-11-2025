package com.example.byosync_merchant.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.byosync_merchant.R

@Composable
fun RoleSelectionScreen(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1C1F3B),
                        Color(0xFF3C4CA3)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {

            // 🌐 Company Logo
            Image(
                painter = painterResource(id = R.drawable.byosync_logo),
                contentDescription = "ByoSync Logo",
                modifier = Modifier
                    .size(120.dp)
                    .padding(bottom = 32.dp),
                contentScale = ContentScale.Fit
            )

            // ✨ Heading
            Text(
                text = "Continue As",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 36.dp)
            )

            // 👤 User Button
            RoleButton(
                title = "User",
                gradient = Brush.horizontalGradient(
                    listOf(Color(0xFF6C63FF), Color(0xFF8F84FF))
                ),
                onClick = { navController.navigate("user_nav") }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 🏪 Merchant Button
            RoleButton(
                title = "Merchant",
                gradient = Brush.horizontalGradient(
                    listOf(Color(0xFF00BFA5), Color(0xFF00E0C0))
                ),
                onClick = { navController.navigate("merchant_nav") }
            )

            Spacer(modifier = Modifier.height(48.dp))

            // 🧠 Tagline
            Text(
                text = "Face • Pay • Sync — Securely",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                modifier = Modifier.alpha(0.8f)
            )
        }
    }
}

@Composable
fun RoleButton(
    title: String,
    gradient: Brush,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .height(60.dp)
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(gradient)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Continue as $title",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
