package au.edu.jcu.cp3406.lexiskill.ui.screens.landing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.cp3406.lexiskill.data.local.UserPreferencesRepository
import au.edu.jcu.cp3406.lexiskill.data.repository.LexiRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LandingUiState(
    val selectedDifficulty: String = "EASY",
    val totalSessions: Int = 0,
    val bestAccuracyPercent: Int = 0,
    val totalMasteredWords: Int = 0
)

class LandingViewModel(
    repository: LexiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<LandingUiState> = combine(
        preferencesRepository.userSettingsFlow,
        repository.observePracticeHistory()
    ) { settings, sessions ->
        val bestAcc = sessions.maxOfOrNull {
            if (it.totalQuestions > 0) (it.correctCount * 100) / it.totalQuestions else 0
        } ?: 0
        val totalCorrect = sessions.sumOf { it.correctCount }

        LandingUiState(
            selectedDifficulty = settings.difficulty,
            totalSessions = sessions.size,
            bestAccuracyPercent = bestAcc,
            totalMasteredWords = totalCorrect
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LandingUiState()
    )

    fun selectDifficulty(difficulty: String) {
        viewModelScope.launch {
            preferencesRepository.updateDifficulty(difficulty)
        }
    }
}