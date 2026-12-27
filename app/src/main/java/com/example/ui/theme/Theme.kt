package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object SwarVelSpacing {
  val xs = 4.dp
  val sm = 8.dp
  val md = 12.dp
  val lg = 16.dp
  val xl = 24.dp
  val xxl = 32.dp
  val cardPadding = 16.dp
  val screenHorizontal = 16.dp
  val minTouchTarget = 48.dp
  val pillRadius = 999.dp
  val cardRadius = 20.dp
  val warmCardRadius = 18.dp
  val alertRadius = 22.dp
  val orbRadius = 14.dp
  val topGlossRadius = 18.dp
}

val SwarVelShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Immutable
data class SwarVelSemanticColors(
  val isDark: Boolean,
  val success: Color,
  val successContainer: Color,
  val onSuccessContainer: Color,
  val warning: Color,
  val warningContainer: Color,
  val onWarningContainer: Color,
  val info: Color,
  val infoContainer: Color,
  val onInfoContainer: Color,
  val goldAccent: Color,
  val slateDone: Color,
  val slateMuted: Color,
  val khataGave: Color,
  val khataGot: Color,
  val devAccent: Color,
)

private val LightSemanticColors =
  SwarVelSemanticColors(
    isDark = false,
    success = SuccessLight,
    successContainer = SuccessContainerLight,
    onSuccessContainer = SuccessOnContainerLight,
    warning = WarningLight,
    warningContainer = WarningContainerLight,
    onWarningContainer = WarningOnContainerLight,
    info = InfoLight,
    infoContainer = InfoContainerLight,
    onInfoContainer = InfoOnContainerLight,
    goldAccent = GoldTertiary,
    slateDone = SlateDoneLight,
    slateMuted = SlateMutedLight,
    khataGave = KhataGaveLight,
    khataGot = KhataGotLight,
    devAccent = DevRoseAccentLight,
  )

private val DarkSemanticColors =
  SwarVelSemanticColors(
    isDark = true,
    success = SuccessDark,
    successContainer = SuccessContainerDark,
    onSuccessContainer = SuccessOnContainerDark,
    warning = WarningDark,
    warningContainer = WarningContainerDark,
    onWarningContainer = WarningOnContainerDark,
    info = InfoDark,
    infoContainer = InfoContainerDark,
    onInfoContainer = InfoOnContainerDark,
    goldAccent = GoldDarkTertiary,
    slateDone = SlateDoneDark,
    slateMuted = SlateMutedDark,
    khataGave = KhataGaveDark,
    khataGot = KhataGotDark,
    devAccent = DevPeachAccentDark,
  )

val LocalSwarVelColors = staticCompositionLocalOf { LightSemanticColors }

val MaterialTheme.swarVelColors: SwarVelSemanticColors
  @Composable
  @ReadOnlyComposable
  get() = LocalSwarVelColors.current

private val LightColorScheme =
  lightColorScheme(
    primary = ThemePrimaryLight,
    onPrimary = ThemeOnPrimaryLight,
    primaryContainer = ThemePrimaryContainerLight,
    onPrimaryContainer = ThemeOnPrimaryContainerLight,
    secondary = CoralSecondary,
    onSecondary = CoralOnSecondary,
    secondaryContainer = CoralContainer,
    onSecondaryContainer = CoralOnContainer,
    tertiary = GoldTertiary,
    onTertiary = GoldOnTertiary,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = GoldOnContainer,
    background = SilkBackground,
    onBackground = SilkOnBackground,
    surface = SilkSurface,
    onSurface = SilkOnBackground,
    surfaceVariant = SilkSurfaceVariant,
    onSurfaceVariant = SilkOnSurfaceVariant,
    outline = SilkOutline,
    outlineVariant = SilkOutline,
    surfaceContainerLowest = SilkContainerLowest,
    surfaceContainerLow = SilkContainerLow,
    surfaceContainer = SilkContainer,
    surfaceContainerHigh = SilkContainerHigh,
    surfaceContainerHighest = SilkContainerHighest,
    error = ErrorCrimson,
    onError = RubyOnPrimary,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorOnContainerLight,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = ThemePrimaryDark,
    onPrimary = ThemeOnPrimaryDark,
    primaryContainer = ThemePrimaryContainerDark,
    onPrimaryContainer = ThemeOnPrimaryContainerDark,
    secondary = CoralDarkSecondary,
    onSecondary = CoralDarkOnSecondary,
    secondaryContainer = CoralDarkContainer,
    onSecondaryContainer = CoralDarkOnContainer,
    tertiary = GoldDarkTertiary,
    onTertiary = GoldDarkOnTertiary,
    tertiaryContainer = GoldDarkContainer,
    onTertiaryContainer = GoldDarkOnContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = DarkContainerLowest,
    surfaceContainerLow = DarkContainerLow,
    surfaceContainer = DarkContainer,
    surfaceContainerHigh = DarkContainerHigh,
    surfaceContainerHighest = DarkContainerHighest,
    error = ErrorDark,
    onError = ErrorOnDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorOnContainerDark,
  )

@Composable
fun SmaranTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

  CompositionLocalProvider(LocalSwarVelColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = SwarVelShapes,
      content = content,
    )
  }
}
