package au.edu.jcu.cp3406.lexiskill.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [WordCacheEntity::class, PracticeSessionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class LexiDatabase : RoomDatabase() {
    abstract fun lexiDao(): LexiDao
}