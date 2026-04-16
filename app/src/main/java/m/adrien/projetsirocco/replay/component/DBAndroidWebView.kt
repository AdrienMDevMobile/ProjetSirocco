package m.adrien.projetsirocco.replay.component

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun DBAndroidWebView(
    loadedUrl: String,
    defineWebView: (WebView) -> Unit,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = object : WebViewClient() {}
                // Cannot load replay if those two are disactivated
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                //The two are needed to see the full board
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true

                //TODO Load url
                loadUrl(loadedUrl)
                defineWebView(this)
            }
        },
        modifier = modifier,
    )
}