package m.adrien.projetsirocco.home.uiState

import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem

sealed interface HomeUiState {

    data object Loading : HomeUiState

    data class Loaded(
        val recent: List<ReplayHistoryItemUiItem>,
        val favorites: List<ReplayHistoryItemUiItem>,
        // On every stored favorite, not only the ones shown.
        val canAddFavorite: Boolean,
    ) : HomeUiState
}
