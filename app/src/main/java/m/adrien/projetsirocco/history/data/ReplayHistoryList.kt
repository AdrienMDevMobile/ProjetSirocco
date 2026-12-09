package m.adrien.projetsirocco.history.data

import m.adrien.projetsirocco.history.domain.ReplayHistoryMaxEntryExt.MAX_REPLAY_HISTORY_ENTRIES
import m.adrien.projetsirocco.history.domain.ReplayHistoryMaxEntryExt.MAX_REPLAY_HISTORY_FAVORITES
import m.adrien.projetsirocco.history.domain.ReplayHistoryMaxEntryExt.canAddFavorite

// Pure list operations behind ReplayHistoryRepository, kept free of DataStore so they can be
// unit-tested on the JVM. Lists are always ordered most recently viewed first.
//called withX because they don't change anything
//withX is the usual name for a function that returns a modified copy:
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
