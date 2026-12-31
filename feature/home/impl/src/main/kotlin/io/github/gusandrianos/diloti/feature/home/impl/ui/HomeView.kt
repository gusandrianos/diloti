package io.github.gusandrianos.diloti.feature.home.impl.ui

import io.github.gusandrianos.diloti.core.game.api.model.Match

internal class HomeView {
    /** [matches] is null until the stored matches are loaded. */
    data class State(
        val matches: List<Match>? = null
    ) {
        val inProgress = matches.orEmpty().filter { it.inProgress }
        val finished = matches.orEmpty().filterNot { it.inProgress }
    }
}
