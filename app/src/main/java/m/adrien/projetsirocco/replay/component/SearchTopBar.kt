package m.adrien.projetsirocco.replay.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayAccent
import m.adrien.projetsirocco.ui.theme.ReplayBackground
import m.adrien.projetsirocco.ui.theme.ReplayBorder
import m.adrien.projetsirocco.ui.theme.ReplayMuted
import m.adrien.projetsirocco.ui.theme.ReplaySurface
import m.adrien.projetsirocco.ui.theme.ReplaySurface3
import m.adrien.projetsirocco.ui.theme.ReplayText

private val TopBarButtonSize = 44.dp
private val TopBarShape = RoundedCornerShape(14.dp)

@Composable
fun SearchTopBar(
    url: String,
    onEditUrl: (String) -> Unit,
    onSearch: () -> Unit,
    onRefresh: () -> Unit,
    onHome: () -> Unit,
    isFavorite: Boolean,
    isFavoriteEnabled: Boolean,
    onToggleFavorite: () -> Unit,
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

    val textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = ReplayText)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ReplayBackground)
            .drawBehind {
                val y = size.height - 0.5.dp.toPx()
                drawLine(ReplaySurface3, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
            }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Home and the star make room for the url while it is being edited.
        if (!isEditingUrl) {
            TopBarButton(
                icon = Icons.Outlined.Home,
                iconSize = 22.dp,
                contentDescription = stringResource(R.string.replay_home_description),
                background = ReplaySurface3,
                tint = ReplayText,
                onClick = onHome,
            )
        }

        // BasicTextField rather than TextField: Material's TextField can't go below 56 dp.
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
            textStyle = textStyle,
            singleLine = true,
            cursorBrush = SolidColor(ReplayText),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Go
            ),
            keyboardActions = KeyboardActions(onGo = { validateUrl() }),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .heightIn(min = TopBarButtonSize)
                        .clip(TopBarShape)
                        .background(ReplaySurface)
                        .border(1.dp, ReplayBorder, TopBarShape)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = ReplayMuted,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        // A text field scrolls instead of ellipsizing: outside editing, an
                        // ellipsized copy is drawn over the hidden field.
                        val showEllipsized = !isEditingUrl && fieldValue.text.isNotEmpty()
                        if (fieldValue.text.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                style = textStyle.copy(color = ReplayMuted),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Box(Modifier.alpha(if (showEllipsized) 0f else 1f)) {
                            innerTextField()
                        }
                        if (showEllipsized) {
                            Text(
                                text = fieldValue.text,
                                style = textStyle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clearAndSetSemantics {},
                            )
                        }
                    }
                }
            },
        )

        if (!isEditingUrl) {
            ReplayFavoriteButton(
                isFavorite = isFavorite,
                isEnabled = isFavoriteEnabled,
                onToggle = onToggleFavorite,
            )
        }

        if (isEditingUrl) {
            TopBarButton(
                icon = Icons.Default.Check,
                iconSize = 20.dp,
                contentDescription = stringResource(R.string.validate_url_icon_description),
                background = ReplayAccent,
                tint = Color.White,
                onClick = { validateUrl() },
            )
        } else {
            TopBarButton(
                icon = Icons.Default.Refresh,
                iconSize = 20.dp,
                contentDescription = stringResource(R.string.refresh_icon_description),
                background = ReplayAccent,
                tint = Color.White,
                onClick = onRefresh,
            )
        }
    }
}

@Composable
private fun TopBarButton(
    icon: ImageVector,
    iconSize: Dp,
    contentDescription: String,
    background: Color,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(TopBarButtonSize)
            .clip(TopBarShape)
            .background(background)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewSearchTopBar() {
    ProjetSiroccoTheme {
        SearchTopBar(
            url = "https://www.duelingbook.com/replay?id=1205463-84631138",
            onEditUrl = {},
            onSearch = {},
            onRefresh = {},
            onHome = {},
            isFavorite = false,
            isFavoriteEnabled = true,
            onToggleFavorite = {},
        )
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewSearchTopBarFavorite() {
    ProjetSiroccoTheme {
        SearchTopBar(
            url = "https://www.duelingbook.com/replay?id=1205463-84631138",
            onEditUrl = {},
            onSearch = {},
            onRefresh = {},
            onHome = {},
            isFavorite = true,
            isFavoriteEnabled = true,
            onToggleFavorite = {},
        )
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewSearchTopBarEmpty() {
    ProjetSiroccoTheme {
        SearchTopBar(
            url = "",
            onEditUrl = {},
            onSearch = {},
            onRefresh = {},
            onHome = {},
            isFavorite = false,
            isFavoriteEnabled = false,
            onToggleFavorite = {},
        )
    }
}
