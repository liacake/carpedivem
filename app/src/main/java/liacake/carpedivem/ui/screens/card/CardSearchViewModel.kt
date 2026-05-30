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

data class CardSearchUiState(
    val query: String = "",
    val types: Set<String> = emptySet(),
    val races: Set<String> = emptySet(),
    val attributes: Set<String> = emptySet(),
    val archetype: String? = null,
    val level: Int? = null,
    val cards: List<YgoCard> = emptyList(),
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
    private val _types = MutableStateFlow<Set<String>>(emptySet())
    private val _races = MutableStateFlow<Set<String>>(emptySet())
    private val _attributes = MutableStateFlow<Set<String>>(emptySet())
    private val _archetype = MutableStateFlow<String?>(null)
    private val _level = MutableStateFlow<Int?>(null)

    private val _cacheEmpty = MutableStateFlow(false)

    private data class SearchCriteria(
        val query: String,
        val types: Set<String>,
        val races: Set<String>,
        val attributes: Set<String>,
        val archetype: String?,
        val level: Int?
    )

    private val _cards: Flow<List<YgoCard>> = combine(
        _query.debounce(300), _types, _races, _attributes, _archetype, _level
    ) { params ->
        SearchCriteria(
            query = params[0] as String,
            types = params[1] as Set<String>,
            races = params[2] as Set<String>,
            attributes = params[3] as Set<String>,
            archetype = params[4] as String?,
            level = params[5] as Int?
        )
    }.flatMapLatest { criteria ->
        if (criteria.query.isBlank() && criteria.types.isEmpty() && criteria.races.isEmpty() && 
            criteria.attributes.isEmpty() && criteria.archetype == null && criteria.level == null) {
            flowOf(emptyList())
        } else {
            cardRepository.searchCards(
                query = criteria.query,
                types = if (criteria.types.isEmpty()) null else criteria.types.toList(),
                races = if (criteria.races.isEmpty()) null else criteria.races.toList(),
                attributes = if (criteria.attributes.isEmpty()) null else criteria.attributes.toList(),
                archetype = criteria.archetype,
                level = criteria.level
            )
        }
    }

    val uiState: StateFlow<CardSearchUiState> = combine(
        _query, _types, _races, _attributes, _archetype, _level, _cacheEmpty, _cards, syncManager.syncState
    ) { params ->
        CardSearchUiState(
            query = params[0] as String,
            types = params[1] as Set<String>,
            races = params[2] as Set<String>,
            attributes = params[3] as Set<String>,
            archetype = params[4] as String?,
            level = params[5] as Int?,
            cacheEmpty = params[6] as Boolean,
            cards = params[7] as List<YgoCard>,
            isLoading = (params[8] as liacake.carpedivem.data.SyncState).isSyncing,
            error = (params[8] as liacake.carpedivem.data.SyncState).error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CardSearchUiState())

    init {
        checkCache()
    }

    fun onQueryChange(query: String) {
        _query.value = query
    }

    fun toggleType(type: String) {
        _types.value = if (_types.value.contains(type)) _types.value - type else _types.value + type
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

    fun clearFilters() {
        _types.value = emptySet()
        _races.value = emptySet()
        _attributes.value = emptySet()
        _archetype.value = null
        _level.value = null
    }

    fun applyInitialFilters(type: String?, race: String?, attribute: String?, archetype: String?) {
        if (type != null) _types.value = setOf(type)
        if (race != null) _races.value = setOf(race)
        if (attribute != null) _attributes.value = setOf(attribute)
        if (archetype != null) _archetype.value = archetype
    }

    private fun checkCache() {
        viewModelScope.launch {
            val count = cardRepository.cachedCardCount()
            _cacheEmpty.value = count == 0
        }
    }

    fun syncCards() {
        viewModelScope.launch {
            syncManager.performSync()
            checkCache()
        }
    }
}
