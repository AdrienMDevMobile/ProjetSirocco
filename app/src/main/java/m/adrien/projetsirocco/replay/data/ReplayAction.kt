package m.adrien.projetsirocco.replay.data

sealed interface ReplayAction {
    object PLAY: ReplayAction
    object PAUSE: ReplayAction
    object FAST_FORWARD: ReplayAction
    object NEXT_PLAY: ReplayAction
    object NEXT_GAME: ReplayAction
    object SHOW_NEXT_GAME_HINT: ReplayAction
    object HIDE_HAND: ReplayAction
    object SHOW_HAND: ReplayAction
    object SHOW_BOTH: ReplayAction
    object AUTO_PLAY: ReplayAction
    object TOGGLE_HIDE_OPPONENT_STATS: ReplayAction
    object CLOSE_VIEW: ReplayAction
}

fun ReplayAction.toJsonButtonId(): String = when(this){
    ReplayAction.AUTO_PLAY -> throw Error("No json button for auto play")
    ReplayAction.TOGGLE_HIDE_OPPONENT_STATS -> throw Error("No json button for toggling hide opponent stats")
    ReplayAction.SHOW_NEXT_GAME_HINT -> throw Error("No json button for the next game hint")
    ReplayAction.FAST_FORWARD -> "fast_btn"
    ReplayAction.HIDE_HAND -> "show_rb"
    ReplayAction.NEXT_PLAY -> "next_btn"
    ReplayAction.NEXT_GAME -> "next_game_btn"
    ReplayAction.PAUSE -> "pause_replay_btn"
    ReplayAction.PLAY -> "play_btn"
    ReplayAction.SHOW_BOTH -> "show2_rb"
    ReplayAction.SHOW_HAND -> "show1_rb"
    ReplayAction.CLOSE_VIEW -> throw Error("No json button id for closing the view panel")
}