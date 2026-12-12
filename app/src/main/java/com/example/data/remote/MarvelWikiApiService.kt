package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class WikiQueryResponse(
    val batchcomplete: Boolean? = null,
    @Json(name = "continue") val continueData: WikiContinueDto? = null,
    val query: WikiQueryBodyDto? = null
)

@JsonClass(generateAdapter = true)
data class WikiContinueDto(
    val gcmcontinue: String? = null,
    val gsroffset: Int? = null
)

@JsonClass(generateAdapter = true)
data class WikiQueryBodyDto(
    val pages: List<WikiPageDto>? = null
)

@JsonClass(generateAdapter = true)
data class WikiPageDto(
    val pageid: Int? = null,
    val title: String? = null,
    val missing: Boolean? = null,
    val thumbnail: WikiThumbnailDto? = null,
    val extract: String? = null,
    val categoryinfo: WikiCategoryInfoDto? = null,
    val revisions: List<WikiRevisionDto>? = null,
    val images: List<WikiImageRefDto>? = null,
    val imageinfo: List<WikiImageInfoDto>? = null
)

@JsonClass(generateAdapter = true)
data class WikiThumbnailDto(
    val source: String? = null,
    val width: Int? = null,
    val height: Int? = null
)

@JsonClass(generateAdapter = true)
data class WikiCategoryInfoDto(
    val pages: Int? = null,
    val size: Int? = null
)

@JsonClass(generateAdapter = true)
data class WikiRevisionDto(
    val slots: WikiSlotsDto? = null
)

@JsonClass(generateAdapter = true)
data class WikiSlotsDto(
    val main: WikiSlotContentDto? = null
)

@JsonClass(generateAdapter = true)
data class WikiSlotContentDto(
    val content: String? = null
)

@JsonClass(generateAdapter = true)
data class WikiImageRefDto(
    val title: String? = null
)

@JsonClass(generateAdapter = true)
data class WikiImageInfoDto(
    val url: String? = null,
    val thumburl: String? = null
)

interface MarvelWikiApiService {

    @GET("api.php")
    suspend fun getCategoryInfo(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("prop") prop: String = "categoryinfo",
        @Query("titles") titles: String = "Category:Earth-616/Characters|Category:Characters"
    ): WikiQueryResponse

    @GET("api.php")
    suspend fun getCategoryCharacters(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("generator") generator: String = "categorymembers",
        @Query("gcmtitle") categoryTitle: String = "Category:Earth-616/Characters",
        @Query("gcmnamespace") namespace: Int = 0,
        @Query("gcmlimit") limit: Int = 36,
        @Query("gcmstartsortkeyprefix") startPrefix: String? = null,
        @Query("gcmcontinue") continueToken: String? = null,
        @Query("prop") prop: String = "pageimages|extracts",
        @Query("pithumbsize") thumbSize: Int = 500,
        @Query("exintro") exIntro: Int = 1,
        @Query("explaintext") exPlainText: Int = 1,
        @Query("exsentences") exSentences: Int = 2
    ): WikiQueryResponse

    @GET("api.php")
    suspend fun searchMarvelCharacters(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("generator") generator: String = "search",
        @Query("gsrsearch") searchQuery: String,
        @Query("gsrnamespace") namespace: Int = 0,
        @Query("gsrlimit") limit: Int = 30,
        @Query("prop") prop: String = "pageimages|extracts",
        @Query("pithumbsize") thumbSize: Int = 500,
        @Query("exintro") exIntro: Int = 1,
        @Query("explaintext") exPlainText: Int = 1,
        @Query("exsentences") exSentences: Int = 2
    ): WikiQueryResponse

    @GET("api.php")
    suspend fun getFullCharacterPage(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("titles") title: String,
        @Query("redirects") redirects: Int = 1,
        @Query("prop") prop: String = "pageimages|revisions|images",
        @Query("pithumbsize") thumbSize: Int = 800,
        @Query("rvprop") rvProp: String = "content",
        @Query("rvslots") rvSlots: String = "main",
        @Query("imlimit") imLimit: Int = 50
    ): WikiQueryResponse

    @GET("api.php")
    suspend fun getCharacterGalleryPage(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("titles") title: String,
        @Query("redirects") redirects: Int = 1,
        @Query("prop") prop: String = "revisions|images",
        @Query("rvprop") rvProp: String = "content",
        @Query("rvslots") rvSlots: String = "main",
        @Query("imlimit") imLimit: Int = 50
    ): WikiQueryResponse

    @GET("api.php")
    suspend fun getCategoryCostumePages(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("generator") generator: String = "categorymembers",
        @Query("gcmtitle") categoryTitle: String,
        @Query("gcmnamespace") namespace: Int = 0,
        @Query("gcmlimit") limit: Int = 50,
        @Query("gcmcontinue") continueToken: String? = null,
        @Query("prop") prop: String = "pageimages|extracts",
        @Query("pithumbsize") thumbSize: Int = 640,
        @Query("exintro") exIntro: Int = 1,
        @Query("explaintext") exPlainText: Int = 1,
        @Query("exsentences") exSentences: Int = 2
    ): WikiQueryResponse

    @GET("api.php")
    suspend fun getCategoryImages(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("generator") generator: String = "categorymembers",
        @Query("gcmtitle") categoryTitle: String,
        @Query("gcmnamespace") namespace: Int = 6,
        @Query("gcmlimit") limit: Int = 50,
        @Query("gcmcontinue") continueToken: String? = null,
        @Query("prop") prop: String = "imageinfo",
        @Query("iiprop") iiProp: String = "url",
        @Query("iiurlwidth") iiUrlWidth: Int = 640
    ): WikiQueryResponse

    @GET("api.php")
    suspend fun getImageUrls(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("titles") fileTitles: String,
        @Query("prop") prop: String = "imageinfo",
        @Query("iiprop") iiProp: String = "url",
        @Query("iiurlwidth") iiUrlWidth: Int = 640
    ): WikiQueryResponse

    companion object {
        private const val BASE_URL = "https://marvel.fandom.com/"

        fun create(): MarvelWikiApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("User-Agent", "MarvelCodexAndroid/1.0 (Educational Comic Encyclopedia)")
                        .build()
                    chain.proceed(request)
                }
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(MarvelWikiApiService::class.java)
        }
    }
}
