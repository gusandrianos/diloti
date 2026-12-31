package io.github.gusandrianos.diloti.feature.home.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.core.navigation.Navigator
import io.github.gusandrianos.diloti.feature.home.api.HomeRoute
import io.github.gusandrianos.diloti.feature.home.impl.ui.HomeScreenRoute
import io.github.gusandrianos.diloti.feature.match.api.MatchRoute
import io.github.gusandrianos.diloti.feature.new_match.api.NewMatchRoute

internal class HomeEntry : FeatureEntry {
    override fun EntryProviderScope<NavKey>.register(navigator: Navigator) {
        entry<HomeRoute> {
            HomeScreenRoute(
                onNewMatch = { navigator.open(NewMatchRoute) },
                onMatchPressed = { navigator.open(MatchRoute(it)) }
            )
        }
    }
}
