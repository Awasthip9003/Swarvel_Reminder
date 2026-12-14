package com.example.news

import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource

object DailyNewsRssParser {

  private val RFC_DATE_FORMATS =
    listOf(
      "EEE, dd MMM yyyy HH:mm:ss zzz",
      "EEE, dd MMM yyyy HH:mm:ss Z",
      "EEE, d MMM yyyy HH:mm:ss zzz",
      "EEE, d MMM yyyy HH:mm:ss Z",
      "EEE, dd MMM yyyy HH:mm zzz",
      "dd MMM yyyy HH:mm:ss zzz",
      "yyyy-MM-dd'T'HH:mm:ss'Z'",
      "yyyy-MM-dd'T'HH:mm:ssXXX",
      "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
    )

  fun parse(xmlContent: String, maxItems: Int = 25): List<NewsArticle> {
    if (xmlContent.isBlank()) return emptyList()
    val factory =
      DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = false
        runCatching {
          setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
          setFeature("http://xml.org/sax/features/external-general-entities", false)
          setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        }
      }
    val builder = factory.newDocumentBuilder()
    val doc = builder.parse(InputSource(StringReader(xmlContent)))
    val itemNodes = doc.getElementsByTagName("item")

    val articles = mutableListOf<NewsArticle>()
    val totalNodes = itemNodes.length
    for (i in 0 until totalNodes) {
      val itemElement = itemNodes.item(i) as? Element ?: continue
      val rawTitle = childText(itemElement, "title").trim()
      if (rawTitle.isEmpty()) continue

      val link = childText(itemElement, "link").trim()
      val sourceTag = childText(itemElement, "source").trim()
      val pubDateRaw = childText(itemElement, "pubDate").trim()
      val rawDescription = childText(itemElement, "description").trim()

      val (cleanTitle, derivedSource) = splitHeadlineAndSource(rawTitle, sourceTag)
      val cleanSummary = stripHtmlAndDecode(rawDescription, cleanTitle)
      val publishedMillis = parsePubDate(pubDateRaw)
      val id = link.ifBlank { "${cleanTitle.hashCode()}_$i" }

      articles +=
        NewsArticle(
          id = id,
          title = cleanTitle,
          summary = cleanSummary,
          source = derivedSource.ifBlank { "Google News" },
          publishedAtMillis = publishedMillis,
          link = link,
          isImportant = false,
        )
    }

    // Fallback for Atom feeds (<entry> instead of <item>)
    if (articles.isEmpty()) {
      val entryNodes = doc.getElementsByTagName("entry")
      for (i in 0 until entryNodes.length) {
        val entry = entryNodes.item(i) as? Element ?: continue
        val rawTitle = childText(entry, "title").trim()
        if (rawTitle.isEmpty()) continue
        val link = extractAtomLink(entry)
        val pubDateRaw =
          childText(entry, "updated").ifBlank { childText(entry, "published") }.trim()
        val rawSummary =
          childText(entry, "summary").ifBlank { childText(entry, "content") }.trim()
        val (cleanTitle, derivedSource) = splitHeadlineAndSource(rawTitle, "")
        val cleanSummary = stripHtmlAndDecode(rawSummary, cleanTitle)
        val publishedMillis = parsePubDate(pubDateRaw)
        val id = link.ifBlank { "${cleanTitle.hashCode()}_atom_$i" }
        articles +=
          NewsArticle(
            id = id,
            title = cleanTitle,
            summary = cleanSummary,
            source = derivedSource.ifBlank { "News" },
            publishedAtMillis = publishedMillis,
            link = link,
            isImportant = false,
          )
      }
    }

    return articles
      .sortedByDescending { it.publishedAtMillis }
      .take(maxItems)
      .mapIndexed { index, article -> article.copy(isImportant = index < 3) }
  }

  private fun extractAtomLink(entry: Element): String {
    val links = entry.getElementsByTagName("link")
    for (i in 0 until links.length) {
      val linkEl = links.item(i) as? Element ?: continue
      val href = linkEl.getAttribute("href").trim()
      if (href.isNotEmpty()) return href
      val text = linkEl.textContent?.trim().orEmpty()
      if (text.isNotEmpty()) return text
    }
    return ""
  }

  private fun childText(parent: Element, tagName: String): String {
    val list = parent.getElementsByTagName(tagName)
    if (list.length == 0) return ""
    val node = list.item(0)
    return if (node?.nodeType == Node.ELEMENT_NODE) node.textContent.orEmpty() else ""
  }

  internal fun splitHeadlineAndSource(rawTitle: String, explicitSource: String): Pair<String, String> {
    val decoded = decodeBasicEntities(rawTitle).trim()
    val lastDash = decoded.lastIndexOf(" - ")
    return if (lastDash > 12) {
      val headline = decoded.substring(0, lastDash).trim()
      val suffixSource = decoded.substring(lastDash + 3).trim()
      headline to explicitSource.ifBlank { suffixSource }
    } else {
      decoded to explicitSource
    }
  }

  internal fun stripHtmlAndDecode(rawHtml: String, duplicateTitle: String): String {
    if (rawHtml.isBlank()) return ""
    val decodedOnce = decodeBasicEntities(rawHtml)
    val noTags =
      decodedOnce
        .replace(Regex("<script[^>]*>.*?</script>", RegexOption.DOT_MATCHES_ALL), " ")
        .replace(Regex("<style[^>]*>.*?</style>", RegexOption.DOT_MATCHES_ALL), " ")
        .replace(Regex("<[^>]+>"), " ")
    val cleaned =
      decodeBasicEntities(noTags)
        .replace('\u00A0', ' ')
        .replace(Regex("\\s+"), " ")
        .trim()
    if (cleaned.isBlank() || cleaned.equals(duplicateTitle, ignoreCase = true)) {
      return ""
    }
    // Google News RSS descriptions often repeat "Headline SourceName"; strip trailing duplicate
    if (cleaned.startsWith(duplicateTitle, ignoreCase = true) && cleaned.length < duplicateTitle.length + 45) {
      return ""
    }
    return cleaned
  }

  private fun decodeBasicEntities(text: String): String =
    text
      .replace("&amp;", "&")
      .replace("&lt;", "<")
      .replace("&gt;", ">")
      .replace("&quot;", "\"")
      .replace("&#39;", "'")
      .replace("&apos;", "'")
      .replace("&nbsp;", " ")
      .replace("&#x27;", "'")
      .replace("&#x2F;", "/")

  internal fun parsePubDate(raw: String): Long {
    if (raw.isBlank()) return 0L
    for (pattern in RFC_DATE_FORMATS) {
      val parsed =
        runCatching {
          SimpleDateFormat(pattern, Locale.ENGLISH).apply { isLenient = true }.parse(raw)?.time
        }.getOrNull()
      if (parsed != null) return parsed
    }
    return 0L
  }
}
