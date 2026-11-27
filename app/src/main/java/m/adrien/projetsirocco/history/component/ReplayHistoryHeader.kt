package m.adrien.projetsirocco.history.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.history.data.MAX_REPLAY_HISTORY_FAVORITES
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem
import m.adrien.projetsirocco.history.uiState.ReplayHistoryUiState
import m.adrien.projetsirocco.ui.theme.HistoryScreenBackground
import m.adrien.projetsirocco.ui.theme.HistoryTextPrimary
import m.adrien.projetsirocco.ui.theme.HistoryTextSecondary
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun ReplayHistoryHeader(
    state: ReplayHistoryUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        when (state) {
            ReplayHistoryUiState.Loading -> ReplayHistoryTitleRow(
                replayCount = null,
                isFavoriteLimitReached = false,
                onBack = onBack,
            )

            is ReplayHistoryUiState.Loaded -> {
                ReplayHistoryTitleRow(
                    replayCount = state.replayCount,
                    isFavoriteLimitReached = !state.canAddFavorite,
                    onBack = onBack,
                )
                ReplaySearchField(query = state.query, onQueryChange = onQueryChange)
            }
        }
    }
}

@Composable
private fun ReplayHistoryTitleRow(
    replayCount: Int?,
    isFavoriteLimitReached: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        // Pulls the 44 dp back button left so its icon lines up with the 16 dp margin.
        modifier = modifier.offset(x = (-10).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.history_back_description),
                tint = HistoryTextPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = stringResource(R.string.history_title),
                // Mockup font: Space Grotesk (not bundled, system font used instead).
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.01).em,
                color = HistoryTextPrimary,
                modifier = Modifier.semantics { heading() },
            )
            if (replayCount != null) {
                Text(
                    text = pluralStringResource(R.plurals.history_count, replayCount, replayCount),
                    fontSize = 14.sp,
                    color = HistoryTextSecondary,
                )
                if (isFavoriteLimitReached) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.history_favorite_limit,
                            MAX_REPLAY_HISTORY_FAVORITES,
                            MAX_REPLAY_HISTORY_FAVORITES,
                        ),
                        fontSize = 14.sp,
                        // Not the gold accent: too little contrast for small text.
                        color = HistoryTextSecondary,
                    )
                }
            }
        }
    }
}

private fun previewItem(index: Int, isFavorite: Boolean) = ReplayHistoryItemUiItem(
    id = "$index",
    name = "Replay $index",
    url = "https://www.duelingbook.com/replay?id=$index",
    watchedAt = 1_764_064_800_000,
    isFavorite = isFavorite,
)

@Preview(widthDp = 390)
@Composable
fun PreviewReplayHistoryHeaderLoaded() {
    ProjetSiroccoTheme {
        ReplayHistoryHeader(
            state = ReplayHistoryUiState.Loaded(
                items = List(7) { previewItem(it, it < 2) },
                replayCount = 7,
                canAddFavorite = true,
            ),
            onBack = {},
            onQueryChange = {},
            modifier = Modifier.background(HistoryScreenBackground),
        )
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewReplayHistoryHeaderFavoriteLimit() {
    ProjetSiroccoTheme {
        ReplayHistoryHeader(
            state = ReplayHistoryUiState.Loaded(
                items = List(MAX_REPLAY_HISTORY_FAVORITES) { previewItem(it, isFavorite = true) },
                replayCount = MAX_REPLAY_HISTORY_FAVORITES,
                query = "Kaiba",
                canAddFavorite = false,
            ),
            onBack = {},
            onQueryChange = {},
            modifier = Modifier.background(HistoryScreenBackground),
        )
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewReplayHistoryHeaderLoading() {
    ProjetSiroccoTheme {
        ReplayHistoryHeader(
            state = ReplayHistoryUiState.Loading,
            onBack = {},
            onQueryChange = {},
            modifier = Modifier.background(HistoryScreenBackground),
        )
    }
}
