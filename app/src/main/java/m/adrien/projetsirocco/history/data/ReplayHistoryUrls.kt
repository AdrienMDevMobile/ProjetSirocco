package m.adrien.projetsirocco.history.data

//^ = Start of string (or line with multiline flag). ? = s is optional
private val SCHEME_REGEX = Regex("^https?://", RegexOption.IGNORE_CASE)
//[?&] = ? ou &. ([^&#]+) : la partie à capturer, celle récupérée par dbReplayId.
// [^&#] : Negated set — matches anything not in the set
// + = 1 or more (cannot be empty)
private val REPLAY_ID_REGEX = Regex("[?&]id=([^&#]+)")

// hasDBReplayUrl() accepts the URL with or without a scheme: store a single canonical form so the
// same replay is never recorded twice.
fun String.normalizedDBReplayUrl(): String = "https://" + this.trim().replace(SCHEME_REGEX, "")

fun String.dbReplayId(): String? = REPLAY_ID_REGEX.find(this)?.groupValues?.get(1)

fun replayHistoryKey(url: String): String = url.dbReplayId() ?: url.normalizedDBReplayUrl()
