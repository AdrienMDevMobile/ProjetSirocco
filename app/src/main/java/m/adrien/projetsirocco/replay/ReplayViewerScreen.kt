package m.adrien.projetsirocco.replay

import android.webkit.WebView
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
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.collectLatest
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.history.data.ReplayTitleScript
import m.adrien.projetsirocco.replay.component.DBAndroidWebView
import m.adrien.projetsirocco.replay.component.ReplayControlBoard
import m.adrien.projetsirocco.replay.component.SearchTopBar
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.script.HideOpponentFaceDownDefStatsScript
import m.adrien.projetsirocco.replay.uiState.ReplayControlBoardUiState
import m.adrien.projetsirocco.replay.viewmodel.ReplayViewerViewModel
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun ReplayViewerScreen(
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReplayViewerViewModel = viewModel(factory = ReplayViewerViewModel.Factory)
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

    // Observe the refreshPage StateFlow and reload the current page on each event
    LaunchedEffect(viewModel) {
        viewModel.refreshPage.collectLatest { event ->
            event?.getValue()?.let {
                webView?.reload()
            }
        }
    }

    // Observe the runHideOpponentStatsScript StateFlow and (de)activate the hiding script
    LaunchedEffect(viewModel) {
        viewModel.runHideOpponentStatsScript.collectLatest { event ->
            event?.getValue()?.let { enabled ->
                webView?.evaluateJavascript(
                    if (enabled) {
                        HideOpponentFaceDownDefStatsScript.START
                    } else {
                        HideOpponentFaceDownDefStatsScript.STOP
                    },
                    null
                )
            }
        }
    }

    // Observe the extractReplayTitle StateFlow and send the page's players back for the history
    LaunchedEffect(viewModel) {
        viewModel.extractReplayTitle.collectLatest { event ->
            event?.getValue()?.let {
                webView?.evaluateJavascript(ReplayTitleScript.GET) { result ->
                    viewModel.onUserInput(
                        ReplayViewerViewModel.UserInput.OnReplayTitleExtracted(result)
                    )
                }
            }
        }
    }

    ReplayViewerScreenUi(
        writtenUrl = writtenUrl,
        currentUrl = currentUrl,
        replayControlBoardUiState = replayControlBoardUiState,
        defineWebView = { wv ->
            webView = wv
        },
        onEditUrl = { newVal ->
            viewModel.onUserInput(ReplayViewerViewModel.UserInput.OnWriteUrl(newVal))
        },
        onSearch = {
            viewModel.onUserInput(ReplayViewerViewModel.UserInput.OnSearch)
        },
        onRefresh = {
            viewModel.onUserInput(ReplayViewerViewModel.UserInput.OnRefresh)
        },
        onReplayActionClick = { replayAction ->
            viewModel.onUserInput(ReplayViewerViewModel.UserInput.OnReplayAction(replayAction))
        },
        onPageFinished = {
            viewModel.onUserInput(ReplayViewerViewModel.UserInput.OnPageFinishedLoading)
        },
        onOpenHistory = onOpenHistory,
        modifier = modifier,
    )
}

@Composable
fun ReplayViewerScreenUi(
    writtenUrl: String,
    currentUrl: String?,
    replayControlBoardUiState: ReplayControlBoardUiState,
    defineWebView: (WebView) -> Unit,
    onEditUrl: (String) -> Unit,
    onSearch: () -> Unit,
    onRefresh: () -> Unit,
    onReplayActionClick: (ReplayAction) -> Unit,
    onPageFinished: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ReplayViewerScreenUiAroundWebView(
        writtenUrl = writtenUrl,
        currentUrl = currentUrl,
        replayControlBoardUiState = replayControlBoardUiState,
        onEditUrl = onEditUrl,
        onSearch = onSearch,
        onRefresh = onRefresh,
        onReplayActionClick = onReplayActionClick,
        onOpenHistory = onOpenHistory,
        modifier = modifier,
    ) { loadedUrl, modifier ->
        DBAndroidWebView(loadedUrl, defineWebView, onPageFinished, modifier)
    }
}

@Composable
fun ReplayViewerScreenUiAroundWebView(
    writtenUrl: String,
    currentUrl: String?,
    replayControlBoardUiState: ReplayControlBoardUiState,
    onEditUrl: (String) -> Unit,
    onSearch: () -> Unit,
    onRefresh: () -> Unit,
    onReplayActionClick: (ReplayAction) -> Unit,
    onOpenHistory: () -> Unit,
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
                onRefresh,
                onOpenHistory,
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
        ReplayViewerScreenUiAroundWebView(
            writtenUrl = "https://www.duelingbook.com/replay",
            currentUrl = "https://www.duelingbook.com/replay",
            replayControlBoardUiState = ReplayControlBoardUiState(
                isAutoPlayOn = true
            ),
            onEditUrl = {},
            onSearch = {},
            onRefresh = {},
            onReplayActionClick = {},
            onOpenHistory = {},
        ) { _, modifier ->
            Box(modifier = modifier.then(Modifier.background(Color.Blue)))
        }
    }
}

@Preview
@Composable
fun PreviewReplayViewerNoUrl() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUiAroundWebView(
            writtenUrl = "",
            currentUrl = "",
            replayControlBoardUiState = ReplayControlBoardUiState(
                isAutoPlayOn = true
            ),
            onEditUrl = {},
            onSearch = {},
            onRefresh = {},
            onReplayActionClick = {},
            onOpenHistory = {},
        ) { _, modifier ->
            Box(modifier = modifier.then(Modifier.background(Color.Red)))
        }
    }
}