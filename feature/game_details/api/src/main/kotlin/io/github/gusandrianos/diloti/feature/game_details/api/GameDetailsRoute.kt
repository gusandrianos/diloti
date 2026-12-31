package io.github.gusandrianos.diloti.feature.game_details.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class GameDetailsRoute(val matchId: Long, val gameId: Long) : NavKey
