package m.adrien.projetsirocco.replay.uiState

sealed interface ReplayTitleUiState {
    data object Loading : ReplayTitleUiState
    data class Found(val title: String) : ReplayTitleUiState
    data class NotFound(val replayId: String?) : ReplayTitleUiState
}

fun headerTitle(currentUrl: String?, title: ReplayTitleUiState): ReplayTitleUiState? =
    if (currentUrl.isNullOrBlank()) null else title
