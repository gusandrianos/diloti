package io.github.gusandrianos.diloti.feature.round_entry.impl

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.feature.round_entry.api.RoundEntryRoute
import io.github.gusandrianos.diloti.feature.round_entry.impl.ui.RoundEntryScreenRoute

internal class RoundEntryEntry : FeatureEntry {
    override fun NavGraphBuilder.register(navController: NavController) {
        composable<RoundEntryRoute> {
            RoundEntryScreenRoute(
                onClose = { navController.popBackStack<RoundEntryRoute>(inclusive = true) }
            )
        }
    }
}
