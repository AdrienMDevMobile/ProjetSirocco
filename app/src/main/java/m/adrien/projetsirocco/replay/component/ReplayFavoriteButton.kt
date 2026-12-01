package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayBackground
import m.adrien.projetsirocco.ui.theme.ReplayFavoriteBackground
import m.adrien.projetsirocco.ui.theme.ReplayFavoriteBorder
import m.adrien.projetsirocco.ui.theme.ReplayFavoriteGold
import m.adrien.projetsirocco.ui.theme.ReplaySurface3
import m.adrien.projetsirocco.ui.theme.ReplayText

@Composable
fun ReplayFavoriteButton(
    isFavorite: Boolean,
    isEnabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    val description = stringResource(
        if (isFavorite) R.string.replay_favorite_remove else R.string.replay_favorite_add
    )

    Box(
        modifier = modifier
            .size(44.dp)
            .alpha(if (isEnabled) 1f else DISABLED_ALPHA)
            .clip(shape)
            .background(if (isFavorite) ReplayFavoriteBackground else ReplaySurface3)
            .border(1.dp, if (isFavorite) ReplayFavoriteBorder else ReplaySurface3, shape)
            .toggleable(
                value = isFavorite,
                enabled = isEnabled,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(
                if (isFavorite) R.drawable.ic_replay_star_filled else R.drawable.ic_replay_star_outline
            ),
            contentDescription = null,
            tint = if (isFavorite) ReplayFavoriteGold else ReplayText,
            modifier = Modifier.size(22.dp),
        )
    }
}

private const val DISABLED_ALPHA = 0.4f

@Preview
@Composable
fun PreviewReplayFavoriteButton() {
    ProjetSiroccoTheme {
        Row(
            modifier = Modifier
                .background(ReplayBackground)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ReplayFavoriteButton(isFavorite = false, isEnabled = true, onToggle = {})
            ReplayFavoriteButton(isFavorite = true, isEnabled = true, onToggle = {})
            ReplayFavoriteButton(isFavorite = false, isEnabled = false, onToggle = {})
        }
    }
}
