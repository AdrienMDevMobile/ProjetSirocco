package m.adrien.projetsirocco.history.converter

import m.adrien.projetsirocco.history.data.ReplayHistoryEntry
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem

fun List<ReplayHistoryEntry>.toUiItem(): List<ReplayHistoryItemUiItem> =
    sortedByDescending { it.lastViewedAt }.map { entry ->
        ReplayHistoryItemUiItem(
            id = entry.key,
            name = entry.title,
            url = entry.url,
            watchedAt = entry.lastViewedAt,
            isFavorite = entry.isFavorite,
        )
    }

// Puts rows that are fading out back at their place (by date, like toUiItem).
fun List<ReplayHistoryItemUiItem>.withVanishing(
    vanishing: Collection<ReplayHistoryItemUiItem>,
): List<ReplayHistoryItemUiItem> =
    (filterNot { item -> vanishing.any { it.id == item.id } } + vanishing)
        .sortedByDescending { it.watchedAt }
