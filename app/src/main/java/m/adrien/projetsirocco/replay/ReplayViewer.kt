package m.adrien.projetsirocco.replay

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import m.adrien.projetsirocco.replay.DBUrls.hasDBReplayUrl
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun ReplayViewer(
    url: String,
    modifier: Modifier = Modifier,
    androidView: @Composable (String, WebView?, Modifier) -> Unit = { url, webView, modifier ->
        ReplayAndroidView(
            url = url,
            webView = webView,
            modifier = modifier,
        )
    },
) {
    var url by remember { mutableStateOf(url) }
    val webView by remember {
        mutableStateOf<WebView?>(null)
    }

    Scaffold(
        modifier = modifier,
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            SearchTopBar(
                url,
                onSearch = {},
                onEditUrl = { newVal ->
                    url = newVal
                })
            if (url.hasDBReplayUrl()) {
                androidView(
                    url,
                    webView,
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

                ReplayControlBoard { replayActions ->
                    injectAction(webView, replayActions)
                }
            } else {
                Text("Please load a DB link")
            }

        }
    }
}

@Composable
fun ReplayAndroidView(url: String, webView: WebView?, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                webViewClient = WebViewClient()
                loadUrl(url)
            }
        },
        update = {
            webView?.loadUrl(url)
        },
        modifier = modifier,
    )
}

private fun injectAction(webView: WebView?, replayActions: ReplayActions) {
    webView?.evaluateJavascript(
        "document.getElementById('${replayActions.elementId}').click();",
        null
    )
}

@Preview
@Composable
fun PreviewReplayViewer() {
    ProjetSiroccoTheme {
        ReplayViewer(
            "https://www.duelingbook.com/replay",
            androidView = { _, _, modifier ->
                Box(modifier.then(Modifier.background(Color.DarkGray)))
            }
        )
    }
}

@Preview
@Composable
fun PreviewReplayViewerNoUrl() {
    ProjetSiroccoTheme {
        ReplayViewer(
            "",
            androidView = { _, _, modifier ->
                Box(modifier.then(Modifier.background(Color.Red)))
            }
        )
    }
}