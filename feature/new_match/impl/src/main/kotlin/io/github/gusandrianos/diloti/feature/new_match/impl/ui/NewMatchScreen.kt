package io.github.gusandrianos.diloti.feature.new_match.impl.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.gusandrianos.diloti.core.game.api.model.matchLengths
import io.github.gusandrianos.diloti.core.game.api.model.winsNeeded
import io.github.gusandrianos.diloti.core.ui.BarButton
import io.github.gusandrianos.diloti.core.ui.Choice
import io.github.gusandrianos.diloti.core.ui.ChoiceGroup
import io.github.gusandrianos.diloti.core.ui.R as UiR
import io.github.gusandrianos.diloti.core.ui.SectionTitle
import io.github.gusandrianos.diloti.core.ui.theme.DilotiTheme
import io.github.gusandrianos.diloti.feature.new_match.impl.R
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun NewMatchScreenRoute(
    newMatchViewModel: NewMatchViewModel = koinViewModel(),
    onMatchCreated: (Long) -> Unit,
    onBackPressed: () -> Unit
) {
    val state by newMatchViewModel.state.collectAsStateWithLifecycle()
    val createdMatchId by newMatchViewModel.createdMatchId.collectAsStateWithLifecycle()
    LaunchedEffect(createdMatchId) { createdMatchId?.let(onMatchCreated) }
    NewMatchScreen(
        state = state,
        onTeamsChanged = newMatchViewModel::onTeamsChanged,
        onNameChanged = newMatchViewModel::onNameChanged,
        onLengthChanged = newMatchViewModel::onLengthChanged,
        onStart = newMatchViewModel::onStart,
        onBackPressed = onBackPressed
    )
}

@Composable
private fun NewMatchScreen(
    state: NewMatchView.State,
    onTeamsChanged: (Boolean) -> Unit,
    onNameChanged: (NewMatchView.Seat, String) -> Unit,
    onLengthChanged: (Int) -> Unit,
    onStart: () -> Unit,
    onBackPressed: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.new_match_title)) },
                navigationIcon = { BarButton(UiR.drawable.ic_back, stringResource(UiR.string.back), onBackPressed) }
            )
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            ChoiceGroup(
                choices = listOf(
                    Choice(false, stringResource(R.string.new_match_two_players)),
                    Choice(true, stringResource(R.string.new_match_two_teams))
                ),
                selected = state.hasTeams,
                onSelected = onTeamsChanged
            )
            Spacer(Modifier.height(12.dp))
            for (seat in state.seats) {
                if (state.hasTeams && !seat.isPartner) SectionTitle(stringResource(seat.teamTitle))
                NameField(
                    name = state.names[seat.ordinal],
                    onNameChanged = { onNameChanged(seat, it) },
                    label = stringResource(seat.label(state.hasTeams)),
                    imeAction = if (seat == state.seats.last()) ImeAction.Done else ImeAction.Next,
                    error = if (state.repeatsName(seat)) stringResource(R.string.new_match_same_name) else null
                )
                Spacer(Modifier.height(8.dp))
            }
            SectionTitle(stringResource(R.string.new_match_length))
            ChoiceGroup(
                choices = matchLengths.map { Choice(it, it.toString()) },
                selected = state.bestOf,
                onSelected = onLengthChanged
            )
            Text(
                text = stringResource(R.string.new_match_length_text, winsNeeded(state.bestOf)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, top = 8.dp)
            )
            Spacer(Modifier.height(32.dp))
            Button(
                onClick = onStart,
                enabled = state.canStart,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = ButtonDefaults.MediumContainerHeight)
            ) {
                Text(stringResource(R.string.new_match_start), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

private val NewMatchView.Seat.teamTitle: Int
    get() = if (this == NewMatchView.Seat.FIRST) R.string.new_match_first_team else R.string.new_match_second_team

private fun NewMatchView.Seat.label(hasTeams: Boolean): Int = when {
    isPartner -> R.string.new_match_partner
    hasTeams -> R.string.new_match_player
    this == NewMatchView.Seat.FIRST -> R.string.new_match_first
    else -> R.string.new_match_second
}

@Composable
private fun NameField(
    name: String,
    onNameChanged: (String) -> Unit,
    label: String,
    imeAction: ImeAction,
    error: String? = null
) {
    OutlinedTextField(
        value = name,
        onValueChange = onNameChanged,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = imeAction),
        keyboardActions = KeyboardActions.Default,
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview
@Composable
private fun NewMatchScreenPreview() {
    DilotiTheme {
        NewMatchScreen(NewMatchView.State(names = listOf("Kostas", "", "Maria", "")), {}, { _, _ -> }, {}, {}, {})
    }
}

@Preview
@Composable
private fun NewTeamMatchScreenPreview() {
    val state = NewMatchView.State(hasTeams = true, names = listOf("Kostas", "Eleni", "Maria", "Nikos"), bestOf = 3)
    DilotiTheme {
        NewMatchScreen(state, {}, { _, _ -> }, {}, {}, {})
    }
}
