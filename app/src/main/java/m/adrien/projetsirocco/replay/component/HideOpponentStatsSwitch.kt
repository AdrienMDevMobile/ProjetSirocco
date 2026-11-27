package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayPanel

// Switch that (de)activates the hiding of the opponent's face-down defense-position monster
// stats (see shared/HideOpponentFaceDownDefStatsScript.kt).
@Composable
fun HideOpponentStatsSwitch(
    isOn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ReplayControlSwitch(
        label = stringResource(R.string.hide_opponent_stats_text),
        isOn = isOn,
        onClick = onClick,
        modifier = modifier
    )
}

@Preview
@Composable
fun PreviewHideOpponentStatsSwitchOn() {
    ProjetSiroccoTheme {
        HideOpponentStatsSwitch(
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
fun PreviewHideOpponentStatsSwitchOff() {
    ProjetSiroccoTheme {
        HideOpponentStatsSwitch(
            isOn = false,
            onClick = {},
            modifier = Modifier
                .background(ReplayPanel)
                .size(100.dp, 40.dp)
        )
    }
}
