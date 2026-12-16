package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.HeroEndDark
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroMidDark
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartDark
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.RubyPrimary
import kotlinx.coroutines.delay

private val SplashCtaBrush = Brush.linearGradient(listOf(CoralAccentStart, CoralAccentEnd))

@Composable
fun SplashIntroScreen(
  language: AppLanguage = AppLanguage.MARATHI,
  onFinished: () -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val strings = AppStrings.forLanguage(language)
  val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.smaran_intro))
  val progress by
    animateLottieCompositionAsState(
      composition = composition,
      iterations = 1,
      speed = 1.0f,
    )

  var showContent by remember { mutableStateOf(false) }
  var logoStyle by remember { mutableStateOf(SwarVelColorStyle.SPECTRUM) }
  var finished by remember { mutableStateOf(false) }

  fun finishOnce() {
    if (!finished) {
      finished = true
      onFinished()
    }
  }

  LaunchedEffect(Unit) {
    delay(160L)
    showContent = true
    repeat(3) {
      delay(650L)
      logoStyle = logoStyle.next()
    }
    delay(450L)
    finishOnce()
  }

  LaunchedEffect(composition, progress) {
    if (composition != null && progress >= 0.99f) {
      delay(420L)
      finishOnce()
    }
  }

  val splashBrush =
    remember(isDark) {
      Brush.verticalGradient(
        colors =
          if (isDark) listOf(HeroStartDark, HeroMidDark, HeroEndDark)
          else listOf(HeroStartLight, HeroMidLight, HeroEndLight)
      )
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(brush = splashBrush)
        .systemBarsPadding()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = ::finishOnce,
        )
        .testTag("lottie_splash_screen"),
  ) {
    // Minimal top-right enter arrow matching Screen 1
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.End,
    ) {
      IconButton(
        onClick = ::finishOnce,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = strings.enterAppBtn,
          tint = Color.White.copy(alpha = 0.85f),
        )
      }
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 420.dp)
          .align(Alignment.Center)
          .padding(horizontal = 36.dp),
    ) {
      // Clean centered emblem without bulky ring cage (Screen 1 Archetype)
      LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = Modifier.size(152.dp),
      )

      Spacer(modifier = Modifier.height(10.dp))

      AnimatedVisibility(
        visible = showContent,
        enter =
          fadeIn(tween(420)) +
            slideInVertically(animationSpec = tween(420), initialOffsetY = { it / 4 }),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          SwarVelBrandBadge(
            colorStyle = logoStyle,
            onDarkOrHeroBackground = true,
            fontSize = 34.sp,
            emblemSize = 38.dp,
            showPillBackdrop = true,
            onClick = { logoStyle = logoStyle.next() },
            modifier = Modifier.testTag("splash_swarvel_logo"),
          )
          Spacer(modifier = Modifier.height(8.dp))
          SwarVelColorPaletteSelector(
            selectedStyle = logoStyle,
            onDarkOrHeroBackground = true,
            onSelectStyle = { logoStyle = it },
          )
          Spacer(modifier = Modifier.height(8.dp))
          if (strings.appTitle != "SwarVel") {
            Text(
              text = strings.appTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
          }
          Text(
            text = strings.appSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
          )

          Spacer(modifier = Modifier.height(32.dp))

          // Stacked Coral & White Pill Buttons matching Screen 1
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color.Transparent,
            shadowElevation = 6.dp,
            modifier =
              Modifier.width(210.dp)
                .height(46.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(SplashCtaBrush)
                .clickable(onClick = ::finishOnce)
                .minimumInteractiveComponentSize()
                .testTag("splash_enter_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = strings.enterAppBtn,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color.White,
            shadowElevation = 4.dp,
            modifier =
              Modifier.width(210.dp)
                .height(46.dp)
                .clip(RoundedCornerShape(999.dp))
                .clickable(onClick = ::finishOnce),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = "मराठी • हिंदी • English",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = RubyPrimary,
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = strings.developerName,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.72f),
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}
