package com.example.byosync_merchant.merchant.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.example.byosync_merchant.merchant.utility.CameraXPreview
import com.example.byosync_merchant.R
import com.example.byosync_merchant.common.logging.AppLogger

@Composable
fun FaceRegistrationScreen(navController: NavHostController, onFinish: () -> Unit)
{
    val TAG = "FaceRegistrationScreen"

    LaunchedEffect(Unit) { AppLogger.screen(TAG, "FaceRegistrationScreen", "Opened") }
    DisposableEffect(Unit) { onDispose { AppLogger.screen(TAG, "FaceRegistrationScreen", "Closed") } }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(250.dp)
                .clip(RoundedCornerShape(20.dp))
        ) {
            AppLogger.camera(TAG, "CameraXPreview started")
            CameraXPreview(
                lifecycleOwner = LocalLifecycleOwner.current,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { AppLogger.i(TAG, "[UI] Proceed button clicked → Face registration complete")
                onFinish },
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(stringResource(R.string.face_registration_proceed_button))
        }
    }
}
