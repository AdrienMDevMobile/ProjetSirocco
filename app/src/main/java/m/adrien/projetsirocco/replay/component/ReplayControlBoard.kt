package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.uiState.ReplayControlBoardUiState
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayBackground
import m.adrien.projetsirocco.ui.theme.ReplayMuted
import m.adrien.projetsirocco.ui.theme.ReplayPanel
import m.adrien.projetsirocco.ui.theme.ReplaySurface3

@Composable
fun ReplayControlBoard(
    uiState: ReplayControlBoardUiState,
    onClick: (ReplayAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val isLoaded = uiState.isReplayLoaded
    val revealProgress by animateControlsReveal(isLoaded)
    val onBoardClick: (ReplayAction) -> Unit = { if (isLoaded) onClick(it) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .revealWhenLoaded(isLoaded, { revealProgress }, slideFromBottom = true)
            .clip(shape)
            .background(ReplayPanel)
            .border(1.dp, ReplaySurface3, shape)
            // 15 dp sides: the width the Next/Auto row always had, so their size doesn't change.
            .padding(start = 15.dp, end = 15.dp, top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Column(modifier = Modifier.semantics { isTraversalGroup = true }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionTitle(
                    text = stringResource(R.string.replay_section_hands),
                    modifier = Modifier
                        .weight(1f)
                        .semantics { traversalIndex = 0f },
                )
                HideOpponentStatsSwitch(
                    isOn = uiState.isHideOpponentStatsOn,
                    onClick = { onBoardClick(ReplayAction.TOGGLE_HIDE_OPPONENT_STATS) },
                    modifier = Modifier
                        .width(140.dp)
                        .semantics {
                            isTraversalGroup = true
                            traversalIndex = 1f
                        },
                )
            }
            HandsSelector(
                selected = uiState.handsMode,
                onClick = onBoardClick,
                modifier = Modifier.semantics { traversalIndex = 0f },
            )
        }
        PlaybackRow(onBoardClick)
        BottomRow(
            onClick = onBoardClick,
            isAutoPlayOn = uiState.isAutoPlayOn,
            isEnabled = isLoaded,
            isNextGameHintVisible = uiState.isNextGameHintVisible,
        )
    }
}

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.08.em,
        color = ReplayMuted,
        modifier = modifier.semantics { heading() },
    )
}

// Weights 1 / 2 / 1 and the 80 dp height are the original geometry: Next and Auto keep their size.
@Composable
private fun BottomRow(
    onClick: (ReplayAction) -> Unit,
    isAutoPlayOn: Boolean,
    isEnabled: Boolean,
    isNextGameHintVisible: Boolean,
) {
    Row(modifier = Modifier.height(80.dp)) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f),
        ) {
            NextGameButton(
                isEnabled = isEnabled,
                onLongTap = { onClick(ReplayAction.NEXT_GAME) },
                onShortTap = { onClick(ReplayAction.SHOW_NEXT_GAME_HINT) },
                modifier = Modifier.fillMaxSize(),
            )
            if (isNextGameHintVisible) NextGameHintPopup()
        }
        NextButton(
            onClick = { onClick(ReplayAction.NEXT_PLAY) },
            modifier = Modifier
                .padding(start = 10.dp, end = 10.dp)
                .fillMaxHeight()
                .weight(2f),
        )
        AutoPlayButton(
            isAutoPlayOn = isAutoPlayOn,
            onClick = { onClick(ReplayAction.AUTO_PLAY) },
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f),
        )
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewReplayControlBoardAutoToggleOn() {
    ProjetSiroccoTheme {
        ReplayControlBoard(
            uiState = ReplayControlBoardUiState(
                isAutoPlayOn = true,
                isHideOpponentStatsOn = true,
                isReplayLoaded = true,
            ),
            onClick = {},
            modifier = Modifier.background(ReplayBackground),
        )
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewReplayControlBoardAutoToggleOff() {
    ProjetSiroccoTheme {
        ReplayControlBoard(
            uiState = ReplayControlBoardUiState(
                isAutoPlayOn = false,
                isHideOpponentStatsOn = false,
                handsMode = ReplayAction.HIDE_HAND,
                isReplayLoaded = true,
            ),
            onClick = {},
            modifier = Modifier.background(ReplayBackground),
        )
    }
}
