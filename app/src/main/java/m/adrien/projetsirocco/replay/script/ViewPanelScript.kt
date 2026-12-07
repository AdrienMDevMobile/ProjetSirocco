package m.adrien.projetsirocco.replay.script

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.intellij.lang.annotations.Language

// Duelingbook's #view panel (for instance : graveyard open)
// GET returns null while it is hidden, otherwise the text of its
// title_txt ('' if there is none).
object ViewPanelScript {

    @Language("JavaScript")
    const val GET = """
        (function () {
          var view = document.getElementById('view');
          if (!view || view.getClientRects().length === 0) return null;
          if (window.getComputedStyle(view).visibility === 'hidden') return null;
          var title = view.querySelector('#title_txt, .title_txt');
          return title ? title.textContent.trim() : '';
        })();
    """

    // exit_btn is a class, not an id: the one inside #view closes it.
    @Language("JavaScript")
    const val CLOSE = """
        (function () {
          var exit = document.querySelector('#view .exit_btn');
          if (exit) exit.click();
        })();
    """

    // evaluateJavascript hands back the result JSON-encoded ("\"Title\"", "\"\"" or "null").
    fun parseResult(raw: String?): String? =
        try {
            raw?.let { Json.decodeFromString<String?>(it) }?.trim()
        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
}
