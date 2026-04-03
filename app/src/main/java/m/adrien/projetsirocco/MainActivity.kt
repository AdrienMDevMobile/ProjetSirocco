package m.adrien.projetsirocco

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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
                    startDestination = "$REPLAY_VIEWER_SCREEN/$REPLAY_ID"
                ) {
                    composable(
                        "$REPLAY_VIEWER_SCREEN/{$REPLAY_ID}",
                        arguments = listOf(navArgument(REPLAY_ID) {
                            type = NavType.StringType; defaultValue = "$initialUrl"
                        }),
                    ) {
                        ReplayViewerScreen()
                    }
                }

            }
        }
    }

    companion object {
        private const val REPLAY_VIEWER_SCREEN = "REPLAY_VIEWER_SCREEN"
        private const val REPLAY_ID = "REPLAY_ID"
    }
}

