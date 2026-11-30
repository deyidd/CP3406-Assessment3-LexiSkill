package au.edu.jcu.cp3406.lexiskill.ui.screens.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.cp3406.lexiskill.data.local.PracticeSessionEntity
import au.edu.jcu.cp3406.lexiskill.data.local.UserPreferencesRepository
import au.edu.jcu.cp3406.lexiskill.data.local.WordCacheEntity
import au.edu.jcu.cp3406.lexiskill.data.repository.LexiRepository
import au.edu.jcu.cp3406.lexiskill.util.WordAudioPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActivityUiState(
    val isLoading: Boolean = true,
    val difficulty: String = "EASY",
    val soundEnabled: Boolean = true,
    val words: List<WordCacheEntity> = emptyList(),
    val currentIndex: Int = 0,
    val userInput: String = "",
    val isAnswerChecked: Boolean = false,
    val isCurrentCorrect: Boolean? = null,
    val correctCount: Int = 0,
    val missedWords: List<String> = emptyList(),
    val isSessionFinished: Boolean = false
) {
    val currentWord: WordCacheEntity? get() = words.getOrNull(currentIndex)
}

class ActivityViewModel(
    private val repository: LexiRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val audioPlayer: WordAudioPlayer? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActivityUiState())
    val uiState: StateFlow<ActivityUiState> = _uiState.asStateFlow()

    init {
        startNewSession()
    }

    fun startNewSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isSessionFinished = false) }
            val settings = preferencesRepository.userSettingsFlow.first()
            val loadedWords = repository.getWordsForDifficulty(settings.difficulty)
            _uiState.value = ActivityUiState(
                isLoading = false,
                difficulty = settings.difficulty,
                soundEnabled = settings.soundEnabled,
                words = loadedWords,
                currentIndex = 0
            )
            if (settings.soundEnabled) {
                loadedWords.firstOrNull()?.let { audioPlayer?.speakWord(it.word, it.audioUrl) }
            }
        }
    }

    fun onInputChanged(newValue: String) {
        if (!_uiState.value.isAnswerChecked) {
            _uiState.update { it.copy(userInput = newValue) }
        }
    }

    fun playCurrentWordAudio() {
        val current = _uiState.value.currentWord ?: return
        audioPlayer?.speakWord(current.word, current.audioUrl)
    }

    fun checkAnswer() {
        val state = _uiState.value
        val current = state.currentWord ?: return
        if (state.isAnswerChecked || state.userInput.isBlank()) return

        val isCorrect = evaluateSpelling(state.userInput, current.word)
        _uiState.update {
            it.copy(
                isAnswerChecked = true,
                isCurrentCorrect = isCorrect,
                correctCount = if (isCorrect) it.correctCount + 1 else it.correctCount,
                missedWords = if (isCorrect) it.missedWords else it.missedWords + current.word
            )
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        val nextIndex = state.currentIndex + 1
        if (nextIndex < state.words.size) {
            val nextWord = state.words[nextIndex]
            _uiState.update {
                it.copy(
                    currentIndex = nextIndex,
                    userInput = "",
                    isAnswerChecked = false,
                    isCurrentCorrect = null
                )
            }
            if (state.soundEnabled) {
                audioPlayer?.speakWord(nextWord.word, nextWord.audioUrl)
            }
        } else {
            finishSession(state)
        }
    }

    private fun finishSession(state: ActivityUiState) {
        viewModelScope.launch {
            repository.savePracticeSession(
                PracticeSessionEntity(
                    difficulty = state.difficulty,
                    totalQuestions = state.words.size,
                    correctCount = state.correctCount,
                    missedWords = state.missedWords
                )
            )
            _uiState.update { it.copy(isSessionFinished = true) }
        }
    }

    companion object {
        fun evaluateSpelling(input: String, target: String): Boolean {
            return input.trim().equals(target.trim(), ignoreCase = true)
        }
    }
}