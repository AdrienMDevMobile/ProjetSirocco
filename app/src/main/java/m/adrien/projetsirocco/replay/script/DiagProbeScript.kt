package m.adrien.projetsirocco.replay.script

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import org.intellij.lang.annotations.Language

// shortcut: temporary diagnostics for the board flicker, delete once the cause is found.
const val DIAG_TAG = "SiroccoDiag"

// Holds the Application context, which lives as long as the process: no leak.
@SuppressLint("StaticFieldLeak")
object Diag {
    lateinit var context: Context
    private val main = Handler(Looper.getMainLooper())
    private var toast: Toast? = null

    // Cancels the previous toast: queued toasts would show seconds after the event in the video.
    fun show(message: String) {
        Log.d(DIAG_TAG, message)
        main.post {
            toast?.cancel()
            toast = Toast.makeText(context, message, Toast.LENGTH_SHORT).also { it.show() }
        }
    }
}

object DiagProbeScript {

    const val CONSOLE_PREFIX = "[SiroccoDiag] "

    // Each change of the field's DOM goes to the console, forwarded to Diag by the WebView:
    // a drop while the screen goes blank tells a real DOM change from a missed repaint.
    @Language("JavaScript")
    const val START = """
        (function () {
          if (window.__siroccoDiag) return;
          window.__siroccoDiag = true;
          var last = '';
          function vis(el) {
            if (!el || el.getClientRects().length === 0) return 0;
            var s = getComputedStyle(el);
            return s.visibility !== 'hidden' && s.opacity !== '0' ? 1 : 0;
          }
          setInterval(function () {
            var cards = document.querySelectorAll('#field > .card'), shown = 0;
            cards.forEach(function (c) { shown += vis(c); });
            var state = 'cards=' + cards.length + ' shown=' + shown +
              ' field=' + vis(document.getElementById('field')) +
              ' replay=' + (typeof replay_arr !== 'undefined' && replay_arr ? replay_arr.length : 'none');
            if (state !== last) {
              console.log('[SiroccoDiag] t=' + Math.round(performance.now()) + 'ms ' + state);
              last = state;
            }
          }, 200);
        })();
    """
}
