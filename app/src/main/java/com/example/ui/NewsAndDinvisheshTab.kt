package com.example.ui

import android.content.Intent
import android.net.Uri
import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.news.NewsArticle
import com.example.news.NewsTopic
import com.example.news.OnThisDayItem
import com.example.news.OnThisDayType
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.HeroMidDark
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartDark
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.RubyPrimary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class NewsSection {
  DAILY_NEWS,
  ON_THIS_DAY,
}

private enum class OnThisDayFilter {
  ALL,
  BIRTH,
  DEATH,
  EVENT,
}

@Composable
fun NewsAndDinvisheshTab(
  newsUiState: NewsUiState,
  language: AppLanguage,
  strings: UiStrings,
  selectedSection: NewsSection,
  onSelectSection: (NewsSection) -> Unit,
  onSelectTopic: (NewsTopic) -> Unit,
  onRefreshNews: () -> Unit,
  onListenTopHeadlines: (List<NewsArticle>) -> Unit,
  onListenText: (String) -> Unit,
  onAddNewsReminder: (String) -> Unit,
  onShiftOnThisDayDate: (Int) -> Unit,
  onRefreshOnThisDay: () -> Unit,
  isSpeaking: Boolean = false,
  onStopSpeaking: () -> Unit = {},
  isOnline: Boolean = true,
  currentTimeMillis: Long = System.currentTimeMillis(),
) {
  var onThisDayFilter by rememberSaveable { mutableStateOf(OnThisDayFilter.ALL) }
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val feed = newsUiState.onThisDayFeed
  val visibleOnThisDayItems =
    remember(feed, onThisDayFilter) {
      if (feed == null) {
        emptyList()
      } else {
        when (onThisDayFilter) {
          OnThisDayFilter.ALL -> {
            val topBirths = feed.births.take(10)
            val topDeaths = feed.deaths.take(10)
            val topEvents = feed.events.take(8)
            val merged = mutableListOf<OnThisDayItem>()
            val maxBD = maxOf(topBirths.size, topDeaths.size)
            for (i in 0 until maxBD) {
              if (i < topBirths.size) merged += topBirths[i]
              if (i < topDeaths.size) merged += topDeaths[i]
            }
            merged + topEvents
          }
          OnThisDayFilter.BIRTH -> feed.births
          OnThisDayFilter.DEATH -> feed.deaths
          OnThisDayFilter.EVENT -> feed.events
        }
      }
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 108.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // 1. Segmented Switch: Daily News vs Births & Deaths
      item(key = "news_section_switcher") {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            SectionSegmentButton(
              label = strings.newsTabDaily,
              icon = Icons.Rounded.Newspaper,
              selected = selectedSection == NewsSection.DAILY_NEWS,
              modifier = Modifier.weight(1f).testTag("news_segment_news"),
              onClick = { onSelectSection(NewsSection.DAILY_NEWS) },
            )
            SectionSegmentButton(
              label = strings.newsTabBirthDeath,
              icon = Icons.Rounded.Cake,
              selected = selectedSection == NewsSection.ON_THIS_DAY,
              modifier = Modifier.weight(1f).testTag("news_segment_onthisday"),
              onClick = { onSelectSection(NewsSection.ON_THIS_DAY) },
            )
          }
        }
      }

      if (selectedSection == NewsSection.DAILY_NEWS) {
        // 2A. News Hero Actions & Topic Filters
        item(key = "news_hero_header") {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.Transparent,
            shadowElevation = 4.dp,
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                  Brush.linearGradient(
                    if (isDark) listOf(HeroStartDark, HeroMidDark)
                    else listOf(HeroStartLight, HeroMidLight)
                  )
                ),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = strings.newsTabDaily,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color.White,
                )
                val updatedSubtext =
                  remember(newsUiState.lastNewsUpdatedMillis, isOnline, language) {
                    if (!isOnline) {
                      strings.statusOffline
                    } else if (newsUiState.lastNewsUpdatedMillis > 0L) {
                      val t =
                        SimpleDateFormat("h:mm a", Locale.getDefault())
                          .format(Date(newsUiState.lastNewsUpdatedMillis))
                      strings.lastUpdatedLabel(t)
                    } else {
                      strings.newsImportantBadge
                    }
                  }
                Text(
                  text = updatedSubtext,
                  style = MaterialTheme.typography.labelMedium,
                  color = Color.White.copy(alpha = 0.88f),
                )
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                if (isSpeaking) {
                  FilledTonalButton(
                    onClick = onStopSpeaking,
                    colors =
                      ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color.White,
                        contentColor = RubyPrimary,
                      ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier =
                      Modifier.minimumInteractiveComponentSize().testTag("news_stop_voice_btn"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.StopCircle,
                      contentDescription = strings.stopVoiceBtn,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                      text = strings.stopVoiceBtn,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                } else if (newsUiState.articles.isNotEmpty()) {
                  FilledTonalButton(
                    onClick = { onListenTopHeadlines(newsUiState.articles) },
                    colors =
                      ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color.White,
                        contentColor = RubyPrimary,
                      ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier =
                      Modifier.minimumInteractiveComponentSize().testTag("listen_news_headlines_btn"),
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                      contentDescription = strings.newsListenHeadlinesBtn,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                      text = strings.newsListenHeadlinesBtn,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
                IconButton(
                  onClick = onRefreshNews,
                  modifier =
                    Modifier.clip(CircleShape)
                      .background(Color.White.copy(alpha = 0.18f))
                      .minimumInteractiveComponentSize()
                      .testTag("refresh_news_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = strings.newsRefreshDesc,
                    tint = Color.White,
                  )
                }
              }
            }
          }
        }

        item(key = "news_topics_row") {
          NewsTopicsFilterRow(
            selectedTopic = newsUiState.selectedTopic,
            strings = strings,
            onSelectTopic = onSelectTopic,
          )
        }

        when {
          newsUiState.isLoadingNews && newsUiState.articles.isEmpty() -> {
            item(key = "news_loading") {
              LoadingFeedCard(message = strings.newsLoadingMsg)
            }
          }
          newsUiState.articles.isEmpty() -> {
            item(key = "news_error") {
              ErrorRetryCard(
                message = strings.newsErrorMsg,
                retryLabel = strings.retryBtn,
                onRetry = onRefreshNews,
              )
            }
          }
          else -> {
            if (newsUiState.isLoadingNews) {
              item(key = "news_refreshing_indicator") {
                LinearProgressIndicator(
                  modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp)),
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
            items(newsUiState.articles, key = { "news_${it.id}" }) { article ->
              NewsArticleCard(
                article = article,
                strings = strings,
                currentTimeMillis = currentTimeMillis,
                onListen = {
                  val speech =
                    if (article.summary.isNotBlank()) "${article.title}. ${article.summary}"
                    else article.title
                  onListenText(speech)
                },
                onSetReminder = { onAddNewsReminder(article.title) },
              )
            }
          }
        }
      } else {
        // 2B. On This Day: Births, Deaths & Historical Events
        item(key = "onthisday_date_bar") {
          OnThisDayDateHeaderCard(
            month = newsUiState.onThisDayMonth,
            day = newsUiState.onThisDayDay,
            language = language,
            strings = strings,
            onPrevDay = { onShiftOnThisDayDate(-1) },
            onNextDay = { onShiftOnThisDayDate(1) },
            onRefresh = onRefreshOnThisDay,
          )
        }

        val feed = newsUiState.onThisDayFeed
        item(key = "onthisday_filter_chips") {
          OnThisDayFilterRow(
            selected = onThisDayFilter,
            birthsCount = feed?.births?.size ?: 0,
            deathsCount = feed?.deaths?.size ?: 0,
            eventsCount = feed?.events?.size ?: 0,
            strings = strings,
            onSelect = { onThisDayFilter = it },
          )
        }

        when {
          newsUiState.isLoadingOnThisDay && feed == null -> {
            item(key = "onthisday_loading") {
              LoadingFeedCard(message = strings.newsLoadingMsg)
            }
          }
          feed == null -> {
            item(key = "onthisday_error") {
              ErrorRetryCard(
                message = strings.onThisDayErrorMsg,
                retryLabel = strings.retryBtn,
                onRetry = onRefreshOnThisDay,
              )
            }
          }
          else -> {
            if (newsUiState.isLoadingOnThisDay) {
              item(key = "onthisday_refreshing_indicator") {
                LinearProgressIndicator(
                  modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp)),
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
            if (visibleOnThisDayItems.isEmpty()) {
              item(key = "onthisday_empty") {
                Surface(
                  shape = RoundedCornerShape(18.dp),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = strings.onThisDayEmptyMsg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                  )
                }
              }
            } else {
              items(visibleOnThisDayItems, key = { "otd_${it.id}" }) { entry ->
                OnThisDayItemCard(
                  item = entry,
                  strings = strings,
                  onListen = {
                    val typeWord =
                      when (entry.type) {
                        OnThisDayType.BIRTH -> strings.onThisDayBirthBadge
                        OnThisDayType.DEATH -> strings.onThisDayDeathBadge
                        OnThisDayType.EVENT -> strings.onThisDayEventBadge
                      }
                    onListenText("${entry.year}, $typeWord. ${entry.title}. ${entry.summary}")
                  },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun TodayNewsAndHistoryPreviewCard(
  newsUiState: NewsUiState,
  strings: UiStrings,
  currentTimeMillis: Long = System.currentTimeMillis(),
  onOpenDailyNews: () -> Unit,
  onOpenBirthsDeaths: () -> Unit,
) {
  val latestHeadlines = newsUiState.articles.take(2)
  val feed = newsUiState.onThisDayFeed
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    shadowElevation = 2.dp,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onOpenDailyNews)
        .testTag("today_news_preview_card"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.horizontalGradient(
              listOf(
                RubyPrimary.copy(alpha = if (isDark) 0.16f else 0.06f),
                AmberAccent.copy(alpha = if (isDark) 0.12f else 0.05f),
              )
            )
          )
          .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Rounded.Newspaper,
            contentDescription = strings.todayNewsCardTitle,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = strings.todayNewsCardTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier =
            Modifier.clip(RoundedCornerShape(999.dp))
              .clickable(onClick = onOpenDailyNews)
              .minimumInteractiveComponentSize()
              .testTag("today_open_news_cta"),
        ) {
          Text(
            text = strings.todayNewsCardCta,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }

      latestHeadlines.forEach { headline ->
        val relTime =
          if (headline.publishedAtMillis > 0L) {
            DateUtils.getRelativeTimeSpanString(
              headline.publishedAtMillis,
              currentTimeMillis,
              DateUtils.MINUTE_IN_MILLIS,
            ).toString()
          } else {
            ""
          }
        val suffix =
          if (relTime.isNotBlank()) "${headline.source} • $relTime" else headline.source
        Text(
          text = "• ${headline.title} ($suffix)",
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (feed != null) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable(onClick = onOpenBirthsDeaths)
              .minimumInteractiveComponentSize()
              .testTag("today_open_births_deaths_chip"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Rounded.Cake,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = strings.todayNewsBirthsDeathsSummary(feed.births.size, feed.deaths.size),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SectionSegmentButton(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
    shadowElevation = if (selected) 2.dp else 0.dp,
    modifier =
      modifier
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(17.dp),
      )
      Spacer(Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun NewsTopicsFilterRow(
  selectedTopic: NewsTopic,
  strings: UiStrings,
  onSelectTopic: (NewsTopic) -> Unit,
) {
  val topics =
    listOf(
      NewsTopic.TOP_HEADLINES to strings.newsTopicTop,
      NewsTopic.MAHARASHTRA to strings.newsTopicMaharashtra,
      NewsTopic.INDIA to strings.newsTopicIndia,
      NewsTopic.SPORTS to strings.newsTopicSports,
      NewsTopic.TECHNOLOGY to strings.newsTopicTech,
    )
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    topics.forEach { (topic, label) ->
      val selected = topic == selectedTopic
      Surface(
        shape = RoundedCornerShape(999.dp),
        color =
          if (selected) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surface,
        border =
          BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
          ),
        modifier =
          Modifier.clip(RoundedCornerShape(999.dp))
            .clickable { onSelectTopic(topic) }
            .minimumInteractiveComponentSize()
            .testTag("news_topic_${topic.name.lowercase()}"),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          color =
            if (selected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
      }
    }
  }
}

@Composable
private fun NewsArticleCard(
  article: NewsArticle,
  strings: UiStrings,
  currentTimeMillis: Long,
  onListen: () -> Unit,
  onSetReminder: () -> Unit,
) {
  val context = LocalContext.current
  val minuteKey = currentTimeMillis / 60_000L
  val relativeTime =
    remember(article.publishedAtMillis, minuteKey) {
      DateUtils.getRelativeTimeSpanString(
        article.publishedAtMillis,
        currentTimeMillis,
        DateUtils.MINUTE_IN_MILLIS,
      ).toString()
    }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (article.isImportant) 1.4.dp else 1.dp,
        color =
          if (article.isImportant) CoralAccentStart.copy(alpha = 0.55f)
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
      ),
    shadowElevation = if (article.isImportant) 3.dp else 1.dp,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable {
          if (article.link.isNotBlank()) {
            runCatching {
              context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(article.link)))
            }
          }
        }
        .testTag("news_article_${article.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f),
        ) {
          if (article.isImportant) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = CoralAccentStart.copy(alpha = 0.16f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = CoralAccentEnd,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = strings.newsImportantBadge,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = CoralAccentEnd,
                )
              }
            }
          }
          Text(
            text = article.source,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = relativeTime,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Text(
        text = article.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )

      if (article.summary.isNotBlank()) {
        Text(
          text = article.summary,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onListen,
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = strings.announceNow,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(strings.announceNow, style = MaterialTheme.typography.labelMedium)
        }

        TextButton(
          onClick = onSetReminder,
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.Rounded.AddAlarm,
            contentDescription = strings.newsRemindBtn,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(strings.newsRemindBtn, style = MaterialTheme.typography.labelMedium)
        }

        Spacer(Modifier.weight(1f))

        if (article.link.isNotBlank()) {
          TextButton(
            onClick = {
              runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(article.link)))
              }
            },
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text(
              text = strings.newsReadFullBtn,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
              contentDescription = strings.newsReadFullBtn,
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OnThisDayDateHeaderCard(
  month: Int,
  day: Int,
  language: AppLanguage,
  strings: UiStrings,
  onPrevDay: () -> Unit,
  onNextDay: () -> Unit,
  onRefresh: () -> Unit,
) {
  val dateLabel =
    remember(month, day, language) {
      val locale =
        when (language) {
          AppLanguage.MARATHI -> Locale("mr", "IN")
          AppLanguage.HINDI -> Locale("hi", "IN")
          AppLanguage.ENGLISH -> Locale.ENGLISH
        }
      val cal =
        Calendar.getInstance().apply {
          set(Calendar.YEAR, 2024)
          set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
          set(Calendar.DAY_OF_MONTH, day.coerceIn(1, getActualMaximum(Calendar.DAY_OF_MONTH)))
        }
      SimpleDateFormat("d MMMM", locale).format(Date(cal.timeInMillis))
    }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    shadowElevation = 2.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(
        onClick = onPrevDay,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("onthisday_prev_day"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
          contentDescription = "Previous Day",
          tint = MaterialTheme.colorScheme.primary,
        )
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = dateLabel,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = strings.onThisDayTitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onNextDay,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("onthisday_next_day"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Next Day",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
        IconButton(
          onClick = onRefresh,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("onthisday_refresh"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = strings.newsRefreshDesc,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun OnThisDayFilterRow(
  selected: OnThisDayFilter,
  birthsCount: Int,
  deathsCount: Int,
  eventsCount: Int,
  strings: UiStrings,
  onSelect: (OnThisDayFilter) -> Unit,
) {
  val items =
    listOf(
      OnThisDayFilter.ALL to strings.onThisDayFilterAll,
      OnThisDayFilter.BIRTH to "${strings.onThisDayBirths} ($birthsCount)",
      OnThisDayFilter.DEATH to "${strings.onThisDayDeaths} ($deathsCount)",
      OnThisDayFilter.EVENT to "${strings.onThisDayEvents} ($eventsCount)",
    )
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    items.forEach { (filter, label) ->
      val isSelected = selected == filter
      Surface(
        shape = RoundedCornerShape(999.dp),
        color =
          if (isSelected) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surface,
        border =
          BorderStroke(
            width = if (isSelected) 1.4.dp else 1.dp,
            color =
              if (isSelected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
          ),
        modifier =
          Modifier.clip(RoundedCornerShape(999.dp))
            .clickable { onSelect(filter) }
            .minimumInteractiveComponentSize()
            .testTag("onthisday_filter_${filter.name.lowercase()}"),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
          color =
            if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
      }
    }
  }
}

@Composable
private fun OnThisDayItemCard(
  item: OnThisDayItem,
  strings: UiStrings,
  onListen: () -> Unit,
) {
  val context = LocalContext.current
  val (badgeIcon, badgeLabel, badgeBg, badgeFg) =
    when (item.type) {
      OnThisDayType.BIRTH ->
        listOf(
          Icons.Rounded.Cake,
          strings.onThisDayBirthBadge,
          MaterialTheme.colorScheme.tertiaryContainer,
          MaterialTheme.colorScheme.onTertiaryContainer,
        )
      OnThisDayType.DEATH ->
        listOf(
          Icons.Rounded.WbSunny,
          strings.onThisDayDeathBadge,
          MaterialTheme.colorScheme.surfaceVariant,
          MaterialTheme.colorScheme.onSurfaceVariant,
        )
      OnThisDayType.EVENT ->
        listOf(
          Icons.Rounded.EventNote,
          strings.onThisDayEventBadge,
          MaterialTheme.colorScheme.primaryContainer,
          MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (item.isIndiaRelevant) 1.3.dp else 1.dp,
        color =
          if (item.isIndiaRelevant) AmberAccent.copy(alpha = 0.6f)
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
      ),
    shadowElevation = 2.dp,
    modifier = Modifier.fillMaxWidth().testTag("onthisday_card_${item.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = MaterialTheme.colorScheme.primary,
        ) {
          Text(
            text = item.year.toString(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
          )
        }

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = badgeBg as Color,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = badgeIcon as androidx.compose.ui.graphics.vector.ImageVector,
              contentDescription = badgeLabel as String,
              tint = badgeFg as Color,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = badgeLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = badgeFg,
            )
          }
        }

        if (item.isIndiaRelevant) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = AmberAccent.copy(alpha = 0.22f),
          ) {
            Text(
              text = strings.onThisDayIndiaBadge,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = CoralAccentEnd,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }

      Text(
        text = item.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )

      if (item.description.isNotBlank()) {
        Text(
          text = item.description,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Text(
        text = item.summary,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 4,
        overflow = TextOverflow.Ellipsis,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        OutlinedButton(
          onClick = onListen,
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = strings.announceNow,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(strings.announceNow, style = MaterialTheme.typography.labelMedium)
        }

        if (item.articleUrl.isNotBlank()) {
          TextButton(
            onClick = {
              runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.articleUrl)))
              }
            },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text(
              text = strings.onThisDayReadWikiBtn,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
              contentDescription = strings.onThisDayReadWikiBtn,
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LoadingFeedCard(message: String) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      CircularProgressIndicator(modifier = Modifier.size(30.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun ErrorRetryCard(
  message: String,
  retryLabel: String,
  onRetry: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Button(
        onClick = onRetry,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("news_retry_button"),
      ) {
        Text(retryLabel)
      }
    }
  }
}
