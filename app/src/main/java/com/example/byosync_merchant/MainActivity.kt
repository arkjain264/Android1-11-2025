package com.example.byosync_merchant

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsetsController
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.utils.dataStore
import com.example.byosync_merchant.ui.theme.ByoSync_MerchantTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AppLogger.screen(TAG, "App", "Launched")
        val sessionManager = SessionManager(applicationContext.dataStore)


        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.White.toArgb()
        window.navigationBarColor = Color.White.toArgb()

        // Configure system bar appearance
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.setSystemBarsAppearance(
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            )
            window.insetsController?.setSystemBarsAppearance(
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            )
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }

        setContent {
            ByoSync_MerchantTheme {
                val rootNavController = rememberNavController()
                MainAppScaffold(
                    rootNavController = rootNavController,
                    sessionManager = sessionManager)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AppLogger.screen(TAG, "App", "Resumed")
    }

    override fun onPause() {
        super.onPause()
        AppLogger.screen(TAG, "App", "Paused")
    }

    override fun onDestroy() {
        super.onDestroy()
        AppLogger.screen(TAG, "App", "Destroyed")
    }
}