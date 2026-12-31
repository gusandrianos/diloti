package io.github.gusandrianos.diloti.core.navigation

import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigatorTest {
    private data class Route(val name: String) : NavKey

    private val home = Route("home")
    private val match = Route("match")
    private val round = Route("round")
    private val stack = mutableListOf<NavKey>(home)
    private val navigator = Navigator(stack)

    @Test
    fun `double taps open and close once`() {
        repeat(2) { navigator.open(match) }
        repeat(2) { navigator.open(round) }
        assertEquals(listOf(home, match, round), stack)
        repeat(2) { navigator.close(round) }
        assertEquals(listOf(home, match), stack)
    }

    @Test
    fun `closing a screen closes what it opened and never the home screen`() {
        navigator.open(match)
        navigator.open(round)
        navigator.close(match)
        navigator.close(home)
        assertEquals(listOf(home), stack)
    }

    @Test
    fun `replacing skips the old screen and works once`() {
        navigator.open(round)
        repeat(2) { navigator.replace(round, match) }
        assertEquals(listOf(home, match), stack)
    }
}
