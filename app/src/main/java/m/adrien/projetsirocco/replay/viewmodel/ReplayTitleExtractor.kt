package m.adrien.projetsirocco.replay.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import m.adrien.projetsirocco.history.data.dbReplayId
import m.adrien.projetsirocco.replay.uiState.ReplayTitleUiState

// Fed one page read at a time by the ViewModel's page scan.
class ReplayTitleExtractor(
    private val saveTitle: (url: String, title: String) -> Unit,
) {
    val title: StateFlow<ReplayTitleUiState>
        field = MutableStateFlow<ReplayTitleUiState>(ReplayTitleUiState.Loading)

    private var waitingUrl: String? = null
    private var knownTitle: String? = null
    private var missedReads = 0

    val isWaiting: Boolean get() = waitingUrl != null

    fun onTitleKnown(title: String) {
        if (title == knownTitle) return
        knownTitle = title
        this.title.value = ReplayTitleUiState.Found(title)
        // The page finished loading before the history was read.
        reset()
    }

    fun start(url: String?) {
        waitingUrl = url?.takeIf { knownTitle == null }
        missedReads = 0
    }

    fun onRead(title: String?) {
        val url = waitingUrl ?: return
        if (title == null) {
            if (++missedReads >= MAX_MISSED_READS) {
                reset()
                this.title.value = ReplayTitleUiState.NotFound(url.dbReplayId())
            }
            return
        }
        knownTitle = title
        this.title.value = ReplayTitleUiState.Found(title)
        reset()
        saveTitle(url, title)
    }

    fun reset() {
        waitingUrl = null
    }

    private companion object {
        const val MAX_MISSED_READS = 20
    }
}
