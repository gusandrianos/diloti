package io.github.gusandrianos.diloti.feature.game_details.impl.ui

import io.github.gusandrianos.diloti.core.game.api.model.Game
import io.github.gusandrianos.diloti.core.game.api.model.Match

internal class GameDetailsView {
    /** [game] is null while loading, and after its last round is deleted, when [isGone] is true. */
    data class State(
        val match: Match? = null,
        val game: Game? = null,
        val isGone: Boolean = false
    ) {
        val canEdit: Boolean = game != null && match?.canEdit(game) == true
        val number: Int = match?.games.orEmpty().indexOf(game) + 1
    }
}
