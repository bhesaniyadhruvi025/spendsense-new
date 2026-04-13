package utils

import android.content.Context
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
        
        // Deprecated or kept for migration if needed
        val USER_PIN = stringPreferencesKey("user_pin")
        val USER_NAME = stringPreferencesKey("user_name")
        val INCOME_RANGE = stringPreferencesKey("income_range")
    }

    val userEmail: Flow<String?> = dataStore.data.map { it[USER_EMAIL] }
    val userPassword: Flow<String?> = dataStore.data.map { it[USER_PASSWORD] }
    val userName: Flow<String?> = dataStore.data.map { it[USER_NAME] }
    val currency: Flow<String?> = dataStore.data.map { it[CURRENCY] }

    suspend fun saveData(key: androidx.datastore.preferences.core.Preferences.Key<String>, value: String) {
        dataStore.edit { it[key] = value }
    }
}
