package io.github.gusandrianos.diloti.feature.new_match.impl

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.feature.match.api.MatchRoute
import io.github.gusandrianos.diloti.feature.new_match.api.NewMatchRoute
import io.github.gusandrianos.diloti.feature.new_match.impl.ui.NewMatchScreenRoute

internal class NewMatchEntry : FeatureEntry {
    override fun NavGraphBuilder.register(navController: NavController) {
        composable<NewMatchRoute> {
            NewMatchScreenRoute(
                onMatchCreated = {
                    navController.navigate(MatchRoute(it)) {
                        popUpTo<NewMatchRoute> { inclusive = true }
                    }
                },
                onBackPressed = { navController.popBackStack<NewMatchRoute>(inclusive = true) }
            )
        }
    }
}
