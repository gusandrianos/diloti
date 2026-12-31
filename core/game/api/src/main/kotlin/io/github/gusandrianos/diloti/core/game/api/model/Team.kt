package io.github.gusandrianos.diloti.core.game.api.model

/** One side of a match: a player, joined by a partner in a four player game. They score as one. */
data class Team(val player: String, val partner: String? = null) {
    val members: List<String> get() = listOfNotNull(player, partner)
    val name: String get() = members.joinToString(" & ")
}
