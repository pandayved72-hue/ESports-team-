package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "esports_session_prefs")

/**
 * Stores only the active local user session ID (never passwords, UPI PINs, or OTPs).
 */
class SessionStore(private val context: Context) {
    private val keyActiveUserId = longPreferencesKey("active_user_id")

    val activeUserIdFlow: Flow<Long?> = context.sessionDataStore.data.map { prefs ->
        val id = prefs[keyActiveUserId] ?: -1L
        if (id > 0L) id else null
    }

    suspend fun setActiveUserId(userId: Long?) {
        context.sessionDataStore.edit { prefs ->
            if (userId == null || userId <= 0L) {
                prefs.remove(keyActiveUserId)
            } else {
                prefs[keyActiveUserId] = userId
            }
        }
    }
}
