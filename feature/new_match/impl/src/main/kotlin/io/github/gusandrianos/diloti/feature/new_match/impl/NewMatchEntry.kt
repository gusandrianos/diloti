package io.github.gusandrianos.diloti.feature.new_match.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.core.navigation.Navigator
import io.github.gusandrianos.diloti.feature.match.api.MatchRoute
import io.github.gusandrianos.diloti.feature.new_match.api.NewMatchRoute
import io.github.gusandrianos.diloti.feature.new_match.impl.ui.NewMatchScreenRoute

internal class NewMatchEntry : FeatureEntry {
    override fun EntryProviderScope<NavKey>.register(navigator: Navigator) {
        entry<NewMatchRoute> {
            NewMatchScreenRoute(
                onMatchCreated = { navigator.replace(NewMatchRoute, MatchRoute(it)) },
                onBackPressed = { navigator.close(NewMatchRoute) }
            )
        }
    }
}
