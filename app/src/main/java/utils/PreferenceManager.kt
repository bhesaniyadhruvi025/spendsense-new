package utils

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class PreferenceManager(context: Context) {
    private val dataStore = context.dataStore

    companion object {
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_PASSWORD = stringPreferencesKey("user_password")
        val CURRENCY = stringPreferencesKey("currency")
        val USER_NAME = stringPreferencesKey("user_name")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val PROFILE_IMAGE_URI = stringPreferencesKey("profile_image_uri")
    }

    val userEmail: Flow<String?> = dataStore.data.map { it[USER_EMAIL] }
    val userPassword: Flow<String?> = dataStore.data.map { it[USER_PASSWORD] }
    val userName: Flow<String?> = dataStore.data.map { it[USER_NAME] }
    val currency: Flow<String?> = dataStore.data.map { it[CURRENCY] }
    val isDarkMode: Flow<Boolean> = dataStore.data.map { it[DARK_MODE] ?: false }
    val profileImageUri: Flow<String?> = dataStore.data.map { it[PROFILE_IMAGE_URI] }

    suspend fun saveData(key: androidx.datastore.preferences.core.Preferences.Key<String>, value: String) {
        dataStore.edit { it[key] = value }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { it[DARK_MODE] = enabled }
    }

    // Only clears the session info, keeps preferences like photo and theme
    suspend fun signOut() {
        dataStore.edit {
            it.remove(USER_NAME)
            it.remove(USER_EMAIL)
            it.remove(USER_PASSWORD)
        }
    }

    // Full wipe for Delete Account
    suspend fun clearAllData() {
        dataStore.edit { it.clear() }
    }
}
