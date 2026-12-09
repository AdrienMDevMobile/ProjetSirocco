package m.adrien.projetsirocco.history.domain

import m.adrien.projetsirocco.history.data.ReplayHistoryEntry

object ReplayHistoryMaxEntryExt {
    const val MAX_REPLAY_HISTORY_ENTRIES = 50
    const val MAX_REPLAY_HISTORY_FAVORITES = MAX_REPLAY_HISTORY_ENTRIES - 1

    // Single favorites rule, shared by the stored entries and the UI state.
    fun isBelowFavoriteLimit(
        favoriteCount: Int,
        maxFavorites: Int = MAX_REPLAY_HISTORY_FAVORITES
    ): Boolean =
        favoriteCount < maxFavorites

    fun List<ReplayHistoryEntry>.canAddFavorite(maxFavorites: Int = MAX_REPLAY_HISTORY_FAVORITES): Boolean =
        isBelowFavoriteLimit(count { it.isFavorite }, maxFavorites)

}