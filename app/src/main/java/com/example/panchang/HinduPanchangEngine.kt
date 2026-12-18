package com.example.panchang

import com.example.data.AppLanguage
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

enum class Paksha {
  SHUKLA,
  KRISHNA,
}

enum class SpecialTithiType {
  NONE,
  AMAVASYA,
  PURNIMA,
  EKADASHI,
  SANKASHTI,
  PRADOSH,
  SHIVRATRI,
}

data class HinduPanchangInfo(
  val dateMillis: Long,
  val dayOfWeekIndex: Int, // Calendar.SUNDAY..Calendar.SATURDAY
  val vaarName: String,
  val masaIndex: Int, // 0 = Chaitra .. 11 = Phalguna
  val masaName: String,
  val isAdhikaMasa: Boolean,
  val paksha: Paksha,
  val pakshaName: String,
  val tithiNumber: Int, // 1..15 within paksha (15 Shukla = Purnima, 15 Krishna = Amavasya)
  val tithiIndexZeroBased: Int, // 0..29
  val tithiName: String,
  val specialType: SpecialTithiType,
  val festivals: List<String>,
  val primaryBadge: String?,
  val chandraRashiIndex: Int = 0, // 0 = Mesha .. 11 = Meena
  val chandraRashiName: String = "",
  val nakshatraIndex: Int = 0, // 0 = Ashwini .. 26 = Revati
  val nakshatraName: String = "",
  val suryaRashiIndex: Int = 0, // 0 = Mesha .. 11 = Meena
) {
  val isAmavasya: Boolean
    get() = specialType == SpecialTithiType.AMAVASYA

  val isPurnima: Boolean
    get() = specialType == SpecialTithiType.PURNIMA

  val isSpecialDay: Boolean
    get() = festivals.isNotEmpty() || specialType != SpecialTithiType.NONE
}

data class UpcomingFestivalItem(
  val dateMillis: Long,
  val daysAway: Int,
  val info: HinduPanchangInfo,
)

object HinduPanchangEngine {

  private const val SYNODIC_MONTH_DAYS = 29.530588861
  private const val MEAN_LUNAR_SYNODIC_RATE = 12.19074912

  private val VAAR_MR =
    arrayOf("रविवार", "सोमवार", "मंगळवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार")
  private val VAAR_HI =
    arrayOf("रविवार", "सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार")
  private val VAAR_EN =
    arrayOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

  private val MASA_MR =
    arrayOf(
      "चैत्र",
      "वैशाख",
      "ज्येष्ठ",
      "आषाढ",
      "श्रावण",
      "भाद्रपद",
      "आश्विन",
      "कार्तिक",
      "मार्गशीर्ष",
      "पौष",
      "माघ",
      "फाल्गुन",
    )
  private val MASA_HI =
    arrayOf(
      "चैत्र",
      "वैशाख",
      "ज्येष्ठ",
      "आषाढ़",
      "श्रावण",
      "भाद्रपद",
      "आश्विन",
      "कार्तिक",
      "मार्गशीर्ष",
      "पौष",
      "माघ",
      "फाल्गुन",
    )
  private val MASA_EN =
    arrayOf(
      "Chaitra",
      "Vaishakha",
      "Jyeshtha",
      "Ashadha",
      "Shravana",
      "Bhadrapada",
      "Ashwin",
      "Kartika",
      "Margashirsha",
      "Pausha",
      "Magha",
      "Phalguna",
    )

  private val TITHI_MR =
    arrayOf(
      "प्रतिपदा",
      "द्वितीया",
      "तृतीया",
      "चतुर्थी",
      "पंचमी",
      "षष्ठी",
      "सप्तमी",
      "अष्टमी",
      "नवमी",
      "दशमी",
      "एकादशी",
      "द्वादशी",
      "त्रयोदशी",
      "चतुर्दशी",
    )
  private val TITHI_HI =
    arrayOf(
      "प्रतिपदा",
      "द्वितीया",
      "तृतीया",
      "चतुर्थी",
      "पंचमी",
      "षष्ठी",
      "सप्तमी",
      "अष्टमी",
      "नवमी",
      "दशमी",
      "एकादशी",
      "द्वादशी",
      "त्रयोदशी",
      "चतुर्दशी",
    )
  private val TITHI_EN =
    arrayOf(
      "Pratipada",
      "Dwitiya",
      "Tritiya",
      "Chaturthi",
      "Panchami",
      "Shashthi",
      "Saptami",
      "Ashtami",
      "Navami",
      "Dashami",
      "Ekadashi",
      "Dwadashi",
      "Trayodashi",
      "Chaturdashi",
    )

  fun forMillis(dateMillis: Long, language: AppLanguage): HinduPanchangInfo {
    val cal =
      Calendar.getInstance().apply {
        timeInMillis = dateMillis
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH) + 1 // 1..12
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

    // Morning Panchang reference at ~07:30 IST = 02:00 UTC (2.0 / 24.0 day fraction from 00:00 UTC)
    val jdSunrise = gregorianToJulianDay(year, month, day, 2.0 / 24.0)
    val sunLon = sunTrueLongitude(jdSunrise)
    val moonLon = moonTrueLongitude(jdSunrise)
    val elongation = normalizeDegrees(moonLon - sunLon)

    val tithiIdx = floor(elongation / 12.0).toInt().coerceIn(0, 29)
    val paksha = if (tithiIdx < 15) Paksha.SHUKLA else Paksha.KRISHNA
    val tithiNum = (tithiIdx % 15) + 1

    // Amanta lunar month determined from Sun's sidereal sign at exact preceding and next New Moons
    val prevNewMoonJd = findNearestNewMoonBefore(jdSunrise)
    val nextNewMoonJd = findNearestNewMoonNear(prevNewMoonJd + SYNODIC_MONTH_DAYS)
    val sunPrevSign =
      floor(normalizeDegrees(sunTrueLongitude(prevNewMoonJd) - lahiriAyanamsa(prevNewMoonJd)) / 30.0)
        .toInt()
    val sunNextSign =
      floor(normalizeDegrees(sunTrueLongitude(nextNewMoonJd) - lahiriAyanamsa(nextNewMoonJd)) / 30.0)
        .toInt()
    val isAdhika = sunPrevSign == sunNextSign
    // Sun entering Mesha (0..30 deg) marks Chaitra (index 0) after previous New Moon (in Meena, sign 11 -> +1 mod 12 = 0)
    val masaIdx = (sunPrevSign + 1) % 12

    val ayanamsa = lahiriAyanamsa(jdSunrise)
    val moonSidereal = normalizeDegrees(moonLon - ayanamsa)
    val sunSidereal = normalizeDegrees(sunLon - ayanamsa)
    val chandraRashiIdx = floor(moonSidereal / 30.0).toInt().coerceIn(0, 11)
    val nakshatraIdx = floor(moonSidereal / (360.0 / 27.0)).toInt().coerceIn(0, 26)
    val suryaRashiIdx = floor(sunSidereal / 30.0).toInt().coerceIn(0, 11)

    val vaarName =
      when (language) {
        AppLanguage.MARATHI -> VAAR_MR[dayOfWeek - 1]
        AppLanguage.HINDI -> VAAR_HI[dayOfWeek - 1]
        AppLanguage.ENGLISH -> VAAR_EN[dayOfWeek - 1]
      }

    val baseMasaName =
      when (language) {
        AppLanguage.MARATHI -> MASA_MR[masaIdx]
        AppLanguage.HINDI -> MASA_HI[masaIdx]
        AppLanguage.ENGLISH -> MASA_EN[masaIdx]
      }
    val masaName =
      if (isAdhika) {
        when (language) {
          AppLanguage.MARATHI -> "अधिक $baseMasaName"
          AppLanguage.HINDI -> "अधिक $baseMasaName"
          AppLanguage.ENGLISH -> "Adhika $baseMasaName"
        }
      } else {
        baseMasaName
      }

    val pakshaName =
      when (language) {
        AppLanguage.MARATHI -> if (paksha == Paksha.SHUKLA) "शुक्ल" else "कृष्ण"
        AppLanguage.HINDI -> if (paksha == Paksha.SHUKLA) "शुक्ल" else "कृष्ण"
        AppLanguage.ENGLISH -> if (paksha == Paksha.SHUKLA) "Shukla" else "Krishna"
      }

    val tithiName =
      when {
        tithiIdx == 14 ->
          when (language) {
            AppLanguage.MARATHI -> "पौर्णिमा"
            AppLanguage.HINDI -> "पूर्णिमा"
            AppLanguage.ENGLISH -> "Purnima"
          }
        tithiIdx == 29 ->
          when (language) {
            AppLanguage.MARATHI -> "अमावस्या"
            AppLanguage.HINDI -> "अमावस्या"
            AppLanguage.ENGLISH -> "Amavasya"
          }
        else -> {
          val idx = (tithiNum - 1).coerceIn(0, 13)
          when (language) {
            AppLanguage.MARATHI -> TITHI_MR[idx]
            AppLanguage.HINDI -> TITHI_HI[idx]
            AppLanguage.ENGLISH -> TITHI_EN[idx]
          }
        }
      }

    val specialType =
      when {
        tithiIdx == 29 -> SpecialTithiType.AMAVASYA
        tithiIdx == 14 -> SpecialTithiType.PURNIMA
        tithiNum == 11 -> SpecialTithiType.EKADASHI
        tithiIdx == 18 -> SpecialTithiType.SANKASHTI
        masaIdx == 10 && tithiIdx == 28 -> SpecialTithiType.SHIVRATRI
        tithiNum == 13 -> SpecialTithiType.PRADOSH
        else -> SpecialTithiType.NONE
      }

    val festivals =
      resolveFestivals(
        month = month,
        day = day,
        dayOfWeek = dayOfWeek,
        masaIdx = masaIdx,
        tithiIdx = tithiIdx,
        isAdhika = isAdhika,
        language = language,
      )

    val primaryBadge =
      festivals.firstOrNull()
        ?: when (specialType) {
          SpecialTithiType.AMAVASYA -> tithiName
          SpecialTithiType.PURNIMA -> tithiName
          SpecialTithiType.EKADASHI ->
            when (language) {
              AppLanguage.MARATHI -> "एकादशी"
              AppLanguage.HINDI -> "एकादशी"
              AppLanguage.ENGLISH -> "Ekadashi"
            }
          SpecialTithiType.SANKASHTI ->
            when (language) {
              AppLanguage.MARATHI ->
                if (dayOfWeek == Calendar.TUESDAY) "अंगारकी संकष्टी" else "संकष्टी चतुर्थी"
              AppLanguage.HINDI ->
                if (dayOfWeek == Calendar.TUESDAY) "अंगारकी संकष्टी" else "संकष्टी चतुर्थी"
              AppLanguage.ENGLISH ->
                if (dayOfWeek == Calendar.TUESDAY) "Angaraki Sankashti" else "Sankashti Chaturthi"
            }
          SpecialTithiType.SHIVRATRI ->
            when (language) {
              AppLanguage.MARATHI -> "महाशिवरात्री"
              AppLanguage.HINDI -> "महाशिवरात्रि"
              AppLanguage.ENGLISH -> "Maha Shivaratri"
            }
          SpecialTithiType.PRADOSH ->
            when (language) {
              AppLanguage.MARATHI -> "प्रदोष व्रत"
              AppLanguage.HINDI -> "प्रदोष व्रत"
              AppLanguage.ENGLISH -> "Pradosh Vrat"
            }
          SpecialTithiType.NONE -> null
        }

    return HinduPanchangInfo(
      dateMillis = cal.timeInMillis,
      dayOfWeekIndex = dayOfWeek,
      vaarName = vaarName,
      masaIndex = masaIdx,
      masaName = masaName,
      isAdhikaMasa = isAdhika,
      paksha = paksha,
      pakshaName = pakshaName,
      tithiNumber = tithiNum,
      tithiIndexZeroBased = tithiIdx,
      tithiName = tithiName,
      specialType = specialType,
      festivals = festivals,
      primaryBadge = primaryBadge,
      chandraRashiIndex = chandraRashiIdx,
      chandraRashiName = rashiName(chandraRashiIdx, language),
      nakshatraIndex = nakshatraIdx,
      nakshatraName = nakshatraName(nakshatraIdx, language),
      suryaRashiIndex = suryaRashiIdx,
    )
  }

  fun rashiName(rashiIndex: Int, language: AppLanguage): String {
    val idx = ((rashiIndex % 12) + 12) % 12
    return when (language) {
      AppLanguage.MARATHI -> RASHI_MR[idx]
      AppLanguage.HINDI -> RASHI_HI[idx]
      AppLanguage.ENGLISH -> RASHI_EN[idx]
    }
  }

  fun nakshatraName(nakshatraIndex: Int, language: AppLanguage): String {
    val idx = ((nakshatraIndex % 27) + 27) % 27
    return when (language) {
      AppLanguage.MARATHI -> NAKSHATRA_MR[idx]
      AppLanguage.HINDI -> NAKSHATRA_HI[idx]
      AppLanguage.ENGLISH -> NAKSHATRA_EN[idx]
    }
  }

  private val RASHI_MR =
    arrayOf("मेष", "वृषभ", "मिथुन", "कर्क", "सिंह", "कन्या", "तुला", "वृश्चिक", "धनु", "मकर", "कुंभ", "मीन")
  private val RASHI_HI =
    arrayOf("मेष", "वृषभ", "मिथुन", "कर्क", "सिंह", "कन्या", "तुला", "वृश्चिक", "धनु", "मकर", "कुंभ", "मीन")
  private val RASHI_EN =
    arrayOf(
      "Mesha (Aries)",
      "Vrishabha (Taurus)",
      "Mithuna (Gemini)",
      "Karka (Cancer)",
      "Simha (Leo)",
      "Kanya (Virgo)",
      "Tula (Libra)",
      "Vrishchika (Scorpio)",
      "Dhanu (Sagittarius)",
      "Makara (Capricorn)",
      "Kumbha (Aquarius)",
      "Meena (Pisces)",
    )

  private val NAKSHATRA_MR =
    arrayOf(
      "अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशीर्ष", "आर्द्रा",
      "पुनर्वसु", "पुष्य", "आश्लेषा", "मघा", "पूर्वा फाल्गुनी", "उत्तरा फाल्गुनी",
      "हस्त", "चित्रा", "स्वाती", "विशाखा", "अनुराधा", "ज्येष्ठा",
      "मूळ", "पूर्वाषाढा", "उत्तराषाढा", "श्रवण", "धनिष्ठा", "शततारका",
      "पूर्वा भाद्रपदा", "उत्तरा भाद्रपदा", "रेवती",
    )
  private val NAKSHATRA_HI =
    arrayOf(
      "अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशिरा", "आर्द्रा",
      "पुनर्वसु", "पुष्य", "आश्लेषा", "मघा", "पूर्वा फाल्गुनी", "उत्तरा फाल्गुनी",
      "हस्त", "चित्रा", "स्वाति", "विशाखा", "अनुराधा", "ज्येष्ठा",
      "मूल", "पूर्वाषाढ़ा", "उत्तराषाढ़ा", "श्रवण", "धनिष्ठा", "शतभिषा",
      "पूर्वा भाद्रपद", "उत्तरा भाद्रपद", "रेवती",
    )
  private val NAKSHATRA_EN =
    arrayOf(
      "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashirsha", "Ardra",
      "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni",
      "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha",
      "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha",
      "Purva Bhadrapada", "Uttara Bhadrapada", "Revati",
    )

  fun upcomingSpecialDays(
    startMillis: Long,
    horizonDays: Int = 45,
    language: AppLanguage,
  ): List<UpcomingFestivalItem> {
    val result = mutableListOf<UpcomingFestivalItem>()
    val cal =
      Calendar.getInstance().apply {
        timeInMillis = startMillis
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    var lastAddedSignature: String? = null

    for (offset in 0..horizonDays) {
      val info = forMillis(cal.timeInMillis, language)
      val include =
        info.festivals.isNotEmpty() ||
          info.specialType == SpecialTithiType.AMAVASYA ||
          info.specialType == SpecialTithiType.PURNIMA ||
          info.specialType == SpecialTithiType.EKADASHI ||
          info.specialType == SpecialTithiType.SANKASHTI ||
          info.specialType == SpecialTithiType.SHIVRATRI

      if (include) {
        val signature = "${info.masaIndex}_${info.tithiIndexZeroBased}_${info.festivals.firstOrNull()}"
        if (signature != lastAddedSignature) {
          result.add(
            UpcomingFestivalItem(
              dateMillis = info.dateMillis,
              daysAway = offset,
              info = info,
            )
          )
          lastAddedSignature = signature
        }
      }
      cal.add(Calendar.DAY_OF_MONTH, 1)
    }
    return result
  }

  fun monthDaysInfo(
    year: Int,
    monthZeroBased: Int,
    language: AppLanguage,
  ): List<HinduPanchangInfo> {
    val cal =
      Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthZeroBased)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    return List(daysInMonth) { idx ->
      if (idx > 0) cal.add(Calendar.DAY_OF_MONTH, 1)
      forMillis(cal.timeInMillis, language)
    }
  }

  fun specialDaysForMonth(
    year: Int,
    monthZeroBased: Int,
    todayMillis: Long,
    language: AppLanguage,
  ): List<UpcomingFestivalItem> {
    val todayCal =
      Calendar.getInstance().apply {
        timeInMillis = todayMillis
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val todayNoon = todayCal.timeInMillis
    val dayMs = 24L * 60L * 60L * 1000L
    val days = monthDaysInfo(year, monthZeroBased, language)
    val result = mutableListOf<UpcomingFestivalItem>()
    var lastAddedSignature: String? = null

    for (info in days) {
      val include =
        info.festivals.isNotEmpty() ||
          info.specialType == SpecialTithiType.AMAVASYA ||
          info.specialType == SpecialTithiType.PURNIMA ||
          info.specialType == SpecialTithiType.EKADASHI ||
          info.specialType == SpecialTithiType.SANKASHTI ||
          info.specialType == SpecialTithiType.SHIVRATRI ||
          info.specialType == SpecialTithiType.PRADOSH

      if (include) {
        val signature = "${info.masaIndex}_${info.tithiIndexZeroBased}_${info.festivals.firstOrNull()}"
        if (signature != lastAddedSignature || info.festivals.isNotEmpty()) {
          val diffDays = kotlin.math.round((info.dateMillis - todayNoon).toDouble() / dayMs).toInt()
          result.add(
            UpcomingFestivalItem(
              dateMillis = info.dateMillis,
              daysAway = diffDays,
              info = info,
            )
          )
          lastAddedSignature = signature
        }
      }
    }
    return result
  }

  fun formatMorningVoiceAnnouncement(
    info: HinduPanchangInfo,
    userName: String,
    language: AppLanguage,
  ): String {
    val greetingName = userName.trim()
    val specialLine =
      when {
        info.festivals.isNotEmpty() -> {
          val joined = info.festivals.joinToString(", ")
          when (language) {
            AppLanguage.MARATHI -> "आज $joined आहे. आपल्याला हार्दिक शुभेच्छा!"
            AppLanguage.HINDI -> "आज $joined है। आपको हार्दिक शुभकामनाएँ!"
            AppLanguage.ENGLISH -> "Today is $joined. Wishing you a blessed day!"
          }
        }
        info.isAmavasya ->
          when (language) {
            AppLanguage.MARATHI -> "आज अमावस्या तिथी आहे."
            AppLanguage.HINDI -> "आज अमावस्या तिथि है।"
            AppLanguage.ENGLISH -> "Today is Amavasya Tithi."
          }
        info.isPurnima ->
          when (language) {
            AppLanguage.MARATHI -> "आज पौर्णिमा तिथी आहे."
            AppLanguage.HINDI -> "आज पूर्णिमा तिथि है।"
            AppLanguage.ENGLISH -> "Today is Purnima Tithi."
          }
        info.specialType == SpecialTithiType.EKADASHI ->
          when (language) {
            AppLanguage.MARATHI -> "आज एकादशी व्रत आहे."
            AppLanguage.HINDI -> "आज एकादशी व्रत है।"
            AppLanguage.ENGLISH -> "Today is Ekadashi."
          }
        info.specialType == SpecialTithiType.SANKASHTI ->
          when (language) {
            AppLanguage.MARATHI -> "आज ${info.primaryBadge ?: "संकष्टी चतुर्थी"} आहे."
            AppLanguage.HINDI -> "आज ${info.primaryBadge ?: "संकष्टी चतुर्थी"} है।"
            AppLanguage.ENGLISH -> "Today is ${info.primaryBadge ?: "Sankashti Chaturthi"}."
          }
        else -> ""
      }

    return when (language) {
      AppLanguage.MARATHI -> {
        val hello = if (greetingName.isNotBlank()) "शुभ प्रभात $greetingName," else "शुभ प्रभात,"
        val base = "$hello आज ${info.vaarName}, हिंदू पंचांगाप्रमाणे ${info.masaName} ${info.pakshaName} ${info.tithiName} आहे."
        if (specialLine.isNotEmpty()) "$base $specialLine" else base
      }
      AppLanguage.HINDI -> {
        val hello = if (greetingName.isNotBlank()) "सुप्रभात $greetingName," else "सुप्रभात,"
        val base = "$hello आज ${info.vaarName}, हिंदू पंचांग के अनुसार ${info.masaName} ${info.pakshaName} ${info.tithiName} है।"
        if (specialLine.isNotEmpty()) "$base $specialLine" else base
      }
      AppLanguage.ENGLISH -> {
        val hello = if (greetingName.isNotBlank()) "Good morning $greetingName," else "Good morning,"
        val base = "$hello today is ${info.vaarName}, ${info.masaName} ${info.pakshaName} ${info.tithiName}."
        if (specialLine.isNotEmpty()) "$base $specialLine" else base
      }
    }
  }

  fun formatBirthdayWishVoice(
    userName: String,
    ageTurning: Int?,
    language: AppLanguage,
  ): String {
    val cleanName = userName.trim()
    return when (language) {
      AppLanguage.MARATHI -> {
        val who = if (cleanName.isNotBlank()) "$cleanName जी," else "मित्र,"
        val agePart = if (ageTurning != null) "आपल्या ${ageTurning} व्या " else ""
        "वाढदिवसाच्या हार्दिक शुभेच्छा $who आजच्या ${agePart}वाढदिवसानिमित्त आपणास उत्तम आरोग्य, दीर्घायुष्य आणि भरभराटीच्या यशाची शुभेच्छा!"
      }
      AppLanguage.HINDI -> {
        val who = if (cleanName.isNotBlank()) "$cleanName जी," else "दोस्त,"
        val agePart = if (ageTurning != null) "आपके ${ageTurning}वें " else ""
        "जन्मदिन की हार्दिक शुभकामनाएँ $who आज के ${agePart}जन्मदिन पर आपको उत्तम स्वास्थ्य, दीर्घायु और अपार सफलता की मंगलकामनाएँ!"
      }
      AppLanguage.ENGLISH -> {
        val who = if (cleanName.isNotBlank()) "$cleanName," else "Friend,"
        val agePart = if (ageTurning != null) " on your ${ageTurning}th birthday" else ""
        "Happy Birthday $who Wishing you radiant health, joy, and wonderful success$agePart!"
      }
    }
  }

  private fun resolveFestivals(
    month: Int,
    day: Int,
    dayOfWeek: Int,
    masaIdx: Int,
    tithiIdx: Int,
    isAdhika: Boolean,
    language: AppLanguage,
  ): List<String> {
    val list = mutableListOf<String>()

    // Solar fixed-date festivals and cultural/national observances
    when {
      month == 1 && day == 1 ->
        list += localized(language, "नववर्ष दिन", "नववर्ष दिवस", "New Year's Day")
      month == 1 && day == 14 ->
        list += localized(language, "मकर संक्रांत", "मकर संक्रांति", "Makar Sankranti")
      month == 1 && day == 26 ->
        list += localized(language, "प्रजासत्ताक दिन", "गणतंत्र दिवस", "Republic Day")
      month == 2 && day == 19 ->
        list += localized(language, "छत्रपती शिवाजी महाराज जयंती", "छत्रपति शिवाजी महाराज जयंती", "Shivaji Maharaj Jayanti")
      month == 4 && day == 14 ->
        list += localized(language, "डॉ. बाबासाहेब आंबेडकर जयंती", "डॉ. आंबेडकर जयंती", "Ambedkar Jayanti")
      month == 5 && day == 1 ->
        list += localized(language, "महाराष्ट्र दिन", "महाराष्ट्र दिवस / मजदूर दिवस", "Maharashtra Day")
      month == 8 && day == 15 ->
        list += localized(language, "स्वातंत्र्य दिन", "स्वतंत्रता दिवस", "Independence Day")
      month == 10 && day == 2 ->
        list += localized(language, "महात्मा गांधी जयंती", "गांधी जयंती", "Gandhi Jayanti")
      month == 12 && day == 25 ->
        list += localized(language, "नाताळ (ख्रिसमस)", "क्रिसमस", "Christmas")
    }

    if (isAdhika) {
      if (tithiIdx == 29) {
        list += localized(language, "अधिक मास अमावस्या", "अधिक मास अमावस्या", "Adhika Masa Amavasya")
      } else if (tithiIdx == 14) {
        list += localized(language, "अधिक मास पौर्णिमा", "अधिक मास पूर्णिमा", "Adhika Masa Purnima")
      }
      return list.distinct()
    }

    // Special weekday Amavasya combinations
    if (tithiIdx == 29) {
      if (dayOfWeek == Calendar.MONDAY) {
        list += localized(language, "सोमवती अमावस्या", "सोमवती अमावस्या", "Somvati Amavasya")
      } else if (dayOfWeek == Calendar.SATURDAY) {
        list += localized(language, "शनि अमावस्या", "शनि अमावस्या", "Shani Amavasya")
      }
    }

    // Major lunar festivals mapped by Amanta (masaIdx, tithiIdx)
    when (masaIdx) {
      0 -> { // Chaitra
        when (tithiIdx) {
          0 -> list += localized(language, "गुढी पाडवा", "गुड़ी पड़वा / चैत्र नवरात्रि", "Gudi Padwa")
          8 -> list += localized(language, "श्री राम नवमी", "श्री राम नवमी", "Ram Navami")
          12 -> list += localized(language, "महावीर जयंती", "महावीर जयंती", "Mahavir Jayanti")
          14 -> list += localized(language, "हनुमान जयंती", "हनुमान जयंती", "Hanuman Jayanti")
        }
      }
      1 -> { // Vaishakha
        when (tithiIdx) {
          2 -> list += localized(language, "अक्षय्य तृतीया", "अक्षय तृतीया", "Akshaya Tritiya")
          14 -> list += localized(language, "बुद्ध पौर्णिमा", "बुद्ध पूर्णिमा", "Buddha Purnima")
        }
      }
      2 -> { // Jyeshtha
        if (tithiIdx == 14) {
          list += localized(language, "वटपौर्णिमा", "वट पूर्णिमा", "Vat Purnima")
        }
      }
      3 -> { // Ashadha
        when (tithiIdx) {
          10 -> list += localized(language, "आषाढी एकादशी", "देवशयनी एकादशी", "Ashadhi Ekadashi")
          14 -> list += localized(language, "गुरुपौर्णिमा", "गुरु पूर्णिमा", "Guru Purnima")
          29 -> list += localized(language, "दीप अमावस्या", "हरियाली अमावस्या", "Deep Amavasya")
        }
      }
      4 -> { // Shravana
        when (tithiIdx) {
          4 -> list += localized(language, "नागपंचमी", "नाग पंचमी", "Nag Panchami")
          14 -> list += localized(language, "रक्षाबंधन / नारळी पौर्णिमा", "रक्षाबंधन / श्रावण पूर्णिमा", "Raksha Bandhan")
          22 -> list += localized(language, "श्रीकृष्ण जन्माष्टमी", "श्रीकृष्ण जन्माष्टमी", "Janmashtami")
          29 -> list += localized(language, "बैल पोळा / पिठोरी अमावस्या", "पिठोरी अमावस्या", "Pola / Pithori Amavasya")
        }
      }
      5 -> { // Bhadrapada
        when (tithiIdx) {
          2 -> list += localized(language, "हरतालिका", "हरतालिका तीज", "Hartalika")
          3 -> list += localized(language, "श्री गणेश चतुर्थी", "श्री गणेश चतुर्थी", "Ganesh Chaturthi")
          4 -> list += localized(language, "ऋषी पंचमी", "ऋषि पंचमी", "Rishi Panchami")
          13 -> list += localized(language, "अनंत चतुर्दशी", "अनंत चतुर्दशी", "Anant Chaturdashi")
          29 -> list += localized(language, "सर्वपित्री अमावस्या", "सर्वपित्री अमावस्या", "Sarvapitri Amavasya")
        }
      }
      6 -> { // Ashwin
        when (tithiIdx) {
          0 -> list += localized(language, "घटस्थापना (नवरात्र)", "शारदीय नवरात्रि प्रारंभ", "Ghatasthapana / Navratri")
          4 -> list += localized(language, "ललिता पंचमी", "ललिता पंचमी", "Lalita Panchami")
          7 -> list += localized(language, "दुर्गाष्टमी", "दुर्गा अष्टमी", "Durga Ashtami")
          9 -> list += localized(language, "दसरा / विजयादशमी", "दशहरा / विजयादशमी", "Dussehra / Vijayadashami")
          14 -> list += localized(language, "कोजागिरी पौर्णिमा", "शरद पूर्णिमा", "Kojagiri Purnima")
          26 -> list += localized(language, "वसुबारस", "गोवत्स द्वादशी", "Vasubaras")
          27 -> list += localized(language, "धनत्रयोदशी", "धनतेरस", "Dhanteras")
          28 -> list += localized(language, "नरक चतुर्दशी", "नरक चतुर्दशी", "Naraka Chaturdashi")
          29 -> list += localized(language, "लक्ष्मीपूजन (दिवाळी अमावस्या)", "दीपावली लक्ष्मी पूजन", "Diwali Lakshmi Pujan")
        }
      }
      7 -> { // Kartika
        when (tithiIdx) {
          0 -> list += localized(language, "दिवाळी पाडवा", "गोवर्धन पूजा", "Diwali Padwa")
          1 -> list += localized(language, "भाऊबीज", "भाई दूज", "Bhai Dooj")
          10 -> list += localized(language, "कार्तिकी एकादशी", "प्रबोधिनी एकादशी", "Kartiki Ekadashi")
          11 -> list += localized(language, "तुळशी विवाह", "तुलसी विवाह", "Tulsi Vivah")
          14 -> list += localized(language, "त्रिपुरारी पौर्णिमा", "कार्तिक पूर्णिमा", "Tripurari Purnima")
        }
      }
      8 -> { // Margashirsha
        when (tithiIdx) {
          5 -> list += localized(language, "चंपाषष्ठी", "विवाह पंचमी / चंपा षष्ठी", "Champa Shashthi")
          10 -> list += localized(language, "गीता जयंती / मोक्षदा एकादशी", "गीता जयंती / मोक्षदा एकादशी", "Gita Jayanti")
          14 -> list += localized(language, "श्री दत्त जयंती", "दत्तात्रेय जयंती", "Datta Jayanti")
        }
      }
      9 -> { // Pausha
        if (tithiIdx == 14) {
          list += localized(language, "शाकंभरी पौर्णिमा", "पौष पूर्णिमा", "Shakambhari Purnima")
        } else if (tithiIdx == 29) {
          list += localized(language, "मौनी अमावस्या", "मौनी अमावस्या", "Mauni Amavasya")
        }
      }
      10 -> { // Magha
        when (tithiIdx) {
          3 -> list += localized(language, "माघी गणेश जयंती", "तिलकुंद चतुर्थी", "Ganesh Jayanti")
          4 -> list += localized(language, "वसंत पंचमी", "वसंत पंचमी", "Vasant Panchami")
          6 -> list += localized(language, "रथसप्तमी", "रथ सप्तमी", "Ratha Saptami")
          7 -> list += localized(language, "भीष्माष्टमी", "भीष्माष्टमी", "Bhishma Ashtami")
          28 -> list += localized(language, "महाशिवरात्री", "महाशिवरात्रि", "Maha Shivaratri")
        }
      }
      11 -> { // Phalguna
        when (tithiIdx) {
          14 -> list += localized(language, "होळी पौर्णिमा", "होलिका दहन", "Holi Purnima")
          15 -> list += localized(language, "धुलीवंदन", "धुलेंडी / होली", "Dhulivandan")
          19 -> list += localized(language, "रंगपंचमी", "रंग पंचमी", "Rang Panchami")
        }
      }
    }

    return list.distinct()
  }

  private fun localized(lang: AppLanguage, mr: String, hi: String, en: String): String =
    when (lang) {
      AppLanguage.MARATHI -> mr
      AppLanguage.HINDI -> hi
      AppLanguage.ENGLISH -> en
    }

  private fun gregorianToJulianDay(year: Int, month: Int, day: Int, dayFraction: Double): Double {
    var y = year
    var m = month
    if (m <= 2) {
      y -= 1
      m += 12
    }
    val a = floor(y / 100.0)
    val b = 2 - a + floor(a / 4.0)
    return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + dayFraction + b - 1524.5
  }

  private fun sunTrueLongitude(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val l0 = normalizeDegrees(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
    val m = normalizeDegrees(357.52911 + 35999.05029 * t - 0.0001537 * t * t)
    val mRad = toRadians(m)
    val c =
      (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(mRad) +
        (0.019993 - 0.000101 * t) * sin(2 * mRad) +
        0.000289 * sin(3 * mRad)
    return normalizeDegrees(l0 + c)
  }

  private fun moonTrueLongitude(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val lPrime = normalizeDegrees(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t)
    val d = normalizeDegrees(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t)
    val m = normalizeDegrees(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t)
    val mPrime = normalizeDegrees(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t)
    val f = normalizeDegrees(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t)

    val lonCorrection =
      6.288774 * sin(toRadians(mPrime)) +
        1.274027 * sin(toRadians(2 * d - mPrime)) +
        0.658314 * sin(toRadians(2 * d)) +
        0.213618 * sin(toRadians(2 * mPrime)) -
        0.185116 * sin(toRadians(m)) -
        0.114332 * sin(toRadians(2 * f)) +
        0.058793 * sin(toRadians(2 * d - 2 * mPrime)) +
        0.057066 * sin(toRadians(2 * d - m - mPrime)) +
        0.053322 * sin(toRadians(2 * d + mPrime)) +
        0.045758 * sin(toRadians(2 * d - m)) -
        0.040923 * sin(toRadians(m - mPrime)) -
        0.034720 * sin(toRadians(d)) -
        0.030383 * sin(toRadians(m + mPrime))

    return normalizeDegrees(lPrime + lonCorrection)
  }

  private fun lahiriAyanamsa(jd: Double): Double {
    val yearsSinceJ2000 = (jd - 2451545.0) / 365.25
    return 23.85709 + 0.01396 * yearsSinceJ2000
  }

  private fun findNearestNewMoonBefore(jd: Double): Double {
    val elongation = normalizeDegrees(moonTrueLongitude(jd) - sunTrueLongitude(jd))
    var candidate = findNearestNewMoonNear(jd - elongation / MEAN_LUNAR_SYNODIC_RATE)
    if (candidate > jd + 0.02) {
      candidate = findNearestNewMoonNear(candidate - SYNODIC_MONTH_DAYS)
    }
    return candidate
  }

  private fun findNearestNewMoonNear(initialJd: Double): Double {
    var jd = initialJd
    repeat(4) {
      val diff = normalizeSigned180(moonTrueLongitude(jd) - sunTrueLongitude(jd))
      jd -= diff / MEAN_LUNAR_SYNODIC_RATE
    }
    return jd
  }

  private fun normalizeSigned180(deg: Double): Double {
    val mod = normalizeDegrees(deg)
    return if (mod > 180.0) mod - 360.0 else mod
  }

  private fun normalizeDegrees(deg: Double): Double {
    val mod = deg % 360.0
    return if (mod < 0.0) mod + 360.0 else mod
  }

  private fun toRadians(deg: Double): Double = deg * PI / 180.0
}
