package liacake.carpedivem.ui.screens.deck

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import liacake.carpedivem.R
import liacake.carpedivem.data.db.DeckCardEntity
import liacake.carpedivem.data.model.YgoCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckEditorScreen(
    deckId: Long,
    onBack: () -> Unit,
    onSearchCard: () -> Unit,
    viewModel: DeckEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    var showClearConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(deckId) { viewModel.loadDeck(deckId) }

    // YDK export dialog
    state.ydkExport?.let { ydk ->
        AlertDialog(
            onDismissRequest = viewModel::clearYdkExport,
            title = { Text(stringResource(R.string.deck_export_ydk)) },
            text = {
                SelectionContainer {
                    Text(ydk, style = MaterialTheme.typography.bodySmall, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::clearYdkExport) { Text(stringResource(R.string.close)) }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear Deck") },
            text = { Text("Are you sure you want to remove all cards from this deck?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearDeck()
                    showClearConfirm = false
                }) { Text("Clear", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.deck?.name ?: stringResource(R.string.deck_editor_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = { showClearConfirm = true }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear Deck")
                    }
                    IconButton(onClick = viewModel::exportYdk) {
                        Icon(Icons.Default.IosShare, contentDescription = stringResource(R.string.deck_export_ydk))
                    }
                    IconButton(onClick = onSearchCard) {
                        Icon(Icons.Default.Search, contentDescription = stringResource(R.string.nav_cards))
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(bottom = 80.dp),
            ) {
                item {
                    DeckZoneHeader(
                        title = stringResource(R.string.deck_main),
                        count = state.mainDeck.sumOf { it.first.quantity },
                    )
                }
                items(state.mainDeck, key = { it.first.id }) { (entity, card) ->
                    DeckCardRow(
                        entity = entity,
                        card = card,
                        onUpdateQuantity = { delta -> viewModel.updateQuantity(entity, delta) }
                    )
                }

                item {
                    DeckZoneHeader(
                        title = stringResource(R.string.deck_extra),
                        count = state.extraDeck.sumOf { it.first.quantity },
                    )
                }
                items(state.extraDeck, key = { it.first.id }) { (entity, card) ->
                    DeckCardRow(
                        entity = entity,
                        card = card,
                        onUpdateQuantity = { delta -> viewModel.updateQuantity(entity, delta) }
                    )
                }

                item {
                    DeckZoneHeader(
                        title = stringResource(R.string.deck_side),
                        count = state.sideDeck.sumOf { it.first.quantity },
                    )
                }
                items(state.sideDeck, key = { it.first.id }) { (entity, card) ->
                    DeckCardRow(
                        entity = entity,
                        card = card,
                        onUpdateQuantity = { delta -> viewModel.updateQuantity(entity, delta) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DeckZoneHeader(title: String, count: Int) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(R.string.deck_cards_count, count),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun DeckCardRow(
    entity: DeckCardEntity,
    card: YgoCard?,
    onUpdateQuantity: (Int) -> Unit,
) {
    ListItem(
        headlineContent = { Text(card?.name ?: entity.cardId.toString()) },
        supportingContent = card?.let { { Text("${it.type} / ${it.race}") } },
        leadingContent = {
            val imageUrl = card?.cardImages?.firstOrNull()?.imageUrlCropped
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(40.dp),
            )
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onUpdateQuantity(-1) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease")
                }
                Text(
                    "×${entity.quantity}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                IconButton(onClick = { onUpdateQuantity(1) }) {
                    Icon(Icons.Default.Add, contentDescription = "Increase")
                }
            }
        }
    )
    HorizontalDivider(thickness = 0.5.dp)
}

// Needed for the SelectionContainer import
@Composable
private fun SelectionContainer(content: @Composable () -> Unit) {
    androidx.compose.foundation.text.selection.SelectionContainer(content = content)
}
