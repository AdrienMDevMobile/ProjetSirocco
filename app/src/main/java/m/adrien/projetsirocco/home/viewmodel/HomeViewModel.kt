package m.adrien.projetsirocco.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import m.adrien.projetsirocco.SiroccoApplication
import m.adrien.projetsirocco.history.data.ReplayHistory
import m.adrien.projetsirocco.history.data.ReplayHistoryEntry
import m.adrien.projetsirocco.history.data.ReplayHistoryRepository
import m.adrien.projetsirocco.history.data.isBelowFavoriteLimit
import m.adrien.projetsirocco.history.data.withFavorite
import m.adrien.projetsirocco.history.data.without
import m.adrien.projetsirocco.home.converter.toHomeUiState
import m.adrien.projetsirocco.home.uiState.HomeUiState
import m.adrien.projetsirocco.navigation.DBUrls.hasDBReplayUrl
import m.adrien.projetsirocco.shared.SingleLiveEvent

class HomeViewModel(
    private val historyRepository: ReplayHistoryRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState>
        get() = _uiState
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)

    val url: StateFlow<String>
        get() = _url
    private val _url = MutableStateFlow("")

    val showUrlError: StateFlow<Boolean>
        get() = _showUrlError
    private val _showUrlError = MutableStateFlow(false)

    val openReplay: StateFlow<SingleLiveEvent<String>?>
        get() = _openReplay
    private val _openReplay = MutableStateFlow<SingleLiveEvent<String>?>(null)

    // Last stored history: optimistic updates reuse the repository's list operations on it,
    // so the tables refill to 5 before DataStore re-emits.
    private var history: ReplayHistory? = null

    init {
        viewModelScope.launch {
            historyRepository.history.collect { setHistory(it) }
        }
    }

    fun onUserInput(input: UserInput) {
        when (input) {
            is UserInput.OnUrlChange -> {
                _url.value = input.url
                _showUrlError.value = false
            }

            UserInput.OnSearch -> onSearch()
            is UserInput.OnToggleFavorite -> onToggleFavorite(input.id)
            is UserInput.OnDelete -> onDelete(input.id)
        }
    }

    private fun onSearch() {
        val url = _url.value.trim()
        if (url.hasDBReplayUrl()) {
            _openReplay.value = SingleLiveEvent(url)
        } else {
            _showUrlError.value = true
        }
    }

    private fun onToggleFavorite(id: String) {
        val current = history ?: return
        val entry = current.entries.findEntry(id) ?: return
        val isFavorite = !entry.isFavorite

        if (isFavorite && !isBelowFavoriteLimit(current.favoriteCount)) return
        setHistory(
            ReplayHistory(
                entries = current.entries.withFavorite(entry.url, isFavorite),
                favoriteCount = current.favoriteCount + if (isFavorite) 1 else -1,
            )
        )
        viewModelScope.launch { historyRepository.setFavorite(entry.url, isFavorite) }
    }

    private fun onDelete(id: String) {
        val current = history ?: return
        val entry = current.entries.findEntry(id) ?: return
        setHistory(
            ReplayHistory(
                entries = current.entries.without(entry.url),
                favoriteCount = current.favoriteCount - if (entry.isFavorite) 1 else 0,
            )
        )
        viewModelScope.launch { historyRepository.remove(entry.url) }
    }

    private fun setHistory(newHistory: ReplayHistory) {
        history = newHistory
        _uiState.value = newHistory.toHomeUiState()
    }

    private fun List<ReplayHistoryEntry>.findEntry(id: String): ReplayHistoryEntry? =
        firstOrNull { it.key == id }

    sealed interface UserInput {
        class OnUrlChange(val url: String) : UserInput
        data object OnSearch : UserInput
        class OnToggleFavorite(val id: String) : UserInput
        class OnDelete(val id: String) : UserInput
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    historyRepository = (this[APPLICATION_KEY] as SiroccoApplication)
                        .replayHistoryRepository,
                )
            }
        }
    }
}
