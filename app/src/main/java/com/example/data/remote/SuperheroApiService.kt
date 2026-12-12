package com.example.data.remote

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SuperheroDto(
    val id: Int,
    val name: String,
    val slug: String,
    val powerstats: PowerstatsDto?,
    val appearance: AppearanceDto?,
    val biography: BiographyDto?,
    val work: WorkDto?,
    val connections: ConnectionsDto?,
    val images: ImagesDto?
)

@JsonClass(generateAdapter = true)
data class PowerstatsDto(
    val intelligence: Int?,
    val strength: Int?,
    val speed: Int?,
    val durability: Int?,
    val power: Int?,
    val combat: Int?
)

@JsonClass(generateAdapter = true)
data class AppearanceDto(
    val gender: String?,
    val race: String?,
    val height: List<String>?,
    val weight: List<String>?,
    val eyeColor: String?,
    val hairColor: String?
)

@JsonClass(generateAdapter = true)
data class BiographyDto(
    val fullName: String?,
    val alterEgos: String?,
    val aliases: List<String>?,
    val placeOfBirth: String?,
    val firstAppearance: String?,
    val publisher: String?,
    val alignment: String?
)

@JsonClass(generateAdapter = true)
data class WorkDto(
    val occupation: String?,
    val base: String?
)

@JsonClass(generateAdapter = true)
data class ConnectionsDto(
    val groupAffiliation: String?,
    val relatives: String?
)

@JsonClass(generateAdapter = true)
data class ImagesDto(
    val xs: String?,
    val sm: String?,
    val md: String?,
    val lg: String?
)

interface SuperheroApiService {
    @GET("all.json")
    suspend fun getAllSuperheroes(): List<SuperheroDto>

    companion object {
        private const val BASE_URL = "https://cdn.jsdelivr.net/gh/akabab/superhero-api@0.3.0/api/"

        fun create(): SuperheroApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(SuperheroApiService::class.java)
        }
    }
}
