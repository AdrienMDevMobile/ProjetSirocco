package m.adrien.projetsirocco.replay.script

import android.webkit.WebView
fun injectAction(webView: WebView?, replayAction: String) {
    webView?.evaluateJavascript(
        "document.getElementById('$replayAction').click();",
        null
    )
}