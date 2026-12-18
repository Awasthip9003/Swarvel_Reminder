package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.SyncSettings
import com.example.data.TaskCategory
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomePreferencesDialog(
  settings: SyncSettings,
  onDismiss: () -> Unit,
  onSave: (
    preferredCategories: Set<TaskCategory>,
    showSuvicharCard: Boolean,
    showSummaryMetrics: Boolean,
    showPanchangCard: Boolean,
    showRashifalCard: Boolean,
  ) -> Unit,
) {
  val strings = AppStrings.forLanguage(settings.language)
  var selectedCategories by remember(settings) { mutableStateOf(settings.preferredCategories) }
  var showSuvichar by remember(settings) { mutableStateOf(settings.showSuvicharCard) }
  var showMetrics by remember(settings) { mutableStateOf(settings.showSummaryMetrics) }
  var showPanchang by remember(settings) { mutableStateOf(settings.showPanchangCard) }
  var showRashifal by remember(settings) { mutableStateOf(settings.showRashifalCard) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    ThreeDCardSurface(
      shape = RoundedCornerShape(26.dp),
      accentColor = MaterialTheme.colorScheme.primary,
      highlighted = true,
      elevation = 12.dp,
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 18.dp, vertical = 20.dp)
          .widthIn(max = 460.dp)
          .testTag("home_preferences_dialog"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ThreeDIconOrb(
            orbSize = 38.dp,
            cornerRadius = 12.dp,
            topColor = Azure3DTop,
            bottomColor = Azure3DDeep,
            ledgeColor = HeroStartLight,
          ) {
            Icon(
              imageVector = Icons.Rounded.Tune,
              contentDescription = strings.prefDialogTitle,
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
          }
          Text(
            text = strings.prefDialogTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = strings.prefTaskCategoriesTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
          TextButton(
            onClick = { selectedCategories = TaskCategory.entries.toSet() },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("pref_select_all_btn"),
          ) {
            Text(strings.prefSelectAllBtn, fontWeight = FontWeight.Bold)
          }
        }

        Text(
          text = strings.prefTaskCategoriesDesc,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val categoryOptions: List<Triple<TaskCategory, String, ImageVector>> =
            listOf(
              Triple(TaskCategory.MEDICATION, strings.catMedication, Icons.Rounded.Medication),
              Triple(TaskCategory.YOGA, strings.catYoga, Icons.Rounded.SelfImprovement),
              Triple(TaskCategory.STUDY, strings.catStudy, Icons.AutoMirrored.Rounded.MenuBook),
              Triple(TaskCategory.MEETING, strings.catMeeting, Icons.Rounded.Groups),
              Triple(TaskCategory.BIRTHDAY, strings.catBirthday, Icons.Rounded.Cake),
              Triple(TaskCategory.MONEY, strings.catMoney, Icons.Rounded.CurrencyRupee),
              Triple(TaskCategory.GENERAL, strings.catGeneral, Icons.Rounded.NotificationsActive),
            )
          categoryOptions.forEach { (cat, label, icon) ->
            val checked = cat in selectedCategories
            ThreeDSoftPill(
              selected = checked,
              accentColor = MaterialTheme.colorScheme.primary,
              onClick = {
                selectedCategories =
                  if (checked) selectedCategories - cat else selectedCategories + cat
              },
              modifier = Modifier.testTag("pref_cat_${cat.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = if (checked) Icons.Rounded.Check else icon,
                  contentDescription = label,
                  tint =
                    if (checked) Color.White
                    else MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                  color =
                    if (checked) Color.White
                    else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

        Text(
          text = strings.prefDailyCardsTitle,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )

        PreferenceToggleRow(
          title = strings.prefSuvicharUntil1150,
          subtitle = strings.prefSuvicharUntil1150Desc,
          checked = showSuvichar,
          testTag = "pref_toggle_suvichar",
          onCheckedChange = { showSuvichar = it },
        )

        PreferenceToggleRow(
          title = strings.prefSummaryMetrics,
          subtitle = null,
          checked = showMetrics,
          testTag = "pref_toggle_metrics",
          onCheckedChange = { showMetrics = it },
        )

        PreferenceToggleRow(
          title = strings.prefPanchangCard,
          subtitle = null,
          checked = showPanchang,
          testTag = "pref_toggle_panchang",
          onCheckedChange = { showPanchang = it },
        )

        PreferenceToggleRow(
          title = strings.prefRashifalCard,
          subtitle = null,
          checked = showRashifal,
          testTag = "pref_toggle_rashifal",
          onCheckedChange = { showRashifal = it },
        )

        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ThreeDSoftPill(
            onClick = onDismiss,
            selected = false,
          ) {
            Text(
              text = strings.cancel,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
          }
          Spacer(Modifier.width(10.dp))
          ThreeDPushSurface(
            onClick = {
              onSave(
                selectedCategories,
                showSuvichar,
                showMetrics,
                showPanchang,
                showRashifal,
              )
            },
            shape = RoundedCornerShape(14.dp),
            cornerRadius = 14.dp,
            topColor = Azure3DTop,
            midColor = Azure3DMid,
            deepColor = Azure3DDeep,
            ledgeColor = HeroStartLight,
            modifier = Modifier.testTag("save_home_preferences_btn"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = strings.saveBtn,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PreferenceToggleRow(
  title: String,
  subtitle: String?,
  checked: Boolean,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  ThreeDCardSurface(
    shape = RoundedCornerShape(16.dp),
    accentColor = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
    highlighted = checked,
    elevation = if (checked) 5.dp else 3.dp,
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(16.dp))
        .clickable { onCheckedChange(!checked) },
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.testTag(testTag),
      )
    }
  }
}
