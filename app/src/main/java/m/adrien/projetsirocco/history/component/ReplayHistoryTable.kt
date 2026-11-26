package m.adrien.projetsirocco.history.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItem
import m.adrien.projetsirocco.ui.theme.HistoryCardBorder
import m.adrien.projetsirocco.ui.theme.HistorySurface
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReplayHistoryTable(
    items: List<ReplayHistoryItem>,
    // Current search, used by the empty state message.
    query: String,
    canAddFavorite: Boolean,
    onToggleFavorite: (id: String) -> Unit,
    onDelete: (id: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(16.dp)

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(HistorySurface)
            .border(1.dp, HistoryCardBorder, cardShape),
    ) {
        stickyHeader { ReplayTableHeader() }
        if (items.isEmpty()) {
            item { ReplayEmptyState(query = query) }
        }
        items(items, key = { it.id }) { item ->
            ReplayRow(
                item = item,
                onToggleFavorite = { onToggleFavorite(item.id) },
                onDelete = { onDelete(item.id) },
                canAddFavorite = canAddFavorite,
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
            items = listOf(
                ReplayHistoryItem(
                    id = "1205463-84631138",
                    name = "Yugi vs Kaiba",
                    url = "https://www.duelingbook.com/replay?id=1205463-84631138",
                    watchedAt = 1_764_064_800_000,
                    isFavorite = true,
                ),
                ReplayHistoryItem(
                    id = "1205463-84554115",
                    name = null,
                    url = "https://www.duelingbook.com/replay?id=1205463-84554115",
                    watchedAt = 1_764_036_000_000,
                    isFavorite = false,
                ),
            ),
            query = "",
            canAddFavorite = true,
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
            items = emptyList(),
            query = "Pegasus",
            canAddFavorite = true,
            onToggleFavorite = {},
            onDelete = {},
        )
    }
}
