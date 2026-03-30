package m.adrien.projetsirocco.replay

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
) {
    var currentUrl by remember { mutableStateOf(url) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    Scaffold(
        modifier = modifier,
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            SearchTopBar(
                currentUrl,
                onSearch = {
                },
                onEditUrl = { newVal ->
                    currentUrl = newVal
                })

            if (currentUrl.hasDBReplayUrl()) {
                AndroidView(
                    factory = { context ->
                        WebView(context).apply {
                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    // Réajuste la taille après le chargement
                                    //view?.loadUrl("javascript:document.documentElement.style.width = document.documentElement.scrollWidth + 'px';")
                                }
                            }
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.setSupportZoom(true)
                            settings.builtInZoomControls = false
                            settings.displayZoomControls = false
                            loadUrl(currentUrl)
                            webView = this
                        }
                    },
                    update = { webView ->
                        if (currentUrl != url) {
                            webView.loadUrl(currentUrl)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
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

private fun injectAction(webView: WebView?, replayActions: ReplayActions) {
    webView?.evaluateJavascript(
        "document.getElementById('${replayActions.elementId}').click();",
        null
    )
}

/*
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
}*/