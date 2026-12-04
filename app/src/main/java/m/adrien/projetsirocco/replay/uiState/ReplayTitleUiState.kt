package m.adrien.projetsirocco.replay.uiState

import m.adrien.projetsirocco.history.data.dbReplayId

sealed interface ReplayTitleUiState {
    data object Loading : ReplayTitleUiState
    data class Found(val title: String) : ReplayTitleUiState
    data class NotFound(val replayId: String?) : ReplayTitleUiState
}

// A title already found for this replay survives a reload whose extraction gives up.
fun ReplayTitleUiState.afterExtractionGaveUp(url: String?): ReplayTitleUiState =
    this as? ReplayTitleUiState.Found ?: ReplayTitleUiState.NotFound(url?.dbReplayId())

fun headerTitle(currentUrl: String?, title: ReplayTitleUiState): ReplayTitleUiState? =
    if (currentUrl.isNullOrBlank()) null else title
