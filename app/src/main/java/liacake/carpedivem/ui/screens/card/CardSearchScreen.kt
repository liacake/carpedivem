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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import liacake.carpedivem.R
import liacake.carpedivem.data.model.YgoCard
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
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

            // Active filters chips
            FilterChipsRow(
                state = state,
                onClearFilters = viewModel::clearFilters,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            val noSearchActive = state.query.isBlank() && state.category == null && 
                               state.frameTypes.isEmpty() && state.races.isEmpty() && 
                               state.attributes.isEmpty() && state.archetype == null && 
                               state.level == null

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
                            text = "Enter card name or use filters to search",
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
            onCategoryChange = viewModel::onCategoryChange,
            onToggleFrameType = viewModel::toggleFrameType,
            onToggleRace = viewModel::toggleRace,
            onToggleAttribute = viewModel::toggleAttribute,
            onArchetypeChange = viewModel::onArchetypeChange,
            onLevelChange = viewModel::onLevelChange,
            onSortFieldChange = viewModel::onSortFieldChange,
            onSortOrderChange = viewModel::onSortOrderChange,
            onClearAll = viewModel::clearFilters
        )
    }
}

@Composable
private fun FilterChipsRow(
    state: CardSearchUiState,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFilters = mutableListOf<String>()
    state.category?.let { activeFilters.add(it) }
    activeFilters.addAll(state.frameTypes)
    activeFilters.addAll(state.races)
    activeFilters.addAll(state.attributes)
    state.archetype?.let { activeFilters.add(it) }
    state.level?.let { activeFilters.add("Lvl/Rnk/Link $it") }
    if (state.sortField != SortField.NAME || state.sortOrder != SortOrder.ASC) {
        val dir = if (state.sortOrder == SortOrder.ASC) "↑" else "↓"
        activeFilters.add("${state.sortField.name.lowercase().replaceFirstChar { it.uppercase() }} $dir")
    }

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
    onCategoryChange: (String?) -> Unit,
    onToggleFrameType: (String) -> Unit,
    onToggleRace: (String) -> Unit,
    onToggleAttribute: (String) -> Unit,
    onArchetypeChange: (String?) -> Unit,
    onLevelChange: (Int?) -> Unit,
    onSortFieldChange: (SortField) -> Unit,
    onSortOrderChange: (SortOrder) -> Unit,
    onClearAll: () -> Unit,
) {
    var showArchetypeDialog by remember { mutableStateOf(false) }

    val monsterRaces = remember {
        listOf(
            "Aqua", "Beast", "Beast-Warrior", "Cyberse", "Dinosaur",
            "Divine-Beast", "Dragon", "Fairy", "Fiend", "Fish", "Insect", 
            "Machine", "Plant", "Psychic", "Pyro", "Reptile", "Rock", 
            "Sea Serpent", "Spellcaster", "Thunder", "Warrior", "Winged Beast", 
            "Wyrm", "Zombie"
        )
    }
    val monsterMechanics = remember {
        mapOf(
            "Normal" to "normal",
            "Effect" to "effect",
            "Fusion" to "fusion",
            "Synchro" to "synchro",
            "XYZ" to "xyz",
            "Link" to "link",
            "Ritual" to "ritual"
        )
    }
    val spellSubtypes = remember { listOf("Normal", "Quick-Play", "Continuous", "Equip", "Field", "Ritual") }
    val trapSubtypes = remember { listOf("Normal", "Continuous", "Counter") }

    // Sort fields available per category
    val sortFields: List<SortField> = remember(state.category) {
        if (state.category == "Monster")
            listOf(SortField.NAME, SortField.ATK, SortField.DEF, SortField.LEVEL)
        else
            listOf(SortField.NAME)
    }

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

            // Category Chips (3 options)
            Text(text = "Category", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Monster", "Spell", "Trap").forEach { cat ->
                    FilterChip(
                        selected = state.category == cat,
                        onClick = { onCategoryChange(if (state.category == cat) null else cat) },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Sort controls
            Text(text = "Sort by", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                sortFields.forEach { field ->
                    FilterChip(
                        selected = state.sortField == field,
                        onClick = { onSortFieldChange(field) },
                        label = {
                            Text(
                                when (field) {
                                    SortField.NAME  -> "Name"
                                    SortField.ATK   -> "ATK"
                                    SortField.DEF   -> "DEF"
                                    SortField.LEVEL -> "Level"
                                }
                            )
                        }
                    )
                }
                // ASC / DESC toggle – only meaningful for non-Name fields
                if (state.sortField != SortField.NAME) {
                    Spacer(Modifier.weight(1f))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        listOf(SortOrder.ASC to "↑ Asc", SortOrder.DESC to "↓ Desc").forEach { (order, label) ->
                            FilterChip(
                                selected = state.sortOrder == order,
                                onClick = { onSortOrderChange(order) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Archetype selection
            OutlinedCard(
                onClick = { showArchetypeDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.archetype ?: "Select Archetype",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    if (state.archetype != null) {
                        IconButton(onClick = { onArchetypeChange(null) }) {
                            Icon(Icons.Default.Clear, contentDescription = null)
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(Modifier.height(16.dp))

            // Conditional Filters based on Category
            when (state.category) {
                "Monster" -> {
                    FilterGroup(
                        label = "Mechanics", 
                        options = monsterMechanics.keys.toList(), 
                        selected = monsterMechanics.filter { it.value in state.frameTypes }.keys, 
                        onToggle = { monsterMechanics[it]?.let { ft -> onToggleFrameType(ft) } }
                    )
                    FilterGroup(label = "Race", options = monsterRaces, selected = state.races, onToggle = onToggleRace)
                    FilterGroup(label = "Attribute", options = listOf("LIGHT", "DARK", "WATER", "FIRE", "EARTH", "WIND", "DIVINE"), selected = state.attributes, onToggle = onToggleAttribute)
                    
                    FilterDropdown(
                        label = "Level / Rank / Link rating",
                        selected = state.level?.toString(),
                        options = (1..12).map { it.toString() },
                        onSelect = { onLevelChange(it?.toIntOrNull()) }
                    )
                }
                "Spell" -> {
                    FilterGroup(label = "Spell Type", options = spellSubtypes, selected = state.races, onToggle = onToggleRace)
                }
                "Trap" -> {
                    FilterGroup(label = "Trap Type", options = trapSubtypes, selected = state.races, onToggle = onToggleRace)
                }
            }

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

    if (showArchetypeDialog) {
        ArchetypeSelectionDialog(
            archetypes = state.archetypeList,
            onDismiss = { showArchetypeDialog = false },
            onSelect = { 
                onArchetypeChange(it)
                showArchetypeDialog = false
            }
        )
    }
}

@Composable
private fun ArchetypeSelectionDialog(
    archetypes: List<String>,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredList = remember(searchQuery, archetypes) {
        if (searchQuery.isBlank()) archetypes
        else archetypes.filter { it.contains(searchQuery, ignoreCase = true) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Select Archetype",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Filter archetypes...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )

                Spacer(Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredList) { archetype ->
                        Surface(
                            onClick = { onSelect(archetype) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = archetype,
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                }
            }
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
                value = selected ?: "All",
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
                    text = { Text("All") },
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
            .aspectRatio(0.68f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(2.dp),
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
