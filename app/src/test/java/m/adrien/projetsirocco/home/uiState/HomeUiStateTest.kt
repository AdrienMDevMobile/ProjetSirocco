package m.adrien.projetsirocco.home.uiState

import m.adrien.projetsirocco.history.data.MAX_REPLAY_HISTORY_FAVORITES
import m.adrien.projetsirocco.history.data.ReplayHistory
import m.adrien.projetsirocco.history.data.ReplayHistoryEntry
import m.adrien.projetsirocco.home.converter.toHomeUiState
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

    private fun List<ReplayHistoryEntry>.toHistory() =
        ReplayHistory(this, favoriteCount = count { it.isFavorite })

    @Test
    fun recent_isCappedAndNewestFirst() {
        val state = List(8) { entry(it) }.toHistory().toHomeUiState()

        assertEquals(listOf("7", "6", "5", "4", "3"), state.recent.map { it.id })
    }

    @Test
    fun favorites_comeFromAllEntries_notOnlyTheRecentOnes() {
        val entries = List(10) { entry(it, isFavorite = it < 2) }

        val state = entries.toHistory().toHomeUiState()

        assertTrue(state.recent.none { it.isFavorite })
        assertEquals(listOf("1", "0"), state.favorites.map { it.id })
    }

    @Test
    fun favorites_areCappedAndNewestFirst() {
        val state = List(8) { entry(it, isFavorite = true) }.toHistory().toHomeUiState()

        assertEquals(listOf("7", "6", "5", "4", "3"), state.favorites.map { it.id })
    }

    @Test
    fun canAddFavorite_usesTheFavoriteCount() {
        val entries = listOf(entry(1, isFavorite = true))

        assertFalse(
            ReplayHistory(
                entries,
                MAX_REPLAY_HISTORY_FAVORITES
            ).toHomeUiState().canAddFavorite
        )
        assertTrue(
            ReplayHistory(
                entries,
                MAX_REPLAY_HISTORY_FAVORITES - 1
            ).toHomeUiState().canAddFavorite
        )
    }
}
