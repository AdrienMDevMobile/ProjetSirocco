package m.adrien.projetsirocco.history.data

// Pure list operations behind ReplayHistoryRepository, kept free of DataStore so they can be
// unit-tested on the JVM. Lists are always ordered most recently viewed first.

const val MAX_REPLAY_HISTORY_ENTRIES = 50

// Moves (or adds) the replay to the top, keeping a title already extracted on a previous visit,
// and drops the oldest entries beyond [maxEntries].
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
    )
    return (listOf(visited) + filterNot { it.key == key }).take(maxEntries)
}

fun List<ReplayHistoryEntry>.withTitle(url: String, title: String): List<ReplayHistoryEntry> {
    val key = replayHistoryKey(url)
    return map { if (it.key == key) it.copy(title = title) else it }
}

fun List<ReplayHistoryEntry>.without(url: String): List<ReplayHistoryEntry> {
    val key = replayHistoryKey(url)
    return filterNot { it.key == key }
}
