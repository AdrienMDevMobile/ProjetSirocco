package m.adrien.projetsirocco.history.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.HistoryTableHeaderBackground
import m.adrien.projetsirocco.ui.theme.HistoryTableHeaderText
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun ReplayTableHeader(modifier: Modifier = Modifier) {
    val style = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.05.em,
        color = HistoryTableHeaderText,
    )
    val actionsLabel = stringResource(R.string.history_column_actions)
    val locale = LocalLocale.current.platformLocale

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(HistoryTableHeaderBackground)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.history_column_name).uppercase(locale),
            style = style,
            maxLines = 1,
            modifier = nameColumn(),
        )
        Text(
            text = stringResource(R.string.history_column_date).uppercase(locale),
            style = style,
            maxLines = 1,
            textAlign = TextAlign.Center,
            modifier = dateColumn(),
        )
        Box(
            modifier = actionsColumn().semantics { contentDescription = actionsLabel },
        )
    }
}

@Preview(widthDp = 358)
@Composable
fun PreviewReplayTableHeader() {
    ProjetSiroccoTheme {
        ReplayTableHeader()
    }
}
