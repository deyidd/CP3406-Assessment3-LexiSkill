package au.edu.jcu.cp3406.lexiskill.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "word_cache")
data class WordCacheEntity(
    @PrimaryKey val word: String,
    val difficulty: String,       // "EASY", "MEDIUM", "HARD"
    val phonetic: String,
    val partOfSpeech: String,
    val definition: String,
    val example: String,
    val audioUrl: String?
)

@Entity(tableName = "practice_sessions")
data class PracticeSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val difficulty: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val missedWords: List<String>
)