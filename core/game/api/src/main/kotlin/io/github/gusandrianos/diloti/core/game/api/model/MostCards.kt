package io.github.gusandrianos.diloti.core.game.api.model

/** Who captured more cards. At 26 cards each the cards are split and nobody scores them. */
enum class MostCards(val side: Side?) {
    FIRST(Side.FIRST),
    SPLIT(null),
    SECOND(Side.SECOND),
}
