package m.adrien.projetsirocco.replay.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.uiState.ReplayControlBoardUiState
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayAccent
import m.adrien.projetsirocco.ui.theme.ReplayAccentBorder
import m.adrien.projetsirocco.ui.theme.ReplayAccentSoftBackground
import m.adrien.projetsirocco.ui.theme.ReplayBackground
import m.adrien.projetsirocco.ui.theme.ReplayBorder
import m.adrien.projetsirocco.ui.theme.ReplayMuted
import m.adrien.projetsirocco.ui.theme.ReplayPanel
import m.adrien.projetsirocco.ui.theme.ReplaySurface2
import m.adrien.projetsirocco.ui.theme.ReplaySurface3
import m.adrien.projetsirocco.ui.theme.ReplayText
import m.adrien.projetsirocco.ui.theme.ReplayText2

@Composable
fun ReplayControlBoard(
    uiState: ReplayControlBoardUiState,
    onClick: (ReplayAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val isLoaded = uiState.isReplayLoaded
    // Hidden at once when a load starts, slides in from the bottom once the replay is loaded.
    val revealProgress by animateFloatAsState(
        targetValue = if (isLoaded) 1f else 0f,
        animationSpec = if (isLoaded) tween(BOARD_SLIDE_IN_MS, easing = FastOutSlowInEasing) else snap(),
        label = "boardReveal",
    )
    val onBoardClick: (ReplayAction) -> Unit = { if (isLoaded) onClick(it) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            // Still takes its room while hidden, so the WebView doesn't resize when it appears.
            .graphicsLayer {
                translationY = (1f - revealProgress) * size.height
                alpha = revealProgress
            }
            .then(if (isLoaded) Modifier else Modifier.clearAndSetSemantics {})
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

private const val BOARD_SLIDE_IN_MS = 350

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

@Composable
private fun HandsSelector(
    selected: ReplayAction,
    onClick: (ReplayAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerShape = RoundedCornerShape(14.dp)
    val options = listOf(
        ReplayAction.HIDE_HAND to R.string.btn_hide,
        ReplayAction.SHOW_HAND to R.string.btn_show,
        ReplayAction.SHOW_BOTH to R.string.btn_both_hands,
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(ReplayBackground)
            .border(1.dp, ReplaySurface3, containerShape)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (action, label) ->
            HandsOption(
                label = stringResource(label),
                isSelected = action == selected,
                onClick = { onClick(action) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun HandsOption(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            // Height of the previous design's buttons.
            .height(60.dp)
            .clip(shape)
            .then(
                if (isSelected) {
                    Modifier
                        .background(ReplayAccentSoftBackground)
                        .border(1.dp, ReplayAccentBorder, shape)
                } else {
                    Modifier
                }
            )
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (isSelected) Color.White else ReplayText2,
            maxLines = 1,
        )
    }
}

@Composable
private fun PlaybackRow(onClick: (ReplayAction) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PlaybackButton(
            iconRes = R.drawable.ic_play,
            description = stringResource(R.string.play_description),
            onClick = { onClick(ReplayAction.PLAY) },
            modifier = Modifier.weight(1f),
        )
        PlaybackButton(
            iconRes = R.drawable.ic_pause,
            description = stringResource(R.string.pause_description),
            onClick = { onClick(ReplayAction.PAUSE) },
            modifier = Modifier.weight(1f),
        )
        PlaybackButton(
            iconRes = R.drawable.ic_fast_forward,
            description = stringResource(R.string.fast_forward_description),
            onClick = { onClick(ReplayAction.FAST_FORWARD) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PlaybackButton(
    iconRes: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .height(52.dp)
            .clip(shape)
            .background(ReplaySurface2)
            .border(1.dp, ReplayBorder, shape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = description,
            tint = ReplayText,
            modifier = Modifier.size(22.dp),
        )
    }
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

@Composable
private fun NextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = modifier
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = ReplayAccent,
                spotColor = ReplayAccent,
            )
            .clip(shape)
            .background(ReplayAccent)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.btn_next),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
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
