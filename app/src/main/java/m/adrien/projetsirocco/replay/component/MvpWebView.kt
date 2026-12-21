package m.adrien.projetsirocco.replay.component

import android.annotation.SuppressLint
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

const val MVP_REPLAY_URL = "https://www.duelingbook.com/replay?id=174016-87998872"

// Minimal copy of DBAndroidWebView, without scripts, to test proportions and flicker on their own.
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MvpWebView(
    url: String,
    onCreated: (WebView) -> Unit,
    onPageFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) = onPageFinished()
                }
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                settings.offscreenPreRaster = true
                loadUrl(url)
                onCreated(this)
            }
        },
        onRelease = { it.destroy() },
        modifier = modifier,
    )
}
