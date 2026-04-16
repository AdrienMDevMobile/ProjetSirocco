package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun SearchTopBar(
    url: String,
    onEditUrl: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = url,
            onValueChange = onEditUrl,
            modifier = Modifier
                .weight(1f)  // Prend tout l'espace disponible
                .padding(end = 8.dp),
            placeholder = { Text(stringResource(R.string.search_placeholder)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.search_icon_description)
                )
            },
            singleLine = true
        )

        Button(
            onClick = { onSearch() },
            modifier = Modifier
                .padding(start = 8.dp)
                .height(56.dp)  // Même hauteur que TextField
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = stringResource(R.string.validate_url_icon_description)
            )
        }
    }
}

@Preview
@Composable
fun PreviewSearchTopBar() {
    ProjetSiroccoTheme {
        SearchTopBar(
            "URL",
            {}, {},
        )
    }
}