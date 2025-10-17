package com.example.byosync_merchant

import android.app.Application
import android.content.pm.ApplicationInfo
import com.cloudinary.android.MediaManager
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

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


    }
}