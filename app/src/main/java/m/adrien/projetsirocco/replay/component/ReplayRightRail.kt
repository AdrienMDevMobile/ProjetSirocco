package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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

// Landscape: every control at the bottom, under the right thumb, playback just above the main actions.
@Composable
fun ReplayRightRail(
    uiState: ReplayControlBoardUiState,
    onClick: (ReplayAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val areControlsEnabled = uiState.areControlsEnabled
    val revealProgress by animateControlsReveal(areControlsEnabled)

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
            .revealWhenEnabled(areControlsEnabled, { revealProgress }),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom),
    ) {
        // 60 dp each on a tablet; on a phone, too low for five lines, they shrink to fit.
        val lineModifier = Modifier
            .weight(1f, fill = false)
            .heightIn(max = 60.dp)
            .fillMaxSize()
        PlaybackButtons(onClick = onClick, modifier = lineModifier)
        Box(modifier = lineModifier) {
            NextGameButton(
                isEnabled = areControlsEnabled,
                onLongTap = { onClick(ReplayAction.NextGame) },
                onShortTap = { onClick(ReplayAction.ShowNextGameHint) },
                cornerRadius = 16.dp,
                fontSize = 13.sp,
                isSingleLine = true,
                modifier = Modifier.fillMaxSize(),
            )
            if (uiState.isNextGameHintVisible) NextGameHintPopup()
        }
        AutoPlayButton(
            isAutoPlayOn = uiState.isAutoPlayOn,
            onClick = { onClick(ReplayAction.AutoPlay) },
            cornerRadius = 16.dp,
            fontSize = 14.sp,
            isHorizontal = true,
            modifier = lineModifier,
        )
        NextButton(
            onClick = { onClick(ReplayAction.NextPlay) },
            modifier = Modifier
                .padding(top = 4.dp)
                .fillMaxWidth()
                .height(73.dp),
        )
    }
}

@Preview(heightDp = 390)
@Composable
fun PreviewReplayRightRail() {
    ProjetSiroccoTheme {
        ReplayRightRail(
            uiState = ReplayControlBoardUiState(
                isAutoPlayOn = true,
                areControlsEnabled = true,
            ),
            onClick = {},
        )
    }
}

@Preview(heightDp = 800)
@Composable
fun PreviewReplayRightRailTablet() {
    ProjetSiroccoTheme {
        ReplayRightRail(
            uiState = ReplayControlBoardUiState(
                isAutoPlayOn = true,
                areControlsEnabled = true,
            ),
            onClick = {},
        )
    }
}
