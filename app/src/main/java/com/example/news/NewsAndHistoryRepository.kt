package com.example.news

import com.example.data.AppLanguage
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.JsonReader
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.io.IOException
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.Buffer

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

private data class CachedNewsEntry(
  val articles: List<NewsArticle>,
  val fetchedAtMillis: Long,
)

private data class CachedOnThisDayEntry(
  val feed: OnThisDayFeed,
  val fetchedAtMillis: Long,
)

class NewsAndHistoryRepository(
  private val client: OkHttpClient =
    OkHttpClient.Builder()
      .followRedirects(true)
      .followSslRedirects(true)
      .connectTimeout(20, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .build(),
  private val cacheDir: File? = null,
) {
  private val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val onThisDayAdapter = moshi.adapter(WikimediaOnThisDayResponse::class.java)
  private val cachedNewsAdapter = moshi.adapter(CachedNewsEntry::class.java)
  private val cachedOnThisDayAdapter = moshi.adapter(CachedOnThisDayEntry::class.java)

  private val newsCache = ConcurrentHashMap<Pair<AppLanguage, NewsTopic>, CachedNewsEntry>()
  private val onThisDayCache = ConcurrentHashMap<Triple<AppLanguage, Int, Int>, CachedOnThisDayEntry>()
  private val diskCacheLock = Any()

  fun loadCachedNews(language: AppLanguage, topic: NewsTopic): Pair<List<NewsArticle>, Long>? {
    val cacheKey = language to topic
    newsCache[cacheKey]?.let {
      if (it.articles.isNotEmpty()) return it.articles to it.fetchedAtMillis
    }
    val diskEntry = readNewsDiskCache(language, topic) ?: return null
    if (diskEntry.articles.isEmpty()) return null
    newsCache[cacheKey] = diskEntry
    return diskEntry.articles to diskEntry.fetchedAtMillis
  }

  fun loadCachedOnThisDay(month: Int, day: Int, language: AppLanguage): Pair<OnThisDayFeed, Long>? {
    val safeMonth = month.coerceIn(1, 12)
    val safeDay = day.coerceIn(1, 31)
    val cacheKey = Triple(language, safeMonth, safeDay)
    onThisDayCache[cacheKey]?.let {
      return it.feed to it.fetchedAtMillis
    }
    val diskEntry = readOnThisDayDiskCache(language, safeMonth, safeDay) ?: return null
    onThisDayCache[cacheKey] = diskEntry
    return diskEntry.feed to diskEntry.fetchedAtMillis
  }

  suspend fun fetchDailyNews(
    language: AppLanguage,
    topic: NewsTopic,
    forceRefresh: Boolean = false,
  ): Result<List<NewsArticle>> =
    withContext(Dispatchers.IO) {
      val cacheKey = language to topic
      val now = System.currentTimeMillis()
      if (!forceRefresh) {
        val existing = newsCache[cacheKey] ?: readNewsDiskCache(language, topic)?.also { newsCache[cacheKey] = it }
        if (existing != null && existing.articles.isNotEmpty() && now - existing.fetchedAtMillis < NEWS_CACHE_TTL_MS) {
          return@withContext Result.success(existing.articles)
        }
      }
      runCatching {
        val candidateUrls = buildCandidateNewsUrls(language, topic)
        var lastError: Throwable? = null
        var parsedArticles: List<NewsArticle> = emptyList()

        for (url in candidateUrls) {
          val attempt =
            runCatching {
              val request =
                Request.Builder()
                  .url(url)
                  .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36",
                  )
                  .header(
                    "Accept",
                    "application/rss+xml, application/atom+xml, application/xml, text/xml;q=0.9, */*;q=0.8",
                  )
                  .build()
              client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                  throw IOException("HTTP ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                DailyNewsRssParser.parse(body, maxItems = 25)
              }
            }
          attempt.fold(
            onSuccess = { items ->
              if (items.isNotEmpty()) {
                parsedArticles = items
              }
            },
            onFailure = { err -> lastError = err },
          )
          if (parsedArticles.isNotEmpty()) break
        }

        if (parsedArticles.isEmpty()) {
          throw (lastError ?: IOException("No headlines available from news feeds"))
        }

        val entry = CachedNewsEntry(parsedArticles, System.currentTimeMillis())
        newsCache[cacheKey] = entry
        writeNewsDiskCache(language, topic, entry)
        parsedArticles
      }
    }

  suspend fun fetchOnThisDay(
    month: Int,
    day: Int,
    language: AppLanguage = AppLanguage.ENGLISH,
    forceRefresh: Boolean = false,
  ): Result<OnThisDayFeed> =
    withContext(Dispatchers.IO) {
      val safeMonth = month.coerceIn(1, 12)
      val safeDay = day.coerceIn(1, 31)
      val cacheKey = Triple(language, safeMonth, safeDay)
      val now = System.currentTimeMillis()
      if (!forceRefresh) {
        val existing =
          onThisDayCache[cacheKey]
            ?: readOnThisDayDiskCache(language, safeMonth, safeDay)?.also { onThisDayCache[cacheKey] = it }
        if (existing != null && now - existing.fetchedAtMillis < ON_THIS_DAY_CACHE_TTL_MS) {
          return@withContext Result.success(existing.feed)
        }
      }
      runCatching {
        val mm = String.format(Locale.US, "%02d", safeMonth)
        val dd = String.format(Locale.US, "%02d", safeDay)

        // 1. Try native Wikimedia OnThisDay feed in the selected language first (mr / hi / en).
        val nativeDto =
          if (language != AppLanguage.ENGLISH) {
            fetchWikimediaOnThisDayDto(language.code, mm, dd)
          } else {
            null
          }

        val feed =
          if (nativeDto != null && hasAnyEntries(nativeDto)) {
            mapToFeed(safeMonth, safeDay, nativeDto)
          } else {
            // 2. Fallback to English Wikimedia feed and localize entries into user's chosen language.
            val englishDto =
              fetchWikimediaOnThisDayDto("en", mm, dd)
                ?: throw IOException("Unable to fetch Wikimedia On This Day feed")
            val rawFeed = mapToFeed(safeMonth, safeDay, englishDto)
            if (language == AppLanguage.ENGLISH) {
              rawFeed
            } else {
              localizeFeed(rawFeed, targetLangCode = language.code)
            }
          }

        val entry = CachedOnThisDayEntry(feed, System.currentTimeMillis())
        onThisDayCache[cacheKey] = entry
        writeOnThisDayDiskCache(language, safeMonth, safeDay, entry)
        feed
      }
    }

  private fun newsDiskFile(language: AppLanguage, topic: NewsTopic): File? {
    val root = cacheDir ?: return null
    val dir = File(root, "news_cache").apply { mkdirs() }
    return File(dir, "news_${language.code}_${topic.name.lowercase(Locale.US)}.json")
  }

  private fun onThisDayDiskFile(language: AppLanguage, month: Int, day: Int): File? {
    val root = cacheDir ?: return null
    val dir = File(root, "news_cache").apply { mkdirs() }
    return File(dir, "otd_${language.code}_${month}_$day.json")
  }

  private fun readNewsDiskCache(language: AppLanguage, topic: NewsTopic): CachedNewsEntry? =
    synchronized(diskCacheLock) {
      val file = newsDiskFile(language, topic) ?: return null
      if (!file.exists()) return null
      return runCatching { cachedNewsAdapter.fromJson(file.readText()) }.getOrNull()
    }

  private fun writeNewsDiskCache(language: AppLanguage, topic: NewsTopic, entry: CachedNewsEntry) {
    synchronized(diskCacheLock) {
      val file = newsDiskFile(language, topic) ?: return
      runCatching { file.writeText(cachedNewsAdapter.toJson(entry)) }
    }
  }

  private fun readOnThisDayDiskCache(
    language: AppLanguage,
    month: Int,
    day: Int,
  ): CachedOnThisDayEntry? =
    synchronized(diskCacheLock) {
      val file = onThisDayDiskFile(language, month, day) ?: return null
      if (!file.exists()) return null
      return runCatching { cachedOnThisDayAdapter.fromJson(file.readText()) }.getOrNull()
    }

  private fun writeOnThisDayDiskCache(
    language: AppLanguage,
    month: Int,
    day: Int,
    entry: CachedOnThisDayEntry,
  ) {
    synchronized(diskCacheLock) {
      val file = onThisDayDiskFile(language, month, day) ?: return
      runCatching { file.writeText(cachedOnThisDayAdapter.toJson(entry)) }
    }
  }

  private fun fetchWikimediaOnThisDayDto(
    langCode: String,
    mm: String,
    dd: String,
  ): WikimediaOnThisDayResponse? {
    val urls =
      listOf(
        "https://api.wikimedia.org/feed/v1/wikipedia/$langCode/onthisday/all/$mm/$dd",
        "https://$langCode.wikipedia.org/api/rest_v1/feed/onthisday/all/$mm/$dd",
      )
    for (url in urls) {
      val request =
        Request.Builder()
          .url(url)
          .header("User-Agent", "SwarVelAndroidApp/1.1 (https://github.com/Awasthip9003/Swarvel_Reminder)")
          .header("Accept", "application/json")
          .build()
      val dto =
        runCatching {
          client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@use null
            val rawJson = response.body?.string().orEmpty()
            onThisDayAdapter.fromJson(rawJson)
          }
        }.getOrNull()
      if (dto != null && hasAnyEntries(dto)) {
        return dto
      }
    }
    return null
  }

  private fun hasAnyEntries(dto: WikimediaOnThisDayResponse): Boolean =
    dto.births.isNotEmpty() || dto.deaths.isNotEmpty() || dto.events.isNotEmpty() || dto.selected.isNotEmpty()

  private suspend fun localizeFeed(feed: OnThisDayFeed, targetLangCode: String): OnThisDayFeed =
    coroutineScope {
      val birthsDeferred = async(Dispatchers.IO) {
        localizeItems(feed.births.take(15), targetLangCode) + feed.births.drop(15)
      }
      val deathsDeferred = async(Dispatchers.IO) {
        localizeItems(feed.deaths.take(15), targetLangCode) + feed.deaths.drop(15)
      }
      val eventsDeferred = async(Dispatchers.IO) {
        localizeItems(feed.events.take(12), targetLangCode) + feed.events.drop(12)
      }
      feed.copy(
        births = birthsDeferred.await(),
        deaths = deathsDeferred.await(),
        events = eventsDeferred.await(),
      )
    }

  private fun localizeItems(items: List<OnThisDayItem>, targetLangCode: String): List<OnThisDayItem> {
    if (items.isEmpty()) return items
    // Translate compact "title — summary" lines in small chunks to stay fast and respect URL length.
    val translatedItems = items.toMutableList()
    val chunkSize = 5
    var offset = 0
    while (offset < items.size) {
      val chunk = items.subList(offset, minOf(offset + chunkSize, items.size))
      val payload =
        chunk.mapIndexed { idx, item ->
          val cleanTitle = item.title.replace("\n", " ").trim()
          val cleanSummary =
            item.summary.replace("\n", " ").trim().take(220)
          "#$idx# $cleanTitle — $cleanSummary"
        }.joinToString("\n")

      val translatedBlock = translateText(payload, targetLangCode)
      if (!translatedBlock.isNullOrBlank()) {
        val lines = translatedBlock.lines().map { it.trim() }.filter { it.isNotEmpty() }
        chunk.forEachIndexed { localIdx, original ->
          val matchedLine =
            lines.firstOrNull { it.startsWith("#$localIdx#") || it.startsWith("# $localIdx #") }
              ?: lines.getOrNull(localIdx)
          if (!matchedLine.isNullOrBlank()) {
            val cleaned = matchedLine.replace(Regex("^#\\s*\\d+\\s*#\\s*"), "").trim()
            val dashMatch = Regex("\\s*[—–]\\s*|\\s+-\\s+").find(cleaned)
            if (dashMatch != null && dashMatch.range.first > 0) {
              val newTitle = cleaned.substring(0, dashMatch.range.first).trim()
              val newSummary = cleaned.substring(dashMatch.range.last + 1).trim()
              translatedItems[offset + localIdx] =
                original.copy(
                  title = newTitle.ifBlank { original.title },
                  summary = newSummary.ifBlank { original.summary },
                )
            } else if (cleaned.isNotBlank()) {
              translatedItems[offset + localIdx] = original.copy(summary = cleaned)
            }
          }
        }
      }
      offset += chunkSize
    }
    return translatedItems
  }

  private fun translateText(text: String, targetLangCode: String): String? {
    if (text.isBlank()) return null
    return runCatching {
      val encoded = URLEncoder.encode(text, "UTF-8")
      val url =
        "https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&tl=$targetLangCode&dt=t&q=$encoded"
      val request =
        Request.Builder()
          .url(url)
          .header("User-Agent", "SwarVelAndroidApp/1.1")
          .build()
      client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) return@use null
        val body = response.body?.string().orEmpty()
        parseGoogleTranslatePayload(body)
      }
    }.getOrNull()
  }

  companion object {
    private const val NEWS_CACHE_TTL_MS = 2 * 60_000L
    private const val ON_THIS_DAY_CACHE_TTL_MS = 30 * 60_000L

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

    internal fun parseGoogleTranslatePayload(rawJson: String): String {
      if (rawJson.isBlank()) return ""
      return runCatching {
        val reader = JsonReader.of(Buffer().writeUtf8(rawJson))
        reader.isLenient = true
        buildString {
          if (reader.peek() != JsonReader.Token.BEGIN_ARRAY) return@buildString
          reader.beginArray()
          if (reader.hasNext() && reader.peek() == JsonReader.Token.BEGIN_ARRAY) {
            reader.beginArray()
            while (reader.hasNext()) {
              if (reader.peek() == JsonReader.Token.BEGIN_ARRAY) {
                reader.beginArray()
                if (reader.hasNext() && reader.peek() == JsonReader.Token.STRING) {
                  append(reader.nextString())
                }
                while (reader.hasNext()) {
                  reader.skipValue()
                }
                reader.endArray()
              } else {
                reader.skipValue()
              }
            }
            reader.endArray()
          }
          reader.close()
        }.trim()
      }.getOrDefault("")
    }

    fun buildCandidateNewsUrls(language: AppLanguage, topic: NewsTopic): List<String> {
      val primary = buildGoogleNewsRssUrl(language, topic)
      val secondaryLocalizedTop =
        if (topic != NewsTopic.TOP_HEADLINES) {
          buildGoogleNewsRssUrl(language, NewsTopic.TOP_HEADLINES)
        } else {
          null
        }
      val regionalRss =
        when (language) {
          AppLanguage.MARATHI -> "https://feeds.bbci.co.uk/marathi/rss.xml"
          AppLanguage.HINDI -> "https://feeds.bbci.co.uk/hindi/rss.xml"
          AppLanguage.ENGLISH -> "https://feeds.bbci.co.uk/news/world/asia/india/rss.xml"
        }
      val englishFallback =
        if (language != AppLanguage.ENGLISH) {
          buildGoogleNewsRssUrl(AppLanguage.ENGLISH, topic)
        } else {
          null
        }
      return listOfNotNull(primary, secondaryLocalizedTop, regionalRss, englishFallback).distinct()
    }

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
