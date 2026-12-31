package io.github.gusandrianos.diloti.core.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder

/**
 * Adds the screens of one feature to the app. Each implementation binds one in its Koin module, and the
 * app registers all of them, so features only need to know each other's routes.
 *
 * Screens close by popping their own route, so a second tap during the exit animation finds nothing to
 * pop and leaves the screen underneath in place.
 */
interface FeatureEntry {
    fun NavGraphBuilder.register(navController: NavController)
}
