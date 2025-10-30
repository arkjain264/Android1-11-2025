package com.example.byosync_merchant.merchant.utility

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import java.security.GeneralSecurityException
import javax.crypto.AEADBadTagException

class PersistentCookieJar(context: Context) : CookieJar {

    private val gson = Gson()
    private val sharedPrefs: SharedPreferences = createSafeEncryptedPrefs(context)
    private val cookieStore: MutableMap<String, List<Cookie>> = loadCookies()

    // --------------------------------------------------------------------------
    // 🔐 Safe EncryptedSharedPreferences init with auto-recovery
    // --------------------------------------------------------------------------
    private fun createSafeEncryptedPrefs(context: Context): SharedPreferences {
        val prefsName = "byosync_cookie_store"
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                prefsName,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: AEADBadTagException) {
            // 🧨 Corruption or key mismatch
            Log.e("CookieJar", "AEADBadTagException — resetting EncryptedSharedPreferences", e)
            context.deleteSharedPreferences(prefsName)
            recreateEncryptedPrefs(context, prefsName)
        } catch (e: GeneralSecurityException) {
            Log.e("CookieJar", "GeneralSecurityException — resetting EncryptedSharedPreferences", e)
            context.deleteSharedPreferences(prefsName)
            recreateEncryptedPrefs(context, prefsName)
        } catch (e: Exception) {
            // fallback (non-encrypted)
            Log.e("CookieJar", "Fallback to normal SharedPreferences", e)
            context.getSharedPreferences("byosync_cookie_fallback", Context.MODE_PRIVATE)
        }
    }

    private fun recreateEncryptedPrefs(context: Context, prefsName: String): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            prefsName,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    // --------------------------------------------------------------------------
    // 🍪 Cookie handling
    // --------------------------------------------------------------------------
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        Log.d("CookieJar", "Saving cookies for host: ${url.host}, cookies=$cookies")
        cookieStore[url.host] = cookies
        saveCookies()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return cookieStore[url.host] ?: emptyList()
    }

    private fun saveCookies() {
        val json = gson.toJson(cookieStore)
        sharedPrefs.edit().putString("cookies", json).apply()
        Log.d("CookieJar", "Saved JSON length=${json.length}")
    }

    private fun loadCookies(): MutableMap<String, List<Cookie>> {
        val json = sharedPrefs.getString("cookies", null)
        Log.d("CookieJar", "Loaded JSON=${json?.take(200)}")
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
