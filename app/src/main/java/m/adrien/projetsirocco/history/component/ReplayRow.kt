package m.adrien.projetsirocco.history.component

import android.text.format.DateFormat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.ConfigurationCompat
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.history.uiState.ROW_VANISH_DURATION_MS
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem
import m.adrien.projetsirocco.ui.theme.HistoryDateText
import m.adrien.projetsirocco.ui.theme.HistoryRowDivider
import m.adrien.projetsirocco.ui.theme.HistorySurface
import m.adrien.projetsirocco.ui.theme.HistoryTextPrimary
import m.adrien.projetsirocco.ui.theme.HistoryTextTertiary
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

@Composable
fun ReplayRow(
    item: ReplayHistoryItemUiItem,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    canAddFavorite: Boolean = true,
) {
    // SimpleDateFormat: java.time needs API 26, minSdk is 25.
    val context = LocalContext.current
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0]
        ?: LocalLocale.current.platformLocale
    val dayFormat = remember(locale) {
        SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "ddMM"), locale)
    }
    val dayWithYearFormat = remember(locale) {
        SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "ddMMyy"), locale)
    }
    // Follows the phone's 12/24-hour setting, which changes without any configuration change.
    val is24Hour = DateFormat.is24HourFormat(context)
    val timeFormat = remember(locale, is24Hour) { DateFormat.getTimeFormat(context) }
    val watchedAt = Date(item.watchedAt)
    val isThisYear = isSameYear(item.watchedAt, System.currentTimeMillis())
    // The ViewModel removes the row once it has faded out.
    val alpha by animateFloatAsState(
        targetValue = if (item.isVanishing) 0f else 1f,
        animationSpec = tween(ROW_VANISH_DURATION_MS.toInt()),
        label = "rowVanish",
    )
    val isActive = !item.isVanishing

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { this.alpha = alpha }
            .then(if (isActive) Modifier else Modifier.clearAndSetSemantics {}),
    ) {
        HorizontalDivider(thickness = 1.dp, color = HistoryRowDivider)
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Only name + date open the replay, so a missed tap on a button doesn't navigate.
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        enabled = isActive,
                        onClickLabel = stringResource(R.string.history_open_replay),
                        onClick = onOpen,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = nameColumn().padding(vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = item.name ?: stringResource(R.string.history_untitled),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HistoryTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = item.id,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = HistoryTextTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Column(
                    modifier = dateColumn().padding(vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = (if (isThisYear) dayFormat else dayWithYearFormat).format(watchedAt),
                        // Smaller with the year, to fit the same column width.
                        fontSize = if (isThisYear) 14.sp else 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = HistoryDateText,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(
                        text = timeFormat.format(watchedAt),
                        fontSize = 12.sp,
                        color = HistoryTextTertiary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
            Row(
                modifier = actionsColumn().padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(
                    ReplayTableColumns.ActionButtonSpacing,
                    Alignment.End,
                ),
            ) {
                FavoriteButton(
                    isFavorite = item.isFavorite,
                    onToggle = { if (isActive) onToggleFavorite() },
                    enabled = item.isFavorite || canAddFavorite,
                )
                DeleteButton(onDelete = { if (isActive) onDelete() })
            }
        }
    }
}

internal fun isSameYear(firstMillis: Long, secondMillis: Long): Boolean {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = firstMillis
    val firstYear = calendar.get(Calendar.YEAR)
    calendar.timeInMillis = secondMillis
    return firstYear == calendar.get(Calendar.YEAR)
}

@Preview(widthDp = 358)
@Composable
fun PreviewReplayRow() {
    ProjetSiroccoTheme {
        ReplayRow(
            item = ReplayHistoryItemUiItem(
                id = "1205463-84631138",
                name = "Yugi vs Kaiba",
                url = "https://www.duelingbook.com/replay?id=1205463-84631138",
                watchedAt = 1_764_064_800_000,
                isFavorite = true,
            ),
            onOpen = {},
            onToggleFavorite = {},
            onDelete = {},
            modifier = Modifier.background(HistorySurface),
        )
    }
}

@Preview(widthDp = 358, fontScale = 1.3f)
@Composable
fun PreviewReplayRowUntitledLargeFont() {
    ProjetSiroccoTheme {
        ReplayRow(
            item = ReplayHistoryItemUiItem(
                id = "1205463-84554115",
                name = null,
                url = "https://www.duelingbook.com/replay?id=1205463-84554115",
                watchedAt = 1_764_064_800_000,
                isFavorite = false,
            ),
            onOpen = {},
            onToggleFavorite = {},
            onDelete = {},
            modifier = Modifier.background(HistorySurface),
        )
    }
}

@Preview(widthDp = 358)
@Composable
fun PreviewReplayRowVanishing() {
    ProjetSiroccoTheme {
        ReplayRow(
            item = ReplayHistoryItemUiItem(
                id = "1205463-84631138",
                name = "Yugi vs Kaiba",
                url = "https://www.duelingbook.com/replay?id=1205463-84631138",
                watchedAt = 1_764_064_800_000,
                isFavorite = true,
                isVanishing = true,
            ),
            onOpen = {},
            onToggleFavorite = {},
            onDelete = {},
            modifier = Modifier.background(HistorySurface),
        )
    }
}
