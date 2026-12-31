package io.github.gusandrianos.diloti.feature.round_entry.impl.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.gusandrianos.diloti.core.game.api.RoundChange
import io.github.gusandrianos.diloti.core.game.api.model.ACES_IN_DECK
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.MostCards
import io.github.gusandrianos.diloti.core.game.api.model.Player
import io.github.gusandrianos.diloti.core.game.api.model.Round
import io.github.gusandrianos.diloti.core.game.api.model.Side
import io.github.gusandrianos.diloti.core.ui.BarButton
import io.github.gusandrianos.diloti.core.ui.Choice
import io.github.gusandrianos.diloti.core.ui.ChoiceGroup
import io.github.gusandrianos.diloti.core.ui.DeleteDialog
import io.github.gusandrianos.diloti.core.ui.R as UiR
import io.github.gusandrianos.diloti.core.ui.Scoreboard
import io.github.gusandrianos.diloti.core.ui.SectionTitle
import io.github.gusandrianos.diloti.core.ui.previewMatch
import io.github.gusandrianos.diloti.core.ui.theme.DilotiTheme
import io.github.gusandrianos.diloti.core.ui.theme.tabularNumbers
import io.github.gusandrianos.diloti.feature.round_entry.impl.R
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun RoundEntryScreenRoute(
    roundEntryViewModel: RoundEntryViewModel = koinViewModel(),
    onClose: () -> Unit
) {
    val state by roundEntryViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.isClosed) { if (state.isClosed) onClose() }
    RoundEntryScreen(
        state = state,
        onDraftChanged = roundEntryViewModel::onDraftChanged,
        onSave = roundEntryViewModel::onSave,
        onDelete = roundEntryViewModel::onDelete,
        onClose = onClose
    )
}

@Composable
private fun RoundEntryScreen(
    state: RoundEntryView.State,
    onDraftChanged: (RoundDraft) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    var isConfirmingDelete by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { if (state.match != null) Text(stringResource(UiR.string.round_title, state.roundNumber)) },
                navigationIcon = { BarButton(R.drawable.ic_close, stringResource(UiR.string.close), onClose) },
                actions = {
                    if (state.isEditing) {
                        BarButton(UiR.drawable.ic_delete, stringResource(UiR.string.delete)) {
                            isConfirmingDelete = true
                        }
                    }
                }
            )
        },
        bottomBar = { SaveBar(state.error, state.draft.toRound(Round.NEW_ID) != null, onSave) }
    ) { contentPadding ->
        if (state.match != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Scoreboard(
                    title = stringResource(R.string.entry_this_round),
                    players = state.match.players,
                    score = state.draft.score,
                    details = stringResource(R.string.entry_total, state.total.first, state.total.second)
                )
                RoundForm(state.match, state.draft, onDraftChanged)
            }
        }
    }
    if (isConfirmingDelete) {
        DeleteDialog(
            title = stringResource(R.string.entry_delete_title),
            text = stringResource(R.string.entry_delete_text),
            onConfirm = onDelete,
            onDismiss = { isConfirmingDelete = false }
        )
    }
}

@Composable
private fun RoundForm(match: Match, draft: RoundDraft, onDraftChanged: (RoundDraft) -> Unit) {
    val (first, second) = match.players
    val sides = Side.entries.map { Choice(it, match.player(it).name) }

    SectionTitle(stringResource(R.string.entry_cards))
    ChoiceGroup(
        choices = listOf(
            Choice(MostCards.FIRST, first.name),
            Choice(MostCards.SPLIT, stringResource(UiR.string.split_cards)),
            Choice(MostCards.SECOND, second.name)
        ),
        selected = draft.mostCards,
        onSelected = { onDraftChanged(draft.copy(mostCards = it)) }
    )
    SectionTitle(stringResource(R.string.entry_good_ten))
    ChoiceGroup(sides, draft.goodTen, { onDraftChanged(draft.copy(goodTen = it)) })
    SectionTitle(stringResource(R.string.entry_good_two))
    ChoiceGroup(sides, draft.goodTwo, { onDraftChanged(draft.copy(goodTwo = it)) })
    SectionTitle(stringResource(R.string.entry_aces))
    ChoiceGroup(
        choices = (ACES_IN_DECK downTo 0).map { aces ->
            Choice(
                value = aces,
                label = stringResource(UiR.string.score_pair, aces, ACES_IN_DECK - aces),
                description = stringResource(
                    UiR.string.score_description,
                    first.name,
                    aces,
                    second.name,
                    ACES_IN_DECK - aces
                )
            )
        },
        selected = draft.firstAces,
        onSelected = { onDraftChanged(draft.copy(firstAces = it)) }
    )
    SectionTitle(stringResource(R.string.entry_xeris))
    XeriStepper(first, draft.firstXeris, draft.canAddXeri) { onDraftChanged(draft.copy(firstXeris = it)) }
    XeriStepper(second, draft.secondXeris, draft.canAddXeri) { onDraftChanged(draft.copy(secondXeris = it)) }
}

@Composable
private fun XeriStepper(player: Player, count: Int, canAdd: Boolean, onChanged: (Int) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp)
    ) {
        Text(
            text = player.name,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        FilledTonalIconButton(
            onClick = { onChanged(count - 1) },
            enabled = count > 0,
            shapes = IconButtonDefaults.shapes()
        ) {
            Icon(painterResource(R.drawable.ic_remove), stringResource(R.string.entry_xeri_remove, player.name))
        }
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLargeEmphasized.tabularNumbers(),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .widthIn(min = 48.dp)
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
        FilledTonalIconButton(
            onClick = { onChanged(count + 1) },
            enabled = canAdd,
            shapes = IconButtonDefaults.shapes()
        ) {
            Icon(painterResource(UiR.drawable.ic_add), stringResource(R.string.entry_xeri_add, player.name))
        }
    }
}

@Composable
private fun SaveBar(error: RoundChange?, canSave: Boolean, onSave: () -> Unit) {
    Column(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (error != null) {
            Text(
                text = stringResource(
                    if (error == RoundChange.ENDS_GAME_EARLY) {
                        R.string.entry_error_ends_early
                    } else {
                        R.string.entry_error_locked
                    }
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .padding(start = 4.dp, bottom = 8.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        Button(
            onClick = onSave,
            enabled = canSave,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ButtonDefaults.MediumContainerHeight)
        ) {
            Text(stringResource(R.string.entry_save), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Preview
@Composable
private fun RoundEntryScreenPreview() {
    val round = previewMatch.games.last().rounds.first()
    DilotiTheme {
        RoundEntryScreen(
            RoundEntryView.State(previewMatch, draft = RoundDraft.from(round), isEditing = true), {}, {}, {}, {}
        )
    }
}
