package io.github.gusandrianos.diloti.feature.game_details.impl

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.feature.game_details.api.GameDetailsRoute
import io.github.gusandrianos.diloti.feature.game_details.impl.ui.GameDetailsScreenRoute
import io.github.gusandrianos.diloti.feature.round_entry.api.RoundEntryRoute

internal class GameDetailsEntry : FeatureEntry {
    override fun NavGraphBuilder.register(navController: NavController) {
        composable<GameDetailsRoute> { entry ->
            val matchId = entry.toRoute<GameDetailsRoute>().matchId
            GameDetailsScreenRoute(
                onRoundPressed = { navController.navigate(RoundEntryRoute(matchId, it)) { launchSingleTop = true } },
                onBackPressed = { navController.popBackStack<GameDetailsRoute>(inclusive = true) }
            )
        }
    }
}
