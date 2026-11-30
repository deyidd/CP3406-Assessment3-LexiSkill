package au.edu.jcu.cp3406.lexiskill.data.repository

import au.edu.jcu.cp3406.lexiskill.data.local.PracticeSessionEntity
import au.edu.jcu.cp3406.lexiskill.data.local.WordCacheEntity
import kotlinx.coroutines.flow.Flow

interface LexiRepository {
    suspend fun getWordsForDifficulty(difficulty: String): List<WordCacheEntity>
    suspend fun savePracticeSession(session: PracticeSessionEntity)
    fun observePracticeHistory(): Flow<List<PracticeSessionEntity>>
    suspend fun resetUserStatistics()
}