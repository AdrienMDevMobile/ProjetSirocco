package m.adrien.projetsirocco.home.converter

import m.adrien.projetsirocco.history.converter.toUiItem
import m.adrien.projetsirocco.history.converter.withVanishing
import m.adrien.projetsirocco.history.data.ReplayHistory
import m.adrien.projetsirocco.history.domain.ReplayHistoryMaxEntryExt.isBelowFavoriteLimit
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem
import m.adrien.projetsirocco.home.uiState.HomeReplaysState

const val HOME_TABLE_SIZE = 5

fun ReplayHistory.toHomeReplaysState(
    vanishingRecent: Collection<ReplayHistoryItemUiItem> = emptyList(),
    vanishingFavorites: Collection<ReplayHistoryItemUiItem> = emptyList(),
): HomeReplaysState.Loaded {
    val items = entries.toUiItem()
    return HomeReplaysState.Loaded(
        recent = items.withVanishing(vanishingRecent).take(HOME_TABLE_SIZE),
        favorites = items.filter { it.isFavorite }
            .withVanishing(vanishingFavorites)
            .take(HOME_TABLE_SIZE),
        canAddFavorite = isBelowFavoriteLimit(favoriteCount),
    )
}
