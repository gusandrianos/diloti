package io.github.gusandrianos.diloti.core.game.impl.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
internal interface MatchDao {
    @Transaction
    @Query("SELECT * FROM matches ORDER BY createdOn DESC, id DESC")
    fun observeMatches(): Flow<List<MatchWithGames>>

    @Transaction
    @Query("SELECT * FROM matches ORDER BY createdOn, id")
    suspend fun getMatches(): List<MatchWithGames>

    @Query("SELECT * FROM matches WHERE uid = :uid")
    suspend fun findMatch(uid: String): MatchEntity?

    @Transaction
    @Query("SELECT * FROM matches WHERE id = :matchId")
    fun observeMatch(matchId: Long): Flow<MatchWithGames?>

    @Transaction
    @Query("SELECT * FROM matches WHERE id = :matchId")
    suspend fun getMatch(matchId: Long): MatchWithGames?

    @Insert
    suspend fun insertMatch(match: MatchEntity): Long

    @Insert
    suspend fun insertGame(game: GameEntity): Long

    @Insert
    suspend fun insertRound(round: RoundEntity): Long

    @Update
    suspend fun updateRound(round: RoundEntity)

    @Query("UPDATE matches SET updatedOn = :updatedOn WHERE id = :matchId")
    suspend fun setUpdatedOn(matchId: Long, updatedOn: Long)

    @Query("DELETE FROM matches WHERE id = :matchId")
    suspend fun deleteMatch(matchId: Long)

    @Query("DELETE FROM games WHERE id = :gameId")
    suspend fun deleteGame(gameId: Long)

    @Query("DELETE FROM rounds WHERE id = :roundId")
    suspend fun deleteRound(roundId: Long)
}
