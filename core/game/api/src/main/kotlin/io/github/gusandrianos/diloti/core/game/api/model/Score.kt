package io.github.gusandrianos.diloti.core.game.api.model

data class Score(val first: Int = 0, val second: Int = 0) {
    val leader: Side?
        get() = when {
            first > second -> Side.FIRST
            second > first -> Side.SECOND
            else -> null
        }

    operator fun get(side: Side): Int = when (side) {
        Side.FIRST -> first
        Side.SECOND -> second
    }

    operator fun plus(other: Score) = Score(first + other.first, second + other.second)

    companion object {
        fun of(side: Side, points: Int): Score = when (side) {
            Side.FIRST -> Score(first = points)
            Side.SECOND -> Score(second = points)
        }
    }
}
