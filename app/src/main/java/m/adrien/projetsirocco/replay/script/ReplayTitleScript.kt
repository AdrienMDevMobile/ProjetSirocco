package m.adrien.projetsirocco.replay.script

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.intellij.lang.annotations.Language

// Reads both players' usernames from the replay page. duel.js fills
// `#avatar1 .username_txt` / `#avatar2 .username_txt` asynchronously once the replay data has
// loaded, so this can still return '' right after onPageFinished: the caller retries.
object ReplayTitleScript {

    @Language("JavaScript")
    const val GET = """
        (function () {
          function username(n) {
            var el = document.querySelector('#avatar' + n + ' .username_txt');
            return el ? el.textContent.trim() : '';
          }
          var p1 = username(1);
          var p2 = username(2);
          return (p1 && p2) ? p1 + ' vs ' + p2 : '';
        })();
    """

    // Text of .username_txt before duel.js fills in the real names.
    private const val USERNAME_PLACEHOLDER = "username"

    // evaluateJavascript hands back the result JSON-encoded ("\"A vs B\"", "\"\"" or "null").
    fun parseResult(raw: String?): String? =
        try {
            raw?.let { Json.decodeFromString<String?>(it) }?.trim()
                ?.takeIf { it.isNotEmpty() && !isPlaceholder(it) }
        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }

    fun isPlaceholder(title: String): Boolean =
        title.split(" vs ").any { it.trim().equals(USERNAME_PLACEHOLDER, ignoreCase = true) }
}
