package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "campuspulse_prefs")

data class AppSessionPreferences(
    val loggedInUserId: String? = null,
    val rememberMe: Boolean = true,
    val rememberedIdentifier: String = "",
    val darkMode: Boolean = false,
    val offlineModeOverride: Boolean = false,
    val lastSyncedAt: Long = 0L,
    val managedClassesCsv: String? = null
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val REMEMBERED_IDENTIFIER = stringPreferencesKey("remembered_identifier")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val OFFLINE_OVERRIDE = booleanPreferencesKey("offline_mode_override")
        val LAST_SYNCED_AT = longPreferencesKey("last_synced_at")
        val MANAGED_CLASSES_CSV = stringPreferencesKey("managed_classes_csv")
    }

    val preferencesFlow: Flow<AppSessionPreferences> = context.sessionDataStore.data.map { prefs ->
        AppSessionPreferences(
            loggedInUserId = prefs[Keys.LOGGED_IN_USER_ID]?.takeIf { it.isNotBlank() },
            rememberMe = prefs[Keys.REMEMBER_ME] ?: true,
            rememberedIdentifier = prefs[Keys.REMEMBERED_IDENTIFIER] ?: "",
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            offlineModeOverride = prefs[Keys.OFFLINE_OVERRIDE] ?: false,
            lastSyncedAt = prefs[Keys.LAST_SYNCED_AT] ?: 0L,
            managedClassesCsv = prefs[Keys.MANAGED_CLASSES_CSV]
        )
    }

    suspend fun saveLoginSession(userId: String, identifier: String, rememberMe: Boolean) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.LOGGED_IN_USER_ID] = userId
            prefs[Keys.REMEMBER_ME] = rememberMe
            if (rememberMe) {
                prefs[Keys.REMEMBERED_IDENTIFIER] = identifier
            } else {
                prefs.remove(Keys.REMEMBERED_IDENTIFIER)
            }
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(Keys.LOGGED_IN_USER_ID)
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun setOfflineOverride(offline: Boolean) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.OFFLINE_OVERRIDE] = offline
        }
    }

    suspend fun updateLastSyncedAt(timestamp: Long) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.LAST_SYNCED_AT] = timestamp
        }
    }

    suspend fun saveManagedClasses(classes: List<String>) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.MANAGED_CLASSES_CSV] = classes.joinToString("|")
        }
    }
}
