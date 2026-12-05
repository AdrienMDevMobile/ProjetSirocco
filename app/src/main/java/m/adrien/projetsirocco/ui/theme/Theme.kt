package m.adrien.projetsirocco.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Every screen is dark and drawn with the Replay* colors. Material components that still read the
// color scheme (progress indicators, text selection, ripples) get the same values on every device.
private val SiroccoColorScheme = darkColorScheme(
    primary = ReplayAccent,
    onPrimary = Color.White,
    secondary = ReplayAccentText,
    background = ReplayBackground,
    onBackground = ReplayText,
    surface = ReplayPanel,
    onSurface = ReplayText,
    surfaceVariant = ReplaySurface3,
    onSurfaceVariant = ReplayText2,
    outline = ReplayBorder,
    error = UrlSearchError,
)

@Composable
fun ProjetSiroccoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SiroccoColorScheme, typography = Typography, content = content)
}
