package m.adrien.projetsirocco.replay

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import m.adrien.projetsirocco.shared.SingleLiveEvent

class ReplayViewerViewModel : ViewModel() {
    private var autoPlay = false
    private var autoPlayJob: Job? = null
    private val coroutineScope = CoroutineScope(Dispatchers.Default)

    val injectAction: StateFlow<SingleLiveEvent<String>?>
        get() = _injectAction
    private val _injectAction = MutableStateFlow<SingleLiveEvent<String>?>(null)

    val replayControlBoardUiState: StateFlow<ReplayControlBoardUiState>
        get() = _replayControlBoardUiState
    private val _replayControlBoardUiState: MutableStateFlow<ReplayControlBoardUiState> =
        MutableStateFlow(ReplayControlBoardUiState(isAutoPlayOn = autoPlay))


    fun onUserInput(input: UserInput) {
        when (input) {
            is UserInput.OnReplayAction -> onReplayAction(input.action)
        }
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
    }
}