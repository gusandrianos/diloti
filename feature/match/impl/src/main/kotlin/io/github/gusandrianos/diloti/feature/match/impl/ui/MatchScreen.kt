package io.github.gusandrianos.diloti.feature.match.impl.ui

import android.os.Build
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.Score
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
import kotlinx.coroutines.delay

@Composable
internal fun MatchScreenRoute(
    matchViewModel: MatchViewModel,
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
                                match.teams.first.name,
                                match.teams.second.name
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
    val result = if (isNewWin(match)) null else match.latestWinner
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Scoreboard(
                title = when (result) {
                    null -> stringResource(UiR.string.game_title, match.games.size.coerceAtLeast(1))
                    match.winner -> stringResource(UiR.string.side_won, match.team(result).name)
                    else -> stringResource(R.string.match_game_won, match.team(result).name, match.games.size)
                },
                teams = match.teams,
                // A series that is over shows the games won. Until then, the points of the latest game matter.
                score = if (result != null && result == match.winner) match.headlineScore else match.latestScore,
                details = match.seriesText(),
                isWon = result != null
            )
        }
        if (match.games.isNotEmpty()) {
            item { SectionTitle(stringResource(R.string.match_games), Modifier.animateItem()) }
        }
        itemsIndexed(match.games, key = { _, game -> game.id }) { index, game ->
            ScoreRow(
                title = joinDetails(
                    stringResource(UiR.string.game_title, index + 1),
                    if (game.inProgress) stringResource(UiR.string.playing) else game.playedOn.dateText()
                ),
                teams = match.teams,
                score = game.score,
                shape = groupedShape(index, match.games.size),
                onClick = { onGamePressed(game.id) },
                modifier = Modifier.animateItem()
            )
        }
    }
}

/** Null while a game is being played. */
private val Match.latestWinner get() = games.lastOrNull()?.winner

private val Match.latestScore get() = games.lastOrNull()?.score ?: Score()

/**
 * True for a moment after a game is won. The screen first slides in with the final score, then the win appears with
 * a vibration. Matches that were won earlier open without this.
 */
@Composable
private fun isNewWin(match: Match): Boolean {
    val wins = match.games.count { it.winner != null }
    var seenWins by rememberSaveable { mutableIntStateOf(wins) }
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(wins) {
        if (wins > seenWins) {
            delay(WIN_DELAY_MILLIS)
            haptics.performHapticFeedback(winFeedback)
        }
        seenWins = wins
    }
    return wins > seenWins
}

private const val WIN_DELAY_MILLIS = 500L

private val winFeedback =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackType.Confirm else HapticFeedbackType.LongPress

@Preview
@Composable
private fun MatchScreenPreview() {
    DilotiTheme {
        MatchScreen(MatchView.State(previewMatch), {}, {}, {}, {})
    }
}
