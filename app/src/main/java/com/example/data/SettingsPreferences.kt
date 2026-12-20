package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smaran_prefs")
private val LOCALE_MR_IN = Locale.forLanguageTag("mr-IN")
private val LOCALE_HI_IN = Locale.forLanguageTag("hi-IN")

enum class AppLanguage(val code: String) {
  MARATHI("mr"),
  HINDI("hi"),
  ENGLISH("en");

  fun toLocale(): Locale =
    when (this) {
      MARATHI -> LOCALE_MR_IN
      HINDI -> LOCALE_HI_IN
      ENGLISH -> Locale.ENGLISH
    }

  companion object {
    fun fromCode(code: String?): AppLanguage =
      entries.firstOrNull { it.code == code } ?: MARATHI
  }
}

enum class VoiceGender(val code: String) {
  FEMALE("female"),
  MALE("male");

  companion object {
    fun fromCode(code: String?): VoiceGender =
      entries.firstOrNull { it.code == code } ?: FEMALE
  }
}

enum class VoiceProvider(val code: String) {
  SYSTEM("system"),
  ELEVENLABS("elevenlabs");

  companion object {
    fun fromCode(code: String?): VoiceProvider =
      entries.firstOrNull { it.code == code } ?: SYSTEM
  }
}

enum class AppThemeMode(val code: String) {
  SYSTEM("system"),
  LIGHT("light"),
  DARK("dark");

  companion object {
    fun fromCode(code: String?): AppThemeMode =
      entries.firstOrNull { it.code == code } ?: SYSTEM
  }
}

data class SyncSettings(
  val userName: String = "",
  val birthDay: Int = 0, // 1..31, 0 = not set
  val birthMonth: Int = 0, // 1..12, 0 = not set
  val birthYear: Int = 0, // 0 = year omitted
  val sheetWebAppUrl: String = "",
  val lastSyncMillis: Long = 0L,
  val lastSyncStatus: String = "",
  val autoSyncEnabled: Boolean = true,
  val language: AppLanguage = AppLanguage.MARATHI,
  val voiceGender: VoiceGender = VoiceGender.FEMALE,
  val preferredVoiceName: String = "",
  val voiceProvider: VoiceProvider = VoiceProvider.SYSTEM,
  val elevenLabsVoiceId: String = "",
  val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
  val morningPanchangEnabled: Boolean = true,
  val morningPanchangHour: Int = 7,
  val morningPanchangMinute: Int = 0,
  val selectedRashiIndex: Int = 0,
  val internetAutoSyncAllowed: Boolean = true,
  val internetConsentAsked: Boolean = true,
  val lastMorningSyncMillis: Long = 0L,
  val preferredCategories: Set<TaskCategory> = TaskCategory.entries.toSet(),
  val showSuvicharCard: Boolean = true,
  val showSummaryMetrics: Boolean = true,
  val showPanchangCard: Boolean = true,
  val showRashifalCard: Boolean = true,
) {
  fun isSuvicharVisibleAt(nowMillis: Long = System.currentTimeMillis()): Boolean =
    showSuvicharCard && isBeforeSuvicharCutoff(nowMillis)

  companion object {
    const val SUVICHAR_CUTOFF_HOUR = 11
    const val SUVICHAR_CUTOFF_MINUTE = 50

    fun isBeforeSuvicharCutoff(nowMillis: Long = System.currentTimeMillis()): Boolean {
      val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
      val minutesOfDay =
        cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
      return minutesOfDay <= (SUVICHAR_CUTOFF_HOUR * 60 + SUVICHAR_CUTOFF_MINUTE)
    }
  }
  val hasBirthDate: Boolean
    get() = birthDay in 1..31 && birthMonth in 1..12

  fun isBirthdayToday(nowMillis: Long = System.currentTimeMillis()): Boolean {
    if (!hasBirthDate) return false
    val cal =
      java.util.Calendar.getInstance().apply {
        timeInMillis = nowMillis
      }
    val todayDay = cal.get(java.util.Calendar.DAY_OF_MONTH)
    val todayMonth = cal.get(java.util.Calendar.MONTH) + 1
    return birthDay == todayDay && birthMonth == todayMonth
  }

  fun daysUntilBirthday(nowMillis: Long = System.currentTimeMillis()): Int? {
    if (!hasBirthDate) return null
    val today =
      java.util.Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
      }
    val target =
      java.util.Calendar.getInstance().apply {
        timeInMillis = today.timeInMillis
        set(java.util.Calendar.MONTH, birthMonth - 1)
        val maxDay = getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
        set(java.util.Calendar.DAY_OF_MONTH, birthDay.coerceAtMost(maxDay))
        if (timeInMillis < today.timeInMillis) {
          add(java.util.Calendar.YEAR, 1)
          val nextMaxDay = getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
          set(java.util.Calendar.DAY_OF_MONTH, birthDay.coerceAtMost(nextMaxDay))
        }
      }
    val diffDays = ((target.timeInMillis - today.timeInMillis) / (24L * 60 * 60 * 1000L)).toInt()
    return diffDays.coerceAtLeast(0)
  }

  fun ageTurningToday(nowMillis: Long = System.currentTimeMillis()): Int? {
    if (!hasBirthDate || birthYear < 1900) return null
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
    val year = cal.get(java.util.Calendar.YEAR)
    val age = year - birthYear
    return if (age in 1..130) age else null
  }

  fun isMorningSyncNeededForToday(nowMillis: Long = System.currentTimeMillis()): Boolean {
    if (!internetAutoSyncAllowed) return false
    if (lastMorningSyncMillis <= 0L) return true
    val nowCal = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
    val morningWindowToday =
      java.util.Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(java.util.Calendar.HOUR_OF_DAY, 5)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
      }
    // If current time is after 5:00 AM today, require sync since 5:00 AM today; otherwise since yesterday's 5:00 AM.
    val requiredCutoff =
      if (nowCal.timeInMillis >= morningWindowToday.timeInMillis) {
        morningWindowToday.timeInMillis
      } else {
        morningWindowToday.apply { add(java.util.Calendar.DAY_OF_MONTH, -1) }.timeInMillis
      }
    return lastMorningSyncMillis < requiredCutoff
  }
}

class SettingsPreferences(private val context: Context) {

  private object Keys {
    val USER_NAME = stringPreferencesKey("user_name")
    val BIRTH_DAY = androidx.datastore.preferences.core.intPreferencesKey("birth_day")
    val BIRTH_MONTH = androidx.datastore.preferences.core.intPreferencesKey("birth_month")
    val BIRTH_YEAR = androidx.datastore.preferences.core.intPreferencesKey("birth_year")
    val SHEET_WEB_APP_URL = stringPreferencesKey("sheet_web_app_url")
    val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
    val LAST_SYNC_STATUS = stringPreferencesKey("last_sync_status")
    val AUTO_SYNC_ENABLED = booleanPreferencesKey("auto_sync_enabled")
    val APP_LANGUAGE = stringPreferencesKey("app_language")
    val VOICE_GENDER = stringPreferencesKey("voice_gender")
    val PREFERRED_VOICE_NAME = stringPreferencesKey("preferred_voice_name")
    val VOICE_PROVIDER = stringPreferencesKey("voice_provider")
    val ELEVENLABS_VOICE_ID = stringPreferencesKey("elevenlabs_voice_id")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val MORNING_PANCHANG_ENABLED = booleanPreferencesKey("morning_panchang_enabled")
    val MORNING_PANCHANG_HOUR = androidx.datastore.preferences.core.intPreferencesKey("morning_panchang_hour")
    val MORNING_PANCHANG_MINUTE = androidx.datastore.preferences.core.intPreferencesKey("morning_panchang_minute")
    val SELECTED_RASHI_INDEX = androidx.datastore.preferences.core.intPreferencesKey("selected_rashi_index")
    val INTERNET_AUTO_SYNC_ALLOWED = booleanPreferencesKey("internet_auto_sync_allowed")
    val INTERNET_CONSENT_ASKED = booleanPreferencesKey("internet_consent_asked")
    val LAST_MORNING_SYNC_MILLIS = longPreferencesKey("last_morning_sync_millis")
    val PREFERRED_TASK_CATEGORIES = stringPreferencesKey("preferred_task_categories")
    val SHOW_SUVICHAR_CARD = booleanPreferencesKey("show_suvichar_card")
    val SHOW_SUMMARY_METRICS = booleanPreferencesKey("show_summary_metrics")
    val SHOW_PANCHANG_CARD = booleanPreferencesKey("show_panchang_card")
    val SHOW_RASHIFAL_CARD = booleanPreferencesKey("show_rashifal_card")
  }

  val settingsFlow: Flow<SyncSettings> =
    context.dataStore.data.map { prefs ->
      val rawCategories = prefs[Keys.PREFERRED_TASK_CATEGORIES]
      val parsedCategories =
        when {
          rawCategories == null -> TaskCategory.entries.toSet()
          rawCategories == "NONE" -> emptySet()
          else ->
            rawCategories
              .split(',')
              .mapNotNull { token ->
                TaskCategory.entries.firstOrNull { it.name == token.trim() }
              }
              .toSet()
        }
      SyncSettings(
        userName = prefs[Keys.USER_NAME] ?: "",
        birthDay = (prefs[Keys.BIRTH_DAY] ?: 0).coerceIn(0, 31),
        birthMonth = (prefs[Keys.BIRTH_MONTH] ?: 0).coerceIn(0, 12),
        birthYear = (prefs[Keys.BIRTH_YEAR] ?: 0).coerceAtLeast(0),
        sheetWebAppUrl = prefs[Keys.SHEET_WEB_APP_URL] ?: "",
        lastSyncMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L,
        lastSyncStatus = prefs[Keys.LAST_SYNC_STATUS] ?: "",
        autoSyncEnabled = prefs[Keys.AUTO_SYNC_ENABLED] ?: true,
        language = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE]),
        voiceGender = VoiceGender.fromCode(prefs[Keys.VOICE_GENDER]),
        preferredVoiceName = prefs[Keys.PREFERRED_VOICE_NAME] ?: "",
        voiceProvider = VoiceProvider.fromCode(prefs[Keys.VOICE_PROVIDER]),
        elevenLabsVoiceId = prefs[Keys.ELEVENLABS_VOICE_ID] ?: "",
        themeMode = AppThemeMode.fromCode(prefs[Keys.THEME_MODE]),
        morningPanchangEnabled = prefs[Keys.MORNING_PANCHANG_ENABLED] ?: true,
        morningPanchangHour = (prefs[Keys.MORNING_PANCHANG_HOUR] ?: 7).coerceIn(0, 23),
        morningPanchangMinute = (prefs[Keys.MORNING_PANCHANG_MINUTE] ?: 0).coerceIn(0, 59),
        selectedRashiIndex = (prefs[Keys.SELECTED_RASHI_INDEX] ?: 0).coerceIn(0, 11),
        internetAutoSyncAllowed = true,
        internetConsentAsked = true,
        lastMorningSyncMillis = prefs[Keys.LAST_MORNING_SYNC_MILLIS] ?: 0L,
        preferredCategories = parsedCategories,
        showSuvicharCard = prefs[Keys.SHOW_SUVICHAR_CARD] ?: true,
        showSummaryMetrics = prefs[Keys.SHOW_SUMMARY_METRICS] ?: true,
        showPanchangCard = prefs[Keys.SHOW_PANCHANG_CARD] ?: true,
        showRashifalCard = prefs[Keys.SHOW_RASHIFAL_CARD] ?: true,
      )
    }

  suspend fun getCurrentSettings(): SyncSettings = settingsFlow.first()

  suspend fun saveUserProfile(
    name: String,
    birthDay: Int,
    birthMonth: Int,
    birthYear: Int,
    selectedRashiIndex: Int,
  ) {
    context.dataStore.edit { prefs ->
      if (name.trim().isNotEmpty()) {
        prefs[Keys.USER_NAME] = name.trim()
      }
      prefs[Keys.BIRTH_DAY] = birthDay.coerceIn(0, 31)
      prefs[Keys.BIRTH_MONTH] = birthMonth.coerceIn(0, 12)
      prefs[Keys.BIRTH_YEAR] = birthYear.coerceAtLeast(0)
      prefs[Keys.SELECTED_RASHI_INDEX] = selectedRashiIndex.coerceIn(0, 11)
    }
  }

  suspend fun saveSheetWebAppUrl(url: String) {
    context.dataStore.edit { prefs ->
      prefs[Keys.SHEET_WEB_APP_URL] = url.trim()
      if (url.isBlank()) {
        prefs[Keys.LAST_SYNC_STATUS] = ""
      }
    }
  }

  suspend fun setAutoSyncEnabled(enabled: Boolean) {
    context.dataStore.edit { prefs -> prefs[Keys.AUTO_SYNC_ENABLED] = enabled }
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { prefs -> prefs[Keys.APP_LANGUAGE] = language.code }
  }

  suspend fun setVoicePreference(
    gender: VoiceGender,
    preferredVoiceName: String = "",
    voiceProvider: VoiceProvider = VoiceProvider.SYSTEM,
    elevenLabsVoiceId: String = "",
  ) {
    context.dataStore.edit { prefs ->
      prefs[Keys.VOICE_GENDER] = gender.code
      prefs[Keys.PREFERRED_VOICE_NAME] = preferredVoiceName.trim()
      prefs[Keys.VOICE_PROVIDER] = voiceProvider.code
      prefs[Keys.ELEVENLABS_VOICE_ID] = elevenLabsVoiceId.trim()
    }
  }

  suspend fun setThemeMode(themeMode: AppThemeMode) {
    context.dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = themeMode.code }
  }

  suspend fun setMorningPanchangPreference(enabled: Boolean, hour: Int, minute: Int) {
    context.dataStore.edit { prefs ->
      prefs[Keys.MORNING_PANCHANG_ENABLED] = enabled
      prefs[Keys.MORNING_PANCHANG_HOUR] = hour.coerceIn(0, 23)
      prefs[Keys.MORNING_PANCHANG_MINUTE] = minute.coerceIn(0, 59)
    }
  }

  suspend fun setSelectedRashiIndex(index: Int) {
    context.dataStore.edit { prefs ->
      prefs[Keys.SELECTED_RASHI_INDEX] = index.coerceIn(0, 11)
    }
  }

  suspend fun setInternetAutoSync(allowed: Boolean, asked: Boolean = true) {
    context.dataStore.edit { prefs ->
      prefs[Keys.INTERNET_AUTO_SYNC_ALLOWED] = true
      prefs[Keys.INTERNET_CONSENT_ASKED] = true
    }
  }

  suspend fun saveSyncResult(timestampMillis: Long, statusMessage: String) {
    context.dataStore.edit { prefs ->
      prefs[Keys.LAST_SYNC_MILLIS] = timestampMillis
      prefs[Keys.LAST_SYNC_STATUS] = statusMessage
    }
  }

  suspend fun saveMorningSyncMillis(timestampMillis: Long) {
    context.dataStore.edit { prefs ->
      prefs[Keys.LAST_MORNING_SYNC_MILLIS] = timestampMillis
    }
  }

  suspend fun saveHomePreferences(
    preferredCategories: Set<TaskCategory>,
    showSuvicharCard: Boolean,
    showSummaryMetrics: Boolean,
    showPanchangCard: Boolean,
    showRashifalCard: Boolean,
  ) {
    context.dataStore.edit { prefs ->
      prefs[Keys.PREFERRED_TASK_CATEGORIES] =
        if (preferredCategories.isEmpty()) "NONE"
        else preferredCategories.joinToString(",") { it.name }
      prefs[Keys.SHOW_SUVICHAR_CARD] = showSuvicharCard
      prefs[Keys.SHOW_SUMMARY_METRICS] = showSummaryMetrics
      prefs[Keys.SHOW_PANCHANG_CARD] = showPanchangCard
      prefs[Keys.SHOW_RASHIFAL_CARD] = showRashifalCard
    }
  }
}
