package m.adrien.projetsirocco.history.data

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

// Stores the whole history as one JSON array. Fine for a list capped at
// MAX_REPLAY_HISTORY_ENTRIES; switch to Room if the history ever needs to grow unbounded.
object ReplayHistorySerializer : Serializer<List<ReplayHistoryEntry>> {

    // ignoreUnknownKeys: an older app version can still read a file written by a newer one.
    private val json = Json { ignoreUnknownKeys = true }

    override val defaultValue: List<ReplayHistoryEntry> = emptyList()

    override suspend fun readFrom(input: InputStream): List<ReplayHistoryEntry> =
        try {
            json.decodeFromString(input.readBytes().decodeToString())
        } catch (e: SerializationException) {
            throw CorruptionException("Unreadable replay history", e)
        }

    override suspend fun writeTo(t: List<ReplayHistoryEntry>, output: OutputStream) {
        output.write(json.encodeToString(t).encodeToByteArray())
    }
}
