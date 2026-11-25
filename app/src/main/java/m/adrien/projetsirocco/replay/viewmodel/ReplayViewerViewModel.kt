package m.adrien.projetsirocco.replay.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import m.adrien.projetsirocco.navigation.DBUrls.hasDBReplayUrl
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.data.toJsonButtonId
import m.adrien.projetsirocco.replay.uiState.ReplayControlBoardUiState
import m.adrien.projetsirocco.shared.SingleLiveEvent
import kotlin.time.Duration.Companion.milliseconds

class ReplayViewerViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    @OptIn(SavedStateHandleSaveableApi::class)
    private val defaultUrl = savedStateHandle.get<String>("replayId")

    private var autoPlay = false
    private var autoPlayJob: Job? = null
    private val coroutineScope = CoroutineScope(Dispatchers.Default)

    private var hideOpponentStatsOn = true

    val writtenUrl: StateFlow<String>
        get() = _writtenUrl
    private val _writtenUrl = MutableStateFlow("")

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

    val replayControlBoardUiState: StateFlow<ReplayControlBoardUiState>
        get() = _replayControlBoardUiState
    private val _replayControlBoardUiState: MutableStateFlow<ReplayControlBoardUiState> =
        MutableStateFlow(
            ReplayControlBoardUiState(isAutoPlayOn = autoPlay, isHideOpponentStatsOn = hideOpponentStatsOn)
        )

    init {
        if (defaultUrl?.hasDBReplayUrl() ?: false) {
            _writtenUrl.value = defaultUrl
            _currentUrl.value = defaultUrl
        }
    }

    fun onUserInput(input: UserInput) {
        when (input) {
            is UserInput.OnReplayAction -> onReplayAction(input.action)
            is UserInput.OnWriteUrl -> onWriteUrl(input.newUrl)
            UserInput.OnSearch -> onSearch()
            UserInput.OnRefresh -> onRefresh()
            UserInput.OnPageFinishedLoading -> onPageFinishedLoading()
        }
    }

    private fun onSearch() {
        if (_writtenUrl.value.hasDBReplayUrl()) {
            _currentUrl.value = _writtenUrl.value
        }
    }

    private fun onRefresh() {
        _refreshPage.value = SingleLiveEvent(Unit)
    }

    private fun onPageFinishedLoading() {
        // Re-assert the current state on every fresh page load (new search, refresh...) so the
        // WebView's script state always matches what the toggle button shows.
        _runHideOpponentStatsScript.value = SingleLiveEvent(hideOpponentStatsOn)
    }

    private fun onWriteUrl(newUrl: String) {
        _writtenUrl.value = newUrl
    }

    private fun onReplayAction(action: ReplayAction) {
        when (action) {
            ReplayAction.AUTO_PLAY -> {
                autoPlay = !autoPlay
                _replayControlBoardUiState.value =
                    _replayControlBoardUiState.value.copy(isAutoPlayOn = autoPlay)
                if (autoPlay) {
                    startAutoPlayLoop()
                } else {
                    stopAutoPlayLoop()
                }
            }

            ReplayAction.TOGGLE_HIDE_OPPONENT_STATS -> {
                hideOpponentStatsOn = !hideOpponentStatsOn
                _replayControlBoardUiState.value =
                    _replayControlBoardUiState.value.copy(isHideOpponentStatsOn = hideOpponentStatsOn)
                _runHideOpponentStatsScript.value = SingleLiveEvent(hideOpponentStatsOn)
            }

            else -> injectAction(action)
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

    private companion object {
        const val AUTO_PLAY_START_DELAY_MS = 200
        const val AUTO_PLAY_CYCLE_DELAY_MS = 1000
    }

    sealed interface UserInput {
        class OnReplayAction(val action: ReplayAction) : UserInput
        class OnWriteUrl(val newUrl: String) : UserInput
        object OnSearch : UserInput
        object OnRefresh : UserInput
        object OnPageFinishedLoading : UserInput
    }
}