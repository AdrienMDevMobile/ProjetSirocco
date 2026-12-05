package m.adrien.projetsirocco.replay.script

import android.content.Context

// #field_stats shows the real ATK/DEF of the opponent's face-down defense monsters. There is no
// DOM container per zone: #om{N}_txt is matched to its card by position.
// start blanks those texts and keeps the original in data-sirocco-original-text, so it can be put
// back once the card is flipped, destroyed or switched to attack. stop restores every text.
// Known limits: if duelingbook's layout changes, the position match fails silently and nothing is
// hidden; if jQuery is missing, the first sweep() throws before stop() is exposed.
object HideOpponentFaceDownDefStatsScript {

    private const val START_PATH = "scripts/hide_opponent_face_down_def_stats_start.js"
    private const val STOP_PATH = "scripts/hide_opponent_face_down_def_stats_stop.js"

    fun start(context: Context): String = read(context, START_PATH)

    fun stop(context: Context): String = read(context, STOP_PATH)

    private fun read(context: Context, path: String): String =
        context.assets.open(path).bufferedReader().use { it.readText() }
}
