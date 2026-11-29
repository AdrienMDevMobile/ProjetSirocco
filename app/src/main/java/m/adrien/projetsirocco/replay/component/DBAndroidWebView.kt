package m.adrien.projetsirocco.replay.component

import android.annotation.SuppressLint
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun DBAndroidWebView(
    loadedUrl: String,
    defineWebView: (WebView) -> Unit,
    onPageFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Tracks which URL is currently loaded in the WebView so `update` only calls loadUrl
    // when loadedUrl actually changed (e.g. a new search), not on every recomposition.
    var lastLoadedUrl by remember { mutableStateOf<String?>(null) }

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        onPageFinished()
                    }
                }
                // Cannot load replay if those two are disactivated
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                //The two are needed to see the full board
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true

                // Card images flickered between a sharp and a dull version (not in Chrome):
                // own GPU layer, isolated from Compose redraws, and full-resolution tiles.
                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                settings.offscreenPreRaster = true

                loadUrl(loadedUrl)
                lastLoadedUrl = loadedUrl
                defineWebView(this)
            }
        },
        update = { view ->
            // factory only runs once; without this, searching a new URL never reaches the
            // already-created WebView.
            if (loadedUrl != lastLoadedUrl) {
                view.loadUrl(loadedUrl)
                lastLoadedUrl = loadedUrl
            }
        },
        modifier = modifier,
    )
}
