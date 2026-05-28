package liacake.carpedivem.ui.screens.deck

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import liacake.carpedivem.data.db.DeckCardEntity
import liacake.carpedivem.data.db.DeckEntity
import liacake.carpedivem.data.model.YgoCard
import liacake.carpedivem.data.repository.CardRepository
import liacake.carpedivem.data.repository.DeckRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DeckEditorUiState(
    val deck: DeckEntity? = null,
    val mainDeck: List<Pair<DeckCardEntity, YgoCard?>> = emptyList(),
    val extraDeck: List<Pair<DeckCardEntity, YgoCard?>> = emptyList(),
    val sideDeck: List<Pair<DeckCardEntity, YgoCard?>> = emptyList(),
    val isLoading: Boolean = true,
    val ydkExport: String? = null,
)

@HiltViewModel
class DeckEditorViewModel @Inject constructor(
    private val deckRepository: DeckRepository,
    private val cardRepository: CardRepository,
) : ViewModel() {

    private val _deckId = MutableStateFlow<Long?>(null)
    private val _ydkExport = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DeckEditorUiState> = _deckId.filterNotNull().flatMapLatest { id ->
        combine(
            deckRepository.getDeckCards(id),
            deckRepository.getAllDecks().map { it.find { d -> d.id == id } },
            _ydkExport
        ) { cards, deck, export ->
            val enriched = cards.map { entity ->
                val card = cardRepository.getCardById(entity.cardId).let {
                    if (it is liacake.carpedivem.data.repository.Result.Success) it.data else null
                }
                entity to card
            }
            DeckEditorUiState(
                deck = deck,
                mainDeck = enriched.filter { it.first.zone == "main" },
                extraDeck = enriched.filter { it.first.zone == "extra" },
                sideDeck = enriched.filter { it.first.zone == "side" },
                isLoading = false,
                ydkExport = export,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DeckEditorUiState())

    fun loadDeck(deckId: Long) {
        _deckId.value = deckId
    }

    fun updateQuantity(deckCard: DeckCardEntity, delta: Int) {
        viewModelScope.launch {
            deckRepository.updateQuantity(deckCard, delta)
        }
    }

    fun clearDeck() {
        val id = _deckId.value ?: return
        viewModelScope.launch {
            deckRepository.clearDeck(id)
        }
    }

    fun exportYdk() {
        val state = uiState.value
        val ydk = deckRepository.exportToYdk(
            main = state.mainDeck.map { it.first },
            extra = state.extraDeck.map { it.first },
            side = state.sideDeck.map { it.first },
        )
        _ydkExport.value = ydk
    }

    fun clearYdkExport() {
        _ydkExport.value = null
    }
}
