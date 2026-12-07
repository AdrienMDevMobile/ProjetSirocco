package m.adrien.projetsirocco.replay.viewmodel

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import m.adrien.projetsirocco.replay.script.ReplayTitleScript
import m.adrien.projetsirocco.replay.uiState.ReplayTitleUiState
import m.adrien.projetsirocco.replay.uiState.afterExtractionGaveUp
import kotlin.time.Duration.Companion.milliseconds

class ReplayTitleExtractor(
    private val scope: CoroutineScope,
    private val isScreenHidden: () -> Boolean,
    private val requestExtraction: () -> Unit,
    private val onLoaded: () -> Unit,
    private val saveTitle: (url: String, title: String) -> Unit,
) {
    val title: StateFlow<ReplayTitleUiState>
        field = MutableStateFlow<ReplayTitleUiState>(ReplayTitleUiState.Loading)

    private var job: Job? = null
    private var waitingUrl: String? = null
    private var knownTitle: String? = null

    fun onTitleKnown(title: String) {
        if (title == knownTitle) return
        knownTitle = title
        this.title.value = ReplayTitleUiState.Found(title)
        // The page finished loading before the history was read.
        if (waitingUrl != null) {
            reset()
            onLoaded()
        }
    }

    fun start(url: String?) {
        job?.cancel()
        url ?: return

        if (knownTitle != null) {
            onLoaded()
            return
        }
        waitingUrl = url
        // JS timers are paused while hidden: the names would never fill in.
        if (isScreenHidden()) return
        job = scope.launch {
            repeat(ATTEMPTS) {
                requestExtraction()
                delay(RETRY_DELAY_MS.milliseconds)
            }
            // No title found
            onLoaded()
            waitingUrl = null
            title.value = title.value.afterExtractionGaveUp(url)
        }
    }

    fun onExtracted(rawResult: String?) {
        // Drops late answers from a page that was refreshed since.
        val url = waitingUrl ?: return
        val title = ReplayTitleScript.parseResult(rawResult) ?: return
        // The players' names are only filled once duel.js has loaded the replay.
        onLoaded()
        knownTitle = title
        this.title.value = ReplayTitleUiState.Found(title)
        reset()
        saveTitle(url, title)
    }

    fun pause() {
        job?.cancel()
        job = null
    }

    fun resumeIfWaiting() {
        waitingUrl?.let(::start)
    }

    fun reset() {
        pause()
        waitingUrl = null
    }

    private companion object {
        const val ATTEMPTS = 10
        const val RETRY_DELAY_MS = 1000
    }
}
