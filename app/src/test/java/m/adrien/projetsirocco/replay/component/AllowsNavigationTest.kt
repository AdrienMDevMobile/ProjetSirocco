package m.adrien.projetsirocco.replay.component

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AllowsNavigationTest {

    private val replayUrl = "https://www.duelingbook.com/replay?id=1205463-84631138"

    @Test
    fun redirectToReplay_isAllowed() {
        assertTrue(allowsNavigation(replayUrl, isMainFrame = true, isRedirect = true))
    }

    @Test
    fun touchedLink_isIgnored() {
        assertFalse(allowsNavigation(replayUrl, isMainFrame = true, isRedirect = false))
        assertFalse(
            allowsNavigation("https://www.duelingbook.com/", isMainFrame = true, isRedirect = false)
        )
    }

    @Test
    fun redirectOutsideReplay_isIgnored() {
        assertFalse(
            allowsNavigation("https://www.duelingbook.com/", isMainFrame = true, isRedirect = true)
        )
    }

    @Test
    fun subFrame_isAllowed() {
        assertTrue(allowsNavigation("https://ads.example.com/", isMainFrame = false, isRedirect = false))
    }
}
