package io.github.gusandrianos.diloti.core.game.impl.data

import androidx.room3.withWriteTransaction
import io.github.gusandrianos.diloti.core.game.api.MatchRepository
import io.github.gusandrianos.diloti.core.game.api.RoundChange
import io.github.gusandrianos.diloti.core.game.api.model.Game
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.Round
import io.github.gusandrianos.diloti.core.game.api.model.Team
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.util.UUID

internal class RoomMatchRepository(
    private val database: DilotiDatabase,
    private val clock: Clock,
) : MatchRepository {
    private val dao = database.matchDao()

    override fun observeMatches(): Flow<List<Match>> =
        dao.observeMatches().map { matches -> matches.map { it.toDomain() } }

    override fun observeMatch(matchId: Long): Flow<Match?> = dao.observeMatch(matchId).map { it?.toDomain() }

    override suspend fun createMatch(teams: Pair<Team, Team>, bestOf: Int): Long {
        val now = clock.millis()
        return dao.insertMatch(
            MatchEntity(
                firstPlayer = teams.first.player,
                secondPlayer = teams.second.player,
                firstPartner = teams.first.partner,
                secondPartner = teams.second.partner,
                bestOf = bestOf,
                createdOn = now,
                updatedOn = now,
                uid = UUID.randomUUID().toString(),
            )
        )
    }

    override suspend fun deleteMatch(matchId: Long) = dao.deleteMatch(matchId)

    override suspend fun saveRound(matchId: Long, round: Round): RoundChange = database.withWriteTransaction {
        val match = dao.getMatch(matchId)?.toDomain()
        when {
            match == null -> RoundChange.LOCKED
            round.id == Round.NEW_ID -> addRound(match, round)
            else -> changeRounds(match, round.id, { rounds -> rounds.map { if (it.id == round.id) round else it } }) {
                dao.updateRound(round.toEntity(it.id))
            }
        }
    }

    override suspend fun deleteRound(matchId: Long, roundId: Long): RoundChange = database.withWriteTransaction {
        val match = dao.getMatch(matchId)?.toDomain()
        if (match == null) {
            RoundChange.LOCKED
        } else {
            changeRounds(match, roundId, { rounds -> rounds.filterNot { it.id == roundId } }) { game ->
                if (game.rounds.size == 1) dao.deleteGame(game.id) else dao.deleteRound(roundId)
            }
        }
    }

    private suspend fun addRound(match: Match, round: Round): RoundChange {
        if (!match.inProgress) return RoundChange.LOCKED
        val gameId = match.currentGame?.id
            ?: dao.insertGame(GameEntity(matchId = match.id, playedOn = clock.millis()))
        dao.insertRound(round.toEntity(gameId))
        dao.setUpdatedOn(match.id, clock.millis())
        return RoundChange.DONE
    }

    /** Runs [write] on the editable game holding [roundId] if the rounds after [change] are possible. */
    private suspend fun changeRounds(
        match: Match,
        roundId: Long,
        change: (List<Round>) -> List<Round>,
        write: suspend (Game) -> Unit,
    ): RoundChange {
        val game = match.games.lastOrNull()?.takeIf { game -> game.rounds.any { it.id == roundId } }
        return when {
            game == null -> RoundChange.LOCKED
            game.copy(rounds = change(game.rounds)).continuesAfterWin -> RoundChange.ENDS_GAME_EARLY
            else -> {
                write(game)
                dao.setUpdatedOn(match.id, clock.millis())
                RoundChange.DONE
            }
        }
    }
}
