package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayBorder
import m.adrien.projetsirocco.ui.theme.ReplaySurface3
import m.adrien.projetsirocco.ui.theme.ReplayText

// Shown above its parent layout: place it in the same Box as the Next game button.
@Composable
fun NextGameHintPopup(modifier: Modifier = Modifier) {
    val gapPx = with(LocalDensity.current) { 8.dp.roundToPx() }
    Popup(popupPositionProvider = remember(gapPx) { AboveAnchorPositionProvider(gapPx) }) {
        NextGameHint(modifier = modifier)
    }
}

@Composable
fun NextGameHint(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)

    Text(
        text = stringResource(R.string.next_game_hold_hint),
        fontSize = 13.sp,
        color = ReplayText,
        textAlign = TextAlign.Center,
        modifier = modifier
            .widthIn(max = 240.dp)
            .clip(shape)
            .background(ReplaySurface3)
            .border(1.dp, ReplayBorder, shape)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}

internal class AboveAnchorPositionProvider(private val gapPx: Int) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        @Suppress("unused") layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val centeredX = anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
        return IntOffset(
            x = centeredX.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)),
            y = anchorBounds.top - popupContentSize.height - gapPx,
        )
    }
}

@Preview
@Composable
fun PreviewNextGameHint() {
    ProjetSiroccoTheme {
        NextGameHint()
    }
}
