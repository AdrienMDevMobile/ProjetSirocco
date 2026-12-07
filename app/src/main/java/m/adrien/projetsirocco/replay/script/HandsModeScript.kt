package m.adrien.projetsirocco.replay.script

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.data.toJsonButtonId
import org.intellij.lang.annotations.Language

// The page restores its hands radio from localStorage only once the replay data has loaded,
// so it can differ from the radio checked in the HTML.
object HandsModeScript {

    @Language("JavaScript")
    const val GET = """
        (function () {
          var checked = document.querySelector('input[name="show"]:checked');
          return checked ? checked.id : null;
        })();
    """

    private val handsModes = listOf(ReplayAction.HideHand, ReplayAction.ShowHand, ReplayAction.ShowBoth)

    // evaluateJavascript hands back the result JSON-encoded ("\"show1_rb\"" or "null").
    fun parseResult(raw: String?): ReplayAction? {
        val id = try {
            raw?.let { Json.decodeFromString<String?>(it) }
        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        } ?: return null
        return handsModes.firstOrNull { it.toJsonButtonId() == id }
    }
}
