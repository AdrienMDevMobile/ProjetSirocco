package m.adrien.projetsirocco.replay

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.collectLatest
import m.adrien.projetsirocco.R

@Composable
fun ReplayViewerScreen(
    modifier: Modifier = Modifier,
    viewModel: ReplayViewerViewModel = viewModel()
) {

    val writtenUrl by viewModel.writtenUrl.collectAsState()
    val currentUrl by viewModel.currentUrl.collectAsState()
    var webView by remember { mutableStateOf<WebView?>(null) }

    val replayControlBoardUiState by viewModel.replayControlBoardUiState.collectAsState()

    // Observe the injectAction StateFlow and handle new events
    LaunchedEffect(viewModel) {
        viewModel.injectAction.collectLatest { event ->
            event?.getValue()?.let { action ->
                injectAction(webView, action)
            }
        }
    }

    ReplayViewerScreenUi(
        writtenUrl = writtenUrl,
        currentUrl = currentUrl,
        replayControlBoardUiState = replayControlBoardUiState,
        onEditUrl = { newVal ->
            viewModel.onUserInput(ReplayViewerViewModel.UserInput.OnWriteUrl(newVal))
        },
        onSearch = {
            viewModel.onUserInput(ReplayViewerViewModel.UserInput.OnSearch)
        },
        onReplayActionClick = { replayAction ->
            viewModel.onUserInput(
                ReplayViewerViewModel.UserInput.OnReplayAction(
                    replayAction
                )
            )
        },
        defineWebView = { wv ->
            webView = wv
        },
        modifier = modifier,
    )
}

@Composable
fun ReplayViewerScreenUi(
    writtenUrl: String,
    currentUrl: String?,
    replayControlBoardUiState: ReplayControlBoardUiState,
    onEditUrl: (String) -> Unit,
    onSearch: () -> Unit,
    onReplayActionClick: (ReplayAction) -> Unit,
    defineWebView: (WebView) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            SearchTopBar(
                writtenUrl,
                onEditUrl,
                onSearch,
            )
            if (currentUrl.isNullOrBlank()) {
                Text(stringResource(R.string.load_db_warning))
            } else {
                currentUrl.let { loadedUrl ->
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
                                loadUrl(loadedUrl)
                                defineWebView(this)
                            }
                        },
                        /*update = { webView ->
                                        if (currentUrl != url) {
                                            webView.loadUrl(loadedUrl)
                                        }
                                    },*/
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )

                    ReplayControlBoard(replayControlBoardUiState, onReplayActionClick)
                }
            }
        }
    }
}

private fun injectAction(webView: WebView?, replayAction: String) {
    webView?.evaluateJavascript(
        "document.getElementById('$replayAction').click();",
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