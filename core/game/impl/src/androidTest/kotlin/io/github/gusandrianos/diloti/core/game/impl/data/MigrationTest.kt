package io.github.gusandrianos.diloti.core.game.impl.data

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.gusandrianos.diloti.core.game.api.ImportResult
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.Score
import io.github.gusandrianos.diloti.core.game.api.model.Team
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.Clock

/** Uses a file that was exported by version 1 of the app, which had no partners. */
@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val file = File(context.cacheDir, "version1.db").also { file ->
        InstrumentationRegistry.getInstrumentation().context.assets.open("diloti-v1.db").use { input ->
            file.outputStream().use { input.copyTo(it) }
        }
    }

    @After
    fun tearDown() {
        file.delete()
    }

    @Test
    fun storedMatchesSurviveTheUpgrade() = runBlocking {
        val database = Room.databaseBuilder<DilotiDatabase>(context, file.path)
            .setDriver(AndroidSQLiteDriver())
            .build()
        assertIsVersion1Match(matchesIn(database))
        database.close()
    }

    @Test
    fun filesFromTheOlderAppCanBeImported() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<DilotiDatabase>(context).setDriver(AndroidSQLiteDriver()).build()
        val result = RoomMatchArchive(context, database).importFrom(file)
        assertEquals(ImportResult.Imported(added = 1, updated = 0), result)
        assertIsVersion1Match(matchesIn(database))
        database.close()
    }

    private suspend fun matchesIn(database: DilotiDatabase) =
        RoomMatchRepository(database, Clock.systemUTC()).observeMatches().first()

    private fun assertIsVersion1Match(matches: List<Match>) {
        assertEquals(Team("Kostas") to Team("Maria"), matches.single().teams)
        assertEquals(Score(15, 2), matches.single().games.single().score)
    }
}
