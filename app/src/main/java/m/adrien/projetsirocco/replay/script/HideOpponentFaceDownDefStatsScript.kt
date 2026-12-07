package m.adrien.projetsirocco.replay.script

import android.content.Context

object HideOpponentFaceDownDefStatsScript {

    private const val START_PATH = "scripts/hide_opponent_face_down_def_stats_start.js"
    private const val STOP_PATH = "scripts/hide_opponent_face_down_def_stats_stop.js"

    fun start(context: Context): String = read(context, START_PATH)

    fun stop(context: Context): String = read(context, STOP_PATH)

    private fun read(context: Context, path: String): String =
        context.assets.open(path).bufferedReader().use { it.readText() }
}
