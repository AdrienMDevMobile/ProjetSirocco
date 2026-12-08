package m.adrien.projetsirocco.replay.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import m.adrien.projetsirocco.history.data.FakeHistoryDataStore
import m.adrien.projetsirocco.history.data.ReplayHistoryEntry
import m.adrien.projetsirocco.history.data.ReplayHistoryRepository
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.uiState.ReplayTitleUiState
import m.adrien.projetsirocco.replay.viewmodel.ReplayViewerViewModel.UserInput
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Drives the virtual clock by hand instead of runTest, which would wait on the page scan:
// it loops forever once a page has loaded.
@OptIn(ExperimentalCoroutinesApi::class)
class ReplayViewerViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val scheduler = dispatcher.scheduler
    private val replayId = "1205463-84631138"
    private val url = "https://www.duelingbook.com/replay?id=$replayId"

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(
        replayUrl: String = url,
        history: List<ReplayHistoryEntry> = emptyList(),
    ) = ReplayViewerViewModel(
        savedStateHandle = SavedStateHandle(mapOf("replayId" to replayUrl)),
        historyRepository = ReplayHistoryRepository(FakeHistoryDataStore(history)),
    )

    private val savedTitleHistory = listOf(
        ReplayHistoryEntry(url = url, replayId = replayId, title = "A vs B", lastViewedAt = 0L)
    )

    private fun viewModelWithSavedTitle() =
        viewModel(history = savedTitleHistory).also { scheduler.runCurrent() }

    private fun loadedViewModel(): ReplayViewerViewModel = viewModel().load()

    private fun ReplayViewerViewModel.load() = apply {
        pageFinished()
        answer(ready = true, title = "A vs B")
    }

    private fun ReplayViewerViewModel.pageFinished() {
        onUserInput(UserInput.OnPageFinishedLoading)
        scheduler.runCurrent()
    }

    // Answers a snapshot request as the screen would; generation 0 is the first page load.
    private fun ReplayViewerViewModel.answer(
        ready: Boolean? = null,
        title: String? = null,
        hands: String? = null,
        generation: Int = 0,
    ) {
        val raw = buildJsonObject {
            ready?.let { put("ready", it) }
            title?.let { put("title", it) }
            hands?.let { put("handsModeId", it) }
        }.toString()
        onUserInput(UserInput.OnPageSnapshot(generation, raw))
    }

    // Built through a ViewModelStore so that clear() runs onCleared and cancels viewModelScope.
    private fun storedViewModel(store: ViewModelStore): ReplayViewerViewModel =
        ViewModelProvider.create(store, viewModelFactory { initializer { viewModel() } })[ReplayViewerViewModel::class]

    private val ReplayViewerViewModel.areControlsEnabled
        get() = replayControlBoardUiState.value.areControlsEnabled

    private val ReplayViewerViewModel.selectedHandsMode
        get() = replayControlBoardUiState.value.selectedHandsMode

    @Test
    fun httpOrSchemelessUrl_isLoadedOverHttps() {
        assertEquals(url, viewModel(url.replace("https://", "http://")).currentUrl.value)
        assertEquals(url, viewModel(url.removePrefix("https://")).currentUrl.value)
    }

    @Test
    fun actionBeforeLoad_isIgnored() {
        val viewModel = viewModel()

        viewModel.onUserInput(UserInput.OnReplayAction(ReplayAction.Play))

        assertNull(viewModel.injectAction.value)
    }

    @Test
    fun actionAfterLoad_injectsItsButtonId() {
        val viewModel = loadedViewModel()

        viewModel.onUserInput(UserInput.OnReplayAction(ReplayAction.NextPlay))

        assertEquals("next_btn", viewModel.injectAction.value?.getValue())
    }

    @Test
    fun actionsWithoutDomId_neverReachInjection() {
        val viewModel = loadedViewModel()

        listOf(
            ReplayAction.ToggleHideOpponentStats,
            ReplayAction.ShowNextGameHint,
            ReplayAction.CloseView,
        ).forEach { viewModel.onUserInput(UserInput.OnReplayAction(it)) }

        assertNull(viewModel.injectAction.value)
    }

    @Test
    fun closeView_hidesTitleAndClosesPanel() {
        val viewModel = loadedViewModel()
        viewModel.onUserInput(UserInput.OnViewPanelScanned("\"Graveyard\""))
        assertEquals("Graveyard", viewModel.replayControlBoardUiState.value.openedViewPanelTitle)

        viewModel.onUserInput(UserInput.OnReplayAction(ReplayAction.CloseView))

        assertNull(viewModel.replayControlBoardUiState.value.openedViewPanelTitle)
        assertNotNull(viewModel.closeViewPanel.value)
    }

    @Test
    fun snapshot_isRequestedOnPageFinishedWithItsGeneration() {
        val viewModel = viewModel()
        assertNull(viewModel.readPageSnapshot.value)

        viewModel.pageFinished()

        assertEquals(0, viewModel.readPageSnapshot.value?.getValue())
    }

    @Test
    fun replayDataNotArrived_keepsBoardLocked() {
        val viewModel = viewModel()
        viewModel.pageFinished()

        viewModel.answer(ready = false, title = "A vs B")
        viewModel.onUserInput(UserInput.OnReplayAction(ReplayAction.NextPlay))

        assertFalse(viewModel.areControlsEnabled)
        assertNull(viewModel.injectAction.value)
    }

    @Test
    fun replayDataArrived_unlocksBoard() {
        val viewModel = viewModel()
        viewModel.pageFinished()

        viewModel.answer(ready = true)

        assertTrue(viewModel.areControlsEnabled)
    }

    @Test
    fun readySignalMissingFromPage_unlocksAfterFallback() {
        val viewModel = viewModel()
        viewModel.pageFinished()

        repeat(18) { viewModel.answer() }
        viewModel.onUserInput(UserInput.OnPageSnapshot(0, "not json"))
        assertFalse(viewModel.areControlsEnabled)
        viewModel.answer()

        assertTrue(viewModel.areControlsEnabled)
    }

    @Test
    fun pageFinishedAgainAfterLoad_keepsBoardUnlocked() {
        val viewModel = loadedViewModel()

        viewModel.pageFinished()
        viewModel.answer(ready = false)

        assertTrue(viewModel.areControlsEnabled)
    }

    @Test
    fun handsMode_isUnselectedUntilReadFromPage() {
        val viewModel = loadedViewModel()
        assertNull(viewModel.selectedHandsMode)

        viewModel.answer(hands = "show1_rb")

        assertEquals(ReplayAction.ShowHand, viewModel.selectedHandsMode)
    }

    @Test
    fun readyAndHandsModeInSameSnapshot_appliesBoth() {
        val viewModel = viewModel()
        viewModel.pageFinished()

        viewModel.answer(ready = true, hands = "show_rb")

        assertTrue(viewModel.areControlsEnabled)
        assertEquals(ReplayAction.HideHand, viewModel.selectedHandsMode)
    }

    @Test
    fun allValuesRead_stopsSnapshotButKeepsScanningViewPanel() {
        val viewModel = loadedViewModel()
        viewModel.answer(hands = "show2_rb")
        val lastSnapshotRequest = viewModel.readPageSnapshot.value
        val lastPanelScan = viewModel.scanViewPanel.value

        scheduler.advanceTimeBy(2_000)
        scheduler.runCurrent()

        assertSame(lastSnapshotRequest, viewModel.readPageSnapshot.value)
        assertNotSame(lastPanelScan, viewModel.scanViewPanel.value)
    }

    @Test
    fun titleMissing_keepsRequestingSnapshot() {
        val viewModel = viewModel()
        viewModel.pageFinished()
        viewModel.answer(ready = true, hands = "show2_rb")
        val lastRequest = viewModel.readPageSnapshot.value

        scheduler.advanceTimeBy(600)
        scheduler.runCurrent()

        assertNotSame(lastRequest, viewModel.readPageSnapshot.value)
    }

    @Test
    fun handsModeRead_isNotReadAgain() {
        val viewModel = loadedViewModel()
        viewModel.answer(hands = "show2_rb")

        viewModel.answer(hands = "show_rb")

        assertEquals(ReplayAction.ShowBoth, viewModel.selectedHandsMode)
    }

    @Test
    fun handsModeUnreadable_givesUpAfterLoad() {
        val viewModel = loadedViewModel()

        repeat(20) { viewModel.answer() }
        val lastRequest = viewModel.readPageSnapshot.value
        scheduler.advanceTimeBy(2_000)
        scheduler.runCurrent()

        assertNull(viewModel.selectedHandsMode)
        assertSame(lastRequest, viewModel.readPageSnapshot.value)
    }

    @Test
    fun refresh_readsAllValuesAgain() {
        val viewModel = loadedViewModel()
        viewModel.answer(hands = "show2_rb")

        viewModel.onUserInput(UserInput.OnRefresh)
        viewModel.pageFinished()

        assertEquals(1, viewModel.readPageSnapshot.value?.getValue())
        viewModel.answer(ready = true, hands = "show_rb", generation = 1)
        assertEquals(ReplayAction.HideHand, viewModel.selectedHandsMode)
    }

    @Test
    fun refresh_dropsLateViewPanelScan() {
        val viewModel = loadedViewModel()

        viewModel.onUserInput(UserInput.OnRefresh)
        viewModel.onUserInput(UserInput.OnViewPanelScanned("\"Graveyard\""))

        assertNull(viewModel.replayControlBoardUiState.value.openedViewPanelTitle)
    }

    @Test
    fun handsModeReadBeforeLoad_isIgnored() {
        val viewModel = viewModel()
        viewModel.pageFinished()

        viewModel.answer(ready = false, hands = "show1_rb")

        assertNull(viewModel.selectedHandsMode)
    }

    @Test
    fun refresh_forgetsHandsModeAndIgnoresReadsUntilLoaded() {
        val viewModel = loadedViewModel()
        viewModel.answer(hands = "show_rb")

        viewModel.onUserInput(UserInput.OnRefresh)
        viewModel.pageFinished()
        viewModel.answer(ready = false, hands = "show1_rb", generation = 1)

        assertNull(viewModel.selectedHandsMode)
    }

    @Test
    fun handsModeReadSentBeforeUserChoice_doesNotRevertIt() {
        val viewModel = loadedViewModel()

        viewModel.onUserInput(UserInput.OnReplayAction(ReplayAction.ShowBoth))
        viewModel.answer(hands = "show1_rb")

        assertEquals(ReplayAction.ShowBoth, viewModel.selectedHandsMode)
    }

    @Test
    fun extractionGivesUp_showsReplayIdWithoutUnlocking() {
        val viewModel = viewModel()
        viewModel.pageFinished()

        repeat(19) { viewModel.answer(ready = false) }
        assertEquals(ReplayTitleUiState.Loading, viewModel.replayTitle.value)
        viewModel.answer(ready = false)

        assertFalse(viewModel.areControlsEnabled)
        assertEquals(ReplayTitleUiState.NotFound(replayId), viewModel.replayTitle.value)
    }

    @Test
    fun refresh_stopsAutoPlayAndLocksBoard() {
        val viewModel = loadedViewModel()
        viewModel.onUserInput(UserInput.OnReplayAction(ReplayAction.AutoPlay))
        assertTrue(viewModel.replayControlBoardUiState.value.isAutoPlayOn)

        viewModel.onUserInput(UserInput.OnRefresh)

        assertFalse(viewModel.replayControlBoardUiState.value.isAutoPlayOn)
        assertFalse(viewModel.areControlsEnabled)
    }

    @Test
    fun refresh_stopsSnapshotRequestsUntilPageFinished() {
        val viewModel = loadedViewModel()

        viewModel.onUserInput(UserInput.OnRefresh)
        val lastRequest = viewModel.readPageSnapshot.value
        scheduler.advanceTimeBy(2_000)
        scheduler.runCurrent()

        assertSame(lastRequest, viewModel.readPageSnapshot.value)

        viewModel.pageFinished()

        assertEquals(1, viewModel.readPageSnapshot.value?.getValue())
    }

    @Test
    fun refresh_dropsLateSnapshotFromPreviousPage() {
        val viewModel = viewModel()
        viewModel.pageFinished()

        viewModel.onUserInput(UserInput.OnRefresh)
        viewModel.answer(ready = true, title = "A vs B")
        viewModel.pageFinished()
        viewModel.answer(ready = true, title = "A vs B")

        assertFalse(viewModel.areControlsEnabled)
        assertEquals(ReplayTitleUiState.Loading, viewModel.replayTitle.value)
    }

    @Test
    fun autoPlay_injectsNextPlayOnTheVirtualClock() {
        val viewModel = loadedViewModel()

        viewModel.onUserInput(UserInput.OnReplayAction(ReplayAction.AutoPlay))
        scheduler.advanceTimeBy(1_200)
        scheduler.runCurrent()

        assertEquals("next_btn", viewModel.injectAction.value?.getValue())
    }

    @Test
    fun autoPlay_stopsWhenViewModelIsCleared() {
        val store = ViewModelStore()
        val viewModel = storedViewModel(store).load()
        viewModel.onUserInput(UserInput.OnReplayAction(ReplayAction.AutoPlay))
        scheduler.advanceTimeBy(1_200)
        scheduler.runCurrent()
        val lastInjection = viewModel.injectAction.value
        assertEquals("next_btn", lastInjection?.getValue())

        store.clear()
        scheduler.advanceTimeBy(5_000)
        scheduler.runCurrent()

        assertSame(lastInjection, viewModel.injectAction.value)
    }

    @Test
    fun refreshedThenHidden_scansAgainWhenVisible() {
        val viewModel = viewModel()
        viewModel.pageFinished()
        viewModel.onUserInput(UserInput.OnRefresh)
        viewModel.pageFinished()
        viewModel.onUserInput(UserInput.OnScreenHidden)
        val lastRequest = viewModel.readPageSnapshot.value

        viewModel.onUserInput(UserInput.OnScreenVisible)
        scheduler.runCurrent()

        assertNotSame(lastRequest, viewModel.readPageSnapshot.value)
    }

    @Test
    fun savedTitle_isKeptAndBoardWaitsForReplayData() {
        val viewModel = viewModelWithSavedTitle()
        assertEquals(ReplayTitleUiState.Found("A vs B"), viewModel.replayTitle.value)

        viewModel.pageFinished()
        viewModel.answer(ready = false, title = "C vs D")

        assertEquals(ReplayTitleUiState.Found("A vs B"), viewModel.replayTitle.value)
        assertFalse(viewModel.areControlsEnabled)

        viewModel.answer(ready = true)

        assertTrue(viewModel.areControlsEnabled)
    }

    @Test
    fun savedTitle_refreshStillSkipsExtraction() {
        val viewModel = viewModelWithSavedTitle()
        viewModel.pageFinished()
        viewModel.answer(ready = true)

        viewModel.onUserInput(UserInput.OnRefresh)
        assertFalse(viewModel.areControlsEnabled)
        viewModel.pageFinished()
        viewModel.answer(ready = false, title = "C vs D", generation = 1)

        assertEquals(ReplayTitleUiState.Found("A vs B"), viewModel.replayTitle.value)
        assertFalse(viewModel.areControlsEnabled)
    }

    @Test
    fun savedTitleReadAfterPageLoad_stopsExtraction() {
        val viewModel = viewModel(history = savedTitleHistory)
        viewModel.pageFinished()

        repeat(20) { viewModel.answer(ready = false) }

        assertEquals(ReplayTitleUiState.Found("A vs B"), viewModel.replayTitle.value)
    }

    @Test
    fun extractedTitle_isNotExtractedAgainAfterRefresh() {
        val viewModel = loadedViewModel()

        viewModel.onUserInput(UserInput.OnRefresh)
        viewModel.pageFinished()
        viewModel.answer(title = "C vs D", generation = 1)

        assertEquals(ReplayTitleUiState.Found("A vs B"), viewModel.replayTitle.value)
    }

    @Test
    fun pageFinishedWhileHidden_waitsUntilVisible() {
        val viewModel = viewModel()
        viewModel.onUserInput(UserInput.OnScreenHidden)
        viewModel.onUserInput(UserInput.OnPageFinishedLoading)

        scheduler.advanceTimeBy(20_000)
        scheduler.runCurrent()

        assertNull(viewModel.readPageSnapshot.value)
        assertFalse(viewModel.areControlsEnabled)

        viewModel.onUserInput(UserInput.OnScreenVisible)
        scheduler.runCurrent()

        assertNotNull(viewModel.readPageSnapshot.value)
    }
}
