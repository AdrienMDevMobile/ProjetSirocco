package m.adrien.projetsirocco.home.viewmodel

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
import m.adrien.projetsirocco.home.uiState.HomeReplaysState
import m.adrien.projetsirocco.home.viewmodel.HomeViewModel.UserInput
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val scheduler = dispatcher.scheduler
    private val url = "https://www.duelingbook.com/replay?id=1205463-84631138"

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

    private fun viewModel(entries: List<ReplayHistoryEntry> = emptyList()) =
        HomeViewModel(ReplayHistoryRepository(FakeHistoryDataStore(entries))).also {
            scheduler.runCurrent()
        }

    private val HomeViewModel.loaded
        get() = uiState.value.replays as HomeReplaysState.Loaded

    @Test
    fun search_opensTrimmedReplayUrl() {
        val viewModel = viewModel()

        viewModel.onUserInput(UserInput.OnUrlChange("  $url  "))
        viewModel.onUserInput(UserInput.OnSearch)

        assertEquals(url, viewModel.openReplay.value?.getValue())
    }

    @Test
    fun search_invalidUrl_showsErrorUntilNextEdit() {
        val viewModel = viewModel()

        viewModel.onUserInput(UserInput.OnUrlChange("https://www.duelingbook.com/"))
        viewModel.onUserInput(UserInput.OnSearch)

        assertNull(viewModel.openReplay.value)
        assertTrue(viewModel.uiState.value.search.showError)

        viewModel.onUserInput(UserInput.OnUrlChange(url))

        assertFalse(viewModel.uiState.value.search.showError)
    }

    @Test
    fun favoriteLimit_blocksNewFavorite_untilOneIsRemoved() {
        val favorites = List(MAX_REPLAY_HISTORY_FAVORITES) { entry(it, isFavorite = true) }
        val newest = entry(MAX_REPLAY_HISTORY_FAVORITES)
        val viewModel = viewModel(favorites + newest)

        viewModel.onUserInput(UserInput.OnToggleFavorite(newest.key))
        scheduler.runCurrent()

        assertFalse(viewModel.loaded.recent.first { it.id == newest.key }.isFavorite)
        assertFalse(viewModel.loaded.canAddFavorite)

        viewModel.onUserInput(UserInput.OnToggleFavorite(favorites.last().key))

        assertTrue(viewModel.loaded.canAddFavorite)
    }

    @Test
    fun delete_fadesInPlace_thenLeavesTheTable() {
        val viewModel = viewModel(List(3) { entry(it) })

        viewModel.onUserInput(UserInput.OnDelete("1"))
        scheduler.runCurrent()

        assertTrue(viewModel.loaded.recent.first { it.id == "1" }.isVanishing)

        scheduler.advanceTimeBy(ROW_VANISH_DURATION_MS + 1)
        scheduler.runCurrent()

        assertTrue(viewModel.loaded.recent.none { it.id == "1" })
    }

    @Test
    fun starredAgainDuringFade_showsTheRealFavorite() {
        val viewModel = viewModel(listOf(entry(1, isFavorite = true)))

        viewModel.onUserInput(UserInput.OnToggleFavorite("1"))
        scheduler.runCurrent()
        assertTrue(viewModel.loaded.favorites.single().isVanishing)

        viewModel.onUserInput(UserInput.OnToggleFavorite("1"))
        scheduler.runCurrent()

        assertFalse(viewModel.loaded.favorites.single().isVanishing)
        assertTrue(viewModel.loaded.favorites.single().isFavorite)
    }
}
