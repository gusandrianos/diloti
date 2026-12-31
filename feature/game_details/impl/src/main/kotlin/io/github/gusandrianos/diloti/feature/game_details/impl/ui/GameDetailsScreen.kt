package io.github.gusandrianos.diloti.feature.game_details.impl.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.gusandrianos.diloti.core.game.api.model.Game
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.Round
import io.github.gusandrianos.diloti.core.ui.BarButton
import io.github.gusandrianos.diloti.core.ui.R as UiR
import io.github.gusandrianos.diloti.core.ui.ScoreRow
import io.github.gusandrianos.diloti.core.ui.Scoreboard
import io.github.gusandrianos.diloti.core.ui.SectionTitle
import io.github.gusandrianos.diloti.core.ui.dateText
import io.github.gusandrianos.diloti.core.ui.groupedShape
import io.github.gusandrianos.diloti.core.ui.joinDetails
import io.github.gusandrianos.diloti.core.ui.previewMatch
import io.github.gusandrianos.diloti.core.ui.theme.DilotiTheme
import io.github.gusandrianos.diloti.feature.game_details.impl.R
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun GameDetailsScreenRoute(
    gameDetailsViewModel: GameDetailsViewModel = koinViewModel(),
    onRoundPressed: (Long) -> Unit,
    onBackPressed: () -> Unit
) {
    val state by gameDetailsViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.isGone) { if (state.isGone) onBackPressed() }
    GameDetailsScreen(state, onRoundPressed, onBackPressed)
}

@Composable
private fun GameDetailsScreen(
    state: GameDetailsView.State,
    onRoundPressed: (Long) -> Unit,
    onBackPressed: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (state.game != null) Text(stringResource(UiR.string.game_title, state.number))
                },
                navigationIcon = { BarButton(UiR.drawable.ic_back, stringResource(UiR.string.back), onBackPressed) }
            )
        }
    ) { contentPadding ->
        if (state.match != null && state.game != null) {
            GameContent(state.match, state.game, state.canEdit, onRoundPressed, Modifier.padding(contentPadding))
        }
    }
}

@Composable
private fun GameContent(
    match: Match,
    game: Game,
    canEdit: Boolean,
    onRoundPressed: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Scoreboard(
                title = game.winner?.let { stringResource(UiR.string.side_won, match.player(it).name) }
                    ?: stringResource(UiR.string.playing),
                players = match.players,
                score = game.score,
                details = game.playedOn.dateText()
            )
        }
        item { SectionTitle(stringResource(R.string.game_rounds)) }
        itemsIndexed(game.rounds, key = { _, round -> round.id }) { index, round ->
            ScoreRow(
                title = stringResource(UiR.string.round_title, index + 1),
                players = match.players,
                score = round.score,
                details = round.breakdown(match),
                shape = groupedShape(index, game.rounds.size),
                onClick = if (canEdit) ({ onRoundPressed(round.id) }) else null,
                modifier = Modifier.animateItem()
            )
        }
        item {
            Text(
                text = stringResource(if (canEdit) R.string.game_edit_hint else R.string.game_locked_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, top = 10.dp)
            )
        }
    }
}

@Composable
private fun Round.breakdown(match: Match): String = joinDetails(
    stringResource(
        R.string.round_cards,
        mostCards.side?.let { match.player(it).name } ?: stringResource(UiR.string.split_cards)
    ),
    stringResource(R.string.round_good_ten, match.player(goodTen).name),
    stringResource(R.string.round_good_two, match.player(goodTwo).name),
    stringResource(R.string.round_aces, aces.first, aces.second),
    stringResource(R.string.round_xeris, xeris.first, xeris.second)
)

@Preview
@Composable
private fun GameDetailsScreenPreview() {
    DilotiTheme {
        GameDetailsScreen(GameDetailsView.State(previewMatch, previewMatch.games.last()), {}, {})
    }
}
