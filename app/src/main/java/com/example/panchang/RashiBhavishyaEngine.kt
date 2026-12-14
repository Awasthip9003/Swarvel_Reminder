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
    val remedy = buildRemedy(info, transitHouse, idx, language)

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

  private fun dailyVariantIndex(info: HinduPanchangInfo): Int =
    ((info.tithiIndexZeroBased + info.nakshatraIndex + info.dayOfWeekIndex) % 3 + 3) % 3

  private fun buildHeadline(
    info: HinduPanchangInfo,
    house: Int,
    language: AppLanguage,
  ): String {
    val chandra = info.chandraRashiName
    val nakshatra = info.nakshatraName
    val tithi = info.tithiName
    val vaar = info.vaarName
    val variant = dailyVariantIndex(info)
    return when (language) {
      AppLanguage.MARATHI ->
        when (house) {
          1 ->
            when (variant) {
              0 -> "$chandra राशीतील चंद्र व $nakshatra नक्षत्रामुळे आत्मविश्वास व उत्साह वाढेल."
              1 -> "$vaar व $tithi तिथीला मन प्रसन्न राहील; नवीन सुरुवातीसाठी उत्तम दिवस."
              else -> "$nakshatra नक्षत्राच्या प्रभावामुळे व्यक्तिमत्त्व व निर्णयक्षमता उजळेल."
            }
          2 ->
            when (variant) {
              0 -> "$nakshatra नक्षत्राच्या योगावर गोड बोलण्याने कुटुंबातील व आर्थिक कामे मार्गी लागतील."
              1 -> "$tithi तिथीला बचत व आर्थिक नियोजनातून स्थैर्य मिळेल; घरात आनंद राहील."
              else -> "$vaar च्या शुभ प्रभावाने वाणीत सौम्यता राहील व अडकलेले पैसे मिळू शकतील."
            }
          3 ->
            when (variant) {
              0 -> "पराक्रम स्थानातील चंद्रामुळे नवीन संधी, धाडसी निर्णय व प्रवासातून यश मिळेल."
              1 -> "$nakshatra नक्षत्रात मित्र-भावंडांच्या मदतीने महत्त्वाचे काम पूर्ण होईल."
              else -> "$tithi तिथी व $vaar मुळे संवाद कौशल्य व प्रयत्नांना यश लाभेल."
            }
          4 ->
            when (variant) {
              0 -> "कौटुंबिक जबाबदाऱ्या वाढू शकतात; $nakshatra नक्षत्रात शांत संयम फायदेशीर ठरेल."
              1 -> "$tithi तिथीला घरातील वातावरण शांत ठेवा; घाईने मोठे निर्णय घेऊ नका."
              else -> "$chandra राशीच्या चंद्रामुळे मन भावनिक होऊ शकते; स्वतःला थोडा वेळ द्या."
            }
          5 ->
            when (variant) {
              0 -> "विद्या, सृजनशीलता व नवीन कल्पनांना चालना मिळेल; अपत्यांकडून आनंददायी बातमी."
              1 -> "$nakshatra नक्षत्रावर शिक्षण, कला व नियोजित कामांत चांगली प्रगती होईल."
              else -> "$vaar व $tithi तिथीला बौद्धिक कामे सुरळीत पार पडतील व उत्साह टिकेल."
            }
          6 ->
            when (variant) {
              0 -> "शत्रूंवर विजय व प्रलंबित अडथळे दूर होतील; कष्टाचे उत्तम फळ मिळण्याचा दिवस."
              1 -> "$tithi तिथीला स्पर्धा व दैनंदिन कामांत तुमची बाजू भक्कम राहील."
              else -> "$nakshatra नक्षत्रात आरोग्य सुधारेल आणि प्रलंबित कामे वेगाने पूर्ण होतील."
            }
          7 ->
            when (variant) {
              0 -> "भागीदारी, मैत्री व जोडीदारासोबत सुसंवाद वाढेल; महत्त्वाच्या भेटी सफल होतील."
              1 -> "$vaar च्या दिवशी व्यावसायिक सहकार्य आणि कौटुंबिक समन्वय उत्तम राहील."
              else -> "$tithi तिथी व $nakshatra नक्षत्रात सामूहिक कामातून सकारात्मक परिणाम मिळतील."
            }
          8 ->
            when (variant) {
              0 -> "आज चंद्राष्टम योग आहे; मोठे आर्थिक धाडस व वाद टाळून संयमाने कामे करा."
              1 -> "$tithi तिथीला प्रवास व व्यवहारात दक्ष राहा; अनावश्यक वादविवादापासून दूर राहा."
              else -> "$nakshatra नक्षत्रात मन शांत ठेवून नेहमीची कामे आरामात पूर्ण करा."
            }
          9 ->
            when (variant) {
              0 -> "भाग्य स्थानाचा चंद्र व ${vaar}चा योग ज्येष्ठांच्या आशीर्वादाने शुभ ठरतो."
              1 -> "$tithi तिथी व $nakshatra नक्षत्रात धार्मिक चिंतन व मार्गदर्शनातून लाभ होईल."
              else -> "$chandra राशीचा चंद्र प्रवास, उच्च शिक्षण व दीर्घकालीन योजनांना बळ देईल."
            }
          10 ->
            when (variant) {
              0 -> "कर्म स्थानातील चंद्रामुळे कार्यक्षेत्रात मानसन्मान व रखडलेले काम पूर्ण होईल."
              1 -> "$vaar व $tithi तिथीला वरिष्ठांकडून कामाचे कौतुक व नवीन संधी मिळू शकते."
              else -> "$nakshatra नक्षत्राच्या योगावर व्यावसायिक प्रतिष्ठा व कामाचा वेग वाढेल."
            }
          11 ->
            when (variant) {
              0 -> "लाभ स्थानातील चंद्र आर्थिक लाभ, मित्रांचे सहकार्य व मनःपसंत यश देईल."
              1 -> "$tithi तिथीला नवीन संपर्क, नफा आणि प्रलंबित इच्छांमध्ये प्रगती दिसून येईल."
              else -> "$nakshatra नक्षत्र व ${vaar}चा योग उत्पन्नाचे नवे मार्ग खुले करू शकतो."
            }
          else ->
            when (variant) {
              0 -> "खर्चावर नियंत्रण ठेवा; $tithi तिथीमुळे ध्यान व विश्रांती लाभदायी ठरेल."
              1 -> "$nakshatra नक्षत्रात झोप व आरोग्याकडे लक्ष द्या; गरजेपुरताच खर्च करा."
              else -> "$vaar च्या दिवशी एकाग्रता जपा आणि अनावश्यक धावपळ टाळा."
            }
        }
      AppLanguage.HINDI ->
        when (house) {
          1 ->
            when (variant) {
              0 -> "$chandra राशि के चंद्र और $nakshatra नक्षत्र से आत्मविश्वास व ऊर्जा बढ़ेगी।"
              1 -> "$vaar और $tithi तिथि पर मन प्रसन्न रहेगा; नए कार्य शुरू करने के लिए उत्तम दिन।"
              else -> "$nakshatra नक्षत्र के प्रभाव से स्पष्ट सोच और सकारात्मक आकर्षण बढ़ेगा।"
            }
          2 ->
            when (variant) {
              0 -> "$nakshatra नक्षत्र में मधुर वाणी से पारिवारिक व आर्थिक कार्य सफल होंगे।"
              1 -> "$tithi तिथि पर बचत और संतुलित बजट से धन स्थिति मजबूत होगी।"
              else -> "$vaar के शुभ प्रभाव से अटका धन प्राप्त होने व पारिवारिक सुख के योग हैं।"
            }
          3 ->
            when (variant) {
              0 -> "पराक्रम भाव के चंद्र से नए अवसर, साहसी निर्णय और प्रयासों में सफलता मिलेगी।"
              1 -> "$nakshatra नक्षत्र में भाई-बंधुओं व मित्रों के सहयोग से काम पूरे होंगे।"
              else -> "$tithi तिथि और $vaar को संवाद और छोटी यात्रा से लाभ संभव है।"
            }
          4 ->
            when (variant) {
              0 -> "घरेलू जिम्मेदारियाँ बढ़ सकती हैं; आज धैर्य और शांति से निर्णय लेना शुभ होगा।"
              1 -> "$tithi तिथि पर परिवार में सौहार्द रखें और जल्दबाजी से बचें।"
              else -> "$chandra राशि के चंद्र में मन थोड़ा संवेदनशील रह सकता है; विश्राम करें।"
            }
          5 ->
            when (variant) {
              0 -> "विद्या, रचनात्मकता और नई योजनाओं में प्रगति होगी; संतान पक्ष से सुखद समाचार।"
              1 -> "$nakshatra नक्षत्र में अध्ययन, कला और नए विचारों को अच्छी दिशा मिलेगी।"
              else -> "$vaar व $tithi तिथि पर बौद्धिक कार्यों में सफलता और उत्साह बना रहेगा।"
            }
          6 ->
            when (variant) {
              0 -> "अटके कार्य पूरे होंगे और प्रतिस्पर्धा में विजय मिलेगी; मेहनत का अच्छा फल मिलेगा।"
              1 -> "$tithi तिथि पर कार्यस्थल में आपकी स्थिति मजबूत रहेगी और बाधाएँ दूर होंगी।"
              else -> "$nakshatra नक्षत्र में स्वास्थ्य सुधरेगा तथा नियमित काम समय पर पूरे होंगे।"
            }
          7 ->
            when (variant) {
              0 -> "साझेदारी और जीवनसाथी के साथ तालमेल बढ़ेगा; महत्वपूर्ण मुलाकातें सफल रहेंगी।"
              1 -> "$vaar को व्यापारिक सहयोग और आपसी बातचीत से सुखद परिणाम मिलेंगे।"
              else -> "$tithi तिथि और $nakshatra नक्षत्र में सामूहिक प्रयास सफल रहेंगे।"
            }
          8 ->
            when (variant) {
              0 -> "आज चंद्राष्टम योग है; बड़े निवेश और विवाद से बचें तथा दिनचर्या शांत रखें।"
              1 -> "$tithi तिथि पर यात्रा व लेन-देन में सतर्क रहें और वाणी पर संयम रखें।"
              else -> "$nakshatra नक्षत्र में मन शांत रखकर केवल जरूरी काम पूरे करें।"
            }
          9 ->
            when (variant) {
              0 -> "भाग्य भाव का चंद्र और $vaar बड़ों के आशीर्वाद से शुभ फल देगा।"
              1 -> "$tithi तिथि और $nakshatra नक्षत्र में आध्यात्मिक चिंतन व मार्गदर्शन से लाभ होगा।"
              else -> "$chandra राशि का चंद्र यात्रा, उच्च शिक्षा और दीर्घकालिक योजनाओं को बल देगा।"
            }
          10 ->
            when (variant) {
              0 -> "कर्म भाव का चंद्र कार्यस्थल पर सम्मान, उन्नति और लंबित काम की पूर्ति कराएगा।"
              1 -> "$vaar व $tithi तिथि पर वरिष्ठों से प्रशंसा और नई जिम्मेदारी मिल सकती है।"
              else -> "$nakshatra नक्षत्र के प्रभाव से करियर में गति व मान-सम्मान बढ़ेगा।"
            }
          11 ->
            when (variant) {
              0 -> "लाभ भाव के चंद्र से आर्थिक लाभ, मित्रों का सहयोग और मनोकामना पूर्ति संभव है।"
              1 -> "$tithi तिथि पर नए संपर्क, आय में वृद्धि और शुभ समाचार मिल सकते हैं।"
              else -> "$nakshatra नक्षत्र व $vaar का योग लाभ के नए अवसर दिला सकता है।"
            }
          else ->
            when (variant) {
              0 -> "अनावश्यक खर्च पर संयम रखें; $tithi तिथि पर विश्राम व मनन लाभकारी रहेगा।"
              1 -> "$nakshatra नक्षत्र में नींद और सेहत को प्राथमिकता दें; बजट का ध्यान रखें।"
              else -> "$vaar के दिन शांति बनाए रखें और अनावश्यक भागदौड़ से बचें।"
            }
        }
      AppLanguage.ENGLISH ->
        when (house) {
          1 ->
            when (variant) {
              0 -> "Moon in $chandra and $nakshatra Nakshatra boost clarity, presence, and confidence."
              1 -> "$vaar and $tithi Tithi bring fresh personal energy and steady self-assurance."
              else -> "Under $nakshatra Nakshatra, decisive thinking helps you set the tone today."
            }
          2 ->
            when (variant) {
              0 -> "Thoughtful speech and steady budgeting bring family harmony under $nakshatra."
              1 -> "$tithi Tithi favors mindful savings, clear finances, and warm family moments."
              else -> "Constructive conversations on $vaar help resolve pending money matters."
            }
          3 ->
            when (variant) {
              0 -> "Courage and initiative pay off today—ideal for outreach, study, and short travel."
              1 -> "Support from peers and siblings shines under $nakshatra Nakshatra."
              else -> "$tithi Tithi and $vaar reward proactive communication and quick execution."
            }
          4 ->
            when (variant) {
              0 -> "Domestic tasks need calm patience today; avoid hurried commitments at home."
              1 -> "Keep home conversations gentle on $tithi Tithi and pace household chores."
              else -> "With the Moon in $chandra, emotional balance comes from quiet routine."
            }
          5 ->
            when (variant) {
              0 -> "Creative thinking, learning, and joyful moments with loved ones shine today."
              1 -> "$nakshatra Nakshatra supports study, artistic focus, and fresh ideas."
              else -> "$vaar and $tithi Tithi bring positive energy for planning and expression."
            }
          6 ->
            when (variant) {
              0 -> "Strong resolve helps clear pending work and overcome delays smoothly."
              1 -> "On $tithi Tithi, disciplined habits give you an edge in daily responsibilities."
              else -> "$nakshatra Nakshatra favors recovery, order, and finishing overdue tasks."
            }
          7 ->
            when (variant) {
              0 -> "Partnerships, client meetings, and personal conversations flow harmoniously."
              1 -> "Cooperation brings balanced agreements on $vaar."
              else -> "$tithi Tithi under $nakshatra favors teamwork and meaningful outreach."
            }
          8 ->
            when (variant) {
              0 -> "Chandrashtama transit calls for caution—defer risky choices and protect peace."
              1 -> "Stay extra attentive during travel and transactions on $tithi Tithi."
              else -> "Keep today light under $nakshatra Nakshatra and avoid unnecessary debates."
            }
          9 ->
            when (variant) {
              0 -> "Mentors, learning, and ${vaar}'s Panchang alignment favor steady progress."
              1 -> "$tithi Tithi and $nakshatra bring clarity through reflection and wise advice."
              else -> "Long-term study, travel planning, and gratitude feel well supported today."
            }
          10 ->
            when (variant) {
              0 -> "Career momentum and recognition rise with the Moon activating your 10th house."
              1 -> "On $vaar ($tithi Tithi), steady leadership earns trust from seniors."
              else -> "$nakshatra Nakshatra helps wrap up high-priority professional work."
            }
          11 ->
            when (variant) {
              0 -> "Gains, supportive friends, and rewarding outcomes mark this auspicious transit."
              1 -> "$tithi Tithi opens doors for helpful networking and small wins."
              else -> "$nakshatra and $vaar bring encouraging progress toward personal goals."
            }
          else ->
            when (variant) {
              0 -> "Keep spending mindful and prioritize rest under today's $tithi Tithi."
              1 -> "$nakshatra Nakshatra invites quiet reflection, budgeting, and proper sleep."
              else -> "Pace your $vaar schedule gently and save energy for tomorrow."
            }
        }
    }
  }

  private fun buildCareerInsight(
    info: HinduPanchangInfo,
    house: Int,
    language: AppLanguage,
  ): String {
    val vaar = info.vaarName
    val tithi = info.tithiName
    val variant = dailyVariantIndex(info)
    return when (language) {
      AppLanguage.MARATHI ->
        when (house) {
          3, 6, 10, 11 ->
            when (variant) {
              0 -> "$vaar व पंचांग योगामुळे नोकरी-व्यवसायात नवीन जबाबदारी व आर्थिक लाभ संभवतो."
              1 -> "$tithi तिथीला कामाचा वेग चांगला राहील; प्रलंबित करार किंवा इमेल मार्गी लावा."
              else -> "सहकारी व वरिष्ठांच्या पाठिंब्याने करिअरमध्ये ठोस प्रगती साधता येईल."
            }
          1, 5, 7 ->
            when (variant) {
              0 -> "कामाचे वेळापत्रक अचूक पाळल्यास सहकारी व वरिष्ठांचे सहकार्य मिळेल."
              1 -> "$vaar व $tithi तिथीला नवीन कल्पना मांडण्यासाठी व बैठकांसाठी चांगला वेळ आहे."
              else -> "टीमवर्क आणि शांत संवादाने आजचे उद्दिष्ट सहज गाठता येईल."
            }
          2, 9 ->
            when (variant) {
              0 -> "आर्थिक व्यवहारात कागदपत्रे तपासून पाऊल टाका; दीर्घकालीन नियोजनास चांगला दिवस."
              1 -> "$tithi तिथीला खर्चाचा आढावा घ्या आणि अनुभवी व्यक्तीचा सल्ला उपयुक्त ठरेल."
              else -> "$vaar च्या दिवशी गुंतवणूक घाईने न करता नीट माहिती घेऊन पुढे जा."
            }
          else ->
            when (variant) {
              0 -> "महत्त्वाचे आर्थिक निर्णय उद्यावर ढकला आणि नेहमीच्या कामांवर लक्ष केंद्रित करा."
              1 -> "$tithi तिथीला नवीन जोखीम टाळा; प्रलंबित कामांची तपासणी करणे फायदेशीर ठरेल."
              else -> "कामाच्या ठिकाणी शांत राहून ठरलेली दैनंदिन कामे वेळेत पूर्ण करा."
            }
        }
      AppLanguage.HINDI ->
        when (house) {
          3, 6, 10, 11 ->
            when (variant) {
              0 -> "$vaar के शुभ योग से नौकरी व व्यापार में उन्नति और धन लाभ के अवसर बनेंगे।"
              1 -> "$tithi तिथि पर कार्यक्षमता बढ़ेगी; रुके हुए महत्वपूर्ण काम आज निपटाएं।"
              else -> "मेहनत और टीम के सहयोग से कार्यक्षेत्र में मजबूत प्रगति मिलेगी।"
            }
          1, 5, 7 ->
            when (variant) {
              0 -> "समय प्रबंधन पर ध्यान दें; सहकर्मियों और वरिष्ठों का सहयोग मिलेगा।"
              1 -> "$vaar और $tithi तिथि पर मीटिंग व नई योजना साझा करने के लिए समय अनुकूल है।"
              else -> "संतुलित संवाद से व्यापार व ऑफिस के काम सुचारु रूप से पूरे होंगे।"
            }
          2, 9 ->
            when (variant) {
              0 -> "लेन-देन में सावधानी रखें; दीर्घकालिक योजना बनाने के लिए अच्छा दिन है।"
              1 -> "$tithi तिथि पर दस्तावेज़ जांचकर ही आर्थिक कदम बढ़ाएं; सलाह लेना उपयोगी होगा।"
              else -> "$vaar को बजट संतुलित रखें और बड़े निवेश की तैयारी शांति से करें।"
            }
          else ->
            when (variant) {
              0 -> "बड़े वित्तीय फैसले आज टालें और नियमित कार्यों को शांति से पूरा करें।"
              1 -> "$tithi तिथि पर जोखिम भरे निर्णय से बचें और लंबित फाइलें व्यवस्थित करें।"
              else -> "ऑफिस में धैर्य बनाए रखें और अपनी दैनिक सूची के काम पूरे करें।"
            }
        }
      AppLanguage.ENGLISH ->
        when (house) {
          3, 6, 10, 11 ->
            when (variant) {
              0 -> "Strong alignment on $vaar supports career recognition, deals, and steady gains."
              1 -> "$tithi Tithi brings crisp momentum—ideal for closing pending tasks or outreach."
              else -> "Consistent effort today boosts workplace credibility and tangible progress."
            }
          1, 5, 7 ->
            when (variant) {
              0 -> "Focused planning earns appreciation from colleagues and collaborators."
              1 -> "Meetings and creative pitches flow well on $vaar ($tithi Tithi)."
              else -> "Balanced teamwork helps move shared projects forward smoothly."
            }
          2, 9 ->
            when (variant) {
              0 -> "Review details carefully before financial commitments; ideal for steady planning."
              1 -> "Audit expenses on $tithi Tithi and rely on structured research."
              else -> "A good $vaar to seek mentor input before making big commitments."
            }
          else ->
            when (variant) {
              0 -> "Stick to routine tasks and postpone major financial risks for a better transit."
              1 -> "Double-check messages and schedules on $tithi Tithi to avoid small mix-ups."
              else -> "Steady maintenance work pays off more than rushing new ventures today."
            }
        }
    }
  }

  private fun buildHealthInsight(
    info: HinduPanchangInfo,
    house: Int,
    language: AppLanguage,
  ): String {
    val variant = dailyVariantIndex(info)
    return when (language) {
      AppLanguage.MARATHI ->
        when {
          info.isAmavasya -> "अमावस्या तिथीमुळे पचन व झोपेची काळजी घ्या; शांत ध्यान फायदेशीर ठरेल."
          house in listOf(4, 8, 12) ->
            when (variant) {
              0 -> "मानसिक ताण टाळा, वेळेवर पाणी प्या व पुरेशी विश्रांती घ्या."
              1 -> "आज हलका व सात्त्विक आहार घ्या; संध्याकाळी शांत चालणे उपयुक्त ठरेल."
              else -> "पुरेशी झोप घ्या आणि डोळ्यांना व मनाला थोडा आराम द्या."
            }
          else ->
            when (variant) {
              0 -> "प्रकृती उत्तम राहील; सकाळचा हलका व्यायाम व नियमित औषधे वेळेवर घ्या."
              1 -> "सकाळचे कोवळे ऊन व प्राणायाम केल्याने दिवसभर ताजेतवाने वाटेल."
              else -> "वेळेवर जेवण व पुरेसे पाणी ठेवल्यास ऊर्जा दिवसभर टिकून राहील."
            }
        }
      AppLanguage.HINDI ->
        when {
          info.isAmavasya -> "अमावस्या तिथि पर हल्का भोजन व शांत मनन रखें; नींद पूरी लें।"
          house in listOf(4, 8, 12) ->
            when (variant) {
              0 -> "मानसिक तनाव से बचें, पर्याप्त पानी पिएं और विश्राम करें।"
              1 -> "सादा और सुपाच्य भोजन लें; शाम को टहलना मन शांत रखेगा।"
              else -> "अच्छी नींद लें और दिनचर्या को अनावश्यक दबाव से मुक्त रखें।"
            }
          else ->
            when (variant) {
              0 -> "स्वास्थ्य अनुकूल रहेगा; सुबह का व्यायाम व समय पर भोजन ऊर्जा देगा।"
              1 -> "हल्की स्ट्रेचिंग और प्राणायाम से आज ताज़गी और एकाग्रता बनी रहेगी।"
              else -> "समय पर दवा और पर्याप्त जल सेवन से शारीरिक ऊर्जा संतुलित रहेगी।"
            }
        }
      AppLanguage.ENGLISH ->
        when {
          info.isAmavasya -> "On Amavasya Tithi, eat light, hydrate well, and prioritize quiet rest."
          house in listOf(4, 8, 12) ->
            when (variant) {
              0 -> "Pace yourself today, avoid stress, and keep evening screen time light."
              1 -> "Favor light home-cooked meals and take short breathing breaks."
              else -> "Prioritize steady hydration and an earlier bedtime tonight."
            }
          else ->
            when (variant) {
              0 -> "Vitality stays steady—a morning walk and timely meals keep energy high."
              1 -> "A brief stretching or pranayama session keeps focus sharp all day."
              else -> "Consistent meal and sleep timing support calm, steady energy."
            }
        }
    }
  }

  private fun buildRemedy(
    info: HinduPanchangInfo,
    house: Int,
    rashiIndex: Int,
    language: AppLanguage,
  ): String {
    if (info.specialType == SpecialTithiType.EKADASHI) {
      return when (language) {
        AppLanguage.MARATHI -> "एकादशी निमित्त 'ॐ नमो भगवते वासुदेवाय' मंत्राचा जप व विष्णुसहस्रनाम स्मरण करा."
        AppLanguage.HINDI -> "एकादशी पर 'ॐ नमो भगवते वासुदेवाय' मंत्र का जप और सात्विक आहार रखें।"
        AppLanguage.ENGLISH -> "Chant 'Om Namo Bhagavate Vasudevaya' and observe Ekadashi mindfulness."
      }
    }
    if (info.isAmavasya) {
      return when (language) {
        AppLanguage.MARATHI -> "अमावस्येनिमित्त पितरांचे स्मरण, पक्षी व गायीला अन्नदान करा."
        AppLanguage.HINDI -> "अमावस्या पर पितरों का स्मरण कर गरीबों और गोमाता को अन्नदान दें।"
        AppLanguage.ENGLISH -> "Honor elders and practice charity for birds and cattle on Amavasya."
      }
    }
    val extraCaution =
      if (house == 8) {
        when (language) {
          AppLanguage.MARATHI -> "चंद्राष्टमामुळे कुलदैवताचे स्मरण करून सावधपणे कार्य करा. "
          AppLanguage.HINDI -> "चंद्राष्टम के कारण इष्टदेव का स्मरण कर धैर्य रखें। "
          AppLanguage.ENGLISH -> "Pray calmly and defer major risks today. "
        }
      } else {
        ""
      }

    val rashiVariant = ((rashiIndex + info.tithiIndexZeroBased + info.nakshatraIndex + info.dayOfWeekIndex) % 4 + 4) % 4
    val remedyText =
      when (language) {
        AppLanguage.MARATHI ->
          when (rashiVariant) {
            0 ->
              when (info.dayOfWeekIndex) {
                Calendar.SUNDAY -> "सूर्यदेवास तांब्याच्या तांब्यातून जल अर्पण करून 'ॐ घृणि सूर्याय नमः' जपा."
                Calendar.MONDAY -> "शिवलिंगावर जल व बेलपत्र अर्पण करून 'ॐ नमः शिवाय' जप करा."
                Calendar.TUESDAY -> "गणपती अथर्वशीर्ष पठण करा किंवा लाल रंगाच्या वस्तूंचे दान करा."
                Calendar.WEDNESDAY -> "हिरवे मूग किंवा भाजी पक्ष्यांना खाऊ घाला; गणेशाची उपासना करा."
                Calendar.THURSDAY -> "केळीच्या झाडाची पूजा करून पिवळी वस्तू किंवा चण्याची डाळ दान करा."
                Calendar.FRIDAY -> "महालक्ष्मी स्तोत्र म्हणा आणि गरजूंना पांढरे वस्त्र वा मिठाई द्या."
                else -> "मारुती स्तोत्र किंवा हनुमान चालिसाचे पठण करून काळे तीळ दान करा."
              }
            1 -> "आज सकाळी पक्ष्यांसाठी पाणी व दाणा ठेवा; कामात प्रामाणिकपणा जपा."
            2 -> "घरातील ज्येष्ठांचा आशीर्वाद घ्या आणि दिवसभर गोड बोलून सलोखा वाढवा."
            else -> "ध्यान (Meditation) करा आणि संध्याकाळी तुपाचा दिवा लावा."
          }
        AppLanguage.HINDI ->
          when (rashiVariant) {
            0 ->
              when (info.dayOfWeekIndex) {
                Calendar.SUNDAY -> "सूर्यदेव को जल अर्पण कर 'ॐ घृणि सूर्याय नमः' का जप करें।"
                Calendar.MONDAY -> "शिवलिंग पर जल व बेलपत्र चढ़ाकर 'ॐ नमः शिवाय' बोलें।"
                Calendar.TUESDAY -> "गणेश स्तोत्र का पाठ करें तथा लाल वस्त्र या फल का दान दें।"
                Calendar.WEDNESDAY -> "पक्षियों को दाना डालें और गणेश जी का स्मरण करें।"
                Calendar.THURSDAY -> "पीले वस्त्र या चने की दाल का दान करें; गुरुजनों का सम्मान करें।"
                Calendar.FRIDAY -> "माँ लक्ष्मी का स्मरण कर घर में सकारात्मकता और स्वच्छता रखें।"
                else -> "हनुमान चालीसा का पाठ करें और शनि मंदिर में तेल का दीपक जलाएं।"
              }
            1 -> "पक्षियों और जरूरतमंदों के लिए जल और अन्न की व्यवस्था करें।"
            2 -> "घर के बड़ों का आशीर्वाद लें और कार्यस्थल पर सहयोग की भावना रखें।"
            else -> "10 मिनट मौन ध्यान करें और शाम को घर के मंदिर में दीप प्रज्वलित करें।"
          }
        AppLanguage.ENGLISH ->
          when (rashiVariant) {
            0 ->
              when (info.dayOfWeekIndex) {
                Calendar.SUNDAY -> "Offer morning water to the Sun and chant Surya Mantra."
                Calendar.MONDAY -> "Offer water and Bilva leaves to Shiva for inner calm."
                Calendar.TUESDAY -> "Recite Ganesha prayer and practice acts of courage."
                Calendar.WEDNESDAY -> "Feed birds with grains and seek Ganesha's wisdom."
                Calendar.THURSDAY -> "Support mentors or donate yellow lentils on Guruvar."
                Calendar.FRIDAY -> "Maintain a clean workspace and express gratitude to peers."
                else -> "Recite Hanuman Chalisa and stay disciplined on Saturday."
              }
            1 -> "Provide water for stray birds and practice mindful kindness today."
            2 -> "Seek blessings from elders and keep communication positive and warm."
            else -> "Take 10 minutes for quiet meditation and light an evening lamp."
          }
      }

    return "$extraCaution$remedyText"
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
