package au.edu.jcu.cp3406.lexiskill.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.cp3406.lexiskill.data.local.PracticeSessionEntity
import au.edu.jcu.cp3406.lexiskill.data.repository.LexiRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class StatsUiState(
    val totalSessions: Int = 0,
    val averageAccuracyPercent: Int = 0,
    val totalCorrectWords: Int = 0,
    val sessions: List<PracticeSessionEntity> = emptyList()
)

class StatsViewModel(repository: LexiRepository) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = repository.observePracticeHistory()
        .map { sessions ->
            val totalQ = sessions.sumOf { it.totalQuestions }
            val totalC = sessions.sumOf { it.correctCount }
            val avgAcc = if (totalQ > 0) (totalC * 100) / totalQ else 0
            StatsUiState(
                totalSessions = sessions.size,
                averageAccuracyPercent = avgAcc,
                totalCorrectWords = totalC,
                sessions = sessions
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState()
        )
}