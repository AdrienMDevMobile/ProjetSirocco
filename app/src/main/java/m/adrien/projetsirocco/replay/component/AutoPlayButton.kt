package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayAccentBorder
import m.adrien.projetsirocco.ui.theme.ReplayAccentText
import m.adrien.projetsirocco.ui.theme.ReplayAutoBackground

@Composable
fun AutoPlayButton(
    isAutoPlayOn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    fontSize: TextUnit = 15.sp,
    isHorizontal: Boolean = false,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val buttonModifier = modifier
        .clip(shape)
        .background(ReplayAutoBackground)
        .border(1.dp, ReplayAccentBorder, shape)
        .clickable(role = Role.Button, onClick = onClick)
    val content = @Composable {
        Text(
            text = stringResource(R.string.auto_play_text),
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
            color = ReplayAccentText,
        )
        Icon(
            painter = painterResource(if (isAutoPlayOn) R.drawable.ic_pause else R.drawable.ic_play),
            contentDescription = stringResource(
                if (isAutoPlayOn) R.string.auto_play_on_description else R.string.auto_play_off_description
            ),
            tint = ReplayAccentText,
            modifier = Modifier.size(14.dp),
        )
    }

    if (isHorizontal) {
        Row(
            modifier = buttonModifier,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) { content() }
    } else {
        Column(
            modifier = buttonModifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) { content() }
    }
}

@Preview
@Composable
fun PreviewAutoPlayButtonOn() {
    ProjetSiroccoTheme {
        AutoPlayButton(
            isAutoPlayOn = true,
            onClick = {},
            modifier = Modifier.size(96.dp, 80.dp),
        )
    }
}

@Preview
@Composable
fun PreviewAutoPlayButtonHorizontal() {
    ProjetSiroccoTheme {
        AutoPlayButton(
            isAutoPlayOn = true,
            onClick = {},
            isHorizontal = true,
            modifier = Modifier.size(180.dp, 52.dp),
        )
    }
}

@Preview
@Composable
fun PreviewAutoPlayButtonOff() {
    ProjetSiroccoTheme {
        AutoPlayButton(
            isAutoPlayOn = false,
            onClick = {},
            modifier = Modifier.size(96.dp, 80.dp),
        )
    }
}
