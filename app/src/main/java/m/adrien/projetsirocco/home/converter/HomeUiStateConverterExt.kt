package m.adrien.projetsirocco.home.converter

import m.adrien.projetsirocco.history.converter.toUiItem
import m.adrien.projetsirocco.history.data.ReplayHistory
import m.adrien.projetsirocco.history.data.isBelowFavoriteLimit
import m.adrien.projetsirocco.home.uiState.HomeUiState

const val HOME_TABLE_SIZE = 5

fun ReplayHistory.toHomeUiState(): HomeUiState.Loaded {
    val items = entries.toUiItem()
    return HomeUiState.Loaded(
        recent = items.take(HOME_TABLE_SIZE),
        favorites = items.filter { it.isFavorite }.take(HOME_TABLE_SIZE),
        canAddFavorite = isBelowFavoriteLimit(favoriteCount),
    )
}