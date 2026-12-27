package com.example.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Horizontal Coral-Rose to Berry-Magenta brand gradient brush matching the reference UI CTAs and borders.
 */
@Composable
fun rememberBrandGradientBrush(
  startColor: Color = HeroStartLight,
  midColor: Color = HeroMidLight,
  endColor: Color = HeroEndLight,
): Brush =
  remember(startColor, midColor, endColor) {
    Brush.horizontalGradient(listOf(startColor, midColor, endColor))
  }

/**
 * Adds a subtle warm golden-cream & soft blush top mist aura on crisp white (Light) or deep espresso (Dark) screens.
 */
fun Modifier.threeDAuraBackdrop(isDark: Boolean): Modifier =
  this.drawWithCache {
    val topMist =
      Brush.radialGradient(
        colors =
          listOf(
            if (isDark) HeroStartDark.copy(alpha = 0.28f) else AuraTopLight,
            if (isDark) HeroMidDark.copy(alpha = 0.16f) else AuraBlushLight.copy(alpha = 0.72f),
            Color.Transparent,
          ),
        center = Offset(size.width * 0.48f, size.height * 0.05f),
        radius = size.maxDimension * 0.50f,
      )
    val subtleRightGlow =
      Brush.radialGradient(
        colors =
          listOf(
            if (isDark) GoldDarkTertiary.copy(alpha = 0.14f)
            else GoldGlow.copy(alpha = 0.28f),
            Color.Transparent,
          ),
        center = Offset(size.width * 0.92f, size.height * 0.24f),
        radius = size.minDimension * 0.45f,
      )
    onDrawBehind {
      drawRect(brush = topMist)
      drawRect(brush = subtleRightGlow)
    }
  }

/**
 * Subtle top specular sheen for hero ribbons and brand icons.
 */
fun Modifier.threeDTopGloss(
  cornerRadius: Dp = SwarVelSpacing.topGlossRadius,
  topAlpha: Float = 0.14f,
): Modifier =
  this.drawWithContent {
    drawContent()
    val radiusPx = cornerRadius.toPx()
    drawRoundRect(
      brush =
        Brush.verticalGradient(
          colors = listOf(Color.White.copy(alpha = topAlpha), Color.Transparent),
          startY = 0f,
          endY = size.height * 0.45f,
        ),
      topLeft = Offset.Zero,
      size = Size(size.width, size.height * 0.48f),
      cornerRadius = CornerRadius(radiusPx, radiusPx),
    )
  }

/**
 * Clean hairline or Coral-to-Magenta gradient border matching the reference cards.
 */
fun threeDBevelBorder(
  isDark: Boolean,
  accentColor: Color,
  width: Dp = 1.2.dp,
): BorderStroke {
  val isHighlightedTint =
    accentColor == HeroStartLight ||
      accentColor == HeroEndLight ||
      accentColor == RubyPrimary ||
      accentColor == CoralSecondary ||
      accentColor == CoralAccentStart ||
      accentColor == CoralAccentEnd
  return if (isHighlightedTint && width >= 1.5.dp) {
    BorderStroke(
      width = width,
      brush = Brush.horizontalGradient(listOf(HeroStartLight, HeroMidLight, HeroEndLight)),
    )
  } else {
    val lineColor =
      if (isDark) DarkOutline.copy(alpha = 0.90f)
      else SilkOutline.copy(alpha = 0.95f)
    BorderStroke(width = width, color = lineColor)
  }
}

/**
 * Crisp card surface brush: clean pure white (Light) or deep plum surface (Dark).
 */
@Composable
fun rememberThreeDCardBrush(
  accentColor: Color = MaterialTheme.colorScheme.primary,
  highlighted: Boolean = false,
): Brush {
  val surface = MaterialTheme.colorScheme.surface
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  return remember(surface, isDark, accentColor, highlighted) {
    if (isDark) {
      val topColor = if (highlighted) CardHighlightedTopDark else CardTopDark
      Brush.verticalGradient(colors = listOf(topColor, surface))
    } else {
      val bottomTint =
        if (highlighted) CardHighlightedBottomLight else SilkSurface
      Brush.verticalGradient(colors = listOf(SilkSurface, bottomTint))
    }
  }
}

/**
 * Clean Reference-Style Card Container:
 * - Standard: Crisp white (`#FFFFFF`) with soft warm outline (`#E0D7D1`) and ultra-subtle elevation
 * - Highlighted: Crisp white with Rose-Coral -> Berry-Magenta gradient border & soft rose shadow
 */
@Composable
fun ThreeDCardSurface(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(SwarVelSpacing.cardRadius),
  accentColor: Color = MaterialTheme.colorScheme.primary,
  highlighted: Boolean = false,
  elevation: Dp = if (highlighted) 5.dp else 1.5.dp,
  content: @Composable () -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val cardBrush = rememberThreeDCardBrush(accentColor = accentColor, highlighted = highlighted)
  val borderStroke =
    remember(isDark, accentColor, highlighted) {
      if (highlighted) {
        BorderStroke(
          width = 1.7.dp,
          brush = Brush.horizontalGradient(listOf(HeroStartLight, HeroMidLight, HeroEndLight)),
        )
      } else {
        BorderStroke(
          width = 1.dp,
          color = if (isDark) DarkOutline else SilkOutline,
        )
      }
    }

  Surface(
    shape = shape,
    color = Color.Transparent,
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = borderStroke,
    modifier =
      modifier
        .shadow(
          elevation = if (highlighted) elevation.coerceAtMost(6.dp) else 1.5.dp,
          shape = shape,
          ambientColor =
            if (highlighted) HeroEndLight.copy(alpha = 0.22f)
            else Color.Black.copy(alpha = 0.05f),
          spotColor =
            if (highlighted) HeroStartLight.copy(alpha = 0.26f)
            else Color.Black.copy(alpha = 0.07f),
        )
        .clip(shape)
        .background(cardBrush),
    content = content,
  )
}

/**
 * Warm Cream / Sand Tile Card matching the "Love Letter" & "Sneak Peek" & feature boxes in the reference mockup.
 */
@Composable
fun WarmCreamCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(SwarVelSpacing.warmCardRadius),
  selected: Boolean = false,
  content: @Composable () -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val bgColor =
    when {
      selected && isDark -> WarmSelectedDark
      selected -> SilkSurface
      isDark -> DarkSurfaceVariant
      else -> SilkSurfaceVariant
    }
  val borderStroke =
    if (selected) {
      BorderStroke(
        width = 1.8.dp,
        brush = Brush.horizontalGradient(listOf(HeroStartLight, HeroMidLight, HeroEndLight)),
      )
    } else {
      BorderStroke(
        width = 1.dp,
        color = if (isDark) DarkOutline else SilkOutline.copy(alpha = 0.65f),
      )
    }

  Surface(
    shape = shape,
    color = bgColor,
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = borderStroke,
    modifier = modifier,
    content = content,
  )
}

/**
 * Signature Gradient-Bordered White Card with optional top "More popular" ribbon OR bottom footer bar.
 * Mirrors the "Lovinn Plus Active" & "5 love letters" cards in the reference image.
 */
@Composable
fun BrandGradientHighlightCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(SwarVelSpacing.cardRadius),
  topRibbon: (@Composable () -> Unit)? = null,
  bottomFooter: (@Composable () -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val brandBrush = rememberBrandGradientBrush()
  val borderStroke =
    remember(brandBrush) {
      BorderStroke(width = 1.8.dp, brush = brandBrush)
    }

  Surface(
    shape = shape,
    color = if (isDark) DarkSurface else SilkSurface,
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = borderStroke,
    modifier =
      modifier.shadow(
        elevation = 5.dp,
        shape = shape,
        ambientColor = HeroEndLight.copy(alpha = 0.22f),
        spotColor = HeroStartLight.copy(alpha = 0.26f),
      ),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      if (topRibbon != null) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .background(brandBrush)
              .padding(horizontal = 14.dp, vertical = 7.dp),
        ) {
          topRibbon()
        }
      }
      Column(
        modifier = Modifier.fillMaxWidth(),
        content = content,
      )
      if (bottomFooter != null) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .background(brandBrush)
              .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
          bottomFooter()
        }
      }
    }
  }
}

/**
 * High-Contrast Alert Card (`#161312` in Light Mode; rich Warm Copper-Wine with Rose-Orange-Gold
 * border in Dark Mode so it never disappears into a dark screen background).
 */
@Composable
fun DarkHighlightCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(SwarVelSpacing.alertRadius),
  content: @Composable ColumnScope.() -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val brandBrush = rememberBrandGradientBrush()
  val borderStroke =
    if (isDark) {
      BorderStroke(1.8.dp, brandBrush)
    } else {
      BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
    }

  Surface(
    shape = shape,
    color = if (isDark) DarkHighlightSurfaceDark else DarkAlertSurface,
    contentColor = Color.White,
    border = borderStroke,
    modifier =
      modifier.shadow(
        elevation = 8.dp,
        shape = shape,
        ambientColor = if (isDark) HeroStartLight.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.30f),
        spotColor = if (isDark) HeroMidLight.copy(alpha = 0.32f) else Color.Black.copy(alpha = 0.38f),
      ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(SwarVelSpacing.cardPadding),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      content = content,
    )
  }
}

/**
 * Sleek Coral-to-Magenta Gradient Capsule / Pill Button matching the "Get started", "Upgrade", and "Save" CTAs.
 */
@Composable
fun ThreeDPushSurface(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  fillWidth: Boolean = false,
  shape: Shape = RoundedCornerShape(999.dp),
  cornerRadius: Dp = 999.dp,
  topColor: Color = HeroStartLight,
  midColor: Color = HeroMidLight,
  deepColor: Color = HeroEndLight,
  ledgeColor: Color = CoralLedgeDeep,
  elevation: Dp = 4.dp,
  ledgeHeight: Dp = 0.dp,
  content: @Composable BoxScope.() -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val activeElevation = if (!enabled) 0.dp else if (isPressed) 1.dp else elevation
  val pressScale by
    animateFloatAsState(
      targetValue = if (isPressed && enabled) 0.96f else 1.0f,
      animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
      label = "push_surface_press_scale",
    )

  val capBrush =
    remember(enabled, isDark, topColor, midColor, deepColor) {
      if (enabled) {
        Brush.horizontalGradient(listOf(topColor, midColor, deepColor))
      } else if (isDark) {
        Brush.horizontalGradient(listOf(DisabledDarkStart, DisabledDarkEnd))
      } else {
        Brush.horizontalGradient(listOf(DisabledLightStart, DisabledLightEnd))
      }
    }

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
        }
        .shadow(
          elevation = activeElevation,
          shape = shape,
          ambientColor = deepColor.copy(alpha = 0.34f),
          spotColor = topColor.copy(alpha = 0.40f),
        )
        .clip(shape)
        .background(capBrush)
        .clickable(
          enabled = enabled,
          interactionSource = interactionSource,
          indication = ripple(color = Color.White),
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
          .clip(shape),
      contentAlignment = Alignment.Center,
      content = content,
    )
  }
}

/**
 * Diagonal Rose-Coral to Berry-Magenta Rounded-Square / Circular Emblem (matches screenshot app icons & mic button).
 */
@Composable
fun ThreeDIconOrb(
  modifier: Modifier = Modifier,
  orbSize: Dp = 44.dp,
  cornerRadius: Dp = SwarVelSpacing.orbRadius,
  topColor: Color = HeroStartLight,
  bottomColor: Color = HeroEndLight,
  ledgeColor: Color = CoralLedgeDeep,
  content: @Composable BoxScope.() -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  val orbBrush =
    remember(topColor, bottomColor) {
      Brush.linearGradient(listOf(topColor, bottomColor))
    }

  Box(
    modifier =
      modifier
        .size(orbSize)
        .shadow(
          elevation = 4.dp,
          shape = shape,
          ambientColor = bottomColor.copy(alpha = 0.32f),
          spotColor = topColor.copy(alpha = 0.38f),
        )
        .clip(shape)
        .background(orbBrush)
        .border(
          BorderStroke(0.8.dp, Color.White.copy(alpha = 0.32f)),
          shape,
        ),
    contentAlignment = Alignment.Center,
    content = content,
  )
}

/**
 * Brand Rose-Coral -> Berry-Magenta Diagonal / Horizontal Hero Gradient Brush.
 */
@Composable
fun rememberThreeDHeroBrush(): Brush {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  return remember(isDark) {
    Brush.linearGradient(
      colors =
        if (isDark) listOf(HeroStartDark, HeroMidDark, HeroEndDark)
        else listOf(HeroStartLight, HeroMidLight, HeroEndLight)
    )
  }
}

/**
 * Clean Filter / Option Pill:
 * - Unselected: Warm Sand-Cream `#F6F3F0` (Light) / `#261E28` (Dark)
 * - Selected: Smooth Rose-Coral -> Berry-Magenta horizontal gradient
 */
@Composable
fun ThreeDSoftPill(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  selected: Boolean = false,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  shape: Shape = RoundedCornerShape(999.dp),
  cornerRadius: Dp = 999.dp,
  content: @Composable BoxScope.() -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pillScale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.94f else 1.0f,
      animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
      label = "soft_pill_press_scale",
    )
  val brush =
    remember(selected, isDark, accentColor) {
      if (selected) {
        Brush.horizontalGradient(
          listOf(HeroStartLight, HeroMidLight, HeroEndLight)
        )
      } else if (isDark) {
        Brush.verticalGradient(listOf(DarkSurfaceVariant, DarkSurfaceVariant))
      } else {
        Brush.verticalGradient(listOf(SilkSurfaceVariant, SilkSurfaceVariant))
      }
    }
  val borderModifier =
    if (selected) {
      Modifier
    } else {
      Modifier.border(
        width = 1.dp,
        color = if (isDark) DarkOutline else SilkOutline.copy(alpha = 0.8f),
        shape = shape,
      )
    }

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .graphicsLayer {
          scaleX = pillScale
          scaleY = pillScale
        }
        .shadow(
          elevation = if (selected) 3.dp else 0.dp,
          shape = shape,
          ambientColor = HeroEndLight.copy(alpha = 0.25f),
          spotColor = HeroStartLight.copy(alpha = 0.30f),
        )
        .clip(shape)
        .background(brush)
        .then(borderModifier)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = if (selected) Color.White else accentColor),
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
    content = content,
  )
}

/**
 * Full-width Capsule Primary CTA matching the signature Coral-to-Magenta pill buttons across the reference screens.
 */
@Composable
fun ThreeDPrimaryCta(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  topColor: Color = HeroStartLight,
  midColor: Color = HeroMidLight,
  deepColor: Color = HeroEndLight,
  ledgeColor: Color = CoralLedgeDeep,
  cornerRadius: Dp = 999.dp,
  content: @Composable BoxScope.() -> Unit,
) {
  ThreeDPushSurface(
    onClick = onClick,
    enabled = enabled,
    fillWidth = true,
    shape = RoundedCornerShape(cornerRadius),
    cornerRadius = cornerRadius,
    topColor = topColor,
    midColor = midColor,
    deepColor = deepColor,
    ledgeColor = ledgeColor,
    elevation = 5.dp,
    ledgeHeight = 0.dp,
    modifier = modifier.fillMaxWidth(),
    content = content,
  )
}
