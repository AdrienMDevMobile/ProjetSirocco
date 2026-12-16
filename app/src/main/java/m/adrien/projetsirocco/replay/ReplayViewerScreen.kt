package m.adrien.projetsirocco.replay

import android.content.res.Configuration
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import m.adrien.projetsirocco.replay.component.DBAndroidWebView
import m.adrien.projetsirocco.replay.component.FavoriteAddedMessageOverlay
import m.adrien.projetsirocco.replay.component.ReplayControlBoard
import m.adrien.projetsirocco.replay.component.ReplayLeftRail
import m.adrien.projetsirocco.replay.component.ReplayLoadingNoteOverlay
import m.adrien.projetsirocco.replay.component.ReplayNoUrlContent
import m.adrien.projetsirocco.replay.component.ReplayRightRail
import m.adrien.projetsirocco.replay.component.ReplayTopBar
import m.adrien.projetsirocco.replay.component.ViewPanelCloseButtonOverlay
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.uiState.ReplayControlBoardUiState
import m.adrien.projetsirocco.replay.uiState.ReplayFavoriteUiState
import m.adrien.projetsirocco.replay.uiState.ReplayTitleUiState
import m.adrien.projetsirocco.replay.uiState.headerTitle
import m.adrien.projetsirocco.replay.viewmodel.ReplayViewerViewModel
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayBackground
import m.adrien.projetsirocco.ui.theme.ReplayGradientTop

@Composable
fun ReplayViewerScreen(
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReplayViewerViewModel = viewModel(factory = ReplayViewerViewModel.Factory)
) {
    val currentUrl by viewModel.currentUrl.collectAsState()
    var webView by remember { mutableStateOf<WebView?>(null) }

    val replayControlBoardUiState by viewModel.replayControlBoardUiState.collectAsState()
    val favoriteUiState by viewModel.favoriteUiState.collectAsState()
    val replayTitle by viewModel.replayTitle.collectAsState()

    ReplayViewerWebViewEffects(viewModel) { webView }

    ReplayViewerScreenUi(
        currentUrl = currentUrl,
        replayTitle = replayTitle,
        replayControlBoardUiState = replayControlBoardUiState,
        favoriteUiState = favoriteUiState,
        defineWebView = { wv ->
            webView = wv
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
        onRenderProcessGone = {
            viewModel.onUserInput(ReplayViewerViewModel.UserInput.OnWebViewRecreated)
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
    currentUrl: String?,
    replayTitle: ReplayTitleUiState,
    replayControlBoardUiState: ReplayControlBoardUiState,
    favoriteUiState: ReplayFavoriteUiState,
    defineWebView: (WebView) -> Unit,
    onRefresh: () -> Unit,
    onReplayActionClick: (ReplayAction) -> Unit,
    onPageFinished: () -> Unit,
    onRenderProcessGone: () -> Unit,
    onToggleFavorite: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ReplayViewerScreenUiAroundWebView(
        currentUrl = currentUrl,
        replayTitle = replayTitle,
        replayControlBoardUiState = replayControlBoardUiState,
        favoriteUiState = favoriteUiState,
        onToggleFavorite = onToggleFavorite,
        onRefresh = onRefresh,
        onReplayActionClick = onReplayActionClick,
        onHome = onHome,
        modifier = modifier,
    ) { loadedUrl, modifier ->
        DBAndroidWebView(loadedUrl, defineWebView, onPageFinished, onRenderProcessGone, modifier)
    }
}

@Composable
fun ReplayViewerScreenUiAroundWebView(
    currentUrl: String?,
    replayTitle: ReplayTitleUiState,
    replayControlBoardUiState: ReplayControlBoardUiState,
    favoriteUiState: ReplayFavoriteUiState,
    onToggleFavorite: () -> Unit,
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
        movableContentOf { url: String, boardModifier: Modifier ->
            currentWebView(
                url,
                boardModifier
            )
        }
    }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        ReplayViewerLandscapeLayout(
            currentUrl = currentUrl,
            replayControlBoardUiState = replayControlBoardUiState,
            favoriteUiState = favoriteUiState,
            onToggleFavorite = onToggleFavorite,
            onRefresh = onRefresh,
            onReplayActionClick = onReplayActionClick,
            onHome = onHome,
            board = board,
            modifier = modifier,
        )
    } else {
        ReplayViewerPortraitLayout(
            currentUrl = currentUrl,
            replayTitle = replayTitle,
            replayControlBoardUiState = replayControlBoardUiState,
            favoriteUiState = favoriteUiState,
            onToggleFavorite = onToggleFavorite,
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
    currentUrl: String?,
    replayTitle: ReplayTitleUiState,
    replayControlBoardUiState: ReplayControlBoardUiState,
    favoriteUiState: ReplayFavoriteUiState,
    onToggleFavorite: () -> Unit,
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
        ReplayTopBar(
            title = headerTitle(currentUrl, replayTitle),
            favoriteUiState = favoriteUiState,
            onHome = onHome,
            onToggleFavorite = onToggleFavorite,
            onRefresh = onRefresh,
        )
        if (currentUrl.isNullOrBlank()) {
            ReplayNoUrlContent(
                onHome = onHome,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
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
                ViewPanelCloseButtonOverlay(
                    title = replayControlBoardUiState.openedViewPanelTitle,
                    onClick = { onReplayActionClick(ReplayAction.CloseView) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 12.dp),
                )
                FavoriteAddedMessageOverlay(
                    isVisible = favoriteUiState.isAddedMessageVisible,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
                )
            }
            Box(contentAlignment = Alignment.Center) {
                ReplayControlBoard(replayControlBoardUiState, onReplayActionClick)
                ReplayLoadingNoteOverlay(isVisible = !replayControlBoardUiState.areControlsEnabled)
            }
        }
    }
}

@Composable
private fun ReplayViewerLandscapeLayout(
    currentUrl: String?,
    replayControlBoardUiState: ReplayControlBoardUiState,
    favoriteUiState: ReplayFavoriteUiState,
    onToggleFavorite: () -> Unit,
    onRefresh: () -> Unit,
    onReplayActionClick: (ReplayAction) -> Unit,
    onHome: () -> Unit,
    board: @Composable (String, Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasUrl = !currentUrl.isNullOrBlank()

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
            onRefresh = onRefresh,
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
                ReplayNoUrlContent(onHome = onHome)
            } else {
                board(currentUrl, Modifier.aspectRatio(LANDSCAPE_BOARD_ASPECT_RATIO))
                ViewPanelCloseButtonOverlay(
                    title = replayControlBoardUiState.openedViewPanelTitle,
                    onClick = { onReplayActionClick(ReplayAction.CloseView) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 12.dp),
                )
                FavoriteAddedMessageOverlay(
                    isVisible = favoriteUiState.isAddedMessageVisible,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp),
                )
            }
        }
        if (hasUrl) {
            Box(contentAlignment = Alignment.Center) {
                ReplayRightRail(
                    uiState = replayControlBoardUiState,
                    onClick = onReplayActionClick,
                )
                ReplayLoadingNoteOverlay(isVisible = !replayControlBoardUiState.areControlsEnabled)
            }
        }
    }
}

// Board area of the reference screen (572 x 368 dp): to be checked on a real replay.
private const val LANDSCAPE_BOARD_ASPECT_RATIO = 572f / 368f

private const val PORTRAIT_DEVICE = "spec:width=390dp,height=844dp,orientation=portrait"
private const val LANDSCAPE_DEVICE = "spec:width=844dp,height=390dp,orientation=landscape"
private const val TABLET_LANDSCAPE_DEVICE = "spec:width=1280dp,height=800dp,orientation=landscape"
private const val PREVIEW_URL = "https://www.duelingbook.com/replay?id=1205463-84631138"
private val PreviewBoardColor = Color(0xFF1F3B2C)

@Preview(device = PORTRAIT_DEVICE)
@Preview(device = LANDSCAPE_DEVICE)
@Preview(device = TABLET_LANDSCAPE_DEVICE)
@Composable
fun PreviewReplayViewer() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUiAroundWebView(
            currentUrl = PREVIEW_URL,
            replayTitle = ReplayTitleUiState.Found("SiroccoPlayer vs DuelMaster_42"),
            replayControlBoardUiState = ReplayControlBoardUiState(
                isAutoPlayOn = true,
                areControlsEnabled = true,
            ),
            favoriteUiState = ReplayFavoriteUiState(
                isEnabled = true,
                isFavorite = true,
                isAddedMessageVisible = true,
            ),
            onToggleFavorite = {},
            onRefresh = {},
            onReplayActionClick = {},
            onHome = {},
        ) { _, modifier ->
            Box(modifier = modifier.background(PreviewBoardColor))
        }
    }
}

@Preview(device = PORTRAIT_DEVICE)
@Preview(device = LANDSCAPE_DEVICE)
@Composable
fun PreviewReplayViewerOpenGrave() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUiAroundWebView(
            currentUrl = PREVIEW_URL,
            replayTitle = ReplayTitleUiState.NotFound("1205463-84631138"),
            replayControlBoardUiState = ReplayControlBoardUiState(
                isAutoPlayOn = false,
                openedViewPanelTitle = "Graveyard",
                areControlsEnabled = true,
            ),
            favoriteUiState = ReplayFavoriteUiState(
                isEnabled = true,
                isFavorite = true,
            ),
            onToggleFavorite = {},
            onRefresh = {},
            onReplayActionClick = {},
            onHome = {},
        ) { _, modifier ->
            Box(modifier = modifier.background(PreviewBoardColor))
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Preview(device = LANDSCAPE_DEVICE)
@Composable
fun PreviewReplayViewerLoading() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUiAroundWebView(
            currentUrl = PREVIEW_URL,
            replayTitle = ReplayTitleUiState.Loading,
            replayControlBoardUiState = ReplayControlBoardUiState(isAutoPlayOn = false),
            favoriteUiState = ReplayFavoriteUiState(isEnabled = true),
            onToggleFavorite = {},
            onRefresh = {},
            onReplayActionClick = {},
            onHome = {},
        ) { _, modifier ->
            Box(modifier = modifier.background(PreviewBoardColor))
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Preview(device = LANDSCAPE_DEVICE)
@Composable
fun PreviewReplayViewerNoUrl() {
    ProjetSiroccoTheme {
        ReplayViewerScreenUiAroundWebView(
            currentUrl = "",
            replayTitle = ReplayTitleUiState.Loading,
            replayControlBoardUiState = ReplayControlBoardUiState(
                isAutoPlayOn = true
            ),
            favoriteUiState = ReplayFavoriteUiState(),
            onToggleFavorite = {},
            onRefresh = {},
            onReplayActionClick = {},
            onHome = {},
        ) { _, modifier ->
            Box(modifier = modifier.background(PreviewBoardColor))
        }
    }
}
