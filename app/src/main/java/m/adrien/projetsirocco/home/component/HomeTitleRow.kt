package m.adrien.projetsirocco.home.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.tooling.preview.Preview
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.HistoryScreenBackground
import m.adrien.projetsirocco.ui.theme.HistoryTextPrimary
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun HomeTitleRow(
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.home_title),
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.01).em,
            color = HistoryTextPrimary,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        Box(
            // Lines the icon up with the 16 dp margin, like the History back button.
            modifier = Modifier
                .offset(x = 10.dp)
                .size(44.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onOpenHistory),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_history),
                contentDescription = stringResource(R.string.history_title),
                tint = HistoryTextPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewHomeTitleRow() {
    ProjetSiroccoTheme {
        HomeTitleRow(
            onOpenHistory = {},
            // 16 dp like the screen margin, which the icon's offset relies on.
            modifier = Modifier
                .background(HistoryScreenBackground)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}