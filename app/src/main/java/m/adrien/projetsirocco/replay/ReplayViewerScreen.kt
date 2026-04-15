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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.collectLatest
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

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

    ReplayViewerScreenUiWithWebView(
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
fun ReplayViewerScreenUiWithWebView(
    writtenUrl: String,
    currentUrl: String?,
    replayControlBoardUiState: ReplayControlBoardUiState,
    onEditUrl: (String) -> Unit,
    onSearch: () -> Unit,
    onReplayActionClick: (ReplayAction) -> Unit,
    defineWebView: (WebView) -> Unit,
    modifier: Modifier = Modifier,
) {
    ReplayViewerScreenUi(
        writtenUrl = writtenUrl,
        currentUrl = currentUrl,
        replayControlBoardUiState = replayControlBoardUiState,
        onEditUrl = onEditUrl,
        onSearch = onSearch,
        onReplayActionClick = onReplayActionClick,
        modifier = modifier,
        webView = { loadedUrl, modifier ->
            DBAndroidWebView(loadedUrl, defineWebView, modifier)
        }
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
    modifier: Modifier = Modifier,
    webView: @Composable (String, Modifier) -> Unit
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
                    webView(
                        loadedUrl, Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                    ReplayControlBoard(replayControlBoardUiState, onReplayActionClick)
                }
            }
        }
    }
}

@Composable
private fun DBAndroidWebView(
    loadedUrl: String,
    defineWebView: (WebView) -> Unit,
    modifier: Modifier = Modifier,
) {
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
        modifier = modifier,
    )
}

private fun injectAction(webView: WebView?, replayAction: String) {
    webView?.evaluateJavascript(
        "document.getElementById('$replayAction').click();",
        null
    )
}

@Preview
@Composable
fun PreviewReplayViewer() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUi(
            writtenUrl = "https://www.duelingbook.com/replay",
            currentUrl = "https://www.duelingbook.com/replay",
            replayControlBoardUiState = ReplayControlBoardUiState(
                isAutoPlayOn = true
            ),
            onEditUrl = {},
            onSearch = {},
            onReplayActionClick = {},
            webView = { _, modifier ->
                Box(modifier = modifier.then(Modifier.background(Color.Red)))
            },
        )
    }
}

@Preview
@Composable
fun PreviewReplayViewerNoUrl() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUi(
            writtenUrl = "",
            currentUrl = "",
            replayControlBoardUiState = ReplayControlBoardUiState(
                isAutoPlayOn = true
            ),
            onEditUrl = {},
            onSearch = {},
            onReplayActionClick = {},
            webView = { _, modifier ->
                Box(modifier = modifier.then(Modifier.background(Color.Red)))
            },
        )
    }
}