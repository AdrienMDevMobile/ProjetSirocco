package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayAccent
import m.adrien.projetsirocco.ui.theme.ReplayBorder
import m.adrien.projetsirocco.ui.theme.ReplayOnAccent
import m.adrien.projetsirocco.ui.theme.ReplayPanel
import m.adrien.projetsirocco.ui.theme.ReplayText2

// Landscape version of HideOpponentStatsSwitch: switch above its label, the whole area toggles.
@Composable
fun HideStatsRailToggle(
    isOn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.toggleable(value = isOn, role = Role.Switch, onValueChange = { onClick() }),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // Material's Switch is 52 x 32 dp: scaled down to the 40 x 24 dp of the design.
        Box(modifier = Modifier.size(40.dp, 24.dp), contentAlignment = Alignment.Center) {
            Switch(
                checked = isOn,
                onCheckedChange = null,
                modifier = Modifier
                    .requiredSize(52.dp, 32.dp)
                    .scale(0.77f),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ReplayOnAccent,
                    checkedTrackColor = ReplayAccent,
                    checkedBorderColor = ReplayAccent,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = ReplayBorder,
                    uncheckedBorderColor = ReplayBorder,
                ),
            )
        }
        Text(
            text = stringResource(R.string.hide_opponent_stats_text),
            fontSize = 10.sp,
            lineHeight = 12.sp,
            color = ReplayText2,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview
@Composable
fun PreviewHideStatsRailToggle() {
    ProjetSiroccoTheme {
        Row(
            modifier = Modifier
                .background(ReplayPanel)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HideStatsRailToggle(isOn = true, onClick = {})
            HideStatsRailToggle(isOn = false, onClick = {})
        }
    }
}
