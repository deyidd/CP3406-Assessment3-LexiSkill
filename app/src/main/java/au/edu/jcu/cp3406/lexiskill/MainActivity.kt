package au.edu.jcu.cp3406.lexiskill

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import au.edu.jcu.cp3406.lexiskill.ui.navigation.LexiNavGraph
import au.edu.jcu.cp3406.lexiskill.ui.screens.settings.SettingsViewModel
import au.edu.jcu.cp3406.lexiskill.ui.theme.LexiSkillTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = koinViewModel()
            val settings by settingsViewModel.settingsState.collectAsState()

            LexiSkillTheme(highContrast = settings.highContrastMode) {
                LexiNavGraph()
            }
        }
    }
}