package com.example.byosync_merchant.merchant.utility

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PersistentCookieJar(context: Context) : CookieJar {

    private val gson = Gson()
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPrefs = EncryptedSharedPreferences.create(
        context,
        "byosync_cookie_store",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val cookieStore: MutableMap<String, List<Cookie>> = loadCookies()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        android.util.Log.d("CookieJar", "Saving cookies for host: ${url.host}, cookies=$cookies")
        cookieStore[url.host] = cookies
        saveCookies()
    }


    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return cookieStore[url.host] ?: emptyList()
    }

    private fun saveCookies() {
        val json = gson.toJson(cookieStore)
        sharedPrefs.edit().putString("cookies", json).apply()
        android.util.Log.d("CookieJar", "Saved JSON length=${json.length}")
    }


    private fun loadCookies(): MutableMap<String, List<Cookie>> {
        val json = sharedPrefs.getString("cookies", null)
        android.util.Log.d("CookieJar", "Loaded JSON=${json?.take(200)}")
        return if (json != null) {
            val type = object : TypeToken<MutableMap<String, List<Cookie>>>() {}.type
            gson.fromJson(json, type)
        } else {
            mutableMapOf()
        }
    }

    fun clearCookies() {
        sharedPrefs.edit().clear().apply()
        cookieStore.clear()
    }
}
