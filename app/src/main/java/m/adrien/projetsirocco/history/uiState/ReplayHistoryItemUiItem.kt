package m.adrien.projetsirocco.history.uiState

// How long a removed row stays in place while it fades to white, before the table updates.
const val ROW_VANISH_DURATION_MS = 300L

data class ReplayHistoryItemUiItem(
    // Stable identity (replay id, or the URL when the replay has none): list key and action target.
    val id: String,
    // "Player1 vs Player2"; null until the title has been read from the replay page.
    val name: String?,
    // Needed to talk to ReplayHistoryRepository, which works on URLs.
    val url: String,
    // Epoch milliseconds (java.time needs API 26, minSdk is 25).
    val watchedAt: Long,
    val isFavorite: Boolean,
    val isVanishing: Boolean = false,
)
