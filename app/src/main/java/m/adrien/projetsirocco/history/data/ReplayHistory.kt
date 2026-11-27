package m.adrien.projetsirocco.history.data

data class ReplayHistory(
    val entries: List<ReplayHistoryEntry>,
    val entryCount: Int,
    val favoriteCount: Int,
)

fun List<ReplayHistoryEntry>.toReplayHistory(): ReplayHistory = ReplayHistory(
    entries = this,
    entryCount = size,
    favoriteCount = count { it.isFavorite },
)
