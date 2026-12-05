package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import m.adrien.projetsirocco.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NextGameButtonTest {

    @get:Rule
    val rule = createComposeRule()

    private var longTaps = 0
    private var shortTaps = 0
    private val label = InstrumentationRegistry.getInstrumentation().targetContext
        .getString(R.string.btn_next_game)

    private fun setButton(isEnabled: Boolean = true): SemanticsNodeInteraction {
        rule.setContent {
            NextGameButton(
                isEnabled = isEnabled,
                onLongTap = { longTaps++ },
                onShortTap = { shortTaps++ },
                modifier = Modifier.size(96.dp, 80.dp),
            )
        }
        return rule.onNodeWithContentDescription(label)
    }

    private fun SemanticsNodeInteraction.hold() {
        rule.mainClock.autoAdvance = false
        performTouchInput { down(center) }
        rule.mainClock.advanceTimeBy(HOLD_MS + 100)
        performTouchInput { up() }
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
    }

    private fun SemanticsNodeInteraction.tap() {
        performTouchInput {
            down(center)
            up()
        }
        rule.waitForIdle()
    }

    @Test
    fun shortTap_asksForHint() {
        setButton().tap()

        assertEquals(1, shortTaps)
        assertEquals(0, longTaps)
    }

    @Test
    fun hold_skipsGame() {
        setButton().hold()

        assertEquals(0, shortTaps)
        assertEquals(1, longTaps)
    }

    @Test
    fun disabled_ignoresTapAndHold() {
        val button = setButton(isEnabled = false)
        button.tap()
        button.hold()

        assertEquals(0, shortTaps)
        assertEquals(0, longTaps)
    }

    @Test
    fun talkBackActions_matchTapAndHold() {
        val button = setButton()
        button.performSemanticsAction(SemanticsActions.OnClick)
        button.performSemanticsAction(SemanticsActions.OnLongClick)

        assertEquals(1, shortTaps)
        assertEquals(1, longTaps)
    }

    private companion object {
        const val HOLD_MS = 1000L
    }
}
