package au.edu.jcu.cp3406.lexiskill.di

import androidx.room.Room
import au.edu.jcu.cp3406.lexiskill.data.local.LexiDatabase
import au.edu.jcu.cp3406.lexiskill.data.local.UserPreferencesRepository
import au.edu.jcu.cp3406.lexiskill.data.remote.DictionaryApiService
import au.edu.jcu.cp3406.lexiskill.data.repository.LexiRepository
import au.edu.jcu.cp3406.lexiskill.data.repository.LexiRepositoryImpl
import au.edu.jcu.cp3406.lexiskill.ui.screens.activity.ActivityViewModel
import au.edu.jcu.cp3406.lexiskill.ui.screens.landing.LandingViewModel
import au.edu.jcu.cp3406.lexiskill.ui.screens.settings.SettingsViewModel
import au.edu.jcu.cp3406.lexiskill.ui.screens.stats.StatsViewModel
import au.edu.jcu.cp3406.lexiskill.util.WordAudioPlayer
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

val appModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }

    single {
        val json: Json = get()
        Retrofit.Builder()
            .baseUrl("https://api.dictionaryapi.dev/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    single<DictionaryApiService> {
        get<Retrofit>().create(DictionaryApiService::class.java)
    }

    single {
        Room.databaseBuilder(
            androidContext(),
            LexiDatabase::class.java,
            "lexiskill_database"
        ).build()
    }

    single { get<LexiDatabase>().lexiDao() }

    single<LexiRepository> { LexiRepositoryImpl(apiService = get(), dao = get()) }

    single { UserPreferencesRepository(androidContext()) }

    single { WordAudioPlayer(androidContext()) }

    viewModel { LandingViewModel(repository = get(), preferencesRepository = get()) }
    viewModel { ActivityViewModel(repository = get(), preferencesRepository = get(), audioPlayer = get()) }
    viewModel { SettingsViewModel(repository = get(), preferencesRepository = get()) }
    viewModel { StatsViewModel(repository = get()) }
}