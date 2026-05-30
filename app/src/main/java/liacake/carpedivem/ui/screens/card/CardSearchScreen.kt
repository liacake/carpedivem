package liacake.carpedivem.ui.screens.card

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import liacake.carpedivem.R
import liacake.carpedivem.data.model.YgoCard
import androidx.compose.material.icons.automirrored.filled.ViewList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardSearchScreen(
    onCardClick: (Long) -> Unit,
    initialType: String? = null,
    initialRace: String? = null,
    initialAttribute: String? = null,
    initialArchetype: String? = null,
    viewModel: CardSearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    var showFilterSheet by remember { mutableStateOf(false) }
    var isGridView by remember { mutableStateOf(false) }

    LaunchedEffect(initialType, initialRace, initialAttribute, initialArchetype) {
        viewModel.applyInitialFilters(initialType, initialRace, initialAttribute, initialArchetype)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.nav_cards)) },
                actions = {
                    IconButton(onClick = { isGridView = !isGridView }) {
                        Icon(
                            imageVector = if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                            contentDescription = if (isGridView) "Switch to List View" else "Switch to Grid View"
                        )
                    }
                    IconButton(onClick = { showFilterSheet = true }) {
                        Icon(Icons.Default.FilterList, contentDescription = stringResource(R.string.search_filter))
                    }
                    IconButton(onClick = { viewModel.syncCards() }) {
                        Icon(Icons.Default.Sync, contentDescription = stringResource(R.string.cache_sync_now))
                    }
                },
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
        ) {
            // Search bar
            SearchBar(
                query = state.query,
                onQueryChange = viewModel::onQueryChange,
                placeholder = stringResource(R.string.search_placeholder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            // Quick filters
            QuickFilterRow(
                selectedTypes = state.types,
                selectedAttributes = state.attributes,
                onToggleType = viewModel::toggleType,
                onToggleAttribute = viewModel::toggleAttribute,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            // Active filters chips
            FilterChipsRow(
                state = state,
                onClearFilters = viewModel::clearFilters,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            val noSearchActive = state.query.isBlank() && state.types.isEmpty() && 
                               state.races.isEmpty() && state.attributes.isEmpty() && 
                               state.archetype == null && state.level == null

            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(8.dp))
                            Text(stringResource(R.string.cache_syncing))
                        }
                    }
                }

                state.cacheEmpty -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.search_empty),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { viewModel.syncCards() }) {
                                Icon(Icons.Default.Sync, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.cache_sync_now))
                            }
                        }
                    }
                }

                state.error != null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.error!!,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = { viewModel.syncCards() }) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                }

                noSearchActive -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.search_prompt),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                state.cards.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.search_empty),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                else -> {
                    if (isGridView) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 110.dp),
                            contentPadding = PaddingValues(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(state.cards, key = { it.id }) { card ->
                                CardGridItem(card = card, onClick = { onCardClick(card.id) })
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(state.cards, key = { it.id }) { card ->
                                CardListItem(
                                    card = card,
                                    onClick = { onCardClick(card.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        FilterSheet(
            state = state,
            onDismiss = { showFilterSheet = false },
            onToggleType = viewModel::toggleType,
            onToggleRace = viewModel::toggleRace,
            onToggleAttribute = viewModel::toggleAttribute,
            onArchetypeChange = viewModel::onArchetypeChange,
            onLevelChange = viewModel::onLevelChange,
            onClearAll = viewModel::clearFilters
        )
    }
}

@Composable
private fun QuickFilterRow(
    selectedTypes: Set<String>,
    selectedAttributes: Set<String>,
    onToggleType: (String) -> Unit,
    onToggleAttribute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val quickFilters = remember {
        listOf(
            QuickFilterItem("DARK", "DARK", isAttribute = true, R.drawable.ic_attr_dark),
            QuickFilterItem("LIGHT", "LIGHT", isAttribute = true, R.drawable.ic_attr_light),
            QuickFilterItem("FIRE", "FIRE", isAttribute = true, R.drawable.ic_attr_fire),
            QuickFilterItem("WATER", "WATER", isAttribute = true, R.drawable.ic_attr_water),
            QuickFilterItem("EARTH", "EARTH", isAttribute = true, R.drawable.ic_attr_earth),
            QuickFilterItem("WIND", "WIND", isAttribute = true, R.drawable.ic_attr_wind),
            QuickFilterItem("Spell", "Spell Card", isAttribute = false, R.drawable.ic_type_spell),
            QuickFilterItem("Trap", "Trap Card", isAttribute = false, R.drawable.ic_type_trap),
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        quickFilters.forEach { filter ->
            val isSelected = if (filter.isAttribute) {
                selectedAttributes.contains(filter.value)
            } else {
                selectedTypes.contains(filter.value)
            }

            FilterChip(
                selected = isSelected,
                onClick = {
                    if (filter.isAttribute) onToggleAttribute(filter.value)
                    else onToggleType(filter.value)
                },
                label = { Text(filter.label) },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = filter.iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = Color.Unspecified
                    )
                }
            )
        }
    }
}

private data class QuickFilterItem(
    val label: String,
    val value: String,
    val isAttribute: Boolean,
    val iconRes: Int
)

@Composable
private fun FilterChipsRow(
    state: CardSearchUiState,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFilters = mutableListOf<String>()
    activeFilters.addAll(state.types)
    activeFilters.addAll(state.races)
    activeFilters.addAll(state.attributes)
    state.archetype?.let { activeFilters.add(it) }
    state.level?.let { activeFilters.add("Level $it") }

    if (activeFilters.isNotEmpty()) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${activeFilters.size} filters",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            activeFilters.take(2).forEach { filter ->
                SuggestionChip(
                    onClick = { },
                    label = { Text(filter) }
                )
            }
            if (activeFilters.size > 2) {
                Text(text = "...", style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onClearFilters) {
                Text(stringResource(R.string.filter_clear))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FilterSheet(
    state: CardSearchUiState,
    onDismiss: () -> Unit,
    onToggleType: (String) -> Unit,
    onToggleRace: (String) -> Unit,
    onToggleAttribute: (String) -> Unit,
    onArchetypeChange: (String?) -> Unit,
    onLevelChange: (Int?) -> Unit,
    onClearAll: () -> Unit,
) {
    val commonTypes = listOf(
        "Normal Monster", "Effect Monster", "Spell Card", "Trap Card", 
        "Fusion Monster", "Synchro Monster", "XYZ Monster", "Link Monster", 
        "Ritual Monster", "Pendulum Effect Monster"
    )
    val commonRaces = listOf(
        "Warrior", "Spellcaster", "Dragon", "Zombie", "Fiend", 
        "Machine", "Cyberse", "Beast", "Beast-Warrior", "Wyrm"
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(R.string.filter_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Archetype search
            OutlinedTextField(
                value = state.archetype ?: "",
                onValueChange = { onArchetypeChange(if (it.isBlank()) null else it) },
                label = { Text("Archetype") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    if (state.archetype != null) {
                        IconButton(onClick = { onArchetypeChange(null) }) {
                            Icon(Icons.Default.Clear, contentDescription = null)
                        }
                    }
                }
            )

            Spacer(Modifier.height(16.dp))

            FilterGroup(
                label = "Type",
                options = commonTypes,
                selected = state.types,
                onToggle = onToggleType
            )

            FilterGroup(
                label = "Race",
                options = commonRaces,
                selected = state.races,
                onToggle = onToggleRace
            )

            FilterGroup(
                label = "Attribute",
                options = listOf("LIGHT", "DARK", "WATER", "FIRE", "EARTH", "WIND", "DIVINE"),
                selected = state.attributes,
                onToggle = onToggleAttribute
            )

            FilterDropdown(
                label = stringResource(R.string.filter_level),
                selected = state.level?.toString(),
                options = (1..12).map { it.toString() },
                onSelect = { onLevelChange(it?.toIntOrNull()) }
            )

            Spacer(Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onClearAll) {
                    Text(stringResource(R.string.filter_clear))
                }
                Button(onClick = onDismiss) {
                    Text(stringResource(R.string.filter_apply))
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterGroup(
    label: String,
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = selected.contains(option),
                    onClick = { onToggle(option) },
                    label = { Text(option) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterDropdown(
    label: String,
    selected: String?,
    options: List<String>,
    onSelect: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = selected ?: stringResource(R.string.filter_all),
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.filter_all)) },
                    onClick = {
                        onSelect(null)
                        expanded = false
                    }
                )
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = null)
                }
            }
        },
        singleLine = true,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            focusManager.clearFocus()
        }),
    )
}

@Composable
private fun CardListItem(
    card: YgoCard,
    onClick: () -> Unit,
) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            val imageUrl = card.cardImages.firstOrNull()?.imageUrlSmall
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(48.dp)
                    .aspectRatio(0.71f)
            )
        },
        headlineContent = {
            Text(
                text = card.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        supportingContent = {
            Column {
                val details = listOfNotNull(
                    card.attribute,
                    "${card.type} / ${card.race}"
                ).joinToString(" | ")
                Text(
                    text = details,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    card.level?.let { Text("Lvl $it", style = MaterialTheme.typography.labelSmall) }
                    card.atk?.let { Text("ATK $it", style = MaterialTheme.typography.labelSmall) }
                    card.def?.let { Text("DEF $it", style = MaterialTheme.typography.labelSmall) }
                    card.linkVal?.let { Text("LINK $it", style = MaterialTheme.typography.labelSmall) }
                }
            }
        }
    )
    HorizontalDivider(thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
}

@Composable
private fun CardGridItem(
    card: YgoCard,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .aspectRatio(0.71f)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        val imageUrl = card.cardImages.firstOrNull()?.imageUrlSmall
        AsyncImage(
            model = imageUrl,
            contentDescription = card.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
