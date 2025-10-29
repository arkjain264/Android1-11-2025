package com.example.byosync_merchant.common


import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InformationStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val KEY_DEVICE_MONGO_ID = stringPreferencesKey("device_mongo_id")
        private val KEY_USER_MONGO_ID = stringPreferencesKey("user__mongo_id")
    }

    // ✅ Save Mongo device _id
    suspend fun saveDeviceMongoId(id: String) {
        dataStore.edit { prefs ->
            prefs[KEY_DEVICE_MONGO_ID] = id
        }
    }

    suspend fun saveUserMongoId(id: String) {
        dataStore.edit { prefs ->
            prefs[KEY_USER_MONGO_ID] = id
        }
    }

    // ✅ Retrieve Mongo device _id as Flow
    val deviceMongoId: Flow<String?> = dataStore.data.map { it[KEY_DEVICE_MONGO_ID] }
    val userMongoId: Flow<String?> = dataStore.data.map { it[KEY_USER_MONGO_ID] }


    // ✅ Clear if needed
    suspend fun clear() {
        dataStore.edit { it.clear() }
    }
}
