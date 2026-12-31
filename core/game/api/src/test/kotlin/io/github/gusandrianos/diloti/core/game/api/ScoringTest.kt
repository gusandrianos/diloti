package io.github.gusandrianos.diloti.core.game.api

import io.github.gusandrianos.diloti.core.game.api.model.Game
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.MostCards
import io.github.gusandrianos.diloti.core.game.api.model.Player
import io.github.gusandrianos.diloti.core.game.api.model.Round
import io.github.gusandrianos.diloti.core.game.api.model.Score
import io.github.gusandrianos.diloti.core.game.api.model.Side
import io.github.gusandrianos.diloti.core.game.api.model.scoreOf
import io.github.gusandrianos.diloti.core.game.testing.firstSweeps
import io.github.gusandrianos.diloti.core.game.testing.secondSweeps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class ScoringTest {
    @Test
    fun `each item scores its own points`() {
        assertEquals(Score(4, 0), scoreOf(MostCards.FIRST, null, null, null, 0, 0))
        assertEquals(Score(0, 2), scoreOf(null, Side.SECOND, null, null, 0, 0))
        assertEquals(Score(1, 0), scoreOf(null, null, Side.FIRST, null, 0, 0))
        assertEquals(Score(3, 1), scoreOf(null, null, null, 3, 0, 0))
        assertEquals(Score(20, 10), scoreOf(null, null, null, null, 2, 1))
    }

    @Test
    fun `a round shares eleven points and split cards remove four`() {
        val rounds = MostCards.entries.flatMap { cards ->
            Side.entries.flatMap { ten -> Side.entries.flatMap { two -> (0..4).map { Round(cards, ten, two, it) } } }
        }
        for (round in rounds) {
            val expected = if (round.mostCards == MostCards.SPLIT) 7 else 11
            assertEquals(expected, round.score.first + round.score.second)
        }
    }

    @Test
    fun `impossible rounds are rejected`() {
        assertThrows(IllegalArgumentException::class.java) { firstSweeps().copy(firstAces = 5) }
        assertThrows(IllegalArgumentException::class.java) { firstSweeps(firstXeris = -1) }
        assertThrows(IllegalArgumentException::class.java) { firstSweeps(firstXeris = 13, secondXeris = 12) }
    }

    @Test
    fun `game is won at 61 and stays open at 60`() {
        val sixty = Round(MostCards.SPLIT, Side.SECOND, Side.SECOND, firstAces = 0, firstXeris = 6)
        val sixtyOne = sixty.copy(goodTwo = Side.FIRST)
        assertEquals(60, game(sixty).score.first)
        assertNull(game(sixty).winner)
        assertEquals(61, game(sixtyOne).score.first)
        assertEquals(Side.FIRST, game(sixtyOne).winner)
    }

    @Test
    fun `higher score wins when both pass 61 in the same round`() {
        val game = game(firstSweeps(firstXeris = 6, secondXeris = 7))
        assertEquals(Score(71, 70), game.score)
        assertEquals(Side.FIRST, game.winner)
    }

    @Test
    fun `a tie at 61 or more needs another round`() {
        val tied = listOf(firstSweeps(4, 5), secondSweeps(1, 0))
        assertEquals(Score(61, 61), game(*tied.toTypedArray()).score)
        assertTrue(game(*tied.toTypedArray()).inProgress)
        val decided = game(*tied.toTypedArray(), secondSweeps())
        assertEquals(Side.SECOND, decided.winner)
        assertFalse(decided.continuesAfterWin)
    }

    @Test
    fun `rounds after a win are detected and do not change the winner`() {
        val game = game(firstSweeps(5), secondSweeps(0, 9))
        assertTrue(game.continuesAfterWin)
        assertEquals(Side.FIRST, game.winner)
    }

    @Test
    fun `a game counts for its winner only`() {
        val match = match(3, game(firstSweeps(6, 7)))
        assertEquals(Score(1, 0), match.gamesWon)
        assertTrue(match.inProgress)
        assertNull(match.currentGame)
    }

    @Test
    fun `match needs more than half of the games`() {
        val first = game(firstSweeps(5))
        val second = game(secondSweeps(0, 5))
        assertEquals(Side.FIRST, match(1, first).winner)
        assertNull(match(3, first, second).winner)
        assertEquals(Side.SECOND, match(3, first, second, second).winner)
        assertNull(match(5, first, first).winner)
        assertEquals(Side.FIRST, match(5, first, first, first).winner)
    }

    private fun game(vararg rounds: Round) = Game(rounds.toList(), Instant.EPOCH)

    private fun match(bestOf: Int, vararg games: Game) =
        Match(Player("A") to Player("B"), games.toList(), bestOf, Instant.EPOCH)
}
