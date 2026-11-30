package au.edu.jcu.cp3406.lexiskill.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import au.edu.jcu.cp3406.lexiskill.data.local.UserPreferencesRepository
import au.edu.jcu.cp3406.lexiskill.data.local.UserSettings
import au.edu.jcu.cp3406.lexiskill.data.repository.LexiRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: LexiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val settingsState: StateFlow<UserSettings> = preferencesRepository.userSettingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserSettings()
        )

    fun setDifficulty(difficulty: String) {
        viewModelScope.launch { preferencesRepository.updateDifficulty(difficulty) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updateSoundEnabled(enabled) }
    }

    fun setHighContrastMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.updateHighContrastMode(enabled) }
    }

    fun resetAllProgress() {
        viewModelScope.launch { repository.resetUserStatistics() }
    }
}