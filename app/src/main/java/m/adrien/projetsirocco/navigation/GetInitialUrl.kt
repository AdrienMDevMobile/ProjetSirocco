package m.adrien.projetsirocco.navigation

import android.content.Intent

// Extract the initial replay URL from the activity's intent (deep link or shared URL), or a
// fixed replay URL during instrumented tests so UI tests have a stable, known replay to run
// against.
fun getInitialUrl(intent: Intent?): String {
    /*if (loadHardCodedUrl()) {
        return "https://www.duelingbook.com/replay?id=1205463-84669936"
    }*/

    return when {
        intent?.action == Intent.ACTION_SEND && intent.type == "text/plain" ->
            // Handle shared text (URL from share menu)
            intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""

        else ->
            // Handle deep links
            intent?.data?.toString() ?: ""
    }
}

//fun loadHardCodedUrl() = false