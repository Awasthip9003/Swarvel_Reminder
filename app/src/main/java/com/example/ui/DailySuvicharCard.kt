package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.HeroEndDark
import com.example.ui.theme.HeroMidDark
import com.example.ui.theme.HeroStartDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SuvicharData(
  val quote: String,
  val category: String,
  val author: String? = null,
)

object DailySuvicharProvider {
  private val marathiThoughts =
    listOf(
      SuvicharData(
        quote = "सत्कर्म, प्रामाणिक प्रयत्न आणि सकारात्मक विचार हेच खऱ्या सुखाची गुरुकिल्ली आहेत.",
        category = "सकारात्मक जीवन",
      ),
      SuvicharData(
        quote = "ज्ञानाचा खरा उपयोग इतरांना मदत करण्यासाठी आणि मनात नम्रता ठेवण्यासाठी होतो.",
        category = "ज्ञान व नम्रता",
      ),
      SuvicharData(
        quote = "सकाळची ताजी सुरुवात आणि वेळेचे योग्य नियोजन दिवसातील प्रत्येक काम यशस्वी करते.",
        category = "वेळेचे नियोजन",
      ),
      SuvicharData(
        quote = "विश्वास आणि संयम माणसाला अत्यंत कठीण प्रसंगातही योग्य मार्ग दाखवतात.",
        category = "संयम व विश्वास",
      ),
      SuvicharData(
        quote = "ध्येय साध्य करायचे असेल तर नुसत्या विचारांपेक्षा सातत्यपूर्ण कृतीला अधिक महत्त्व द्या.",
        category = "ध्येय व कर्म",
      ),
      SuvicharData(
        quote = "ज्यांच्याकडे संयम आणि कष्ट करण्याची तयारी आहे, त्यांना यशापासून कोणीही रोखू शकत नाही.",
        category = "कष्ट व जिद्द",
      ),
      SuvicharData(
        quote = "आयुष्यात प्रत्येक नवीन दिवस एक नवी संधी घेऊन येतो; फक्त दृष्टिकोन नेहमी सकारात्मक ठेवा.",
        category = "नवी उमेद",
      ),
      SuvicharData(
        quote = "दुसऱ्यांच्या चेहऱ्यावर हसू आणण्यात जो खरा आनंद आहे, तो जगातील कोणत्याही संपत्तीत नाही.",
        category = "सेवा व आनंद",
      ),
      SuvicharData(
        quote = "संकटे ही माणसाला हरवण्यासाठी नव्हे, तर त्याच्यातील सुप्त ताकद जागवण्यासाठी येतात.",
        category = "आत्मविश्वास",
      ),
      SuvicharData(
        quote = "कष्टाशिवाय मिळणारे यश क्षणभंगुर असते; प्रामाणिक परिश्रमांना जीवनात दुसरा पर्याय नाही.",
        category = "परिश्रम",
      ),
      SuvicharData(
        quote = "प्रत्येक अपयश हे यशाच्या मार्गावरील एक मोलाचा धडा असते, त्यातून शिका आणि पुढे चला.",
        category = "प्रयत्न",
      ),
      SuvicharData(
        quote = "शांत मन, निरोगी शरीर आणि समाधानी वृत्ती हीच जीवनातील सर्वात मोठी खरी संपत्ती आहे.",
        category = "आरोग्य व समाधान",
      ),
      SuvicharData(
        quote = "नात्यांमध्ये गोडवा टिकवण्यासाठी शब्दांपेक्षा भावना आणि आदर जास्त महत्त्वाचा असतो.",
        category = "नातेसंबंध",
      ),
      SuvicharData(
        quote = "कठीण काळात घेतलेले योग्य निर्णय माणसाचे संपूर्ण भविष्य उज्वल बनवतात.",
        category = "निर्णयक्षमता",
      ),
      SuvicharData(
        quote = "स्वतःवर विश्वास ठेवा, कारण तुम्ही जे ठरवाल ते प्रामाणिक कष्टाने नक्की पूर्ण करू शकता.",
        category = "स्वाभिमान",
      ),
      SuvicharData(
        quote = "चांगले विचार आणि चांगल्या सवयी माणसाला संकटसमयी सुद्धा योग्य दिशा दाखवतात.",
        category = "सद्विचार",
      ),
    )

  private val hindiThoughts =
    listOf(
      SuvicharData(
        quote = "सत्कर्म, ईमानदार प्रयास और सकारात्मक सोच ही सच्चे सुख और शांति की कुंजी हैं।",
        category = "सकारात्मक जीवन",
      ),
      SuvicharData(
        quote = "सच्चे ज्ञान का उपयोग दूसरों की भलाई करने और स्वभाव में विनम्रता रखने के लिए होता है।",
        category = "ज्ञान और विनम्रता",
      ),
      SuvicharData(
        quote = "सुबह की ताज़ा शुरुआत और समय का सही प्रबंधन जीवन में हर काम को सफल बनाता है।",
        category = "समय प्रबंधन",
      ),
      SuvicharData(
        quote = "विश्वास और धैर्य इंसान को कठिन से कठिन परिस्थिति में भी सही रास्ता दिखाते हैं।",
        category = "धैर्य व विश्वास",
      ),
      SuvicharData(
        quote = "यदि लक्ष्य बड़ा हो तो केवल सोचने से कुछ नहीं होगा, निरंतर कर्म को प्राथमिकता दें।",
        category = "कर्मयोग",
      ),
      SuvicharData(
        quote = "जिसके पास धैर्य और सच्ची मेहनत का संबल है, उसे दुनिया की कोई शक्ति हरा नहीं सकती।",
        category = "मेहनत व संकल्प",
      ),
      SuvicharData(
        quote = "हर नया सवेरा जीवन में एक नया अवसर लेकर आता है, आशावादी रहकर आगे बढ़ें।",
        category = "नई शुरुआत",
      ),
      SuvicharData(
        quote = "दूसरों के काम आने और उनके चेहरे पर मुस्कान लाने में ही जीवन की सच्ची सार्थकता है।",
        category = "परोपकार",
      ),
      SuvicharData(
        quote = "मुसीबतें इंसान को तोड़ने नहीं, बल्कि उसकी आंतरिक शक्ति को निखारने आती हैं।",
        category = "आत्मविश्वास",
      ),
      SuvicharData(
        quote = "कड़ी मेहनत का कोई विकल्प नहीं होता, सच्ची लगन से किया गया प्रयास कभी व्यर्थ नहीं जाता।",
        category = "परिश्रम",
      ),
      SuvicharData(
        quote = "हर असफलता सफलता की राह की एक महत्वपूर्ण सीख है, हिम्मत हारने के बजाय सीखें।",
        category = "प्रयास",
      ),
      SuvicharData(
        quote = "शांत मन, स्वस्थ काया और संतोषी स्वभाव ही जीवन की सबसे अनमोल धरोहर हैं।",
        category = "स्वास्थ्य व संतोष",
      ),
      SuvicharData(
        quote = "रिश्तों में मिठास बनाए रखने के लिए सही शब्द और आपसी सम्मान सबसे महत्वपूर्ण हैं।",
        category = "सद्भाव",
      ),
      SuvicharData(
        quote = "कठिन समय में लिया गया सही फैसला इंसान के आने वाले कल को सुनहरा बना देता है।",
        category = "दूरदर्शिता",
      ),
      SuvicharData(
        quote = "खुद पर भरोसा रखें, जो सपने आप सच्ची मेहनत से सींचते हैं वे ज़रूर पूरे होते हैं।",
        category = "आत्मबल",
      ),
      SuvicharData(
        quote = "सद्विचार और अच्छी आदतें जीवन के हर मोड़ पर सही मार्गदर्शन करती हैं।",
        category = "सद्विचार",
      ),
    )

  private val englishThoughts =
    listOf(
      SuvicharData(
        quote = "Righteous actions, honest dedication, and positive thoughts are the true keys to lasting happiness.",
        category = "Positive Life",
      ),
      SuvicharData(
        quote = "The highest purpose of knowledge is humility, empathy, and helping others grow.",
        category = "Wisdom & Humility",
      ),
      SuvicharData(
        quote = "A purposeful morning start and mindful time management guarantee daily success.",
        category = "Time Discipline",
      ),
      SuvicharData(
        quote = "Faith and patience guide you gently through life's most testing storms.",
        category = "Patience & Faith",
      ),
      SuvicharData(
        quote = "To turn dreams into reality, value disciplined daily execution above mere wishes.",
        category = "Focus & Action",
      ),
      SuvicharData(
        quote = "Those who possess genuine patience and resilience can never be held back from greatness.",
        category = "Resilience",
      ),
      SuvicharData(
        quote = "Every new sunrise brings a clean slate and fresh opportunities; greet it with optimism.",
        category = "Fresh Start",
      ),
      SuvicharData(
        quote = "The greatest wealth in the world is the ability to bring comfort and joy to another person.",
        category = "Kindness",
      ),
      SuvicharData(
        quote = "Obstacles arrive not to obstruct our journey, but to reveal our hidden inner strength.",
        category = "Inner Strength",
      ),
      SuvicharData(
        quote = "There is no substitute for authentic hard work; dedication always leaves an inspiring legacy.",
        category = "Dedication",
      ),
      SuvicharData(
        quote = "Every setback holds a profound lesson; learn, recalibrate, and keep marching forward.",
        category = "Perseverance",
      ),
      SuvicharData(
        quote = "A peaceful mind, a healthy body, and a grateful heart are life's most precious blessings.",
        category = "Peace & Gratitude",
      ),
      SuvicharData(
        quote = "In every relationship, mutual respect and gentle understanding speak louder than any words.",
        category = "Relationships",
      ),
      SuvicharData(
        quote = "Thoughtful choices made during difficult moments define a bright and noble future.",
        category = "Wise Choices",
      ),
      SuvicharData(
        quote = "Believe in your unique potential; what you build with integrity and grit will endure.",
        category = "Self-Belief",
      ),
      SuvicharData(
        quote = "Good habits and noble thoughts will naturally light up the path ahead through any darkness.",
        category = "Noble Thoughts",
      ),
    )

  fun getThoughtForDate(dateMillis: Long, language: AppLanguage, offset: Int = 0): SuvicharData {
    val list =
      when (language) {
        AppLanguage.MARATHI -> marathiThoughts
        AppLanguage.HINDI -> hindiThoughts
        AppLanguage.ENGLISH -> englishThoughts
      }
    val daySeed = (dateMillis / (24L * 60 * 60 * 1000L)).toInt()
    val index = Math.floorMod(daySeed + offset, list.size)
    return list[index]
  }
}

@Composable
fun DailySuvicharCard(
  dateMillis: Long,
  language: AppLanguage,
  strings: UiStrings,
  onListenSuvichar: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val manualOffsetState = androidx.compose.runtime.saveable.rememberSaveable(dateMillis) {
    androidx.compose.runtime.mutableIntStateOf(0)
  }
  val manualOffset = manualOffsetState.intValue

  val suvichar = remember(dateMillis, language, manualOffset) {
    DailySuvicharProvider.getThoughtForDate(dateMillis, language, manualOffset)
  }

  val formattedDate =
    remember(dateMillis, language) {
      val locale =
        when (language) {
          AppLanguage.MARATHI -> Locale("mr", "IN")
          AppLanguage.HINDI -> Locale("hi", "IN")
          AppLanguage.ENGLISH -> Locale.ENGLISH
        }
      SimpleDateFormat("d MMMM yyyy", locale).format(Date(dateMillis))
    }

  val cardBackgroundBrush =
    Brush.verticalGradient(
      colors =
        if (isDark) {
          listOf(
            HeroStartDark.copy(alpha = 0.55f),
            HeroMidDark.copy(alpha = 0.35f),
            MaterialTheme.colorScheme.surface,
          )
        } else {
          listOf(
            Color(0xFFFFFDF8),
            Color(0xFFFFF5EB),
            MaterialTheme.colorScheme.surface,
          )
        }
    )

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.5.dp, AmberAccent.copy(alpha = 0.6f)),
    shadowElevation = 4.dp,
    modifier = modifier.fillMaxWidth().testTag("daily_suvichar_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().background(cardBackgroundBrush).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Top Row: Glowing Amber Badge, Title, Category Pill, and Action Buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier =
              Modifier.size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(CoralAccentStart, AmberAccent))),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = strings.dailySuvicharTitle,
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
          }

          Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
              text = strings.dailySuvicharTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            ) {
              Text(
                text = "${suvichar.category} • $formattedDate",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        // Action Buttons: Next Thought, Listen & Copy
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          // Next Thought Button
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
            modifier =
              Modifier.clip(CircleShape)
                .clickable { manualOffsetState.intValue++ }
                .minimumInteractiveComponentSize()
                .testTag("next_suvichar_button"),
          ) {
            Box(
              modifier = Modifier.size(36.dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = strings.suvicharNextBtn,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(19.dp),
              )
            }
          }

          // Listen Voice Button
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier =
              Modifier.clip(CircleShape)
                .clickable {
                  val spokenText = "${strings.dailySuvicharTitle}. ${suvichar.quote}"
                  onListenSuvichar(spokenText)
                }
                .minimumInteractiveComponentSize()
                .testTag("listen_suvichar_button"),
          ) {
            Box(
              modifier = Modifier.size(36.dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = strings.suvicharListenBtn,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp),
              )
            }
          }

          // Copy Button
          IconButton(
            onClick = {
              val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
              val clip = ClipData.newPlainText("Daily Suvichar", suvichar.quote)
              clipboard?.setPrimaryClip(clip)
              Toast.makeText(context, strings.suvicharCopiedMsg, Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("copy_suvichar_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = strings.suvicharCopiedMsg,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      // Inspirational Quote Text in Warm Parchment Box
      Surface(
        shape = RoundedCornerShape(14.dp),
        color =
          if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
          else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "“${suvichar.quote}”",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 24.sp,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "— ${suvichar.category}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = AmberAccent,
            )
            androidx.compose.material3.TextButton(
              onClick = { manualOffsetState.intValue++ },
              contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 0.dp),
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text(
                text = "${strings.suvicharNextBtn} ➔",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
              )
            }
          }
        }
      }
    }
  }
}
