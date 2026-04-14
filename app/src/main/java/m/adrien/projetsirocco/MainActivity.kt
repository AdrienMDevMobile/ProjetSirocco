package m.adrien.projetsirocco

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import m.adrien.projetsirocco.replay.ReplayViewerScreen
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Extract URL from intent (deep link or shared URL)
        val initialUrl = when {
            intent?.action == Intent.ACTION_SEND && intent.type == "text/plain" ->
                // Handle shared text (URL from share menu)
                intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""

            else ->
                // Handle deep links
                intent?.data?.toString() ?: ""
        }

        setContent {
            ProjetSiroccoTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = ReplayViewer(initialUrl)
                ) {
                    composable<ReplayViewer> {
                        ReplayViewerScreen()
                    }
                }

            }
        }
    }

    companion object {

        // Define a home route that doesn't take any arguments
        @Serializable
        object Home

        // value key used in ReplayViewerViewModel
        @Serializable
        data class ReplayViewer(val replayId: String)
    }
}

