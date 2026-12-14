package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarm.AnnouncementFormatter
import com.example.data.AppLanguage
import com.example.data.VoiceGender
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.HeroEndDark
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroMidDark
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartDark
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.PeachSpark

import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.rememberDatePickerState
import com.example.data.SyncSettings
import com.example.panchang.RashiBhavishyaEngine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.runtime.mutableIntStateOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserNameOnboardingScreen(
  language: AppLanguage,
  onSelectLanguage: (AppLanguage) -> Unit,
  onSaveProfile: (name: String, birthDay: Int, birthMonth: Int, birthYear: Int) -> Unit,
) {
  val strings = AppStrings.forLanguage(language)
  val context = LocalContext.current
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  var nameInput by remember { mutableStateOf("") }
  var birthDay by remember { mutableIntStateOf(0) }
  var birthMonth by remember { mutableIntStateOf(0) }
  var birthYear by remember { mutableIntStateOf(0) }
  var showBirthDatePicker by remember { mutableStateOf(false) }
  var logoStyle by remember { mutableStateOf(SwarVelColorStyle.SPECTRUM) }

  val heroBrush =
    Brush.verticalGradient(
      colors =
        if (isDark) listOf(HeroStartDark, HeroMidDark, HeroEndDark)
        else listOf(HeroStartLight, HeroMidLight, HeroEndLight)
    )

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .systemBarsPadding()
        .imePadding(),
  ) {
    // Aurora radiant top header backdrop
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(232.dp)
          .background(
            brush = heroBrush,
            shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp),
          )
          .drawBehind {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(PeachSpark.copy(alpha = 0.26f), Color.Transparent),
                  center = Offset(size.width * 0.85f, size.height * 0.2f),
                  radius = 120.dp.toPx(),
                )
            )
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(CoralAccentStart.copy(alpha = 0.22f), Color.Transparent),
                  center = Offset(size.width * 0.12f, size.height * 0.85f),
                  radius = 110.dp.toPx(),
                )
            )
          }
    )

    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SwarVelBrandBadge(
          colorStyle = logoStyle,
          onDarkOrHeroBackground = true,
          fontSize = 19.sp,
          emblemSize = 26.dp,
          showPillBackdrop = true,
          onClick = { logoStyle = logoStyle.next() },
          modifier = Modifier.testTag("onboarding_swarvel_logo"),
        )

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = Color.White.copy(alpha = 0.18f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Translate,
              contentDescription = strings.chooseLanguageTitle,
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = language.shortBadgeLabel(),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      ElevatedCard(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp),
        modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(72.dp)
                .clip(CircleShape)
                .background(
                  Brush.linearGradient(listOf(CoralAccentStart, CoralAccentEnd))
                ),
          ) {
            Icon(
              imageVector = Icons.Rounded.RecordVoiceOver,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(34.dp),
            )
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = strings.onboardingNameTitle,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = strings.onboardingNameSubtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }

          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = strings.chooseLanguageTitle,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              AppLanguage.entries.forEach { option ->
                val selected = option == language
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color =
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                  border =
                    BorderStroke(
                      width = if (selected) 1.5.dp else 1.dp,
                      color =
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    ),
                  modifier =
                    Modifier.weight(1f)
                      .clip(RoundedCornerShape(14.dp))
                      .clickable { onSelectLanguage(option) }
                      .minimumInteractiveComponentSize()
                      .testTag("onboarding_lang_${option.code}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    if (selected) {
                      Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp),
                      )
                      Spacer(Modifier.width(4.dp))
                    }
                    Text(
                      text = option.nativeDisplayName(),
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                      color =
                        if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }

          OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            label = { Text(strings.userNameFieldLabel) },
            placeholder = { Text(strings.userNameFieldPlaceholder) },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions =
              KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
              ),
            keyboardActions =
              KeyboardActions(
                onDone = {
                  if (nameInput.isNotBlank()) {
                    onSaveProfile(nameInput.trim(), birthDay, birthMonth, birthYear)
                  }
                }
              ),
            modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input"),
          )

          BirthDateSelectorCard(
            birthDay = birthDay,
            birthMonth = birthMonth,
            birthYear = birthYear,
            language = language,
            strings = strings,
            onPickDate = { showBirthDatePicker = true },
            onClearDate = {
              birthDay = 0
              birthMonth = 0
              birthYear = 0
            },
            modifier = Modifier.fillMaxWidth().testTag("onboarding_birthdate_card"),
          )

          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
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
                val sampleName =
                  nameInput.trim().ifBlank {
                    when (language) {
                      AppLanguage.MARATHI -> "मित्र"
                      AppLanguage.HINDI -> "दोस्त"
                      AppLanguage.ENGLISH -> "Friend"
                    }
                  }
                val sampleTask =
                  when (language) {
                    AppLanguage.MARATHI -> "औषध घेणे"
                    AppLanguage.HINDI -> "दवा लेना"
                    AppLanguage.ENGLISH -> "Morning Walk"
                  }
                Text(
                  text =
                    AnnouncementFormatter.formatForLanguage(
                      context = context,
                      language = language,
                      userName = sampleName,
                      taskName = sampleTask,
                      voiceGender = VoiceGender.FEMALE,
                    ),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          val ctaEnabled = nameInput.isNotBlank()
          Surface(
            shape = RoundedCornerShape(18.dp),
            shadowElevation = if (ctaEnabled) 6.dp else 0.dp,
            color = Color.Transparent,
            modifier =
              Modifier.fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                  brush =
                    if (ctaEnabled) {
                      Brush.linearGradient(listOf(CoralAccentStart, CoralAccentEnd))
                    } else {
                      Brush.linearGradient(
                        listOf(
                          MaterialTheme.colorScheme.surfaceVariant,
                          MaterialTheme.colorScheme.surfaceVariant,
                        )
                      )
                    }
                )
                .clickable(enabled = ctaEnabled) {
                  onSaveProfile(nameInput.trim(), birthDay, birthMonth, birthYear)
                }
                .testTag("onboarding_continue_button"),
          ) {
            Row(
              modifier = Modifier.fillMaxSize(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              val ctaContentColor =
                if (ctaEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
              Text(
                text = strings.continueBtn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = ctaContentColor,
              )
              Spacer(Modifier.width(8.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = ctaContentColor,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }

    if (showBirthDatePicker) {
      BirthDatePickerModal(
        initialDay = birthDay,
        initialMonth = birthMonth,
        initialYear = birthYear,
        strings = strings,
        onDismiss = { showBirthDatePicker = false },
        onConfirm = { d, m, y ->
          birthDay = d
          birthMonth = m
          birthYear = y
          showBirthDatePicker = false
        },
      )
    }
  }
}

fun AppLanguage.nativeDisplayName(): String =
  when (this) {
    AppLanguage.MARATHI -> "मराठी"
    AppLanguage.HINDI -> "हिंदी"
    AppLanguage.ENGLISH -> "English"
  }

fun AppLanguage.shortBadgeLabel(): String =
  when (this) {
    AppLanguage.MARATHI -> "मराठी"
    AppLanguage.HINDI -> "हिंदी"
    AppLanguage.ENGLISH -> "EN"
  }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileDialog(
  settings: SyncSettings,
  onDismiss: () -> Unit,
  onSaveProfile:
    (
      name: String,
      birthDay: Int,
      birthMonth: Int,
      birthYear: Int,
      selectedRashiIndex: Int,
    ) -> Unit,
) {
  val strings = AppStrings.forLanguage(settings.language)
  var name by remember(settings.userName) { mutableStateOf(settings.userName) }
  var birthDay by remember(settings.birthDay) { mutableIntStateOf(settings.birthDay) }
  var birthMonth by remember(settings.birthMonth) { mutableIntStateOf(settings.birthMonth) }
  var birthYear by remember(settings.birthYear) { mutableIntStateOf(settings.birthYear) }
  var rashiIndex by remember(settings.selectedRashiIndex) {
    mutableIntStateOf(settings.selectedRashiIndex)
  }
  var showDatePicker by remember { mutableStateOf(false) }

  val allRashis = remember(settings.language) {
    RashiBhavishyaEngine.getAllRashis(settings.language)
  }
  val previewProfile =
    remember(name, birthDay, birthMonth, birthYear, rashiIndex) {
      settings.copy(
        userName = name,
        birthDay = birthDay,
        birthMonth = birthMonth,
        birthYear = birthYear,
        selectedRashiIndex = rashiIndex,
      )
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    icon = {
      Box(
        modifier =
          Modifier.size(50.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(HeroStartLight, HeroMidLight))),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Person,
          contentDescription = null,
          tint = GoldGlow,
        )
      }
    },
    title = { Text(text = strings.profileTitle, fontWeight = FontWeight.Bold) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text(strings.userNameFieldLabel) },
          placeholder = { Text(strings.userNameFieldPlaceholder) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("edit_name_input"),
        )

        BirthDateSelectorCard(
          birthDay = birthDay,
          birthMonth = birthMonth,
          birthYear = birthYear,
          language = settings.language,
          strings = strings,
          onPickDate = { showDatePicker = true },
          onClearDate = {
            birthDay = 0
            birthMonth = 0
            birthYear = 0
          },
          modifier = Modifier.fillMaxWidth().testTag("profile_birthdate_card"),
        )

        val daysLeft = previewProfile.daysUntilBirthday()
        if (previewProfile.isBirthdayToday()) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Cake,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = strings.birthdayTodayBadge,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        } else if (daysLeft != null) {
          Text(
            text = strings.birthdayCountdownMsg(daysLeft),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold,
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = strings.yourRashiLabel,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            allRashis.forEach { rashi ->
              val selected = rashi.index == rashiIndex
              Surface(
                shape = RoundedCornerShape(999.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border =
                  BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color =
                      if (selected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                  ),
                modifier =
                  Modifier.clip(RoundedCornerShape(999.dp))
                    .clickable { rashiIndex = rashi.index }
                    .minimumInteractiveComponentSize()
                    .testTag("profile_rashi_${rashi.index}"),
              ) {
                Text(
                  text = "${rashi.symbol} ${rashi.shortName}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  color =
                    if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSaveProfile(name.trim(), birthDay, birthMonth, birthYear, rashiIndex) },
        enabled = name.isNotBlank(),
        modifier = Modifier.testTag("save_profile_button"),
      ) {
        Text(strings.saveBtn)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancel) }
    },
  )

  if (showDatePicker) {
    BirthDatePickerModal(
      initialDay = birthDay,
      initialMonth = birthMonth,
      initialYear = birthYear,
      strings = strings,
      onDismiss = { showDatePicker = false },
      onConfirm = { d, m, y ->
        birthDay = d
        birthMonth = m
        birthYear = y
        showDatePicker = false
      },
    )
  }
}

@Composable
private fun BirthDateSelectorCard(
  birthDay: Int,
  birthMonth: Int,
  birthYear: Int,
  language: AppLanguage,
  strings: UiStrings,
  onPickDate: () -> Unit,
  onClearDate: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val formattedDate =
    remember(birthDay, birthMonth, birthYear, language) {
      if (birthDay in 1..31 && birthMonth in 1..12) {
        val locale =
          when (language) {
            AppLanguage.MARATHI -> Locale("mr", "IN")
            AppLanguage.HINDI -> Locale("hi", "IN")
            AppLanguage.ENGLISH -> Locale.ENGLISH
          }
        val cal =
          Calendar.getInstance().apply {
            set(Calendar.YEAR, if (birthYear >= 1900) birthYear else 2000)
            set(Calendar.MONTH, birthMonth - 1)
            set(Calendar.DAY_OF_MONTH, birthDay.coerceAtMost(getActualMaximum(Calendar.DAY_OF_MONTH)))
          }
        val pattern = if (birthYear >= 1900) "dd MMM yyyy" else "dd MMM"
        SimpleDateFormat(pattern, locale).format(Date(cal.timeInMillis))
      } else {
        null
      }
    }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onPickDate)
        .minimumInteractiveComponentSize(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Cake,
        contentDescription = strings.birthDateLabel,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = strings.birthDateLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = formattedDate ?: strings.birthDatePlaceholder,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = if (formattedDate != null) FontWeight.SemiBold else FontWeight.Normal,
          color =
            if (formattedDate != null) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (formattedDate != null) {
        IconButton(
          onClick = onClearDate,
          modifier = Modifier.size(36.dp).testTag("clear_birthdate_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = strings.clearDateBtn,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      } else {
        Icon(
          imageVector = Icons.Rounded.CalendarMonth,
          contentDescription = strings.setDate,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthDatePickerModal(
  initialDay: Int,
  initialMonth: Int,
  initialYear: Int,
  strings: UiStrings,
  onDismiss: () -> Unit,
  onConfirm: (day: Int, month: Int, year: Int) -> Unit,
) {
  val initialUtcMillis =
    remember(initialDay, initialMonth, initialYear) {
      val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
      if (initialDay in 1..31 && initialMonth in 1..12) {
        utc.set(Calendar.YEAR, if (initialYear >= 1900) initialYear else 1998)
        utc.set(Calendar.MONTH, initialMonth - 1)
        utc.set(
          Calendar.DAY_OF_MONTH,
          initialDay.coerceAtMost(utc.getActualMaximum(Calendar.DAY_OF_MONTH)),
        )
      } else {
        utc.set(Calendar.YEAR, 1998)
        utc.set(Calendar.MONTH, Calendar.JANUARY)
        utc.set(Calendar.DAY_OF_MONTH, 1)
      }
      utc.set(Calendar.HOUR_OF_DAY, 0)
      utc.set(Calendar.MINUTE, 0)
      utc.set(Calendar.SECOND, 0)
      utc.set(Calendar.MILLISECOND, 0)
      utc.timeInMillis
    }

  val nowMillis = remember { System.currentTimeMillis() }
  val datePickerState =
    rememberDatePickerState(
      initialSelectedDateMillis = initialUtcMillis,
      selectableDates =
        object : SelectableDates {
          override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= nowMillis
        },
    )

  DatePickerDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(
        onClick = {
          val selectedMillis = datePickerState.selectedDateMillis
          if (selectedMillis != null) {
            val utcCal =
              Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = selectedMillis
              }
            onConfirm(
              utcCal.get(Calendar.DAY_OF_MONTH),
              utcCal.get(Calendar.MONTH) + 1,
              utcCal.get(Calendar.YEAR),
            )
          } else {
            onDismiss()
          }
        }
      ) {
        Text(strings.setDate)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancel) }
    },
  ) {
    DatePicker(state = datePickerState)
  }
}
