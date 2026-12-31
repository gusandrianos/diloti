package io.github.gusandrianos.diloti.feature.new_match.impl

import io.github.gusandrianos.diloti.feature.new_match.impl.ui.NewMatchView.State
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NewMatchStateTest {
    @Test
    fun `both names are required and must differ`() {
        assertFalse(State().canStart)
        assertFalse(State().hasSameNames)
        assertFalse(State("Kostas", " ").canStart)
        assertFalse(State("Kostas", " kostas ").canStart)
        assertTrue(State("Kostas", " kostas ").hasSameNames)
        assertTrue(State("Kostas", "Maria").canStart)
    }
}
