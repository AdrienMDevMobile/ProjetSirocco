package m.adrien.projetsirocco.history.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.HistoryEmptyIconBackground
import m.adrien.projetsirocco.ui.theme.HistoryLink
import m.adrien.projetsirocco.ui.theme.HistorySurface
import m.adrien.projetsirocco.ui.theme.HistoryTextSecondary
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun ReplayEmptyState(
    message: String,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (iconRes != null) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(HistoryEmptyIconBackground, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = HistoryLink,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Text(
            text = message,
            fontSize = 15.sp,
            color = HistoryTextSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(widthDp = 358)
@Composable
fun PreviewReplayEmptyState() {
    ProjetSiroccoTheme {
        ReplayEmptyState(
            message = stringResource(R.string.history_empty),
            modifier = Modifier.background(HistorySurface),
        )
    }
}

@Preview(widthDp = 358)
@Composable
fun PreviewReplayEmptyStateWithIcon() {
    ProjetSiroccoTheme {
        ReplayEmptyState(
            message = stringResource(R.string.home_favorites_empty),
            iconRes = R.drawable.ic_star_outline,
            modifier = Modifier.background(HistorySurface),
        )
    }
}
