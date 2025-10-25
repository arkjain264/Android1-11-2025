package com.example.byosync_merchant

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.cloudinary.android.MediaManager
import com.example.byosync_merchant.common.logging.AppLogger
import com.example.byosync_merchant.common.logging.AppLogger.verifyLoggingPath
import com.example.byosync_merchant.common.utils.LocaleManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

@HiltAndroidApp
class MyApp : Application() {

    private val TAG = "AppInit"
    companion object {
        lateinit var context: Context
            private set
    }

    override fun onCreate() {
        super.onCreate()
        context = this

        // 🟩 App startup
        AppLogger.screen(TAG, "Application", "Started")

        val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        AppLogger.i(TAG, "[INIT] Debuggable=${isDebuggable}")

        if (isDebuggable) {
            Timber.plant(Timber.DebugTree())
            AppLogger.i(TAG, "[INIT] Timber DebugTree planted")
        }

        // 🟦 Cloudinary setup
        try {
            val config: MutableMap<String, String> = HashMap()
            config["cloud_name"] = "dqy77alt5"
            config["api_key"] = BuildConfig.CLOUDINARY_API_KEY
            config["api_secret"] = BuildConfig.CLOUDINARY_API_SECRET

            MediaManager.init(this, config)
            AppLogger.i(TAG, "[INIT] Cloudinary initialized successfully")
        } catch (e: Exception) {
            AppLogger.e(TAG, "[INIT] Cloudinary initialization failed", e)
        }

        // 🌐 Locale configuration
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val saved = LocaleManager.getSavedLanguage(this@MyApp)
                AppLogger.i(TAG, "[LOCALE] Saved preference=$saved")

                val appLocales = if (saved.isBlank())
                    LocaleListCompat.getEmptyLocaleList()
                else
                    LocaleListCompat.forLanguageTags(saved)

                AppCompatDelegate.setApplicationLocales(appLocales)
                val applied = AppCompatDelegate.getApplicationLocales().toLanguageTags()

                AppLogger.i(TAG, "[LOCALE] Locales applied=$applied")
            } catch (e: Exception) {
                AppLogger.e(TAG, "[LOCALE] Failed to apply locale", e)
            }
        }

        // 🟥 App fully ready
        AppLogger.screen(TAG, "Application", "Initialized")

        verifyLoggingPath()
    }
}
