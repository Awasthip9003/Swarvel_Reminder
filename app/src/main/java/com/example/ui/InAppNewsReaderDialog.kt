package com.example.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill
import com.example.ui.theme.rememberThreeDHeroBrush
import com.example.ui.theme.threeDTopGloss
import java.net.URI
import java.util.Locale

data class InAppArticleRequest(
  val title: String,
  val source: String,
  val summary: String,
  val url: String,
  val canAddReminder: Boolean = true,
)

internal object InAppUrlValidator {
  fun sanitizeArticleUrl(rawUrl: String): String? {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return null
    val parsed = runCatching { URI(trimmed) }.getOrNull() ?: return null
    val scheme = parsed.scheme?.lowercase(Locale.US) ?: return null
    if (scheme != "https" && scheme != "http") return null
    val host = parsed.host?.lowercase(Locale.US)?.trim().orEmpty()
    if (host.isEmpty() || isDisallowedPrivateHost(host)) return null
    return if (scheme == "http") {
      "https://" + trimmed.substring(7)
    } else {
      trimmed
    }
  }

  private fun isDisallowedPrivateHost(host: String): Boolean {
    if (host == "localhost" || host == "::1" || host == "[::1]") return true
    if (host.endsWith(".local")) return true
    if (
      host.startsWith("127.") ||
        host.startsWith("10.") ||
        host.startsWith("169.254.") ||
        host.startsWith("0.") ||
        host.startsWith("192.168.")
    ) {
      return true
    }
    if (host.startsWith("172.")) {
      val secondOctet = host.removePrefix("172.").substringBefore('.').toIntOrNull()
      if (secondOctet != null && secondOctet in 16..31) return true
    }
    return false
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppNewsReaderDialog(
  article: InAppArticleRequest,
  strings: UiStrings,
  isOnline: Boolean,
  isSpeaking: Boolean,
  onListen: () -> Unit,
  onListenFullWithSpeed: (String, Float) -> Unit = { _, _ -> onListen() },
  onStopSpeaking: () -> Unit,
  onAddReminder: (() -> Unit)?,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val heroBrush = rememberThreeDHeroBrush()
  val safeUrl = remember(article.url) { InAppUrlValidator.sanitizeArticleUrl(article.url) }

  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var loadProgress by remember { mutableIntStateOf(0) }
  var isLoading by remember { mutableStateOf(safeUrl != null && isOnline) }
  var hasLoadError by remember { mutableStateOf(false) }
  var displayTitle by remember(article.title) { mutableStateOf(article.title) }
  var selectedSpeed by remember { mutableStateOf(1.0f) }
  val speedOptions = remember { listOf(0.75f, 1.0f, 1.25f, 1.5f) }

  val fallbackSpeechText =
    remember(article.title, article.summary) {
      if (article.summary.isNotBlank()) "${article.title}. ${article.summary}" else article.title
    }

  fun readFullArticleAloud(speed: Float) {
    val wv = webViewRef
    if (wv != null && safeUrl != null && isOnline && !hasLoadError) {
      val js =
        "(function(){try{var els=document.querySelectorAll('article p, main p, p');var out=[];for(var i=0;i<els.length;i++){var t=(els[i].innerText||'').trim();if(t.length>25){out.push(t);}}var txt=out.join(' ').slice(0,3500);if(txt.length>80)return txt;return (document.body&&document.body.innerText||'').trim().slice(0,3500);}catch(e){return '';}})();"
      runCatching {
          wv.evaluateJavascript(js) { rawResult ->
            val decoded =
              runCatching {
                  if (rawResult.isNullOrBlank() || rawResult == "null") {
                    ""
                  } else {
                    org.json.JSONTokener(rawResult).nextValue()?.toString().orEmpty().trim()
                  }
                }
                .getOrDefault("")
            val toSpeak =
              if (decoded.length >= 80) "${article.title}. $decoded" else fallbackSpeechText
            onListenFullWithSpeed(toSpeak, speed)
          }
        }
        .onFailure { onListenFullWithSpeed(fallbackSpeechText, speed) }
    } else {
      onListenFullWithSpeed(fallbackSpeechText, speed)
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    BackHandler(enabled = true) {
      val wv = webViewRef
      if (wv != null && wv.canGoBack() && !hasLoadError) {
        wv.goBack()
      } else {
        onDismiss()
      }
    }

    Surface(
      modifier = Modifier.fillMaxSize().testTag("in_app_news_reader_dialog"),
      color = MaterialTheme.colorScheme.background,
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Branded Top Reader Bar
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .background(heroBrush)
              .threeDTopGloss(cornerRadius = 0.dp, topAlpha = 0.16f)
              .padding(horizontal = 6.dp, vertical = 8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            IconButton(
              onClick = {
                val wv = webViewRef
                if (wv != null && wv.canGoBack() && !hasLoadError) {
                  wv.goBack()
                } else {
                  onDismiss()
                }
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("reader_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = strings.newsReaderBackDesc,
                tint = Color.White,
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (article.source.isNotBlank()) {
                Text(
                  text = article.source,
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.86f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            IconButton(
              onClick = { if (isSpeaking) onStopSpeaking() else readFullArticleAloud(selectedSpeed) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("reader_listen_button"),
            ) {
              Icon(
                imageVector =
                  if (isSpeaking) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription =
                  if (isSpeaking) strings.stopVoiceBtn else strings.readerListenFullBtn,
                tint = Color.White,
              )
            }

            if (article.canAddReminder && onAddReminder != null) {
              IconButton(
                onClick = onAddReminder,
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("reader_remind_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AddAlarm,
                  contentDescription = strings.newsRemindBtn,
                  tint = Color.White,
                )
              }
            }

            if (safeUrl != null) {
              IconButton(
                onClick = {
                  hasLoadError = false
                  isLoading = true
                  loadProgress = 10
                  val wv = webViewRef
                  if (wv != null) {
                    if (wv.url.isNullOrBlank()) wv.loadUrl(safeUrl) else wv.reload()
                  }
                },
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("reader_refresh_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Refresh,
                  contentDescription = strings.newsRefreshDesc,
                  tint = Color.White,
                )
              }

              IconButton(
                onClick = {
                  runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                  }
                },
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("reader_open_external_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                  contentDescription = strings.newsReaderOpenExternalDesc,
                  tint = Color.White,
                )
              }
            }
          }
        }

        // Audio Listen & Playback Speed Bar
        Surface(
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 1.dp,
          modifier = Modifier.fillMaxWidth().testTag("reader_audio_bar"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ThreeDSoftPill(
              onClick = { if (isSpeaking) onStopSpeaking() else readFullArticleAloud(selectedSpeed) },
              selected = isSpeaking,
              accentColor = CoralAccentStart,
              modifier = Modifier.testTag("reader_audio_play_pill"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector =
                    if (isSpeaking) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                  contentDescription = null,
                  tint = if (isSpeaking) Color.White else MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = if (isSpeaking) strings.stopVoiceBtn else strings.readerListenFullBtn,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (isSpeaking) Color.White else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                )
              }
            }

            Spacer(Modifier.weight(1f))

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              speedOptions.forEach { rate ->
                val isSelected = selectedSpeed == rate
                val label =
                  when (rate) {
                    0.75f -> "0.75x"
                    1.0f -> "1x"
                    1.25f -> "1.25x"
                    else -> "1.5x"
                  }
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color =
                    if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                  onClick = {
                    selectedSpeed = rate
                    if (isSpeaking) {
                      readFullArticleAloud(rate)
                    }
                  },
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .testTag("reader_speed_${label.replace(".", "_")}"),
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color =
                      if (isSelected) MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                  )
                }
              }
            }
          }
        }

        if (safeUrl != null && isOnline && !hasLoadError && (isLoading || loadProgress in 1..99)) {
          LinearProgressIndicator(
            progress = { (loadProgress / 100f).coerceIn(0.08f, 1f) },
            modifier = Modifier.fillMaxWidth().height(3.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
          )
        }

        // Main Reader Content Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          if (safeUrl == null || !isOnline || hasLoadError) {
            // Native Offline / Error Summary Reader Card
            Column(
              modifier =
                Modifier.fillMaxSize()
                  .verticalScroll(rememberScrollState())
                  .padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              ThreeDCardSurface(
                shape = RoundedCornerShape(22.dp),
                accentColor = MaterialTheme.colorScheme.primary,
                highlighted = true,
                elevation = 6.dp,
                modifier = Modifier.fillMaxWidth().testTag("reader_fallback_card"),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(18.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    ThreeDIconOrb(
                      orbSize = 38.dp,
                      cornerRadius = 12.dp,
                      topColor = Azure3DTop,
                      bottomColor = Azure3DDeep,
                      ledgeColor = HeroStartLight,
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Newspaper,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp),
                      )
                    }
                    if (article.source.isNotBlank()) {
                      Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                      ) {
                        Text(
                          text = article.source,
                          style = MaterialTheme.typography.labelMedium,
                          fontWeight = FontWeight.Bold,
                          color = MaterialTheme.colorScheme.onSecondaryContainer,
                          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                      }
                    }
                  }

                  Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )

                  if (article.summary.isNotBlank()) {
                    Text(
                      text = article.summary,
                      style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }

                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                  ) {
                    Text(
                      text = strings.newsReaderOfflineFallbackMsg,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.fillMaxWidth().padding(12.dp),
                    )
                  }

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    if (safeUrl != null) {
                      ThreeDPushSurface(
                        onClick = {
                          hasLoadError = false
                          isLoading = true
                          loadProgress = 10
                        },
                        shape = RoundedCornerShape(14.dp),
                        cornerRadius = 14.dp,
                        topColor = Azure3DTop,
                        midColor = Azure3DMid,
                        deepColor = Azure3DDeep,
                        ledgeColor = HeroStartLight,
                        modifier = Modifier.testTag("reader_retry_btn"),
                      ) {
                        Text(
                          text = strings.retryBtn,
                          style = MaterialTheme.typography.labelLarge,
                          fontWeight = FontWeight.Bold,
                          color = Color.White,
                          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                      }
                    }

                    ThreeDSoftPill(
                      onClick = {
                        if (isSpeaking) onStopSpeaking() else readFullArticleAloud(selectedSpeed)
                      },
                      selected = false,
                      accentColor = CoralAccentStart,
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Icon(
                          imageVector =
                            if (isSpeaking) Icons.Rounded.StopCircle
                            else Icons.AutoMirrored.Rounded.VolumeUp,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.onSurface,
                          modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                          text = if (isSpeaking) strings.stopVoiceBtn else strings.announceNow,
                          style = MaterialTheme.typography.labelLarge,
                          fontWeight = FontWeight.Bold,
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                      }
                    }
                  }
                }
              }
            }
          } else {
            AndroidView(
              modifier = Modifier.fillMaxSize().testTag("reader_webview"),
              factory = { ctx ->
                WebView(ctx).apply {
                  settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    setSupportZoom(true)
                    builtInZoomControls = true
                    displayZoomControls = false
                    allowFileAccess = false
                    allowContentAccess = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    userAgentString =
                      "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36"
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                      isAlgorithmicDarkeningAllowed = isDark
                    }
                  }
                  webChromeClient =
                    object : WebChromeClient() {
                      override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        loadProgress = newProgress
                        if (newProgress >= 100) {
                          isLoading = false
                        }
                      }

                      override fun onReceivedTitle(view: WebView?, title: String?) {
                        val cleaned = title?.trim().orEmpty()
                        if (
                          cleaned.isNotBlank() &&
                            !cleaned.startsWith("http", ignoreCase = true) &&
                            !cleaned.equals("Google News", ignoreCase = true)
                        ) {
                          displayTitle = cleaned
                        }
                      }
                    }
                  webViewClient =
                    object : WebViewClient() {
                      override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?,
                      ): Boolean {
                        val target = request?.url?.toString().orEmpty()
                        val sanitized = InAppUrlValidator.sanitizeArticleUrl(target)
                        if (sanitized == null) {
                          // Block unsafe or external schemes (intent:, javascript:, file:, localhost)
                          return true
                        }
                        if (sanitized != target) {
                          view?.loadUrl(sanitized)
                          return true
                        }
                        return false
                      }

                      override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        isLoading = true
                      }

                      override fun onPageFinished(view: WebView?, url: String?) {
                        isLoading = false
                      }

                      override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?,
                      ) {
                        if (request?.isForMainFrame == true) {
                          isLoading = false
                          hasLoadError = true
                        }
                      }
                    }
                  webViewRef = this
                  loadUrl(safeUrl)
                }
              },
              update = { wv ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                  wv.settings.isAlgorithmicDarkeningAllowed = isDark
                }
              },
              onRelease = { wv ->
                wv.stopLoading()
                wv.destroy()
                if (webViewRef === wv) {
                  webViewRef = null
                }
              },
            )

            // Non-blocking loading pill until page starts painting
            if (isLoading && loadProgress < 35) {
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                shadowElevation = 6.dp,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 14.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                  )
                  Text(
                    text = strings.newsReaderLoadingLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
