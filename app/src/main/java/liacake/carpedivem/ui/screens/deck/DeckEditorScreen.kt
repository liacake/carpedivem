package liacake.carpedivem.ui.screens.deck

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
    onCardClick: (Long) -> Unit,
    viewModel: DeckEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    var showClearConfirm by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var isGridView by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(deckId) { viewModel.loadDeck(deckId) }

    // File pickers
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        uri?.let {
            val ydk = state.ydkExport ?: return@let
            context.contentResolver.openOutputStream(it)?.use { stream ->
                stream.write(ydk.toByteArray())
            }
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        uri?.let {
            context.contentResolver.openInputStream(it)?.use { stream ->
                val ydk = stream.bufferedReader().readText()
                viewModel.importYdk(ydk)
                showImportDialog = false
            }
        }
    }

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
            },
            dismissButton = {
                TextButton(onClick = { createDocumentLauncher.launch("${state.deck?.name ?: "deck"}.ydk") }) {
                    Text("Save to File")
                }
            }
        )
    }

    if (showImportDialog) {
        YdkImportDialog(
            onImport = { viewModel.importYdk(it) },
            onFilePick = { openDocumentLauncher.launch("*/*") }, // YDK is usually text
            onDismiss = { showImportDialog = false }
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

    if (showRenameDialog) {
        RenameDeckDialog(
            currentName = state.deck?.name ?: "",
            onConfirm = { 
                viewModel.renameDeck(it)
                showRenameDialog = false
            },
            onDismiss = { showRenameDialog = false }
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
                    IconButton(onClick = { showRenameDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Rename Deck")
                    }
                    IconButton(onClick = viewModel::toggleSort) {
                        Icon(
                            Icons.Default.Sort,
                            contentDescription = "Sort Deck",
                            tint = if (state.isSorted) MaterialTheme.colorScheme.primary else LocalContentColor.current
                        )
                    }
                    IconButton(onClick = { isGridView = !isGridView }) {
                        Icon(
                            if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                            contentDescription = if (isGridView) "List View" else "Grid View"
                        )
                    }
                    IconButton(onClick = { showClearConfirm = true }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear Deck")
                    }
                    IconButton(onClick = { showImportDialog = true }) {
                        Icon(Icons.Default.Download, contentDescription = "Import YDK")
                    }
                    IconButton(onClick = viewModel::exportYdk) {
                        Icon(Icons.Default.Upload, contentDescription = stringResource(R.string.deck_export_ydk))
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
            if (isGridView) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 80.dp),
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        DeckZoneHeader(
                            title = stringResource(R.string.deck_main),
                            count = state.mainDeck.sumOf { it.first.quantity },
                        )
                    }
                    items(state.mainDeck, key = { "grid_main_${it.first.id}" }) { (entity, card) ->
                        DeckCardGridItem(
                            card = card,
                            quantity = entity.quantity,
                            onClick = { card?.let { onCardClick(it.id) } }
                        )
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        DeckZoneHeader(
                            title = stringResource(R.string.deck_extra),
                            count = state.extraDeck.sumOf { it.first.quantity },
                        )
                    }
                    items(state.extraDeck, key = { "grid_extra_${it.first.id}" }) { (entity, card) ->
                        DeckCardGridItem(
                            card = card,
                            quantity = entity.quantity,
                            onClick = { card?.let { onCardClick(it.id) } }
                        )
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        DeckZoneHeader(
                            title = stringResource(R.string.deck_side),
                            count = state.sideDeck.sumOf { it.first.quantity },
                        )
                    }
                    items(state.sideDeck, key = { "grid_side_${it.first.id}" }) { (entity, card) ->
                        DeckCardGridItem(
                            card = card,
                            quantity = entity.quantity,
                            onClick = { card?.let { onCardClick(it.id) } }
                        )
                    }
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
                            onUpdateQuantity = { delta -> viewModel.updateQuantity(entity, delta) },
                            onClick = { card?.let { onCardClick(it.id) } }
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
                            onUpdateQuantity = { delta -> viewModel.updateQuantity(entity, delta) },
                            onClick = { card?.let { onCardClick(it.id) } }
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
                            onUpdateQuantity = { delta -> viewModel.updateQuantity(entity, delta) },
                            onClick = { card?.let { onCardClick(it.id) } }
                        )
                    }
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
    onClick: () -> Unit,
) {
    val backgroundColor = card?.let { getCardBackgroundColor(it.frameType) } ?: Color.Transparent
    val isDark = card?.frameType?.lowercase() == "xyz"
    val contentColor = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface

    ListItem(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = backgroundColor.copy(alpha = 0.3f)),
        headlineContent = { 
            Text(
                card?.name ?: entity.cardId.toString(),
                color = contentColor
            ) 
        },
        supportingContent = card?.let { 
            { 
                Text(
                    "${it.type} / ${it.race}",
                    color = contentColor.copy(alpha = 0.7f)
                ) 
            } 
        },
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
                    Icon(
                        Icons.Default.Remove, 
                        contentDescription = "Decrease",
                        tint = contentColor
                    )
                }
                Text(
                    "×${entity.quantity}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 4.dp),
                    color = contentColor
                )
                IconButton(onClick = { onUpdateQuantity(1) }) {
                    Icon(
                        Icons.Default.Add, 
                        contentDescription = "Increase",
                        tint = contentColor
                    )
                }
            }
        }
    )
    HorizontalDivider(thickness = 0.5.dp)
}

@Composable
private fun DeckCardGridItem(
    card: YgoCard?,
    quantity: Int,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .aspectRatio(0.71f)
            .clickable(onClick = onClick)
    ) {
        val imageUrl = card?.cardImages?.firstOrNull()?.imageUrlSmall
        AsyncImage(
            model = imageUrl,
            contentDescription = card?.name,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )
        // Quantity badge
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RectangleShape,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Text(
                text = "x$quantity",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

private fun getCardBackgroundColor(frameType: String): Color {
    return when (frameType.lowercase()) {
        "normal" -> Color(0xFFFDE68A)
        "effect" -> Color(0xFFFDBA74)
        "spell" -> Color(0xFF99F6E4)
        "trap" -> Color(0xFFF9A8D4)
        "xyz" -> Color(0xFF1F2937)
        "synchro" -> Color(0xFFF3F4F6)
        "fusion" -> Color(0xFFDDD6FE)
        "link" -> Color(0xFF93C5FD)
        "ritual" -> Color(0xFFBFDBFE)
        else -> Color.Transparent
    }
}

// Needed for the SelectionContainer import
@Composable
private fun RenameDeckDialog(
    currentName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename Deck") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.deck_name_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }, enabled = name.isNotBlank() && name != currentName) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun YdkImportDialog(
    onImport: (String) -> Unit,
    onFilePick: () -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import YDK") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("YDK Data") },
                    placeholder = { Text("#main\n12345678\n...") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 8
                )
                Button(onClick = onFilePick, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Load from File")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onImport(text); onDismiss() },
                enabled = text.isNotBlank()
            ) { Text("Import") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun SelectionContainer(content: @Composable () -> Unit) {
    androidx.compose.foundation.text.selection.SelectionContainer(content = content)
}
