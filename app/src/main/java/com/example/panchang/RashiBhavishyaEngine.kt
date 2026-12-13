package com.example.panchang

import com.example.data.AppLanguage
import java.util.Calendar

enum class ChandrabalaLevel {
  UTTAM,    // Houses 1, 3, 6, 7, 10, 11
  MADHYAM,  // Houses 2, 5, 9
  SAVADHAN, // Houses 4, 8 (Chandrashtama), 12
}

data class RashiMeta(
  val index: Int,
  val symbol: String,
  val name: String,
  val shortName: String,
  val lettersHint: String,
)

data class DailyRashiBhavishya(
  val rashi: RashiMeta,
  val panchangInfo: HinduPanchangInfo,
  val transitHouse: Int, // 1..12 from user's Rashi
  val chandrabala: ChandrabalaLevel,
  val chandrabalaLabel: String,
  val ratingOutOf5: Int,
  val headline: String,
  val careerInsight: String,
  val healthInsight: String,
  val luckyNumber: Int,
  val luckyColor: String,
  val remedy: String,
)

object RashiBhavishyaEngine {

  private val SYMBOLS = arrayOf("♈", "♉", "♊", "♋", "♌", "♍", "♎", "♏", "♐", "♑", "♒", "♓")

  private val SHORT_EN =
    arrayOf(
      "Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo",
      "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces",
    )

  private val LETTERS_MR_HI =
    arrayOf(
      "अ, ल, इ", "ब, व, उ", "क, छ, घ", "ड, ह",
      "म, ट", "प, ठ, ण", "र, त", "न, य",
      "भ, ध, फ, ढ", "ख, ज", "ग, श, स", "द, च, झ, थ",
    )

  private val LETTERS_EN =
    arrayOf(
      "A, L, E", "B, V, U", "K, Chh, Gh", "D, H",
      "M, T", "P, Th, N", "R, T", "N, Y",
      "Bh, Dh, Ph", "Kh, J", "G, Sh, S", "D, Ch, Z",
    )

  fun getAllRashis(language: AppLanguage): List<RashiMeta> =
    (0 until 12).map { index -> getRashiMeta(index, language) }

  fun getRashiMeta(rashiIndex: Int, language: AppLanguage): RashiMeta {
    val idx = ((rashiIndex % 12) + 12) % 12
    val fullName = HinduPanchangEngine.rashiName(idx, language)
    val shortName =
      if (language == AppLanguage.ENGLISH) SHORT_EN[idx] else fullName
    val letters =
      if (language == AppLanguage.ENGLISH) LETTERS_EN[idx] else LETTERS_MR_HI[idx]
    return RashiMeta(
      index = idx,
      symbol = SYMBOLS[idx],
      name = fullName,
      shortName = shortName,
      lettersHint = letters,
    )
  }

  fun forecastFor(
    dateMillis: Long,
    rashiIndex: Int,
    language: AppLanguage,
  ): DailyRashiBhavishya {
    val info = HinduPanchangEngine.forMillis(dateMillis, language)
    return forecastFromPanchang(info, rashiIndex, language)
  }

  fun allForecastsForDate(
    dateMillis: Long,
    language: AppLanguage,
  ): List<DailyRashiBhavishya> {
    val info = HinduPanchangEngine.forMillis(dateMillis, language)
    return (0 until 12).map { idx -> forecastFromPanchang(info, idx, language) }
  }

  fun forecastFromPanchang(
    info: HinduPanchangInfo,
    rashiIndex: Int,
    language: AppLanguage,
  ): DailyRashiBhavishya {
    val idx = ((rashiIndex % 12) + 12) % 12
    val meta = getRashiMeta(idx, language)
    val transitHouse = ((info.chandraRashiIndex - idx + 12) % 12) + 1

    val chandrabala =
      when (transitHouse) {
        1, 3, 6, 7, 10, 11 -> ChandrabalaLevel.UTTAM
        2, 5, 9 -> ChandrabalaLevel.MADHYAM
        else -> ChandrabalaLevel.SAVADHAN // 4, 8, 12
      }

    val rating =
      when (transitHouse) {
        3, 6, 10, 11 -> 5
        1, 5, 7 -> 4
        2, 9 -> 3
        4, 12 -> 2
        else -> 2 // 8th house Chandrashtama
      }

    val chandrabalaLabel =
      when (language) {
        AppLanguage.MARATHI ->
          when {
            transitHouse == 8 -> "चंद्राष्टम • सावध राहा"
            chandrabala == ChandrabalaLevel.UTTAM -> "उत्तम चंद्रबळ"
            chandrabala == ChandrabalaLevel.MADHYAM -> "मध्यम फल"
            else -> "सावधानता ठेवा"
          }
        AppLanguage.HINDI ->
          when {
            transitHouse == 8 -> "चंद्राष्टम • सावधान रहें"
            chandrabala == ChandrabalaLevel.UTTAM -> "उत्तम चंद्रबल"
            chandrabala == ChandrabalaLevel.MADHYAM -> "मध्यम फल"
            else -> "सावधानी रखें"
          }
        AppLanguage.ENGLISH ->
          when {
            transitHouse == 8 -> "Chandrashtama • Stay Mindful"
            chandrabala == ChandrabalaLevel.UTTAM -> "Strong Chandrabala"
            chandrabala == ChandrabalaLevel.MADHYAM -> "Balanced Transit"
            else -> "Proceed Carefully"
          }
      }

    val luckyNumber = ((idx + info.tithiNumber + info.dayOfWeekIndex + info.nakshatraIndex) % 9) + 1
    val luckyColor = luckyColorForDay(info.dayOfWeekIndex, idx, language)
    val headline = buildHeadline(info, transitHouse, language)
    val careerInsight = buildCareerInsight(info, transitHouse, language)
    val healthInsight = buildHealthInsight(info, transitHouse, language)
    val remedy = buildRemedy(info, transitHouse, language)

    return DailyRashiBhavishya(
      rashi = meta,
      panchangInfo = info,
      transitHouse = transitHouse,
      chandrabala = chandrabala,
      chandrabalaLabel = chandrabalaLabel,
      ratingOutOf5 = rating,
      headline = headline,
      careerInsight = careerInsight,
      healthInsight = healthInsight,
      luckyNumber = luckyNumber,
      luckyColor = luckyColor,
      remedy = remedy,
    )
  }

  fun formatVoiceSummary(
    forecast: DailyRashiBhavishya,
    userName: String,
    language: AppLanguage,
  ): String {
    val cleanUser = userName.trim()
    val info = forecast.panchangInfo
    return when (language) {
      AppLanguage.MARATHI -> {
        val hello = if (cleanUser.isNotBlank()) "$cleanUser, " else ""
        "${hello}आज ${info.vaarName}, ${info.masaName} ${info.pakshaName} ${info.tithiName}, " +
          "${info.nakshatraName} नक्षत्र व चंद्र ${info.chandraRashiName} राशीत आहे. " +
          "${forecast.rashi.name} राशीसाठी आज ${forecast.chandrabalaLabel} आहे. " +
          "${forecast.headline} ${forecast.careerInsight} ${forecast.remedy}"
      }
      AppLanguage.HINDI -> {
        val hello = if (cleanUser.isNotBlank()) "$cleanUser, " else ""
        "${hello}आज ${info.vaarName}, ${info.masaName} ${info.pakshaName} ${info.tithiName}, " +
          "${info.nakshatraName} नक्षत्र और चंद्रमा ${info.chandraRashiName} राशि में हैं। " +
          "${forecast.rashi.name} राशि के लिए आज ${forecast.chandrabalaLabel} है। " +
          "${forecast.headline} ${forecast.careerInsight} ${forecast.remedy}"
      }
      AppLanguage.ENGLISH -> {
        val hello = if (cleanUser.isNotBlank()) "$cleanUser, " else ""
        "${hello}Today is ${info.vaarName}, ${info.masaName} ${info.pakshaName} ${info.tithiName} " +
          "with Moon in ${info.chandraRashiName} and ${info.nakshatraName} Nakshatra. " +
          "For ${forecast.rashi.shortName}, today brings ${forecast.chandrabalaLabel}. " +
          "${forecast.headline} ${forecast.careerInsight} ${forecast.remedy}"
      }
    }
  }

  private fun buildHeadline(
    info: HinduPanchangInfo,
    house: Int,
    language: AppLanguage,
  ): String {
    val chandra = info.chandraRashiName
    val nakshatra = info.nakshatraName
    return when (language) {
      AppLanguage.MARATHI ->
        when (house) {
          1 -> "$chandra राशीतील चंद्र व $nakshatra नक्षत्रामुळे आत्मविश्वास व उत्साह वाढेल."
          2 -> "$nakshatra नक्षत्राच्या योगावर गोड बोलण्याने कुटुंबातील व आर्थिक कामे मार्गी लागतील."
          3 -> "पराक्रम स्थानातील चंद्रामुळे नवीन संधी, धाडसी निर्णय व प्रवासातून यश मिळेल."
          4 -> "कौटुंबिक जबाबदाऱ्या वाढू शकतात; $nakshatra नक्षत्रात शांत संयम फायदेशीर ठरेल."
          5 -> "विद्या, सृजनशीलता व नवीन कल्पनांना चालना मिळेल; अपत्यांकडून आनंददायी बातमी."
          6 -> "शत्रूंवर विजय व प्रलंबित अडथळे दूर होतील; कष्टाचे उत्तम फळ मिळण्याचा दिवस."
          7 -> "भागीदारी, मैत्री व जोडीदारासोबत सुसंवाद वाढेल; महत्त्वाच्या भेटी सफल होतील."
          8 -> "आज चंद्राष्टम योग आहे; मोठे आर्थिक धाडस व वाद टाळून संयमाने कामे करा."
          9 -> "भाग्य स्थानाचा चंद्र व ${info.vaarName}चा योग ज्येष्ठांच्या आशीर्वादाने शुभ ठरतो."
          10 -> "कर्म स्थानातील चंद्रामुळे कार्यक्षेत्रात मानसन्मान व रखडलेले काम पूर्ण होईल."
          11 -> "लाभ स्थानातील चंद्र आर्थिक लाभ, मित्रांचे सहकार्य व मनःपसंत यश देईल."
          else -> "खर्चावर नियंत्रण ठेवा; ${info.tithiName} तिथीमुळे ध्यान व विश्रांती लाभदायी ठरेल."
        }
      AppLanguage.HINDI ->
        when (house) {
          1 -> "$chandra राशि के चंद्र और $nakshatra नक्षत्र से आत्मविश्वास व ऊर्जा बढ़ेगी।"
          2 -> "$nakshatra नक्षत्र में मधुर वाणी से पारिवारिक व आर्थिक कार्य सफल होंगे।"
          3 -> "पराक्रम भाव के चंद्र से नए अवसर, साहसी निर्णय और प्रयासों में सफलता मिलेगी।"
          4 -> "घरेलू जिम्मेदारियाँ बढ़ सकती हैं; आज धैर्य और शांति से निर्णय लेना शुभ होगा।"
          5 -> "विद्या, रचनात्मकता और नई योजनाओं में प्रगति होगी; संतान पक्ष से सुखद समाचार।"
          6 -> "अटके कार्य पूरे होंगे और प्रतिस्पर्धा में विजय मिलेगी; मेहनत का अच्छा फल मिलेगा।"
          7 -> "साझेदारी और जीवनसाथी के साथ तालमेल बढ़ेगा; महत्वपूर्ण मुलाकातें सफल रहेंगी।"
          8 -> "आज चंद्राष्टम योग है; बड़े निवेश और विवाद से बचें तथा दिनचर्या शांत रखें।"
          9 -> "भाग्य भाव का चंद्र और ${info.vaarName} बड़ों के आशीर्वाद से शुभ फल देगा।"
          10 -> "कर्म भाव का चंद्र कार्यस्थल पर सम्मान, उन्नति और लंबित काम की पूर्ति कराएगा।"
          11 -> "लाभ भाव के चंद्र से आर्थिक लाभ, मित्रों का सहयोग और मनोकामना पूर्ति संभव है।"
          else -> "अनावश्यक खर्च पर संयम रखें; ${info.tithiName} तिथि पर विश्राम व मनन लाभकारी रहेगा।"
        }
      AppLanguage.ENGLISH ->
        when (house) {
          1 -> "Moon in $chandra and $nakshatra Nakshatra boost clarity, presence, and confidence."
          2 -> "Thoughtful speech and steady budgeting bring family harmony under $nakshatra."
          3 -> "Courage and initiative pay off today—ideal for outreach, study, and short travel."
          4 -> "Domestic tasks need calm patience today; avoid hurried commitments at home."
          5 -> "Creative thinking, learning, and joyful moments with loved ones shine today."
          6 -> "Strong resolve helps clear pending work and overcome delays smoothly."
          7 -> "Partnerships, client meetings, and personal conversations flow harmoniously."
          8 -> "Chandrashtama transit calls for caution—defer risky choices and protect peace."
          9 -> "Mentors, learning, and ${info.vaarName}'s Panchang alignment favor steady progress."
          10 -> "Career momentum and recognition rise with the Moon activating your 10th house."
          11 -> "Gains, supportive friends, and rewarding outcomes mark this auspicious transit."
          else -> "Keep spending mindful and prioritize rest under today's ${info.tithiName} Tithi."
        }
    }
  }

  private fun buildCareerInsight(
    info: HinduPanchangInfo,
    house: Int,
    language: AppLanguage,
  ): String {
    val vaar = info.vaarName
    return when (language) {
      AppLanguage.MARATHI ->
        when (house) {
          3, 6, 10, 11 -> "$vaar व पंचांग योगामुळे नोकरी-व्यवसायात नवीन जबाबदारी व आर्थिक लाभ संभवतो."
          1, 5, 7 -> "कामाचे वेळापत्रक अचूक पाळल्यास सहकारी व वरिष्ठांचे सहकार्य मिळेल."
          2, 9 -> "आर्थिक व्यवहारात कागदपत्रे तपासून पाऊल टाका; दीर्घकालीन नियोजनास चांगला दिवस."
          else -> "महत्त्वाचे आर्थिक निर्णय उद्यावर ढकला आणि नेहमीच्या कामांवर लक्ष केंद्रित करा."
        }
      AppLanguage.HINDI ->
        when (house) {
          3, 6, 10, 11 -> "$vaar के शुभ योग से नौकरी व व्यापार में उन्नति और धन लाभ के अवसर बनेंगे।"
          1, 5, 7 -> "समय प्रबंधन पर ध्यान दें; सहकर्मियों और वरिष्ठों का सहयोग मिलेगा।"
          2, 9 -> "लेन-देन में सावधानी रखें; दीर्घकालिक योजना बनाने के लिए अच्छा दिन है।"
          else -> "बड़े वित्तीय फैसले आज टालें और नियमित कार्यों को शांति से पूरा करें।"
        }
      AppLanguage.ENGLISH ->
        when (house) {
          3, 6, 10, 11 -> "Strong alignment on $vaar supports career recognition, deals, and steady gains."
          1, 5, 7 -> "Focused planning earns appreciation from colleagues and collaborators."
          2, 9 -> "Review details carefully before financial commitments; ideal for steady planning."
          else -> "Stick to routine tasks and postpone major financial risks for a better transit."
        }
    }
  }

  private fun buildHealthInsight(
    info: HinduPanchangInfo,
    house: Int,
    language: AppLanguage,
  ): String =
    when (language) {
      AppLanguage.MARATHI ->
        when {
          info.isAmavasya -> "अमावस्या तिथीमुळे पचन व झोपेची काळजी घ्या; शांत ध्यान फायदेशीर ठरेल."
          house in listOf(4, 8, 12) -> "मानसिक ताण टाळा, वेळेवर पाणी प्या व पुरेशी विश्रांती घ्या."
          else -> "प्रकृती उत्तम राहील; सकाळचा हलका व्यायाम व नियमित औषधे वेळेवर घ्या."
        }
      AppLanguage.HINDI ->
        when {
          info.isAmavasya -> "अमावस्या तिथि पर हल्का भोजन व शांत मनन रखें; नींद पूरी लें।"
          house in listOf(4, 8, 12) -> "मानसिक तनाव से बचें, पर्याप्त पानी पिएं और विश्राम करें।"
          else -> "स्वास्थ्य अनुकूल रहेगा; सुबह का व्यायाम व समय पर भोजन ऊर्जा देगा।"
        }
      AppLanguage.ENGLISH ->
        when {
          info.isAmavasya -> "On Amavasya Tithi, eat light, hydrate well, and prioritize quiet rest."
          house in listOf(4, 8, 12) -> "Pace yourself today, avoid stress, and keep evening screen time light."
          else -> "Vitality stays steady—a morning walk and timely meals keep energy high."
        }
    }

  private fun buildRemedy(
    info: HinduPanchangInfo,
    house: Int,
    language: AppLanguage,
  ): String {
    if (info.specialType == SpecialTithiType.EKADASHI) {
      return when (language) {
        AppLanguage.MARATHI -> "एकादशी निमित्त 'ॐ नमो भगवते वासुदेवाय' मंत्राचा जप करा."
        AppLanguage.HINDI -> "एकादशी पर 'ॐ नमो भगवते वासुदेवाय' मंत्र का जप करें।"
        AppLanguage.ENGLISH -> "Chant 'Om Namo Bhagavate Vasudevaya' on Ekadashi."
      }
    }
    if (info.isAmavasya) {
      return when (language) {
        AppLanguage.MARATHI -> "अमावस्येनिमित्त पूर्वजांचे स्मरण करून गरजूंना दान करा."
        AppLanguage.HINDI -> "अमावस्या पर पितरों का स्मरण कर दान-पुण्य करें।"
        AppLanguage.ENGLISH -> "Honor elders and practice simple charity on Amavasya."
      }
    }
    val extraCaution =
      if (house == 8) {
        when (language) {
          AppLanguage.MARATHI -> "चंद्राष्टमामुळे कुलदैवताचे स्मरण करून घरून निघा. "
          AppLanguage.HINDI -> "चंद्राष्टम के कारण इष्टदेव का स्मरण कर कार्य प्रारंभ करें। "
          AppLanguage.ENGLISH -> "Pray calmly before important tasks today. "
        }
      } else {
        ""
      }
    val vaarRemedy =
      when (info.dayOfWeekIndex) {
        Calendar.SUNDAY ->
          when (language) {
            AppLanguage.MARATHI -> "सूर्यदेवास अर्घ्य देऊन 'ॐ घृणि सूर्याय नमः' जप करा."
            AppLanguage.HINDI -> "सूर्यदेव को अर्घ्य देकर 'ॐ घृणि सूर्याय नमः' जप करें।"
            AppLanguage.ENGLISH -> "Offer morning water to the Sun and practice gratitude."
          }
        Calendar.MONDAY ->
          when (language) {
            AppLanguage.MARATHI -> "भगवान शिवाचे स्मरण करून 'ॐ नमः शिवाय' जप करा."
            AppLanguage.HINDI -> "भगवान शिव का स्मरण कर 'ॐ नमः शिवाय' का जप करें।"
            AppLanguage.ENGLISH -> "Chant 'Om Namah Shivaya' for mental calm today."
          }
        Calendar.TUESDAY ->
          when (language) {
            AppLanguage.MARATHI -> "श्री गणेश व हनुमानाचे स्मरण करून दिवसाची सुरुवात करा."
            AppLanguage.HINDI -> "श्री गणेश व हनुमान जी का स्मरण कर दिन की शुरुआत करें।"
            AppLanguage.ENGLISH -> "Begin your day with Ganesha or Hanuman prayer."
          }
        Calendar.WEDNESDAY ->
          when (language) {
            AppLanguage.MARATHI -> "श्री गणेशाला दुर्वा अर्पण करून 'ॐ गं गणपतये नमः' जपा."
            AppLanguage.HINDI -> "श्री गणेश जी को दूर्वा अर्पित कर 'ॐ गं गणपतये नमः' जपें।"
            AppLanguage.ENGLISH -> "Seek Lord Ganesha's wisdom before key decisions."
          }
        Calendar.THURSDAY ->
          when (language) {
            AppLanguage.MARATHI -> "श्री दत्तगुरू किंवा गुरुजनांचे वंदन करून पिवळा टिळा लावा."
            AppLanguage.HINDI -> "गुरुजनों व भगवान विष्णु का स्मरण कर हल्दी/केसर तिलक लगाएं।"
            AppLanguage.ENGLISH -> "Honor mentors and practice kindness on Guruvar."
          }
        Calendar.FRIDAY ->
          when (language) {
            AppLanguage.MARATHI -> "महालक्ष्मीची उपासना करून घरात शांत व स्वच्छ वातावरण ठेवा."
            AppLanguage.HINDI -> "माँ लक्ष्मी का स्मरण करें और घर में सकारात्मकता बनाए रखें।"
            AppLanguage.ENGLISH -> "Keep your workspace tidy and express gratitude on Friday."
          }
        else ->
          when (language) {
            AppLanguage.MARATHI -> "शनिदेवाचे व हनुमानाचे स्मरण करून प्रामाणिक कष्ट करा."
            AppLanguage.HINDI -> "हनुमान चालीसा का पाठ करें और धैर्यपूर्वक कार्य करें।"
            AppLanguage.ENGLISH -> "Stay disciplined and recite Hanuman prayer on Saturday."
          }
      }
    return "$extraCaution$vaarRemedy"
  }

  private fun luckyColorForDay(
    dayOfWeek: Int,
    rashiIdx: Int,
    language: AppLanguage,
  ): String {
    val idx = (dayOfWeek + rashiIdx) % 5
    return when (language) {
      AppLanguage.MARATHI ->
        when (idx) {
          0 -> "सोनेरी पिवळा"
          1 -> "केशरी"
          2 -> "तांबडा / गुलाबी"
          3 -> "मोती पांढरा"
          else -> "चंदन / क्रीम"
        }
      AppLanguage.HINDI ->
        when (idx) {
          0 -> "सुनहरा पीला"
          1 -> "केसरिया"
          2 -> "सिंदूरी लाल"
          3 -> "मोती सफेद"
          else -> "चंदन / क्रीम"
        }
      AppLanguage.ENGLISH ->
        when (idx) {
          0 -> "Marigold Gold"
          1 -> "Saffron"
          2 -> "Ruby Coral"
          3 -> "Pearl White"
          else -> "Warm Ivory"
        }
    }
  }
}
