package m.adrien.projetsirocco.replay

enum class ReplayActions(val elementId: String) {
    PLAY("play_btn"),
    PAUSE("pause_replay_btn"),
    FAST_FORWARD("fast_btn"),
    NEXT_PLAY("next_btn"),
    HIDE_HAND("show_rb"),
    SHOW_HAND("show1_rb"),
    SHOW_BOTH("show2_rb")
}