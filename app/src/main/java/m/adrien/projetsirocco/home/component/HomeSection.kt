package m.adrien.projetsirocco.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.history.component.ReplayTable
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem
import m.adrien.projetsirocco.ui.theme.HistoryScreenBackground
import m.adrien.projetsirocco.ui.theme.HistoryTextPrimary
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.UrlSearchFocus

@Composable
fun HomeSection(
    title: String,
    modifier: Modifier = Modifier,
    onSeeAll: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = HistoryTextPrimary,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            if (onSeeAll != null) {
                Text(
                    text = stringResource(R.string.home_see_all),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = UrlSearchFocus,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClick = onSeeAll)
                        .heightIn(min = 44.dp)
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                )
            }
        }
        content()
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewHomeSectionWithSeeAll() {
    ProjetSiroccoTheme {
        HomeSection(
            title = stringResource(R.string.home_recent),
            onSeeAll = {},
            modifier = Modifier
                .background(HistoryScreenBackground)
                .padding(16.dp),
        ) {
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
                emptyMessage = stringResource(R.string.history_empty),
                canAddFavorite = true,
                onOpen = {},
                onToggleFavorite = {},
                onDelete = {},
            )
        }
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewHomeSectionEmpty() {
    ProjetSiroccoTheme {
        HomeSection(
            title = stringResource(R.string.home_favorites),
            modifier = Modifier
                .background(HistoryScreenBackground)
                .padding(16.dp),
        ) {
            ReplayTable(
                items = emptyList(),
                emptyMessage = stringResource(R.string.home_favorites_empty),
                canAddFavorite = true,
                onOpen = {},
                onToggleFavorite = {},
                onDelete = {},
            )
        }
    }
}