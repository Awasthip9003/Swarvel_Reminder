package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class SwarVelColorStyle(
  val lightPalette: List<Color>,
  val darkOrHeroPalette: List<Color>,
) {
  SPECTRUM(
    lightPalette =
      listOf(
        Color(0xFFD92D20), // S - Ruby Red
        Color(0xFFF97316), // w - Vibrant Orange
        Color(0xFFD97706), // a - Amber Gold
        Color(0xFF059669), // r - Emerald
        Color(0xFF0284C7), // V - Sky Blue
        Color(0xFF7C3AED), // e - Royal Violet
        Color(0xFFDB2777), // l - Rose Pink
      ),
    darkOrHeroPalette =
      listOf(
        Color(0xFFFF8A80), // S - Coral Glow
        Color(0xFFFFB74D), // w - Tangerine Glow
        Color(0xFFFFE57F), // a - Champagne Gold
        Color(0xFF69F0AE), // r - Mint Emerald
        Color(0xFF80D8FF), // V - Sky Cyan
        Color(0xFFB388FF), // e - Lavender Violet
        Color(0xFFFF80AB), // l - Neon Rose
      ),
  ),
  SUNSET(
    lightPalette =
      listOf(
        Color(0xFFB8291E),
        Color(0xFFDC2626),
        Color(0xFFEA580C),
        Color(0xFFD97706),
        Color(0xFFC2410C),
        Color(0xFFE11D48),
        Color(0xFF9A3412),
      ),
    darkOrHeroPalette =
      listOf(
        Color(0xFFFF8A65),
        Color(0xFFFFB74D),
        Color(0xFFFFD54F),
        Color(0xFFFF7043),
        Color(0xFFFFAB91),
        Color(0xFFFF80AB),
        Color(0xFFFFE082),
      ),
  ),
  PEACOCK(
    lightPalette =
      listOf(
        Color(0xFF047857),
        Color(0xFF0D9488),
        Color(0xFF0284C7),
        Color(0xFF2563EB),
        Color(0xFF4F46E5),
        Color(0xFF0891B2),
        Color(0xFF059669),
      ),
    darkOrHeroPalette =
      listOf(
        Color(0xFF6EE7B7),
        Color(0xFF5EEAD4),
        Color(0xFF7DD3FC),
        Color(0xFF93C5FD),
        Color(0xFFA5B4FC),
        Color(0xFF67E8F9),
        Color(0xFF34D399),
      ),
  ),
  ROYAL(
    lightPalette =
      listOf(
        Color(0xFF7C3AED),
        Color(0xFF9333EA),
        Color(0xFFC026D3),
        Color(0xFFDB2777),
        Color(0xFFE11D48),
        Color(0xFF6D28D9),
        Color(0xFFD97706),
      ),
    darkOrHeroPalette =
      listOf(
        Color(0xFFC4B5FD),
        Color(0xFFD8B4FE),
        Color(0xFFF0ABFC),
        Color(0xFFF9A8D4),
        Color(0xFFFDA4AF),
        Color(0xFFA78BFA),
        Color(0xFFFCD34D),
      ),
  ),
  SAFFRON(
    lightPalette =
      listOf(
        Color(0xFFEA580C),
        Color(0xFFF59E0B),
        Color(0xFFB45309),
        Color(0xFFDC2626),
        Color(0xFFD97706),
        Color(0xFFEAB308),
        Color(0xFFC2410C),
      ),
    darkOrHeroPalette =
      listOf(
        Color(0xFFFFB74D),
        Color(0xFFFFE082),
        Color(0xFFFFD54F),
        Color(0xFFFF8A65),
        Color(0xFFFCD34D),
        Color(0xFFFDE68A),
        Color(0xFFFFAB40),
      ),
  );

  fun next(): SwarVelColorStyle {
    val all = entries
    return all[(ordinal + 1) % all.size]
  }
}

@Composable
fun SwarVelWaveEmblem(
  colorStyle: SwarVelColorStyle = SwarVelColorStyle.SPECTRUM,
  onDarkOrHeroBackground: Boolean = false,
  size: Dp = 28.dp,
  modifier: Modifier = Modifier,
) {
  val rawPalette = if (onDarkOrHeroBackground) colorStyle.darkOrHeroPalette else colorStyle.lightPalette
  val c0 by animateColorAsState(rawPalette[0], tween(360), label = "wave_c0")
  val c1 by animateColorAsState(rawPalette[2], tween(360), label = "wave_c1")
  val c2 by animateColorAsState(rawPalette[3], tween(360), label = "wave_c2")
  val c3 by animateColorAsState(rawPalette[4], tween(360), label = "wave_c3")
  val c4 by animateColorAsState(rawPalette[6], tween(360), label = "wave_c4")

  Box(
    modifier =
      modifier
        .size(size)
        .clip(RoundedCornerShape(size * 0.32f))
        .background(
          if (onDarkOrHeroBackground) Color.White.copy(alpha = 0.16f)
          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
        ),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(size * 0.68f)) {
      val barColors = listOf(c0, c1, c2, c3, c4)
      val barFractions = listOf(0.45f, 0.78f, 1.0f, 0.72f, 0.48f)
      val count = barColors.size
      val spacing = this.size.width * 0.1f
      val totalSpacing = spacing * (count - 1)
      val barWidth = (this.size.width - totalSpacing) / count
      val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

      for (i in 0 until count) {
        val barHeight = this.size.height * barFractions[i]
        val left = i * (barWidth + spacing)
        val top = (this.size.height - barHeight) / 2f
        drawRoundRect(
          color = barColors[i],
          topLeft = Offset(left, top),
          size = Size(barWidth, barHeight),
          cornerRadius = radius,
        )
      }
    }
  }
}

@Composable
fun SwarVelMultiColorText(
  colorStyle: SwarVelColorStyle = SwarVelColorStyle.SPECTRUM,
  onDarkOrHeroBackground: Boolean = false,
  fontSize: TextUnit = 20.sp,
  fontWeight: FontWeight = FontWeight.ExtraBold,
  modifier: Modifier = Modifier,
) {
  val palette = if (onDarkOrHeroBackground) colorStyle.darkOrHeroPalette else colorStyle.lightPalette
  val word = "SwarVel"
  val animatedColors =
    word.indices.map { idx ->
      val animated by
        animateColorAsState(
          targetValue = palette[idx % palette.size],
          animationSpec = tween(380),
          label = "logo_char_$idx",
        )
      animated
    }

  val annotated =
    buildAnnotatedString {
      word.forEachIndexed { idx, ch ->
        withStyle(
          SpanStyle(
            color = animatedColors[idx],
            fontWeight = fontWeight,
            fontSize = fontSize,
            shadow =
              if (onDarkOrHeroBackground) {
                Shadow(
                  color = Color.Black.copy(alpha = 0.35f),
                  offset = Offset(0f, 2f),
                  blurRadius = 6f,
                )
              } else {
                null
              },
          )
        ) {
          append(ch)
        }
      }
    }

  Text(
    text = annotated,
    style = TextStyle(fontSize = fontSize, fontWeight = fontWeight, letterSpacing = 0.4.sp),
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
    modifier = modifier,
  )
}

@Composable
fun SwarVelBrandBadge(
  colorStyle: SwarVelColorStyle = SwarVelColorStyle.SPECTRUM,
  onDarkOrHeroBackground: Boolean = false,
  fontSize: TextUnit = 18.sp,
  emblemSize: Dp = 26.dp,
  showPillBackdrop: Boolean = false,
  onClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val content: @Composable () -> Unit = {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(7.dp),
      modifier =
        if (showPillBackdrop) Modifier.padding(horizontal = 10.dp, vertical = 5.dp) else Modifier,
    ) {
      SwarVelWaveEmblem(
        colorStyle = colorStyle,
        onDarkOrHeroBackground = onDarkOrHeroBackground,
        size = emblemSize,
      )
      SwarVelMultiColorText(
        colorStyle = colorStyle,
        onDarkOrHeroBackground = onDarkOrHeroBackground,
        fontSize = fontSize,
      )
    }
  }

  if (showPillBackdrop) {
    Surface(
      shape = RoundedCornerShape(999.dp),
      color =
        if (onDarkOrHeroBackground) Color.Black.copy(alpha = 0.24f)
        else MaterialTheme.colorScheme.surface,
      border =
        BorderStroke(
          1.dp,
          if (onDarkOrHeroBackground) Color.White.copy(alpha = 0.28f)
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        ),
      modifier =
        modifier
          .clip(RoundedCornerShape(999.dp))
          .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
      content()
    }
  } else {
    Box(
      modifier =
        modifier
          .clip(RoundedCornerShape(10.dp))
          .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
      content()
    }
  }
}

@Composable
fun SwarVelColorPaletteSelector(
  selectedStyle: SwarVelColorStyle,
  onDarkOrHeroBackground: Boolean = false,
  onSelectStyle: (SwarVelColorStyle) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    SwarVelColorStyle.entries.forEach { style ->
      val selected = style == selectedStyle
      val palette = if (onDarkOrHeroBackground) style.darkOrHeroPalette else style.lightPalette
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable { onSelectStyle(style) }
            .testTag("swarvel_color_${style.name.lowercase()}"),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = CircleShape,
          color = Color.Transparent,
          border =
            BorderStroke(
              width = if (selected) 2.5.dp else 1.dp,
              color =
                when {
                  selected && onDarkOrHeroBackground -> Color.White
                  selected -> MaterialTheme.colorScheme.onSurface
                  onDarkOrHeroBackground -> Color.White.copy(alpha = 0.4f)
                  else -> MaterialTheme.colorScheme.outline
                },
            ),
          modifier = Modifier.size(if (selected) 28.dp else 22.dp),
        ) {
          Box(
            modifier =
              Modifier.clip(CircleShape)
                .background(Brush.linearGradient(listOf(palette[0], palette[2], palette[4], palette[6])))
          )
        }
      }
    }
  }
}

@Composable
fun SwarVelMultiColorShowcaseRow(
  onDarkOrHeroBackground: Boolean = false,
  selectedStyle: SwarVelColorStyle,
  onSelectStyle: (SwarVelColorStyle) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SwarVelColorStyle.entries.take(3).forEach { style ->
        val selected = style == selectedStyle
        Surface(
          shape = RoundedCornerShape(999.dp),
          color =
            if (onDarkOrHeroBackground) {
              if (selected) Color.White.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.2f)
            } else {
              if (selected) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            },
          border =
            BorderStroke(
              width = if (selected) 1.5.dp else 1.dp,
              color =
                if (onDarkOrHeroBackground) Color.White.copy(alpha = if (selected) 0.75f else 0.25f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            ),
          modifier =
            Modifier.clip(RoundedCornerShape(999.dp))
              .clickable { onSelectStyle(style) }
              .testTag("swarvel_showcase_${style.name.lowercase()}"),
        ) {
          SwarVelMultiColorText(
            colorStyle = style,
            onDarkOrHeroBackground = onDarkOrHeroBackground,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
    }
  }
}
