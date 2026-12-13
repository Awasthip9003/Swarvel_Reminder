package com.example.news

enum class NewsTopic {
  TOP_HEADLINES,
  INDIA,
  MAHARASHTRA,
  SPORTS,
  TECHNOLOGY,
}

data class NewsArticle(
  val id: String,
  val title: String,
  val summary: String,
  val source: String,
  val publishedAtMillis: Long,
  val link: String,
  val isImportant: Boolean = false,
)

enum class OnThisDayType {
  BIRTH,
  DEATH,
  EVENT,
}

data class OnThisDayItem(
  val id: String,
  val year: Int,
  val title: String,
  val description: String,
  val summary: String,
  val type: OnThisDayType,
  val articleUrl: String,
  val isIndiaRelevant: Boolean = false,
)

data class OnThisDayFeed(
  val month: Int,
  val day: Int,
  val births: List<OnThisDayItem>,
  val deaths: List<OnThisDayItem>,
  val events: List<OnThisDayItem>,
) {
  val totalCount: Int
    get() = births.size + deaths.size + events.size
}
