package m.adrien.projetsirocco.shared

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration

class TimedFlag(
    private val scope: CoroutineScope,
    private val duration: Duration,
    private val onVisibleChange: (Boolean) -> Unit,
) {
    private var job: Job? = null

    fun show() {
        job?.cancel()
        onVisibleChange(true)
        job = scope.launch {
            delay(duration)
            onVisibleChange(false)
        }
    }

    fun hide() {
        job?.cancel()
        job = null
        onVisibleChange(false)
    }
}
