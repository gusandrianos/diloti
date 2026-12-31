package io.github.gusandrianos.diloti.feature.match.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class MatchRoute(val matchId: Long) : NavKey
