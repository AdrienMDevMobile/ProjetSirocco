package m.adrien.projetsirocco.replay.data

sealed interface ReplayAction {
    data object Play: ReplayAction
    data object Pause: ReplayAction
    data object FastForward: ReplayAction
    data object NextPlay: ReplayAction
    data object NextGame: ReplayAction
    data object ShowNextGameHint: ReplayAction
    data object HideHand: ReplayAction
    data object ShowHand: ReplayAction
    data object ShowBoth: ReplayAction
    data object AutoPlay: ReplayAction
    data object ToggleHideOpponentStats: ReplayAction
    data object CloseView: ReplayAction
}

fun ReplayAction.toJsonButtonId(): String = when(this){
    ReplayAction.AutoPlay -> throw Error("No json button for auto play")
    ReplayAction.ToggleHideOpponentStats -> throw Error("No json button for toggling hide opponent stats")
    ReplayAction.ShowNextGameHint -> throw Error("No json button for the next game hint")
    ReplayAction.FastForward -> "fast_btn"
    ReplayAction.HideHand -> "show_rb"
    ReplayAction.NextPlay -> "next_btn"
    ReplayAction.NextGame -> "next_game_btn"
    ReplayAction.Pause -> "pause_replay_btn"
    ReplayAction.Play -> "play_btn"
    ReplayAction.ShowBoth -> "show2_rb"
    ReplayAction.ShowHand -> "show1_rb"
    ReplayAction.CloseView -> throw Error("No json button id for closing the view panel")
}
