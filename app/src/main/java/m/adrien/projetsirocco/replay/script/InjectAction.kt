package m.adrien.projetsirocco.replay.script

import android.util.Log
import android.webkit.WebView
import org.intellij.lang.annotations.Language

private const val TAG = "InjectAction"

fun injectAction(webView: WebView?, replayAction: String, onDone: (() -> Unit)? = null) {
    webView?.evaluateJavascript(
        @Language("JavaScript")
        """
        (function () {
          var el = document.getElementById('$replayAction');
          if (!el) return false;
          el.click();
          return true;
        })();
        """
    ) { result ->
        Diag.show("clicked $replayAction -> $result")
        // A missing element means duelingbook renamed the button's id.
        if (result == "false") Log.w(TAG, "No element with id '$replayAction'")
        onDone?.invoke()
    }
}
