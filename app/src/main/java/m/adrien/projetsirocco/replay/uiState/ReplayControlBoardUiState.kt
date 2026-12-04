package m.adrien.projetsirocco.replay.uiState

import m.adrien.projetsirocco.replay.data.ReplayAction

data class ReplayControlBoardUiState(
    val isAutoPlayOn: Boolean,
    val isHideOpponentStatsOn: Boolean = true,
    // Last of HIDE_HAND / SHOW_HAND / SHOW_BOTH pressed, highlighted in the Hands selector.
    val handsMode: ReplayAction = ReplayAction.SHOW_BOTH,
    // False while duel.js is still loading the replay: the board is hidden and inactive.
    val isReplayLoaded: Boolean = false,
    val isNextGameHintVisible: Boolean = false,
    // Title of duelingbook's #view panel, null while the panel is hidden.
    val viewPanelTitle: String? = null,
)
