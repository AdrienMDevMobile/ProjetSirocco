package m.adrien.projetsirocco.navigation

import m.adrien.projetsirocco.navigation.DBUrls.hasDBReplayUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DBUrlsTest {

    private val replayPath = "www.duelingbook.com/replay?id=1205463-84631138"

    @Test
    fun hasDBReplayUrl_acceptsHttpsHttpAndNoScheme() {
        assertTrue("https://$replayPath".hasDBReplayUrl())
        assertTrue("http://$replayPath".hasDBReplayUrl())
        assertTrue(replayPath.hasDBReplayUrl())
    }

    @Test
    fun hasDBReplayUrl_rejectsOtherPages() {
        assertFalse("https://www.duelingbook.com/".hasDBReplayUrl())
        assertFalse("https://duelingbook.com.evil/replay?id=1".hasDBReplayUrl())
        assertFalse("".hasDBReplayUrl())
    }

    @Test
    fun extractReplayUrl_findsTheLinkInSharedText() {
        assertEquals(
            "https://$replayPath",
            extractReplayUrl("Regarde ce replay : https://$replayPath !"),
        )
        assertEquals(replayPath, extractReplayUrl("vu sur $replayPath"))
    }

    @Test
    fun extractReplayUrl_withoutLink_isNull() {
        assertNull(extractReplayUrl("  pas de lien\n"))
    }
}
