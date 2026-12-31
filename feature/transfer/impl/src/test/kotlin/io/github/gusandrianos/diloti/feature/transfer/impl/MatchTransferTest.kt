package io.github.gusandrianos.diloti.feature.transfer.impl

import io.github.gusandrianos.diloti.core.game.api.MatchArchive
import io.github.gusandrianos.diloti.core.game.api.MatchRecord
import io.github.gusandrianos.diloti.core.game.api.MergeResult
import io.github.gusandrianos.diloti.core.game.api.model.Game
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.Player
import io.github.gusandrianos.diloti.core.game.testing.firstSweeps
import io.github.gusandrianos.diloti.core.game.testing.secondSweeps
import io.github.gusandrianos.diloti.feature.transfer.impl.data.ImportResult
import io.github.gusandrianos.diloti.feature.transfer.impl.data.MatchTransfer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.time.Instant

class MatchTransferTest {
    private class FakeArchive(private val stored: List<MatchRecord> = emptyList()) : MatchArchive {
        var merged: List<MatchRecord>? = null
        override suspend fun records() = stored
        override suspend fun merge(records: List<MatchRecord>): MergeResult {
            merged = records
            return MergeResult(added = records.size, updated = 0)
        }
    }

    private val records = listOf(record("1", "A", "B"), record("2", "Κώστας", "Μαρία \"Μ\""), record("3", "C", "D"))
    private val target = FakeArchive()

    @Test
    fun `everything survives the file`() = runBlocking {
        val result = MatchTransfer(target).import(MatchTransfer(FakeArchive(records)).export())
        assertEquals(ImportResult.Imported(added = 3, updated = 0), result)
        assertEquals(records, target.merged)
    }

    @Test
    fun `bad files never reach the archive`() = runBlocking {
        val file = MatchTransfer(FakeArchive(records)).export()
        val bad = listOf(
            "",
            "hello",
            "{}",
            file.dropLast(20),
            file.edit("\"app\":\"diloti\"", "\"app\":\"other\""),
            file.edit("\"uid\":\"3\"", "\"uid\":\"\""),
            file.edit("\"firstAces\":0", "\"firstAces\":9"),
            file.edit("\"firstXeris\":5", "\"firstXeris\":0"),
            file.edit("\"secondXeris\":1", "\"secondXeris\":-1"),
            file.edit("\"secondPlayer\":\"D\"", "\"secondPlayer\":\"c\""),
            file.edit("\"secondPlayer\":\"D\"", "\"secondPlayer\":\" \""),
            file.edit("\"bestOf\":3", "\"bestOf\":2"),
            file.edit("\"bestOf\":3", "\"bestOf\":1")
        )
        for (text in bad) assertEquals(text, ImportResult.Invalid, MatchTransfer(target).import(text))
        assertEquals(null, target.merged)
    }

    @Test
    fun `a file from a newer app is recognised`() = runBlocking {
        val file = """{"app":"diloti","version":2,"new":1}"""
        assertEquals(ImportResult.FromNewerApp, MatchTransfer(target).import(file))
        assertEquals(null, target.merged)
    }

    private fun String.edit(old: String, new: String) = replace(old, new).also { assertNotEquals(this, it) }

    private fun record(uid: String, first: String, second: String) = MatchRecord(
        uid = uid,
        updatedOn = Instant.ofEpochSecond(9),
        match = Match(
            players = Player(first) to Player(second),
            games = listOf(
                Game(listOf(firstSweeps(firstXeris = 5)), Instant.ofEpochSecond(2)),
                Game(listOf(secondSweeps(secondXeris = 1)), Instant.ofEpochSecond(3))
            ),
            bestOf = 3,
            createdOn = Instant.ofEpochSecond(1)
        )
    )
}
