package m.adrien.projetsirocco.replay.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayAccentSoftBackground
import m.adrien.projetsirocco.ui.theme.ReplayBorder
import m.adrien.projetsirocco.ui.theme.ReplaySurface2
import m.adrien.projetsirocco.ui.theme.ReplayText

// Skipping a whole game can't be undone, so it needs a 1 s hold; a short tap only asks for the hint.
@Composable
fun NextGameButton(
    isEnabled: Boolean,
    onLongTap: () -> Unit,
    onShortTap: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    fontSize: TextUnit = 14.sp,
    isSingleLine: Boolean = false,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val scope = rememberCoroutineScope()
    val holdProgress = remember { Animatable(0f) }
    val currentIsEnabled by rememberUpdatedState(isEnabled)
    val currentOnNextGame by rememberUpdatedState(onLongTap)
    val currentOnShortTap by rememberUpdatedState(onShortTap)
    val label = stringResource(R.string.btn_next_game)

    Box(
        modifier = modifier
            .clip(shape)
            .background(ReplaySurface2)
            .drawBehind {
                drawRect(
                    color = ReplayAccentSoftBackground,
                    size = size.copy(width = size.width * holdProgress.value),
                )
            }
            .border(1.dp, ReplayBorder, shape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    if (!currentIsEnabled) return@awaitEachGesture
                    val fill = scope.launch {
                        holdProgress.animateTo(1f, tween(NEXT_GAME_HOLD_MS.toInt(), easing = LinearEasing))
                    }
                    // null: still held after the delay; false: the gesture was cancelled.
                    val released = withTimeoutOrNull(NEXT_GAME_HOLD_MS) {
                        waitForUpOrCancellation() != null
                    }
                    fill.cancel()
                    scope.launch { holdProgress.animateTo(0f, tween(150)) }
                    when (released) {
                        null -> currentOnNextGame()
                        true -> currentOnShortTap()
                        false -> Unit
                    }
                }
            }
            // TalkBack: double tap asks for the hint, double tap and hold skips the game.
            .clearAndSetSemantics {
                contentDescription = label
                role = Role.Button
                if (!isEnabled) disabled()
                onClick { if (currentIsEnabled) currentOnShortTap(); currentIsEnabled }
                onLongClick(label = label) { if (currentIsEnabled) currentOnNextGame(); currentIsEnabled }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (isSingleLine) label.replace('\n', ' ') else label,
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
            color = ReplayText,
            textAlign = TextAlign.Center,
        )
    }
}

private const val NEXT_GAME_HOLD_MS = 1000L

@Preview
@Composable
fun PreviewNextGameButton() {
    ProjetSiroccoTheme {
        NextGameButton(
            isEnabled = true,
            onLongTap = {},
            onShortTap = {},
            modifier = Modifier.size(96.dp, 80.dp),
        )
    }
}

@Preview(locale = "fr")
@Composable
fun PreviewNextGameButtonSingleLine() {
    ProjetSiroccoTheme {
        NextGameButton(
            isEnabled = true,
            onLongTap = {},
            onShortTap = {},
            isSingleLine = true,
            modifier = Modifier.size(180.dp, 52.dp),
        )
    }
}
