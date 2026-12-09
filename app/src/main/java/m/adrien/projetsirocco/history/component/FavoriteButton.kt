package m.adrien.projetsirocco.history.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.history.domain.ReplayHistoryMaxEntryExt.MAX_REPLAY_HISTORY_FAVORITES
import m.adrien.projetsirocco.ui.theme.HistoryControlBackground
import m.adrien.projetsirocco.ui.theme.HistoryControlBorder
import m.adrien.projetsirocco.ui.theme.HistoryFavoriteAccent
import m.adrien.projetsirocco.ui.theme.HistorySurface
import m.adrien.projetsirocco.ui.theme.HistoryTextPrimary
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(12.dp)
    val description = when {
        isFavorite -> stringResource(R.string.history_favorite_remove)
        enabled -> stringResource(R.string.history_favorite_add)
        else -> pluralStringResource(
            R.plurals.history_favorite_limit,
            MAX_REPLAY_HISTORY_FAVORITES,
            MAX_REPLAY_HISTORY_FAVORITES
        )
    }
    val color = if (isFavorite) HistoryFavoriteAccent else HistoryTextPrimary

    Box(
        modifier = modifier
            .size(ReplayTableColumns.ActionButtonSize)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .clip(shape)
            .background(HistoryControlBackground)
            .border(1.dp, if (isFavorite) HistoryFavoriteAccent else HistoryControlBorder, shape)
            // toggleable exposes the on/off state to TalkBack.
            .toggleable(
                value = isFavorite,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (isFavorite) {
            Icon(Icons.Filled.Star, null, Modifier.size(20.dp), tint = color)
        } else {
            Icon(
                painterResource(R.drawable.ic_star_outline),
                null,
                Modifier.size(20.dp),
                tint = color
            )
        }
    }
}

private const val DISABLED_ALPHA = 0.38f

@Preview
@Composable
fun PreviewFavoriteButton() {
    ProjetSiroccoTheme {
        Row(
            modifier = Modifier.background(HistorySurface),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FavoriteButton(isFavorite = false, onToggle = {})
            FavoriteButton(isFavorite = true, onToggle = {})
            FavoriteButton(isFavorite = false, onToggle = {}, enabled = false)
        }
    }
}
