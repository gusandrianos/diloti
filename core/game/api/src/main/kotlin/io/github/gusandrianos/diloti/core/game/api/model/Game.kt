package io.github.gusandrianos.diloti.core.game.api.model

import java.time.Instant

const val TARGET_SCORE = 61

data class Game(
    val rounds: List<Round>,
    val playedOn: Instant,
    val id: Long = 0,
) {
    private val runningScores = rounds.runningFold(Score()) { total, round -> total + round.score }.drop(1)
    private val decidingRound = runningScores.indexOfFirst { it.isDecisive }

    val score: Score = runningScores.lastOrNull() ?: Score()

    /** The higher score once somebody reaches the target. A tie at or above it needs another round. */
    val winner: Side? = runningScores.getOrNull(decidingRound)?.leader
    val inProgress: Boolean = winner == null

    /** True when a round comes after the one that won the game, which cannot happen at the table. */
    val continuesAfterWin: Boolean = decidingRound != -1 && decidingRound < rounds.lastIndex

    private val Score.isDecisive get() = leader != null && maxOf(first, second) >= TARGET_SCORE
}
