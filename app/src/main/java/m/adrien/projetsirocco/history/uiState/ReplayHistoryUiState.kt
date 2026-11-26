package m.adrien.projetsirocco.history.uiState

import m.adrien.projetsirocco.history.data.ReplayHistoryEntry
import m.adrien.projetsirocco.history.data.ReplayTitleScript
import m.adrien.projetsirocco.history.data.isBelowFavoriteLimit

data class ReplayHistoryItem(
    // Stable identity (replay id, or the URL when the replay has none): list key and action target.
    val id: String,
    // "Player1 vs Player2"; null until the title has been read from the replay page.
    val name: String?,
    // Needed to talk to ReplayHistoryRepository, which works on URLs.
    val url: String,
    // Epoch milliseconds (java.time needs API 26, minSdk is 25).
    val watchedAt: Long,
    val isFavorite: Boolean,
)

sealed interface ReplayHistoryUiState {

    // Until the history has been read once, so the empty state doesn't flash on opening.
    data object Loading : ReplayHistoryUiState

    data class Loaded(
        val items: List<ReplayHistoryItem>,
        val query: String = "",
    ) : ReplayHistoryUiState {
        val canAddFavorite: Boolean = isBelowFavoriteLimit(items.count { it.isFavorite })

        val filteredItems: List<ReplayHistoryItem> = query.trim().let { search ->
            if (search.isEmpty()) {
                items
            } else {
                items.filter {
                    it.name?.contains(search, ignoreCase = true) == true ||
                        it.id.contains(search, ignoreCase = true)
                }
            }
        }
    }
}

fun List<ReplayHistoryEntry>.toHistoryItems(): List<ReplayHistoryItem> =
    sortedByDescending { it.lastViewedAt }.map { entry ->
        ReplayHistoryItem(
            id = entry.key,
            name = entry.title,
            url = entry.url,
            watchedAt = entry.lastViewedAt,
            isFavorite = entry.isFavorite,
        )
    }
