package liacake.carpedivem.ui.screens.card

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import liacake.carpedivem.data.model.YgoCard
import liacake.carpedivem.data.repository.CardRepository
import liacake.carpedivem.data.SyncManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SortField { NAME, ATK, DEF, LEVEL }
enum class SortOrder { ASC, DESC }

data class CardSearchUiState(
    val query: String = "",
    val category: String? = null, // Monster, Spell, Trap
    val frameTypes: Set<String> = emptySet(),
    val races: Set<String> = emptySet(),
    val attributes: Set<String> = emptySet(),
    val archetype: String? = null,
    val level: Int? = null,
    val sortField: SortField = SortField.NAME,
    val sortOrder: SortOrder = SortOrder.ASC,
    val cards: List<YgoCard> = emptyList(),
    val archetypeList: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val cacheEmpty: Boolean = false,
)

@OptIn(FlowPreview::class)
@HiltViewModel
class CardSearchViewModel @Inject constructor(
    private val cardRepository: CardRepository,
    private val syncManager: SyncManager,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _category = MutableStateFlow<String?>(null)
    private val _frameTypes = MutableStateFlow<Set<String>>(emptySet())
    private val _races = MutableStateFlow<Set<String>>(emptySet())
    private val _attributes = MutableStateFlow<Set<String>>(emptySet())
    private val _archetype = MutableStateFlow<String?>(null)
    private val _level = MutableStateFlow<Int?>(null)
    private val _sortField = MutableStateFlow(SortField.NAME)
    private val _sortOrder = MutableStateFlow(SortOrder.ASC)

    private val _archetypeList = MutableStateFlow<List<String>>(emptyList())
    private val _cacheEmpty = MutableStateFlow(false)

    private data class SearchCriteria(
        val query: String,
        val category: String?,
        val frameTypes: Set<String>,
        val races: Set<String>,
        val attributes: Set<String>,
        val archetype: String?,
        val level: Int?,
        val sortField: SortField,
        val sortOrder: SortOrder,
    )

    private val _cards: Flow<List<YgoCard>> = combine(
        _query.debounce(300), _category, _frameTypes, _races, _attributes, _archetype, _level,
        _sortField, _sortOrder
    ) { params ->
        SearchCriteria(
            query = params[0] as String,
            category = params[1] as String?,
            frameTypes = params[2] as Set<String>,
            races = params[3] as Set<String>,
            attributes = params[4] as Set<String>,
            archetype = params[5] as String?,
            level = params[6] as Int?,
            sortField = params[7] as SortField,
            sortOrder = params[8] as SortOrder,
        )
    }.flatMapLatest { criteria ->
        if (criteria.query.isBlank() && criteria.category == null && criteria.frameTypes.isEmpty() &&
            criteria.races.isEmpty() && criteria.attributes.isEmpty() &&
            criteria.archetype == null && criteria.level == null) {
            flowOf(emptyList())
        } else {
            cardRepository.searchCards(
                query = criteria.query,
                category = criteria.category,
                frameTypes = if (criteria.frameTypes.isEmpty()) null else criteria.frameTypes.toList(),
                races = if (criteria.races.isEmpty()) null else criteria.races.toList(),
                attributes = if (criteria.attributes.isEmpty()) null else criteria.attributes.toList(),
                archetype = criteria.archetype,
                level = criteria.level
            ).map { cards -> cards.sorted(criteria.sortField, criteria.sortOrder) }
        }
    }

    val uiState: StateFlow<CardSearchUiState> = combine(
        _query, _category, _frameTypes, _races, _attributes, _archetype, _level,
        _sortField, _sortOrder, _cacheEmpty, _cards, _archetypeList, syncManager.syncState
    ) { params ->
        CardSearchUiState(
            query      = params[0] as String,
            category   = params[1] as String?,
            frameTypes = params[2] as Set<String>,
            races      = params[3] as Set<String>,
            attributes = params[4] as Set<String>,
            archetype  = params[5] as String?,
            level      = params[6] as Int?,
            sortField  = params[7] as SortField,
            sortOrder  = params[8] as SortOrder,
            cacheEmpty = params[9] as Boolean,
            cards      = params[10] as List<YgoCard>,
            archetypeList = params[11] as List<String>,
            isLoading  = (params[12] as liacake.carpedivem.data.SyncState).isSyncing,
            error      = (params[12] as liacake.carpedivem.data.SyncState).error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CardSearchUiState())

    init {
        checkCache()
        fetchArchetypes()
    }

    fun onQueryChange(query: String) {
        _query.value = query
    }

    fun onCategoryChange(category: String?) {
        if (_category.value != category) {
            _category.value = category
            // Clear granular filters that might not apply
            _frameTypes.value = emptySet()
            _races.value = emptySet()
            _attributes.value = emptySet()
            _level.value = null
            // Non-monster categories only support Name sort
            if (category != "Monster") {
                _sortField.value = SortField.NAME
                _sortOrder.value = SortOrder.ASC
            }
        }
    }

    fun toggleFrameType(frameType: String) {
        _frameTypes.value = if (_frameTypes.value.contains(frameType)) _frameTypes.value - frameType else _frameTypes.value + frameType
    }

    fun toggleAttribute(attribute: String) {
        _attributes.value = if (_attributes.value.contains(attribute)) _attributes.value - attribute else _attributes.value + attribute
    }

    fun toggleRace(race: String) {
        _races.value = if (_races.value.contains(race)) _races.value - race else _races.value + race
    }
    
    fun onArchetypeChange(archetype: String?) {
        _archetype.value = archetype
    }

    fun onLevelChange(level: Int?) {
        _level.value = level
    }

    fun onSortFieldChange(field: SortField) {
        _sortField.value = field
        // When switching to Name sort, always reset direction to ASC
        if (field == SortField.NAME) _sortOrder.value = SortOrder.ASC
    }

    fun onSortOrderChange(order: SortOrder) {
        _sortOrder.value = order
    }

    fun clearFilters() {
        _category.value = null
        _frameTypes.value = emptySet()
        _races.value = emptySet()
        _attributes.value = emptySet()
        _archetype.value = null
        _level.value = null
        _sortField.value = SortField.NAME
        _sortOrder.value = SortOrder.ASC
    }

    fun applyInitialFilters(type: String?, race: String?, attribute: String?, archetype: String?) {
        if (type != null) {
            when {
                type.contains("Spell", ignoreCase = true) -> {
                    _category.value = "Spell"
                    if (race != null) _races.value = setOf(race)
                }
                type.contains("Trap", ignoreCase = true) -> {
                    _category.value = "Trap"
                    if (race != null) _races.value = setOf(race)
                }
                else -> {
                    _category.value = "Monster"
                    // Map "XYZ Monster" -> "xyz", etc.
                    val mapped = mapTypeToFrameType(type)
                    if (mapped != null) _frameTypes.value = setOf(mapped)
                    if (race != null) _races.value = setOf(race)
                    if (attribute != null) _attributes.value = setOf(attribute)
                }
            }
        } else {
            if (race != null) _races.value = setOf(race)
            if (attribute != null) _attributes.value = setOf(attribute)
        }
        if (archetype != null) _archetype.value = archetype
    }
    
    private fun mapTypeToFrameType(type: String): String? {
        val t = type.lowercase()
        return when {
            t.contains("xyz") -> "xyz"
            t.contains("synchro") -> "synchro"
            t.contains("fusion") -> "fusion"
            t.contains("link") -> "link"
            t.contains("ritual") -> "ritual"
            t.contains("normal") -> "normal"
            t.contains("effect") -> "effect"
            else -> null
        }
    }

    private fun checkCache() {
        viewModelScope.launch {
            val count = cardRepository.cachedCardCount()
            _cacheEmpty.value = count == 0
        }
    }
    
    private fun fetchArchetypes() {
        viewModelScope.launch {
            _archetypeList.value = cardRepository.getUniqueArchetypes()
        }
    }

    fun syncCards() {
        viewModelScope.launch {
            syncManager.performSync()
            checkCache()
            fetchArchetypes()
        }
    }
}

// ── Sort helper ───────────────────────────────────────────────────────────────

private fun List<YgoCard>.sorted(field: SortField, order: SortOrder): List<YgoCard> {
    val comparator: Comparator<YgoCard> = when (field) {
        SortField.NAME  -> compareBy { it.name }
        SortField.ATK   -> compareBy<YgoCard> { it.atk ?: -1 }.thenBy { it.name }
        SortField.DEF   -> compareBy<YgoCard> { it.def ?: -1 }.thenBy { it.name }
        SortField.LEVEL -> compareBy<YgoCard> { it.level ?: it.linkVal ?: -1 }.thenBy { it.name }
    }
    return if (order == SortOrder.ASC) sortedWith(comparator) else sortedWith(comparator.reversed())
}
