package au.edu.jcu.cp3406.lexiskill.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LexiDao {
    @Query("SELECT * FROM word_cache WHERE word = :word LIMIT 1")
    suspend fun getCachedWord(word: String): WordCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedWord(word: WordCacheEntity)

    @Insert
    suspend fun insertSession(session: PracticeSessionEntity)

    @Query("SELECT * FROM practice_sessions ORDER BY timestamp DESC")
    fun observeAllSessions(): Flow<List<PracticeSessionEntity>>

    @Query("DELETE FROM practice_sessions")
    suspend fun clearAllSessions()
}