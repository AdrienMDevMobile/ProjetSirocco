package m.adrien.projetsirocco.replay.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayFavoriteBorder
import m.adrien.projetsirocco.ui.theme.ReplayFavoriteGold
import m.adrien.projetsirocco.ui.theme.ReplayText
import m.adrien.projetsirocco.ui.theme.ReplayToastBackground

@Composable
fun FavoriteAddedMessageOverlay(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        FavoriteAddedMessage()
    }
}

@Composable
fun FavoriteAddedMessage(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(ReplayToastBackground)
            .border(1.dp, ReplayFavoriteBorder, CircleShape)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_replay_star_filled),
            contentDescription = null,
            tint = ReplayFavoriteGold,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = stringResource(R.string.replay_favorite_added),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = ReplayText,
        )
    }
}

@Preview
@Composable
fun PreviewFavoriteAddedMessage() {
    ProjetSiroccoTheme {
        FavoriteAddedMessage()
    }
}
