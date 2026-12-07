package m.adrien.projetsirocco.replay.viewmodel

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import m.adrien.projetsirocco.replay.data.ReplayAction
import kotlin.time.Duration.Companion.milliseconds

class AutoPlayController(
    private val scope: CoroutineScope,
    private val inject: (ReplayAction) -> Unit,
    private val onChange: (Boolean) -> Unit,
) {
    var isOn = false
        private set
    private var job: Job? = null

    fun toggle() = set(!isOn)

    fun set(on: Boolean) {
        if (on == isOn) return
        isOn = on
        onChange(isOn)
        if (isOn) {
            startLoop()
        } else {
            stopLoop()
        }
    }

    private fun startLoop() {
        job = scope.launch {
            // Stop duelingbook's own playback so it doesn't run alongside the loop.
            inject(ReplayAction.Pause)
            // Give time to let the Pause injection be collected before the first NextPlay
            delay(START_DELAY_MS.milliseconds)
            while (isOn) {
                inject(ReplayAction.NextPlay)
                delay(CYCLE_DELAY_MS.milliseconds)
            }
        }
    }

    private fun stopLoop() {
        job?.cancel()
        job = null
    }

    private companion object {
        const val START_DELAY_MS = 200
        const val CYCLE_DELAY_MS = 1000
    }
}
