package liacake.carpedivem.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import liacake.carpedivem.data.PreferenceManager
import liacake.carpedivem.data.SyncManager
import liacake.carpedivem.data.SyncState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val preferenceManager: PreferenceManager,
    private val syncManager: SyncManager
) : ViewModel() {

    val syncState: StateFlow<SyncState> = syncManager.syncState

    init {
        checkAutoSync()
    }

    private fun checkAutoSync() {
        viewModelScope.launch {
            val lastSync = preferenceManager.lastSyncTime.first()
            val cooldown = preferenceManager.syncCooldown.first()
            val now = System.currentTimeMillis()

            if (now - lastSync > cooldown) {
                syncManager.performSync()
            }
        }
    }
}
