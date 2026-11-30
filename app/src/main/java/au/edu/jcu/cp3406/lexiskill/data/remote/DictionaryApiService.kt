package au.edu.jcu.cp3406.lexiskill.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

interface DictionaryApiService {
    @GET("api/v2/entries/en/{word}")
    suspend fun getWordDefinition(@Path("word") word: String): List<DictionaryEntryDto>
}