package io.github.gusandrianos.diloti.feature.match.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.core.navigation.Navigator
import io.github.gusandrianos.diloti.feature.game_details.api.GameDetailsRoute
import io.github.gusandrianos.diloti.feature.match.api.MatchRoute
import io.github.gusandrianos.diloti.feature.match.impl.ui.MatchScreenRoute
import io.github.gusandrianos.diloti.feature.round_entry.api.RoundEntryRoute
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal class MatchEntry : FeatureEntry {
    override fun EntryProviderScope<NavKey>.register(navigator: Navigator) {
        entry<MatchRoute> { route ->
            MatchScreenRoute(
                matchViewModel = koinViewModel { parametersOf(route) },
                onAddRound = { navigator.open(RoundEntryRoute(route.matchId)) },
                onGamePressed = { navigator.open(GameDetailsRoute(route.matchId, it)) },
                onBackPressed = { navigator.close(route) }
            )
        }
    }
}
