package io.github.gusandrianos.diloti.feature.new_match.impl

import io.github.gusandrianos.diloti.core.game.api.model.Team
import io.github.gusandrianos.diloti.feature.new_match.impl.ui.NewMatchView.Seat
import io.github.gusandrianos.diloti.feature.new_match.impl.ui.NewMatchView.State
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NewMatchStateTest {
    @Test
    fun `both names are required and must differ`() {
        assertFalse(State().canStart)
        assertFalse(names("Kostas", "", " ", "").canStart)
        val same = names("Kostas", "", " kostas ", "")
        assertFalse(same.canStart)
        assertEquals(listOf(Seat.SECOND), same.seats.filter { same.repeatsName(it) })
        assertTrue(names("Kostas", "", "Maria", "").canStart)
    }

    @Test
    fun `teams need four different names`() {
        assertFalse(names("Kostas", "", "Maria", "").copy(hasTeams = true).canStart)
        assertFalse(names("Kostas", "Eleni", "Maria", "eleni").copy(hasTeams = true).canStart)
        val teams = names("Kostas", " Eleni ", "Maria", "Nikos").copy(hasTeams = true)
        assertTrue(teams.canStart)
        assertEquals(Team("Kostas", "Eleni") to Team("Maria", "Nikos"), teams.teams)
    }

    @Test
    fun `partners typed before switching to two players are ignored`() {
        val state = names("Kostas", "Maria", "Maria", "")
        assertTrue(state.canStart)
        assertEquals(Team("Kostas") to Team("Maria"), state.teams)
    }

    private fun names(vararg names: String) = State(names = names.toList())
}
