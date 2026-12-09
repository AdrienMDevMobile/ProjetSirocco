package m.adrien.projetsirocco.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import m.adrien.projetsirocco.SiroccoApplication
import m.adrien.projetsirocco.history.data.ReplayHistory
import m.adrien.projetsirocco.history.data.ReplayHistoryEntry
import m.adrien.projetsirocco.history.data.ReplayHistoryRepository
import m.adrien.projetsirocco.history.data.withFavorite
import m.adrien.projetsirocco.history.data.without
import m.adrien.projetsirocco.history.domain.ReplayHistoryMaxEntryExt.isBelowFavoriteLimit
import m.adrien.projetsirocco.history.uiState.ROW_VANISH_DURATION_MS
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem
import m.adrien.projetsirocco.home.converter.toHomeReplaysState
import m.adrien.projetsirocco.home.uiState.HomeReplaysState
import m.adrien.projetsirocco.home.uiState.HomeUiState
import m.adrien.projetsirocco.navigation.DBUrls.hasDBReplayUrl
import m.adrien.projetsirocco.shared.SingleLiveEvent
import kotlin.time.Duration.Companion.milliseconds

class HomeViewModel(
    private val historyRepository: ReplayHistoryRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState>
        field = MutableStateFlow(HomeUiState())
    val openReplay: StateFlow<SingleLiveEvent<String>?>
        field = MutableStateFlow<SingleLiveEvent<String>?>(null)

    // Last stored history, with the optimistic updates applied until DataStore re-emits.
    private var history: ReplayHistory? = null

    // A removed row fades out in place for ROW_VANISH_DURATION_MS, then the table refills.
    private val vanishingRecent = mutableMapOf<String, ReplayHistoryItemUiItem>()
    private val vanishingFavorites = mutableMapOf<String, ReplayHistoryItemUiItem>()

    init {
        viewModelScope.launch {
            historyRepository.history.collect { setHistory(it) }
        }
    }

    fun onUserInput(input: UserInput) {
        when (input) {
            is UserInput.OnUrlChange -> uiState.update {
                it.copy(search = it.search.copy(url = input.url, showError = false))
            }

            UserInput.OnSearch -> onSearch()
            is UserInput.OnToggleFavorite -> onToggleFavorite(input.id)
            is UserInput.OnDelete -> onDelete(input.id)
        }
    }

    private fun onSearch() {
        val url = uiState.value.search.url.trim()
        if (url.hasDBReplayUrl()) {
            openReplay.value = SingleLiveEvent(url)
        } else {
            uiState.update { it.copy(search = it.search.copy(showError = true)) }
        }
    }

    private fun onToggleFavorite(id: String) {
        val current = history ?: return
        val entry = current.entries.findEntry(id) ?: return
        val isFavorite = !entry.isFavorite

        if (isFavorite && !isBelowFavoriteLimit(current.favoriteCount)) return
        // Starred again during its fade: the fading copy would hide the real row.
        if (isFavorite) vanishingFavorites.remove(id) else vanish(
            id,
            vanishingFavorites,
            shownFavorites()
        )
        setHistory(
            current.copy(
                entries = current.entries.withFavorite(entry.url, isFavorite),
                favoriteCount = current.favoriteCount + if (isFavorite) 1 else -1,
            )
        )
        viewModelScope.launch { historyRepository.setFavorite(entry.url, isFavorite) }
    }

    private fun onDelete(id: String) {
        val current = history ?: return
        val entry = current.entries.findEntry(id) ?: return
        vanish(id, vanishingRecent, shownRecent())
        vanish(id, vanishingFavorites, shownFavorites())
        setHistory(
            ReplayHistory(
                entries = current.entries.without(entry.url),
                entryCount = current.entryCount - 1,
                favoriteCount = current.favoriteCount - if (entry.isFavorite) 1 else 0,
            )
        )
        viewModelScope.launch { historyRepository.remove(entry.url) }
    }

    // Keeps the row shown in this table, fading, until the delay is over.
    private fun vanish(
        id: String,
        vanishing: MutableMap<String, ReplayHistoryItemUiItem>,
        shown: List<ReplayHistoryItemUiItem>,
    ) {
        val item = shown.firstOrNull { it.id == id } ?: return
        vanishing[id] = item.copy(isVanishing = true)
        viewModelScope.launch {
            delay(ROW_VANISH_DURATION_MS.milliseconds)
            vanishing.remove(id)
            history?.let { setHistory(it) }
        }
    }

    private fun shownRecent(): List<ReplayHistoryItemUiItem> =
        (uiState.value.replays as? HomeReplaysState.Loaded)?.recent.orEmpty()

    private fun shownFavorites(): List<ReplayHistoryItemUiItem> =
        (uiState.value.replays as? HomeReplaysState.Loaded)?.favorites.orEmpty()

    private fun setHistory(newHistory: ReplayHistory) {
        history = newHistory
        uiState.update {
            it.copy(
                replays = newHistory.toHomeReplaysState(
                    vanishingRecent = vanishingRecent.values,
                    vanishingFavorites = vanishingFavorites.values,
                )
            )
        }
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
