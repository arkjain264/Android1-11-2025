// SessionManager.kt
package com.example.byosync_merchant

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val KEY_ROLE = stringPreferencesKey("user_role")
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val KEY_IS_REGISTERED = booleanPreferencesKey("is_registered")
    }

    suspend fun saveUserRole(role: String) {
        dataStore.edit { it[KEY_ROLE] = role }
    }
    fun getUserRoleFlow(): Flow<String?> = dataStore.data.map { it[KEY_ROLE] }

    suspend fun getUserRole(): String? =
        dataStore.data.map { it[KEY_ROLE] }.firstOrNull()

    suspend fun markLoggedIn() {
        dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = true
        }
    }

    suspend fun markRegistered() {
        dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = true
            prefs[KEY_IS_REGISTERED] = true
        }
    }

    fun isLoggedInFlow() : Flow<Boolean> = dataStore.data.map { it[KEY_IS_LOGGED_IN] ?: false }

    fun isRegisteredFlow() : Flow<Boolean> = dataStore.data.map { it[KEY_IS_REGISTERED] ?: false }

    suspend fun clearSession() {
        dataStore.edit {
            it.clear()
        }
    }
}
