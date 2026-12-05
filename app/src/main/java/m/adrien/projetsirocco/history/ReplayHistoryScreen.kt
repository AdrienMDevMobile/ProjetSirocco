package m.adrien.projetsirocco.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import m.adrien.projetsirocco.history.component.ReplayHistoryHeader
import m.adrien.projetsirocco.history.component.ReplayHistoryTable
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem
import m.adrien.projetsirocco.history.uiState.ReplayHistoryUiState
import m.adrien.projetsirocco.history.viewmodel.ReplayHistoryViewModel
import m.adrien.projetsirocco.history.viewmodel.ReplayHistoryViewModel.UserInput
import m.adrien.projetsirocco.ui.theme.HistoryScreenBackground
import m.adrien.projetsirocco.ui.theme.HistoryTextSecondary
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun ReplayHistoryScreen(
    onBack: () -> Unit,
    onOpenReplay: (url: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReplayHistoryViewModel = viewModel(factory = ReplayHistoryViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsState()

    ReplayHistoryContent(
        state = uiState,
        onBack = onBack,
        onOpenReplay = onOpenReplay,
        onQueryChange = { viewModel.onUserInput(UserInput.OnQueryChange(it)) },
        onToggleFavorite = { viewModel.onUserInput(UserInput.OnToggleFavorite(it)) },
        onDelete = { viewModel.onUserInput(UserInput.OnDelete(it)) },
        modifier = modifier,
    )
}

@Composable
fun ReplayHistoryContent(
    state: ReplayHistoryUiState,
    onBack: () -> Unit,
    onOpenReplay: (url: String) -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleFavorite: (id: String) -> Unit,
    onDelete: (id: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HistoryScreenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            // While searching, the last rows can still scroll above the keyboard.
            .imePadding(),
    ) {
        ReplayHistoryHeader(
            state = state,
            onBack = onBack,
            onQueryChange = onQueryChange,
        )
        when (state) {
            ReplayHistoryUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = HistoryTextSecondary)
                }
            }

            is ReplayHistoryUiState.Loaded -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
                ) {
                    ReplayHistoryTable(
                        uiState = state,
                        onOpen = { onOpenReplay(it.url) },
                        onToggleFavorite = onToggleFavorite,
                        onDelete = onDelete,
                    )
                }
            }
        }
    }
}

private val previewItems = listOf(
    "Yugi vs Kaiba" to true,
    "Joey vs Mai" to false,
    "Téa vs Marik — finale du tournoi régional de Battle City" to true,
    "Bakura vs Yugi" to false,
    "Kaiba vs Ishizu" to false,
    null to false,
    "Pegasus vs Kaiba" to false,
).mapIndexed { index, [name, isFavorite] ->
    val id = "1205463-8463${1138 - index * 37}"
    ReplayHistoryItemUiItem(
        id = id,
        name = name,
        url = "https://www.duelingbook.com/replay?id=$id",
        watchedAt = 1_764_064_800_000 - index * 86_400_000L / 3,
        isFavorite = isFavorite,
    )
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
fun PreviewReplayHistoryFilled() {
    ProjetSiroccoTheme {
        ReplayHistoryContent(
            state = ReplayHistoryUiState.Loaded(
                items = previewItems,
                replayCount = previewItems.size,
                canAddFavorite = true,
            ),
            onBack = {},
            onOpenReplay = {},
            onQueryChange = {},
            onToggleFavorite = {},
            onDelete = {},
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
fun PreviewReplayHistoryEmpty() {
    ProjetSiroccoTheme {
        ReplayHistoryContent(
            state = ReplayHistoryUiState.Loaded(items = emptyList(), replayCount = 0, canAddFavorite = true),
            onBack = {},
            onOpenReplay = {},
            onQueryChange = {},
            onToggleFavorite = {},
            onDelete = {},
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
fun PreviewReplayHistoryLoading() {
    ProjetSiroccoTheme {
        ReplayHistoryContent(
            state = ReplayHistoryUiState.Loading,
            onBack = {},
            onOpenReplay = {},
            onQueryChange = {},
            onToggleFavorite = {},
            onDelete = {},
        )
    }
}

@Preview(widthDp = 390, heightDp = 844, fontScale = 1.3f)
@Composable
fun PreviewReplayHistoryLargeFont() {
    ProjetSiroccoTheme {
        ReplayHistoryContent(
            state = ReplayHistoryUiState.Loaded(
                items = previewItems,
                replayCount = previewItems.size,
                canAddFavorite = true,
            ),
            onBack = {},
            onOpenReplay = {},
            onQueryChange = {},
            onToggleFavorite = {},
            onDelete = {},
        )
    }
}
