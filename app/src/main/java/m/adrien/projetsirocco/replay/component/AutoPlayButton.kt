package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun AutoPlayButton(
    isAutoPlayOn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(stringResource(R.string.auto_play_text), fontSize = 20.sp)
            Icon(
                painter = painterResource(
                    if (isAutoPlayOn) {
                        R.drawable.ic_pause
                    } else {
                        R.drawable.ic_play
                    }
                ),
                contentDescription = stringResource(
                    if (isAutoPlayOn) {
                        R.string.auto_play_on_description
                    } else {
                        R.string.auto_play_off_description
                    }
                )
            )
        }
    }
}

@Preview
@Composable
fun PreviewAutoPlayButtonOn() {
    ProjetSiroccoTheme {
        AutoPlayButton(
            true,
            {},
            modifier = Modifier.size(100.dp, 80.dp)
        )
    }
}

@Preview
@Composable
fun PreviewAutoPlayButtonOff() {
    ProjetSiroccoTheme {
        AutoPlayButton(
            false,
            {},
            modifier = Modifier.size(100.dp, 80.dp)
        )
    }
}