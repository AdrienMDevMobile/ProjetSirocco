package m.adrien.projetsirocco.replay.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayMuted

@Composable
fun ReplayLoadingNoteOverlay(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        ReplayLoadingNote()
    }
}

@Composable
fun ReplayLoadingNote(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.replay_loading),
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = ReplayMuted,
        textAlign = TextAlign.Center,
        modifier = modifier
            .padding(16.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Preview
@Composable
fun PreviewReplayLoadingNote() {
    ProjetSiroccoTheme {
        ReplayLoadingNote()
    }
}
