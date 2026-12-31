package io.github.gusandrianos.diloti.core.game.impl.di

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import io.github.gusandrianos.diloti.core.game.api.MatchArchive
import io.github.gusandrianos.diloti.core.game.api.MatchRepository
import io.github.gusandrianos.diloti.core.game.impl.data.DilotiDatabase
import io.github.gusandrianos.diloti.core.game.impl.data.RoomMatchArchive
import io.github.gusandrianos.diloti.core.game.impl.data.RoomMatchRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import java.time.Clock

/** Tests use [inMemory] to leave the stored matches alone. */
fun gameModule(inMemory: Boolean = false) = module {
    single {
        val builder = if (inMemory) {
            Room.inMemoryDatabaseBuilder<DilotiDatabase>(androidContext())
        } else {
            Room.databaseBuilder<DilotiDatabase>(androidContext(), DilotiDatabase.FILE_NAME)
        }
        builder.setDriver(AndroidSQLiteDriver()).build()
    }
    single<MatchRepository> { RoomMatchRepository(get(), Clock.systemUTC()) }
    single<MatchArchive> { RoomMatchArchive(androidContext(), get()) }
}
