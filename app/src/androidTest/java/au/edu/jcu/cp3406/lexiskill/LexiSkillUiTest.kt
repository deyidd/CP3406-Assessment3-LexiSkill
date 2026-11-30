package au.edu.jcu.cp3406.lexiskill

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import au.edu.jcu.cp3406.lexiskill.data.local.UserSettings
import au.edu.jcu.cp3406.lexiskill.data.local.WordCacheEntity
import au.edu.jcu.cp3406.lexiskill.ui.screens.activity.ActivityContent
import au.edu.jcu.cp3406.lexiskill.ui.screens.activity.ActivityUiState
import au.edu.jcu.cp3406.lexiskill.ui.screens.activity.ActivityViewModel
import au.edu.jcu.cp3406.lexiskill.ui.screens.landing.LandingContent
import au.edu.jcu.cp3406.lexiskill.ui.screens.landing.LandingUiState
import au.edu.jcu.cp3406.lexiskill.ui.screens.settings.SettingsContent
import au.edu.jcu.cp3406.lexiskill.ui.theme.LexiSkillTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LexiSkillUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun landingScreen_selectingDifficultyUpdatesStartButtonAndTriggersNavigation() {
        var currentState by mutableStateOf(LandingUiState(selectedDifficulty = "EASY"))
        var startClicked = false

        composeTestRule.setContent {
            LexiSkillTheme {
                LandingContent(
                    uiState = currentState,
                    onSelectDifficulty = { level ->
                        currentState = currentState.copy(selectedDifficulty = level)
                    },
                    onStartPractice = { startClicked = true },
                    onOpenStats = {},
                    onOpenSettings = {}
                )
            }
        }

        // 初始按钮显示 EASY
        composeTestRule.onNodeWithTag("start_practice_button")
            .assertIsDisplayed()
            .assertTextContains("Start EASY Practice")

        // 点击 HARD 难度芯片
        composeTestRule.onNodeWithText("HARD").performClick()

        // 按钮文案更新并触发导航回调
        composeTestRule.onNodeWithTag("start_practice_button")
            .assertTextContains("Start HARD Practice")
            .performClick()

        assertTrue(startClicked)
    }

    @Test
    fun activityScreen_submittingCorrectSpellingDisplaysPositiveFeedback() {
        val sampleWord = WordCacheEntity(
            word = "planet",
            difficulty = "EASY",
            phonetic = "/ˈplæn.ɪt/",
            partOfSpeech = "noun",
            definition = "A celestial body moving in an elliptical orbit round a star.",
            example = "Earth is the third planet from the Sun.",
            audioUrl = null
        )
        var activityState by mutableStateOf(
            ActivityUiState(
                isLoading = false,
                difficulty = "EASY",
                words = listOf(sampleWord),
                currentIndex = 0
            )
        )

        composeTestRule.setContent {
            LexiSkillTheme {
                ActivityContent(
                    uiState = activityState,
                    onNavigateBack = {},
                    onOpenStats = {},
                    onPlayAudio = {},
                    onInputChanged = { text ->
                        activityState = activityState.copy(userInput = text)
                    },
                    onCheckAnswer = {
                        val correct = ActivityViewModel.evaluateSpelling(activityState.userInput, sampleWord.word)
                        activityState = activityState.copy(
                            isAnswerChecked = true,
                            isCurrentCorrect = correct,
                            correctCount = if (correct) 1 else 0
                        )
                    },
                    onNextQuestion = {},
                    onRestartSession = {}
                )
            }
        }

        // 输入正确拼写并提交检查
        composeTestRule.onNodeWithTag("spelling_input").performTextInput("planet")
        composeTestRule.onNodeWithTag("check_spelling_button").performClick()

        // 验证反馈卡片与下一步按钮出现
        composeTestRule.onNodeWithTag("feedback_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Correct! (/ˈplæn.ɪt/)").assertIsDisplayed()
        composeTestRule.onNodeWithTag("next_word_button").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_displaysAccessibilityAndPrivacyControls() {
        composeTestRule.setContent {
            LexiSkillTheme(highContrast = true) {
                SettingsContent(
                    settings = UserSettings(highContrastMode = true),
                    onNavigateBack = {},
                    onSelectDifficulty = {},
                    onToggleSound = {},
                    onToggleHighContrast = {},
                    onResetData = {}
                )
            }
        }

        composeTestRule.onNodeWithText("High-Contrast Accessibility").assertIsDisplayed()
        composeTestRule.onNodeWithText("Privacy & Ethical Data Design").assertIsDisplayed()
    }
}