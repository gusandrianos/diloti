package io.github.gusandrianos.diloti.core.game.impl.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.gusandrianos.diloti.core.game.api.ImportResult
import io.github.gusandrianos.diloti.core.game.api.ImportResult.Imported
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.Team
import io.github.gusandrianos.diloti.core.game.testing.firstSweeps
import io.github.gusandrianos.diloti.core.game.testing.secondSweeps
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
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

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val folder = File(context.cacheDir, "archive-test").apply { mkdirs() }

    private inner class Phone {
        val database = Room.inMemoryDatabaseBuilder<DilotiDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .build()
        val repository = RoomMatchRepository(database, clock)
        val archive = RoomMatchArchive(context, database)

        suspend fun matches() = repository.observeMatches().first()

        suspend fun export(name: String = "export.db") = File(folder, name).also { archive.exportTo(it) }

        suspend fun play(first: String, second: String): Long {
            val id = repository.createMatch(Team(first) to Team(second), bestOf = 3)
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
        folder.deleteRecursively()
    }

    @Test
    fun importKeepsOwnMatchesAndCopiesEverything() = runBlocking {
        friends.play("Nikos", "Eleni")
        mine.play("Kostas", "Maria")
        assertEquals(Imported(added = 1, updated = 0), friends.archive.importFrom(mine.export()))
        assertEquals(2, friends.matches().size)
        assertEquals(mine.matches().single().withoutIds(), friends.matches().first().withoutIds())
    }

    @Test
    fun exportIsOneCompleteFileAndReplacesAnOlderOne() = runBlocking {
        mine.play("A", "B")
        mine.export()
        mine.play("C", "D")
        val moved = File(folder, "moved.db").also { mine.export().renameTo(it) }
        assertEquals(Imported(added = 2, updated = 0), friends.archive.importFrom(moved))
    }

    @Test
    fun teamsOfTwoKeepTheirPartners() = runBlocking {
        val teams = Team("Kostas", "Eleni") to Team("Maria", "Nikos")
        mine.repository.createMatch(teams, bestOf = 1)
        assertEquals(Imported(added = 1, updated = 0), friends.archive.importFrom(mine.export()))
        assertEquals(teams, friends.matches().single().teams)
    }

    @Test
    fun importingTwiceAddsNothing() = runBlocking {
        mine.play("A", "B")
        friends.archive.importFrom(mine.export())
        assertEquals(Imported(added = 0, updated = 0), friends.archive.importFrom(mine.export()))
        assertEquals(1, friends.matches().size)
    }

    @Test
    fun newerCopyUpdatesAndOlderCopyIsIgnored() = runBlocking {
        val id = mine.play("A", "B")
        val old = mine.export("old.db")
        friends.archive.importFrom(old)
        mine.repository.saveRound(id, firstSweeps())
        val storedId = friends.matches().single().id
        assertEquals(Imported(added = 0, updated = 1), friends.archive.importFrom(mine.export()))
        assertEquals(mine.matches().single().withoutIds(), friends.matches().single().withoutIds())
        assertEquals(storedId, friends.matches().single().id)
        assertEquals(Imported(added = 0, updated = 0), friends.archive.importFrom(old))
        assertEquals(2, friends.matches().single().games.last().rounds.size)
    }

    @Test
    fun editedFilesAreRejected() = runBlocking {
        mine.play("A", "B")
        mine.play("C", "D")
        val edits = listOf(
            "UPDATE matches SET uid = '' WHERE id = 2",
            "UPDATE matches SET secondPlayer = 'c' WHERE id = 2",
            "UPDATE matches SET secondPlayer = ' ' WHERE id = 2",
            "UPDATE matches SET firstPartner = 'E' WHERE id = 2",
            "UPDATE matches SET firstPartner = 'E', secondPartner = 'c' WHERE id = 2",
            "UPDATE matches SET bestOf = 2 WHERE id = 2",
            "UPDATE matches SET bestOf = 1 WHERE id = 2",
            "UPDATE rounds SET firstAces = 9 WHERE id = 4",
            "UPDATE rounds SET secondXeris = -1 WHERE id = 4",
            "UPDATE rounds SET goodTen = 'NOBODY' WHERE id = 4",
            "UPDATE rounds SET firstXeris = 0 WHERE id = 3",
            "DELETE FROM rounds WHERE id = 4",
            "DROP TABLE rounds",
            "UPDATE room_master_table SET identity_hash = 'other'"
        )
        for (edit in edits) {
            val file = mine.export()
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).use { it.execSQL(edit) }
            assertEquals(edit, ImportResult.Invalid, friends.archive.importFrom(file))
        }
        assertEquals(emptyList<Match>(), friends.matches())
    }

    @Test
    fun otherFilesAreRejected() = runBlocking {
        mine.play("A", "B")
        val bytes = mine.export().readBytes()
        val files = mapOf(
            "empty" to ByteArray(0),
            "text" to "hello ".repeat(100).toByteArray(),
            "header only" to bytes.copyOf(100),
            "cut in half" to bytes.copyOf(bytes.size / 2),
            "damaged" to bytes.copyOf().also { it.fill(7, fromIndex = 200) }
        )
        for ((name, content) in files) {
            val file = File(folder, "bad.db").apply { writeBytes(content) }
            assertEquals(name, ImportResult.Invalid, friends.archive.importFrom(file))
        }
        val otherApp = File(folder, "other.db")
        SQLiteDatabase.openOrCreateDatabase(otherApp, null).use {
            it.execSQL("CREATE TABLE notes (id INTEGER)")
            it.version = 1
        }
        assertEquals(ImportResult.Invalid, friends.archive.importFrom(otherApp))
        val newer = mine.export()
        SQLiteDatabase.openDatabase(newer.path, null, SQLiteDatabase.OPEN_READWRITE).use { it.version = 99 }
        assertEquals(ImportResult.FromNewerApp, friends.archive.importFrom(newer))
        assertEquals(emptyList<Match>(), friends.matches())
    }

    private fun Match.withoutIds() =
        copy(id = 0, games = games.map { game -> game.copy(id = 0, rounds = game.rounds.map { it.copy(id = 0) }) })
}
