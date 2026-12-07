package m.adrien.projetsirocco.replay.script

import org.intellij.lang.annotations.Language

// The page fills its global replay_arr once the replay data has arrived. Next or fast forward
// clicked before that runs the page's timer on an empty list, which disables next_btn for good.
object ReplayReadyScript {

    @Language("JavaScript")
    const val GET = """
        (function () {
          if (typeof replay_arr === 'undefined' || !Array.isArray(replay_arr)) return null;
          return replay_arr.length > 0;
        })();
    """

    // null when the page no longer exposes replay_arr, so a page change can't lock the board.
    fun parseResult(raw: String?): Boolean? = when (raw?.trim()) {
        "true" -> true
        "false" -> false
        else -> null
    }
}
