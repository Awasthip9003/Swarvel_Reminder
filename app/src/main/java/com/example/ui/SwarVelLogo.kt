package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.remember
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.example.ui.theme.SwarVelSpacing

private val WAVE_BAR_FRACTIONS = floatArrayOf(0.45f, 0.78f, 1.0f, 0.72f, 0.48f)

enum class SwarVelColorStyle(
  val lightPalette: List<Color>,
  val darkOrHeroPalette: List<Color>,
) {
  SPECTRUM(
    lightPalette =
      listOf(
        Color(0xFFC81E1E), // S - Deep Ruby Red (>= 5.2:1 on light surfaces)
        Color(0xFFC2410C), // w - Deep Burnt Orange (>= 4.8:1)
        Color(0xFF9A4A03), // a - Deep Amber Gold (>= 5.6:1)
        Color(0xFF047857), // r - Deep Emerald (>= 5.1:1)
        Color(0xFF0369A1), // V - Deep Sky Blue (>= 5.5:1)
        Color(0xFF6D28D9), // e - Deep Royal Violet (>= 6.7:1)
        Color(0xFFBE185D), // l - Deep Rose Pink (>= 5.3:1)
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
        Color(0xFF9F1239),
        Color(0xFFB91C1C),
        Color(0xFFC2410C),
        Color(0xFFA15206),
        Color(0xFF9A3412),
        Color(0xFFBE185D),
        Color(0xFF7C2D12),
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
        Color(0xFF065F46),
        Color(0xFF0F766E),
        Color(0xFF0369A1),
        Color(0xFF1D4ED8),
        Color(0xFF4338CA),
        Color(0xFF0E7490),
        Color(0xFF047857),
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
        Color(0xFF6D28D9),
        Color(0xFF7E22CE),
        Color(0xFFA21CAF),
        Color(0xFFBE185D),
        Color(0xFFBE123C),
        Color(0xFF5B21B6),
        Color(0xFFA15206),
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
        Color(0xFFC2410C),
        Color(0xFFB45309),
        Color(0xFF92400E),
        Color(0xFFB91C1C),
        Color(0xFFA15206),
        Color(0xFF854D0E),
        Color(0xFF7C2D12),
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
          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
        ),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(size * 0.68f)) {
      val count = WAVE_BAR_FRACTIONS.size
      val spacing = this.size.width * 0.1f
      val totalSpacing = spacing * (count - 1)
      val barWidth = (this.size.width - totalSpacing) / count
      val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

      for (i in 0 until count) {
        val barColor =
          when (i) {
            0 -> c0
            1 -> c1
            2 -> c2
            3 -> c3
            else -> c4
          }
        val barHeight = this.size.height * WAVE_BAR_FRACTIONS[i]
        val left = i * (barWidth + spacing)
        val top = (this.size.height - barHeight) / 2f
        drawRoundRect(
          color = barColor,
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
    style =
      TextStyle(
        fontSize = fontSize,
        lineHeight = fontSize * 1.25f,
        fontWeight = fontWeight,
        letterSpacing = 0.4.sp,
      ),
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
  contentDescription: String? = null,
  onClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val content: @Composable () -> Unit = {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(7.dp),
      modifier =
        if (showPillBackdrop) Modifier.padding(horizontal = 10.dp, vertical = 6.dp) else Modifier,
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

  val interactionModifier =
    if (onClick != null) {
      Modifier.minimumInteractiveComponentSize()
        .clickable(
          role = Role.Button,
          onClickLabel = contentDescription,
          onClick = onClick,
        )
        .then(
          if (!contentDescription.isNullOrBlank()) {
            Modifier.semantics { this.contentDescription = contentDescription }
          } else {
            Modifier
          }
        )
    } else {
      Modifier
    }

  if (showPillBackdrop) {
    Surface(
      shape = RoundedCornerShape(SwarVelSpacing.pillRadius),
      color =
        if (onDarkOrHeroBackground) Color.Black.copy(alpha = 0.28f)
        else MaterialTheme.colorScheme.surface,
      border =
        BorderStroke(
          1.dp,
          if (onDarkOrHeroBackground) Color.White.copy(alpha = 0.28f)
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
        ),
      modifier =
        modifier
          .clip(RoundedCornerShape(SwarVelSpacing.pillRadius))
          .then(interactionModifier),
    ) {
      content()
    }
  } else {
    Box(
      contentAlignment = Alignment.CenterStart,
      modifier =
        modifier
          .clip(RoundedCornerShape(10.dp))
          .then(interactionModifier),
    ) {
      content()
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SwarVelColorPaletteSelector(
  selectedStyle: SwarVelColorStyle,
  onDarkOrHeroBackground: Boolean = false,
  onSelectStyle: (SwarVelColorStyle) -> Unit,
  paletteLabel: ((Int) -> String)? = null,
  modifier: Modifier = Modifier,
) {
  FlowRow(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(SwarVelSpacing.sm),
    verticalArrangement = Arrangement.spacedBy(SwarVelSpacing.xs),
  ) {
    SwarVelColorStyle.entries.forEachIndexed { idx, style ->
      val selected = style == selectedStyle
      val swatchBrush =
        remember(style, onDarkOrHeroBackground) {
          val palette =
            if (onDarkOrHeroBackground) style.darkOrHeroPalette else style.lightPalette
          Brush.linearGradient(listOf(palette[0], palette[2], palette[4], palette[6]))
        }
      val label = paletteLabel?.invoke(idx + 1) ?: "Palette ${idx + 1}"
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(role = Role.RadioButton, onClickLabel = label) { onSelectStyle(style) }
            .semantics { contentDescription = label }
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
                  onDarkOrHeroBackground -> Color.White.copy(alpha = 0.45f)
                  else -> MaterialTheme.colorScheme.outline
                },
            ),
          modifier = Modifier.size(if (selected) 28.dp else 22.dp),
        ) {
          Box(modifier = Modifier.clip(CircleShape).background(swatchBrush))
        }
      }
    }
  }
}
