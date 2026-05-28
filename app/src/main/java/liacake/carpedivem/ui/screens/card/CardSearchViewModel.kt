package liacake.carpedivem.ui.screens.card

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import liacake.carpedivem.data.model.YgoCard
import liacake.carpedivem.data.repository.CardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CardSearchUiState(
    val query: String = "",
    val type: String? = null,
    val race: String? = null,
    val attribute: String? = null,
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
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _type = MutableStateFlow<String?>(null)
    private val _race = MutableStateFlow<String?>(null)
    private val _attribute = MutableStateFlow<String?>(null)
    private val _level = MutableStateFlow<Int?>(null)

    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _cacheEmpty = MutableStateFlow(false)

    val uiState: StateFlow<CardSearchUiState> = combine(
        _query, _type, _race, _attribute, _level, _isLoading, _error, _cacheEmpty
    ) { params ->
        val query = params[0] as String
        val type = params[1] as String?
        val race = params[2] as String?
        val attribute = params[3] as String?
        val level = params[4] as Int?
        val loading = params[5] as Boolean
        val error = params[6] as String?
        val cacheEmpty = params[7] as Boolean

        CardSearchUiState(
            query = query,
            type = type,
            race = race,
            attribute = attribute,
            level = level,
            isLoading = loading,
            error = error,
            cacheEmpty = cacheEmpty,
        )
    }.flatMapLatest { state ->
        cardRepository.searchCards(
            query = state.query,
            type = state.type,
            race = state.race,
            attribute = state.attribute,
            level = state.level
        ).map { cards ->
            state.copy(cards = cards)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CardSearchUiState())

    init {
        checkCache()
    }

    fun onQueryChange(query: String) {
        _query.value = query
    }

    fun onTypeChange(type: String?) {
        _type.value = type
    }

    fun onRaceChange(race: String?) {
        _race.value = race
    }

    fun onAttributeChange(attribute: String?) {
        _attribute.value = attribute
    }

    fun onLevelChange(level: Int?) {
        _level.value = level
    }

    fun clearFilters() {
        _type.value = null
        _race.value = null
        _attribute.value = null
        _level.value = null
    }

    private fun checkCache() {
        viewModelScope.launch {
            val count = cardRepository.cachedCardCount()
            _cacheEmpty.value = count == 0
        }
    }

    fun syncCards() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            when (val result = cardRepository.syncAllCards()) {
                is liacake.carpedivem.data.repository.Result.Success -> {
                    _cacheEmpty.value = false
                }
                is liacake.carpedivem.data.repository.Result.Error -> {
                    _error.value = result.message
                }
                else -> Unit
            }
            _isLoading.value = false
        }
    }
}
