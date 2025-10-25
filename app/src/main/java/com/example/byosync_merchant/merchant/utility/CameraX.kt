package com.example.byosync_merchant.merchant.utility

import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.byosync_merchant.common.logging.AppLogger

@Composable
fun CameraXPreview(
    lifecycleOwner: LifecycleOwner,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    cameraSelector: CameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
) {
    val TAG = "CameraXPreview"
    val context = androidx.compose.ui.platform.LocalContext.current

    // 🟦 Lifecycle entry log
    LaunchedEffect(Unit) {
        AppLogger.screen(TAG, "CameraXPreview", "Initialized")
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({
                try {
                    AppLogger.camera(TAG, "CameraProvider ready")

                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build()

                    preview.setSurfaceProvider(previewView.surfaceProvider)

                    AppLogger.camera(TAG, "Binding camera to lifecycle")
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview)

                    AppLogger.camera(TAG, "Camera bound successfully")
                } catch (e: Exception) {
                    AppLogger.e(TAG, "Failed to bind camera", e)
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        },
        modifier = modifier
    )

    // 🟥 Lifecycle release log
    DisposableEffect(Unit) {
        onDispose {
            AppLogger.screen(TAG, "CameraXPreview", "Released")
        }
    }
}
