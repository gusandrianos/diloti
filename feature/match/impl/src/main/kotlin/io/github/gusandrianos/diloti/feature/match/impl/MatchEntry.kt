package io.github.gusandrianos.diloti.feature.match.impl

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.feature.game_details.api.GameDetailsRoute
import io.github.gusandrianos.diloti.feature.match.api.MatchRoute
import io.github.gusandrianos.diloti.feature.match.impl.ui.MatchScreenRoute
import io.github.gusandrianos.diloti.feature.round_entry.api.RoundEntryRoute

internal class MatchEntry : FeatureEntry {
    override fun NavGraphBuilder.register(navController: NavController) {
        composable<MatchRoute> { entry ->
            val matchId = entry.toRoute<MatchRoute>().matchId
            MatchScreenRoute(
                onAddRound = { navController.navigate(RoundEntryRoute(matchId)) { launchSingleTop = true } },
                onGamePressed = { navController.navigate(GameDetailsRoute(matchId, it)) { launchSingleTop = true } },
                onBackPressed = { navController.popBackStack<MatchRoute>(inclusive = true) }
            )
        }
    }
}
