package io.github.gusandrianos.diloti.feature.match.impl.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.ui.AddButton
import io.github.gusandrianos.diloti.core.ui.BarButton
import io.github.gusandrianos.diloti.core.ui.DeleteDialog
import io.github.gusandrianos.diloti.core.ui.R as UiR
import io.github.gusandrianos.diloti.core.ui.ScoreRow
import io.github.gusandrianos.diloti.core.ui.Scoreboard
import io.github.gusandrianos.diloti.core.ui.SectionTitle
import io.github.gusandrianos.diloti.core.ui.dateText
import io.github.gusandrianos.diloti.core.ui.groupedShape
import io.github.gusandrianos.diloti.core.ui.headlineScore
import io.github.gusandrianos.diloti.core.ui.joinDetails
import io.github.gusandrianos.diloti.core.ui.previewMatch
import io.github.gusandrianos.diloti.core.ui.seriesText
import io.github.gusandrianos.diloti.core.ui.theme.DilotiTheme
import io.github.gusandrianos.diloti.feature.match.impl.R
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun MatchScreenRoute(
    matchViewModel: MatchViewModel = koinViewModel(),
    onAddRound: () -> Unit,
    onGamePressed: (Long) -> Unit,
    onBackPressed: () -> Unit
) {
    val state by matchViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.isGone) { if (state.isGone) onBackPressed() }
    MatchScreen(state, onAddRound, onGamePressed, matchViewModel::onDelete, onBackPressed)
}

@Composable
private fun MatchScreen(
    state: MatchView.State,
    onAddRound: () -> Unit,
    onGamePressed: (Long) -> Unit,
    onDelete: () -> Unit,
    onBackPressed: () -> Unit
) {
    val match = state.match
    var isConfirmingDelete by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (match != null) {
                        Text(
                            text = stringResource(
                                R.string.match_versus,
                                match.players.first.name,
                                match.players.second.name
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = { BarButton(UiR.drawable.ic_back, stringResource(UiR.string.back), onBackPressed) },
                actions = {
                    BarButton(UiR.drawable.ic_delete, stringResource(UiR.string.delete)) { isConfirmingDelete = true }
                }
            )
        },
        floatingActionButton = {
            if (match?.inProgress == true) AddRoundButton(match, onAddRound)
        }
    ) { contentPadding ->
        if (match != null) {
            MatchContent(match, onGamePressed, Modifier.padding(contentPadding))
        }
    }
    if (isConfirmingDelete) {
        DeleteDialog(
            title = stringResource(R.string.match_delete_title),
            text = stringResource(R.string.match_delete_text),
            onConfirm = onDelete,
            onDismiss = { isConfirmingDelete = false }
        )
    }
}

@Composable
private fun AddRoundButton(match: Match, onAddRound: () -> Unit) {
    val startsNextGame = match.currentGame == null && match.games.isNotEmpty()
    AddButton(
        text = if (startsNextGame) {
            stringResource(R.string.match_start_game, match.games.size + 1)
        } else {
            stringResource(R.string.match_add_round)
        },
        onClick = onAddRound
    )
}

@Composable
private fun MatchContent(match: Match, onGamePressed: (Long) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Scoreboard(
                title = match.winner?.let { stringResource(UiR.string.side_won, match.player(it).name) }
                    ?: stringResource(UiR.string.game_title, match.gameNumber),
                players = match.players,
                score = match.headlineScore,
                details = match.seriesText()
            )
        }
        if (match.games.isNotEmpty()) {
            item { SectionTitle(stringResource(R.string.match_games)) }
        }
        itemsIndexed(match.games, key = { _, game -> game.id }) { index, game ->
            ScoreRow(
                title = joinDetails(
                    stringResource(UiR.string.game_title, index + 1),
                    if (game.inProgress) stringResource(UiR.string.playing) else game.playedOn.dateText()
                ),
                players = match.players,
                score = game.score,
                shape = groupedShape(index, match.games.size),
                onClick = { onGamePressed(game.id) },
                modifier = Modifier.animateItem()
            )
        }
    }
}

/** The number of the game being played, or of the next one between games. */
private val Match.gameNumber get() = if (currentGame != null) games.size else games.size + 1

@Preview
@Composable
private fun MatchScreenPreview() {
    DilotiTheme {
        MatchScreen(MatchView.State(previewMatch), {}, {}, {}, {})
    }
}
