package io.github.gusandrianos.diloti.feature.new_match.impl.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.gusandrianos.diloti.core.game.api.MatchRepository
import io.github.gusandrianos.diloti.core.game.api.model.MAX_NAME_LENGTH
import io.github.gusandrianos.diloti.core.game.api.model.Player
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class NewMatchViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: MatchRepository
) : ViewModel() {
    val state: StateFlow<NewMatchView.State> = savedStateHandle.getStateFlow(STATE_KEY, NewMatchView.State())

    private val _createdMatchId = MutableStateFlow<Long?>(null)
    val createdMatchId = _createdMatchId.asStateFlow()
    private var isCreating = false

    fun onFirstNameChanged(name: String) = update(state.value.copy(firstName = name.take(MAX_NAME_LENGTH)))

    fun onSecondNameChanged(name: String) = update(state.value.copy(secondName = name.take(MAX_NAME_LENGTH)))

    fun onLengthChanged(bestOf: Int) = update(state.value.copy(bestOf = bestOf))

    fun onStart() {
        val match = state.value
        if (!match.canStart || isCreating) return
        isCreating = true
        viewModelScope.launch {
            val players = Player(match.firstName.trim()) to Player(match.secondName.trim())
            _createdMatchId.value = repository.createMatch(players, match.bestOf)
        }
    }

    private fun update(state: NewMatchView.State) {
        savedStateHandle[STATE_KEY] = state
    }

    private companion object {
        const val STATE_KEY = "state"
    }
}
