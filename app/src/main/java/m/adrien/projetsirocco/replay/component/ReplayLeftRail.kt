package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Home
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.uiState.ReplayControlBoardUiState
import m.adrien.projetsirocco.replay.uiState.ReplayFavoriteUiState
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayAccent
import m.adrien.projetsirocco.ui.theme.ReplayOnAccent
import m.adrien.projetsirocco.ui.theme.ReplayPanel
import m.adrien.projetsirocco.ui.theme.ReplaySurface3
import m.adrien.projetsirocco.ui.theme.ReplayText

// Landscape: navigation on top, display settings below. Unlike the portrait header, no title.
@Composable
fun ReplayLeftRail(
    favoriteUiState: ReplayFavoriteUiState,
    controlUiState: ReplayControlBoardUiState,
    onHome: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRefresh: () -> Unit,
    onClick: (ReplayAction) -> Unit,
    modifier: Modifier = Modifier,
    showControls: Boolean = true,
) {
    val isLoaded = controlUiState.isReplayLoaded
    val revealProgress by animateControlsReveal(isLoaded)
    val onRailClick: (ReplayAction) -> Unit = { if (isLoaded) onClick(it) }
    val handsTitle = stringResource(R.string.replay_section_hands)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .background(ReplayPanel)
            .drawBehind {
                val x = size.width - 0.5.dp.toPx()
                drawLine(ReplaySurface3, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
            }
            // The rail grows by the cutout / gesture inset; its content keeps the same width.
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
            .width(72.dp),
    ) {
        // About 340 dp of controls: they scroll on a 360 dp tall phone, and spread out when they fit.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TopBarButton(
                    icon = Icons.Outlined.Home,
                    iconSize = 22.dp,
                    contentDescription = stringResource(R.string.replay_home_description),
                    background = ReplaySurface3,
                    tint = ReplayText,
                    onClick = onHome,
                )
                if (showControls) {
                    ReplayFavoriteButton(
                        isFavorite = favoriteUiState.isFavorite,
                        isEnabled = favoriteUiState.isEnabled,
                        onToggle = onToggleFavorite,
                    )
                    TopBarButton(
                        icon = Icons.Default.Refresh,
                        iconSize = 20.dp,
                        contentDescription = stringResource(R.string.refresh_icon_description),
                        background = ReplayAccent,
                        tint = ReplayOnAccent,
                        onClick = onRefresh,
                    )
                }
            }
            if (showControls) {
                HandsSelector(
                    selected = controlUiState.handsMode,
                    onClick = onRailClick,
                    isVertical = true,
                    modifier = Modifier
                        .revealWhenLoaded(isLoaded, { revealProgress })
                        .semantics {
                            isTraversalGroup = true
                            contentDescription = handsTitle
                        },
                )
                HideStatsRailToggle(
                    isOn = controlUiState.isHideOpponentStatsOn,
                    onClick = { onRailClick(ReplayAction.ToggleHideOpponentStats) },
                    modifier = Modifier.revealWhenLoaded(isLoaded, { revealProgress }),
                )
            }
        }
    }
}

@Preview(heightDp = 390)
@Composable
fun PreviewReplayLeftRail() {
    ProjetSiroccoTheme {
        ReplayLeftRail(
            favoriteUiState = ReplayFavoriteUiState(isEnabled = true, isFavorite = true),
            controlUiState = ReplayControlBoardUiState(
                isAutoPlayOn = false,
                isHideOpponentStatsOn = true,
                isReplayLoaded = true,
            ),
            onHome = {},
            onToggleFavorite = {},
            onRefresh = {},
            onClick = {},
            modifier = Modifier.height(390.dp),
        )
    }
}

@Preview(heightDp = 390)
@Composable
fun PreviewReplayLeftRailNoUrl() {
    ProjetSiroccoTheme {
        ReplayLeftRail(
            favoriteUiState = ReplayFavoriteUiState(),
            controlUiState = ReplayControlBoardUiState(isAutoPlayOn = false),
            onHome = {},
            onToggleFavorite = {},
            onRefresh = {},
            onClick = {},
            modifier = Modifier.height(390.dp),
            showControls = false,
        )
    }
}
