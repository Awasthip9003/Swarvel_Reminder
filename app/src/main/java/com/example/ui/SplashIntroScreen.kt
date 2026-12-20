package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.threeDAuraBackdrop
import kotlinx.coroutines.delay

@Composable
fun SplashIntroScreen(
  language: AppLanguage = AppLanguage.MARATHI,
  onFinished: () -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val strings = AppStrings.forLanguage(language)

  var emblemVisible by remember { mutableStateOf(false) }
  var textVisible by remember { mutableStateOf(false) }
  var loadingTarget by remember { mutableStateOf(0f) }
  var finished by remember { mutableStateOf(false) }

  fun finishOnce() {
    if (!finished) {
      finished = true
      onFinished()
    }
  }

  val emblemScale by
    animateFloatAsState(
      targetValue = if (emblemVisible) 1f else 0.72f,
      animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
      label = "splash_emblem_scale",
    )

  val smoothBarProgress by
    animateFloatAsState(
      targetValue = loadingTarget,
      animationSpec = tween(durationMillis = 1950, easing = FastOutSlowInEasing),
      label = "splash_bar_progress",
    )

  val pulseTransition = rememberInfiniteTransition(label = "splash_ripple_pulse")
  val ripplePhase by
    pulseTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2200, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "splash_ripple_phase",
    )

  val spinTransition = rememberInfiniteTransition(label = "splash_damaru_spin")
  val damaruRotation by
    spinTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 3600, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "splash_damaru_rotation",
    )

  LaunchedEffect(Unit) {
    emblemVisible = true
    loadingTarget = 1f
    delay(180L)
    textVisible = true
    delay(2350L)
    finishOnce()
  }

  val ringBrush =
    remember { Brush.linearGradient(listOf(HeroStartLight, HeroMidLight, HeroEndLight)) }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .threeDAuraBackdrop(isDark = isDark)
        .systemBarsPadding()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = ::finishOnce,
        )
        .testTag("lottie_splash_screen"),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Main Centered Brand Showcase
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
          modifier = Modifier.widthIn(max = 380.dp),
        ) {
          // Animated Damaru Medallion with Gentle Left-Right Sway & Soundwave Halo
          Box(
            modifier = Modifier.size(236.dp).scale(emblemScale),
            contentAlignment = Alignment.Center,
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val center = Offset(size.width / 2f, size.height / 2f)
              val maxRadius = size.minDimension * 0.49f
              val minRadius = size.minDimension * 0.34f
              for (i in 0 until 2) {
                val p = (ripplePhase + i * 0.5f) % 1f
                val radius = minRadius + (maxRadius - minRadius) * p
                val alpha = (1f - p) * if (isDark) 0.34f else 0.26f
                val ringColor = if (i == 0) AmberAccent else HeroMidLight
                drawCircle(
                  color = ringColor.copy(alpha = alpha),
                  radius = radius,
                  center = center,
                  style = Stroke(width = 2.dp.toPx()),
                )
              }
            }

            Surface(
              shape = CircleShape,
              color = Color.Transparent,
              border = BorderStroke(2.dp, ringBrush),
              modifier =
                Modifier.size(156.dp)
                  .graphicsLayer {
                    rotationZ = damaruRotation
                  }
                  .shadow(
                    elevation = 14.dp,
                    shape = CircleShape,
                    ambientColor = HeroEndLight.copy(alpha = 0.34f),
                    spotColor = HeroStartLight.copy(alpha = 0.38f),
                  )
                  .testTag("splash_damaru_emblem"),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_splash_damaru),
                contentDescription = strings.appTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          AnimatedVisibility(
            visible = textVisible,
            enter =
              fadeIn(tween(420)) +
                slideInVertically(animationSpec = tween(420), initialOffsetY = { it / 5 }),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              SwarVelBrandBadge(
                colorStyle = SwarVelColorStyle.SUNSET,
                onDarkOrHeroBackground = isDark,
                fontSize = 36.sp,
                emblemSize = 36.dp,
                showPillBackdrop = false,
                modifier = Modifier.testTag("splash_swarvel_logo"),
              )

              if (strings.appTitle != "SwarVel") {
                Text(
                  text = strings.appTitle,
                  style = MaterialTheme.typography.headlineSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = MaterialTheme.colorScheme.onBackground,
                  textAlign = TextAlign.Center,
                )
              }

              Text(
                text = strings.appSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 300.dp),
              )

              Spacer(modifier = Modifier.height(10.dp))

              // Sleek Animated Gradient Progress Track
              Box(
                modifier =
                  Modifier.width(156.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
              ) {
                Box(
                  modifier =
                    Modifier.fillMaxHeight()
                      .fillMaxWidth(fraction = smoothBarProgress.coerceIn(0.06f, 1f))
                      .clip(RoundedCornerShape(999.dp))
                      .background(ringBrush),
                )
              }
            }
          }
        }
      }

      // Anchored Footer with Single Clean CTA & Developer Credit
      AnimatedVisibility(
        visible = textVisible,
        enter = fadeIn(tween(460)),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxWidth().padding(bottom = 26.dp),
        ) {
          ThreeDPushSurface(
            onClick = ::finishOnce,
            topColor = HeroStartLight,
            midColor = HeroMidLight,
            deepColor = HeroEndLight,
            elevation = 5.dp,
            modifier = Modifier.widthIn(min = 196.dp).testTag("splash_enter_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 24.dp, vertical = 13.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = strings.enterAppBtn,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
              Spacer(Modifier.width(6.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = strings.enterAppBtn,
                tint = Color.White,
                modifier = Modifier.size(17.dp),
              )
            }
          }

          Text(
            text = strings.developerName,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}
