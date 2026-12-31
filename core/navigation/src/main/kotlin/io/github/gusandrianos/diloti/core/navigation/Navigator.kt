package io.github.gusandrianos.diloti.core.navigation

import androidx.navigation3.runtime.NavKey

/**
 * Changes the [backStack] that is on screen. Its first route is the home screen and always stays.
 *
 * A second tap during an animation is harmless: a route that is already on top is not opened again, and
 * closing a route that is gone does nothing.
 */
class Navigator(private val backStack: MutableList<NavKey>) {
    fun open(route: NavKey) {
        if (backStack.last() != route) backStack.add(route)
    }

    /** Closes [route] and everything opened from it. */
    fun close(route: NavKey) {
        val index = backStack.lastIndexOf(route)
        if (index > 0) repeat(backStack.size - index) { backStack.removeAt(backStack.lastIndex) }
    }

    /** Opens [new] so that going back skips [old]. */
    fun replace(old: NavKey, new: NavKey) {
        if (old !in backStack) return
        close(old)
        open(new)
    }
}
