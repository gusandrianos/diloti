package io.github.gusandrianos.diloti.feature.game_details.api

import kotlinx.serialization.Serializable

@Serializable
data class GameDetailsRoute(val matchId: Long, val gameId: Long)
