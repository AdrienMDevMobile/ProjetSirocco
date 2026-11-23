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
import m.adrien.projetsirocco.shared.DBUrls.hasDBReplayUrl
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.data.toJsonButtonId
import m.adrien.projetsirocco.replay.uiState.ReplayControlBoardUiState
import m.adrien.projetsirocco.shared.SingleLiveEvent

class ReplayViewerViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    @OptIn(SavedStateHandleSaveableApi::class)
    private val defaultUrl = savedStateHandle.get<String>("replayId")

    private var autoPlay = false
    private var autoPlayJob: Job? = null
    private val coroutineScope = CoroutineScope(Dispatchers.Default)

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

    val replayControlBoardUiState: StateFlow<ReplayControlBoardUiState>
        get() = _replayControlBoardUiState
    private val _replayControlBoardUiState: MutableStateFlow<ReplayControlBoardUiState> =
        MutableStateFlow(ReplayControlBoardUiState(isAutoPlayOn = autoPlay))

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

            else -> injectAction(action)
        }
    }

    private fun startAutoPlayLoop() {
        autoPlayJob = coroutineScope.launch {
            while (autoPlay) {
                injectAction(ReplayAction.NEXT_PLAY)
                delay(1000) // Wait for 1 second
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
        object OnRefresh : UserInput
    }
}