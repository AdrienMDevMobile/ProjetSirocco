package m.adrien.projetsirocco.history.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReplayHistoryRepository(private val dataStore: DataStore<List<ReplayHistoryEntry>>) {

    val history: Flow<ReplayHistory> = dataStore.data.map { entries ->
        ReplayHistory(entries, favoriteCount = entries.count { it.isFavorite })
    }

    suspend fun recordVisit(url: String, now: Long = System.currentTimeMillis()) {
        dataStore.updateData { it.withVisit(url, now) }
    }

    suspend fun updateTitle(url: String, title: String) {
        dataStore.updateData { it.withTitle(url, title) }
    }

    suspend fun setFavorite(url: String, isFavorite: Boolean) {
        dataStore.updateData { it.withFavorite(url, isFavorite) }
    }

    suspend fun remove(url: String) {
        dataStore.updateData { it.without(url) }
    }

    suspend fun clear() {
        dataStore.updateData { emptyList() }
    }

    companion object {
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
