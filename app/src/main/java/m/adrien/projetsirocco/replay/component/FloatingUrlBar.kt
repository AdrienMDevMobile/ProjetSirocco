package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayAccent
import m.adrien.projetsirocco.ui.theme.ReplayBorder
import m.adrien.projetsirocco.ui.theme.ReplayMuted
import m.adrien.projetsirocco.ui.theme.ReplayPanel
import m.adrien.projetsirocco.ui.theme.ReplaySurface
import m.adrien.projetsirocco.ui.theme.ReplaySurface3
import m.adrien.projetsirocco.ui.theme.ReplayText

// Landscape url search: opens focused with the whole url selected, so typing replaces it.
@Composable
fun FloatingUrlBar(
    url: String,
    onEditUrl: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var fieldValue by remember { mutableStateOf(TextFieldValue(url)) }
    // Focusing is followed by a selection-only change placing the cursor:
    // this flag absorbs it so the "select all" survives.
    var selectAllPending by remember { mutableStateOf(false) }
    val textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = ReplayText)
    val validate = {
        keyboardController?.hide()
        onSearch()
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Row(
        modifier = modifier
            .shadow(elevation = 16.dp, shape = shape)
            .clip(shape)
            .background(ReplayPanel)
            .border(1.dp, ReplaySurface3, shape)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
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
                .weight(1f)
                .heightIn(min = TopBarButtonSize)
                .focusRequester(focusRequester)
                .onFocusChanged {
                    if (it.isFocused) {
                        fieldValue = fieldValue.copy(
                            selection = TextRange(0, fieldValue.text.length)
                        )
                        selectAllPending = true
                    } else {
                        selectAllPending = false
                    }
                },
            textStyle = textStyle,
            singleLine = true,
            cursorBrush = SolidColor(ReplayText),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Go,
            ),
            keyboardActions = KeyboardActions(onGo = { validate() }),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .heightIn(min = TopBarButtonSize)
                        .clip(TopBarShape)
                        .background(ReplaySurface)
                        .border(1.dp, ReplayBorder, TopBarShape)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (fieldValue.text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = textStyle.copy(color = ReplayMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
            },
        )
        TopBarButton(
            icon = Icons.Default.Check,
            iconSize = 20.dp,
            contentDescription = stringResource(R.string.validate_url_icon_description),
            background = ReplayAccent,
            tint = Color.White,
            onClick = { validate() },
        )
    }
}

@Preview(widthDp = 572)
@Composable
fun PreviewFloatingUrlBar() {
    ProjetSiroccoTheme {
        Box(
            modifier = Modifier
                .background(Color.Black)
                .padding(12.dp),
        ) {
            FloatingUrlBar(
                url = "https://www.duelingbook.com/replay?id=1205463-84631138",
                onEditUrl = {},
                onSearch = {},
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
