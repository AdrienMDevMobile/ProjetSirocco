package m.adrien.projetsirocco.history.uiState

import m.adrien.projetsirocco.history.data.ReplayHistoryEntry

sealed interface ReplayHistoryUiState {

    // Until the history has been read once, so the empty state doesn't flash on opening.
    data object Loading : ReplayHistoryUiState

    data class Loaded(
        val items: List<ReplayHistoryItemUiItem>,
        val query: String = "",
        val canAddFavorite: Boolean,
    ) : ReplayHistoryUiState {
        val filteredItems: List<ReplayHistoryItemUiItem> = query.trim().let { search ->
            if (search.isEmpty()) {
                items
            } else {
                items.filter {
                    it.name?.contains(search, ignoreCase = true) == true ||
                        it.id.contains(search, ignoreCase = true)
                }
            }
        }
    }
}