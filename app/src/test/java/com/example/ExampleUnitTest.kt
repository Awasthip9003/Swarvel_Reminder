package com.example

import com.example.alarm.VoiceTaskParser
import com.example.data.AppLanguage
import com.example.data.SyncSettings
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.data.TaskRepository
import com.example.network.SheetGetResponse
import com.example.network.SheetTaskDto
import com.example.news.DailyNewsRssParser
import com.example.news.NewsAndHistoryRepository
import com.example.news.NewsTopic
import com.example.news.OnThisDayEntryDto
import com.example.news.OnThisDayPageDto
import com.example.news.OnThisDayType
import com.example.news.PageTitlesDto
import com.example.news.WikimediaOnThisDayResponse
import com.example.panchang.ChandrabalaLevel
import com.example.panchang.HinduPanchangEngine
import com.example.panchang.RashiBhavishyaEngine
import com.example.panchang.SpecialTithiType
import com.example.ui.InAppUrlValidator
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun parseSpokenTask_englishRelativeMinutes_extractsTitleAndSchedule() {
    val base = 1_700_000_000_000L
    val parsed = VoiceTaskParser.parseSpokenTask("Call dentist in 15 minutes", nowMillis = base)
    assertEquals("Call dentist", parsed.title)
    assertNotNull(parsed.triggerAtMillis)
    val expected =
      Calendar.getInstance().apply {
        timeInMillis = base + 15 * 60_000L
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    assertEquals(expected, parsed.triggerAtMillis)
  }

  @Test
  fun parseSpokenTask_marathiDevanagariMinutes_extractsTitleAndSchedule() {
    val base = 1_700_000_000_000L
    val parsed = VoiceTaskParser.parseSpokenTask("१० मिनिटांनी औषध घेणे", nowMillis = base)
    assertEquals("औषध घेणे", parsed.title)
    assertNotNull(parsed.triggerAtMillis)
  }

  @Test
  fun parseSpokenTask_hindiHourPhrase_extractsTitleAndSchedule() {
    val base = 1_700_000_000_000L
    val parsed = VoiceTaskParser.parseSpokenTask("2 घंटे बाद मीटिंग", nowMillis = base)
    assertEquals("मीटिंग", parsed.title)
    assertNotNull(parsed.triggerAtMillis)
  }

  @Test
  fun parseSpokenTask_plainTextWithoutTime_keepsOriginalTitle() {
    val parsed = VoiceTaskParser.parseSpokenTask("Buy groceries and milk")
    assertEquals("Buy groceries and milk", parsed.title)
    assertNull(parsed.triggerAtMillis)
  }

  @Test
  fun taskCategory_inferFromMultilingualText_mapsCorrectly() {
    assertEquals(TaskCategory.MEDICATION, TaskCategory.inferFromText("Dolo 500 after food"))
    assertEquals(TaskCategory.MEDICATION, TaskCategory.inferFromText("सकाळी औषध घेणे"))
    assertEquals(TaskCategory.STUDY, TaskCategory.inferFromText("गणित अभ्यास"))
    assertEquals(TaskCategory.MEETING, TaskCategory.inferFromText("ऑफिस मीटिंग"))
    assertEquals(TaskCategory.BIRTHDAY, TaskCategory.inferFromText("राहुलचा वाढदिवस"))
    assertEquals(TaskCategory.BIRTHDAY, TaskCategory.inferFromText("Mom Birthday wish"))
    assertEquals(TaskCategory.YOGA, TaskCategory.inferFromText("सकाळी योगा व मेडिटेशन"))
    assertEquals(TaskCategory.YOGA, TaskCategory.inferFromText("Morning Pranayama & Yoga"))
    assertEquals(TaskCategory.GENERAL, TaskCategory.inferFromText("Water plants"))
  }

  @Test
  fun taskEntity_taskCategory_usesStoredCategoryWhenValid() {
    val entity =
      TaskEntity(
        id = "1",
        title = "Water plants",
        triggerAtMillis = 1_700_000_000_000L,
        category = TaskCategory.STUDY.name,
      )
    assertEquals(TaskCategory.STUDY, entity.taskCategory)
  }

  @Test
  fun sheetBackupMapping_preservesAllReminderFields() {
    val original =
      TaskEntity(
        id = "task-42",
        title = "Take Dolo 500",
        notes = "After lunch",
        triggerAtMillis = 1_790_000_000_000L,
        isCompleted = false,
        updatedAtMillis = 1_789_000_000_000L,
        category = TaskCategory.MEDICATION.name,
        isSkipped = true,
      )

    val dto = original.toSheetDto()
    val restored = TaskEntity.fromSheetDto(dto)

    assertEquals(original.id, restored.id)
    assertEquals(original.title, restored.title)
    assertEquals(original.notes, restored.notes)
    assertEquals(original.triggerAtMillis, restored.triggerAtMillis)
    assertEquals(original.isCompleted, restored.isCompleted)
    assertEquals(original.category, restored.category)
    assertEquals(original.isSkipped, restored.isSkipped)
    assertTrue(restored.isSynced)
  }

  @Test
  fun sheetGetResponse_parsesLegacyRowsWithoutCategoryOrSkippedColumns() {
    val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    val adapter = moshi.adapter(SheetGetResponse::class.java)
    val legacyJson =
      """
      {
        "status": "success",
        "tasks": [
          {
            "id": "legacy-1",
            "title": "Math homework",
            "notes": "Chapter 5",
            "triggerAtMillis": 1790000000000,
            "isCompleted": false,
            "updatedAtMillis": 1789000000000
          }
        ]
      }
      """.trimIndent()

    val parsed = adapter.fromJson(legacyJson)
    assertNotNull(parsed)
    assertEquals(1, parsed?.tasks?.size)
    val restored = TaskEntity.fromSheetDto(parsed!!.tasks.first())
    assertEquals(TaskCategory.STUDY, restored.taskCategory)
    assertFalse(restored.isSkipped)
  }

  @Test
  fun hinduPanchang_upcoming45Days_findsAmavasyaPurnimaAndEkadashi() {
    val start =
      Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
        set(2026, Calendar.OCTOBER, 7, 7, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis

    val upcoming =
      HinduPanchangEngine.upcomingSpecialDays(
        startMillis = start,
        horizonDays = 45,
        language = AppLanguage.MARATHI,
      )

    assertTrue(upcoming.any { it.info.isAmavasya })
    assertTrue(upcoming.any { it.info.isPurnima })
    assertTrue(upcoming.count { it.info.specialType == SpecialTithiType.EKADASHI } >= 2)
  }

  @Test
  fun hinduPanchang_year2026_resolvesMajorMarathiFestivalsAndMakarSankranti() {
    val jan14 =
      Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
        set(2026, Calendar.JANUARY, 14, 7, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    val sankrantiInfo = HinduPanchangEngine.forMillis(jan14, AppLanguage.MARATHI)
    assertTrue(sankrantiInfo.festivals.contains("मकर संक्रांत"))

    val jan1 =
      Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
        set(2026, Calendar.JANUARY, 1, 7, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    val yearFestivals =
      HinduPanchangEngine.upcomingSpecialDays(
        startMillis = jan1,
        horizonDays = 365,
        language = AppLanguage.MARATHI,
      ).flatMap { it.info.festivals }

    assertTrue(yearFestivals.contains("गुढी पाडवा"))
    assertTrue(yearFestivals.contains("श्री गणेश चतुर्थी"))
    assertTrue(yearFestivals.contains("लक्ष्मीपूजन (दिवाळी अमावस्या)"))
    assertTrue(yearFestivals.contains("महाशिवरात्री"))
  }

  @Test
  fun hinduPanchang_morningVoiceAnnouncement_includesVaarTithiAndAmavasya() {
    val start =
      Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
        set(2026, Calendar.OCTOBER, 7, 7, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    val amavasyaItem =
      HinduPanchangEngine.upcomingSpecialDays(
        startMillis = start,
        horizonDays = 35,
        language = AppLanguage.MARATHI,
      ).first { it.info.isAmavasya }

    val spoken =
      HinduPanchangEngine.formatMorningVoiceAnnouncement(
        info = amavasyaItem.info,
        userName = "प्रदीप",
        language = AppLanguage.MARATHI,
      )
    assertTrue(spoken.contains("प्रदीप"))
    assertTrue(spoken.contains(amavasyaItem.info.vaarName))
    assertTrue(spoken.contains("अमावस्या"))
  }

  @Test
  fun rashiBhavishya_panchangBased_computesAll12RashisWithChandrabala() {
    val date =
      Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
        set(2026, Calendar.DECEMBER, 12, 7, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis

    val allForecasts = RashiBhavishyaEngine.allForecastsForDate(date, AppLanguage.MARATHI)
    assertEquals(12, allForecasts.size)

    // Exactly 6 Rashis get Uttam Chandrabala (1, 3, 6, 7, 10, 11), 3 Madhyam (2, 5, 9), 3 Savadhan (4, 8, 12)
    assertEquals(6, allForecasts.count { it.chandrabala == ChandrabalaLevel.UTTAM })
    assertEquals(3, allForecasts.count { it.chandrabala == ChandrabalaLevel.MADHYAM })
    assertEquals(3, allForecasts.count { it.chandrabala == ChandrabalaLevel.SAVADHAN })

    val transitRashi = allForecasts.first().panchangInfo.chandraRashiIndex
    val eighthFromMoon = (transitRashi - 7 + 12) % 12
    val chandrashtamaForecast = allForecasts[eighthFromMoon]
    assertEquals(8, chandrashtamaForecast.transitHouse)
    assertTrue(chandrashtamaForecast.chandrabalaLabel.contains("चंद्राष्टम"))

    val voiceText =
      RashiBhavishyaEngine.formatVoiceSummary(
        forecast = allForecasts.first(),
        userName = "प्रदीप",
        language = AppLanguage.MARATHI,
      )
    assertTrue(voiceText.contains("प्रदीप"))
    assertTrue(voiceText.contains(allForecasts.first().panchangInfo.nakshatraName))
  }

  @Test
  fun dailyRepeat_nextDailyTriggerMillis_preservesTimeAndAdvancesToNextDay() {
    val baseTrigger =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 12, 6, 30, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    val nowSameMorningAfterTrigger =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 12, 6, 30, 5)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis

    val nextMillis = TaskEntity.nextDailyTriggerMillis(baseTrigger, nowSameMorningAfterTrigger)
    val nextCal = Calendar.getInstance().apply { timeInMillis = nextMillis }
    assertEquals(13, nextCal.get(Calendar.DAY_OF_MONTH))
    assertEquals(6, nextCal.get(Calendar.HOUR_OF_DAY))
    assertEquals(30, nextCal.get(Calendar.MINUTE))
  }

  @Test
  fun userProfile_birthdayDetectionCountdownAndWishVoice_workAcrossLanguages() {
    val today =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 12, 8, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    val birthdayProfile =
      SyncSettings(
        userName = "प्रदीप",
        birthDay = 12,
        birthMonth = 12,
        birthYear = 1996,
      )

    assertTrue(birthdayProfile.hasBirthDate)
    assertTrue(birthdayProfile.isBirthdayToday(today))
    assertEquals(0, birthdayProfile.daysUntilBirthday(today))
    assertEquals(30, birthdayProfile.ageTurningToday(today))

    val upcomingProfile = birthdayProfile.copy(birthDay = 15, birthMonth = 12)
    assertFalse(upcomingProfile.isBirthdayToday(today))
    assertEquals(3, upcomingProfile.daysUntilBirthday(today))

    val marathiWish = HinduPanchangEngine.formatBirthdayWishVoice("प्रदीप", 30, AppLanguage.MARATHI)
    assertTrue(marathiWish.contains("प्रदीप"))
    assertTrue(marathiWish.contains("३०") || marathiWish.contains("30"))
    assertTrue(marathiWish.contains("वाढदिवसाच्या"))
  }

  @Test
  fun dailyNewsRssParser_parsesMarathiHeadlinesStripsHtmlAndMarksImportant() {
    val sampleRss =
      """
      <?xml version="1.0" encoding="UTF-8"?>
      <rss version="2.0">
        <channel>
          <title>Top stories - Marathi</title>
          <item>
            <title>पुणे आणि मुंबईत आज महत्त्वाची बैठक - लोकमत</title>
            <link>https://example.com/news/1</link>
            <pubDate>Sat, 12 Dec 2026 08:30:00 GMT</pubDate>
            <description>&lt;a href="https://example.com"&gt;सविस्तर बातमी&lt;/a&gt; &amp;amp; ताज्या घडामोडी</description>
            <source url="https://lokmat.com">Lokmat</source>
          </item>
          <item>
            <title>Cricket match highlights - ESPN</title>
            <link>https://example.com/news/2</link>
            <pubDate>Sat, 12 Dec 2026 07:00:00 GMT</pubDate>
            <description>Match report &amp; scores</description>
          </item>
        </channel>
      </rss>
      """.trimIndent()

    val parsed = DailyNewsRssParser.parse(sampleRss)
    assertEquals(2, parsed.size)
    assertEquals("पुणे आणि मुंबईत आज महत्त्वाची बैठक", parsed[0].title)
    assertEquals("Lokmat", parsed[0].source)
    assertTrue(parsed[0].isImportant)
    assertFalse(parsed[0].summary.contains("<a"))
    assertTrue(parsed[0].summary.contains("सविस्तर बातमी & ताज्या घडामोडी"))
    assertEquals("ESPN", parsed[1].source)
  }

  @Test
  fun newsAndHistoryRepository_buildsLocalizedRssUrlsAndMapsBirthsDeaths() {
    val mrUrl =
      NewsAndHistoryRepository.buildGoogleNewsRssUrl(AppLanguage.MARATHI, NewsTopic.TOP_HEADLINES)
    assertTrue(mrUrl.contains("hl=mr"))
    assertTrue(mrUrl.contains("ceid=IN:mr"))

    val response =
      WikimediaOnThisDayResponse(
        births =
          listOf(
            OnThisDayEntryDto(
              text = "Rajinikanth, Indian actor",
              year = 1950,
              pages =
                listOf(
                  OnThisDayPageDto(
                    titles = PageTitlesDto("Rajinikanth"),
                    description = "Indian actor",
                    extract = "Born in Bangalore, India.",
                  )
                ),
            ),
            OnThisDayEntryDto(
              text = "Frank Sinatra, American singer",
              year = 1915,
              pages = listOf(OnThisDayPageDto(titles = PageTitlesDto("Frank Sinatra"))),
            ),
          ),
        deaths =
          listOf(
            OnThisDayEntryDto(
              text = "Ramanand Sagar, Indian film director",
              year = 2005,
              pages = listOf(OnThisDayPageDto(titles = PageTitlesDto("Ramanand Sagar"))),
            )
          ),
      )

    val feed = NewsAndHistoryRepository.mapToFeed(12, 12, response)
    assertEquals(2, feed.births.size)
    assertEquals(1, feed.deaths.size)
    assertEquals("Rajinikanth", feed.births.first().title)
    assertTrue(feed.births.first().isIndiaRelevant)
    assertEquals(OnThisDayType.BIRTH, feed.births.first().type)
    assertEquals(OnThisDayType.DEATH, feed.deaths.first().type)
  }

  @Test
  fun parseGoogleTranslatePayload_extractsJoinedTranslatedSegments() {
    val samplePayload =
      """
      [
        [
          ["#0# रजनीकांत — ", "#0# Rajinikanth — ", null, null, 10],
          ["भारतीय अभिनेते", "Indian actor", null, null, 10]
        ],
        null,
        "en"
      ]
      """.trimIndent()
    val decoded = NewsAndHistoryRepository.parseGoogleTranslatePayload(samplePayload)
    assertEquals("#0# रजनीकांत — भारतीय अभिनेते", decoded)
    assertEquals("", NewsAndHistoryRepository.parseGoogleTranslatePayload(""))
  }

  @Test
  fun appStrings_allLanguagesExposeVoiceStopAndInternetSyncStrings() {
    val mr = com.example.ui.AppStrings.forLanguage(AppLanguage.MARATHI)
    val hi = com.example.ui.AppStrings.forLanguage(AppLanguage.HINDI)
    val en = com.example.ui.AppStrings.forLanguage(AppLanguage.ENGLISH)

    assertEquals("थांबवा", mr.stopVoiceBtn)
    assertEquals("रोकें", hi.stopVoiceBtn)
    assertEquals("Stop", en.stopVoiceBtn)

    assertTrue(mr.internetSyncTitle.isNotBlank())
    assertTrue(hi.internetSyncTitle.isNotBlank())
    assertTrue(en.internetSyncTitle.isNotBlank())
    assertTrue(mr.statusOnlineSynced("10:00 AM").contains("10:00 AM"))
  }

  @Test
  fun dailyNewsRssParser_sortsLatestNewsFirst() {
    val xml =
      """
      <?xml version="1.0" encoding="UTF-8"?>
      <rss version="2.0">
        <channel>
          <item>
            <title>Older Morning Story - BBC</title>
            <link>https://example.com/old</link>
            <pubDate>Sun, 13 Dec 2026 06:00:00 GMT</pubDate>
          </item>
          <item>
            <title>Breaking Latest Update - Lokmat</title>
            <link>https://example.com/latest</link>
            <pubDate>Sun, 13 Dec 2026 14:45:00 GMT</pubDate>
          </item>
        </channel>
      </rss>
      """.trimIndent()
    val parsed = DailyNewsRssParser.parse(xml, maxItems = 10)
    assertEquals(2, parsed.size)
    assertEquals("Breaking Latest Update", parsed[0].title)
    assertEquals("Older Morning Story", parsed[1].title)
    assertTrue(parsed[0].publishedAtMillis > parsed[1].publishedAtMillis)
  }

  @Test
  fun dailyNewsRssParser_undatedItemNeverOutranksTimestampedLatestNews() {
    val xml =
      """
      <?xml version="1.0" encoding="UTF-8"?>
      <rss version="2.0">
        <channel>
          <item>
            <title>Undated Evergreen Feature - Portal</title>
            <link>https://example.com/undated</link>
            <pubDate></pubDate>
          </item>
          <item>
            <title>Actual Breaking News - Lokmat</title>
            <link>https://example.com/breaking</link>
            <pubDate>Sun, 13 Dec 2026 09:15:00 GMT</pubDate>
          </item>
        </channel>
      </rss>
      """.trimIndent()
    val parsed = DailyNewsRssParser.parse(xml, maxItems = 10)
    assertEquals(2, parsed.size)
    assertEquals("Actual Breaking News", parsed[0].title)
    assertEquals("Undated Evergreen Feature", parsed[1].title)
    assertEquals(0L, parsed[1].publishedAtMillis)
  }

  @Test
  fun appStrings_allLanguagesExposeHistoryAndSearchStrings() {
    val langs = listOf(AppLanguage.MARATHI, AppLanguage.HINDI, AppLanguage.ENGLISH)
    for (lang in langs) {
      val s = com.example.ui.AppStrings.forLanguage(lang)
      assertTrue(s.completedHistoryBanner("औषध").contains("औषध"))
      assertTrue(s.historySummaryStats(3, 1).contains("3"))
      assertTrue(s.searchHistoryMatches.isNotBlank())
    }
  }

  @Test
  fun hinduPanchang_dec13_2026_matchesActualDateVaarTithiNakshatraAcrossTimezones() {
    val originalTz = TimeZone.getDefault()
    try {
      for (tzId in listOf("America/Los_Angeles", "UTC", "Asia/Kolkata")) {
        val tz = TimeZone.getTimeZone(tzId)
        TimeZone.setDefault(tz)
        val cal =
          Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 13, 18, 0, 0)
            set(Calendar.MILLISECOND, 0)
          }
        val info = HinduPanchangEngine.forMillis(cal.timeInMillis, AppLanguage.MARATHI)
        val outCal = Calendar.getInstance(tz).apply { timeInMillis = info.dateMillis }
        assertEquals("Year mismatch in $tzId", 2026, outCal.get(Calendar.YEAR))
        assertEquals("Month mismatch in $tzId", Calendar.DECEMBER, outCal.get(Calendar.MONTH))
        assertEquals("Day mismatch in $tzId", 13, outCal.get(Calendar.DAY_OF_MONTH))
        assertEquals("Vaar mismatch in $tzId", "रविवार", info.vaarName)
        assertEquals("मार्गशीर्ष", info.masaName)
        assertEquals("शुक्ल", info.pakshaName)
        assertEquals("चतुर्थी", info.tithiName)
        assertEquals("श्रवण", info.nakshatraName)
      }
    } finally {
      TimeZone.setDefault(originalTz)
    }
  }

  @Test
  fun hinduPanchang_may2026_detectsAdhikaJyeshtha() {
    val may20 =
      Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
        set(2026, Calendar.MAY, 20, 8, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    val info = HinduPanchangEngine.forMillis(may20, AppLanguage.MARATHI)
    assertTrue(info.isAdhikaMasa)
    assertEquals("अधिक ज्येष्ठ", info.masaName)
  }

  @Test
  fun rashiBhavishya_consecutiveDaysWithSameMoonSign_producesFreshDailyInsights() {
    val dec13 =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 13, 8, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    val dec14 =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 14, 8, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis

    for (rashiIdx in 0 until 12) {
      val f1 = RashiBhavishyaEngine.forecastFor(dec13, rashiIdx, AppLanguage.MARATHI)
      val f2 = RashiBhavishyaEngine.forecastFor(dec14, rashiIdx, AppLanguage.MARATHI)
      assertNotEquals(
        "Rashi $rashiIdx headline should update daily",
        f1.headline,
        f2.headline,
      )
    }
  }

  @Test
  fun syncSettings_isMorningSyncNeededForToday_checksFiveAmCutoff() {
    val todayAt6Am =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 13, 6, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    val todayAt535Am =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 13, 5, 35, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    val yesterdayAt6Am = todayAt6Am - 24L * 60L * 60L * 1000L

    assertTrue(
      SyncSettings(internetAutoSyncAllowed = true, lastMorningSyncMillis = 0L)
        .isMorningSyncNeededForToday(todayAt6Am)
    )
    assertTrue(
      SyncSettings(internetAutoSyncAllowed = true, lastMorningSyncMillis = yesterdayAt6Am)
        .isMorningSyncNeededForToday(todayAt6Am)
    )
    assertFalse(
      SyncSettings(internetAutoSyncAllowed = true, lastMorningSyncMillis = todayAt535Am)
        .isMorningSyncNeededForToday(todayAt6Am)
    )
    assertFalse(
      SyncSettings(internetAutoSyncAllowed = false, lastMorningSyncMillis = 0L)
        .isMorningSyncNeededForToday(todayAt6Am)
    )
  }

  @Test
  fun taskRepository_computeInitialDelayToMorningMillis_targetsNextMorningFiveThirty() {
    val beforeFiveThirty =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 13, 4, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    val delayBefore = TaskRepository.computeInitialDelayToMorningMillis(beforeFiveThirty, 5, 30)
    assertEquals(90L * 60_000L, delayBefore)

    val afterFiveThirty =
      Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 13, 8, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    val delayAfter = TaskRepository.computeInitialDelayToMorningMillis(afterFiveThirty, 5, 30)
    assertTrue(delayAfter in (21L * 3_600_000L)..(22L * 3_600_000L))
  }

  @Test
  fun appStrings_allLanguagesExposeRashiDailyUpdatedLabel() {
    for (lang in listOf(AppLanguage.MARATHI, AppLanguage.HINDI, AppLanguage.ENGLISH)) {
      val s = com.example.ui.AppStrings.forLanguage(lang)
      assertTrue(s.rashiDailyUpdatedLabel("13 Dec").contains("13 Dec"))
      assertTrue(s.internetAutoSyncToggleDesc.contains("5:30") || s.internetAutoSyncToggleDesc.contains("५:३०"))
    }
  }

  @Test
  fun dailySuvicharProvider_returnsInspiringThoughtInAllLanguages() {
    val date = 1_765_620_000_000L // arbitrary fixed date
    for (lang in listOf(AppLanguage.MARATHI, AppLanguage.HINDI, AppLanguage.ENGLISH)) {
      val thought = com.example.ui.DailySuvicharProvider.getThoughtForDate(date, lang)
      assertTrue(thought.quote.isNotBlank())
      assertTrue(thought.category.isNotBlank())
    }
  }

  @Test
  fun dailySuvicharProvider_rotatesDeterministicallyAcrossConsecutiveDays() {
    val day1 = 1_765_620_000_000L
    val day2 = day1 + 24L * 60L * 60L * 1000L
    val thought1 = com.example.ui.DailySuvicharProvider.getThoughtForDate(day1, AppLanguage.MARATHI)
    val thought2 = com.example.ui.DailySuvicharProvider.getThoughtForDate(day2, AppLanguage.MARATHI)
    assertNotEquals(thought1.quote, thought2.quote)
  }

  @Test
  fun dailySuvicharProvider_manualOffsetChangesThought() {
    val date = 1_765_620_000_000L
    val thought0 = com.example.ui.DailySuvicharProvider.getThoughtForDate(date, AppLanguage.MARATHI, offset = 0)
    val thought1 = com.example.ui.DailySuvicharProvider.getThoughtForDate(date, AppLanguage.MARATHI, offset = 1)
    assertNotEquals(thought0.quote, thought1.quote)
  }

  @Test
  fun taskUiState_retainsBothPendingAndCompletedTasksAndFiltersCorrectly() {
    val pendingTask =
      TaskEntity(
        id = "p1",
        title = "सकाळी औषध घेणे",
        triggerAtMillis = 1_765_620_000_000L,
        isCompleted = false,
        isSkipped = false,
      )
    val completedTask =
      TaskEntity(
        id = "c1",
        title = "योगा पूर्ण",
        triggerAtMillis = 1_765_610_000_000L,
        isCompleted = true,
        isSkipped = false,
      )
    val skippedTask =
      TaskEntity(
        id = "s1",
        title = "कॉल करणे",
        triggerAtMillis = 1_765_600_000_000L,
        isCompleted = false,
        isSkipped = true,
      )
    val allTasks = listOf(pendingTask, completedTask, skippedTask)

    val allState =
      com.example.ui.TaskUiState(
        tasks = allTasks,
        selectedFilter = com.example.ui.TaskFilter.ALL,
      )
    assertEquals(3, allState.filteredTasks.size)

    val upcomingState = allState.copy(selectedFilter = com.example.ui.TaskFilter.UPCOMING)
    assertEquals(listOf(pendingTask), upcomingState.filteredTasks)

    val completedState = allState.copy(selectedFilter = com.example.ui.TaskFilter.COMPLETED)
    assertEquals(listOf(completedTask, skippedTask), completedState.filteredTasks)
  }

  @Test
  fun appStrings_allLanguagesExposeStoredTaskArchiveAndFilterStrings() {
    for (lang in listOf(AppLanguage.MARATHI, AppLanguage.HINDI, AppLanguage.ENGLISH)) {
      val s = com.example.ui.AppStrings.forLanguage(lang)
      assertTrue(s.historyScreenTitle.isNotBlank())
      assertTrue(s.pendingBadge.isNotBlank())
      assertTrue(s.historyFilterAll(5).contains("5"))
      assertTrue(s.historyFilterPending(2).contains("2"))
      assertTrue(s.historyFilterCompleted(3).contains("3"))
      assertTrue(s.historyAllSummaryStats(2, 1, 1).contains("2"))
      assertTrue(s.deleteBtn.isNotBlank())
    }
  }

  @Test
  fun voiceSelector_mapsLanguageLocalesAndMaleFemaleVoiceHints() {
    assertEquals("mr", com.example.alarm.VoiceSelector.targetLocaleForLanguage(AppLanguage.MARATHI).language)
    assertEquals("hi", com.example.alarm.VoiceSelector.targetLocaleForLanguage(AppLanguage.HINDI).language)
    assertEquals("en", com.example.alarm.VoiceSelector.targetLocaleForLanguage(AppLanguage.ENGLISH).language)

    assertTrue(com.example.alarm.VoiceSelector.isFemaleVoiceHint("mr-in-x-mre-local"))
    assertTrue(com.example.alarm.VoiceSelector.isMaleVoiceHint("mr-in-x-mrd-local"))
    assertTrue(com.example.alarm.VoiceSelector.isFemaleVoiceHint("hi-in-x-hia-local"))
    assertTrue(com.example.alarm.VoiceSelector.isMaleVoiceHint("hi-in-x-hid-local"))
    assertFalse(com.example.alarm.VoiceSelector.isMaleVoiceHint("en-us-female-neural"))

    assertTrue(com.example.alarm.VoiceSelector.isNaturalQualityVoice("mr-in-x-mre-network", 300))
    assertTrue(com.example.alarm.VoiceSelector.isNaturalQualityVoice("en-in-basic", android.speech.tts.Voice.QUALITY_HIGH))
    assertFalse(com.example.alarm.VoiceSelector.isNaturalQualityVoice("en-us-basic-local", android.speech.tts.Voice.QUALITY_NORMAL))

    assertEquals(
      "नमस्कार, आज बुधवार आहे. औषध घेणे.",
      com.example.alarm.NaturalSpeechFormatter.smoothForSpeech("नमस्कार • आज बुधवार आहे\nऔषध घेणे."),
    )
  }

  @Test
  fun swarVelColorStyle_providesMultipleDistinctColorPalettes() {
    val styles = com.example.ui.SwarVelColorStyle.entries
    assertTrue(styles.size >= 5)
    for (style in styles) {
      assertTrue(style.lightPalette.distinct().size >= 4)
      assertTrue(style.darkOrHeroPalette.distinct().size >= 4)
    }
    assertNotEquals(styles.first(), styles.first().next())
  }

  @Test
  fun dailyNewsRssParser_parsesAtomEntryFallbackFeeds() {
    val sampleAtom =
      """
      <?xml version="1.0" encoding="UTF-8"?>
      <feed xmlns="http://www.w3.org/2005/Atom">
        <title>India Updates</title>
        <entry>
          <title>ISRO launches new weather satellite - PIB</title>
          <link href="https://example.com/isro-launch" />
          <updated>2026-12-14T08:30:00Z</updated>
          <summary>Successful morning launch from Sriharikota.</summary>
        </entry>
      </feed>
      """.trimIndent()
    val parsed = DailyNewsRssParser.parse(sampleAtom, maxItems = 10)
    assertEquals(1, parsed.size)
    assertEquals("ISRO launches new weather satellite", parsed[0].title)
    assertEquals("PIB", parsed[0].source)
    assertEquals("https://example.com/isro-launch", parsed[0].link)
    assertTrue(parsed[0].summary.contains("Sriharikota"))
  }

  @Test
  fun newsAndHistoryRepository_buildCandidateNewsUrls_includesFallbacksForAllTopics() {
    for (lang in listOf(AppLanguage.MARATHI, AppLanguage.HINDI, AppLanguage.ENGLISH)) {
      for (topic in NewsTopic.entries) {
        val urls = NewsAndHistoryRepository.buildCandidateNewsUrls(lang, topic)
        assertTrue(urls.size >= 2)
        assertEquals(urls.distinct().size, urls.size)
        assertTrue(urls.all { it.startsWith("https://") })
      }
    }
  }

  @Test
  fun hinduPanchangEngine_monthDaysInfoAndSpecialDays_coversWholeMonthAndAllFestivals() {
    val janDays = HinduPanchangEngine.monthDaysInfo(2026, Calendar.JANUARY, AppLanguage.MARATHI)
    assertEquals(31, janDays.size)
    assertTrue(janDays[13].festivals.any { it.contains("मकर संक्रांत") })
    assertTrue(janDays[25].festivals.any { it.contains("प्रजासत्ताक") })

    val decSpecials =
      HinduPanchangEngine.specialDaysForMonth(
        year = 2026,
        monthZeroBased = Calendar.DECEMBER,
        todayMillis = janDays[0].dateMillis,
        language = AppLanguage.MARATHI,
      )
    assertTrue(decSpecials.isNotEmpty())
    assertTrue(decSpecials.any { it.info.festivals.any { f -> f.contains("नाताळ") } })
    assertTrue(decSpecials.any { it.info.specialType == SpecialTithiType.EKADASHI })
    assertTrue(decSpecials.any { it.info.isPurnima || it.info.isAmavasya })
  }

  @Test
  fun inAppUrlValidator_acceptsPublicHttpsAndBlocksUnsafeUrls() {
    assertEquals(
      "https://news.google.com/rss/articles/test",
      InAppUrlValidator.sanitizeArticleUrl("https://news.google.com/rss/articles/test"),
    )
    assertEquals(
      "https://feeds.bbci.co.uk/marathi/123",
      InAppUrlValidator.sanitizeArticleUrl("http://feeds.bbci.co.uk/marathi/123"),
    )
    assertNull(InAppUrlValidator.sanitizeArticleUrl("javascript:alert(1)"))
    assertNull(InAppUrlValidator.sanitizeArticleUrl("file:///etc/passwd"))
    assertNull(InAppUrlValidator.sanitizeArticleUrl("intent://foo#Intent"))
    assertNull(InAppUrlValidator.sanitizeArticleUrl("https://127.0.0.1/admin"))
    assertNull(InAppUrlValidator.sanitizeArticleUrl("https://localhost:8080/test"))
    assertNull(InAppUrlValidator.sanitizeArticleUrl("https://192.168.1.5/news"))
  }

  @Test
  fun appStrings_allLanguagesExposeUxPolishStrings() {
    for (lang in listOf(AppLanguage.MARATHI, AppLanguage.HINDI, AppLanguage.ENGLISH)) {
      val s = com.example.ui.AppStrings.forLanguage(lang)
      assertTrue(s.undoActionBtn.isNotBlank())
      assertTrue(s.clearFilterBtn.isNotBlank())
      assertTrue(s.calendarAddForDayBtn.isNotBlank())
      assertTrue(s.currentWeekLabel.isNotBlank())
      assertTrue(s.overdueMinutesAgo(15).contains("15"))
      assertTrue(s.overdueHoursAgo(2).contains("2"))
      assertTrue(s.overdueDaysAgo(1).contains("1"))
      assertTrue(s.moneyDueBeforeGivenWarning.isNotBlank())
    }
  }

  @Test
  fun sheetGetResponse_lenientAdapter_handlesNullAndStringSheetCellsWithoutCrash() {
    val moshi =
      Moshi.Builder()
        .add(SheetTaskDto::class.java, com.example.network.LenientSheetTaskDtoAdapter())
        .addLast(KotlinJsonAdapterFactory())
        .build()
    val adapter = moshi.adapter(SheetGetResponse::class.java)
    val messyJson =
      """
      {
        "status": "success",
        "tasks": [
          {
            "id": "t-1",
            "title": "Water plants",
            "notes": null,
            "triggerAtMillis": null,
            "isCompleted": "true",
            "updatedAtMillis": "",
            "category": null,
            "isSkipped": 0,
            "isDailyRepeat": "false"
          }
        ]
      }
      """.trimIndent()

    val parsed = adapter.fromJson(messyJson)
    assertNotNull(parsed)
    assertEquals(1, parsed!!.tasks.size)
    val item = parsed.tasks.first()
    assertEquals("t-1", item.id)
    assertEquals("Water plants", item.title)
    assertEquals("", item.notes)
    assertEquals(0L, item.triggerAtMillis)
    assertEquals(0L, item.updatedAtMillis)
    assertTrue(item.isCompleted)
    assertFalse(item.isSkipped)
  }

  @Test
  fun googleSheetApi_templateAndRequestSupportSyncToken() {
    val req =
      com.example.network.SheetPostRequest(
        action = "upsert",
        task = SheetTaskDto(id = "1", title = "Test", triggerAtMillis = 123L),
        token = "secret-token-123",
      )
    assertEquals("secret-token-123", req.token)
    assertTrue(com.example.network.GoogleSheetApi.APPS_SCRIPT_TEMPLATE.contains("SYNC_TOKEN"))
    assertTrue(com.example.network.GoogleSheetApi.APPS_SCRIPT_TEMPLATE.contains("isAuthorized_"))
  }
}
