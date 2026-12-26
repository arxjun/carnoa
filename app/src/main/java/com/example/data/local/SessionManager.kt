package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "carnoa_session")

class SessionManager(private val context: Context) {
    private val userIdKey = longPreferencesKey("active_user_id")

    val activeUserId: Flow<Long?> = context.sessionDataStore.data.map { prefs ->
        prefs[userIdKey]?.takeIf { it > 0L }
    }

    suspend fun saveActiveUserId(userId: Long) {
        context.sessionDataStore.edit { prefs ->
            prefs[userIdKey] = userId
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(userIdKey)
        }
    }
}
