package com.example.byosync_merchant.common.utils


import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

// 👇 This creates a singleton DataStore instance
val Context.dataStore by preferencesDataStore(name = "byosync_prefs")
