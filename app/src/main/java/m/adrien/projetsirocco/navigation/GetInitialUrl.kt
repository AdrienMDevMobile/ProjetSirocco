package m.adrien.projetsirocco.navigation

import android.content.Intent
import m.adrien.projetsirocco.navigation.DBUrls.DB_REPLAY_URL

// Replay URL from a duelingbook link (VIEW) or from shared text (SEND); "" when there is none.
fun getInitialUrl(intent: Intent?): String = when {
    intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("text/plain") == true ->
        extractReplayUrl(intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString().orEmpty())

    else -> intent?.data?.toString().orEmpty()
}

private val REPLAY_URL_REGEX = Regex("(https?://)?" + Regex.escape(DB_REPLAY_URL) + "\\S*")

// Share sheets often add words around the link.
fun extractReplayUrl(text: String): String = REPLAY_URL_REGEX.find(text)?.value ?: text.trim()
