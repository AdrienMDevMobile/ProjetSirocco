package m.adrien.projetsirocco.home.uiState

import m.adrien.projetsirocco.history.converter.toUiItem
import m.adrien.projetsirocco.history.data.ReplayHistory
import m.adrien.projetsirocco.history.data.ReplayHistoryEntry
import m.adrien.projetsirocco.history.data.toReplayHistory
import m.adrien.projetsirocco.history.domain.ReplayHistoryMaxEntryExt.MAX_REPLAY_HISTORY_FAVORITES
import m.adrien.projetsirocco.home.converter.toHomeReplaysState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeUiStateTest {

    private fun entry(id: Int, isFavorite: Boolean = false) = ReplayHistoryEntry(
        url = "https://www.duelingbook.com/replay?id=$id",
        replayId = "$id",
        lastViewedAt = id.toLong(),
        isFavorite = isFavorite,
    )

    @Test
    fun recent_isCappedAndNewestFirst() {
        val state = List(8) { entry(it) }.toReplayHistory().toHomeReplaysState()

        assertEquals(listOf("7", "6", "5", "4", "3"), state.recent.map { it.id })
    }

    @Test
    fun favorites_comeFromAllEntries_notOnlyTheRecentOnes() {
        val entries = List(10) { entry(it, isFavorite = it < 2) }

        val state = entries.toReplayHistory().toHomeReplaysState()

        assertTrue(state.recent.none { it.isFavorite })
        assertEquals(listOf("1", "0"), state.favorites.map { it.id })
    }

    @Test
    fun favorites_areCappedAndNewestFirst() {
        val state = List(8) { entry(it, isFavorite = true) }.toReplayHistory().toHomeReplaysState()

        assertEquals(listOf("7", "6", "5", "4", "3"), state.favorites.map { it.id })
    }

    @Test
    fun canAddFavorite_usesTheFavoriteCount() {
        val entries = listOf(entry(1, isFavorite = true))

        assertFalse(
            ReplayHistory(
                entries,
                entryCount = entries.size,
                favoriteCount = MAX_REPLAY_HISTORY_FAVORITES,
            ).toHomeReplaysState().canAddFavorite
        )
        assertTrue(
            ReplayHistory(
                entries,
                entryCount = entries.size,
                favoriteCount = MAX_REPLAY_HISTORY_FAVORITES - 1,
            ).toHomeReplaysState().canAddFavorite
        )
    }

    @Test
    fun vanishingRecent_keepsItsSlot_untilTheFadeEnds() {
        val before = List(8) { entry(it) }
        val deleted = before.toUiItem().first { it.id == "6" }.copy(isVanishing = true)
        // DataStore already re-emitted without the deleted replay.
        val after = before.filterNot { it.replayId == "6" }.toReplayHistory()

        val state = after.toHomeReplaysState(vanishingRecent = listOf(deleted))

        assertEquals(listOf("7", "6", "5", "4", "3"), state.recent.map { it.id })
        assertTrue(state.recent[1].isVanishing)
    }

    @Test
    fun vanishingFavorite_staysInFavorites_butNotAsFavoriteInRecent() {
        val unfavorited = entry(7, isFavorite = true)
        val ghost = listOf(unfavorited).toUiItem().single().copy(isVanishing = true)
        val history = listOf(unfavorited.copy(isFavorite = false), entry(6, isFavorite = true))
            .toReplayHistory()

        val state = history.toHomeReplaysState(vanishingFavorites = listOf(ghost))

        assertEquals(listOf("7", "6"), state.favorites.map { it.id })
        assertTrue(state.favorites.first().isVanishing)
        assertFalse(state.recent.first { it.id == "7" }.isFavorite)
        assertFalse(state.recent.first { it.id == "7" }.isVanishing)
    }
}
