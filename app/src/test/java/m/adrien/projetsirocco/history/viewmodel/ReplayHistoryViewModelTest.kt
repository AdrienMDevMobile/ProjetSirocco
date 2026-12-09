package m.adrien.projetsirocco.history.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import m.adrien.projetsirocco.history.data.FakeHistoryDataStore
import m.adrien.projetsirocco.history.data.ReplayHistoryEntry
import m.adrien.projetsirocco.history.data.ReplayHistoryRepository
import m.adrien.projetsirocco.history.domain.ReplayHistoryMaxEntryExt.MAX_REPLAY_HISTORY_FAVORITES
import m.adrien.projetsirocco.history.uiState.ROW_VANISH_DURATION_MS
import m.adrien.projetsirocco.history.uiState.ReplayHistoryUiState
import m.adrien.projetsirocco.history.viewmodel.ReplayHistoryViewModel.UserInput
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReplayHistoryViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val scheduler = dispatcher.scheduler

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun entry(id: Int, isFavorite: Boolean = false) = ReplayHistoryEntry(
        url = "https://www.duelingbook.com/replay?id=$id",
        replayId = "$id",
        lastViewedAt = id.toLong(),
        isFavorite = isFavorite,
    )

    private fun viewModel(entries: List<ReplayHistoryEntry>) =
        ReplayHistoryViewModel(ReplayHistoryRepository(FakeHistoryDataStore(entries))).also {
            scheduler.runCurrent()
        }

    private val ReplayHistoryViewModel.loaded
        get() = uiState.value as ReplayHistoryUiState.Loaded

    @Test
    fun favoriteLimit_blocksNewFavorite_untilOneIsRemoved() {
        val favorites = List(MAX_REPLAY_HISTORY_FAVORITES) { entry(it, isFavorite = true) }
        val other = entry(MAX_REPLAY_HISTORY_FAVORITES)
        val viewModel = viewModel(favorites + other)

        viewModel.onUserInput(UserInput.OnToggleFavorite(other.key))
        scheduler.runCurrent()

        assertFalse(viewModel.loaded.items.first { it.id == other.key }.isFavorite)
        assertFalse(viewModel.loaded.canAddFavorite)

        viewModel.onUserInput(UserInput.OnToggleFavorite(favorites.last().key))

        assertTrue(viewModel.loaded.canAddFavorite)
    }

    @Test
    fun delete_countsDownAtOnce_andRowFadesBeforeLeaving() {
        val viewModel = viewModel(List(3) { entry(it) })

        viewModel.onUserInput(UserInput.OnDelete("1"))

        assertEquals(2, viewModel.loaded.replayCount)
        assertTrue(viewModel.loaded.items.first { it.id == "1" }.isVanishing)

        scheduler.runCurrent()
        scheduler.advanceTimeBy(ROW_VANISH_DURATION_MS + 1)
        scheduler.runCurrent()

        assertTrue(viewModel.loaded.items.none { it.id == "1" })
        assertEquals(2, viewModel.loaded.replayCount)
    }
}
