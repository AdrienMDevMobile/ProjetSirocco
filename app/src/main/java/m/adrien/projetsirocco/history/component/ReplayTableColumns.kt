package m.adrien.projetsirocco.history.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Horizontal geometry of the history table, shared by ReplayTableHeader and ReplayRow so each
// title sits exactly above its column. Only vertical padding differs between the two.
internal object ReplayTableColumns {
    // Name · ID column: takes the remaining width.
    val NameStartPadding: Dp = 16.dp
    val NameEndPadding: Dp = 12.dp

    // Date column.
    val DateWidth: Dp = 66.dp
    val DateHorizontalPadding: Dp = 6.dp

    // Actions column: favorite + delete buttons, right-aligned.
    val ActionButtonSize: Dp = 44.dp
    val ActionButtonSpacing: Dp = 6.dp
    val ActionsEndPadding: Dp = 12.dp
    // Derived rather than the mockup's 100 dp, which can't fit two 44 dp buttons.
    val ActionsWidth: Dp = ActionButtonSize * 2 + ActionButtonSpacing + ActionsEndPadding
}

// Each cell starts from one of these, then adds its own vertical padding.
// RowScope receiver instead of Modifier: weight() only exists in RowScope.
@Suppress("ModifierFactoryExtensionFunction")
internal fun RowScope.nameColumn(): Modifier = Modifier
    .weight(1f)
    .padding(start = ReplayTableColumns.NameStartPadding, end = ReplayTableColumns.NameEndPadding)

@Suppress("UnusedReceiverParameter", "ModifierFactoryExtensionFunction") // RowScope: keeps the three cells used the same way.
internal fun RowScope.dateColumn(): Modifier = Modifier
    .width(ReplayTableColumns.DateWidth)
    .padding(horizontal = ReplayTableColumns.DateHorizontalPadding)

@Suppress("UnusedReceiverParameter", "ModifierFactoryExtensionFunction")
internal fun RowScope.actionsColumn(): Modifier = Modifier
    .width(ReplayTableColumns.ActionsWidth)
    .padding(end = ReplayTableColumns.ActionsEndPadding)
