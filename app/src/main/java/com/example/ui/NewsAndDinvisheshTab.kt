package com.example.ui

import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill
import com.example.ui.theme.rememberThreeDHeroBrush
import com.example.ui.theme.threeDBevelBorder
import com.example.ui.theme.threeDTopGloss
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
  onListenTextWithSpeed: (String, Float) -> Unit = { text, _ -> onListenText(text) },
  onAddNewsReminder: (String) -> Unit,
  onShiftOnThisDayDate: (Int) -> Unit,
  onRefreshOnThisDay: () -> Unit,
  isSpeaking: Boolean = false,
  onStopSpeaking: () -> Unit = {},
  isOnline: Boolean = true,
  currentTimeMillis: Long = System.currentTimeMillis(),
) {
  var onThisDayFilter by rememberSaveable { mutableStateOf(OnThisDayFilter.ALL) }
  var activeReaderArticle by remember { mutableStateOf<InAppArticleRequest?>(null) }
  val heroBrush = rememberThreeDHeroBrush()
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
      // 1. 3D Segmented Switch: Daily News vs Births & Deaths
      item(key = "news_section_switcher") {
        ThreeDCardSurface(
          shape = RoundedCornerShape(18.dp),
          accentColor = MaterialTheme.colorScheme.primary,
          elevation = 5.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(5.dp),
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
        // 2A. 3D News Hero Actions & Topic Filters
        item(key = "news_hero_header") {
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            border = threeDBevelBorder(isDark = true, accentColor = Color.White.copy(alpha = 0.45f)),
            modifier =
              Modifier.fillMaxWidth()
                .shadow(
                  elevation = 10.dp,
                  shape = RoundedCornerShape(22.dp),
                  ambientColor = HeroStartLight.copy(alpha = 0.42f),
                  spotColor = HeroStartLight.copy(alpha = 0.56f),
                )
                .clip(RoundedCornerShape(22.dp))
                .background(heroBrush)
                .threeDTopGloss(cornerRadius = 22.dp, topAlpha = 0.18f),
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (isSpeaking) {
                  ThreeDSoftPill(
                    onClick = onStopSpeaking,
                    selected = false,
                    accentColor = CoralAccentStart,
                    modifier = Modifier.testTag("news_stop_voice_btn"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.StopCircle,
                        contentDescription = strings.stopVoiceBtn,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(Modifier.width(4.dp))
                      Text(
                        text = strings.stopVoiceBtn,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                      )
                    }
                  }
                } else if (newsUiState.articles.isNotEmpty()) {
                  ThreeDSoftPill(
                    onClick = { onListenTopHeadlines(newsUiState.articles) },
                    selected = false,
                    accentColor = HeroStartLight,
                    modifier = Modifier.testTag("listen_news_headlines_btn"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = strings.newsListenHeadlinesBtn,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(Modifier.width(4.dp))
                      Text(
                        text = strings.newsListenHeadlinesBtn,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }
                }
                IconButton(
                  onClick = onRefreshNews,
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .clip(CircleShape)
                      .background(Color.White.copy(alpha = 0.22f))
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
          newsUiState.articles.isEmpty() && newsUiState.newsError != null -> {
            item(key = "news_error") {
              ErrorRetryCard(
                message = strings.newsErrorMsg,
                retryLabel = strings.retryBtn,
                onRetry = onRefreshNews,
              )
            }
          }
          newsUiState.articles.isEmpty() -> {
            item(key = "news_empty") {
              EmptyFeedCard(
                title = strings.newsEmptyTitle,
                description = strings.newsEmptyDesc,
                actionLabel = strings.retryBtn,
                onAction = onRefreshNews,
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
            if (newsUiState.newsError != null && !newsUiState.isLoadingNews) {
              item(key = "news_inline_error") {
                InlineFeedErrorBanner(
                  message = strings.newsErrorMsg,
                  retryLabel = strings.retryBtn,
                  onRetry = onRefreshNews,
                  testTag = "news_inline_error_banner",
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
                onReadFull = {
                  activeReaderArticle =
                    InAppArticleRequest(
                      title = article.title,
                      source = article.source,
                      summary = article.summary,
                      url = article.link,
                      canAddReminder = true,
                    )
                },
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
            if (newsUiState.onThisDayError != null && !newsUiState.isLoadingOnThisDay) {
              item(key = "onthisday_inline_error") {
                InlineFeedErrorBanner(
                  message = strings.onThisDayErrorMsg,
                  retryLabel = strings.retryBtn,
                  onRetry = onRefreshOnThisDay,
                  testTag = "onthisday_inline_error_banner",
                )
              }
            }
            if (visibleOnThisDayItems.isEmpty()) {
              item(key = "onthisday_empty") {
                EmptyFeedCard(
                  title = strings.onThisDayTitle,
                  description = strings.onThisDayEmptyMsg,
                  actionLabel = strings.onThisDayFilterAll,
                  onAction = {
                    onThisDayFilter = OnThisDayFilter.ALL
                    onRefreshOnThisDay()
                  },
                )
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
                  onReadFull = {
                    activeReaderArticle =
                      InAppArticleRequest(
                        title = entry.title,
                        source = "${entry.year}",
                        summary = entry.summary,
                        url = entry.articleUrl,
                        canAddReminder = false,
                      )
                  },
                )
              }
            }
          }
        }
      }
    }

    activeReaderArticle?.let { req ->
      InAppNewsReaderDialog(
        article = req,
        strings = strings,
        isOnline = isOnline,
        isSpeaking = isSpeaking,
        onListen = {
          val speech = if (req.summary.isNotBlank()) "${req.title}. ${req.summary}" else req.title
          onListenText(speech)
        },
        onListenFullWithSpeed = onListenTextWithSpeed,
        onStopSpeaking = onStopSpeaking,
        onAddReminder =
          if (req.canAddReminder) {
            {
              activeReaderArticle = null
              onAddNewsReminder(req.title)
            }
          } else {
            null
          },
        onDismiss = { activeReaderArticle = null },
      )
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
  if (selected) {
    ThreeDPushSurface(
      onClick = onClick,
      fillWidth = true,
      shape = RoundedCornerShape(13.dp),
      cornerRadius = 13.dp,
      topColor = Azure3DTop,
      midColor = Azure3DMid,
      deepColor = Azure3DDeep,
      ledgeColor = HeroStartLight,
      elevation = 6.dp,
      ledgeHeight = 3.dp,
      modifier = modifier,
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = Color.White,
          modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  } else {
    Surface(
      shape = RoundedCornerShape(13.dp),
      color = Color.Transparent,
      modifier =
        modifier
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(13.dp))
          .clickable(onClick = onClick),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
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
      ThreeDSoftPill(
        onClick = { onSelectTopic(topic) },
        selected = selected,
        accentColor = MaterialTheme.colorScheme.primary,
        modifier = Modifier.testTag("news_topic_${topic.name.lowercase()}"),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NewsArticleCard(
  article: NewsArticle,
  strings: UiStrings,
  currentTimeMillis: Long,
  onListen: () -> Unit,
  onSetReminder: () -> Unit,
  onReadFull: () -> Unit,
) {
  val minuteKey = currentTimeMillis / 60_000L
  val relativeTime =
    remember(article.publishedAtMillis, minuteKey) {
      DateUtils.getRelativeTimeSpanString(
        article.publishedAtMillis,
        currentTimeMillis,
        DateUtils.MINUTE_IN_MILLIS,
      ).toString()
    }

  ThreeDCardSurface(
    shape = RoundedCornerShape(20.dp),
    accentColor = if (article.isImportant) CoralAccentStart else MaterialTheme.colorScheme.primary,
    highlighted = article.isImportant,
    elevation = if (article.isImportant) 9.dp else 5.dp,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onReadFull)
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
              border = BorderStroke(1.dp, CoralAccentStart.copy(alpha = 0.4f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = strings.newsImportantBadge,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = MaterialTheme.colorScheme.secondary,
                )
              }
            }
          }
          Text(
            text = article.source,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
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

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ThreeDSoftPill(
          onClick = onListen,
          selected = false,
          accentColor = MaterialTheme.colorScheme.primary,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = strings.announceNow,
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
              text = strings.announceNow,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        ThreeDSoftPill(
          onClick = onSetReminder,
          selected = false,
          accentColor = CoralAccentStart,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.AddAlarm,
              contentDescription = strings.newsRemindBtn,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
              text = strings.newsRemindBtn,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
        }

        if (article.link.isNotBlank() || article.summary.isNotBlank()) {
          TextButton(
            onClick = onReadFull,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .testTag("read_full_news_${article.id}"),
          ) {
            Text(
              text = strings.newsReadFullBtn,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(2.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = strings.newsReadFullBtn,
              modifier = Modifier.size(16.dp),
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
      val cal =
        Calendar.getInstance().apply {
          set(Calendar.YEAR, 2024)
          set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
          set(Calendar.DAY_OF_MONTH, day.coerceIn(1, getActualMaximum(Calendar.DAY_OF_MONTH)))
        }
      SimpleDateFormat("d MMMM", language.toLocale()).format(Date(cal.timeInMillis))
    }

  ThreeDCardSurface(
    shape = RoundedCornerShape(20.dp),
    accentColor = MaterialTheme.colorScheme.primary,
    highlighted = true,
    elevation = 7.dp,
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
          contentDescription = strings.prevDayDesc,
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
          color = MaterialTheme.colorScheme.onSurface,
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
            contentDescription = strings.nextDayDesc,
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
      ThreeDSoftPill(
        onClick = { onSelect(filter) },
        selected = isSelected,
        accentColor = MaterialTheme.colorScheme.primary,
        modifier = Modifier.testTag("onthisday_filter_${filter.name.lowercase()}"),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
          color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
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
  onReadFull: () -> Unit,
) {
  val badgeIcon: androidx.compose.ui.graphics.vector.ImageVector
  val badgeLabel: String
  val badgeBg: Color
  val badgeFg: Color
  when (item.type) {
    OnThisDayType.BIRTH -> {
      badgeIcon = Icons.Rounded.Cake
      badgeLabel = strings.onThisDayBirthBadge
      badgeBg = MaterialTheme.colorScheme.tertiaryContainer
      badgeFg = MaterialTheme.colorScheme.onTertiaryContainer
    }
    OnThisDayType.DEATH -> {
      badgeIcon = Icons.Rounded.WbSunny
      badgeLabel = strings.onThisDayDeathBadge
      badgeBg = MaterialTheme.colorScheme.surfaceVariant
      badgeFg = MaterialTheme.colorScheme.onSurfaceVariant
    }
    OnThisDayType.EVENT -> {
      badgeIcon = Icons.Rounded.EventNote
      badgeLabel = strings.onThisDayEventBadge
      badgeBg = MaterialTheme.colorScheme.secondaryContainer
      badgeFg = MaterialTheme.colorScheme.onSecondaryContainer
    }
  }

  ThreeDCardSurface(
    shape = RoundedCornerShape(20.dp),
    accentColor = if (item.isIndiaRelevant) AmberAccent else MaterialTheme.colorScheme.primary,
    highlighted = item.isIndiaRelevant,
    elevation = if (item.isIndiaRelevant) 8.dp else 5.dp,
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
        ThreeDIconOrb(
          orbSize = 30.dp,
          cornerRadius = 999.dp,
          topColor = Azure3DTop,
          bottomColor = Azure3DDeep,
          ledgeColor = HeroStartLight,
        ) {
          Icon(
            imageVector = badgeIcon,
            contentDescription = badgeLabel,
            tint = Color.White,
            modifier = Modifier.size(15.dp),
          )
        }

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = HeroStartLight,
          shadowElevation = 2.dp,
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
          color = badgeBg,
        ) {
          Text(
            text = badgeLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = badgeFg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
          )
        }

        if (item.isIndiaRelevant) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = AmberAccent.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.5f)),
          ) {
            Text(
              text = strings.onThisDayIndiaBadge,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.tertiary,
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
          color = MaterialTheme.colorScheme.tertiary,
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
        ThreeDSoftPill(
          onClick = onListen,
          selected = false,
          accentColor = MaterialTheme.colorScheme.primary,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = strings.announceNow,
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
              text = strings.announceNow,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        if (item.articleUrl.isNotBlank()) {
          TextButton(
            onClick = onReadFull,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text(
              text = strings.onThisDayReadWikiBtn,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(2.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = strings.onThisDayReadWikiBtn,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LoadingFeedCard(message: String) {
  ThreeDCardSurface(
    shape = RoundedCornerShape(20.dp),
    accentColor = MaterialTheme.colorScheme.primary,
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
internal fun ErrorRetryCard(
  message: String,
  retryLabel: String,
  onRetry: () -> Unit,
) {
  ThreeDCardSurface(
    shape = RoundedCornerShape(20.dp),
    accentColor = MaterialTheme.colorScheme.error,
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
      ThreeDPushSurface(
        onClick = onRetry,
        shape = RoundedCornerShape(14.dp),
        cornerRadius = 14.dp,
        topColor = Azure3DTop,
        midColor = Azure3DMid,
        deepColor = Azure3DDeep,
        ledgeColor = HeroStartLight,
        modifier = Modifier.testTag("news_retry_button"),
      ) {
        Text(
          text = retryLabel,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
        )
      }
    }
  }
}

@Composable
internal fun EmptyFeedCard(
  title: String,
  description: String,
  actionLabel: String,
  onAction: () -> Unit,
) {
  ThreeDCardSurface(
    shape = RoundedCornerShape(20.dp),
    accentColor = MaterialTheme.colorScheme.primary,
    modifier = Modifier.fillMaxWidth().testTag("feed_empty_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      ThreeDSoftPill(
        onClick = onAction,
        selected = false,
        modifier = Modifier.testTag("feed_empty_action_btn"),
      ) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
        )
      }
    }
  }
}

@Composable
internal fun InlineFeedErrorBanner(
  message: String,
  retryLabel: String,
  onRetry: () -> Unit,
  testTag: String,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.errorContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier.weight(1f),
      )
      TextButton(
        onClick = onRetry,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Text(
          text = retryLabel,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}
