package io.github.gusandrianos.diloti.feature.match.impl.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import io.github.gusandrianos.diloti.core.game.api.MatchRepository
import io.github.gusandrianos.diloti.core.ui.whileScreenVisible
import io.github.gusandrianos.diloti.feature.match.api.MatchRoute
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class MatchViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MatchRepository
) : ViewModel() {
    private val matchId = savedStateHandle.toRoute<MatchRoute>().matchId

    val state: StateFlow<MatchView.State> = repository.observeMatch(matchId)
        .map { MatchView.State(it, isGone = it == null) }
        .stateIn(viewModelScope, whileScreenVisible, MatchView.State())

    fun onDelete() {
        viewModelScope.launch { repository.deleteMatch(matchId) }
    }
}
