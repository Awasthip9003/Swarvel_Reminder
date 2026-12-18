package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import java.util.TimeZone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.alarm.AnnouncementFormatter
import com.example.alarm.VoiceTaskParser
import com.example.data.AppLanguage
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.data.VoiceGender
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class VoiceFieldTarget {
  SMART_TASK,
  TITLE,
  NOTES,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskSheet(
  editingTask: TaskEntity?,
  userName: String,
  language: AppLanguage,
  voiceGender: VoiceGender,
  prefilledTitle: String = "",
  prefilledTriggerAtMillis: Long? = null,
  onVoiceMessage: (String) -> Unit = {},
  onDeleteTask: ((TaskEntity) -> Unit)? = null,
  onDismiss: () -> Unit,
  onSave:
    (
      existingId: String?,
      title: String,
      notes: String,
      triggerAtMillis: Long,
      category: TaskCategory,
      isDailyRepeat: Boolean,
    ) -> Unit,
) {
  val context = LocalContext.current
  val strings = AppStrings.forLanguage(language)
  var title by remember(editingTask, prefilledTitle) {
    mutableStateOf(editingTask?.title ?: prefilledTitle)
  }
  var notes by remember(editingTask) { mutableStateOf(editingTask?.notes ?: "") }
  var selectedCategory by remember(editingTask, prefilledTitle) {
    mutableStateOf(
      editingTask?.taskCategory ?: TaskCategory.inferFromText(prefilledTitle)
    )
  }
  var categoryManuallyPicked by remember(editingTask) { mutableStateOf(editingTask != null) }
  var isDailyRepeat by remember(editingTask) { mutableStateOf(editingTask?.isDailyRepeat ?: false) }
  var triggerMillis by remember(editingTask, prefilledTriggerAtMillis) {
    mutableLongStateOf(
      editingTask?.triggerAtMillis
        ?: prefilledTriggerAtMillis
        ?: (System.currentTimeMillis() + 5 * 60_000L)
    )
  }
  var scheduleModified by remember(editingTask, prefilledTriggerAtMillis) {
    mutableStateOf(prefilledTriggerAtMillis != null && editingTask == null)
  }
  var timeDetectedBanner by remember(editingTask, prefilledTriggerAtMillis) {
    mutableStateOf(prefilledTriggerAtMillis != null && editingTask == null)
  }
  var voiceTarget by remember { mutableStateOf(VoiceFieldTarget.SMART_TASK) }
  var showVoiceCaptureDialog by remember { mutableStateOf(false) }
  var voiceDialogPrompt by remember { mutableStateOf(strings.speakTitlePrompt) }

  var showDatePicker by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }
  var showUnsavedDialog by remember { mutableStateOf(false) }
  var showDeleteConfirmDialog by remember { mutableStateOf(false) }

  val hasUnsavedChanges =
    if (editingTask == null) {
      title.isNotBlank() ||
        notes.isNotBlank() ||
        scheduleModified ||
        categoryManuallyPicked ||
        isDailyRepeat
    } else {
      title.trim() != editingTask.title ||
        notes.trim() != editingTask.notes ||
        triggerMillis != editingTask.triggerAtMillis ||
        selectedCategory != editingTask.taskCategory ||
        isDailyRepeat != editingTask.isDailyRepeat
    }
  val latestHasUnsavedChanges by androidx.compose.runtime.rememberUpdatedState(hasUnsavedChanges)

  fun handleAttemptClose() {
    if (hasUnsavedChanges) {
      showUnsavedDialog = true
    } else {
      onDismiss()
    }
  }

  val sheetState =
    rememberModalBottomSheetState(
      skipPartiallyExpanded = true,
      confirmValueChange = { target ->
        if (target == SheetValue.Hidden && latestHasUnsavedChanges) {
          showUnsavedDialog = true
          false
        } else {
          true
        }
      },
    )

  fun launchSpeechInput(target: VoiceFieldTarget, prompt: String) {
    voiceTarget = target
    voiceDialogPrompt = prompt
    showVoiceCaptureDialog = true
  }

  val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
  val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

  ModalBottomSheet(
    onDismissRequest = { handleAttemptClose() },
    sheetState = sheetState,
    properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false),
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    BackHandler(
      enabled =
        !showVoiceCaptureDialog &&
          !showDatePicker &&
          !showTimePicker &&
          !showUnsavedDialog &&
          !showDeleteConfirmDialog
    ) {
      handleAttemptClose()
    }
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 6.dp)
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (editingTask == null) strings.sheetTitleNew else strings.sheetTitleEdit,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (editingTask != null && onDeleteTask != null) {
          IconButton(
            onClick = { showDeleteConfirmDialog = true },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("sheet_delete_task_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = strings.deleteBtn,
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      ThreeDCardSurface(
        shape = RoundedCornerShape(18.dp),
        accentColor = CoralAccentEnd,
        highlighted = true,
        elevation = 7.dp,
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable { launchSpeechInput(VoiceFieldTarget.SMART_TASK, strings.speakTitlePrompt) }
            .testTag("speak_task_card"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ThreeDIconOrb(
            orbSize = 46.dp,
            cornerRadius = 999.dp,
            topColor = CoralAccentStart,
            bottomColor = CoralAccentEnd,
            ledgeColor = CoralLedgeDeep,
          ) {
            Icon(
              imageVector = Icons.Rounded.Mic,
              contentDescription = strings.speakTaskTitle,
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.speakTaskTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = strings.speakTaskSubtitle,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (editingTask == null) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .clickable {
                title = strings.yogaPresetTitle
                selectedCategory = TaskCategory.YOGA
                categoryManuallyPicked = true
                isDailyRepeat = true
                val now = System.currentTimeMillis()
                val nextMorning =
                  Calendar.getInstance().apply {
                    timeInMillis = now
                    set(Calendar.HOUR_OF_DAY, 6)
                    set(Calendar.MINUTE, 30)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    if (timeInMillis <= now + 60_000L) {
                      add(Calendar.DAY_OF_MONTH, 1)
                    }
                  }
                triggerMillis = nextMorning.timeInMillis
                scheduleModified = true
              }
              .testTag("yoga_meditation_preset_chip"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.SelfImprovement,
              contentDescription = strings.yogaPresetLabel,
              tint = MaterialTheme.colorScheme.tertiary,
              modifier = Modifier.size(22.dp),
            )
            Text(
              text = strings.yogaPresetLabel,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = "06:30 AM",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.tertiary,
            )
          }
        }
      }

      if (timeDetectedBanner) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = strings.speakTimeDetectedBanner,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
        }
      }

      OutlinedTextField(
        value = title,
        onValueChange = { updatedTitle ->
          title = updatedTitle
          if (!categoryManuallyPicked) {
            selectedCategory = TaskCategory.inferFromText("$updatedTitle $notes")
          }
        },
        label = { Text(strings.taskNameLabel) },
        placeholder = { Text(strings.taskNamePlaceholder, maxLines = 1) },
        trailingIcon = {
          IconButton(
            onClick = { launchSpeechInput(VoiceFieldTarget.TITLE, strings.speakTitlePrompt) },
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("voice_input_title_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Mic,
              contentDescription = strings.speakTitlePrompt,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("task_title_input"),
      )

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text(strings.notesLabel) },
        placeholder = { Text(strings.notesPlaceholder, maxLines = 1) },
        trailingIcon = {
          IconButton(
            onClick = { launchSpeechInput(VoiceFieldTarget.NOTES, strings.speakNotesPrompt) },
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("voice_input_notes_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Mic,
              contentDescription = strings.speakNotesPrompt,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        },
        maxLines = 2,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("task_notes_input"),
      )

      Text(
        text = strings.categoryFieldLabel,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(
            Triple(TaskCategory.MEDICATION, strings.catMedication, Icons.Rounded.Medication),
            Triple(TaskCategory.YOGA, strings.catYoga, Icons.Rounded.SelfImprovement),
            Triple(TaskCategory.STUDY, strings.catStudy, Icons.AutoMirrored.Rounded.MenuBook),
            Triple(TaskCategory.MEETING, strings.catMeeting, Icons.Rounded.Groups),
            Triple(TaskCategory.BIRTHDAY, strings.catBirthday, Icons.Rounded.Cake),
            Triple(TaskCategory.MONEY, strings.catMoney, Icons.Rounded.CurrencyRupee),
            Triple(TaskCategory.GENERAL, strings.catGeneral, Icons.Rounded.NotificationsActive),
          )
          .forEach { (cat, label, icon) ->
            val selected = selectedCategory == cat
            ThreeDSoftPill(
              onClick = {
                selectedCategory = cat
                categoryManuallyPicked = true
              },
              selected = selected,
              modifier = Modifier.testTag("sheet_category_${cat.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = icon,
                  contentDescription = label,
                  tint = if (selected) Color.White else MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                  color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
      }

      Text(
        text = strings.quickSchedule,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(
            strings.quick1Min to 60_000L,
            strings.quick5Min to 5 * 60_000L,
            strings.quick15Min to 15 * 60_000L,
            strings.quick1Hr to 60 * 60_000L,
          )
          .forEach { (label, offsetMs) ->
            AssistChip(
              onClick = {
                triggerMillis =
                  Calendar.getInstance()
                    .apply {
                      timeInMillis = System.currentTimeMillis() + offsetMs
                      set(Calendar.SECOND, 0)
                      set(Calendar.MILLISECOND, 0)
                    }
                    .timeInMillis
                scheduleModified = true
              },
              label = { Text(label, maxLines = 1) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.Schedule,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
            )
          }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        PickerSummaryCard(
          label = strings.dateLabel,
          value = dateFormatter.format(Date(triggerMillis)),
          icon = Icons.Rounded.CalendarMonth,
          modifier = Modifier.weight(1f).testTag("pick_date_button"),
          onClick = { showDatePicker = true },
        )

        PickerSummaryCard(
          label = strings.timeLabel,
          value = timeFormatter.format(Date(triggerMillis)),
          icon = Icons.Rounded.AccessTime,
          modifier = Modifier.weight(1f).testTag("pick_time_button"),
          onClick = { showTimePicker = true },
        )
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color =
          if (isDailyRepeat) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border =
          BorderStroke(
            width = if (isDailyRepeat) 1.3.dp else 1.dp,
            color =
              if (isDailyRepeat) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
          ),
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable { isDailyRepeat = !isDailyRepeat }
            .testTag("daily_repeat_row"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Repeat,
            contentDescription = strings.dailyRepeatLabel,
            tint =
              if (isDailyRepeat) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.dailyRepeatLabel,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = strings.dailyRepeatDesc,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = isDailyRepeat,
            onCheckedChange = { isDailyRepeat = it },
            modifier = Modifier.testTag("daily_repeat_switch"),
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.GraphicEq,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.voicePreviewTitle,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
              fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            val previewName =
              title.trim().ifBlank {
                when (language) {
                  AppLanguage.MARATHI -> "[कामाचे नाव]"
                  AppLanguage.HINDI -> "[काम का नाम]"
                  AppLanguage.ENGLISH -> "[Task Name]"
                }
              }
            Text(
              text =
                AnnouncementFormatter.formatForLanguage(
                  context = context,
                  language = language,
                  userName = userName,
                  taskName = previewName,
                  voiceGender = voiceGender,
                ),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ThreeDSoftPill(
          onClick = { handleAttemptClose() },
          selected = false,
          shape = RoundedCornerShape(14.dp),
          cornerRadius = 14.dp,
          modifier = Modifier.weight(1f),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
              strings.cancel,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
          }
        }

        val canSave = title.isNotBlank()
        ThreeDPushSurface(
          onClick = {
            onSave(
              editingTask?.id,
              title,
              notes,
              triggerMillis,
              selectedCategory,
              isDailyRepeat,
            )
          },
          enabled = canSave,
          fillWidth = true,
          shape = RoundedCornerShape(14.dp),
          cornerRadius = 14.dp,
          topColor = Azure3DTop,
          midColor = Azure3DMid,
          deepColor = Azure3DDeep,
          ledgeColor = HeroStartLight,
          elevation = 8.dp,
          ledgeHeight = 3.5.dp,
          modifier = Modifier.weight(1.9f).testTag("save_task_button"),
        ) {
          Row(
            modifier = Modifier.padding(vertical = 13.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = null,
              tint = if (canSave) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
              text = if (editingTask == null) strings.scheduleAlarm else strings.updateAlarm,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
              color = if (canSave) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }
      }
    }
  }

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = triggerMillis)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { selectedUtcDate ->
              val currentCal = Calendar.getInstance().apply { timeInMillis = triggerMillis }
              val utcCal =
                Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                  timeInMillis = selectedUtcDate
                }
              currentCal.set(
                utcCal.get(Calendar.YEAR),
                utcCal.get(Calendar.MONTH),
                utcCal.get(Calendar.DAY_OF_MONTH),
              )
              triggerMillis = currentCal.timeInMillis
              scheduleModified = true
            }
            showDatePicker = false
          }
        ) {
          Text(strings.setDate)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  if (showTimePicker) {
    val cal = Calendar.getInstance().apply { timeInMillis = triggerMillis }
    val timePickerState =
      rememberTimePickerState(
        initialHour = cal.get(Calendar.HOUR_OF_DAY),
        initialMinute = cal.get(Calendar.MINUTE),
        is24Hour = false,
      )
    Dialog(
      onDismissRequest = { showTimePicker = false },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).widthIn(max = 360.dp),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = strings.selectExactTime,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(Modifier.height(16.dp))
          TimePicker(state = timePickerState)
          Spacer(Modifier.height(16.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            TextButton(onClick = { showTimePicker = false }) { Text(strings.cancel) }
            Spacer(Modifier.width(8.dp))
            Button(
              onClick = {
                val updated =
                  Calendar.getInstance().apply {
                    timeInMillis = triggerMillis
                    set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                    set(Calendar.MINUTE, timePickerState.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                  }
                triggerMillis = updated.timeInMillis
                scheduleModified = true
                showTimePicker = false
              }
            ) {
              Text(strings.setTime)
            }
          }
        }
      }
    }
  }

  if (showUnsavedDialog) {
    AlertDialog(
      onDismissRequest = { showUnsavedDialog = false },
      title = { Text(text = strings.discardPromptTitle, fontWeight = FontWeight.Bold) },
      text = { Text(text = strings.discardPromptMessage) },
      confirmButton = {
        if (title.isNotBlank()) {
          Button(
            onClick = {
              showUnsavedDialog = false
              onSave(
                editingTask?.id,
                title,
                notes,
                triggerMillis,
                selectedCategory,
                isDailyRepeat,
              )
            },
            modifier = Modifier.testTag("unsaved_save_button"),
          ) {
            Text(strings.saveBtn)
          }
        } else {
          Button(
            onClick = { showUnsavedDialog = false },
            modifier = Modifier.testTag("unsaved_keep_editing_button"),
          ) {
            Text(strings.keepEditingBtn)
          }
        }
      },
      dismissButton = {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          TextButton(
            onClick = {
              showUnsavedDialog = false
              onDismiss()
            },
            modifier = Modifier.testTag("unsaved_discard_button"),
          ) {
            Text(strings.discardBtn, color = MaterialTheme.colorScheme.error)
          }
          if (title.isNotBlank()) {
            TextButton(
              onClick = { showUnsavedDialog = false },
              modifier = Modifier.testTag("unsaved_keep_editing_button"),
            ) {
              Text(strings.keepEditingBtn)
            }
          }
        }
      },
    )
  }

  if (showDeleteConfirmDialog && editingTask != null && onDeleteTask != null) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirmDialog = false },
      icon = {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
        )
      },
      title = { Text(text = strings.deleteConfirmTitle, fontWeight = FontWeight.Bold) },
      text = { Text(text = strings.deleteConfirmMessage(editingTask.title)) },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirmDialog = false
            onDeleteTask(editingTask)
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
          modifier = Modifier.testTag("sheet_confirm_delete_button"),
        ) {
          Text(strings.deleteBtn)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showDeleteConfirmDialog = false },
          modifier = Modifier.testTag("sheet_cancel_delete_button"),
        ) {
          Text(strings.cancel)
        }
      },
    )
  }

  if (showVoiceCaptureDialog) {
    VoiceTaskCaptureDialog(
      title =
        when (voiceTarget) {
          VoiceFieldTarget.SMART_TASK -> strings.speakTaskTitle
          VoiceFieldTarget.TITLE -> strings.taskNameLabel
          VoiceFieldTarget.NOTES -> strings.notesLabel
        },
      subtitle = voiceDialogPrompt,
      initialLanguage = language,
      strings = strings,
      parseSchedulePreview = voiceTarget != VoiceFieldTarget.NOTES,
      onDismiss = { showVoiceCaptureDialog = false },
      onConfirmText = { spoken ->
        showVoiceCaptureDialog = false
        if (voiceTarget == VoiceFieldTarget.NOTES) {
          notes = if (notes.isBlank()) spoken else "${notes.trim()} $spoken"
        } else {
          val parsed = VoiceTaskParser.parseSpokenTask(spoken)
          title = parsed.title
          if (!categoryManuallyPicked) {
            selectedCategory = TaskCategory.inferFromText("${parsed.title} $notes")
          }
          if (parsed.triggerAtMillis != null) {
            triggerMillis = parsed.triggerAtMillis
            scheduleModified = true
            timeDetectedBanner = true
            onVoiceMessage(strings.speakTimeDetectedBanner)
          }
        }
      },
    )
  }
}

@Composable
private fun PickerSummaryCard(
  label: String,
  value: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
        Text(
          text = value,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
