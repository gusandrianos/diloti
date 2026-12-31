package io.github.gusandrianos.diloti.core.game.api.model

import java.time.Instant

/** More than half of the games. */
fun winsNeeded(bestOf: Int): Int = bestOf / 2 + 1

/** A best of [bestOf] series between two sides. [games] are in the order they were played. */
data class Match(
    val players: Pair<Player, Player>,
    val games: List<Game>,
    val bestOf: Int,
    val createdOn: Instant,
    val id: Long = 0,
) {
    val gamesWon: Score = games.mapNotNull { it.winner }.fold(Score()) { total, side -> total + Score.of(side, 1) }
    val winner: Side? = gamesWon.leader?.takeIf { gamesWon[it] >= winsNeeded(bestOf) }
    val inProgress: Boolean = winner == null
    val currentGame: Game? = games.lastOrNull()?.takeIf { it.inProgress }

    /** False for a record that could not have been played, such as a game after the match was won. */
    val isPossible: Boolean
        get() {
            val earlier = games.dropLast(1)
            return games.none { it.rounds.isEmpty() || it.continuesAfterWin } &&
                earlier.none { it.inProgress } &&
                (games.isEmpty() || copy(games = earlier).inProgress)
        }

    fun player(side: Side): Player = when (side) {
        Side.FIRST -> players.first
        Side.SECOND -> players.second
    }

    /** Earlier games are history: changing one could undo a result that later games depend on. */
    fun canEdit(game: Game): Boolean = game.id == games.lastOrNull()?.id
}
