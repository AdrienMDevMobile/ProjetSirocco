package m.adrien.projetsirocco.history.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
    }
}
