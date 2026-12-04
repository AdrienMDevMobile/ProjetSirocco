package m.adrien.projetsirocco.replay.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplaySurface3
import m.adrien.projetsirocco.ui.theme.ReplayText
import m.adrien.projetsirocco.ui.theme.ReplayToastBackground

@Composable
fun ViewPanelCloseButtonOverlay(
    title: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Keeps the last title while fading out, once title is back to null.
    var shownTitle by remember { mutableStateOf(title.orEmpty()) }
    if (title != null) shownTitle = title

    AnimatedVisibility(
        visible = title != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        ViewPanelCloseButton(title = shownTitle, onClick = onClick)
    }
}

@Composable
fun ViewPanelCloseButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .widthIn(max = 320.dp)
            .shadow(elevation = 8.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(ReplayToastBackground)
            .border(1.dp, ReplaySurface3, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = null,
            tint = ReplayText,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = if (title.isEmpty()) {
                stringResource(R.string.close_view)
            } else {
                stringResource(R.string.close_view_with_title, title)
            },
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = ReplayText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview
@Composable
fun PreviewViewPanelCloseButton() {
    ProjetSiroccoTheme {
        ViewPanelCloseButton(title = "Graveyard", onClick = {})
    }
}

@Preview
@Composable
fun PreviewViewPanelCloseButtonNoTitle() {
    ProjetSiroccoTheme {
        ViewPanelCloseButton(title = "", onClick = {})
    }
}
