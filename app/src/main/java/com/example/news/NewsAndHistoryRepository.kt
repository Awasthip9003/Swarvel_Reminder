package com.example.news

import com.example.data.AppLanguage
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.IOException
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

@JsonClass(generateAdapter = true)
data class WikimediaOnThisDayResponse(
  @Json(name = "births") val births: List<OnThisDayEntryDto> = emptyList(),
  @Json(name = "deaths") val deaths: List<OnThisDayEntryDto> = emptyList(),
  @Json(name = "selected") val selected: List<OnThisDayEntryDto> = emptyList(),
  @Json(name = "events") val events: List<OnThisDayEntryDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class OnThisDayEntryDto(
  @Json(name = "text") val text: String = "",
  @Json(name = "year") val year: Int = 0,
  @Json(name = "pages") val pages: List<OnThisDayPageDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class OnThisDayPageDto(
  @Json(name = "titles") val titles: PageTitlesDto? = null,
  @Json(name = "description") val description: String? = null,
  @Json(name = "extract") val extract: String? = null,
  @Json(name = "content_urls") val contentUrls: ContentUrlsDto? = null,
)

@JsonClass(generateAdapter = true)
data class PageTitlesDto(
  @Json(name = "normalized") val normalized: String? = null,
)

@JsonClass(generateAdapter = true)
data class ContentUrlsDto(
  @Json(name = "mobile") val mobile: UrlTargetDto? = null,
  @Json(name = "desktop") val desktop: UrlTargetDto? = null,
)

@JsonClass(generateAdapter = true)
data class UrlTargetDto(
  @Json(name = "page") val page: String? = null,
)

class NewsAndHistoryRepository(
  private val client: OkHttpClient =
    OkHttpClient.Builder()
      .followRedirects(true)
      .followSslRedirects(true)
      .connectTimeout(20, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .build(),
) {
  private val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val onThisDayAdapter = moshi.adapter(WikimediaOnThisDayResponse::class.java)

  private val newsCache = mutableMapOf<Pair<AppLanguage, NewsTopic>, List<NewsArticle>>()
  private val onThisDayCache = mutableMapOf<Pair<Int, Int>, OnThisDayFeed>()

  suspend fun fetchDailyNews(
    language: AppLanguage,
    topic: NewsTopic,
    forceRefresh: Boolean = false,
  ): Result<List<NewsArticle>> =
    withContext(Dispatchers.IO) {
      val cacheKey = language to topic
      if (!forceRefresh) {
        newsCache[cacheKey]?.let { if (it.isNotEmpty()) return@withContext Result.success(it) }
      }
      runCatching {
        val url = buildGoogleNewsRssUrl(language, topic)
        val request =
          Request.Builder()
            .url(url)
            .header(
              "User-Agent",
              "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36",
            )
            .header("Accept", "application/rss+xml, application/xml, text/xml;q=0.9, */*;q=0.8")
            .build()
        client.newCall(request).execute().use { response ->
          if (!response.isSuccessful) {
            throw IOException("HTTP ${response.code}")
          }
          val body = response.body?.string().orEmpty()
          val parsed = DailyNewsRssParser.parse(body, maxItems = 25)
          if (parsed.isNotEmpty()) {
            newsCache[cacheKey] = parsed
          }
          parsed
        }
      }
    }

  suspend fun fetchOnThisDay(
    month: Int,
    day: Int,
    forceRefresh: Boolean = false,
  ): Result<OnThisDayFeed> =
    withContext(Dispatchers.IO) {
      val safeMonth = month.coerceIn(1, 12)
      val safeDay = day.coerceIn(1, 31)
      val cacheKey = safeMonth to safeDay
      if (!forceRefresh) {
        onThisDayCache[cacheKey]?.let { return@withContext Result.success(it) }
      }
      runCatching {
        val mm = String.format(Locale.US, "%02d", safeMonth)
        val dd = String.format(Locale.US, "%02d", safeDay)
        val url = "https://api.wikimedia.org/feed/v1/wikipedia/en/onthisday/all/$mm/$dd"
        val request =
          Request.Builder()
            .url(url)
            .header("User-Agent", "SwarVelAndroidApp/1.0 (https://github.com/awasthipradip)")
            .header("Accept", "application/json")
            .build()
        client.newCall(request).execute().use { response ->
          if (!response.isSuccessful) {
            throw IOException("HTTP ${response.code}")
          }
          val rawJson = response.body?.string().orEmpty()
          val dto =
            onThisDayAdapter.fromJson(rawJson)
              ?: throw IOException("Empty Wikimedia response")
          val feed = mapToFeed(safeMonth, safeDay, dto)
          onThisDayCache[cacheKey] = feed
          feed
        }
      }
    }

  companion object {
    private val INDIA_KEYWORDS =
      listOf(
        "india",
        "indian",
        "maharashtra",
        "marathi",
        "mumbai",
        "pune",
        "delhi",
        "hindi",
        "sanskrit",
        "bengal",
        "tamil",
        "gujarat",
        "kerala",
        "punjab",
        "british raj",
        "mughal",
        "maratha",
      )

    fun buildGoogleNewsRssUrl(language: AppLanguage, topic: NewsTopic): String {
      val (hl, gl, ceid) =
        when (language) {
          AppLanguage.MARATHI -> Triple("mr", "IN", "IN:mr")
          AppLanguage.HINDI -> Triple("hi", "IN", "IN:hi")
          AppLanguage.ENGLISH -> Triple("en-IN", "IN", "IN:en")
        }
      return when (topic) {
        NewsTopic.TOP_HEADLINES ->
          "https://news.google.com/rss?hl=$hl&gl=$gl&ceid=$ceid"
        NewsTopic.INDIA ->
          "https://news.google.com/rss/headlines/section/topic/NATION?hl=$hl&gl=$gl&ceid=$ceid"
        NewsTopic.MAHARASHTRA -> {
          val query =
            when (language) {
              AppLanguage.MARATHI -> "महाराष्ट्र OR मुंबई OR पुणे"
              AppLanguage.HINDI -> "महाराष्ट्र OR मुंबई"
              AppLanguage.ENGLISH -> "Maharashtra OR Mumbai OR Pune"
            }
          val encoded = URLEncoder.encode(query, "UTF-8")
          "https://news.google.com/rss/search?q=$encoded&hl=$hl&gl=$gl&ceid=$ceid"
        }
        NewsTopic.SPORTS ->
          "https://news.google.com/rss/headlines/section/topic/SPORTS?hl=$hl&gl=$gl&ceid=$ceid"
        NewsTopic.TECHNOLOGY ->
          "https://news.google.com/rss/headlines/section/topic/TECHNOLOGY?hl=$hl&gl=$gl&ceid=$ceid"
      }
    }

    internal fun mapToFeed(
      month: Int,
      day: Int,
      dto: WikimediaOnThisDayResponse,
    ): OnThisDayFeed {
      val births =
        mapEntries(dto.births, OnThisDayType.BIRTH, limit = 30)
      val deaths =
        mapEntries(dto.deaths, OnThisDayType.DEATH, limit = 30)
      val combinedEvents =
        if (dto.selected.isNotEmpty()) dto.selected + dto.events else dto.events
      val events =
        mapEntries(combinedEvents.distinctBy { "${it.year}_${it.text}" }, OnThisDayType.EVENT, limit = 25)
      return OnThisDayFeed(
        month = month,
        day = day,
        births = births,
        deaths = deaths,
        events = events,
      )
    }

    private fun mapEntries(
      entries: List<OnThisDayEntryDto>,
      type: OnThisDayType,
      limit: Int,
    ): List<OnThisDayItem> {
      return entries
        .asSequence()
        .filter { it.text.isNotBlank() }
        .mapIndexed { idx, entry ->
          val primaryPage = entry.pages.firstOrNull()
          val pageTitle = primaryPage?.titles?.normalized?.takeIf { it.isNotBlank() }
          val desc = primaryPage?.description?.trim().orEmpty()
          val extract = primaryPage?.extract?.trim().orEmpty()
          val url =
            primaryPage?.contentUrls?.mobile?.page
              ?: primaryPage?.contentUrls?.desktop?.page
              ?: ""
          val combinedLower = "${entry.text} $desc $extract".lowercase(Locale.ENGLISH)
          val indiaRelevant = INDIA_KEYWORDS.any { combinedLower.contains(it) }
          OnThisDayItem(
            id = "${type.name}_${entry.year}_${idx}_${entry.text.hashCode()}",
            year = entry.year,
            title = pageTitle ?: entry.text,
            description = desc,
            summary = if (extract.isNotBlank()) extract else entry.text,
            type = type,
            articleUrl = url,
            isIndiaRelevant = indiaRelevant,
          )
        }
        .sortedWith(
          compareByDescending<OnThisDayItem> { it.isIndiaRelevant }
            .thenByDescending { it.year }
        )
        .take(limit)
        .toList()
    }
  }
}
