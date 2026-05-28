package liacake.carpedivem.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import liacake.carpedivem.R
import liacake.carpedivem.data.SyncState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_sync_header),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            SyncCooldownSection(
                selectedCooldown = state.syncCooldownMs,
                onCooldownSelected = viewModel::updateSyncCooldown
            )

            HorizontalDivider()

            SyncStatusSection(
                lastSyncTime = state.lastSyncTime,
                syncState = state.syncState,
                onSyncNow = viewModel::syncNow
            )
        }
    }
}

@Composable
fun SyncCooldownSection(
    selectedCooldown: Long,
    onCooldownSelected: (Long) -> Unit
) {
    val options = listOf(
        0L to stringResource(R.string.sync_cooldown_0),
        900000L to stringResource(R.string.sync_cooldown_15m),
        1800000L to stringResource(R.string.sync_cooldown_30m),
        3600000L to stringResource(R.string.sync_cooldown_1h),
        21600000L to stringResource(R.string.sync_cooldown_6h),
        86400000L to stringResource(R.string.sync_cooldown_1d)
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.settings_sync_cooldown),
            style = MaterialTheme.typography.bodyLarge
        )
        
        options.forEach { (ms, label) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedCooldown == ms,
                    onClick = { onCooldownSelected(ms) }
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
fun SyncStatusSection(
    lastSyncTime: Long,
    syncState: SyncState,
    onSyncNow: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }
    val lastSyncText = if (lastSyncTime > 0) {
        stringResource(R.string.settings_sync_last_time, dateFormat.format(Date(lastSyncTime)))
    } else {
        stringResource(R.string.settings_sync_never)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = lastSyncText, style = MaterialTheme.typography.bodyMedium)

        if (syncState.isSyncing) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { if (syncState.total > 0) syncState.progress.toFloat() / syncState.total else 0f },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.settings_sync_progress, syncState.progress, syncState.total),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        } else {
            Button(
                onClick = onSyncNow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Sync, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.settings_sync_now))
            }
        }

        if (syncState.error != null) {
            Text(
                text = syncState.error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
