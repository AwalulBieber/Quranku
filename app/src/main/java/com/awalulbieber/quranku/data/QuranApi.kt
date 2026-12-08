package com.awalulbieber.quranku.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

private const val QURANKU_API_BASE_URL = "https://quranku-api-git-main-awalul-bieber.vercel.app/"

interface QuranService {
    @GET("api/chapters")
    suspend fun getChapters(): ChaptersResponse

    @GET("api/verses")
    suspend fun getVerses(
        @Query("chapter") chapter: Int,
        @Query("translations") translations: String = "33,57"
    ): VersesResponse
}

data class ChaptersResponse(
    @SerializedName("chapters") val chapters: List<ChapterDto>
)

data class ChapterDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name_simple") val nameSimple: String,
    @SerializedName("name_arabic") val nameArabic: String,
    @SerializedName("verses_count") val versesCount: Int,
    @SerializedName("revelation_place") val revelationPlace: String,
    @SerializedName("translated_name") val translatedName: TranslatedNameDto
)

data class TranslatedNameDto(
    @SerializedName("name") val name: String
)

object QuranApi {
    val service: QuranService by lazy {
        Retrofit.Builder()
            .baseUrl(QURANKU_API_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QuranService::class.java)
    }
}

data class VersesResponse(
    @SerializedName("verses") val verses: List<VerseDto>
)

data class VerseDto(
    @SerializedName("id") val id: Int,
    @SerializedName("verse_number") val verseNumber: Int,
    @SerializedName("verse_key") val verseKey: String,
    @SerializedName("text_uthmani") val arabic: String?,
    @SerializedName("juz_number") val juzNumber: Int,
    @SerializedName("page_number") val pageNumber: Int,
    @SerializedName("translations") val translations: List<VerseTranslationDto> = emptyList()
) {
    fun transliteration(): String = translations.firstOrNull { it.resourceId == 57 }?.text.orEmpty()
    fun indonesian(): String = translations.firstOrNull { it.resourceId == 33 }?.text.orEmpty()
}

data class VerseTranslationDto(
    @SerializedName("resource_id") val resourceId: Int,
    @SerializedName("text") val text: String
)
