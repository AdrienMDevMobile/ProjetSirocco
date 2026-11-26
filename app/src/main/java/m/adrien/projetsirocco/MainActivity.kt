package m.adrien.projetsirocco

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import m.adrien.projetsirocco.history.ReplayHistoryScreen
import m.adrien.projetsirocco.replay.ReplayViewerScreen
import m.adrien.projetsirocco.navigation.getInitialUrl
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialUrl = getInitialUrl(intent)

        setContent {
            ProjetSiroccoTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = ReplayViewer(initialUrl)
                ) {
                    composable<ReplayViewer> {
                        ReplayViewerScreen(
                            onOpenHistory = {
                                navController.navigate(ReplayHistory) { launchSingleTop = true }
                            },
                        )
                    }
                    composable<ReplayHistory> {
                        ReplayHistoryScreen(
                            onBack = {
                                if (navController.previousBackStackEntry != null) {
                                    navController.popBackStack()
                                }
                            },
                        )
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

        @Serializable
        object ReplayHistory
    }
}

