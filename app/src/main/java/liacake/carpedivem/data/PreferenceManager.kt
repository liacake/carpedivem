package liacake.carpedivem.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferenceManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val SYNC_COOLDOWN_MS = longPreferencesKey("sync_cooldown_ms")
        val LAST_SYNC_TIME = longPreferencesKey("last_sync_time")
    }

    val syncCooldown: Flow<Long> = dataStore.data.map { preferences ->
        preferences[Keys.SYNC_COOLDOWN_MS] ?: 86400000L // Default 1 day
    }

    val lastSyncTime: Flow<Long> = dataStore.data.map { preferences ->
        preferences[Keys.LAST_SYNC_TIME] ?: 0L
    }

    suspend fun updateSyncCooldown(cooldownMs: Long) {
        dataStore.edit { preferences ->
            preferences[Keys.SYNC_COOLDOWN_MS] = cooldownMs
        }
    }

    suspend fun updateLastSyncTime(timeMs: Long) {
        dataStore.edit { preferences ->
            preferences[Keys.LAST_SYNC_TIME] = timeMs
        }
    }
}
