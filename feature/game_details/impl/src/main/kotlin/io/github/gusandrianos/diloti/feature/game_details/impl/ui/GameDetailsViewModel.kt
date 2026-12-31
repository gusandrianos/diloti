package io.github.gusandrianos.diloti.feature.game_details.impl.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.gusandrianos.diloti.core.game.api.MatchRepository
import io.github.gusandrianos.diloti.core.ui.whileScreenVisible
import io.github.gusandrianos.diloti.feature.game_details.api.GameDetailsRoute
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

internal class GameDetailsViewModel(
    route: GameDetailsRoute,
    repository: MatchRepository
) : ViewModel() {
    val state: StateFlow<GameDetailsView.State> = repository.observeMatch(route.matchId)
        .map { match ->
            val game = match?.games?.find { it.id == route.gameId }
            GameDetailsView.State(match, game, isGone = game == null)
        }
        .stateIn(viewModelScope, whileScreenVisible, GameDetailsView.State())
}
