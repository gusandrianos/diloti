package io.github.gusandrianos.diloti.feature.home.impl.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.gusandrianos.diloti.core.game.api.MatchRepository
import io.github.gusandrianos.diloti.core.ui.whileScreenVisible
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

internal class HomeViewModel(repository: MatchRepository) : ViewModel() {
    val state: StateFlow<HomeView.State> = repository.observeMatches()
        .map { HomeView.State(it) }
        .stateIn(viewModelScope, whileScreenVisible, HomeView.State())
}
