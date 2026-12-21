package m.adrien.projetsirocco

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import m.adrien.projetsirocco.history.ReplayHistoryScreen
import m.adrien.projetsirocco.home.HomeScreen
import m.adrien.projetsirocco.replay.ReplayViewerScreen
import m.adrien.projetsirocco.replay.component.MVP_REPLAY_URL
import m.adrien.projetsirocco.replay.component.MvpWebView
import m.adrien.projetsirocco.ui.theme.ReplayBackground
import m.adrien.projetsirocco.navigation.getInitialDBUrl
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Every screen has a dark background: light system bar icons.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        val initialUrl = getInitialDBUrl(intent)

        setContent {
            ProjetSiroccoTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    // shortcut: opens the MVP WebView test page first, restore the line below once tested.
                    startDestination = MvpWebViewTest,
                    // startDestination = initialUrl?.let(::ReplayViewer) ?: Home
                ) {
                    composable<MvpWebViewTest> {
                        MvpWebView(
                            url = MVP_REPLAY_URL,
                            onCreated = {},
                            onPageFinished = {},
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ReplayBackground)
                                .windowInsetsPadding(WindowInsets.safeDrawing),
                        )
                    }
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
                                navController.navigate(ReplayViewer(it)) {
                                    launchSingleTop = true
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

        @Serializable
        object MvpWebViewTest
    }
}

