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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import m.adrien.projetsirocco.SiroccoApplication
import m.adrien.projetsirocco.history.data.ReplayHistoryRepository
import m.adrien.projetsirocco.history.data.dbReplayId
import m.adrien.projetsirocco.history.data.isBelowFavoriteLimit
import m.adrien.projetsirocco.history.data.normalizedDBReplayUrl
import m.adrien.projetsirocco.history.data.replayHistoryKey
import m.adrien.projetsirocco.navigation.DBUrls.hasDBReplayUrl
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.data.toJsonButtonId
import m.adrien.projetsirocco.replay.script.ReplayTitleScript
import m.adrien.projetsirocco.replay.script.ViewPanelScript
import m.adrien.projetsirocco.replay.uiState.ReplayControlBoardUiState
import m.adrien.projetsirocco.replay.uiState.ReplayFavoriteUiState
import m.adrien.projetsirocco.replay.uiState.ReplayTitleUiState
import m.adrien.projetsirocco.replay.uiState.afterExtractionGaveUp
import m.adrien.projetsirocco.shared.SingleLiveEvent
import kotlin.time.Duration.Companion.milliseconds

class ReplayViewerViewModel(
    savedStateHandle: SavedStateHandle,
    private val historyRepository: ReplayHistoryRepository,
) : ViewModel() {

    private val defaultUrl = savedStateHandle.get<String>("replayId")
    private var autoPlay = false
    private var autoPlayJob: Job? = null

    private var hideOpponentStatsOn = true

    private var nextGameHintJob: Job? = null
    private var favoriteAddedMessageJob: Job? = null

    private var titleExtractionJob: Job? = null
    private var titleExtractionUrl: String? = null
    private val isWaitingForExtraction get() = titleExtractionUrl != null
    private var knownTitle: String? = null

    private var viewPanelScanJob: Job? = null
    private var isViewPanelScanWanted = false
    private var isScreenHidden = false
    private var isReplayLoaded = false

    val currentUrl: StateFlow<String?>
        field: MutableStateFlow<String?> = MutableStateFlow(null)
    val injectAction: StateFlow<SingleLiveEvent<String>?>
        field = MutableStateFlow<SingleLiveEvent<String>?>(null)
    val refreshPage: StateFlow<SingleLiveEvent<Unit>?>
        field = MutableStateFlow<SingleLiveEvent<Unit>?>(null)
    val runHideOpponentStatsScript: StateFlow<SingleLiveEvent<Boolean>?>
        field = MutableStateFlow<SingleLiveEvent<Boolean>?>(null)

    // Asks the screen to run ReplayTitleScript and send back the result as OnReplayTitleExtracted.
    val extractReplayTitle: StateFlow<SingleLiveEvent<Unit>?>
        field = MutableStateFlow<SingleLiveEvent<Unit>?>(null)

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
                isAutoPlayOn = autoPlay,
                isHideOpponentStatsOn = hideOpponentStatsOn
            )
        )
    val replayTitle: StateFlow<ReplayTitleUiState>
        field = MutableStateFlow<ReplayTitleUiState>(ReplayTitleUiState.Loading)
    private val isFavoriteAddedMessageVisible = MutableStateFlow(false)

    // Read from the history store, so it stays in sync with the Home and History screens.
    val favoriteUiState: StateFlow<ReplayFavoriteUiState> = combine(
        historyRepository.history,
        currentUrl,
        isFavoriteAddedMessageVisible,
    ) { history, url, isMessageVisible ->
        val replayUrl = url?.takeIf { it.dbReplayId() != null }
        val entry = replayUrl?.let { replayHistoryKey(it) }
            ?.let { key -> history.entries.firstOrNull { it.key == key } }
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
            loadSavedTitle(url)
        }
    }

    private fun loadSavedTitle(url: String) {
        viewModelScope.launch {
            val key = replayHistoryKey(url)
            historyRepository.history.first().entries
                .firstOrNull { it.key == key }?.title
                ?.let { onTitleKnown(it) }
        }
    }

    private fun onTitleKnown(title: String) {
        knownTitle = title
        replayTitle.value = ReplayTitleUiState.Found(title)
        // The page finished loading before the history was read.
        if (isWaitingForExtraction) {
            titleExtractionJob?.cancel()
            titleExtractionJob = null
            titleExtractionUrl = null
            setReplayLoaded(true)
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
            is UserInput.OnReplayTitleExtracted -> onReplayTitleExtracted(input.rawResult)
            is UserInput.OnViewPanelScanned -> setViewPanelTitle(ViewPanelScript.parseResult(input.rawResult))
            UserInput.OnToggleFavorite -> onToggleFavorite()
        }
    }

    private fun onToggleFavorite() {
        val state = favoriteUiState.value
        val url = currentUrl.value ?: return
        if (!state.isEnabled) return
        val isFavorite = !state.isFavorite
        writeHistory { setFavorite(url, isFavorite) }
        if (isFavorite) showFavoriteAddedMessage() else hideFavoriteAddedMessage()
    }

    private fun showFavoriteAddedMessage() {
        favoriteAddedMessageJob?.cancel()
        isFavoriteAddedMessageVisible.value = true
        favoriteAddedMessageJob = viewModelScope.launch {
            delay(FAVORITE_ADDED_MESSAGE_MS.milliseconds)
            isFavoriteAddedMessageVisible.value = false
        }
    }

    private fun hideFavoriteAddedMessage() {
        favoriteAddedMessageJob?.cancel()
        favoriteAddedMessageJob = null
        isFavoriteAddedMessageVisible.value = false
    }

    private fun onScreenHidden() {
        isScreenHidden = true
        setAutoPlay(false)
        viewPanelScanJob?.cancel()
        viewPanelScanJob = null
        titleExtractionJob?.cancel()
        titleExtractionJob = null
        pauseWebView.value = SingleLiveEvent(isReplayLoaded)
    }

    private fun onScreenVisible() {
        isScreenHidden = false
        resumeWebView.value = SingleLiveEvent(Unit)
        if (isViewPanelScanWanted) launchViewPanelScan()
        if (isWaitingForExtraction) startTitleExtraction()
    }

    private fun onRefresh() {
        resetLoadState()
        refreshPage.value = SingleLiveEvent(Unit)
    }

    // The page is about to load again: nothing from the previous load may unlock the board.
    private fun resetLoadState() {
        setAutoPlay(false)
        setReplayLoaded(false)
        titleExtractionJob?.cancel()
        titleExtractionJob = null
        titleExtractionUrl = null
    }

    private fun onPageFinishedLoading() {
        // Re-assert the current state on every fresh page load (first load, refresh...) so the
        // WebView's script state always matches what the toggle button shows.
        runHideOpponentStatsScript.value = SingleLiveEvent(hideOpponentStatsOn)
        startTitleExtraction()
        startViewPanelScan()
    }

    private fun startViewPanelScan() {
        isViewPanelScanWanted = true
        launchViewPanelScan()
    }

    // While hidden, the scan waits for onScreenVisible.
    private fun launchViewPanelScan() {
        viewPanelScanJob?.cancel()
        if (isScreenHidden) return
        viewPanelScanJob = viewModelScope.launch {
            while (true) {
                scanViewPanel.value = SingleLiveEvent(Unit)
                delay(VIEW_PANEL_SCAN_DELAY_MS.milliseconds)
            }
        }
    }

    private fun setViewPanelTitle(title: String?) {
        replayControlBoardUiState.value =
            replayControlBoardUiState.value.copy(openedViewPanelTitle = title)
    }

    private fun recordVisit(url: String) {
        writeHistory { recordVisit(url) }
    }

    private fun writeHistory(write: suspend ReplayHistoryRepository.() -> Unit) {
        viewModelScope.launch { historyRepository.write() }
    }

    // duel.js fills the usernames only after the replay data has loaded, so poll the page a few
    // times until ReplayTitleScript returns something.
    private fun startTitleExtraction() {
        titleExtractionJob?.cancel()
        val url = currentUrl.value ?: return
        // No names to wait for: the board unlocks as soon as the page has loaded.
        if (knownTitle != null) {
            setReplayLoaded(true)
            return
        }
        titleExtractionUrl = url
        // JS timers are paused while hidden: the names would never fill in.
        if (isScreenHidden) return
        titleExtractionJob = viewModelScope.launch {
            repeat(TITLE_EXTRACTION_ATTEMPTS) {
                extractReplayTitle.value = SingleLiveEvent(Unit)
                delay(TITLE_EXTRACTION_RETRY_DELAY_MS.milliseconds)
            }
            // No title found: don't leave the commands locked forever.
            setReplayLoaded(true)
            titleExtractionUrl = null
            replayTitle.value = replayTitle.value.afterExtractionGaveUp(currentUrl.value)
        }
    }

    private fun onReplayTitleExtracted(rawResult: String?) {
        // Drops late answers from a page that was refreshed since.
        val url = titleExtractionUrl ?: return
        val title = ReplayTitleScript.parseResult(rawResult) ?: return
        // The players' names are only filled once duel.js has loaded the replay.
        setReplayLoaded(true)
        knownTitle = title
        replayTitle.value = ReplayTitleUiState.Found(title)
        titleExtractionJob?.cancel()
        titleExtractionJob = null
        titleExtractionUrl = null
        writeHistory { updateTitle(url, title) }
    }

    private fun onReplayAction(action: ReplayAction) {
        if (!isReplayLoaded) return
        when (action) {
            ReplayAction.AutoPlay -> setAutoPlay(!autoPlay)

            ReplayAction.ToggleHideOpponentStats -> {
                hideOpponentStatsOn = !hideOpponentStatsOn
                replayControlBoardUiState.value =
                    replayControlBoardUiState.value.copy(isHideOpponentStatsOn = hideOpponentStatsOn)
                runHideOpponentStatsScript.value = SingleLiveEvent(hideOpponentStatsOn)
            }

            ReplayAction.HideHand, ReplayAction.ShowHand, ReplayAction.ShowBoth -> {
                replayControlBoardUiState.value =
                    replayControlBoardUiState.value.copy(selectedHandsMode = action)
                injectAction(action)
            }

            ReplayAction.ShowNextGameHint -> showNextGameHint()

            ReplayAction.NextGame -> {
                hideNextGameHint()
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
            hideNextGameHint()
            hideFavoriteAddedMessage()
            setViewPanelTitle(null)
        }
        replayControlBoardUiState.value =
            replayControlBoardUiState.value.copy(areControlsEnabled = loaded)
    }

    private fun showNextGameHint() {
        nextGameHintJob?.cancel()
        setNextGameHintVisible(true)
        nextGameHintJob = viewModelScope.launch {
            delay(NEXT_GAME_HINT_MS.milliseconds)
            setNextGameHintVisible(false)
        }
    }

    private fun hideNextGameHint() {
        nextGameHintJob?.cancel()
        nextGameHintJob = null
        setNextGameHintVisible(false)
    }

    private fun setNextGameHintVisible(visible: Boolean) {
        replayControlBoardUiState.value =
            replayControlBoardUiState.value.copy(isNextGameHintVisible = visible)
    }

    private fun setAutoPlay(on: Boolean) {
        if (on == autoPlay) return
        autoPlay = on
        replayControlBoardUiState.value =
            replayControlBoardUiState.value.copy(isAutoPlayOn = autoPlay)
        if (autoPlay) {
            startAutoPlayLoop()
        } else {
            stopAutoPlayLoop()
        }
    }

    private fun startAutoPlayLoop() {
        autoPlayJob = viewModelScope.launch {
            // Stop duelingbook's own playback so it doesn't run alongside the loop.
            injectAction(ReplayAction.Pause)
            // Give time to let the Pause injection be collected before the first NextPlay
            delay(AUTO_PLAY_START_DELAY_MS.milliseconds)
            while (autoPlay) {
                injectAction(ReplayAction.NextPlay)
                delay(AUTO_PLAY_CYCLE_DELAY_MS.milliseconds)
            }
        }
    }

    private fun stopAutoPlayLoop() {
        autoPlayJob?.cancel()
        autoPlayJob = null
    }

    private fun injectAction(action: ReplayAction) {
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
        data class OnReplayTitleExtracted(val rawResult: String?) : UserInput
        data class OnViewPanelScanned(val rawResult: String?) : UserInput
        data object OnToggleFavorite : UserInput
    }

    companion object {
        private const val AUTO_PLAY_START_DELAY_MS = 200
        private const val AUTO_PLAY_CYCLE_DELAY_MS = 1000
        private const val NEXT_GAME_HINT_MS = 2000
        private const val FAVORITE_ADDED_MESSAGE_MS = 2000
        private const val TITLE_EXTRACTION_ATTEMPTS = 10
        private const val TITLE_EXTRACTION_RETRY_DELAY_MS = 1000
        private const val VIEW_PANEL_SCAN_DELAY_MS = 500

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