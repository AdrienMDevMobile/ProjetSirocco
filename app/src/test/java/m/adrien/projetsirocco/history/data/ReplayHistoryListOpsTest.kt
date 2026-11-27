package m.adrien.projetsirocco.history.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReplayHistoryListOpsTest {

    private val urlA = "https://www.duelingbook.com/replay?id=1205463-84631138"
    private val urlB = "https://www.duelingbook.com/replay?id=1205463-84554115"

    @Test
    fun normalizedDBReplayUrl_addsHttpsAndStripsOtherSchemes() {
        assertEquals(urlA, "www.duelingbook.com/replay?id=1205463-84631138".normalizedDBReplayUrl())
        assertEquals(urlA, "http://www.duelingbook.com/replay?id=1205463-84631138 ".normalizedDBReplayUrl())
        assertEquals(urlA, urlA.normalizedDBReplayUrl())
    }

    @Test
    fun dbReplayId_readsIdParameter() {
        assertEquals("1205463-84631138", urlA.dbReplayId())
        assertEquals("42", "https://www.duelingbook.com/replay?foo=1&id=42#x".dbReplayId())
        assertNull("https://www.duelingbook.com/replay".dbReplayId())
    }

    @Test
    fun withVisit_addsNewestFirst() {
        val history = emptyList<ReplayHistoryEntry>()
            .withVisit(urlA, now = 1)
            .withVisit(urlB, now = 2)

        assertEquals(listOf(urlB, urlA), history.map { it.url })
        assertEquals("1205463-84554115", history.first().replayId)
    }

    @Test
    fun withVisit_deduplicatesAndKeepsTitle() {
        val history = emptyList<ReplayHistoryEntry>()
            .withVisit(urlA, now = 1)
            .withTitle(urlA, "Yugi vs Kaiba")
            .withVisit(urlB, now = 2)
            .withVisit("www.duelingbook.com/replay?id=1205463-84631138", now = 3)

        assertEquals(listOf(urlA, urlB), history.map { it.url })
        assertEquals("Yugi vs Kaiba", history.first().title)
        assertEquals(3L, history.first().lastViewedAt)
    }

    @Test
    fun withVisit_dropsOldestBeyondMax() {
        var history = emptyList<ReplayHistoryEntry>()
        repeat(MAX_REPLAY_HISTORY_ENTRIES + 5) { i ->
            history = history.withVisit("https://www.duelingbook.com/replay?id=$i", now = i.toLong())
        }

        assertEquals(MAX_REPLAY_HISTORY_ENTRIES, history.size)
        assertEquals("${MAX_REPLAY_HISTORY_ENTRIES + 4}", history.first().replayId)
        assertEquals("5", history.last().replayId)
    }

    @Test
    fun withVisit_keepsFavoriteFlag() {
        val history = emptyList<ReplayHistoryEntry>()
            .withVisit(urlA, now = 1)
            .withFavorite(urlA, true)
            .withVisit(urlB, now = 2)
            .withVisit(urlA, now = 3)

        assertTrue(history.first { it.url == urlA }.isFavorite)
        assertFalse(history.first { it.url == urlB }.isFavorite)
    }

    @Test
    fun withVisit_neverDropsFavorites() {
        val favoriteUrl = "https://www.duelingbook.com/replay?id=fav"
        var history = emptyList<ReplayHistoryEntry>()
            .withVisit(favoriteUrl, now = 0)
            .withFavorite(favoriteUrl, true)
        repeat(MAX_REPLAY_HISTORY_ENTRIES + 5) { i ->
            history = history.withVisit("https://www.duelingbook.com/replay?id=$i", now = i + 1L)
        }

        assertEquals(MAX_REPLAY_HISTORY_ENTRIES, history.size)
        assertEquals("fav", history.last().replayId)
        assertTrue(history.last().isFavorite)
    }

    @Test
    fun withVisit_keepsNewVisitWhenOnlyFavoritesRemain() {
        var history = emptyList<ReplayHistoryEntry>()
        repeat(3) { i ->
            val url = "https://www.duelingbook.com/replay?id=$i"
            history = history.withVisit(url, now = i.toLong(), maxEntries = 3).withFavorite(url, true)
        }
        history = history.withVisit(urlA, now = 10, maxEntries = 3)

        assertEquals(4, history.size)
        assertEquals(urlA, history.first().url)
    }

    @Test
    fun withFavorite_ignoresAdditionBeyondLimit() {
        val history = emptyList<ReplayHistoryEntry>()
            .withVisit(urlA, now = 1)
            .withVisit(urlB, now = 2)
            .withFavorite(urlA, true, maxFavorites = 1)
            .withFavorite(urlB, true, maxFavorites = 1)

        assertTrue(history.first { it.url == urlA }.isFavorite)
        assertFalse(history.first { it.url == urlB }.isFavorite)
        assertFalse(history.canAddFavorite(maxFavorites = 1))
    }

    @Test
    fun withFavorite_removalAlwaysWorksAtLimit() {
        val history = emptyList<ReplayHistoryEntry>()
            .withVisit(urlA, now = 1)
            .withFavorite(urlA, true, maxFavorites = 1)
            .withFavorite(urlA, false, maxFavorites = 1)

        assertFalse(history.single().isFavorite)
        assertTrue(history.canAddFavorite(maxFavorites = 1))
    }

    @Test
    fun favoritesLimit_keepsHistoryWithinCap() {
        var history = emptyList<ReplayHistoryEntry>()
        repeat(MAX_REPLAY_HISTORY_ENTRIES + 5) { i ->
            val url = "https://www.duelingbook.com/replay?id=$i"
            history = history.withVisit(url, now = i.toLong()).withFavorite(url, true)
        }

        assertEquals(MAX_REPLAY_HISTORY_ENTRIES, history.size)
        assertEquals(MAX_REPLAY_HISTORY_FAVORITES, history.count { it.isFavorite })
    }

    @Test
    fun withTitle_onlyUpdatesMatchingEntry() {
        val history = emptyList<ReplayHistoryEntry>()
            .withVisit(urlA, now = 1)
            .withVisit(urlB, now = 2)
            .withTitle(urlA, "Yugi vs Kaiba")

        assertNull(history.first { it.url == urlB }.title)
        assertEquals("Yugi vs Kaiba", history.first { it.url == urlA }.title)
    }

    @Test
    fun without_removesOnlyMatchingEntry() {
        val history = emptyList<ReplayHistoryEntry>()
            .withVisit(urlA, now = 1)
            .withVisit(urlB, now = 2)
            .without("http://www.duelingbook.com/replay?id=1205463-84631138")

        assertEquals(listOf(urlB), history.map { it.url })
    }

    @Test
    fun parseResult_decodesEvaluateJavascriptOutput() {
        assertEquals("Yugi vs Kaiba", ReplayTitleScript.parseResult("\"Yugi vs Kaiba\""))
        assertEquals("A \"B\" vs C", ReplayTitleScript.parseResult("\"A \\\"B\\\" vs C\""))
        assertNull(ReplayTitleScript.parseResult("\"\""))
        assertNull(ReplayTitleScript.parseResult("null"))
        assertNull(ReplayTitleScript.parseResult(null))
        assertNull(ReplayTitleScript.parseResult("not json"))
        assertNull(ReplayTitleScript.parseResult("\"username vs username\""))
        assertNull(ReplayTitleScript.parseResult("\"Yugi vs Username\""))
    }

    @Test
    fun toReplayHistory_countsEntriesAndFavorites() {
        val entries = emptyList<ReplayHistoryEntry>()
            .withVisit(urlA, now = 1)
            .withVisit(urlB, now = 2)
            .withVisit("https://www.duelingbook.com/replay?id=3", now = 3)
            .withFavorite(urlA, isFavorite = true)
            .withFavorite(urlB, isFavorite = true)

        val history = entries.toReplayHistory()

        assertEquals(entries, history.entries)
        assertEquals(3, history.entryCount)
        assertEquals(2, history.favoriteCount)
    }
}
