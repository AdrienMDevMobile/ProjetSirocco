package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayAccent
import m.adrien.projetsirocco.ui.theme.ReplayBorder
import m.adrien.projetsirocco.ui.theme.ReplayPanel
import m.adrien.projetsirocco.ui.theme.ReplaySurface3
import m.adrien.projetsirocco.ui.theme.ReplayText2

@Composable
fun ReplayControlSwitch(
    label: String,
    isOn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            label,
            fontSize = 12.sp,
            maxLines = 2,
            lineHeight = 15.sp,
            color = ReplayText2,
            modifier = Modifier.weight(1f, fill = false)
        )
        Switch(
            checked = isOn,
            onCheckedChange = { onClick() },
            modifier = Modifier.scale(0.7f),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ReplayAccent,
                checkedBorderColor = ReplayAccent,
                uncheckedThumbColor = ReplayText2,
                uncheckedTrackColor = ReplaySurface3,
                uncheckedBorderColor = ReplayBorder,
            ),
        )
    }
}

@Preview
@Composable
fun PreviewReplayControlSwitchOn() {
    ProjetSiroccoTheme {
        ReplayControlSwitch(
            label = stringResource(R.string.hide_opponent_stats_text),
            isOn = true,
            onClick = {},
            modifier = Modifier
                .background(ReplayPanel)
                .size(100.dp, 40.dp)
        )
    }
}

@Preview
@Composable
fun PreviewReplayControlSwitchOff() {
    ProjetSiroccoTheme {
        ReplayControlSwitch(
            label = stringResource(R.string.hide_opponent_stats_text),
            isOn = false,
            onClick = {},
            modifier = Modifier
                .background(ReplayPanel)
                .size(100.dp, 40.dp)
        )
    }
}

@Preview
@Composable
fun PreviewReplayControlSwitchLongLabel() {
    ProjetSiroccoTheme {
        ReplayControlSwitch(
            label = stringResource(R.string.hide_opponent_stats_on_description),
            isOn = true,
            onClick = {},
            modifier = Modifier
                .background(ReplayPanel)
                .size(100.dp, 40.dp)
        )
    }
}

@Preview
@Composable
fun PreviewReplayControlSwitchStacked() {
    ProjetSiroccoTheme {
        Column(
            modifier = Modifier
                .background(ReplayPanel)
                .size(100.dp, 80.dp)
        ) {
            ReplayControlSwitch(
                label = stringResource(R.string.hide_opponent_stats_text),
                isOn = true,
                onClick = {},
                modifier = Modifier.weight(1f)
            )
            ReplayControlSwitch(
                label = stringResource(R.string.auto_play_text),
                isOn = false,
                onClick = {},
                modifier = Modifier.weight(1f)
            )
        }
    }
}
