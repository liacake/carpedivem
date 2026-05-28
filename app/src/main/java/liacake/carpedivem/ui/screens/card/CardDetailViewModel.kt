package liacake.carpedivem.ui.screens.card

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import liacake.carpedivem.data.model.YgoCard
import liacake.carpedivem.data.repository.CardRepository
import liacake.carpedivem.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CardDetailUiState(
    val card: YgoCard? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class CardDetailViewModel @Inject constructor(
    private val cardRepository: CardRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CardDetailUiState())
    val uiState: StateFlow<CardDetailUiState> = _uiState

    fun loadCard(cardId: Long) {
        viewModelScope.launch {
            _uiState.value = CardDetailUiState(isLoading = true)
            when (val result = cardRepository.getCardById(cardId)) {
                is Result.Success -> {
                    _uiState.value = CardDetailUiState(
                        card = result.data,
                        isLoading = false
                    )
                }
                is Result.Error -> {
                    _uiState.value = CardDetailUiState(
                        error = result.message,
                        isLoading = false
                    )
                }
                else -> Unit
            }
        }
    }
}
