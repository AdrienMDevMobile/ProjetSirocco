package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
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
import m.adrien.projetsirocco.ui.theme.ReplayPanel
import m.adrien.projetsirocco.ui.theme.ReplaySurface3
import m.adrien.projetsirocco.ui.theme.ReplayText

// Landscape: navigation on top, display settings below. The url bar only exists in portrait.
@Composable
fun ReplayLeftRail(
    favoriteUiState: ReplayFavoriteUiState,
    controlUiState: ReplayControlBoardUiState,
    onHome: () -> Unit,
    onToggleFavorite: () -> Unit,
    isSearchOpen: Boolean,
    onToggleSearch: () -> Unit,
    onClick: (ReplayAction) -> Unit,
    modifier: Modifier = Modifier,
    showControls: Boolean = true,
) {
    val isLoaded = controlUiState.isReplayLoaded
    val revealProgress by animateControlsReveal(isLoaded)
    val onRailClick: (ReplayAction) -> Unit = { if (isLoaded) onClick(it) }
    val handsTitle = stringResource(R.string.replay_section_hands)

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(ReplayPanel)
            .drawBehind {
                val x = size.width - 0.5.dp.toPx()
                drawLine(ReplaySurface3, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
            }
            // The rail grows by the cutout / gesture inset; its content keeps the same width.
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
            .width(72.dp)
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
            ReplayFavoriteButton(
                isFavorite = favoriteUiState.isFavorite,
                isEnabled = favoriteUiState.isEnabled,
                onToggle = onToggleFavorite,
            )
            if (isSearchOpen) {
                TopBarButton(
                    icon = Icons.Default.Close,
                    iconSize = 20.dp,
                    contentDescription = stringResource(R.string.replay_search_cancel_description),
                    background = ReplaySurface3,
                    tint = ReplayText,
                    onClick = onToggleSearch,
                )
            } else {
                TopBarButton(
                    icon = Icons.Default.Search,
                    iconSize = 22.dp,
                    contentDescription = stringResource(R.string.replay_search_description),
                    background = ReplayAccent,
                    tint = Color.White,
                    onClick = onToggleSearch,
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
                onClick = { onRailClick(ReplayAction.TOGGLE_HIDE_OPPONENT_STATS) },
                modifier = Modifier.revealWhenLoaded(isLoaded, { revealProgress }),
            )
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
            isSearchOpen = false,
            onToggleSearch = {},
            onClick = {},
            modifier = Modifier.height(390.dp),
        )
    }
}

@Preview(heightDp = 390)
@Composable
fun PreviewReplayLeftRailSearchOpen() {
    ProjetSiroccoTheme {
        ReplayLeftRail(
            favoriteUiState = ReplayFavoriteUiState(isEnabled = true),
            controlUiState = ReplayControlBoardUiState(
                isAutoPlayOn = false,
                isReplayLoaded = true,
            ),
            onHome = {},
            onToggleFavorite = {},
            isSearchOpen = true,
            onToggleSearch = {},
            onClick = {},
            modifier = Modifier.height(390.dp),
        )
    }
}
