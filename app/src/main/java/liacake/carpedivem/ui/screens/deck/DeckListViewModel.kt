package liacake.carpedivem.ui.screens.deck

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import liacake.carpedivem.data.db.DeckEntity
import liacake.carpedivem.data.repository.DeckRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DeckListUiState(
    val decks: List<DeckEntity> = emptyList(),
    val showCreateDialog: Boolean = false,
)

@HiltViewModel
class DeckListViewModel @Inject constructor(
    private val deckRepository: DeckRepository,
) : ViewModel() {

    private val _showDialog = MutableStateFlow(false)

    val uiState: StateFlow<DeckListUiState> = combine(
        deckRepository.getAllDecks(),
        _showDialog,
    ) { decks, showDialog ->
        DeckListUiState(decks = decks, showCreateDialog = showDialog)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DeckListUiState())

    fun showCreateDialog() { _showDialog.value = true }
    fun dismissCreateDialog() { _showDialog.value = false }

    fun createDeck(name: String, onCreated: (Long) -> Unit) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = deckRepository.createDeck(name.trim())
            _showDialog.value = false
            onCreated(id)
        }
    }

    fun importDeck(name: String, ydk: String, onImported: (Long) -> Unit) {
        if (name.isBlank() || ydk.isBlank()) return
        viewModelScope.launch {
            val id = deckRepository.importYdk(name.trim(), ydk.trim())
            _showDialog.value = false
            onImported(id)
        }
    }

    fun deleteDeck(deck: DeckEntity) {
        viewModelScope.launch { deckRepository.deleteDeck(deck) }
    }
}
