package io.github.gusandrianos.diloti.feature.round_entry.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.core.navigation.Navigator
import io.github.gusandrianos.diloti.feature.round_entry.api.RoundEntryRoute
import io.github.gusandrianos.diloti.feature.round_entry.impl.ui.RoundEntryScreenRoute
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal class RoundEntryEntry : FeatureEntry {
    override fun EntryProviderScope<NavKey>.register(navigator: Navigator) {
        entry<RoundEntryRoute> { route ->
            RoundEntryScreenRoute(
                roundEntryViewModel = koinViewModel { parametersOf(route) },
                onClose = { navigator.close(route) }
            )
        }
    }
}
