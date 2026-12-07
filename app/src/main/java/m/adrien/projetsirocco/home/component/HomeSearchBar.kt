package m.adrien.projetsirocco.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.home.uiState.UrlSearchState
import m.adrien.projetsirocco.ui.theme.HistoryControlBorder
import m.adrien.projetsirocco.ui.theme.UrlSearchError
import m.adrien.projetsirocco.ui.theme.UrlSearchFocus
import m.adrien.projetsirocco.ui.theme.HistoryScreenBackground
import m.adrien.projetsirocco.ui.theme.HistorySurface
import m.adrien.projetsirocco.ui.theme.HistoryTextPrimary
import m.adrien.projetsirocco.ui.theme.HistoryTextTertiary
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayOnAccent

@Composable
fun HomeSearchBar(
    search: UrlSearchState,
    onUrlChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val url = search.url
    val showError = search.showError
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val submit = {
        keyboardController?.hide()
        focusManager.clearFocus()
        onSearch()
    }
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val semanticLabel = stringResource(R.string.home_url_label)
    val errorText = stringResource(R.string.home_url_error)
    val shape = RoundedCornerShape(12.dp)
    val textStyle = TextStyle(fontSize = 15.sp, color = HistoryTextPrimary)
    val borderColor = when {
        showError -> UrlSearchError
        isFocused -> UrlSearchFocus
        else -> HistoryControlBorder
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BasicTextField(
                value = url,
                onValueChange = onUrlChange,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .semantics {
                        contentDescription = semanticLabel
                        if (showError) error(errorText)
                    },
                textStyle = textStyle,
                singleLine = true,
                cursorBrush = SolidColor(HistoryTextPrimary),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Go,
                ),
                keyboardActions = KeyboardActions(onGo = { submit() }),
                interactionSource = interactionSource,
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .background(HistorySurface, shape)
                            .border(
                                width = if (isFocused || showError) 2.dp else 1.dp,
                                color = borderColor,
                                shape = shape,
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_link),
                            contentDescription = null,
                            tint = HistoryTextTertiary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (url.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.home_url_placeholder),
                                    style = textStyle.copy(color = HistoryTextTertiary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            innerTextField()
                        }
                    }
                },
            )
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .shadow(
                        elevation = 12.dp,
                        shape = shape,
                        ambientColor = UrlSearchFocus,
                        spotColor = UrlSearchFocus,
                    )
                    .clip(shape)
                    .background(UrlSearchFocus)
                    .clickable(role = Role.Button, onClick = submit),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.home_open_replay),
                    tint = ReplayOnAccent,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        if (showError) {
            Text(
                text = errorText,
                fontSize = 13.sp,
                color = UrlSearchError,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewHomeSearchBar() {
    ProjetSiroccoTheme {
        HomeSearchBar(
            search = UrlSearchState(),
            onUrlChange = {},
            onSearch = {},
            modifier = Modifier
                .background(HistoryScreenBackground)
                .padding(16.dp),
        )
    }
}

@Preview(widthDp = 390)
@Composable
fun PreviewHomeSearchBarError() {
    ProjetSiroccoTheme {
        HomeSearchBar(
            search = UrlSearchState(url = "https://example.com/replay", showError = true),
            onUrlChange = {},
            onSearch = {},
            modifier = Modifier
                .background(HistoryScreenBackground)
                .padding(16.dp),
        )
    }
}
