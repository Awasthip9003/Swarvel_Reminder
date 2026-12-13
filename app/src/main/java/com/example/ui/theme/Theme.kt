package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme =
  lightColorScheme(
    primary = RubyPrimary,
    onPrimary = RubyOnPrimary,
    primaryContainer = RubyContainer,
    onPrimaryContainer = RubyOnContainer,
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
    surfaceContainerLowest = SilkSurface,
    surfaceContainerLow = SilkBackground,
    surfaceContainer = SilkSurfaceVariant,
    error = ErrorCrimson,
    onError = RubyOnPrimary,
    errorContainer = ErrorContainerLight,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = RubyDarkPrimary,
    onPrimary = RubyDarkOnPrimary,
    primaryContainer = RubyDarkContainer,
    onPrimaryContainer = RubyDarkOnContainer,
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
    outlineVariant = DarkOutline,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant,
    error = ErrorDark,
    onError = RubyDarkOnPrimary,
    errorContainer = ErrorContainerDark,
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
