package m.adrien.projetsirocco.replay.script

import android.webkit.ValueCallback
import android.webkit.WebView
fun injectAction(webView: WebView?, replayAction: String, onDone: (() -> Unit)? = null) {
    webView?.evaluateJavascript(
        "document.getElementById('$replayAction').click();",
        onDone?.let { done -> ValueCallback<String> { done() } }
    )
}
