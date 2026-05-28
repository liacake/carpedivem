package liacake.carpedivem.data

import liacake.carpedivem.data.repository.CardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class SyncState(
    val isSyncing: Boolean = false,
    val progress: Int = 0,
    val total: Int = 0,
    val error: String? = null
)

@Singleton
class SyncManager @Inject constructor(
    private val cardRepository: CardRepository,
    private val preferenceManager: PreferenceManager
) {
    private val _syncState = MutableStateFlow(SyncState())
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    suspend fun performSync() {
        if (_syncState.value.isSyncing) return
        
        _syncState.value = SyncState(isSyncing = true)
        
        val result = cardRepository.syncAllCards { progress, total ->
            _syncState.value = _syncState.value.copy(progress = progress, total = total)
        }
        
        if (result is liacake.carpedivem.data.repository.Result.Success) {
            preferenceManager.updateLastSyncTime(System.currentTimeMillis())
            _syncState.value = SyncState(isSyncing = false)
        } else if (result is liacake.carpedivem.data.repository.Result.Error) {
            _syncState.value = SyncState(isSyncing = false, error = result.message)
        }
    }
}
