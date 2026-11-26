package m.adrien.projetsirocco.history.data

data class ReplayHistory(
    val entries: List<ReplayHistoryEntry>,
    val favoriteCount: Int,
)
