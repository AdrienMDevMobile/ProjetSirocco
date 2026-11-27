package m.adrien.projetsirocco.history.uiState

sealed interface ReplayHistoryUiState {

    // Until the history has been read once, so the empty state doesn't flash on opening.
    data object Loading : ReplayHistoryUiState

    data class Loaded(
        // Already filtered by the query: what the table shows.
        val items: List<ReplayHistoryItemUiItem>,
        // Whole history, for the header counter.
        val replayCount: Int,
        val query: String = "",
        val canAddFavorite: Boolean,
    ) : ReplayHistoryUiState
}
