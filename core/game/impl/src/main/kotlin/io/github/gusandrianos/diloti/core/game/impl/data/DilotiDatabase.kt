package io.github.gusandrianos.diloti.core.game.impl.data

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [MatchEntity::class, GameEntity::class, RoundEntity::class], version = DilotiDatabase.VERSION)
internal abstract class DilotiDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao

    companion object {
        const val VERSION = 1
        const val FILE_NAME = "diloti.db"
    }
}
