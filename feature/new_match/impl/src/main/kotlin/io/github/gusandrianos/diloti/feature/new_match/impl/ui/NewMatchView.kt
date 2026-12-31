package io.github.gusandrianos.diloti.feature.new_match.impl.ui

import io.github.gusandrianos.diloti.core.game.api.model.isSameName
import java.io.Serializable

internal class NewMatchView {
    /** Serializable so that it can be restored after Android stops the app in the background. */
    data class State(
        val firstName: String = "",
        val secondName: String = "",
        val bestOf: Int = 1,
    ) : Serializable {
        val hasSameNames: Boolean
            get() = firstName.isNotBlank() && isSameName(firstName, secondName)
        val canStart: Boolean
            get() = firstName.isNotBlank() && secondName.isNotBlank() && !hasSameNames

        private companion object {
            private const val serialVersionUID = 1L
        }
    }
}
