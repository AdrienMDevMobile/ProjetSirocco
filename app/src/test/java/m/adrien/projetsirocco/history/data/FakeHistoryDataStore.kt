package m.adrien.projetsirocco.history.data

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// In-memory DataStore for ViewModel tests: no file, no serializer.
class FakeHistoryDataStore(
    initial: List<ReplayHistoryEntry> = emptyList(),
) : DataStore<List<ReplayHistoryEntry>> {
    private val state = MutableStateFlow(initial)
    override val data: Flow<List<ReplayHistoryEntry>> = state

    override suspend fun updateData(
        transform: suspend (t: List<ReplayHistoryEntry>) -> List<ReplayHistoryEntry>,
    ): List<ReplayHistoryEntry> = transform(state.value).also { state.value = it }
}
