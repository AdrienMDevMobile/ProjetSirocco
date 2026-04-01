package m.adrien.projetsirocco

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
                ReplayViewerScreen(initialUrl)
            }
        }
    }
}