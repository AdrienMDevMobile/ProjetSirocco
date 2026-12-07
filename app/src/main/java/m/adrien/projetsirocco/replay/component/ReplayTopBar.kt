package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.replay.uiState.ReplayFavoriteUiState
import m.adrien.projetsirocco.replay.uiState.ReplayTitleUiState
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayAccent
import m.adrien.projetsirocco.ui.theme.ReplayBackground
import m.adrien.projetsirocco.ui.theme.ReplayMuted
import m.adrien.projetsirocco.ui.theme.ReplayOnAccent
import m.adrien.projetsirocco.ui.theme.ReplaySurface3
import m.adrien.projetsirocco.ui.theme.ReplayText

@Composable
fun ReplayTopBar(
    title: ReplayTitleUiState?,
    favoriteUiState: ReplayFavoriteUiState,
    onHome: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ReplayBackground)
            .drawBehind {
                val y = size.height - 0.5.dp.toPx()
                drawLine(ReplaySurface3, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TopBarButton(
            icon = Icons.Outlined.Home,
            iconSize = 22.dp,
            contentDescription = stringResource(R.string.replay_home_description),
            background = ReplaySurface3,
            tint = ReplayText,
            onClick = onHome,
        )
        if (title != null) {
            val isLoading = title == ReplayTitleUiState.Loading
            Text(
                text = when (title) {
                    ReplayTitleUiState.Loading -> stringResource(R.string.replay_title_loading)
                    is ReplayTitleUiState.Found -> title.title
                    is ReplayTitleUiState.NotFound -> title.replayId
                        ?.let { stringResource(R.string.replay_title_fallback, it) }
                        ?: stringResource(R.string.replay_title_fallback_no_id)
                },
                color = if (isLoading) ReplayMuted else ReplayText,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
                    .semantics { heading() },
            )
            ReplayFavoriteButton(
                isFavorite = favoriteUiState.isFavorite,
                isEnabled = favoriteUiState.isEnabled,
                onToggle = onToggleFavorite,
            )
            TopBarButton(
                icon = Icons.Default.Refresh,
                iconSize = 20.dp,
                contentDescription = stringResource(R.string.refresh_icon_description),
                background = ReplayAccent,
                tint = ReplayOnAccent,
                onClick = onRefresh,
            )
        }
    }
}

@Composable
private fun PreviewReplayTopBarWith(title: ReplayTitleUiState?, favoriteUiState: ReplayFavoriteUiState) {
    ProjetSiroccoTheme {
        ReplayTopBar(
            title = title,
            favoriteUiState = favoriteUiState,
            onHome = {},
            onToggleFavorite = {},
            onRefresh = {},
        )
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewReplayTopBarLoading() {
    PreviewReplayTopBarWith(ReplayTitleUiState.Loading, ReplayFavoriteUiState(isEnabled = true))
}

@Preview(widthDp = 390)
@Composable
fun PreviewReplayTopBarFound() {
    PreviewReplayTopBarWith(
        ReplayTitleUiState.Found("SiroccoPlayer vs DuelMaster_42 — finale du tournoi"),
        ReplayFavoriteUiState(isEnabled = true, isFavorite = true),
    )
}

@Preview(widthDp = 390)
@Composable
fun PreviewReplayTopBarNotFound() {
    PreviewReplayTopBarWith(
        ReplayTitleUiState.NotFound("1205463-84631138"),
        ReplayFavoriteUiState(isEnabled = true),
    )
}

@Preview(widthDp = 390)
@Composable
fun PreviewReplayTopBarNoUrl() {
    PreviewReplayTopBarWith(null, ReplayFavoriteUiState())
}
