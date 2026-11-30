# LexiSkill — Android Spelling & Listening Trainer

**Course:** CP3406 Mobile Application Development (Assessment 3)  
**Target Audience:** Primary and Lower-Secondary School Students  
**Package:** `au.edu.jcu.cp3406.lexiskill`

---

## 1. Project Overview

**LexiSkill** is an educational Android application built with **Kotlin** and **Jetpack Compose (Material Design 3)** that strengthens students' English spelling accuracy and auditory comprehension. Learners select a difficulty tier (`EASY`, `MEDIUM`, or `HARD`), listen to real word pronunciations paired with contextual definitions, type their spelling response, receive instant phonetic feedback, and track longitudinal mastery across sessions.

---

## 2. Core Features & Screens

1. **Landing Screen (`LandingScreen`)**
    - Difficulty tier selector (`EASY`, `MEDIUM`, `HARD`) persisted via Jetpack DataStore.
    - Quick summary card displaying completed sessions, best accuracy score, and total mastered words.
    - Direct navigation to Practice, Learning Statistics, and Settings.

2. **Interactive Practice Activity (`ActivityScreen`)**
    - Fetches real-time definitions, IPA phonetics, example sentences, and audio pronunciations from the **Free Dictionary API** (`https://api.dictionaryapi.dev/`).
    - Dual-engine audio playback (`WordAudioPlayer`): plays native MP3 pronunciation when available and seamlessly falls back to Android `TextToSpeech` (TTS) offline or when audio is missing.
    - Immediate grading feedback with visual icons, phonetic transcription, and contextual sentence clues.

3. **Learning Statistics (`StatsScreen`)**
    - Reactive dashboard powered by **Room Database** and Kotlin `Flow`.
    - Displays cumulative sessions, average accuracy percentage, total words mastered, and a chronological session history listing words to review.

4. **Settings & Accessibility (`SettingsScreen`)**
    - Toggle auto-play pronunciation and **High-Contrast Accessibility Mode** (WCAG-inspired high-contrast light and dark Material 3 color schemes).
    - Transparent Privacy & Ethical Data Design notice and one-tap local data reset.

---

## 3. Ethical & Accessibility Alignment (Assessment 2 Continuity)

- **Data Minimization & Zero Personal Identifiers:** Collects no student names, emails, or account logins; requires zero dangerous runtime permissions (only `INTERNET` and `ACCESS_NETWORK_STATE`).
- **Local-First Persistence:** All cached vocabulary (`Room`), practice history (`Room`), and user preferences (`Preferences DataStore`) remain strictly on the user's device.
- **Inclusive Accessibility:** Enforces minimum `48dp` touch targets across interactive controls, provides descriptive `contentDescription` labels for screen readers, and supports system-wide High-Contrast Mode.

---

## 4. Technical Architecture & Stack

- **Architecture:** Single-Activity MVVM with unidirectional data flow (`StateFlow` + `ViewModel`).
- **UI & Navigation:** Jetpack Compose, Material Design 3, Compose Navigation (`NavHost`).
- **Dependency Injection:** Koin (`koin-android`, `koin-androidx-compose`).
- **Networking & Serialization:** Retrofit 2, OkHttp, `kotlinx-serialization-json`.
- **Local Storage:** Room (`@Entity`, `@Dao`, `@Database`, `@TypeConverter`) & Preferences DataStore.

---

## 5. Automated Testing

### Unit Tests (`app/src/test/`)
- `LexiRepositoryTest`: Verifies Room cache-first lookup, Retrofit API mapping, offline fallback resilience, and session history persistence.
- `StatsAndSpellingTest`: Verifies case-insensitive/whitespace-trimmed spelling evaluation and `StatsViewModel` metric aggregation.
- Run via terminal: `./gradlew testDebugUnitTest`

### Compose GUI Tests (`app/src/androidTest/`)
- `LexiSkillUiTest`: Uses `createComposeRule()` to test difficulty selection on `LandingContent`, spelling submission and feedback rendering on `ActivityContent`, and accessibility/privacy visibility on `SettingsContent`.
- Run via terminal (with emulator connected): `./gradlew connectedDebugAndroidTest`