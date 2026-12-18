package com.example.ui

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppLanguage
import com.example.data.MoneyLoanEntity
import com.example.data.MoneyLoanSmsHelper
import com.example.data.MoneySmsType
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMoneyLoanSheet(
  editingLoan: MoneyLoanEntity?,
  userName: String,
  language: AppLanguage,
  onDeleteLoan: ((MoneyLoanEntity) -> Unit)? = null,
  onDismiss: () -> Unit,
  onSave: (
    existingId: String?,
    personName: String,
    phoneNumber: String,
    amountRupees: Double,
    notes: String,
    givenAtMillis: Long,
    dueAtMillis: Long,
    reminderEnabled: Boolean,
    sendSmsAfterSave: Boolean,
    customSmsText: String,
  ) -> Unit,
) {
  val context = LocalContext.current
  val strings = AppStrings.forLanguage(language)
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  val defaultGivenMillis = remember(editingLoan?.id) { editingLoan?.givenAtMillis ?: System.currentTimeMillis() }
  val defaultDueMillis =
    remember(editingLoan?.id) {
      editingLoan?.dueAtMillis
        ?: Calendar.getInstance()
          .apply {
            add(Calendar.DAY_OF_MONTH, 7)
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
          }
          .timeInMillis
    }

  var personName by remember(editingLoan?.id) { mutableStateOf(editingLoan?.personName ?: "") }
  var phoneNumber by remember(editingLoan?.id) { mutableStateOf(editingLoan?.phoneNumber ?: "") }
  var amountText by
    remember(editingLoan?.id) {
      mutableStateOf(
        editingLoan?.let { loan ->
          if (kotlin.math.abs(loan.amountRupees - loan.amountRupees.toLong().toDouble()) < 0.005) {
            loan.amountRupees.toLong().toString()
          } else {
            loan.amountRupees.toString()
          }
        } ?: ""
      )
    }
  var notes by remember(editingLoan?.id) { mutableStateOf(editingLoan?.notes ?: "") }
  var givenAtMillis by remember(editingLoan?.id) { mutableLongStateOf(defaultGivenMillis) }
  var dueAtMillis by remember(editingLoan?.id) { mutableLongStateOf(defaultDueMillis) }
  var reminderEnabled by remember(editingLoan?.id) { mutableStateOf(editingLoan?.reminderEnabled ?: true) }
  var sendSmsOnSave by remember(editingLoan?.id) { mutableStateOf(editingLoan == null) }
  var smsManuallyEdited by remember(editingLoan?.id) { mutableStateOf(false) }

  val parsedAmount = amountText.trim().replace(",", "").toDoubleOrNull() ?: 0.0
  val smsType = if (editingLoan == null) MoneySmsType.INITIAL_GIVEN else MoneySmsType.DUE_REMINDER
  val generatedSms =
    remember(personName, parsedAmount, givenAtMillis, dueAtMillis, notes, language, userName, smsType) {
      MoneyLoanSmsHelper.buildMessage(
        personName = personName.ifBlank { strings.moneyPersonNamePlaceholder },
        amountRupees = if (parsedAmount > 0) parsedAmount else 0.0,
        givenAtMillis = givenAtMillis,
        dueAtMillis = dueAtMillis,
        notes = notes,
        language = language,
        smsType = smsType,
        senderName = userName,
      )
    }
  var customSmsBody by remember(editingLoan?.id) { mutableStateOf(generatedSms) }
  LaunchedEffect(generatedSms, smsManuallyEdited) {
    if (!smsManuallyEdited) {
      customSmsBody = generatedSms
    }
  }

  var showGivenDatePicker by remember { mutableStateOf(false) }
  var showDueDatePicker by remember { mutableStateOf(false) }
  var showDueTimePicker by remember { mutableStateOf(false) }
  var showDeleteConfirm by remember { mutableStateOf(false) }

  val contactPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
      if (result.resultCode == Activity.RESULT_OK) {
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        val (pickedName, pickedPhone) = MoneyLoanSmsHelper.readPickedContact(context, uri)
        if (!pickedName.isNullOrBlank() && personName.isBlank()) {
          personName = pickedName
        } else if (!pickedName.isNullOrBlank() && personName.isNotBlank() && editingLoan == null) {
          personName = pickedName
        }
        if (!pickedPhone.isNullOrBlank()) {
          phoneNumber = pickedPhone
        }
      }
    }

  val dateFmt = remember(language) { SimpleDateFormat("dd MMM yyyy", language.toLocale()) }
  val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false),
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    val density = LocalDensity.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    var isInputFocused by remember { mutableStateOf(false) }

    BackHandler {
      if (isImeVisible || isInputFocused) {
        keyboardController?.hide()
        focusManager.clearFocus(force = true)
      } else {
        onDismiss()
      }
    }

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .onFocusChanged { isInputFocused = it.hasFocus }
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp)
          .navigationBarsPadding()
          .imePadding(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = if (editingLoan == null) strings.moneySheetTitleNew else strings.moneySheetTitleEdit,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (editingLoan != null && onDeleteLoan != null) {
          IconButton(
            onClick = { showDeleteConfirm = true },
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("money_sheet_delete_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = strings.deleteBtn,
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      OutlinedTextField(
        value = personName,
        onValueChange = { personName = it },
        label = { Text(strings.moneyPersonNameLabel) },
        placeholder = { Text(strings.moneyPersonNamePlaceholder, maxLines = 1) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        },
        trailingIcon = {
          IconButton(
            onClick = {
              val intent =
                Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
              runCatching { contactPickerLauncher.launch(intent) }
            },
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("money_pick_contact_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Contacts,
              contentDescription = strings.moneyPickContactDesc,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("money_person_name_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = amountText,
          onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() || it == '.' }
            if (filtered.count { it == '.' } <= 1) {
              amountText = filtered
            }
          },
          label = { Text(strings.moneyAmountLabel) },
          placeholder = { Text(strings.moneyAmountPlaceholder, maxLines = 1) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.CurrencyRupee,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).testTag("money_amount_input"),
        )

        OutlinedTextField(
          value = phoneNumber,
          onValueChange = { phoneNumber = it },
          label = { Text(strings.moneyPhoneLabel) },
          placeholder = { Text(strings.moneyPhonePlaceholder, maxLines = 1) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Phone,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1.15f).testTag("money_phone_input"),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(
            strings.moneyQuick1Day to 1,
            strings.moneyQuick3Days to 3,
            strings.moneyQuick7Days to 7,
            strings.moneyQuick1Month to 30,
          )
          .forEach { (label, days) ->
            AssistChip(
              onClick = {
                val baseCal = Calendar.getInstance().apply { timeInMillis = dueAtMillis }
                val anchorMillis = maxOf(System.currentTimeMillis(), givenAtMillis)
                val targetCal =
                  Calendar.getInstance().apply {
                    timeInMillis = anchorMillis
                    add(Calendar.DAY_OF_MONTH, days)
                    set(Calendar.HOUR_OF_DAY, baseCal.get(Calendar.HOUR_OF_DAY))
                    set(Calendar.MINUTE, baseCal.get(Calendar.MINUTE))
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                  }
                dueAtMillis = targetCal.timeInMillis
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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MoneyPickerCard(
          label = strings.moneyGivenDateLabel,
          value = dateFmt.format(Date(givenAtMillis)),
          icon = Icons.Rounded.CalendarMonth,
          modifier = Modifier.weight(1f).testTag("money_given_date_button"),
          onClick = { showGivenDatePicker = true },
        )
        MoneyPickerCard(
          label = strings.moneyDueDateLabel,
          value = dateFmt.format(Date(dueAtMillis)),
          icon = Icons.Rounded.CalendarMonth,
          modifier = Modifier.weight(1f).testTag("money_due_date_button"),
          onClick = { showDueDatePicker = true },
        )
      }

      if (dueAtMillis < givenAtMillis) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.errorContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = strings.moneyDueBeforeGivenWarning,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
      }

      MoneyPickerCard(
        label = strings.moneyDueTimeLabel,
        value = timeFmt.format(Date(dueAtMillis)),
        icon = Icons.Rounded.AccessTime,
        modifier = Modifier.fillMaxWidth().testTag("money_due_time_button"),
        onClick = { showDueTimePicker = true },
      )

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text(strings.moneyNotesLabel) },
        placeholder = { Text(strings.moneyNotesPlaceholder, maxLines = 1) },
        maxLines = 2,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("money_notes_input"),
      )

      MoneyToggleCard(
        title = strings.moneyVoiceReminderToggle,
        subtitle = strings.moneyVoiceReminderDesc,
        checked = reminderEnabled,
        icon = Icons.Rounded.NotificationsActive,
        testTag = "money_reminder_switch",
        onCheckedChange = { reminderEnabled = it },
      )

      MoneyToggleCard(
        title = strings.moneySendSmsOnSaveToggle,
        subtitle = strings.moneySendSmsOnSaveDesc,
        checked = sendSmsOnSave,
        icon = Icons.AutoMirrored.Rounded.Send,
        testTag = "money_send_sms_switch",
        onCheckedChange = { sendSmsOnSave = it },
      )

      OutlinedTextField(
        value = customSmsBody,
        onValueChange = {
          customSmsBody = it
          smsManuallyEdited = true
        },
        label = { Text(strings.moneySmsPreviewLabel) },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("money_sms_preview_input"),
      )

      val canSave = personName.isNotBlank() && parsedAmount > 0.0
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ThreeDSoftPill(
          onClick = onDismiss,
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

        ThreeDPushSurface(
          onClick = {
            onSave(
              editingLoan?.id,
              personName,
              phoneNumber,
              parsedAmount,
              notes,
              givenAtMillis,
              dueAtMillis,
              reminderEnabled,
              sendSmsOnSave,
              customSmsBody,
            )
          },
          enabled = canSave,
          fillWidth = true,
          shape = RoundedCornerShape(14.dp),
          cornerRadius = 14.dp,
          topColor = CoralAccentStart,
          midColor = CoralAccentEnd,
          deepColor = CoralAccentEnd,
          ledgeColor = CoralLedgeDeep,
          elevation = 8.dp,
          ledgeHeight = 3.5.dp,
          modifier = Modifier.weight(1.9f).testTag("save_money_loan_button"),
        ) {
          Row(
            modifier = Modifier.padding(vertical = 13.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = if (canSave) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
              text = strings.saveBtn,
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

  if (showGivenDatePicker) {
    val state = rememberDatePickerState(initialSelectedDateMillis = givenAtMillis)
    DatePickerDialog(
      onDismissRequest = { showGivenDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            state.selectedDateMillis?.let { selectedUtc ->
              givenAtMillis = mergeUtcDateKeepingTime(givenAtMillis, selectedUtc)
            }
            showGivenDatePicker = false
          }
        ) {
          Text(strings.setDate)
        }
      },
      dismissButton = {
        TextButton(onClick = { showGivenDatePicker = false }) { Text(strings.cancel) }
      },
    ) {
      DatePicker(state = state)
    }
  }

  if (showDueDatePicker) {
    val state = rememberDatePickerState(initialSelectedDateMillis = dueAtMillis)
    DatePickerDialog(
      onDismissRequest = { showDueDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            state.selectedDateMillis?.let { selectedUtc ->
              dueAtMillis = mergeUtcDateKeepingTime(dueAtMillis, selectedUtc)
            }
            showDueDatePicker = false
          }
        ) {
          Text(strings.setDate)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDueDatePicker = false }) { Text(strings.cancel) }
      },
    ) {
      DatePicker(state = state)
    }
  }

  if (showDueTimePicker) {
    val cal = Calendar.getInstance().apply { timeInMillis = dueAtMillis }
    val timeState =
      rememberTimePickerState(
        initialHour = cal.get(Calendar.HOUR_OF_DAY),
        initialMinute = cal.get(Calendar.MINUTE),
        is24Hour = false,
      )
    Dialog(
      onDismissRequest = { showDueTimePicker = false },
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
          TimePicker(state = timeState)
          Spacer(Modifier.height(16.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { showDueTimePicker = false }) { Text(strings.cancel) }
            Spacer(Modifier.width(8.dp))
            Button(
              onClick = {
                dueAtMillis =
                  Calendar.getInstance()
                    .apply {
                      timeInMillis = dueAtMillis
                      set(Calendar.HOUR_OF_DAY, timeState.hour)
                      set(Calendar.MINUTE, timeState.minute)
                      set(Calendar.SECOND, 0)
                      set(Calendar.MILLISECOND, 0)
                    }
                    .timeInMillis
                showDueTimePicker = false
              }
            ) {
              Text(strings.setTime)
            }
          }
        }
      }
    }
  }

  if (showDeleteConfirm && editingLoan != null && onDeleteLoan != null) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      icon = {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
        )
      },
      title = { Text(text = strings.deleteConfirmTitle, fontWeight = FontWeight.Bold) },
      text = {
        Text(
          text =
            strings.moneyDeleteConfirmMsg(
              editingLoan.personName,
              MoneyLoanSmsHelper.formatRupees(editingLoan.amountRupees),
            )
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirm = false
            onDeleteLoan(editingLoan)
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
        ) {
          Text(strings.deleteBtn)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancel) }
      },
    )
  }
}

private fun mergeUtcDateKeepingTime(originalMillis: Long, selectedUtcDateMillis: Long): Long {
  val current = Calendar.getInstance().apply { timeInMillis = originalMillis }
  val utc =
    Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      timeInMillis = selectedUtcDateMillis
    }
  current.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
  return current.timeInMillis
}

@Composable
private fun MoneyPickerCard(
  label: String,
  value: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
    modifier = modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).minimumInteractiveComponentSize(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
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
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun MoneyToggleCard(
  title: String,
  subtitle: String,
  checked: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color =
      if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border =
      BorderStroke(
        width = if (checked) 1.3.dp else 1.dp,
        color =
          if (checked) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
      ),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable { onCheckedChange(!checked) }
        .minimumInteractiveComponentSize(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.testTag(testTag),
      )
    }
  }
}
