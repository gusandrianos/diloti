package io.github.gusandrianos.diloti.core.game.impl.data

import android.content.Context
import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import androidx.room3.Room
import androidx.room3.RoomDatabase.JournalMode
import androidx.room3.withWriteTransaction
import androidx.sqlite.driver.AndroidSQLiteDriver
import io.github.gusandrianos.diloti.core.game.api.ImportResult
import io.github.gusandrianos.diloti.core.game.api.MatchArchive
import io.github.gusandrianos.diloti.core.game.api.model.isValidMatch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.DataInputStream
import java.io.File
import java.io.IOException

private const val MAX_UID_LENGTH = 64

private const val SQLITE_HEADER = "SQLite format 3\u0000"
private const val VERSION_OFFSET = 60

internal class RoomMatchArchive(
    private val context: Context,
    private val database: DilotiDatabase
) : MatchArchive {
    /** Filling a new database gives one complete file, while the live one is spread over several. */
    override suspend fun exportTo(file: File) {
        withContext(Dispatchers.IO) { file.delete() }
        try {
            useFile(file) { it.merge(database.matchDao().getMatches()) }
        } catch (e: SQLException) {
            throw IOException("Could not write the database file", e)
        }
    }

    override suspend fun importFrom(file: File): ImportResult {
        val version = withContext(Dispatchers.IO) { file.databaseVersion() }
        return when {
            version == null || version < 1 -> ImportResult.Invalid
            version > DilotiDatabase.VERSION -> ImportResult.FromNewerApp
            else -> readMatches(file)?.let { database.merge(it) } ?: ImportResult.Invalid
        }
    }

    /** Null when the file is damaged, belongs to another app, or holds something impossible. */
    private suspend fun readMatches(file: File): List<MatchWithGames>? = try {
        require(withContext(Dispatchers.IO) { file.isIntact() }) { "The database file is damaged" }
        useFile(file) { it.matchDao().getMatches() }.onEach { it.requireValid() }
    } catch (_: SQLException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: IllegalStateException) {
        // Thrown by Room when the tables are not the ones it expects, and by cancellation.
        currentCoroutineContext().ensureActive()
        null
    }

    /** Opening an older file also upgrades it, in the same way as the app's own database. */
    private suspend fun <T> useFile(file: File, block: suspend (DilotiDatabase) -> T): T {
        val other = Room.databaseBuilder<DilotiDatabase>(context, file.absolutePath)
            .setDriver(AndroidSQLiteDriver())
            .setJournalMode(JournalMode.TRUNCATE)
            .build()
        return try {
            block(other)
        } finally {
            other.close()
        }
    }
}

/** The version that the app stored in a SQLite file, or null for any other kind of file. */
private fun File.databaseVersion(): Int? {
    if (length() < VERSION_OFFSET + Int.SIZE_BYTES) return null
    return DataInputStream(inputStream()).use { input ->
        val start = ByteArray(VERSION_OFFSET).also(input::readFully)
        val version = input.readInt()
        version.takeIf { start.decodeToString(endIndex = SQLITE_HEADER.length) == SQLITE_HEADER }
    }
}

/**
 * Room cannot be asked to check this: opening a damaged database for writing makes Android replace it
 * with an empty one, which would look like a file without matches.
 */
private fun File.isIntact(): Boolean =
    SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READONLY) { /* Keep the file. */ }
        .use { it.isDatabaseIntegrityOk }

/** Files can be edited on the way. Building the match also checks every round. */
private fun MatchWithGames.requireValid() {
    require(match.uid.isNotBlank() && match.uid.length <= MAX_UID_LENGTH) { "Bad match id" }
    require(toDomain().isValidMatch()) { "The match could not have been played" }
}

private suspend fun DilotiDatabase.merge(matches: List<MatchWithGames>): ImportResult = withWriteTransaction {
    val dao = matchDao()
    var added = 0
    var updated = 0
    for (match in matches) {
        val stored = dao.findMatch(match.match.uid)
        if (stored == null) {
            dao.insert(match, id = 0)
            added++
        } else if (match.match.updatedOn > stored.updatedOn) {
            dao.deleteMatch(stored.id)
            dao.insert(match, stored.id)
            updated++
        }
    }
    ImportResult.Imported(added, updated)
}

/** Ids only have a meaning inside one database, so games and rounds get new ones in the same order. */
private suspend fun MatchDao.insert(match: MatchWithGames, id: Long) {
    val matchId = insertMatch(match.match.copy(id = id))
    for (game in match.games.sortedBy { it.game.id }) {
        val gameId = insertGame(game.game.copy(id = 0, matchId = matchId))
        for (round in game.rounds.sortedBy { it.id }) insertRound(round.copy(id = 0, gameId = gameId))
    }
}
