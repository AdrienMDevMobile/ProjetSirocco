package m.adrien.projetsirocco.replay.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
 import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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
import m.adrien.projetsirocco.history.data.ReplayTitleScript
import m.adrien.projetsirocco.history.data.dbReplayId
import m.adrien.projetsirocco.history.data.isBelowFavoriteLimit
import m.adrien.projetsirocco.history.data.replayHistoryKey
import m.adrien.projetsirocco.navigation.DBUrls.hasDBReplayUrl
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.data.toJsonButtonId
import m.adrien.projetsirocco.replay.script.ViewPanelScript
import m.adrien.projetsirocco.replay.uiState.ReplayControlBoardUiState
import m.adrien.projetsirocco.replay.uiState.ReplayFavoriteUiState
import m.adrien.projetsirocco.shared.SingleLiveEvent
import kotlin.time.Duration.Companion.milliseconds

class ReplayViewerViewModel(
    savedStateHandle: SavedStateHandle,
    private val historyRepository: ReplayHistoryRepository,
) : ViewModel() {

    @OptIn(SavedStateHandleSaveableApi::class)
    private val defaultUrl = savedStateHandle.get<String>("replayId")

    private var autoPlay = false
    private var autoPlayJob: Job? = null
    private val coroutineScope = CoroutineScope(Dispatchers.Default)

    private var hideOpponentStatsOn = true

    private var nextGameHintJob: Job? = null
    private var favoriteAddedMessageJob: Job? = null

    private var titleExtractionJob: Job? = null
    private var titleExtractionUrl: String? = null

    private var viewPanelScanJob: Job? = null
    private var isViewPanelScanWanted = false
    private var isInBackground = false

    val writtenUrl: StateFlow<String>
        get() = _writtenUrl
    private val _writtenUrl = MutableStateFlow("")

    val isSearchOpen: StateFlow<Boolean>
        get() = _isSearchOpen
    private val _isSearchOpen = MutableStateFlow(false)

    val currentUrl: StateFlow<String?>
        get() = _currentUrl
    private val _currentUrl: MutableStateFlow<String?> = MutableStateFlow(null)

    val injectAction: StateFlow<SingleLiveEvent<String>?>
        get() = _injectAction
    private val _injectAction = MutableStateFlow<SingleLiveEvent<String>?>(null)

    val refreshPage: StateFlow<SingleLiveEvent<Unit>?>
        get() = _refreshPage
    private val _refreshPage = MutableStateFlow<SingleLiveEvent<Unit>?>(null)

    val runHideOpponentStatsScript: StateFlow<SingleLiveEvent<Boolean>?>
        get() = _runHideOpponentStatsScript
    private val _runHideOpponentStatsScript = MutableStateFlow<SingleLiveEvent<Boolean>?>(null)

    // Asks the screen to run ReplayTitleScript and send back the result as OnReplayTitleExtracted.
    val extractReplayTitle: StateFlow<SingleLiveEvent<Unit>?>
        get() = _extractReplayTitle
    private val _extractReplayTitle = MutableStateFlow<SingleLiveEvent<Unit>?>(null)

    // Asks the screen to run ViewPanelScript and send back the result as OnViewPanelScanned.
    val scanViewPanel: StateFlow<SingleLiveEvent<Unit>?>
        get() = _scanViewPanel
    private val _scanViewPanel = MutableStateFlow<SingleLiveEvent<Unit>?>(null)

    // Asks the screen to run ViewPanelScript.CLOSE.
    val closeViewPanel: StateFlow<SingleLiveEvent<Unit>?>
        get() = _closeViewPanel
    private val _closeViewPanel = MutableStateFlow<SingleLiveEvent<Unit>?>(null)

    // Asks the screen to pause the WebView; true: click duelingbook's pause button first.
    val pauseWebView: StateFlow<SingleLiveEvent<Boolean>?>
        get() = _pauseWebView
    private val _pauseWebView = MutableStateFlow<SingleLiveEvent<Boolean>?>(null)

    val resumeWebView: StateFlow<SingleLiveEvent<Unit>?>
        get() = _resumeWebView
    private val _resumeWebView = MutableStateFlow<SingleLiveEvent<Unit>?>(null)

    val replayControlBoardUiState: StateFlow<ReplayControlBoardUiState>
        get() = _replayControlBoardUiState
    private val _replayControlBoardUiState: MutableStateFlow<ReplayControlBoardUiState> =
        MutableStateFlow(
            ReplayControlBoardUiState(isAutoPlayOn = autoPlay, isHideOpponentStatsOn = hideOpponentStatsOn)
        )

    private val isFavoriteAddedMessageVisible = MutableStateFlow(false)

    // Read from the history store, so it stays in sync with the Home and History screens.
    val favoriteUiState: StateFlow<ReplayFavoriteUiState> = combine(
        historyRepository.history,
        _currentUrl,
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
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ReplayFavoriteUiState())

    init {
        if (defaultUrl?.hasDBReplayUrl() ?: false) {
            _writtenUrl.value = defaultUrl
            _currentUrl.value = defaultUrl
            recordVisit(defaultUrl)
        }
    }

    fun onUserInput(input: UserInput) {
        when (input) {
            is UserInput.OnReplayAction -> onReplayAction(input.action)
            is UserInput.OnWriteUrl -> onWriteUrl(input.newUrl)
            UserInput.OnSearch -> onSearch()
            UserInput.OnOpenSearch -> onOpenSearch()
            UserInput.OnCloseSearch -> onCloseSearch()
            UserInput.OnRefresh -> onRefresh()
            UserInput.OnAppInBackground -> onAppInBackground()
            UserInput.OnAppInForeground -> onAppInForeground()
            UserInput.OnPageFinishedLoading -> onPageFinishedLoading()
            is UserInput.OnReplayTitleExtracted -> onReplayTitleExtracted(input.rawResult)
            is UserInput.OnViewPanelScanned -> setViewPanelTitle(ViewPanelScript.parseResult(input.rawResult))
            UserInput.OnToggleFavorite -> onToggleFavorite()
        }
    }

    private fun onToggleFavorite() {
        val state = favoriteUiState.value
        val url = _currentUrl.value ?: return
        if (!state.isEnabled) return
        val isFavorite = !state.isFavorite
        viewModelScope.launch { historyRepository.setFavorite(url, isFavorite) }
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

    private fun onOpenSearch() {
        _writtenUrl.value = _currentUrl.value.orEmpty()
        _isSearchOpen.value = true
    }

    // Cancelling leaves the loaded url untouched.
    private fun onCloseSearch() {
        _writtenUrl.value = _currentUrl.value.orEmpty()
        _isSearchOpen.value = false
    }

    private fun onSearch() {
        _isSearchOpen.value = false
        val url = _writtenUrl.value
        if (url.hasDBReplayUrl()) {
            // Validating the already loaded replay again isn't a new visit.
            if (url != _currentUrl.value) {
                setAutoPlay(false)
                setReplayLoaded(false)
                recordVisit(url)
            }
            _currentUrl.value = url
        }
    }

    private fun onAppInBackground() {
        isInBackground = true
        setAutoPlay(false)
        viewPanelScanJob?.cancel()
        viewPanelScanJob = null
        _pauseWebView.value = SingleLiveEvent(_replayControlBoardUiState.value.isReplayLoaded)
    }

    private fun onAppInForeground() {
        isInBackground = false
        _resumeWebView.value = SingleLiveEvent(Unit)
        if (isViewPanelScanWanted) launchViewPanelScan()
    }

    private fun onRefresh() {
        setAutoPlay(false)
        setReplayLoaded(false)
        _refreshPage.value = SingleLiveEvent(Unit)
    }

    private fun onPageFinishedLoading() {
        // Re-assert the current state on every fresh page load (new search, refresh...) so the
        // WebView's script state always matches what the toggle button shows.
        _runHideOpponentStatsScript.value = SingleLiveEvent(hideOpponentStatsOn)
        startTitleExtraction()
        startViewPanelScan()
    }

    private fun startViewPanelScan() {
        isViewPanelScanWanted = true
        launchViewPanelScan()
    }

    // In background, the scan waits for onAppInForeground.
    private fun launchViewPanelScan() {
        viewPanelScanJob?.cancel()
        if (isInBackground) return
        viewPanelScanJob = viewModelScope.launch {
            while (true) {
                _scanViewPanel.value = SingleLiveEvent(Unit)
                delay(VIEW_PANEL_SCAN_DELAY_MS.milliseconds)
            }
        }
    }

    private fun setViewPanelTitle(title: String?) {
        _replayControlBoardUiState.value =
            _replayControlBoardUiState.value.copy(viewPanelTitle = title)
    }

    private fun recordVisit(url: String) {
        viewModelScope.launch { historyRepository.recordVisit(url) }
    }

    // duel.js fills the usernames only after the replay data has loaded, so poll the page a few
    // times until ReplayTitleScript returns something.
    private fun startTitleExtraction() {
        titleExtractionJob?.cancel()
        val url = _currentUrl.value ?: return
        titleExtractionUrl = url
        titleExtractionJob = viewModelScope.launch {
            repeat(TITLE_EXTRACTION_ATTEMPTS) {
                _extractReplayTitle.value = SingleLiveEvent(Unit)
                delay(TITLE_EXTRACTION_RETRY_DELAY_MS.milliseconds)
            }
            // No title found: don't leave the commands locked forever.
            setReplayLoaded(true)
        }
    }

    private fun onReplayTitleExtracted(rawResult: String?) {
        val title = ReplayTitleScript.parseResult(rawResult) ?: return
        // The players' names are only filled once duel.js has loaded the replay.
        setReplayLoaded(true)
        val url = titleExtractionUrl ?: return
        titleExtractionJob?.cancel()
        titleExtractionJob = null
        titleExtractionUrl = null
        viewModelScope.launch { historyRepository.updateTitle(url, title) }
    }

    private fun onWriteUrl(newUrl: String) {
        _writtenUrl.value = newUrl
    }

    private fun onReplayAction(action: ReplayAction) {
        if (!_replayControlBoardUiState.value.isReplayLoaded) return
        when (action) {
            ReplayAction.AUTO_PLAY -> setAutoPlay(!autoPlay)

            ReplayAction.TOGGLE_HIDE_OPPONENT_STATS -> {
                hideOpponentStatsOn = !hideOpponentStatsOn
                _replayControlBoardUiState.value =
                    _replayControlBoardUiState.value.copy(isHideOpponentStatsOn = hideOpponentStatsOn)
                _runHideOpponentStatsScript.value = SingleLiveEvent(hideOpponentStatsOn)
            }

            ReplayAction.HIDE_HAND, ReplayAction.SHOW_HAND, ReplayAction.SHOW_BOTH -> {
                _replayControlBoardUiState.value =
                    _replayControlBoardUiState.value.copy(handsMode = action)
                injectAction(action)
            }

            ReplayAction.SHOW_NEXT_GAME_HINT -> showNextGameHint()

            // Hidden right away; the next scan shows it again if the panel stays open.
            ReplayAction.CLOSE_VIEW -> {
                setViewPanelTitle(null)
                _closeViewPanel.value = SingleLiveEvent(Unit)
            }

            ReplayAction.NEXT_GAME -> {
                hideNextGameHint()
                injectAction(action)
            }

            else -> injectAction(action)
        }
    }

    private fun setReplayLoaded(loaded: Boolean) {
        if (!loaded) {
            hideNextGameHint()
            hideFavoriteAddedMessage()
            setViewPanelTitle(null)
        }
        _replayControlBoardUiState.value =
            _replayControlBoardUiState.value.copy(isReplayLoaded = loaded)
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
        _replayControlBoardUiState.value =
            _replayControlBoardUiState.value.copy(isNextGameHintVisible = visible)
    }

    // Turned off on every page load: Next clicks sent while duel.js is still loading the replay
    // leave its Next button stuck.
    private fun setAutoPlay(on: Boolean) {
        if (on == autoPlay) return
        autoPlay = on
        _replayControlBoardUiState.value =
            _replayControlBoardUiState.value.copy(isAutoPlayOn = autoPlay)
        if (autoPlay) {
            startAutoPlayLoop()
        } else {
            stopAutoPlayLoop()
        }
    }

    private fun startAutoPlayLoop() {
        autoPlayJob = coroutineScope.launch {
            // Stop duelingbook's own playback so it doesn't run alongside the loop.
            injectAction(ReplayAction.PAUSE)
            // Let the PAUSE injection be collected before the first NEXT_PLAY:
            // _injectAction is a StateFlow and would otherwise conflate the two.
            delay(AUTO_PLAY_START_DELAY_MS.milliseconds)
            while (autoPlay) {
                injectAction(ReplayAction.NEXT_PLAY)
                delay(AUTO_PLAY_CYCLE_DELAY_MS.milliseconds)
            }
        }
    }

    private fun stopAutoPlayLoop() {
        autoPlayJob?.cancel()
        autoPlayJob = null
    }

    private fun injectAction(action: ReplayAction) {
        _injectAction.value = SingleLiveEvent(action.toJsonButtonId())
    }

    sealed interface UserInput {
        class OnReplayAction(val action: ReplayAction) : UserInput
        class OnWriteUrl(val newUrl: String) : UserInput
        object OnSearch : UserInput
        object OnOpenSearch : UserInput
        object OnCloseSearch : UserInput
        object OnRefresh : UserInput
        object OnAppInBackground : UserInput
        object OnAppInForeground : UserInput
        object OnPageFinishedLoading : UserInput
        // Raw evaluateJavascript result of ReplayTitleScript.GET (JSON-encoded string).
        class OnReplayTitleExtracted(val rawResult: String?) : UserInput
        // Raw evaluateJavascript result of ViewPanelScript.GET.
        class OnViewPanelScanned(val rawResult: String?) : UserInput
        object OnToggleFavorite : UserInput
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