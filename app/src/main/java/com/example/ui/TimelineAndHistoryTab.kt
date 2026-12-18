package com.example.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TaskEntity
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDPushSurface
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.launch

enum class TimelineHistorySection {
  COMBINED,
  TIMELINE,
  HISTORY,
}

@Composable
fun TimelineAndHistoryTab(
  uiState: TaskUiState,
  strings: UiStrings,
  onVoiceCreateClick: () -> Unit,
  onRestoreTask: (TaskEntity) -> Unit,
  onDeleteTask: (TaskEntity) -> Unit,
  onMarkDone: (TaskEntity) -> Unit,
  onEditTask: (TaskEntity) -> Unit,
) {
  var selectedSection by rememberSaveable { mutableStateOf(TimelineHistorySection.COMBINED) }
  var selectedFilter by rememberSaveable { mutableStateOf(StoredTaskFilter.ALL) }
  val listState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()

  val allStoredTasks =
    remember(uiState.tasks) {
      uiState.tasks.sortedByDescending { it.updatedAtMillis }
    }
  val (pendingCount, completedHistoryCount, skippedHistoryCount) =
    remember(allStoredTasks) {
      var pending = 0
      var completed = 0
      var skipped = 0
      for (task in allStoredTasks) {
        when {
          task.isCompleted -> completed++
          task.isSkipped -> skipped++
          else -> pending++
        }
      }
      Triple(pending, completed, skipped)
    }
  val displayedTasks =
    remember(allStoredTasks, selectedFilter) {
      when (selectedFilter) {
        StoredTaskFilter.ALL -> allStoredTasks
        StoredTaskFilter.PENDING -> allStoredTasks.filter { !it.isCompleted && !it.isSkipped }
        StoredTaskFilter.COMPLETED -> allStoredTasks.filter { it.isCompleted || it.isSkipped }
      }
    }
  val dateFmt = remember { SimpleDateFormat("dd MMM, yyyy • h:mm a", Locale.getDefault()) }

  fun jumpToHistoryWithFilter(filter: StoredTaskFilter) {
    selectedFilter = filter
    if (selectedSection == TimelineHistorySection.COMBINED) {
      coroutineScope.launch { listState.animateScrollToItem(2) }
    } else {
      selectedSection = TimelineHistorySection.HISTORY
    }
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 140.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Unified 3D Segmented Switcher: Combined (All) vs Timeline vs History
      item(key = "timeline_history_segment_switcher") {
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
            TimelineSegmentButton(
              label = strings.timelineCombinedLabel,
              icon = Icons.Rounded.AutoAwesome,
              selected = selectedSection == TimelineHistorySection.COMBINED,
              modifier = Modifier.weight(1f).testTag("timeline_segment_combined"),
              onClick = { selectedSection = TimelineHistorySection.COMBINED },
            )
            TimelineSegmentButton(
              label = strings.navTimeline,
              icon = Icons.AutoMirrored.Rounded.ShowChart,
              selected = selectedSection == TimelineHistorySection.TIMELINE,
              modifier = Modifier.weight(1f).testTag("timeline_segment_timeline"),
              onClick = { selectedSection = TimelineHistorySection.TIMELINE },
            )
            TimelineSegmentButton(
              label = strings.navHistory,
              icon = Icons.Rounded.History,
              selected = selectedSection == TimelineHistorySection.HISTORY,
              modifier = Modifier.weight(1f).testTag("timeline_segment_history"),
              onClick = { selectedSection = TimelineHistorySection.HISTORY },
            )
          }
        }
      }

      if (
        selectedSection == TimelineHistorySection.COMBINED ||
          selectedSection == TimelineHistorySection.TIMELINE
      ) {
        item(key = "timeline_progress_section") {
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            TimelineProgressSection(
              uiState = uiState,
              strings = strings,
              onUpcomingClick = { jumpToHistoryWithFilter(StoredTaskFilter.PENDING) },
              onCompletedClick = { jumpToHistoryWithFilter(StoredTaskFilter.COMPLETED) },
              onVoiceCreateClick = onVoiceCreateClick,
              modifier = Modifier.padding(top = 4.dp),
            )
          }
        }
      }

      if (selectedSection == TimelineHistorySection.COMBINED) {
        item(key = "timeline_history_divider") {
          HorizontalDivider(
            modifier = Modifier.padding(vertical = 2.dp),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
          )
        }
      }

      if (
        selectedSection == TimelineHistorySection.COMBINED ||
          selectedSection == TimelineHistorySection.HISTORY
      ) {
        historySectionItems(
          allStoredTasks = allStoredTasks,
          displayedTasks = displayedTasks,
          pendingCount = pendingCount,
          completedHistoryCount = completedHistoryCount,
          skippedHistoryCount = skippedHistoryCount,
          selectedFilter = selectedFilter,
          onSelectFilter = { selectedFilter = it },
          strings = strings,
          dateFmt = dateFmt,
          onRestoreTask = onRestoreTask,
          onDeleteTask = onDeleteTask,
          onMarkDone = onMarkDone,
          onEditTask = onEditTask,
        )
      }
    }
  }
}

@Composable
private fun TimelineSegmentButton(
  label: String,
  icon: ImageVector,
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
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = Color.White,
          modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(5.dp))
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
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
