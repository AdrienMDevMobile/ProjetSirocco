package m.adrien.projetsirocco.history.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.HistorySurface
import m.adrien.projetsirocco.ui.theme.HistoryTextSecondary
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun ReplayEmptyState(
    query: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = if (query.isBlank()) {
            stringResource(R.string.history_empty)
        } else {
            stringResource(R.string.history_no_results, query.trim())
        },
        fontSize = 15.sp,
        color = HistoryTextSecondary,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 16.dp),
    )
}

@Preview(widthDp = 358)
@Composable
fun PreviewReplayEmptyState() {
    ProjetSiroccoTheme {
        ReplayEmptyState(query = "", modifier = Modifier.background(HistorySurface))
    }
}

@Preview(widthDp = 358)
@Composable
fun PreviewReplayEmptyStateNoResult() {
    ProjetSiroccoTheme {
        ReplayEmptyState(query = "Pegasus", modifier = Modifier.background(HistorySurface))
    }
}
