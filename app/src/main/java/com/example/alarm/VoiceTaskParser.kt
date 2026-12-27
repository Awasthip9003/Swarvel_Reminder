package com.example.alarm

import android.content.Intent
import android.speech.RecognizerIntent
import com.example.data.AppLanguage
import java.util.Calendar
import java.util.Locale

data class ParsedSpokenTask(
  val title: String,
  val triggerAtMillis: Long?,
)

object VoiceTaskParser {

  fun createSpeechIntent(language: AppLanguage, prompt: String): Intent {
    val languageTag =
      when (language) {
        AppLanguage.MARATHI -> "mr-IN"
        AppLanguage.HINDI -> "hi-IN"
        AppLanguage.ENGLISH -> "en-IN"
      }
    return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
      putExtra(
        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
      )
      putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
      putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
      putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
      putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
    }
  }

  /**
   * Extracts clean task title and optional relative/clock schedule from spoken input in English,
   * Marathi, or Hindi. Leaves original text intact if no clear time phrase is detected.
   */
  fun parseSpokenTask(rawText: String, nowMillis: Long = System.currentTimeMillis()): ParsedSpokenTask {
    val trimmed = rawText.trim()
    if (trimmed.isEmpty()) return ParsedSpokenTask(title = "", triggerAtMillis = null)

    var working = normalizeDevanagariDigits(trimmed)
    var parsedMillis: Long? = null

    // 1. Relative minutes: "in 10 minutes", "after 5 mins", "10 मिनिटांनी", "10 मिनट बाद"
    val minutePatterns =
      listOf(
        Regex("""(?i)\b(?:in|after)\s+(\d{1,3})\s*(?:min|mins|minute|minutes)\b"""),
        Regex("""(\d{1,3})\s*(?:मिनिटांनी|मिनिटात|मिनिटे|मिनिट|मिनट बाद|मिनट में|मिनट)\b?"""),
      )
    for (regex in minutePatterns) {
      val match = regex.find(working)
      if (match != null) {
        val mins = match.groupValues[1].toLongOrNull()
        if (mins != null && mins in 1L..720L) {
          parsedMillis =
            Calendar.getInstance()
              .apply {
                timeInMillis = nowMillis + mins * 60_000L
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
              }
              .timeInMillis
          working = working.removeRange(match.range).trim()
          break
        }
      }
    }

    // 2. Relative hours: "in 2 hours", "2 तासांनी", "2 घंटे बाद"
    if (parsedMillis == null) {
      val hourPatterns =
        listOf(
          Regex("""(?i)\b(?:in|after)\s+(\d{1,2})\s*(?:hr|hrs|hour|hours)\b"""),
          Regex("""(\d{1,2})\s*(?:तासांनी|तासात|तास|घंटे बाद|घंटे में|घंटा बाद|घंटा)\b?"""),
        )
      for (regex in hourPatterns) {
        val match = regex.find(working)
        if (match != null) {
          val hrs = match.groupValues[1].toLongOrNull()
          if (hrs != null && hrs in 1L..48L) {
            parsedMillis =
              Calendar.getInstance()
                .apply {
                  timeInMillis = nowMillis + hrs * 3_600_000L
                  set(Calendar.SECOND, 0)
                  set(Calendar.MILLISECOND, 0)
                }
                .timeInMillis
            working = working.removeRange(match.range).trim()
            break
          }
        }
      }
    }

    // 3. Explicit clock time: "at 7:30 pm", "at 8 am", "सकाळी 7 वाजता", "सुबह 8 बजे"
    if (parsedMillis == null) {
      val isTomorrow =
        working.contains("tomorrow", ignoreCase = true) ||
          working.contains("उद्या") ||
          working.contains("कल")

      val clockRegex =
        Regex(
          """(?i)(?:(?:at|सकाळी|दुपारी|संध्याकाळी|रात्री|सुबह|दोपहर|शाम|रात)\s+)?(\d{1,2})(?::(\d{2}))?\s*(a\.?m\.?|p\.?m\.?|वाजता|बजे)?"""
        )
      val matches = clockRegex.findAll(working).toList()
      val match = matches.firstOrNull { m ->
        m.groupValues[3].isNotBlank() ||
          m.value.contains("at ", ignoreCase = true) ||
          m.value.contains("वाजता") ||
          m.value.contains("बजे")
      } ?: matches.firstOrNull()

      val hasTimeKeyword =
        match != null &&
          (match.groupValues[3].isNotBlank() ||
            match.value.contains("at ", ignoreCase = true) ||
            match.value.contains("वाजता") ||
            match.value.contains("बजे"))

      if (match != null && hasTimeKeyword) {
        val rawHour = match.groupValues[1].toIntOrNull()
        val minute = match.groupValues[2].toIntOrNull()?.coerceIn(0, 59) ?: 0
        val suffix = match.groupValues[3].lowercase(Locale.ROOT)
        val fullLower = working.lowercase(Locale.ROOT)

        if (rawHour != null && rawHour in 0..23) {
          val hour24 =
            when {
              suffix.startsWith("a") -> if (rawHour == 12 || rawHour == 0) 0 else rawHour
              suffix.startsWith("p") -> if (rawHour < 12) rawHour + 12 else rawHour
              fullLower.contains("दुपारी") ||
                fullLower.contains("संध्याकाळी") ||
                fullLower.contains("रात्री") ||
                fullLower.contains("दोपहर") ||
                fullLower.contains("शाम") ||
                fullLower.contains("रात") ->
                if (rawHour == 12) 0 else if (rawHour in 1..11) rawHour + 12 else rawHour
              else -> rawHour
            }.coerceIn(0, 23)

          val cal =
            Calendar.getInstance().apply {
              timeInMillis = nowMillis
              if (isTomorrow) add(Calendar.DAY_OF_YEAR, 1)
              set(Calendar.HOUR_OF_DAY, hour24)
              set(Calendar.MINUTE, minute)
              set(Calendar.SECOND, 0)
              set(Calendar.MILLISECOND, 0)
              if (!isTomorrow && timeInMillis <= nowMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
              }
            }
          parsedMillis = cal.timeInMillis
          working = working.removeRange(match.range).trim()
        }
      }
    }

    val cleanedTitle =
      working
        .replace(Regex("""\b(tomorrow|today|उद्या|आज|कल)\b""", RegexOption.IGNORE_CASE), "")
        .replace(Regex("""\s{2,}"""), " ")
        .trim(',', '.', '-', ' ')
        .ifBlank { trimmed }

    return ParsedSpokenTask(title = cleanedTitle, triggerAtMillis = parsedMillis)
  }

  private fun normalizeDevanagariDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
      if (ch in '\u0966'..'\u096F') {
        sb.append(('0'.code + (ch.code - '\u0966'.code)).toChar())
      } else {
        sb.append(ch)
      }
    }
    return sb.toString()
  }
}
