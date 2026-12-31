package io.github.gusandrianos.diloti.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

/**
 * Adds the screens of one feature to the app. Each implementation binds one in its Koin module, and the
 * app registers all of them, so features only need to know each other's routes.
 */
interface FeatureEntry {
    fun EntryProviderScope<NavKey>.register(navigator: Navigator)
}
