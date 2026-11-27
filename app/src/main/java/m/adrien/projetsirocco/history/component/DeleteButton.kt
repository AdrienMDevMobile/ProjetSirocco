package m.adrien.projetsirocco.history.component

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.HistoryControlBackground
import m.adrien.projetsirocco.ui.theme.HistoryControlBorder
import m.adrien.projetsirocco.ui.theme.HistoryDeletePressedBackground
import m.adrien.projetsirocco.ui.theme.HistoryDeletePressedBorder
import m.adrien.projetsirocco.ui.theme.HistoryDeletePressedIcon
import m.adrien.projetsirocco.ui.theme.HistoryTextSecondary
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun DeleteButton(
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .size(ReplayTableColumns.ActionButtonSize)
            .clip(shape)
            .background(if (isPressed) HistoryDeletePressedBackground else HistoryControlBackground)
            .border(1.dp, if (isPressed) HistoryDeletePressedBorder else HistoryControlBorder, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onDelete,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Delete,
            contentDescription = stringResource(R.string.history_delete),
            tint = if (isPressed) HistoryDeletePressedIcon else HistoryTextSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Preview
@Composable
fun PreviewDeleteButton() {
    ProjetSiroccoTheme {
        DeleteButton(onDelete = {})
    }
}
