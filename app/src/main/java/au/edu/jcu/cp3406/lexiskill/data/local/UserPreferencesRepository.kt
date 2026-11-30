package au.edu.jcu.cp3406.lexiskill.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lexiskill_settings")

data class UserSettings(
    val difficulty: String = "EASY",
    val soundEnabled: Boolean = true,
    val highContrastMode: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast_mode")
    }

    val userSettingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            difficulty = prefs[Keys.DIFFICULTY] ?: "EASY",
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            highContrastMode = prefs[Keys.HIGH_CONTRAST] ?: false
        )
    }

    suspend fun updateDifficulty(difficulty: String) {
        context.dataStore.edit { it[Keys.DIFFICULTY] = difficulty }
    }

    suspend fun updateSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun updateHighContrastMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }
}