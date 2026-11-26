package m.adrien.projetsirocco.history.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.HistoryControlBorder
import m.adrien.projetsirocco.ui.theme.UrlSearchFocus
import m.adrien.projetsirocco.ui.theme.HistorySurface
import m.adrien.projetsirocco.ui.theme.HistoryTextPrimary
import m.adrien.projetsirocco.ui.theme.HistoryTextSecondary
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

// BasicTextField rather than TextField: Material's TextField can't go below 56 dp.
@Composable
fun ReplaySearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val label = stringResource(R.string.history_search_label)
    val shape = RoundedCornerShape(12.dp)
    val textStyle = TextStyle(fontSize = 16.sp, color = HistoryTextPrimary)

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .semantics { contentDescription = label },
        textStyle = textStyle,
        singleLine = true,
        cursorBrush = SolidColor(HistoryTextPrimary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HistorySurface, shape)
                    .border(
                        width = if (isFocused) 2.dp else 1.dp,
                        color = if (isFocused) UrlSearchFocus else HistoryControlBorder,
                        shape = shape,
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.history_search_placeholder),
                        style = textStyle.copy(color = HistoryTextSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                innerTextField()
            }
        },
    )
}

@Preview
@Composable
fun PreviewReplaySearchFieldEmpty() {
    ProjetSiroccoTheme {
        ReplaySearchField(query = "", onQueryChange = {})
    }
}

@Preview
@Composable
fun PreviewReplaySearchFieldFilled() {
    ProjetSiroccoTheme {
        ReplaySearchField(query = "Kaiba", onQueryChange = {})
    }
}
