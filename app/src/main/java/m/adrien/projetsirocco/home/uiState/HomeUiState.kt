package m.adrien.projetsirocco.home.uiState

import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem

data class HomeUiState(
    val search: UrlSearchState = UrlSearchState(),
    val replays: HomeReplaysState = HomeReplaysState.Loading,
)

data class UrlSearchState(
    val url: String = "",
    val showError: Boolean = false,
)

sealed interface HomeReplaysState {

    data object Loading : HomeReplaysState

    data class Loaded(
        val recent: List<ReplayHistoryItemUiItem>,
        val favorites: List<ReplayHistoryItemUiItem>,
        // On every stored favorite, not only the ones shown.
        val canAddFavorite: Boolean,
    ) : HomeReplaysState
}
