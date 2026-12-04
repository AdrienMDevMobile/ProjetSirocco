package m.adrien.projetsirocco.replay

import android.webkit.WebView
import androidx.compose.foundation.background
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.movableContentOf
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import m.adrien.projetsirocco.replay.component.FloatingUrlBar
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import m.adrien.projetsirocco.replay.component.ReplayLeftRail
import m.adrien.projetsirocco.replay.component.ReplayRightRail
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.collectLatest
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.history.data.ReplayTitleScript
import m.adrien.projetsirocco.replay.component.DBAndroidWebView
import m.adrien.projetsirocco.replay.component.FavoriteAddedMessageOverlay
import m.adrien.projetsirocco.replay.component.ReplayControlBoard
import m.adrien.projetsirocco.replay.component.SearchTopBar
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.script.HideOpponentFaceDownDefStatsScript
import m.adrien.projetsirocco.replay.uiState.ReplayControlBoardUiState
import m.adrien.projetsirocco.replay.uiState.ReplayFavoriteUiState
import m.adrien.projetsirocco.replay.viewmodel.ReplayViewerViewModel
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayBackground
import m.adrien.projetsirocco.ui.theme.ReplayGradientTop
import m.adrien.projetsirocco.ui.theme.ReplayText2

@Composable
fun ReplayViewerScreen(
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReplayViewerViewModel = viewModel(factory = ReplayViewerViewModel.Factory)
) {
    val writtenUrl by viewModel.writtenUrl.collectAsState()
    val currentUrl by viewModel.currentUrl.collectAsState()
    val isSearchOpen by viewModel.isSearchOpen.collectAsState()
    var webView by remember { mutableStateOf<WebView?>(null) }

    val replayControlBoardUiState by viewModel.replayControlBoardUiState.collectAsState()
    val favoriteUiState by viewModel.favoriteUiState.collectAsState()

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
        favoriteUiState = favoriteUiState,
        isSearchOpen = isSearchOpen,
        defineWebView = { wv ->
            webView = wv
        },
        onEditUrl = { newVal ->
            viewModel.onUserInput(ReplayViewerViewModel.UserInput.OnWriteUrl(newVal))
        },
        onSearch = {
            viewModel.onUserInput(ReplayViewerViewModel.UserInput.OnSearch)
        },
        onOpenSearch = {
            viewModel.onUserInput(ReplayViewerViewModel.UserInput.OnOpenSearch)
        },
        onCloseSearch = {
            viewModel.onUserInput(ReplayViewerViewModel.UserInput.OnCloseSearch)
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
        onToggleFavorite = {
            viewModel.onUserInput(ReplayViewerViewModel.UserInput.OnToggleFavorite)
        },
        onHome = onHome,
        modifier = modifier,
    )
}

@Composable
fun ReplayViewerScreenUi(
    writtenUrl: String,
    currentUrl: String?,
    replayControlBoardUiState: ReplayControlBoardUiState,
    favoriteUiState: ReplayFavoriteUiState,
    isSearchOpen: Boolean,
    defineWebView: (WebView) -> Unit,
    onEditUrl: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onRefresh: () -> Unit,
    onReplayActionClick: (ReplayAction) -> Unit,
    onPageFinished: () -> Unit,
    onToggleFavorite: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ReplayViewerScreenUiAroundWebView(
        writtenUrl = writtenUrl,
        currentUrl = currentUrl,
        replayControlBoardUiState = replayControlBoardUiState,
        favoriteUiState = favoriteUiState,
        isSearchOpen = isSearchOpen,
        onToggleFavorite = onToggleFavorite,
        onEditUrl = onEditUrl,
        onSearch = onSearch,
        onOpenSearch = onOpenSearch,
        onCloseSearch = onCloseSearch,
        onRefresh = onRefresh,
        onReplayActionClick = onReplayActionClick,
        onHome = onHome,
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
    favoriteUiState: ReplayFavoriteUiState,
    isSearchOpen: Boolean,
    onToggleFavorite: () -> Unit,
    onEditUrl: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onRefresh: () -> Unit,
    onReplayActionClick: (ReplayAction) -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
    webView: @Composable (String, Modifier) -> Unit
) {
    // Movable: rotating moves the same WebView to the other layout instead of recreating it,
    // so the replay is neither reloaded nor rewound.
    val currentWebView by rememberUpdatedState(webView)
    val board = remember {
        movableContentOf { url: String, boardModifier: Modifier -> currentWebView(url, boardModifier) }
    }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        ReplayViewerLandscapeLayout(
            writtenUrl = writtenUrl,
            currentUrl = currentUrl,
            replayControlBoardUiState = replayControlBoardUiState,
            favoriteUiState = favoriteUiState,
            isSearchOpen = isSearchOpen,
            onToggleFavorite = onToggleFavorite,
            onEditUrl = onEditUrl,
            onSearch = onSearch,
            onOpenSearch = onOpenSearch,
            onCloseSearch = onCloseSearch,
            onReplayActionClick = onReplayActionClick,
            onHome = onHome,
            board = board,
            modifier = modifier,
        )
    } else {
        ReplayViewerPortraitLayout(
            writtenUrl = writtenUrl,
            currentUrl = currentUrl,
            replayControlBoardUiState = replayControlBoardUiState,
            favoriteUiState = favoriteUiState,
            onToggleFavorite = onToggleFavorite,
            onEditUrl = onEditUrl,
            onSearch = onSearch,
            onRefresh = onRefresh,
            onReplayActionClick = onReplayActionClick,
            onHome = onHome,
            board = board,
            modifier = modifier,
        )
    }
}

@Composable
private fun ReplayViewerPortraitLayout(
    writtenUrl: String,
    currentUrl: String?,
    replayControlBoardUiState: ReplayControlBoardUiState,
    favoriteUiState: ReplayFavoriteUiState,
    onToggleFavorite: () -> Unit,
    onEditUrl: (String) -> Unit,
    onSearch: () -> Unit,
    onRefresh: () -> Unit,
    onReplayActionClick: (ReplayAction) -> Unit,
    onHome: () -> Unit,
    board: @Composable (String, Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ReplayBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        SearchTopBar(
            url = writtenUrl,
            onEditUrl = onEditUrl,
            onSearch = onSearch,
            onRefresh = onRefresh,
            onHome = onHome,
            isFavorite = favoriteUiState.isFavorite,
            isFavoriteEnabled = favoriteUiState.isEnabled,
            onToggleFavorite = onToggleFavorite,
        )
        if (currentUrl.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(R.string.load_db_warning), color = ReplayText2)
            }
        } else {
            // Free space around the board shows the mockup's radial gradient.
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .drawBehind {
                        drawRect(
                            Brush.radialGradient(
                                0f to ReplayGradientTop,
                                0.7f to ReplayBackground,
                                center = Offset(size.width / 2, 0f),
                                radius = size.width * 1.2f,
                            )
                        )
                    },
            ) {
                board(currentUrl, Modifier.fillMaxSize())
                FavoriteAddedMessageOverlay(
                    isVisible = favoriteUiState.isAddedMessageVisible,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
                )
            }
            ReplayControlBoard(replayControlBoardUiState, onReplayActionClick)
        }
    }
}

@Composable
private fun ReplayViewerLandscapeLayout(
    writtenUrl: String,
    currentUrl: String?,
    replayControlBoardUiState: ReplayControlBoardUiState,
    favoriteUiState: ReplayFavoriteUiState,
    isSearchOpen: Boolean,
    onToggleFavorite: () -> Unit,
    onEditUrl: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onReplayActionClick: (ReplayAction) -> Unit,
    onHome: () -> Unit,
    board: @Composable (String, Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasUrl = !currentUrl.isNullOrBlank()
    val keyboardController = LocalSoftwareKeyboardController.current
    val closeSearch = {
        keyboardController?.hide()
        onCloseSearch()
    }

    BackHandler(enabled = isSearchOpen) { closeSearch() }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(ReplayBackground),
    ) {
        ReplayLeftRail(
            favoriteUiState = favoriteUiState,
            controlUiState = replayControlBoardUiState,
            onHome = onHome,
            onToggleFavorite = onToggleFavorite,
            isSearchOpen = isSearchOpen,
            onToggleSearch = { if (isSearchOpen) closeSearch() else onOpenSearch() },
            onClick = onReplayActionClick,
            showControls = hasUrl,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color.Black)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
            contentAlignment = Alignment.Center,
        ) {
            if (currentUrl.isNullOrBlank()) {
                Text(
                    text = stringResource(R.string.load_db_warning),
                    color = ReplayText2,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            } else {
                board(currentUrl, Modifier.aspectRatio(LANDSCAPE_BOARD_ASPECT_RATIO))
                FavoriteAddedMessageOverlay(
                    isVisible = favoriteUiState.isAddedMessageVisible,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp),
                )
            }
            if (isSearchOpen) {
                FloatingUrlBar(
                    url = writtenUrl,
                    onEditUrl = onEditUrl,
                    onSearch = onSearch,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(12.dp),
                )
            }
        }
        if (hasUrl) {
            ReplayRightRail(
                uiState = replayControlBoardUiState,
                onClick = onReplayActionClick,
            )
        }
    }
}

// Board area of the reference screen (572 x 368 dp): to be checked on a real replay.
private const val LANDSCAPE_BOARD_ASPECT_RATIO = 572f / 368f

private fun injectAction(webView: WebView?, replayAction: String) {
    webView?.evaluateJavascript(
        "document.getElementById('$replayAction').click();",
        null
    )
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
fun PreviewReplayViewer() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUiAroundWebView(
            writtenUrl = "https://www.duelingbook.com/replay",
            currentUrl = "https://www.duelingbook.com/replay",
            replayControlBoardUiState = ReplayControlBoardUiState(
                isAutoPlayOn = true,
                isReplayLoaded = true,
            ),
            favoriteUiState = ReplayFavoriteUiState(
                isEnabled = true,
                isFavorite = true,
                isAddedMessageVisible = true,
            ),
            onToggleFavorite = {},
            isSearchOpen = false,
            onEditUrl = {},
            onSearch = {},
            onOpenSearch = {},
            onCloseSearch = {},
            onRefresh = {},
            onReplayActionClick = {},
            onHome = {},
        ) { _, modifier ->
            Box(modifier = modifier.background(Color.Black))
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
fun PreviewReplayViewerLoading() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUiAroundWebView(
            writtenUrl = "https://www.duelingbook.com/replay",
            currentUrl = "https://www.duelingbook.com/replay",
            replayControlBoardUiState = ReplayControlBoardUiState(isAutoPlayOn = false),
            favoriteUiState = ReplayFavoriteUiState(isEnabled = true),
            onToggleFavorite = {},
            isSearchOpen = false,
            onEditUrl = {},
            onSearch = {},
            onOpenSearch = {},
            onCloseSearch = {},
            onRefresh = {},
            onReplayActionClick = {},
            onHome = {},
        ) { _, modifier ->
            Box(modifier = modifier.background(Color.Black))
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
fun PreviewReplayViewerNoUrl() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUiAroundWebView(
            writtenUrl = "",
            currentUrl = "",
            replayControlBoardUiState = ReplayControlBoardUiState(
                isAutoPlayOn = true
            ),
            favoriteUiState = ReplayFavoriteUiState(),
            onToggleFavorite = {},
            isSearchOpen = false,
            onEditUrl = {},
            onSearch = {},
            onOpenSearch = {},
            onCloseSearch = {},
            onRefresh = {},
            onReplayActionClick = {},
            onHome = {},
        ) { _, modifier ->
            Box(modifier = modifier.background(Color.Black))
        }
    }
}

private const val LANDSCAPE_DEVICE = "spec:width=844dp,height=390dp,orientation=landscape"
private val PreviewBoardColor = Color(0xFF1F3B2C)

@Preview(device = LANDSCAPE_DEVICE)
@Composable
fun PreviewReplayViewerLandscape() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUiAroundWebView(
            writtenUrl = "https://www.duelingbook.com/replay",
            currentUrl = "https://www.duelingbook.com/replay",
            replayControlBoardUiState = ReplayControlBoardUiState(
                isAutoPlayOn = true,
                isHideOpponentStatsOn = true,
                isReplayLoaded = true,
            ),
            favoriteUiState = ReplayFavoriteUiState(
                isEnabled = true,
                isFavorite = true,
                isAddedMessageVisible = true,
            ),
            onToggleFavorite = {},
            isSearchOpen = false,
            onEditUrl = {},
            onSearch = {},
            onOpenSearch = {},
            onCloseSearch = {},
            onRefresh = {},
            onReplayActionClick = {},
            onHome = {},
        ) { _, modifier ->
            Box(modifier = modifier.background(PreviewBoardColor))
        }
    }
}

@Preview(device = LANDSCAPE_DEVICE)
@Composable
fun PreviewReplayViewerLandscapeLoading() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUiAroundWebView(
            writtenUrl = "https://www.duelingbook.com/replay",
            currentUrl = "https://www.duelingbook.com/replay",
            replayControlBoardUiState = ReplayControlBoardUiState(isAutoPlayOn = false),
            favoriteUiState = ReplayFavoriteUiState(isEnabled = true),
            onToggleFavorite = {},
            isSearchOpen = false,
            onEditUrl = {},
            onSearch = {},
            onOpenSearch = {},
            onCloseSearch = {},
            onRefresh = {},
            onReplayActionClick = {},
            onHome = {},
        ) { _, modifier ->
            Box(modifier = modifier.background(PreviewBoardColor))
        }
    }
}

@Preview(device = LANDSCAPE_DEVICE)
@Composable
fun PreviewReplayViewerLandscapeSearchOpen() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUiAroundWebView(
            writtenUrl = "https://www.duelingbook.com/replay?id=1205463-84631138",
            currentUrl = "https://www.duelingbook.com/replay?id=1205463-84631138",
            replayControlBoardUiState = ReplayControlBoardUiState(
                isAutoPlayOn = false,
                isReplayLoaded = true,
            ),
            favoriteUiState = ReplayFavoriteUiState(isEnabled = true),
            onToggleFavorite = {},
            isSearchOpen = true,
            onEditUrl = {},
            onSearch = {},
            onOpenSearch = {},
            onCloseSearch = {},
            onRefresh = {},
            onReplayActionClick = {},
            onHome = {},
        ) { _, modifier ->
            Box(modifier = modifier.background(PreviewBoardColor))
        }
    }
}

@Preview(device = LANDSCAPE_DEVICE)
@Composable
fun PreviewReplayViewerLandscapeNoUrl() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUiAroundWebView(
            writtenUrl = "",
            currentUrl = "",
            replayControlBoardUiState = ReplayControlBoardUiState(isAutoPlayOn = false),
            favoriteUiState = ReplayFavoriteUiState(),
            onToggleFavorite = {},
            isSearchOpen = false,
            onEditUrl = {},
            onSearch = {},
            onOpenSearch = {},
            onCloseSearch = {},
            onRefresh = {},
            onReplayActionClick = {},
            onHome = {},
        ) { _, modifier ->
            Box(modifier = modifier.background(PreviewBoardColor))
        }
    }
}