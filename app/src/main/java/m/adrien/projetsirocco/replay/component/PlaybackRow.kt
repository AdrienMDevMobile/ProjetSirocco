package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayAccent
import m.adrien.projetsirocco.ui.theme.ReplayBorder
import m.adrien.projetsirocco.ui.theme.ReplayOnAccent
import m.adrien.projetsirocco.ui.theme.ReplayPanel
import m.adrien.projetsirocco.ui.theme.ReplaySurface2
import m.adrien.projetsirocco.ui.theme.ReplayText

@Composable
internal fun PlaybackRow(
    onClick: (ReplayAction) -> Unit,
    modifier: Modifier = Modifier,
    spacing: Dp = 10.dp,
    buttonHeight: Dp = 52.dp,
    iconSize: Dp = 22.dp,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
        PlaybackActions.forEach { [action, iconRes, description] ->
            PlaybackButton(
                iconRes = iconRes,
                description = stringResource(description),
                onClick = { onClick(action) },
                iconSize = iconSize,
                modifier = Modifier
                    .weight(1f)
                    .height(buttonHeight),
            )
        }
    }
}


@Composable
internal fun PlaybackButtons(
    onClick: (ReplayAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    PlaybackActions.forEach { [action, iconRes, description] ->
        PlaybackButton(
            iconRes = iconRes,
            description = stringResource(description),
            onClick = { onClick(action) },
            iconSize = 18.dp,
            cornerRadius = 16.dp,
            modifier = modifier,
        )
    }
}

private val PlaybackActions = listOf(
    Triple(ReplayAction.Play, R.drawable.ic_play, R.string.play_description),
    Triple(ReplayAction.Pause, R.drawable.ic_pause, R.string.pause_description),
    Triple(ReplayAction.FastForward, R.drawable.ic_fast_forward, R.string.fast_forward_description),
)

@Composable
private fun PlaybackButton(
    iconRes: Int,
    description: String,
    onClick: () -> Unit,
    iconSize: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
) {
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .clip(shape)
            .background(ReplaySurface2)
            .border(1.dp, ReplayBorder, shape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = description,
            tint = ReplayText,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
internal fun NextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = modifier
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = ReplayAccent,
                spotColor = ReplayAccent,
            )
            .clip(shape)
            .background(ReplayAccent)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.btn_next),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = ReplayOnAccent,
        )
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = ReplayOnAccent,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewPlaybackRow() {
    ProjetSiroccoTheme {
        PlaybackRow(
            onClick = {},
            modifier = Modifier
                .background(ReplayPanel)
                .padding(15.dp),
        )
    }
}

@Preview(widthDp = 200)
@Composable
fun PreviewPlaybackButtons() {
    ProjetSiroccoTheme {
        Column(
            modifier = Modifier
                .background(ReplayPanel)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            PlaybackButtons(
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
            )
        }
    }
}
