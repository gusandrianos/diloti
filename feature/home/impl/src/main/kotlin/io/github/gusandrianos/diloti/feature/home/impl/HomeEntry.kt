package io.github.gusandrianos.diloti.feature.home.impl

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.feature.home.api.HomeRoute
import io.github.gusandrianos.diloti.feature.home.impl.ui.HomeScreenRoute
import io.github.gusandrianos.diloti.feature.match.api.MatchRoute
import io.github.gusandrianos.diloti.feature.new_match.api.NewMatchRoute

internal class HomeEntry : FeatureEntry {
    override fun NavGraphBuilder.register(navController: NavController) {
        composable<HomeRoute> {
            HomeScreenRoute(
                onNewMatch = { navController.navigate(NewMatchRoute) { launchSingleTop = true } },
                onMatchPressed = { navController.navigate(MatchRoute(it)) { launchSingleTop = true } }
            )
        }
    }
}
