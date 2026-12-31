package io.github.gusandrianos.diloti.core.game.api

import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.Player
import io.github.gusandrianos.diloti.core.game.api.model.Round
import kotlinx.coroutines.flow.Flow

interface MatchRepository {
    /** All matches, newest first. */
    fun observeMatches(): Flow<List<Match>>

    /** Emits null when the match does not exist. */
    fun observeMatch(matchId: Long): Flow<Match?>

    suspend fun createMatch(players: Pair<Player, Player>, bestOf: Int): Long

    suspend fun deleteMatch(matchId: Long)

    /** Adds a new round to the current game, starting one if needed, or updates a stored round. */
    suspend fun saveRound(matchId: Long, round: Round): RoundChange

    /** Deletes a round, and its game when no other rounds are left. */
    suspend fun deleteRound(matchId: Long, roundId: Long): RoundChange
}

enum class RoundChange {
    DONE,

    /** The match is over, or the round is missing or belongs to an earlier game. */
    LOCKED,

    /** The change would make an earlier round win the game while later rounds exist. */
    ENDS_GAME_EARLY,
}
