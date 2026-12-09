package m.adrien.projetsirocco.history.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import m.adrien.projetsirocco.SiroccoApplication
import m.adrien.projetsirocco.history.converter.toUiItem
import m.adrien.projetsirocco.history.converter.withVanishing
import m.adrien.projetsirocco.history.data.ReplayHistoryRepository
import m.adrien.projetsirocco.history.domain.ReplayHistoryMaxEntryExt.isBelowFavoriteLimit
import m.adrien.projetsirocco.history.uiState.ROW_VANISH_DURATION_MS
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem
import m.adrien.projetsirocco.history.uiState.ReplayHistoryUiState
import m.adrien.projetsirocco.history.uiState.ReplayHistoryUiState.Loaded
import kotlin.time.Duration.Companion.milliseconds

class ReplayHistoryViewModel(
    private val historyRepository: ReplayHistoryRepository,
) : ViewModel() {

    val uiState: StateFlow<ReplayHistoryUiState>
        field = MutableStateFlow<ReplayHistoryUiState>(ReplayHistoryUiState.Loading)

    // Whole history; null until the repository has emitted once.
    private var allItems: List<ReplayHistoryItemUiItem>? = null
    private var query = ""
    private var temporaryEntryCount = 0
    private var temporaryFavoriteCount = 0

    // A deleted row fades out in place for ROW_VANISH_DURATION_MS, then the list closes up.
    private val vanishing = mutableMapOf<String, ReplayHistoryItemUiItem>()

    init {
        viewModelScope.launch {
            historyRepository.history.collect { history ->
                allItems = history.entries.toUiItem()
                temporaryEntryCount = history.entryCount
                temporaryFavoriteCount = history.favoriteCount
                publishLoaded()
            }
        }
    }

    fun onUserInput(input: UserInput) {
        when (input) {
            is UserInput.OnQueryChange -> {
                query = input.query
                publishLoaded()
            }

            is UserInput.OnToggleFavorite -> onToggleFavorite(input.id)
            is UserInput.OnDelete -> onDelete(input.id)
        }
    }

    private fun onToggleFavorite(id: String) {
        val all = allItems ?: return
        val item = all.findItem(id) ?: return
        val isFavorite = !item.isFavorite

        if (isFavorite && !isBelowFavoriteLimit(temporaryFavoriteCount)) return
        temporaryFavoriteCount += if (isFavorite) 1 else -1
        allItems = all.map { if (it.id == id) it.copy(isFavorite = isFavorite) else it }
        publishLoaded()
        // Optimistic: the UI changes right away, then DataStore re-emits the same list.
        viewModelScope.launch { historyRepository.setFavorite(item.url, isFavorite) }
    }

    private fun onDelete(id: String) {
        val all = allItems ?: return
        val item = all.findItem(id) ?: return

        temporaryEntryCount--
        if (item.isFavorite) temporaryFavoriteCount--
        allItems = all.filterNot { it.id == id }
        vanishing[id] = item.copy(isVanishing = true)
        publishLoaded()
        viewModelScope.launch { historyRepository.remove(item.url) }
        viewModelScope.launch {
            delay(ROW_VANISH_DURATION_MS.milliseconds)
            vanishing.remove(id)
            publishLoaded()
        }
    }

    private fun publishLoaded() {
        val all = allItems ?: return
        uiState.value = Loaded(
            items = all.withVanishing(vanishing.values).filteredBy(query),
            replayCount = temporaryEntryCount,
            query = query,
            canAddFavorite = isBelowFavoriteLimit(temporaryFavoriteCount),
        )
    }

    private fun List<ReplayHistoryItemUiItem>.findItem(id: String): ReplayHistoryItemUiItem? =
        firstOrNull { it.id == id }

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

internal fun List<ReplayHistoryItemUiItem>.filteredBy(query: String): List<ReplayHistoryItemUiItem> {
    val search = query.trim()
    if (search.isEmpty()) return this
    return filter {
        it.name?.contains(search, ignoreCase = true) == true ||
                it.id.contains(search, ignoreCase = true)
    }
}
