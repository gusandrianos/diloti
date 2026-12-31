package io.github.gusandrianos.diloti.feature.game_details.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.core.navigation.Navigator
import io.github.gusandrianos.diloti.feature.game_details.api.GameDetailsRoute
import io.github.gusandrianos.diloti.feature.game_details.impl.ui.GameDetailsScreenRoute
import io.github.gusandrianos.diloti.feature.round_entry.api.RoundEntryRoute
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal class GameDetailsEntry : FeatureEntry {
    override fun EntryProviderScope<NavKey>.register(navigator: Navigator) {
        entry<GameDetailsRoute> { route ->
            GameDetailsScreenRoute(
                gameDetailsViewModel = koinViewModel { parametersOf(route) },
                onRoundPressed = { navigator.open(RoundEntryRoute(route.matchId, it)) },
                onBackPressed = { navigator.close(route) }
            )
        }
    }
}
