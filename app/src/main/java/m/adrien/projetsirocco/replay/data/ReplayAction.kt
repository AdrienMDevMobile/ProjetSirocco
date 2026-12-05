package m.adrien.projetsirocco.replay.data

sealed interface ReplayAction {
    object Play: ReplayAction
    object Pause: ReplayAction
    object FastForward: ReplayAction
    object NextPlay: ReplayAction
    object NextGame: ReplayAction
    object ShowNextGameHint: ReplayAction
    object HideHand: ReplayAction
    object ShowHand: ReplayAction
    object ShowBoth: ReplayAction
    object AutoPlay: ReplayAction
    object ToggleHideOpponentStats: ReplayAction
    object CloseView: ReplayAction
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
