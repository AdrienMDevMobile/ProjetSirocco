package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun SearchTopBar(
    url: String,
    onEditUrl: (String) -> Unit,
    onSearch: () -> Unit,
    onRefresh: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // While the user is editing the url, show "validate"; otherwise show "refresh".
    var isEditingUrl by remember { mutableStateOf(false) }

    // Validating (button or keyboard "Go") loads the url, hides the keyboard and leaves the field.
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val validateUrl = {
        onSearch()
        keyboardController?.hide()
        focusManager.clearFocus()
    }

    // TextFieldValue keeps the selection, so the whole url can be selected on focus.
    var fieldValue by remember { mutableStateOf(TextFieldValue(url)) }
    // The tap that gives focus is followed by a selection-only change placing the cursor:
    // this flag absorbs it so the "select all" survives.
    var selectAllPending by remember { mutableStateOf(false) }

    // Re-sync only when the url changes from outside (ViewModel), not while typing.
    var lastExternalUrl by remember { mutableStateOf(url) }
    if (url != lastExternalUrl) {
        lastExternalUrl = url
        if (fieldValue.text != url) {
            fieldValue = TextFieldValue(url, selection = TextRange(url.length))
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = fieldValue,
            onValueChange = { newValue ->
                if (selectAllPending && newValue.text == fieldValue.text) {
                    fieldValue = newValue.copy(selection = TextRange(0, newValue.text.length))
                } else {
                    fieldValue = newValue
                    if (newValue.text != url) onEditUrl(newValue.text)
                }
                selectAllPending = false
            },
            modifier = Modifier
                .weight(1f)  // Prend tout l'espace disponible
                .padding(end = 8.dp)
                .onFocusChanged {
                    if (it.isFocused && !isEditingUrl) {
                        fieldValue = fieldValue.copy(
                            selection = TextRange(0, fieldValue.text.length)
                        )
                        selectAllPending = true
                    } else if (!it.isFocused) {
                        selectAllPending = false
                    }
                    isEditingUrl = it.isFocused
                },
            placeholder = { Text(stringResource(R.string.search_placeholder)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.search_icon_description)
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Go
            ),
            keyboardActions = KeyboardActions(onGo = { validateUrl() })
        )

        if (isEditingUrl) {
            Button(
                onClick = { validateUrl() },
                modifier = topBarButtonModifier,
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = stringResource(R.string.validate_url_icon_description)
                )
            }
        } else {
            Button(
                onClick = { onRefresh() },
                modifier = topBarButtonModifier,
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.refresh_icon_description)
                )
            }
        }

        IconButton(onClick = onOpenHistory) {
            Icon(
                painter = painterResource(R.drawable.ic_history),
                contentDescription = stringResource(R.string.history_title)
            )
        }
    }
}

private val topBarButtonModifier = Modifier
    .padding(start = 8.dp)
    .height(56.dp)

@Preview
@Composable
fun PreviewSearchTopBar() {
    ProjetSiroccoTheme {
        SearchTopBar(
            "URL",
            {}, {}, {}, {},
        )
    }
}
