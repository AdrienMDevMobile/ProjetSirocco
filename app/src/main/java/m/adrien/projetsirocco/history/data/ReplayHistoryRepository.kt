package m.adrien.projetsirocco.history.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Disk errors are logged, never thrown: the history is a convenience and must not crash a screen.
class ReplayHistoryRepository(private val dataStore: DataStore<List<ReplayHistoryEntry>>) {

    val history: Flow<ReplayHistory> = dataStore.data
        .catch { e ->
            if (e !is IOException) throw e
            Log.w(LOG_TAG, "Replay history read failed", e)
            emit(emptyList())
        }
        .map { it.toReplayHistory() }

    suspend fun recordVisit(url: String, now: Long = System.currentTimeMillis()) {
        update { it.withVisit(url, now) }
    }

    suspend fun updateTitle(url: String, title: String) {
        update { it.withTitle(url, title) }
    }

    suspend fun setFavorite(url: String, isFavorite: Boolean) {
        update { it.withFavorite(url, isFavorite) }
    }

    suspend fun remove(url: String) {
        update { it.without(url) }
    }

    suspend fun clear() {
        update { emptyList() }
    }

    private suspend fun update(transform: (List<ReplayHistoryEntry>) -> List<ReplayHistoryEntry>) {
        try {
            dataStore.updateData { transform(it) }
        } catch (e: IOException) {
            Log.w(LOG_TAG, "Replay history write failed", e)
        }
    }

    companion object {
        private const val LOG_TAG = "ReplayHistoryRepository"
        //The name of the full path already include the name of my app
        private const val FILE_NAME = "datastore/replay_history.json"

        // DataStore requires a single instance per file: call this once (see SiroccoApplication).
        fun create(context: Context): ReplayHistoryRepository = ReplayHistoryRepository(
            DataStoreFactory.create(
                serializer = ReplayHistorySerializer,
                // A corrupted file only costs the history, never a crash.
                corruptionHandler = ReplaceFileCorruptionHandler { emptyList() },
                produceFile = { context.applicationContext.filesDir.resolve(FILE_NAME) },
            )
        )
    }
}
