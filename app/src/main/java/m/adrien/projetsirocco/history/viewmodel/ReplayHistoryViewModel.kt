package m.adrien.projetsirocco.history.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import m.adrien.projetsirocco.SiroccoApplication
import m.adrien.projetsirocco.history.converter.toUiItem
import m.adrien.projetsirocco.history.data.ReplayHistoryRepository
import m.adrien.projetsirocco.history.data.isBelowFavoriteLimit
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem
import m.adrien.projetsirocco.history.uiState.ReplayHistoryUiState
import m.adrien.projetsirocco.history.uiState.ReplayHistoryUiState.Loaded

class ReplayHistoryViewModel(
    private val historyRepository: ReplayHistoryRepository,
) : ViewModel() {

    val uiState: StateFlow<ReplayHistoryUiState>
        get() = _uiState
    private val _uiState = MutableStateFlow<ReplayHistoryUiState>(ReplayHistoryUiState.Loading)

    private var temporaryFavoriteCount = 0

    init {
        viewModelScope.launch {
            historyRepository.history.collect { history ->
                temporaryFavoriteCount = history.favoriteCount
                _uiState.update { current ->
                    Loaded(
                        items = history.entries.toUiItem(),
                        query = (current as? Loaded)?.query ?: "",
                        canAddFavorite = isBelowFavoriteLimit(temporaryFavoriteCount),
                    )
                }
            }
        }
    }

    fun onUserInput(input: UserInput) {
        when (input) {
            is UserInput.OnQueryChange -> updateLoadedState { it.copy(query = input.query) }
            is UserInput.OnToggleFavorite -> onToggleFavorite(input.id)
            is UserInput.OnDelete -> onDelete(input.id)
        }
    }

    private fun onToggleFavorite(id: String) {
        val loaded = _uiState.value as? Loaded ?: return
        val item = loaded.findItem(id) ?: return
        val isFavorite = !item.isFavorite

        if (isFavorite && !isBelowFavoriteLimit(temporaryFavoriteCount)) return
        temporaryFavoriteCount += if (isFavorite) 1 else -1
        updateLoadedState { state ->
            state.copy(
                items = state.items.map { if (it.id == id) it.copy(isFavorite = isFavorite) else it },
                canAddFavorite = isBelowFavoriteLimit(temporaryFavoriteCount),
            )
        }
        // Optimistic: the UI changes right away, then DataStore re-emits the same list.
        viewModelScope.launch { historyRepository.setFavorite(item.url, isFavorite) }
    }

    private fun onDelete(id: String) {
        val item = (_uiState.value as? Loaded)?.findItem(id) ?: return
        if (item.isFavorite) temporaryFavoriteCount--
        updateLoadedState { state ->
            state.copy(
                items = state.items.filterNot { it.id == id },
                canAddFavorite = isBelowFavoriteLimit(temporaryFavoriteCount),
            )
        }
        viewModelScope.launch { historyRepository.remove(item.url) }
    }

    // No-op while Loading: there is nothing on screen to act on yet.
    private fun updateLoadedState(transform: (Loaded) -> Loaded) {
        _uiState.update { state -> if (state is Loaded) transform(state) else state }
    }

    private fun Loaded.findItem(id: String): ReplayHistoryItemUiItem? =
        items.firstOrNull { it.id == id }

    sealed interface UserInput {
        class OnQueryChange(val query: String) : UserInput
        class OnToggleFavorite(val id: String) : UserInput
        class OnDelete(val id: String) : UserInput
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ReplayHistoryViewModel(
                    historyRepository = (this[APPLICATION_KEY] as SiroccoApplication)
                        .replayHistoryRepository,
                )
            }
        }
    }
}
