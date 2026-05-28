package liacake.carpedivem.worker

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.hilt.work.HiltWorker
import androidx.work.*
import liacake.carpedivem.data.repository.CardRepository
import liacake.carpedivem.data.repository.Result
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

@HiltWorker
class CardSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val cardRepository: CardRepository,
    private val dataStore: DataStore<Preferences>,
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        private val KEY_LAST_SYNC = longPreferencesKey("last_sync_ms")
        private const val COOLDOWN_MS = 15 * 60 * 1000L  // 15 minutes
        const val WORK_NAME = "card_sync"

        fun enqueue(context: Context) {
            val request = OneTimeWorkRequestBuilder<CardSyncWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.KEEP, request)
        }

        fun schedulePeriodicSync(context: Context) {
            val request = PeriodicWorkRequestBuilder<CardSyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    "${WORK_NAME}_periodic",
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
        }
    }

    override suspend fun doWork(): Result {
        val prefs = dataStore.data.first()
        val lastSync = prefs[KEY_LAST_SYNC] ?: 0L
        val now = System.currentTimeMillis()

        if (now - lastSync < COOLDOWN_MS) {
            return Result.success() // Still within cooldown
        }

        return when (cardRepository.syncAllCards()) {
            is liacake.carpedivem.data.repository.Result.Success -> {
                dataStore.edit { it[KEY_LAST_SYNC] = now }
                Result.success()
            }
            is liacake.carpedivem.data.repository.Result.Error -> Result.retry()
            else -> Result.retry()
        }
    }
}
