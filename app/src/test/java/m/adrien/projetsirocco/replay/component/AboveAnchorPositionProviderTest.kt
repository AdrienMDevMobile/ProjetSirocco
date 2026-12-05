package m.adrien.projetsirocco.replay.component

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Test

class AboveAnchorPositionProviderTest {

    private val provider = AboveAnchorPositionProvider(gapPx = 8)
    private val window = IntSize(400, 800)
    private val popup = IntSize(240, 40)

    private fun positionAbove(anchor: IntRect): IntOffset =
        provider.calculatePosition(anchor, window, LayoutDirection.Ltr, popup)

    @Test
    fun popup_isCenteredAboveAnchorWithGap() {
        assertEquals(IntOffset(80, 452), positionAbove(IntRect(100, 500, 300, 580)))
    }

    @Test
    fun anchorNearLeftEdge_keepsPopupInWindow() {
        assertEquals(IntOffset(0, 452), positionAbove(IntRect(10, 500, 95, 580)))
    }

    @Test
    fun anchorNearRightEdge_keepsPopupInWindow() {
        assertEquals(IntOffset(160, 452), positionAbove(IntRect(320, 500, 400, 580)))
    }
}
