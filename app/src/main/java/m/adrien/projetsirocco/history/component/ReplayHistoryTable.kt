package m.adrien.projetsirocco.history.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem
import m.adrien.projetsirocco.history.uiState.ReplayHistoryUiState
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReplayHistoryTable(
    uiState: ReplayHistoryUiState.Loaded,
    onOpen: (ReplayHistoryItemUiItem) -> Unit,
    onToggleFavorite: (id: String) -> Unit,
    onDelete: (id: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val emptyMessage = if (uiState.query.isBlank()) {
        stringResource(R.string.history_empty)
    } else {
        stringResource(R.string.history_no_results, uiState.query.trim())
    }

    LazyColumn(modifier = modifier.replayTableCard()) {
        stickyHeader { ReplayTableHeader() }
        if (uiState.items.isEmpty()) {
            item { ReplayEmptyState(message = emptyMessage) }
        }
        items(uiState.items, key = { it.id }) { item ->
            ReplayRow(
                item = item,
                onOpen = { onOpen(item) },
                onToggleFavorite = { onToggleFavorite(item.id) },
                onDelete = { onDelete(item.id) },
                canAddFavorite = uiState.canAddFavorite,
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Preview(widthDp = 358)
@Composable
fun PreviewReplayHistoryTable() {
    ProjetSiroccoTheme {
        ReplayHistoryTable(
            uiState = ReplayHistoryUiState.Loaded(
                items = listOf(
                    ReplayHistoryItemUiItem(
                        id = "1205463-84631138",
                        name = "Yugi vs Kaiba",
                        url = "https://www.duelingbook.com/replay?id=1205463-84631138",
                        watchedAt = 1_764_064_800_000,
                        isFavorite = true,
                    ),
                    ReplayHistoryItemUiItem(
                        id = "1205463-84554115",
                        name = null,
                        url = "https://www.duelingbook.com/replay?id=1205463-84554115",
                        watchedAt = 1_764_036_000_000,
                        isFavorite = false,
                    ),
                ),
                replayCount = 2,
                query = "",
                canAddFavorite = true,
            ),
            onOpen = {},
            onToggleFavorite = {},
            onDelete = {},
        )
    }
}

@Preview(widthDp = 358)
@Composable
fun PreviewReplayHistoryTableNoResult() {
    ProjetSiroccoTheme {
        ReplayHistoryTable(
            ReplayHistoryUiState.Loaded(
                items = emptyList(),
                replayCount = 7,
                query = "Pegasus",
                canAddFavorite = true,
            ),
            onOpen = {},
            onToggleFavorite = {},
            onDelete = {},
        )
    }
}
