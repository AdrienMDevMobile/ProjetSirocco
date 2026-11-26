package m.adrien.projetsirocco.history.data

import kotlinx.serialization.Serializable

// One replay the user opened. Entries are deduplicated on [key], so re-opening a replay moves it
// back to the top of the history instead of adding a second line.
@Serializable
data class ReplayHistoryEntry(
    // Normalized replay URL (always https://), see normalizedDBReplayUrl().
    val url: String,
    // Value of the replay's `id` query parameter, when present.
    val replayId: String?,
    // "Player1 vs Player2", read from the duelingbook page once the replay has loaded.
    val title: String? = null,
    // Epoch milliseconds of the last time this replay was opened.
    val lastViewedAt: Long,
    val isFavorite: Boolean = false,
) {
    val key: String
        get() = replayHistoryKey(url)
}
