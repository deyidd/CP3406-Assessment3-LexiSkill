package au.edu.jcu.cp3406.lexiskill

import au.edu.jcu.cp3406.lexiskill.data.local.PracticeSessionEntity
import au.edu.jcu.cp3406.lexiskill.data.local.WordCacheEntity
import au.edu.jcu.cp3406.lexiskill.data.repository.LexiRepository
import au.edu.jcu.cp3406.lexiskill.ui.screens.activity.ActivityViewModel
import au.edu.jcu.cp3406.lexiskill.ui.screens.stats.StatsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StatsAndSpellingTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun evaluateSpelling_handlesCaseAndWhitespaceCorrectly() {
        assertTrue(ActivityViewModel.evaluateSpelling("planet", "planet"))
        assertTrue(ActivityViewModel.evaluateSpelling("  PlAnEt  ", "planet"))
        assertFalse(ActivityViewModel.evaluateSpelling("planit", "planet"))
        assertFalse(ActivityViewModel.evaluateSpelling("", "planet"))
    }

    @Test
    fun statsViewModel_calculatesCumulativeMetricsAccurately() = runTest {
        val sessionsFlow = MutableStateFlow(
            listOf(
                PracticeSessionEntity(
                    id = 1,
                    difficulty = "EASY",
                    totalQuestions = 6,
                    correctCount = 6,
                    missedWords = emptyList()
                ),
                PracticeSessionEntity(
                    id = 2,
                    difficulty = "MEDIUM",
                    totalQuestions = 6,
                    correctCount = 3,
                    missedWords = listOf("gravity", "ancient", "compass")
                )
            )
        )

        val fakeRepo = object : LexiRepository {
            override suspend fun getWordsForDifficulty(difficulty: String): List<WordCacheEntity> = emptyList()
            override suspend fun savePracticeSession(session: PracticeSessionEntity) {}
            override fun observePracticeHistory(): Flow<List<PracticeSessionEntity>> = sessionsFlow
            override suspend fun resetUserStatistics() {
                sessionsFlow.value = emptyList()
            }
        }

        val viewModel = StatsViewModel(fakeRepo)
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.value
        assertEquals(2, state.totalSessions)
        assertEquals(9, state.totalCorrectWords)
        assertEquals(75, state.averageAccuracyPercent)

        collectJob.cancel()
    }
}