package io.github.gusandrianos.diloti.feature.match.impl.ui

import io.github.gusandrianos.diloti.core.game.api.model.Match

internal class MatchView {
    /** [match] is null while loading, and after the match is deleted, when [isGone] is true. */
    data class State(
        val match: Match? = null,
        val isGone: Boolean = false
    )
}
