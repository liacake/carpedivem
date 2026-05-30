package liacake.carpedivem.ui.screens.card

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import liacake.carpedivem.data.db.DeckEntity
import liacake.carpedivem.data.model.YgoCard
import liacake.carpedivem.data.repository.CardRepository
import liacake.carpedivem.data.repository.DeckRepository
import liacake.carpedivem.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CardDetailUiState(
    val card: YgoCard? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val decks: List<DeckEntity> = emptyList(),
    val showDeckPicker: Boolean = false,
    val addResult: Boolean? = null, // true: success, false: failed (limit reached)
)

@HiltViewModel
class CardDetailViewModel @Inject constructor(
    private val cardRepository: CardRepository,
    private val deckRepository: DeckRepository,
) : ViewModel() {

    private val _card = MutableStateFlow<YgoCard?>(null)
    private val _isLoading = MutableStateFlow(true)
    private val _error = MutableStateFlow<String?>(null)
    private val _showDeckPicker = MutableStateFlow(false)
    private val _addResult = MutableStateFlow<Boolean?>(null)

    val uiState: StateFlow<CardDetailUiState> = combine(
        _card, _isLoading, _error, deckRepository.getAllDecks(), _showDeckPicker, _addResult
    ) { args: Array<Any?> ->
        CardDetailUiState(
            card = args[0] as YgoCard?,
            isLoading = args[1] as Boolean,
            error = args[2] as String?,
            decks = args[3] as List<DeckEntity>,
            showDeckPicker = args[4] as Boolean,
            addResult = args[5] as Boolean?
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CardDetailUiState())

    fun loadCard(cardId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = cardRepository.getCardById(cardId)) {
                is Result.Success -> {
                    _card.value = result.data
                    _isLoading.value = false
                    _error.value = null
                }
                is Result.Error -> {
                    _error.value = result.message
                    _isLoading.value = false
                }
                else -> Unit
            }
        }
    }

    fun showDeckPicker() {
        _showDeckPicker.value = true
        _addResult.value = null
    }

    fun dismissDeckPicker() {
        _showDeckPicker.value = false
    }

    fun addToDeck(deckId: Long, zone: String, quantity: Int) {
        val cardId = _card.value?.id ?: return
        viewModelScope.launch {
            val success = deckRepository.addCard(deckId, cardId, zone, quantity)
            _addResult.value = success
            if (success) {
                _showDeckPicker.value = false
            }
        }
    }

    fun createDeckAndAddCard(name: String, zone: String, quantity: Int) {
        val cardId = _card.value?.id ?: return
        viewModelScope.launch {
            val deckId = deckRepository.createDeck(name.trim())
            val success = deckRepository.addCard(deckId, cardId, zone, quantity)
            _addResult.value = success
            if (success) {
                _showDeckPicker.value = false
            }
        }
    }
    
    fun clearAddResult() {
        _addResult.value = null
    }
}
