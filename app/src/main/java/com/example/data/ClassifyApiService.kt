package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

// =========================================================================
// 1. Nager.Date Public Holidays API (Source: public-apis/public-apis)
//    Endpoint: https://date.nager.at/api/v3/PublicHolidays/{year}/{countryCode}
// =========================================================================

data class NagerHolidayDto(
    @Json(name = "date") val date: String = "",
    @Json(name = "localName") val localName: String = "",
    @Json(name = "name") val name: String = "",
    @Json(name = "countryCode") val countryCode: String = "",
    @Json(name = "global") val global: Boolean = true,
)

interface NagerHolidayApi {
    @GET("api/v3/PublicHolidays/{year}/{countryCode}")
    suspend fun getPublicHolidays(
        @Path("year") year: Int,
        @Path("countryCode") countryCode: String = "ID",
    ): List<NagerHolidayDto>
}

// =========================================================================
// 2. Free Dictionary API (Source: public-apis/public-apis)
//    Endpoint: https://api.dictionaryapi.dev/api/v2/entries/en/{word}
// =========================================================================

data class DictionaryDefinitionDto(
    @Json(name = "definition") val definition: String = "",
    @Json(name = "example") val example: String? = null,
    @Json(name = "synonyms") val synonyms: List<String> = emptyList(),
)

data class DictionaryMeaningDto(
    @Json(name = "partOfSpeech") val partOfSpeech: String = "",
    @Json(name = "definitions") val definitions: List<DictionaryDefinitionDto> = emptyList(),
    @Json(name = "synonyms") val synonyms: List<String> = emptyList(),
)

data class DictionaryEntryDto(
    @Json(name = "word") val word: String = "",
    @Json(name = "phonetic") val phonetic: String? = null,
    @Json(name = "meanings") val meanings: List<DictionaryMeaningDto> = emptyList(),
)

data class DictionarySearchResult(
    val word: String,
    val phonetic: String,
    val meanings: List<DictionaryMeaningResult>,
)

data class DictionaryMeaningResult(
    val partOfSpeech: String,
    val definition: String,
    val example: String?,
    val synonyms: List<String>,
)

interface FreeDictionaryApi {
    @GET("api/v2/entries/en/{word}")
    suspend fun lookupWord(@Path("word") word: String): List<DictionaryEntryDto>
}

object ClassifyNetworkClient {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    val holidayApi: NagerHolidayApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://date.nager.at/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(NagerHolidayApi::class.java)
    }

    val dictionaryApi: FreeDictionaryApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.dictionaryapi.dev/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FreeDictionaryApi::class.java)
    }
}
