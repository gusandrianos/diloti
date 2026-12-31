package io.github.gusandrianos.diloti.core.game.impl.data

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.gusandrianos.diloti.core.game.api.MergeResult
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.Player
import io.github.gusandrianos.diloti.core.game.testing.firstSweeps
import io.github.gusandrianos.diloti.core.game.testing.secondSweeps
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

@RunWith(AndroidJUnit4::class)
class RoomMatchArchiveTest {
    /** Both phones read the same clock, which moves on by one second per reading. */
    private var seconds = 0L
    private val clock = object : Clock() {
        override fun instant(): Instant = Instant.ofEpochSecond(++seconds)
        override fun getZone() = ZoneOffset.UTC
        override fun withZone(zone: ZoneId) = this
    }

    private inner class Phone {
        private val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder<DilotiDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .build()
        val repository = RoomMatchRepository(database, clock)
        val archive = RoomMatchArchive(database)

        suspend fun matches() = repository.observeMatches().first()

        suspend fun play(first: String, second: String): Long {
            val id = repository.createMatch(Player(first) to Player(second), bestOf = 3)
            repository.saveRound(id, firstSweeps(firstXeris = 5))
            repository.saveRound(id, secondSweeps(secondXeris = 1))
            return id
        }
    }

    private val mine = Phone()
    private val friends = Phone()

    @After
    fun tearDown() {
        mine.database.close()
        friends.database.close()
    }

    @Test
    fun mergeKeepsOwnMatchesAndCopiesEverything() = runBlocking {
        friends.play("Nikos", "Eleni")
        mine.play("Kostas", "Maria")
        assertEquals(MergeResult(added = 1, updated = 0), friends.archive.merge(mine.archive.records()))
        assertEquals(2, friends.matches().size)
        assertEquals(mine.matches().single().withoutIds(), friends.matches().first().withoutIds())
    }

    @Test
    fun mergingTwiceAddsNothing() = runBlocking {
        mine.play("A", "B")
        friends.archive.merge(mine.archive.records())
        assertEquals(MergeResult(added = 0, updated = 0), friends.archive.merge(mine.archive.records()))
        assertEquals(1, friends.matches().size)
    }

    @Test
    fun newerCopyUpdatesAndOlderCopyIsIgnored() = runBlocking {
        val id = mine.play("A", "B")
        val old = mine.archive.records()
        friends.archive.merge(old)
        mine.repository.saveRound(id, firstSweeps())
        val storedId = friends.matches().single().id
        assertEquals(MergeResult(added = 0, updated = 1), friends.archive.merge(mine.archive.records()))
        assertEquals(mine.matches().single().withoutIds(), friends.matches().single().withoutIds())
        assertEquals(storedId, friends.matches().single().id)
        assertEquals(MergeResult(added = 0, updated = 0), friends.archive.merge(old))
        assertEquals(2, friends.matches().single().games.last().rounds.size)
    }

    private fun Match.withoutIds() =
        copy(id = 0, games = games.map { game -> game.copy(id = 0, rounds = game.rounds.map { it.copy(id = 0) }) })
}
