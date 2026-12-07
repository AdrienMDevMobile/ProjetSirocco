package m.adrien.projetsirocco.replay.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics

private const val CONTROLS_REVEAL_MS = 350

// Hidden at once when the controls are disabled, fades (and optionally slides) in once enabled.
@Composable
internal fun animateControlsReveal(isRevealed: Boolean): State<Float> = animateFloatAsState(
    targetValue = if (isRevealed) 1f else 0f,
    animationSpec = if (isRevealed) tween(CONTROLS_REVEAL_MS, easing = FastOutSlowInEasing) else snap(),
    label = "controlsReveal",
)

// Still takes its room while hidden, so the WebView doesn't resize when the controls appear.
internal fun Modifier.revealWhenEnabled(
    isEnabled: Boolean,
    progress: () -> Float,
    slideFromBottom: Boolean = false,
): Modifier = this
    .graphicsLayer {
        val value = progress()
        if (slideFromBottom) translationY = (1f - value) * size.height
        alpha = value
    }
    .then(if (isEnabled) Modifier else Modifier.clearAndSetSemantics {})
