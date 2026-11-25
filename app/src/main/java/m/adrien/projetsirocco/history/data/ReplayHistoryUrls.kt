package m.adrien.projetsirocco.history.data

/**
 * ^  :  Anchor: the match has to start at the beginning of the string
 * http  : The literal characters http
 * s question mark   : An optional s (? means "zero or one of the previous character")
 * ://  : The literal :// (no escaping needed, since none of these characters are special in regex)
 */
private val SCHEME_REGEX = Regex("^https?://", RegexOption.IGNORE_CASE)
private val REPLAY_ID_REGEX = Regex("[?&]id=([^&#]+)")

// hasDBReplayUrl() accepts the URL with or without a scheme: store a single canonical form so the
// same replay is never recorded twice.
fun String.normalizedDBReplayUrl(): String = "https://" + this.trim().replace(SCHEME_REGEX, "")

// Value of the `id` query parameter (e.g. "1205463-84631138"), or null if there is none.
fun String.dbReplayId(): String? = REPLAY_ID_REGEX.find(this)?.groupValues?.get(1)

// Deduplication key: the replay id when available, otherwise the normalized URL.
fun replayHistoryKey(url: String): String = url.dbReplayId() ?: url.normalizedDBReplayUrl()
