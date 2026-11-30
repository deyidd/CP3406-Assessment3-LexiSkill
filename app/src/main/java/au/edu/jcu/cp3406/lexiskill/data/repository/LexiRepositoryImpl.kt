package au.edu.jcu.cp3406.lexiskill.data.repository

import au.edu.jcu.cp3406.lexiskill.data.local.LexiDao
import au.edu.jcu.cp3406.lexiskill.data.local.PracticeSessionEntity
import au.edu.jcu.cp3406.lexiskill.data.local.WordCacheEntity
import au.edu.jcu.cp3406.lexiskill.data.remote.DictionaryApiService
import kotlinx.coroutines.flow.Flow

class LexiRepositoryImpl(
    private val apiService: DictionaryApiService,
    private val dao: LexiDao
) : LexiRepository {

    private val wordBank = mapOf(
        "EASY" to listOf("planet", "forest", "bridge", "library", "journey", "harvest"),
        "MEDIUM" to listOf("gravity", "ancient", "climate", "observe", "compass", "fraction"),
        "HARD" to listOf("ecosystem", "hypothesis", "peninsula", "algorithm", "astronomy", "symmetry")
    )

    override suspend fun getWordsForDifficulty(difficulty: String): List<WordCacheEntity> {
        val targetWords = wordBank[difficulty] ?: wordBank.getValue("EASY")
        return targetWords.map { word ->
            dao.getCachedWord(word)?.let { return@map it }

            try {
                val response = apiService.getWordDefinition(word).firstOrNull()
                val firstMeaning = response?.meanings?.firstOrNull()
                val firstDef = firstMeaning?.definitions?.firstOrNull()
                val audio = response?.phonetics?.firstOrNull { !it.audio.isNullOrBlank() }?.audio
                val phonetic = response?.phonetic
                    ?: response?.phonetics?.firstOrNull { !it.text.isNullOrBlank() }?.text
                    ?: "/$word/"

                val entity = WordCacheEntity(
                    word = word,
                    difficulty = difficulty,
                    phonetic = phonetic,
                    partOfSpeech = firstMeaning?.partOfSpeech ?: "noun",
                    definition = firstDef?.definition ?: "Practice spelling the word '$word'.",
                    example = firstDef?.example ?: "Can you spell '$word' correctly?",
                    audioUrl = audio
                )
                dao.insertCachedWord(entity)
                entity
            } catch (e: Exception) {
                WordCacheEntity(
                    word = word,
                    difficulty = difficulty,
                    phonetic = "/$word/",
                    partOfSpeech = "vocabulary",
                    definition = "Offline mode: listen or read the clue to spell this $difficulty word.",
                    example = "Type the correct spelling below.",
                    audioUrl = null
                )
            }
        }
    }

    override suspend fun savePracticeSession(session: PracticeSessionEntity) {
        dao.insertSession(session)
    }

    override fun observePracticeHistory(): Flow<List<PracticeSessionEntity>> {
        return dao.observeAllSessions()
    }

    override suspend fun resetUserStatistics() {
        dao.clearAllSessions()
    }
}