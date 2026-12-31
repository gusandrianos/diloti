package io.github.gusandrianos.diloti.feature.home.impl.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.ui.AddButton
import io.github.gusandrianos.diloti.core.ui.R as UiR
import io.github.gusandrianos.diloti.core.ui.ScoreRow
import io.github.gusandrianos.diloti.core.ui.SectionTitle
import io.github.gusandrianos.diloti.core.ui.dateText
import io.github.gusandrianos.diloti.core.ui.groupedShape
import io.github.gusandrianos.diloti.core.ui.headlineScore
import io.github.gusandrianos.diloti.core.ui.joinDetails
import io.github.gusandrianos.diloti.core.ui.lengthText
import io.github.gusandrianos.diloti.core.ui.previewMatch
import io.github.gusandrianos.diloti.core.ui.seriesText
import io.github.gusandrianos.diloti.core.ui.theme.DilotiTheme
import io.github.gusandrianos.diloti.feature.home.impl.R
import io.github.gusandrianos.diloti.feature.transfer.api.TransferActions
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
internal fun HomeScreenRoute(
    homeViewModel: HomeViewModel = koinViewModel(),
    transferActions: TransferActions = koinInject(),
    onNewMatch: () -> Unit,
    onMatchPressed: (Long) -> Unit
) {
    val state by homeViewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    HomeScreen(state, onNewMatch, onMatchPressed, snackbarHostState) {
        transferActions.Menu(hasMatches = !state.matches.isNullOrEmpty(), snackbarHostState = snackbarHostState)
    }
}

@Composable
private fun HomeScreen(
    state: HomeView.State,
    onNewMatch: () -> Unit,
    onMatchPressed: (Long) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    actions: @Composable RowScope.() -> Unit = {}
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(UiR.string.app_name)) },
                actions = actions,
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = { AddButton(stringResource(R.string.home_new_match), onNewMatch) },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { contentPadding ->
        if (state.matches?.isEmpty() == true) {
            EmptyHome(Modifier.padding(contentPadding))
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
            ) {
                matches(UiR.string.playing, state.inProgress, onMatchPressed) { it.seriesText() }
                matches(R.string.home_finished, state.finished, onMatchPressed) { it.lengthText() }
            }
        }
    }
}

private fun LazyListScope.matches(
    title: Int,
    matches: List<Match>,
    onMatchPressed: (Long) -> Unit,
    caption: @Composable (Match) -> String
) {
    if (matches.isEmpty()) return
    item(key = title) { SectionTitle(stringResource(title)) }
    itemsIndexed(matches, key = { _, match -> "match ${match.id}" }) { index, match ->
        ScoreRow(
            title = joinDetails(caption(match), match.createdOn.dateText()),
            players = match.players,
            score = match.headlineScore,
            shape = groupedShape(index, matches.size),
            onClick = { onMatchPressed(match.id) },
            modifier = Modifier.animateItem()
        )
    }
}

@Composable
private fun EmptyHome(modifier: Modifier = Modifier) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.home_empty_title),
                style = MaterialTheme.typography.headlineSmallEmphasized
            )
            Text(
                text = stringResource(R.string.home_empty_text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    DilotiTheme {
        HomeScreen(HomeView.State(listOf(previewMatch)), {}, {})
    }
}

@Preview
@Composable
private fun EmptyHomeScreenPreview() {
    DilotiTheme {
        HomeScreen(HomeView.State(emptyList()), {}, {})
    }
}
