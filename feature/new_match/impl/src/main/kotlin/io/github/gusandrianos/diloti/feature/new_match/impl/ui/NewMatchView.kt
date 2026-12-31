package io.github.gusandrianos.diloti.feature.new_match.impl.ui

import io.github.gusandrianos.diloti.core.game.api.model.Team
import io.github.gusandrianos.diloti.core.game.api.model.areValidNames
import java.io.Serializable

internal class NewMatchView {
    /**
     * [names] always has a place for all four people, see [Seat]. The partners are ignored without teams.
     * Serializable so that it can be restored after Android stops the app in the background.
     */
    data class State(
        val hasTeams: Boolean = false,
        val names: List<String> = Seat.entries.map { "" },
        val bestOf: Int = 1,
    ) : Serializable {
        val seats: List<Seat> get() = Seat.entries.filter { hasTeams || !it.isPartner }
        val canStart: Boolean get() = areValidNames(seats.map { nameOf(it) })
        val teams: Pair<Team, Team>
            get() = Team(nameOf(Seat.FIRST), partnerOf(Seat.FIRST_PARTNER)) to
                Team(nameOf(Seat.SECOND), partnerOf(Seat.SECOND_PARTNER))

        fun nameOf(seat: Seat): String = names[seat.ordinal].trim()

        fun withName(seat: Seat, name: String) =
            copy(names = names.mapIndexed { index, old -> if (index == seat.ordinal) name else old })

        /** True for the later of two seats with the same name, where the message is shown. */
        fun repeatsName(seat: Seat): Boolean = nameOf(seat).isNotEmpty() &&
            seats.takeWhile { it != seat }.any { nameOf(it).equals(nameOf(seat), ignoreCase = true) }

        private fun partnerOf(seat: Seat): String? = if (hasTeams) nameOf(seat) else null

        private companion object {
            private const val serialVersionUID = 1L
        }
    }

    /** The people at the table, in the order the form asks for them. */
    enum class Seat(val isPartner: Boolean) {
        FIRST(false),
        FIRST_PARTNER(true),
        SECOND(false),
        SECOND_PARTNER(true),
    }
}
