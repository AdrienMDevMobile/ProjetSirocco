package m.adrien.projetsirocco.history.data

import androidx.datastore.core.CorruptionException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

// Stored files must stay readable: a decoding failure replaces the whole history with nothing.
class ReplayHistorySerializerTest {

    private fun read(json: String): List<ReplayHistoryEntry> = runBlocking {
        ReplayHistorySerializer.readFrom(ByteArrayInputStream(json.encodeToByteArray()))
    }

    @Test
    fun readsStoredFormat_withOmittedDefaultsAndUnknownKeys() {
        val stored = """
            [
              {"url":"https://www.duelingbook.com/replay?id=1","replayId":"1","lastViewedAt":5,"addedLater":true},
              {"url":"https://www.duelingbook.com/replay?id=2","replayId":"2","title":"A vs B","lastViewedAt":4,"isFavorite":true}
            ]
        """

        assertEquals(
            listOf(
                ReplayHistoryEntry(
                    url = "https://www.duelingbook.com/replay?id=1",
                    replayId = "1",
                    lastViewedAt = 5,
                ),
                ReplayHistoryEntry(
                    url = "https://www.duelingbook.com/replay?id=2",
                    replayId = "2",
                    title = "A vs B",
                    lastViewedAt = 4,
                    isFavorite = true,
                ),
            ),
            read(stored),
        )
    }

    @Test
    fun writtenHistory_readsBackUnchanged() {
        val entries = listOf(
            ReplayHistoryEntry(url = "https://www.duelingbook.com/replay?id=1", replayId = "1", lastViewedAt = 5),
            ReplayHistoryEntry(
                url = "https://www.duelingbook.com/replay",
                replayId = null,
                title = "A vs B",
                lastViewedAt = 4,
                isFavorite = true,
            ),
        )
        val output = ByteArrayOutputStream()
        runBlocking { ReplayHistorySerializer.writeTo(entries, output) }

        assertEquals(entries, read(output.toByteArray().decodeToString()))
    }

    @Test
    fun malformedFile_isReportedAsCorrupted() {
        assertThrows(CorruptionException::class.java) { read("not json") }
    }
}
