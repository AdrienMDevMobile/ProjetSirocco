package m.adrien.projetsirocco.history.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem
import m.adrien.projetsirocco.ui.theme.HistoryCardBorder
import m.adrien.projetsirocco.ui.theme.HistorySurface
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

private val ReplayTableCardShape = RoundedCornerShape(16.dp)

internal fun Modifier.replayTableCard(): Modifier = this
    .fillMaxWidth()
    .clip(ReplayTableCardShape)
    .background(HistorySurface)
    .border(1.dp, HistoryCardBorder, ReplayTableCardShape)

// Non-lazy twin of ReplayHistoryTable, for short lists inside a scrolling page.
@Composable
fun ReplayTable(
    items: List<ReplayHistoryItemUiItem>,
    emptyMessage: String,
    canAddFavorite: Boolean,
    onOpen: (ReplayHistoryItemUiItem) -> Unit,
    onToggleFavorite: (id: String) -> Unit,
    onDelete: (id: String) -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes emptyIconRes: Int? = null,
) {
    Column(modifier = modifier.replayTableCard()) {
        ReplayTableHeader()
        if (items.isEmpty()) {
            ReplayEmptyState(message = emptyMessage, iconRes = emptyIconRes)
        }
        items.forEach { item ->
            key(item.id) {
                ReplayRow(
                    item = item,
                    onOpen = { onOpen(item) },
                    onToggleFavorite = { onToggleFavorite(item.id) },
                    onDelete = { onDelete(item.id) },
                    canAddFavorite = canAddFavorite,
                )
            }
        }
    }
}

@Preview(widthDp = 358)
@Composable
fun PreviewReplayTable() {
    ProjetSiroccoTheme {
        ReplayTable(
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
            emptyMessage = "",
            canAddFavorite = true,
            onOpen = {},
            onToggleFavorite = {},
            onDelete = {},
        )
    }
}

@Preview(widthDp = 358)
@Composable
fun PreviewReplayTableEmpty() {
    ProjetSiroccoTheme {
        ReplayTable(
            items = emptyList(),
            emptyMessage = "Aucun favori.",
            canAddFavorite = true,
            onOpen = {},
            onToggleFavorite = {},
            onDelete = {},
        )
    }
}
