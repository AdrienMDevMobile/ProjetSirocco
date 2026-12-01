package m.adrien.projetsirocco.replay.uiState

data class ReplayFavoriteUiState(
    // False when the current url has no replay id, or when the favorites limit is reached.
    val isEnabled: Boolean = false,
    val isFavorite: Boolean = false,
    val isAddedMessageVisible: Boolean = false,
)
