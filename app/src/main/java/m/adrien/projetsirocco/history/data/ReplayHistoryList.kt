package m.adrien.projetsirocco.history.data

// Pure list operations behind ReplayHistoryRepository, kept free of DataStore so they can be
// unit-tested on the JVM. Lists are always ordered most recently viewed first.

const val MAX_REPLAY_HISTORY_ENTRIES = 50
const val MAX_REPLAY_HISTORY_FAVORITES = MAX_REPLAY_HISTORY_ENTRIES - 1

fun List<ReplayHistoryEntry>.withVisit(
    url: String,
    now: Long,
    maxEntries: Int = MAX_REPLAY_HISTORY_ENTRIES,
): List<ReplayHistoryEntry> {
    val normalizedUrl = url.normalizedDBReplayUrl()
    val key = replayHistoryKey(normalizedUrl)
    val previous = firstOrNull { it.key == key }
    val visited = ReplayHistoryEntry(
        url = normalizedUrl,
        replayId = normalizedUrl.dbReplayId(),
        title = previous?.title,
        lastViewedAt = now,
        isFavorite = previous?.isFavorite ?: false,
    )
    val others = filterNot { it.key == key }
    val overflow = others.size + 1 - maxEntries
    if (overflow <= 0) return listOf(visited) + others
    val droppedKeys = others.filterNot { it.isFavorite }.takeLast(overflow).map { it.key }.toSet()
    return listOf(visited) + others.filterNot { it.key in droppedKeys }
}

fun List<ReplayHistoryEntry>.withTitle(url: String, title: String): List<ReplayHistoryEntry> {
    val key = replayHistoryKey(url)
    return map { if (it.key == key) it.copy(title = title) else it }
}

// Single favorites rule, shared by the stored entries and the UI state.
fun isBelowFavoriteLimit(favoriteCount: Int, maxFavorites: Int = MAX_REPLAY_HISTORY_FAVORITES): Boolean =
    favoriteCount < maxFavorites

fun List<ReplayHistoryEntry>.canAddFavorite(maxFavorites: Int = MAX_REPLAY_HISTORY_FAVORITES): Boolean =
    isBelowFavoriteLimit(count { it.isFavorite }, maxFavorites)

fun List<ReplayHistoryEntry>.withFavorite(
    url: String,
    isFavorite: Boolean,
    // Only tests pass a smaller limit.
    maxFavorites: Int = MAX_REPLAY_HISTORY_FAVORITES,
): List<ReplayHistoryEntry> {
    if (isFavorite && !canAddFavorite(maxFavorites)) return this
    val key = replayHistoryKey(url)
    return map { if (it.key == key) it.copy(isFavorite = isFavorite) else it }
}

fun List<ReplayHistoryEntry>.without(url: String): List<ReplayHistoryEntry> {
    val key = replayHistoryKey(url)
    return filterNot { it.key == key }
}
