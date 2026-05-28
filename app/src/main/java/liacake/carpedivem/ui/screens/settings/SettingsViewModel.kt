package liacake.carpedivem.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import liacake.carpedivem.data.PreferenceManager
import liacake.carpedivem.data.SyncManager
import liacake.carpedivem.data.SyncState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val syncCooldownMs: Long = 86400000L,
    val lastSyncTime: Long = 0L,
    val syncState: SyncState = SyncState()
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferenceManager: PreferenceManager,
    private val syncManager: SyncManager
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        preferenceManager.syncCooldown,
        preferenceManager.lastSyncTime,
        syncManager.syncState
    ) { cooldown, lastSync, syncState ->
        SettingsUiState(
            syncCooldownMs = cooldown,
            lastSyncTime = lastSync,
            syncState = syncState
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun updateSyncCooldown(cooldownMs: Long) {
        viewModelScope.launch {
            preferenceManager.updateSyncCooldown(cooldownMs)
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            syncManager.performSync()
        }
    }
}
