package m.adrien.projetsirocco.navigation

import android.content.Intent
import m.adrien.projetsirocco.navigation.DBUrls.DB_REPLAY_URL
import m.adrien.projetsirocco.navigation.DBUrls.hasDBReplayUrl

// Replay URL from a duelingbook link (VIEW) or from shared text (SEND); null when there is no valid one.
fun getInitialDBUrl(intent: Intent?): String? = when {
    intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("text/plain") == true ->
        intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()?.let(::extractReplayUrl)

    else -> intent?.data?.toString()
}?.takeIf { it.hasDBReplayUrl() }

private val REPLAY_URL_REGEX = Regex("(https?://)?" + Regex.escape(DB_REPLAY_URL) + "\\S*")

// Share sheets often add words around the link.
fun extractReplayUrl(text: String): String? = REPLAY_URL_REGEX.find(text)?.value
