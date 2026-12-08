package m.adrien.projetsirocco.replay.script

import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.data.toJsonButtonId
import org.intellij.lang.annotations.Language

data class PageSnapshot(
    // null when the page no longer exposes replay_arr, so a page change can't lock the board.
    val isReady: Boolean? = null,
    val title: String? = null,
    val handsMode: ReplayAction? = null,
)

object PageSnapshotScript {

    @Language("JavaScript")
    const val GET = """
        (function () {
          function read(f) {
            try { return f(); } catch (e) { return undefined; }
          }
          function username(n) {
            var el = document.querySelector('#avatar' + n + ' .username_txt');
            return el ? el.textContent.trim() : '';
          }
          return {
            ready: read(function () {
              if (typeof replay_arr === 'undefined' || !Array.isArray(replay_arr)) return null;
              return replay_arr.length > 0;
            }),
            title: read(function () {
              var p1 = username(1);
              var p2 = username(2);
              return (p1 && p2) ? p1 + ' vs ' + p2 : null;
            }),
            handsModeId: read(function () {
              var checked = document.querySelector('input[name="show"]:checked');
              return checked ? checked.id : null;
            })
          };
        })();
    """

    private const val USERNAME_PLACEHOLDER = "username"

    private val handsModes = listOf(ReplayAction.HideHand, ReplayAction.ShowHand, ReplayAction.ShowBoth)

    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    private data class RawSnapshot(
        val ready: Boolean? = null,
        val title: String? = null,
        val handsModeId: String? = null,
    )

    // evaluateJavascript hands back the object JSON-encoded, without the fields that threw.
    fun parseResult(raw: String?): PageSnapshot {
        val snapshot = try {
            raw?.let { json.decodeFromString<RawSnapshot?>(it) }
        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        } ?: return PageSnapshot()
        return PageSnapshot(
            isReady = snapshot.ready,
            title = snapshot.title?.trim()?.takeIf { it.isNotEmpty() && !isPlaceholder(it) },
            handsMode = handsModes.firstOrNull { it.toJsonButtonId() == snapshot.handsModeId },
        )
    }

    private fun isPlaceholder(title: String): Boolean =
        title.split(" vs ").any { it.trim().equals(USERNAME_PLACEHOLDER, ignoreCase = true) }
}
