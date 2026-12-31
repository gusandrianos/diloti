package io.github.gusandrianos.diloti.feature.round_entry.impl.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import io.github.gusandrianos.diloti.core.game.api.MatchRepository
import io.github.gusandrianos.diloti.core.game.api.RoundChange
import io.github.gusandrianos.diloti.core.game.api.model.Round
import io.github.gusandrianos.diloti.core.game.api.model.Score
import io.github.gusandrianos.diloti.feature.round_entry.api.RoundEntryRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class RoundEntryViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: MatchRepository
) : ViewModel() {
    private val route = savedStateHandle.toRoute<RoundEntryRoute>()
    private val isEditing = route.roundId != Round.NEW_ID
    private var isWriting = false

    private val _state = MutableStateFlow(RoundEntryView.State(isEditing = isEditing))
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch { load() }
    }

    fun onDraftChanged(draft: RoundDraft) {
        savedStateHandle[DRAFT_KEY] = draft
        _state.update { it.copy(draft = draft, error = null) }
    }

    fun onSave() {
        val round = state.value.draft.toRound(route.roundId) ?: return
        write { repository.saveRound(route.matchId, round) }
    }

    fun onDelete() = write { repository.deleteRound(route.matchId, route.roundId) }

    private suspend fun load() {
        val match = repository.observeMatch(route.matchId).first()
        val game = if (isEditing) match?.games?.lastOrNull() else match?.currentGame
        val rounds = game?.rounds.orEmpty()
        val index = rounds.indexOfFirst { it.id == route.roundId }
        if (match == null || isEditing && index == -1) {
            _state.update { it.copy(isClosed = true) }
            return
        }
        val draft = savedStateHandle[DRAFT_KEY] ?: rounds.getOrNull(index)?.let(RoundDraft::from) ?: RoundDraft()
        _state.update {
            it.copy(
                match = match,
                roundNumber = if (isEditing) index + 1 else rounds.size + 1,
                otherRounds = rounds.filterNot { round -> round.id == route.roundId }
                    .fold(Score()) { total, round -> total + round.score },
                draft = draft
            )
        }
    }

    /** Ignores taps while a change is being stored, so a double tap cannot add the round twice. */
    private fun write(change: suspend () -> RoundChange) {
        if (isWriting) return
        isWriting = true
        viewModelScope.launch {
            val result = change()
            if (result == RoundChange.DONE) {
                _state.update { it.copy(isClosed = true) }
            } else {
                // Accept the next save before showing the error that invites it.
                isWriting = false
                _state.update { it.copy(error = result) }
            }
        }
    }

    private companion object {
        const val DRAFT_KEY = "draft"
    }
}
