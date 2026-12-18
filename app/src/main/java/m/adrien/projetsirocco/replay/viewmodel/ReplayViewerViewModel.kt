package m.adrien.projetsirocco.replay.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import m.adrien.projetsirocco.SiroccoApplication
import m.adrien.projetsirocco.history.data.ReplayHistoryRepository
import m.adrien.projetsirocco.history.data.dbReplayId
import m.adrien.projetsirocco.history.data.normalizedDBReplayUrl
import m.adrien.projetsirocco.history.data.replayHistoryKey
import m.adrien.projetsirocco.history.domain.ReplayHistoryMaxEntryExt.isBelowFavoriteLimit
import m.adrien.projetsirocco.navigation.DBUrls.hasDBReplayUrl
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.data.toJsonButtonId
import m.adrien.projetsirocco.replay.script.Diag
import m.adrien.projetsirocco.replay.script.PageSnapshotScript
import m.adrien.projetsirocco.replay.script.ViewPanelScript
import m.adrien.projetsirocco.replay.uiState.ReplayControlBoardUiState
import m.adrien.projetsirocco.replay.uiState.ReplayFavoriteUiState
import m.adrien.projetsirocco.replay.uiState.ReplayTitleUiState
import m.adrien.projetsirocco.shared.SingleLiveEvent
import m.adrien.projetsirocco.shared.TimedFlag
import kotlin.time.Duration.Companion.milliseconds

class ReplayViewerViewModel(
    savedStateHandle: SavedStateHandle,
    private val historyRepository: ReplayHistoryRepository,
) : ViewModel() {

    private val defaultUrl = savedStateHandle.get<String>("replayId")

    private val autoPlay = AutoPlayController(
        scope = viewModelScope,
        inject = { injectAction(it) },
        onChange = { isOn ->
            replayControlBoardUiState.value =
                replayControlBoardUiState.value.copy(isAutoPlayOn = isOn)
        },
    )

    private var hideOpponentStatsOn = true

    private val nextGameHint =
        TimedFlag(viewModelScope, NEXT_GAME_HINT_MS.milliseconds) { visible ->
            replayControlBoardUiState.value =
                replayControlBoardUiState.value.copy(isNextGameHintVisible = visible)
        }
    private val isFavoriteAddedMessageVisible = MutableStateFlow(false)
    private val favoriteAddedMessage =
        TimedFlag(viewModelScope, FAVORITE_ADDED_MESSAGE_MS.milliseconds) { visible ->
            isFavoriteAddedMessageVisible.value = visible
        }

    private var pageScanJob: Job? = null
    private var isPageScanWanted = false
    private var isScreenHidden = false
    private var isReplayLoaded = false
    private var unknownReadyReads = 0

    // Bumped on every reload: a snapshot answered by the previous page is dropped.
    private var loadGeneration = 0

    // Off once read, chosen by the user (a read in flight would answer with the previous radio)
    // or given up.
    private var isWaitingForHandsMode = true
    private var missedHandsModeReads = 0

    val currentUrl: StateFlow<String?>
        field: MutableStateFlow<String?> = MutableStateFlow(null)
    val injectAction: StateFlow<SingleLiveEvent<String>?>
        field = MutableStateFlow<SingleLiveEvent<String>?>(null)
    val refreshPage: StateFlow<SingleLiveEvent<Unit>?>
        field = MutableStateFlow<SingleLiveEvent<Unit>?>(null)
    val runHideOpponentStatsScript: StateFlow<SingleLiveEvent<Boolean>?>
        field = MutableStateFlow<SingleLiveEvent<Boolean>?>(null)

    // Asks the screen to run PageSnapshotScript and send back the result, with this load
    // generation, as OnPageSnapshot.
    val readPageSnapshot: StateFlow<SingleLiveEvent<Int>?>
        field = MutableStateFlow<SingleLiveEvent<Int>?>(null)

    // Asks the screen to run ViewPanelScript and send back the result as OnViewPanelScanned.
    val scanViewPanel: StateFlow<SingleLiveEvent<Unit>?>
        field = MutableStateFlow<SingleLiveEvent<Unit>?>(null)

    // Asks the screen to run ViewPanelScript.CLOSE.
    val closeViewPanel: StateFlow<SingleLiveEvent<Unit>?>
        field = MutableStateFlow<SingleLiveEvent<Unit>?>(null)

    // Asks the screen to pause the WebView
    val pauseWebView: StateFlow<SingleLiveEvent<clickPauseFirst>?>
        field = MutableStateFlow<SingleLiveEvent<clickPauseFirst>?>(null)
    val resumeWebView: StateFlow<SingleLiveEvent<Unit>?>
        field = MutableStateFlow<SingleLiveEvent<Unit>?>(null)
    val replayControlBoardUiState: StateFlow<ReplayControlBoardUiState>
        field: MutableStateFlow<ReplayControlBoardUiState> = MutableStateFlow(
            ReplayControlBoardUiState(
                isAutoPlayOn = autoPlay.isOn,
                isHideOpponentStatsOn = hideOpponentStatsOn
            )
        )

    // Declared before favoriteUiState: its eager combine already feeds titles to it.
    private val titleExtractor = ReplayTitleExtractor(
        saveTitle = { url, title -> writeHistory { updateTitle(url, title) } },
    )
    val replayTitle: StateFlow<ReplayTitleUiState> = titleExtractor.title

    // Read from the history store, so it stays in sync with the Home and History screens.
    val favoriteUiState: StateFlow<ReplayFavoriteUiState> = combine(
        historyRepository.history,
        currentUrl,
        isFavoriteAddedMessageVisible,
    ) { history, url, isMessageVisible ->
        val replayUrl = url?.takeIf { it.dbReplayId() != null }
        val entry = replayUrl?.let { replayHistoryKey(it) }
            ?.let { key -> history.entries.firstOrNull { it.key == key } }
        entry?.title?.let(titleExtractor::onTitleKnown)
        val isFavorite = entry?.isFavorite == true
        ReplayFavoriteUiState(
            isEnabled = entry != null && (isFavorite || isBelowFavoriteLimit(history.favoriteCount)),
            isFavorite = isFavorite,
            isAddedMessageVisible = isMessageVisible,
        )
    }.stateIn(
        scope = viewModelScope,
        //doesn't wait for an ui to emit values
        started = SharingStarted.Eagerly,
        initialValue = ReplayFavoriteUiState()
    )

    init {
        if (defaultUrl?.hasDBReplayUrl() ?: false) {
            // https:// always: cleartext http is blocked, and loadUrl needs a scheme.
            val url = defaultUrl.normalizedDBReplayUrl()
            currentUrl.value = url
            recordVisit(url)
        }
    }

    fun onUserInput(input: UserInput) {
        when (input) {
            is UserInput.OnReplayAction -> onReplayAction(input.action)
            UserInput.OnRefresh -> onRefresh()
            UserInput.OnScreenHidden -> onScreenHidden()
            UserInput.OnScreenVisible -> onScreenVisible()
            UserInput.OnPageFinishedLoading -> onPageFinishedLoading()
            UserInput.OnWebViewRecreated -> resetLoadState()
            is UserInput.OnPageSnapshot -> onPageSnapshot(input.generation, input.rawResult)
            is UserInput.OnViewPanelScanned -> onViewPanelScanned(input.rawResult)
            UserInput.OnToggleFavorite -> onToggleFavorite()
        }
    }

    private fun onToggleFavorite() {
        val state = favoriteUiState.value
        val url = currentUrl.value ?: return
        if (!state.isEnabled) return
        val isFavorite = !state.isFavorite
        writeHistory { setFavorite(url, isFavorite) }
        if (isFavorite) favoriteAddedMessage.show() else favoriteAddedMessage.hide()
    }

    private fun onScreenHidden() {
        isScreenHidden = true
        autoPlay.set(false)
        pageScanJob?.cancel()
        pageScanJob = null
        pauseWebView.value = SingleLiveEvent(isReplayLoaded)
    }

    private fun onScreenVisible() {
        isScreenHidden = false
        resumeWebView.value = SingleLiveEvent(Unit)
        if (isPageScanWanted) launchPageScan()
    }

    private fun onRefresh() {
        resetLoadState()
        refreshPage.value = SingleLiveEvent(Unit)
    }

    // The page is about to load again: nothing from the previous load may unlock the board.
    private fun resetLoadState() {
        autoPlay.set(false)
        loadGeneration++
        stopPageScan()
        setReplayLoaded(false)
        titleExtractor.reset()
        isWaitingForHandsMode = true
        missedHandsModeReads = 0
    }

    private fun onPageFinishedLoading() {
        // Re-assert the current state on every fresh page load (first load, refresh...) so the
        // WebView's script state always matches what the toggle button shows.
        runHideOpponentStatsScript.value = SingleLiveEvent(hideOpponentStatsOn)
        titleExtractor.start(currentUrl.value)
        unknownReadyReads = 0
        startPageScan()
    }

    private fun startPageScan() {
        isPageScanWanted = true
        launchPageScan()
    }

    // Until the next onPageFinished, the WebView may still answer from the old page.
    private fun stopPageScan() {
        isPageScanWanted = false
        pageScanJob?.cancel()
        pageScanJob = null
    }

    // While hidden, the scan waits for onScreenVisible.
    private fun launchPageScan() {
        pageScanJob?.cancel()
        if (isScreenHidden) return
        pageScanJob = viewModelScope.launch {
            while (true) {
                scanViewPanel.value = SingleLiveEvent(Unit)
                if (isSnapshotNeeded()) readPageSnapshot.value = SingleLiveEvent(loadGeneration)
                delay(PAGE_SCAN_DELAY_MS.milliseconds)
            }
        }
    }

    private fun setViewPanelTitle(title: String?) {
        replayControlBoardUiState.value =
            replayControlBoardUiState.value.copy(openedViewPanelTitle = title)
    }

    private fun onPageSnapshot(generation: Int, rawResult: String?) {
        if (generation != loadGeneration) return
        val snapshot = PageSnapshotScript.parseResult(rawResult)
        // Ready first: a snapshot that unlocks the board also carries the restored hands radio.
        if (!isReplayLoaded) onReadyRead(snapshot.isReady)
        titleExtractor.onRead(snapshot.title)
        onHandsModeRead(snapshot.handsMode)
    }

    private fun isSnapshotNeeded(): Boolean =
        !isReplayLoaded || titleExtractor.isWaiting || isWaitingForHandsMode

    private fun onViewPanelScanned(rawResult: String?) {
        // A late answer from the page being refreshed.
        if (!isPageScanWanted) return
        setViewPanelTitle(ViewPanelScript.parseResult(rawResult))
    }

    private fun onReadyRead(isReady: Boolean?) {
        when (isReady) {
            true -> setReplayLoaded(true)
            false -> Unit
            null -> if (++unknownReadyReads >= UNKNOWN_READY_READS_BEFORE_UNLOCK) setReplayLoaded(
                true
            )
        }
    }

    private fun onHandsModeRead(mode: ReplayAction?) {
        // Before load, the page still shows its HTML default, not the restored choice.
        if (!isReplayLoaded || !isWaitingForHandsMode) return
        if (mode == null) {
            if (++missedHandsModeReads >= MISSED_HANDS_MODE_READS_BEFORE_GIVING_UP) {
                isWaitingForHandsMode = false
            }
            return
        }
        isWaitingForHandsMode = false
        replayControlBoardUiState.value =
            replayControlBoardUiState.value.copy(selectedHandsMode = mode)
    }

    private fun recordVisit(url: String) {
        writeHistory { recordVisit(url) }
    }

    private fun writeHistory(write: suspend ReplayHistoryRepository.() -> Unit) {
        viewModelScope.launch { historyRepository.write() }
    }

    private fun onReplayAction(action: ReplayAction) {
        Diag.show("onReplayAction $action loaded=$isReplayLoaded")
        if (!isReplayLoaded) return
        when (action) {
            ReplayAction.AutoPlay -> autoPlay.toggle()

            ReplayAction.ToggleHideOpponentStats -> {
                hideOpponentStatsOn = !hideOpponentStatsOn
                replayControlBoardUiState.value =
                    replayControlBoardUiState.value.copy(isHideOpponentStatsOn = hideOpponentStatsOn)
                runHideOpponentStatsScript.value = SingleLiveEvent(hideOpponentStatsOn)
            }

            ReplayAction.HideHand, ReplayAction.ShowHand, ReplayAction.ShowBoth -> {
                replayControlBoardUiState.value =
                    replayControlBoardUiState.value.copy(selectedHandsMode = action)
                isWaitingForHandsMode = false
                injectAction(action)
            }

            ReplayAction.ShowNextGameHint -> nextGameHint.show()

            ReplayAction.NextGame -> {
                nextGameHint.hide()
                injectAction(action)
            }

            // Hidden right away; the next scan shows it again if the panel stays open.
            ReplayAction.CloseView -> {
                setViewPanelTitle(null)
                closeViewPanel.value = SingleLiveEvent(Unit)
            }

            else -> injectAction(action)
        }
    }

    private fun setReplayLoaded(loaded: Boolean) {
        isReplayLoaded = loaded
        if (!loaded) {
            nextGameHint.hide()
            favoriteAddedMessage.hide()
            setViewPanelTitle(null)
            replayControlBoardUiState.value =
                replayControlBoardUiState.value.copy(selectedHandsMode = null)
        }
        replayControlBoardUiState.value =
            replayControlBoardUiState.value.copy(areControlsEnabled = loaded)
    }

    private fun injectAction(action: ReplayAction) {
        Diag.show("emit inject ${action.toJsonButtonId()} autoPlay=${autoPlay.isOn}")
        injectAction.value = SingleLiveEvent(action.toJsonButtonId())
    }

    sealed interface UserInput {
        data class OnReplayAction(val action: ReplayAction) : UserInput
        data object OnRefresh : UserInput
        data object OnScreenHidden : UserInput
        data object OnScreenVisible : UserInput
        data object OnPageFinishedLoading : UserInput

        // The WebView's renderer died and a new WebView is reloading the replay.
        data object OnWebViewRecreated : UserInput
        data class OnPageSnapshot(val generation: Int, val rawResult: String?) : UserInput
        data class OnViewPanelScanned(val rawResult: String?) : UserInput
        data object OnToggleFavorite : UserInput
    }

    companion object {
        private const val NEXT_GAME_HINT_MS = 2000
        private const val FAVORITE_ADDED_MESSAGE_MS = 2000
        private const val PAGE_SCAN_DELAY_MS = 500
        private const val UNKNOWN_READY_READS_BEFORE_UNLOCK = 20
        private const val MISSED_HANDS_MODE_READS_BEFORE_GIVING_UP = 20

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ReplayViewerViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    historyRepository = (this[APPLICATION_KEY] as SiroccoApplication)
                        .replayHistoryRepository,
                )
            }
        }
    }
}
