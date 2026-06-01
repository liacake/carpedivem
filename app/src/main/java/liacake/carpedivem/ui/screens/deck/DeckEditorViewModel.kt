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
    val isSorted: Boolean = false,
    val ydkExport: String? = null,
)

@HiltViewModel
class DeckEditorViewModel @Inject constructor(
    private val deckRepository: DeckRepository,
    private val cardRepository: CardRepository,
) : ViewModel() {

    private val _deckId = MutableStateFlow<Long?>(null)
    private val _ydkExport = MutableStateFlow<String?>(null)
    private val _isSorted = MutableStateFlow(false)

    val uiState: StateFlow<DeckEditorUiState> = _deckId.filterNotNull().flatMapLatest { id ->
        combine(
            deckRepository.getDeckCards(id),
            deckRepository.getAllDecks().map { it.find { d -> d.id == id } },
            _ydkExport,
            _isSorted
        ) { cards, deck, export, sorted ->
            var enriched = cards.map { entity ->
                val card = cardRepository.getCardById(entity.cardId).let {
                    if (it is liacake.carpedivem.data.repository.Result.Success) it.data else null
                }
                entity to card
            }
            
            if (sorted) {
                enriched = sortEnrichedCards(enriched)
            }

            DeckEditorUiState(
                deck = deck,
                mainDeck = enriched.filter { it.first.zone == "main" },
                extraDeck = enriched.filter { it.first.zone == "extra" },
                sideDeck = enriched.filter { it.first.zone == "side" },
                isLoading = false,
                isSorted = sorted,
                ydkExport = export,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DeckEditorUiState())

    private fun sortEnrichedCards(list: List<Pair<DeckCardEntity, YgoCard?>>): List<Pair<DeckCardEntity, YgoCard?>> {
        return list.sortedWith(compareBy<Pair<DeckCardEntity, YgoCard?>> { (_, card) ->
            when {
                card == null -> 99
                card.type.contains("Monster", ignoreCase = true) -> 1
                card.type.contains("Spell", ignoreCase = true) -> 2
                card.type.contains("Trap", ignoreCase = true) -> 3
                else -> 4
            }
        }.thenBy { (_, card) ->
            if (card?.type?.contains("Monster", ignoreCase = true) == true) {
                when {
                    card.type.contains("Fusion", ignoreCase = true) -> 1
                    card.type.contains("Synchro", ignoreCase = true) -> 2
                    card.type.contains("XYZ", ignoreCase = true) -> 3
                    card.type.contains("Link", ignoreCase = true) -> 4
                    else -> 5
                }
            } else 0
        }.thenBy { (_, card) -> card?.name ?: "" })
    }

    fun loadDeck(deckId: Long) {
        _deckId.value = deckId
    }
    
    fun toggleSort() {
        _isSorted.value = !_isSorted.value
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

    fun renameDeck(newName: String) {
        val deck = uiState.value.deck ?: return
        if (newName.isBlank() || newName == deck.name) return
        viewModelScope.launch {
            deckRepository.renameDeck(deck, newName.trim())
        }
    }

    fun importYdk(ydk: String) {
        val id = _deckId.value ?: return
        if (ydk.isBlank()) return
        viewModelScope.launch {
            deckRepository.replaceDeckWithYdk(id, ydk.trim())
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
