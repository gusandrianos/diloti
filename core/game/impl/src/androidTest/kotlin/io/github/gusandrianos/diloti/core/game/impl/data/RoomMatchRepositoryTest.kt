package io.github.gusandrianos.diloti.core.game.impl.data

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.gusandrianos.diloti.core.game.api.RoundChange
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.Player
import io.github.gusandrianos.diloti.core.game.api.model.Score
import io.github.gusandrianos.diloti.core.game.api.model.Side
import io.github.gusandrianos.diloti.core.game.testing.firstSweeps
import io.github.gusandrianos.diloti.core.game.testing.secondSweeps
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock

@RunWith(AndroidJUnit4::class)
class RoomMatchRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private var database = open()
    private var repository = RoomMatchRepository(database, Clock.systemUTC())

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(FILE_NAME)
    }

    @Test
    fun matchAndRoundsSurviveReopeningTheDatabase() = runBlocking {
        val id = newMatch()
        val round = firstSweeps(firstXeris = 2, secondXeris = 1)
        repository.saveRound(id, round)
        database.close()
        database = open()
        repository = RoomMatchRepository(database, Clock.systemUTC())

        val match = match(id)
        assertEquals(Player("Kostas") to Player("Maria"), match.players)
        assertEquals(round, match.games.single().rounds.single().copy(id = 0))
    }

    @Test
    fun aNewGameStartsAfterAWinAndTheMatchLocksWhenItIsOver() = runBlocking {
        val id = newMatch(bestOf = 3)
        repeat(2) { assertEquals(RoundChange.DONE, repository.saveRound(id, firstSweeps(2))) }
        assertEquals(Side.FIRST, match(id).games.single().winner)
        assertNull(match(id).winner)
        assertEquals(RoundChange.DONE, repository.saveRound(id, firstSweeps(5)))
        assertEquals(listOf(2, 1), match(id).games.map { it.rounds.size })
        assertEquals(Side.FIRST, match(id).winner)
        assertEquals(RoundChange.LOCKED, repository.saveRound(id, firstSweeps()))
        assertEquals(2, match(id).games.size)
    }

    @Test
    fun editingKeepsRoundOrderAndRecalculatesTheScore() = runBlocking {
        val id = newMatch()
        repository.saveRound(id, firstSweeps())
        repository.saveRound(id, secondSweeps())
        val first = match(id).games.single().rounds.first()
        assertEquals(RoundChange.DONE, repository.saveRound(id, firstSweeps(firstXeris = 1, id = first.id)))
        val game = match(id).games.single()
        assertEquals(first.id, game.rounds.first().id)
        assertEquals(Score(21, 11), game.score)
    }

    @Test
    fun anEditThatEndsTheGameBeforeItsLastRoundIsRefused() = runBlocking {
        val id = newMatch()
        repository.saveRound(id, firstSweeps())
        repository.saveRound(id, secondSweeps())
        val before = match(id)
        val firstRound = before.games.single().rounds.first()
        assertEquals(RoundChange.ENDS_GAME_EARLY, repository.saveRound(id, firstSweeps(5, id = firstRound.id)))
        assertEquals(before, match(id))
    }

    @Test
    fun roundsOfEarlierGamesAreLocked() = runBlocking {
        val id = newMatch(bestOf = 3)
        repository.saveRound(id, firstSweeps(5))
        repository.saveRound(id, firstSweeps())
        val before = match(id)
        val old = before.games.first().rounds.single()
        assertEquals(RoundChange.LOCKED, repository.saveRound(id, secondSweeps(id = old.id)))
        assertEquals(RoundChange.LOCKED, repository.deleteRound(id, old.id))
        assertEquals(before, match(id))
    }

    @Test
    fun deletingTheOnlyRoundDeletesItsGameAndReopensThePreviousOne() = runBlocking {
        val id = newMatch(bestOf = 3)
        repository.saveRound(id, firstSweeps(5))
        repository.saveRound(id, firstSweeps())
        val last = match(id).games.last().rounds.single()
        assertEquals(RoundChange.DONE, repository.deleteRound(id, last.id))
        val match = match(id)
        assertTrue(match.canEdit(match.games.single()))
        assertEquals(RoundChange.DONE, repository.deleteRound(id, match.games.single().rounds.single().id))
        assertTrue(match(id).games.isEmpty())
    }

    @Test
    fun deletingAMatchRemovesItsGamesAndLeavesOtherMatches() = runBlocking {
        val deleted = newMatch()
        val kept = newMatch()
        repository.saveRound(deleted, firstSweeps())
        repository.saveRound(kept, firstSweeps())
        repository.deleteMatch(deleted)
        assertNull(repository.observeMatch(deleted).first())
        assertEquals(listOf(kept), repository.observeMatches().first().map { it.id })
        assertEquals(1, match(kept).games.size)
    }

    private fun open() = Room.databaseBuilder<DilotiDatabase>(context, FILE_NAME)
        .setDriver(AndroidSQLiteDriver())
        .build()

    private suspend fun newMatch(bestOf: Int = 1) =
        repository.createMatch(Player("Kostas") to Player("Maria"), bestOf)

    private suspend fun match(id: Long): Match = repository.observeMatch(id).first()!!

    private companion object {
        const val FILE_NAME = "test.db"
    }
}
