package m.adrien.projetsirocco.replay.uiState

import m.adrien.projetsirocco.replay.data.ReplayAction

data class ReplayControlBoardUiState(
    val isAutoPlayOn: Boolean,
    val isHideOpponentStatsOn: Boolean = true,
    val selectedHandsMode: ReplayAction? = null,
    val areControlsEnabled: Boolean = false,
    val isNextGameHintVisible: Boolean = false,
    val openedViewPanelTitle: String? = null,
)
