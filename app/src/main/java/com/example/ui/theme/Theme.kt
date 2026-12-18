package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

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

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    content = content,
  )
}
