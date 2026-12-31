package io.github.gusandrianos.diloti.feature.round_entry.api

import androidx.navigation3.runtime.NavKey
import io.github.gusandrianos.diloti.core.game.api.model.Round
import kotlinx.serialization.Serializable

/** Adds a round to the current game, or edits [roundId] when it is set. */
@Serializable
data class RoundEntryRoute(val matchId: Long, val roundId: Long = Round.NEW_ID) : NavKey
