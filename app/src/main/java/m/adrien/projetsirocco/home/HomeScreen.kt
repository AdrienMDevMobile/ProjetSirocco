package m.adrien.projetsirocco.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import m.adrien.projetsirocco.R
import m.adrien.projetsirocco.history.component.ReplayTable
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem
import m.adrien.projetsirocco.home.component.HomeSearchBar
import m.adrien.projetsirocco.home.component.HomeSection
import m.adrien.projetsirocco.home.component.HomeTitleRow
import m.adrien.projetsirocco.home.uiState.HomeUiState
import m.adrien.projetsirocco.home.viewmodel.HomeViewModel
import m.adrien.projetsirocco.home.viewmodel.HomeViewModel.UserInput
import m.adrien.projetsirocco.ui.theme.HistoryScreenBackground
import m.adrien.projetsirocco.ui.theme.HistoryTextSecondary
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme

@Composable
fun HomeScreen(
    onOpenReplay: (url: String) -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsState()
    val url by viewModel.url.collectAsState()
    val showUrlError by viewModel.showUrlError.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.openReplay.collect { event ->
            event?.getValue()?.let(onOpenReplay)
        }
    }

    HomeContent(
        state = uiState,
        url = url,
        showUrlError = showUrlError,
        onUrlChange = { viewModel.onUserInput(UserInput.OnUrlChange(it)) },
        onSearch = { viewModel.onUserInput(UserInput.OnSearch) },
        onOpenReplay = onOpenReplay,
        onOpenHistory = onOpenHistory,
        onToggleFavorite = { viewModel.onUserInput(UserInput.OnToggleFavorite(it)) },
        onDelete = { viewModel.onUserInput(UserInput.OnDelete(it)) },
        modifier = modifier,
    )
}

@Composable
fun HomeContent(
    state: HomeUiState,
    url: String,
    showUrlError: Boolean,
    onUrlChange: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenReplay: (url: String) -> Unit,
    onOpenHistory: () -> Unit,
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
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            HomeTitleRow(onOpenHistory = onOpenHistory)
            HomeSearchBar(
                url = url,
                showError = showUrlError,
                onUrlChange = onUrlChange,
                onSearch = onSearch,
            )
        }
        when (state) {
            HomeUiState.Loading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = HistoryTextSecondary)
            }

            is HomeUiState.Loaded -> {
                HomeSection(
                    title = stringResource(R.string.home_recent),
                    onSeeAll = onOpenHistory,
                ) {
                    ReplayTable(
                        items = state.recent,
                        emptyMessage = stringResource(R.string.history_empty),
                        canAddFavorite = state.canAddFavorite,
                        onOpen = { onOpenReplay(it.url) },
                        onToggleFavorite = onToggleFavorite,
                        onDelete = onDelete,
                    )
                }
                HomeSection(title = stringResource(R.string.home_favorites)) {
                    ReplayTable(
                        items = state.favorites,
                        emptyMessage = stringResource(R.string.home_favorites_empty),
                        canAddFavorite = state.canAddFavorite,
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
    null to false,
).mapIndexed { index, (name, isFavorite) ->
    val id = "1205463-8463${1138 - index * 37}"
    ReplayHistoryItemUiItem(
        id = id,
        name = name,
        url = "https://www.duelingbook.com/replay?id=$id",
        watchedAt = 1_764_064_800_000 - index * 86_400_000L / 3,
        isFavorite = isFavorite,
    )
}

@Composable
private fun PreviewHome(
    state: HomeUiState,
    url: String = "",
    showUrlError: Boolean = false,
) {
    ProjetSiroccoTheme {
        HomeContent(
            state = state,
            url = url,
            showUrlError = showUrlError,
            onUrlChange = {},
            onSearch = {},
            onOpenReplay = {},
            onOpenHistory = {},
            onToggleFavorite = {},
            onDelete = {},
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
fun PreviewHomeFilled() {
    PreviewHome(
        HomeUiState.Loaded(
            recent = previewItems,
            favorites = previewItems.filter { it.isFavorite },
            canAddFavorite = true,
        )
    )
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
fun PreviewHomeEmpty() {
    PreviewHome(HomeUiState.Loaded(recent = emptyList(), favorites = emptyList(), canAddFavorite = true))
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
fun PreviewHomeLoading() {
    PreviewHome(HomeUiState.Loading)
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
fun PreviewHomeUrlError() {
    PreviewHome(
        state = HomeUiState.Loaded(recent = emptyList(), favorites = emptyList(), canAddFavorite = true),
        url = "https://example.com/replay",
        showUrlError = true,
    )
}

@Preview(widthDp = 390, heightDp = 844, fontScale = 1.3f)
@Composable
fun PreviewHomeLargeFont() {
    PreviewHome(
        HomeUiState.Loaded(
            recent = previewItems,
            favorites = previewItems.filter { it.isFavorite },
            canAddFavorite = true,
        )
    )
}
