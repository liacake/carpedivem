package liacake.carpedivem.ui.screens.card

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import liacake.carpedivem.R
import liacake.carpedivem.data.db.DeckEntity
import liacake.carpedivem.data.model.YgoCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailScreen(
    cardId: Long,
    onBack: () -> Unit,
    onSearchFilter: (type: String?, race: String?, attribute: String?, archetype: String?) -> Unit,
    viewModel: CardDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(cardId) { viewModel.loadCard(cardId) }

    LaunchedEffect(state.addResult) {
        state.addResult?.let { success ->
            if (success) {
                snackbarHostState.showSnackbar("Card added to deck")
            } else {
                snackbarHostState.showSnackbar("Limit reached (max 3 copies)")
            }
            viewModel.clearAddResult()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(state.card?.name ?: stringResource(R.string.card_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    state.card?.let {
                        IconButton(onClick = { viewModel.showDeckPicker() }) {
                            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.card_add_to_deck))
                        }
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            state.error != null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { Text(state.error!!, color = MaterialTheme.colorScheme.error) }

            state.card != null -> CardDetailContent(
                card = state.card!!,
                onFilterClick = onSearchFilter,
                modifier = Modifier.padding(padding),
            )
        }
    }

    if (state.showDeckPicker) {
        DeckPickerDialog(
            decks = state.decks,
            isExtraDeckMonster = state.card?.let { isExtraDeckMonster(it) } ?: false,
            onDismiss = viewModel::dismissDeckPicker,
            onSelect = { deckId, zone, quantity -> 
                viewModel.addToDeck(deckId, zone, quantity) 
            },
            onCreateAndSelect = { name, zone, quantity ->
                viewModel.createDeckAndAddCard(name, zone, quantity)
            }
        )
    }
}

private fun isExtraDeckMonster(card: YgoCard): Boolean {
    val type = card.type.lowercase()
    return type.contains("fusion") || type.contains("synchro") || 
           type.contains("xyz") || type.contains("link")
}

@Composable
private fun DeckPickerDialog(
    decks: List<DeckEntity>,
    isExtraDeckMonster: Boolean,
    onDismiss: () -> Unit,
    onSelect: (Long, String, Int) -> Unit,
    onCreateAndSelect: (String, String, Int) -> Unit,
) {
    var selectedDeckId by remember { mutableStateOf<Long?>(decks.firstOrNull()?.id) }
    var newDeckName by remember { mutableStateOf("") }
    var isSideDeck by remember { mutableStateOf(false) }
    var quantity by remember { mutableIntStateOf(1) }

    val zone = if (isSideDeck) "side" else if (isExtraDeckMonster) "extra" else "main"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to Deck") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Quantity Control
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = { if (quantity > 1) quantity-- }) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                    }
                    Text(
                        text = quantity.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    IconButton(onClick = { if (quantity < 3) quantity++ }) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                }

                // Side Deck Checkbox
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(checked = isSideDeck, onCheckedChange = { isSideDeck = it })
                    Text("Add to Side Deck", modifier = Modifier.padding(start = 8.dp))
                }

                HorizontalDivider()

                Text("Select Deck", style = MaterialTheme.typography.labelMedium)
                Column(
                    modifier = Modifier
                        .heightIn(max = 200.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    decks.forEach { deck ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { 
                                    selectedDeckId = deck.id
                                    newDeckName = ""
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = selectedDeckId == deck.id && newDeckName.isEmpty(),
                                onClick = { 
                                    selectedDeckId = deck.id
                                    newDeckName = ""
                                }
                            )
                            Text(deck.name, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = newDeckName,
                    onValueChange = { 
                        newDeckName = it
                        if (it.isNotEmpty()) selectedDeckId = null
                    },
                    label = { Text("Or create new deck") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = selectedDeckId != null || newDeckName.isNotBlank(),
                onClick = {
                    if (newDeckName.isNotBlank()) {
                        onCreateAndSelect(newDeckName, zone, quantity)
                    } else {
                        selectedDeckId?.let { onSelect(it, zone, quantity) }
                    }
                }
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun CardDetailContent(
    card: YgoCard, 
    onFilterClick: (String?, String?, String?, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentImageIndex by remember(card.id) { mutableIntStateOf(0) }
    val images = card.cardImages

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // ... Card image ...
        // Card image with arrows
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (images.size > 1) {
                IconButton(
                    onClick = {
                        currentImageIndex = (currentImageIndex - 1 + images.size) % images.size
                    }
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.card_previous_art)
                    )
                }
            }

            val imageUrl = images.getOrNull(currentImageIndex)?.imageUrl
            AsyncImage(
                model = imageUrl,
                contentDescription = card.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(300.dp)
                    .aspectRatio(0.71f),
            )

            if (images.size > 1) {
                IconButton(
                    onClick = {
                        currentImageIndex = (currentImageIndex + 1) % images.size
                    }
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = stringResource(R.string.card_next_art)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Card name
        Text(
            text = card.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        Spacer(Modifier.height(4.dp))

        // Type + Race badge row
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SuggestionChip(
                onClick = { onFilterClick(card.type, null, null, null) }, 
                label = { Text(card.type) }
            )
            SuggestionChip(
                onClick = { onFilterClick(null, card.race, null, null) }, 
                label = { Text(card.race) }
            )
            card.attribute?.let { attr ->
                SuggestionChip(
                    onClick = { onFilterClick(null, null, attr, null) }, 
                    label = { Text(attr) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Stats row ...

        // Stats row (ATK/DEF or Level)
        if (card.atk != null || card.def != null || card.level != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(vertical = 4.dp),
            ) {
                card.level?.let { StatChip(stringResource(R.string.card_level), it.toString()) }
                card.atk?.let { StatChip(stringResource(R.string.card_atk), it.toString()) }
                card.def?.let { StatChip(stringResource(R.string.card_def), it.toString()) }
                card.linkVal?.let { StatChip("LINK", it.toString()) }
                card.scale?.let { StatChip("Scale", it.toString()) }
            }
        }

        card.archetype?.let { arch ->
            TextButton(
                onClick = { onFilterClick(null, null, null, arch) },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "${stringResource(R.string.card_archetype)}: $arch",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Description
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                text = card.desc,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp),
            )
        }

        // Banlist info
        card.banlistInfo?.let { ban ->
            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Banlist",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                ban.banTcg?.let { BanChip("TCG: $it") }
                ban.banOcg?.let { BanChip("OCG: $it") }
                ban.banGoat?.let { BanChip("GOAT: $it") }
            }
        }

        // Card sets
        if (!card.cardSets.isNullOrEmpty()) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.card_sets),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )
            card.cardSets.take(5).forEach { set ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(set.setName, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Text(set.setRarity, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        // Prices
        card.cardPrices?.firstOrNull()?.let { price ->
            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.card_prices),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )
            PriceRow("TCGPlayer", price.tcgplayerPrice)
            PriceRow("CardMarket", price.cardmarketPrice)
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun StatChip(label: String, value: String) {
    ElevatedCard {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun BanChip(text: String) {
    AssistChip(
        onClick = {},
        label = { Text(text, style = MaterialTheme.typography.labelSmall) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            labelColor = MaterialTheme.colorScheme.onErrorContainer,
        )
    )
}

@Composable
private fun PriceRow(label: String, price: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text("$$price", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}
