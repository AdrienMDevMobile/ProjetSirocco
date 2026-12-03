package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.uiState.ReplayControlBoardUiState
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayPanel
import m.adrien.projetsirocco.ui.theme.ReplaySurface3

// Landscape: playback on top, the main actions at the bottom, under the right thumb.
@Composable
fun ReplayRightRail(
    uiState: ReplayControlBoardUiState,
    onClick: (ReplayAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLoaded = uiState.isReplayLoaded
    val revealProgress by animateControlsReveal(isLoaded)
    val onRailClick: (ReplayAction) -> Unit = { if (isLoaded) onClick(it) }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(ReplayPanel)
            .drawBehind {
                val x = 0.5.dp.toPx()
                drawLine(ReplaySurface3, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
            }
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End + WindowInsetsSides.Vertical))
            .width(200.dp)
            .padding(horizontal = 10.dp, vertical = 12.dp)
            .revealWhenLoaded(isLoaded, { revealProgress }),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        PlaybackRow(onClick = onRailClick, spacing = 6.dp, buttonHeight = 48.dp, iconSize = 18.dp)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.height(60.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f),
                ) {
                    NextGameButton(
                        isEnabled = isLoaded,
                        onLongTap = { onRailClick(ReplayAction.NEXT_GAME) },
                        onShortTap = { onRailClick(ReplayAction.SHOW_NEXT_GAME_HINT) },
                        cornerRadius = 16.dp,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (uiState.isNextGameHintVisible) NextGameHintPopup()
                }
                AutoPlayButton(
                    isAutoPlayOn = uiState.isAutoPlayOn,
                    onClick = { onRailClick(ReplayAction.AUTO_PLAY) },
                    cornerRadius = 16.dp,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f),
                )
            }
            NextButton(
                onClick = { onRailClick(ReplayAction.NEXT_PLAY) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(73.dp),
            )
        }
    }
}

@Preview(heightDp = 390)
@Composable
fun PreviewReplayRightRail() {
    ProjetSiroccoTheme {
        ReplayRightRail(
            uiState = ReplayControlBoardUiState(
                isAutoPlayOn = true,
                isReplayLoaded = true,
            ),
            onClick = {},
        )
    }
}
