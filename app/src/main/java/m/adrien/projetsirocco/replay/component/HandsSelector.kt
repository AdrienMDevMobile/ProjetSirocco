package m.adrien.projetsirocco.replay.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayAccentBorder
import m.adrien.projetsirocco.ui.theme.ReplayAccentSoftBackground
import m.adrien.projetsirocco.ui.theme.ReplayBackground
import m.adrien.projetsirocco.ui.theme.ReplayPanel
import m.adrien.projetsirocco.ui.theme.ReplaySurface3
import m.adrien.projetsirocco.ui.theme.ReplayText2

@Composable
internal fun HandsSelector(
    selected: ReplayAction?,
    onClick: (ReplayAction) -> Unit,
    modifier: Modifier = Modifier,
    isVertical: Boolean = false,
) {
    val containerShape = RoundedCornerShape(if (isVertical) 12.dp else 14.dp)
    val options = listOf(
        Triple(ReplayAction.HideHand, R.string.btn_hide, R.string.btn_hide),
        Triple(ReplayAction.ShowHand, R.string.btn_show, R.string.btn_show),
        Triple(
            ReplayAction.ShowBoth,
            if (isVertical) R.string.btn_both_short else R.string.btn_both_hands,
            R.string.btn_both_hands,
        ),
    )
    val containerModifier = modifier
        .clip(containerShape)
        .background(ReplayBackground)
        .border(1.dp, ReplaySurface3, containerShape)
        .padding(if (isVertical) 3.dp else 4.dp)
        .selectableGroup()

    if (isVertical) {
        Column(
            modifier = containerModifier,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEach { [action, label, description] ->
                HandsOption(
                    label = stringResource(label),
                    description = stringResource(description),
                    isSelected = action == selected,
                    onClick = { onClick(action) },
                    shape = RoundedCornerShape(9.dp),
                    icon = when (action) {
                        ReplayAction.HideHand -> R.drawable.ic_eye_hidden
                        ReplayAction.ShowHand -> R.drawable.ic_eye_shown
                        else -> R.drawable.ic_eye_both_badge
                    },
                    modifier = Modifier.size(44.dp, 36.dp),
                )
            }
        }
    } else {
        Row(
            modifier = containerModifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEach { [action, label, description] ->
                HandsOption(
                    label = stringResource(label),
                    description = stringResource(description),
                    isSelected = action == selected,
                    onClick = { onClick(action) },
                    shape = RoundedCornerShape(10.dp),
                    fontSize = 14.sp,
                    // Height of the previous design's buttons.
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp),
                )
            }
        }
    }
}

@Composable
private fun HandsOption(
    label: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    fontSize: TextUnit = 11.sp,
) {
    val color = if (isSelected) Color.White else ReplayText2
    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (isSelected) {
                    Modifier
                        .background(ReplayAccentSoftBackground)
                        .border(1.dp, ReplayAccentBorder, shape)
                } else {
                    Modifier
                }
            )
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Icon(
                painter = painterResource(icon),
                contentDescription = description,
                tint = color,
                modifier = Modifier.size(28.dp),
            )
        } else {
            Text(
                text = label,
                fontSize = fontSize,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (label != description) {
                    Modifier.semantics { contentDescription = description }
                } else {
                    Modifier
                },
            )
        }
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewHandsSelector() {
    ProjetSiroccoTheme {
        HandsSelector(
            selected = ReplayAction.ShowBoth,
            onClick = {},
            modifier = Modifier
                .background(ReplayPanel)
                .padding(15.dp),
        )
    }
}

@Preview
@Composable
fun PreviewHandsSelectorVertical() {
    ProjetSiroccoTheme {
        Box(
            modifier = Modifier
                .background(ReplayPanel)
                .padding(10.dp),
        ) {
            HandsSelector(
                selected = ReplayAction.HideHand,
                onClick = {},
                isVertical = true,
            )
        }
    }
}
