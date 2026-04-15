package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.uiState.ReplayControlBoardUiState
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun ReplayControlBoard(
    uiState: ReplayControlBoardUiState,
    onClick: (ReplayAction) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF0F0F0))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ShowCardRow(onClick)

        PlaybackRows(onClick, uiState.isAutoPlayOn)
    }
}

@Composable
private fun ShowCardRow(
    onClick: (ReplayAction) -> Unit,
) {
    Row(
        modifier = Modifier.padding(5.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = { onClick(ReplayAction.HIDE_HAND) },
            modifier = Modifier
                .padding(5.dp)
                .weight(1f)
                .height(60.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
        ) {
            Text(stringResource(R.string.btn_hide), fontSize = 12.sp)
        }

        Button(
            onClick = { onClick(ReplayAction.SHOW_HAND) },
            modifier = Modifier
                .padding(5.dp)
                .weight(1f)
                .height(60.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
        ) {
            Text(stringResource(R.string.btn_show), fontSize = 12.sp)
        }

        Button(
            onClick = { onClick(ReplayAction.SHOW_BOTH) },
            modifier = Modifier
                .padding(5.dp)
                .weight(1f)
                .height(60.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
        ) {
            Text(stringResource(R.string.btn_both_hands), fontSize = 12.sp)
        }
    }
}

@Composable
private fun PlaybackRows(onClick: (ReplayAction) -> Unit, isAutoPlayOn: Boolean) {
    Row(
        modifier = Modifier.padding(5.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = { onClick(ReplayAction.PLAY) },
            modifier = Modifier
                .padding(5.dp)
                .weight(1f)
                .height(60.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_play),
                contentDescription = stringResource(R.string.play_description)
            )
        }

        Button(
            onClick = { onClick(ReplayAction.PAUSE) },
            modifier = Modifier
                .padding(5.dp)
                .weight(1f)
                .height(60.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_pause),
                contentDescription = stringResource(R.string.pause_description)
            )
        }

        Button(
            onClick = { onClick(ReplayAction.FAST_FORWARD) },
            modifier = Modifier
                .padding(5.dp)
                .weight(1f)
                .height(60.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_fast_forward),
                contentDescription = stringResource(R.string.fast_forward_description)
            )
        }
    }

    Row(
        modifier = Modifier
            .padding(5.dp)
            .height(80.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f)
        )
        Button(
            onClick = { onClick(ReplayAction.NEXT_PLAY) },
            modifier = Modifier
                .padding(start = 10.dp, end = 10.dp)
                .fillMaxHeight()
                .weight(2f),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
        ) {
            Text(
                stringResource(R.string.btn_next),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
        }
        AutoPlayButton(
            isAutoPlayOn,
            { onClick(ReplayAction.AUTO_PLAY) },
            Modifier
                .fillMaxHeight()
                .weight(1f)
        )
    }
}

@Preview
@Composable
fun PreviewReplayControlBoardAutoPlayOn() {
    ProjetSiroccoTheme {
        ReplayControlBoard(ReplayControlBoardUiState(isAutoPlayOn = true)){}
    }
}
