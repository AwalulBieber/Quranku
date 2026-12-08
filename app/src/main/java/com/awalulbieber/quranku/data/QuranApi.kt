package com.awalulbieber.quranku.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

private const val QURANKU_API_BASE_URL = "https://quranku-api-git-main-awalul-bieber.vercel.app/"

interface QuranService {
    @GET("api/chapters")
    suspend fun getChapters(): ChaptersResponse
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
