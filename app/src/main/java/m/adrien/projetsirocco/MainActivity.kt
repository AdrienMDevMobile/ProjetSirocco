package m.adrien.projetsirocco

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import m.adrien.projetsirocco.history.ReplayHistoryScreen
import m.adrien.projetsirocco.home.HomeScreen
import m.adrien.projetsirocco.navigation.DBUrls.hasDBReplayUrl
import m.adrien.projetsirocco.replay.ReplayViewerScreen
import m.adrien.projetsirocco.navigation.getInitialUrl
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Every screen has a dark background: light system bar icons.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        val initialUrl = getInitialUrl(intent)

        setContent {
            ProjetSiroccoTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = if (initialUrl.hasDBReplayUrl()) ReplayViewer(initialUrl) else Home
                ) {
                    composable<Home> {
                        HomeScreen(
                            onOpenReplay = {
                                navController.navigate(ReplayViewer(it)) { launchSingleTop = true }
                            },
                            onOpenHistory = {
                                navController.navigate(ReplayHistory) { launchSingleTop = true }
                            },
                        )
                    }
                    composable<ReplayViewer> {
                        ReplayViewerScreen(
                            onHome = {
                                // Home becomes the root: Back from it leaves the app.
                                navController.navigate(Home) {
                                    popUpTo(navController.graph.id) { inclusive = true }
                                    launchSingleTop = true
                                }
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
                            onOpenReplay = {
                                // History leaves the stack so Back from the replay doesn't come back to it.
                                navController.navigate(ReplayViewer(it)) {
                                    popUpTo<ReplayHistory> { inclusive = true }
                                }
                            },
                        )
                    }
                }

            }
        }
    }

    companion object {

        @Serializable
        object Home

        // replayId holds the replay URL; ReplayViewerViewModel reads it from SavedStateHandle
        // under this exact name.
        @Serializable
        data class ReplayViewer(val replayId: String)

        @Serializable
        object ReplayHistory
    }
}

