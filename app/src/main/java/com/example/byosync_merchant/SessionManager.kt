//package com.example.byosync_merchant
//
//import android.content.Context
//import androidx.security.crypto.EncryptedSharedPreferences
//import androidx.security.crypto.MasterKey
//
//class SessionManager(private val context: Context) {
//
//    private val masterKey = MasterKey.Builder(context)
//        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
//        .build()
//
//    private val sharedPrefs = EncryptedSharedPreferences.create(
//        context,
//        "byosync_cookie_store",
//        masterKey,
//        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
//        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
//    )
//
//    fun isLoggedIn(): Boolean {
//        val cookieData = sharedPrefs.getString("cookies", null)
//        android.util.Log.d("SessionManager", "cookieData length=${cookieData?.length ?: 0}")
//        return !cookieData.isNullOrEmpty()
//    }
//
//    fun logout() {
//        sharedPrefs.edit().clear().apply()
//    }
//
//    // ✅ Optional helper for explicit login flag
//    fun markLoggedIn() {
//        sharedPrefs.edit().putBoolean("is_logged_in", true).apply()
//    }
//
//    fun clearLoginFlag() {
//        sharedPrefs.edit().remove("is_logged_in").apply()
//    }
//}
