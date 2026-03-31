package m.adrien.projetsirocco.replay

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun ReplayControlBoard(
    onClick: (ReplayActions) -> Unit,
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF0F0F0))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.padding(5.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = { onClick(ReplayActions.HIDE_HAND) },
                modifier = Modifier
                    .padding(5.dp)
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
            ) {
                Text("Hide", fontSize = 12.sp)
            }

            Button(
                onClick = { onClick(ReplayActions.SHOW_HAND) },
                modifier = Modifier
                    .padding(5.dp)
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
            ) {
                Text("Show", fontSize = 12.sp)
            }

            Button(
                onClick = { onClick(ReplayActions.SHOW_BOTH) },
                modifier = Modifier
                    .padding(5.dp)
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
            ) {
                Text("Both hands", fontSize = 12.sp)
            }
        }

        Row(
            modifier = Modifier.padding(5.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = { onClick(ReplayActions.PLAY) },
                modifier = Modifier
                    .padding(5.dp)
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_play),
                    contentDescription = "Play"
                )
            }

            Button(
                onClick = { onClick(ReplayActions.PAUSE) },
                modifier = Modifier
                    .padding(5.dp)
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_pause),
                    contentDescription = "Pause"
                )
            }

            Button(
                onClick = { onClick(ReplayActions.FAST_FORWARD) },
                modifier = Modifier
                    .padding(5.dp)
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_fast_forward),
                    contentDescription = "Fast forward"
                )
            }
        }

        Button(
            onClick = { onClick(ReplayActions.NEXT_PLAY) },
            modifier = Modifier
                .padding(10.dp)
                .size(150.dp, 80.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
        ) {
            Text("Next", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview
@Composable
fun PreviewReplayControlBoard(){
    ProjetSiroccoTheme {
        ReplayControlBoard({})
    }
}
