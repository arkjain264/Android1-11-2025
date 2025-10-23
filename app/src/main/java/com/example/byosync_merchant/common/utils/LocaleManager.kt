package com.example.byosync_merchant.common.utils

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import timber.log.Timber
import java.util.Locale

private const val TAG = "LOCALE"

object LocaleManager {
    private const val PREF_KEY_LANG = "app_language"


    suspend fun saveLanguage(context: Context, lang: String) {
        Log.d(TAG, "saveLanguage(): writing=$lang")
        context.dataStore.edit { it[stringPreferencesKey(PREF_KEY_LANG)] = lang }
        // read-back sanity
        val readBack = getSavedLanguage(context)
        Log.d(TAG, "saveLanguage(): readBack=$readBack")
    }

    suspend fun getSavedLanguage(context: Context): String {
        val lang = context.dataStore.data.first()[stringPreferencesKey(PREF_KEY_LANG)] ?: "en"
        Log.d(TAG, "getSavedLanguage(): returning=$lang")
        return lang
    }
}
