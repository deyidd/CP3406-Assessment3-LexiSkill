package au.edu.jcu.cp3406.lexiskill

import au.edu.jcu.cp3406.lexiskill.data.local.LexiDao
import au.edu.jcu.cp3406.lexiskill.data.local.PracticeSessionEntity
import au.edu.jcu.cp3406.lexiskill.data.local.WordCacheEntity
import au.edu.jcu.cp3406.lexiskill.data.remote.DefinitionDto
import au.edu.jcu.cp3406.lexiskill.data.remote.DictionaryApiService
import au.edu.jcu.cp3406.lexiskill.data.remote.DictionaryEntryDto
import au.edu.jcu.cp3406.lexiskill.data.remote.MeaningDto
import au.edu.jcu.cp3406.lexiskill.data.remote.PhoneticDto
import au.edu.jcu.cp3406.lexiskill.data.repository.LexiRepositoryImpl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class LexiRepositoryTest {

    private class FakeLexiDao : LexiDao {
        val cachedWords = mutableMapOf<String, WordCacheEntity>()
        private val sessionsFlow = MutableStateFlow<List<PracticeSessionEntity>>(emptyList())

        override suspend fun getCachedWord(word: String): WordCacheEntity? = cachedWords[word]

        override suspend fun insertCachedWord(word: WordCacheEntity) {
            cachedWords[word.word] = word
        }

        override suspend fun insertSession(session: PracticeSessionEntity) {
            sessionsFlow.value = sessionsFlow.value + session
        }

        override fun observeAllSessions(): Flow<List<PracticeSessionEntity>> = sessionsFlow

        override suspend fun clearAllSessions() {
            sessionsFlow.value = emptyList()
        }
    }

    @Test
    fun getWordsForDifficulty_fetchesFromApiAndCachesLocally() = runTest {
        var apiCallCount = 0
        val fakeApi = object : DictionaryApiService {
            override suspend fun getWordDefinition(word: String): List<DictionaryEntryDto> {
                apiCallCount++
                return listOf(
                    DictionaryEntryDto(
                        word = word,
                        phonetic = "/$word/",
                        phonetics = listOf(PhoneticDto(text = "/$word/", audio = "https://example.com/$word.mp3")),
                        meanings = listOf(
                            MeaningDto(
                                partOfSpeech = "noun",
                                definitions = listOf(
                                    DefinitionDto(
                                        definition = "Definition of $word",
                                        example = "Example using $word"
                                    )
                                )
                            )
                        )
                    )
                )
            }
        }
        val fakeDao = FakeLexiDao()
        val repository = LexiRepositoryImpl(apiService = fakeApi, dao = fakeDao)

        // 首次加载应请求网络并写入本地缓存
        val firstLoad = repository.getWordsForDifficulty("EASY")
        assertEquals(6, firstLoad.size)
        assertEquals(6, apiCallCount)
        assertEquals("Definition of planet", firstLoad.first().definition)

        // 二次加载应直接命中 Room 缓存，不再触发网络请求
        val secondLoad = repository.getWordsForDifficulty("EASY")
        assertEquals(6, secondLoad.size)
        assertEquals(6, apiCallCount)
    }

    @Test
    fun getWordsForDifficulty_whenNetworkFails_returnsOfflineFallback() = runTest {
        val failingApi = object : DictionaryApiService {
            override suspend fun getWordDefinition(word: String): List<DictionaryEntryDto> {
                throw IOException("No internet connection")
            }
        }
        val fakeDao = FakeLexiDao()
        val repository = LexiRepositoryImpl(apiService = failingApi, dao = fakeDao)

        val words = repository.getWordsForDifficulty("HARD")
        assertEquals(6, words.size)
        assertTrue(words.first().definition.contains("Offline mode"))
    }

    @Test
    fun saveAndClearSessions_updatesHistoryFlow() = runTest {
        val dummyApi = object : DictionaryApiService {
            override suspend fun getWordDefinition(word: String) = emptyList<DictionaryEntryDto>()
        }
        val fakeDao = FakeLexiDao()
        val repository = LexiRepositoryImpl(apiService = dummyApi, dao = fakeDao)

        repository.savePracticeSession(
            PracticeSessionEntity(
                difficulty = "MEDIUM",
                totalQuestions = 6,
                correctCount = 5,
                missedWords = listOf("ancient")
            )
        )
        assertEquals(1, repository.observePracticeHistory().first().size)

        repository.resetUserStatistics()
        assertTrue(repository.observePracticeHistory().first().isEmpty())
    }
}