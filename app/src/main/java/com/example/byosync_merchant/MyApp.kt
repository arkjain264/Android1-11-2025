package com.example.byosync_merchant

import android.app.Application
import android.content.pm.ApplicationInfo
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.cloudinary.android.MediaManager
import com.example.byosync_merchant.common.utils.LocaleManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

private const val TAG = "LOCALE"

@HiltAndroidApp
class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // This is the alternative to BuildConfig.DEBUG
        val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

        if (isDebuggable) {
            Timber.plant(Timber.DebugTree())
        }

        val config: MutableMap<String, String> = HashMap()
        config["cloud_name"] = "dqy77alt5"
        config["api_key"] = "756393637175478"        // from Cloudinary dashboard
        config["api_secret"] = "1LNFCAI7YW79H7NUqpVl1QRAl0A"  // from Cloudinary dashboard

        MediaManager.init(this, config)

        CoroutineScope(Dispatchers.Default).launch {
            val saved = LocaleManager.getSavedLanguage(this@MyApp)
            Log.d(TAG, "onCreate(): saved=$saved")

            val appLocales = if (saved.isBlank())
                LocaleListCompat.getEmptyLocaleList()
            else
                LocaleListCompat.forLanguageTags(saved)

            AppCompatDelegate.setApplicationLocales(appLocales)

            val applied = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            Log.d(TAG, "onCreate(): setApplicationLocales -> $applied")
        }

        }
}