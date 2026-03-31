package m.adrien.projetsirocco

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import m.adrien.projetsirocco.replay.ReplayViewer
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjetSiroccoTheme {
                ReplayViewer("https://www.duelingbook.com/replay?id=94756-80480491")
            }
        }
    }
}