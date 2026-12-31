package io.github.gusandrianos.diloti.core.game.testing

import io.github.gusandrianos.diloti.core.game.api.MatchRepository
import io.github.gusandrianos.diloti.core.game.api.RoundChange
import io.github.gusandrianos.diloti.core.game.api.model.Game
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.Player
import io.github.gusandrianos.diloti.core.game.api.model.Round
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.yield
import java.time.Instant

/** Keeps matches in memory. Set [refusal] to make every round change fail with it. */
class FakeMatchRepository : MatchRepository {
    private val matches = MutableStateFlow(emptyList<Match>())
    private var lastId = 0L
    var refusal: RoundChange? = null

    override fun observeMatches(): Flow<List<Match>> = matches

    override fun observeMatch(matchId: Long): Flow<Match?> = matches.map { all -> all.find { it.id == matchId } }

    override suspend fun createMatch(players: Pair<Player, Player>, bestOf: Int): Long {
        val match = Match(players, emptyList(), bestOf, Instant.EPOCH, id = ++lastId)
        matches.update { listOf(match) + it }
        return match.id
    }

    override suspend fun deleteMatch(matchId: Long) = matches.update { all -> all.filterNot { it.id == matchId } }

    override suspend fun saveRound(matchId: Long, round: Round): RoundChange = change(matchId) { games ->
        val current = games.lastOrNull()?.takeIf { it.inProgress || round.id != Round.NEW_ID }
            ?: Game(emptyList(), Instant.EPOCH, id = ++lastId)
        val rounds = if (round.id == Round.NEW_ID) {
            current.rounds + round.copy(id = ++lastId)
        } else {
            current.rounds.map { if (it.id == round.id) round else it }
        }
        games.filterNot { it.id == current.id } + current.copy(rounds = rounds)
    }

    override suspend fun deleteRound(matchId: Long, roundId: Long): RoundChange = change(matchId) { games ->
        games.map { game -> game.copy(rounds = game.rounds.filterNot { it.id == roundId }) }
            .filter { it.rounds.isNotEmpty() }
    }

    private suspend fun change(matchId: Long, change: (List<Game>) -> List<Game>): RoundChange {
        // Like the real one, finish after the caller has returned.
        yield()
        refusal?.let { return it }
        matches.update { all -> all.map { if (it.id == matchId) it.copy(games = change(it.games)) else it } }
        return RoundChange.DONE
    }
}
