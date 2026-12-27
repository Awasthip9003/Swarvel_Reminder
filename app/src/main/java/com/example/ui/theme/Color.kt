package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Light Mode — High-Contrast Rose-Pink, Deep Sunset Orange & Burnished Golden Amber on Crisp White + Sand-Cream
val RubyPrimary = Color(0xFFC8285C) // Rich Rose-Pink (5.3:1 on white, 4.8:1 on cream)
val RubyOnPrimary = Color(0xFFFFFFFF)
val RubyContainer = Color(0xFFFFEBF0)
val RubyOnContainer = Color(0xFF7A1236)

val CoralSecondary = Color(0xFFC84309) // Deep Sunset Orange (5.2:1 on white, 4.7:1 on cream)
val CoralOnSecondary = Color(0xFFFFFFFF)
val CoralContainer = Color(0xFFFFEDE2)
val CoralOnContainer = Color(0xFF7A2806)

val GoldTertiary = Color(0xFFA15206) // Burnished Golden Amber (6.1:1 on white, 5.5:1 on cream)
val GoldOnTertiary = Color(0xFFFFFFFF)
val GoldContainer = Color(0xFFFEF3C7)
val GoldOnContainer = Color(0xFF6B3203)

val SilkBackground = Color(0xFFFFFFFF) // Crisp Pure White Canvas
val SilkSurface = Color(0xFFFFFFFF) // Crisp Card White
val SilkSurfaceVariant = Color(0xFFF6F3F0) // Warm Sand-Cream Cards, Chips & Input Bars
val SilkOutline = Color(0xFFE0D7D1) // Clean Visible Warm Outline
val SilkOnBackground = Color(0xFF141110) // Deep Ink Black (18.5:1 on white)
val SilkOnSurfaceVariant = Color(0xFF534A46) // Deep Warm Taupe (8.2:1 on white, 7.4:1 on cream)

// Surface Container Elevation Ladder (Light Mode)
val SilkContainerLowest = Color(0xFFFFFFFF)
val SilkContainerLow = Color(0xFFFAF8F6)
val SilkContainer = Color(0xFFF6F3F0)
val SilkContainerHigh = Color(0xFFEFEAE5)
val SilkContainerHighest = Color(0xFFE6DFD9)

// Dark Mode — Elevated Warm Charcoal-Plum, Bronze Cards & Luminous Rose-Orange-Golden Accents
val DarkBackground = Color(0xFF140F12) // Deep Warm Charcoal-Plum Canvas
val DarkSurface = Color(0xFF221A1E) // Elevated Warm Plum-Bronze Card Surface
val DarkSurfaceVariant = Color(0xFF33272D) // Distinct Warm Umber Tile / Pill / Search Surface
val DarkOutline = Color(0xFF745B64) // Crisp Visible Rim Border
val DarkOutlineVariant = Color(0xFF564249) // Distinct Inner Divider / Secondary Border
val DarkOnBackground = Color(0xFFFFF8F5) // Crisp Warm Ivory (16.5:1 on background)
val DarkOnSurfaceVariant = Color(0xFFEBDED8) // High-Legibility Warm Sand (11.8:1 on surface)

// Surface Container Elevation Ladder (Dark Mode)
val DarkContainerLowest = Color(0xFF100C0E)
val DarkContainerLow = Color(0xFF1A1417)
val DarkContainer = Color(0xFF221A1E)
val DarkContainerHigh = Color(0xFF2E2228)
val DarkContainerHighest = Color(0xFF3B2C33)

val RubyDarkPrimary = Color(0xFFFF88AE) // Luminous Rose-Pink (8.1:1 on DarkSurface)
val RubyDarkOnPrimary = Color(0xFF4A0720)
val RubyDarkContainer = Color(0xFF6B1E3B)
val RubyDarkOnContainer = Color(0xFFFFEBF0)

val CoralDarkSecondary = Color(0xFFFFA15C) // Luminous Sunset Orange (8.6:1 on DarkSurface)
val CoralDarkOnSecondary = Color(0xFF451604)
val CoralDarkContainer = Color(0xFF6B2E14)
val CoralDarkOnContainer = Color(0xFFFFEDE2)

val GoldDarkTertiary = Color(0xFFFDE047) // Luminous Golden Amber (12.8:1 on DarkSurface)
val GoldDarkOnTertiary = Color(0xFF3B2102)
val GoldDarkContainer = Color(0xFF6E3B0C)
val GoldDarkOnContainer = Color(0xFFFEF3C7)

// M3 Semantic Primary Tokens for Text, TextButtons, OutlinedButtons, Pickers & Tabs (Zero Pink Text)
val ThemePrimaryLight = Color(0xFFC2410C) // Deep Sunset Terracotta-Orange (5.18:1 on white)
val ThemeOnPrimaryLight = Color(0xFFFFFFFF)
val ThemePrimaryContainerLight = Color(0xFFFFEDE2) // Soft Warm Apricot Cream
val ThemeOnPrimaryContainerLight = Color(0xFF7A2806)

val ThemePrimaryDark = Color(0xFFFFB07A) // Warm Luminous Amber-Peach (9.6:1 on DarkSurface)
val ThemeOnPrimaryDark = Color(0xFF451604)
val ThemePrimaryContainerDark = Color(0xFF5C2812) // Rich Warm Bronze Container
val ThemeOnPrimaryContainerDark = Color(0xFFFFEDE2)

// Signature Brand Gradient Tokens (WCAG-safe Rose-Pink -> Deep Sunset Orange -> Burnished Golden for White Text)
val HeroStartLight = Color(0xFFD1265E)
val HeroMidLight = Color(0xFFD44816)
val HeroEndLight = Color(0xFFB45309)

val HeroStartDark = Color(0xFFBE185D)
val HeroMidDark = Color(0xFFC2410C)
val HeroEndDark = Color(0xFFB45309)

// Complementary Warm Sunset Orange-Coral Accent (for Voice Mic FAB & High-Priority Alerts)
val CoralAccentStart = Color(0xFFD94A16)
val CoralAccentEnd = Color(0xFFC82259)
val CoralLedgeDeep = Color(0xFF9F1946)

// Fresh Emerald Green Accent (WCAG-safe for White Text on Done / Completed / Money Received)
val Emerald3DTop = Color(0xFF047857)
val Emerald3DMid = Color(0xFF065F46)
val Emerald3DDeep = Color(0xFF064E3B)
val EmeraldDarkText = Color(0xFF34D399) // Luminous Mint-Emerald (>8.5:1 on DarkSurface)

// Golden-Orange Accent (WCAG-safe for White Text on Listen, SMS, PDF Share & Info Pills)
val Azure3DTop = Color(0xFFC26408)
val Azure3DMid = Color(0xFFD9480F)
val Azure3DDeep = Color(0xFFB9380C)

val DarkAlertSurface = Color(0xFF161312) // Light-mode high-contrast charcoal card
val DarkAlertBadge = Color(0xFF211C1A) // Light-mode crisp dark pill tag

val VioletAccent = Color(0xFFC84309) // Deep Burnt-Orange Accent
val GoldGlow = Color(0xFFFDE68A)
val PeachSpark = Color(0xFFFED7AA)
val AmberAccent = Color(0xFFD97706) // Rich Amber for decorative icons/borders
val AmberDarkAccent = Color(0xFFFBBF24) // Luminous Amber for Dark Mode foregrounds

val ErrorCrimson = Color(0xFFB91C1C)
val ErrorContainerLight = Color(0xFFFEE2E2)
val ErrorOnContainerLight = Color(0xFF7F1D1D)
val ErrorDark = Color(0xFFFCA5A5)
val ErrorOnDark = Color(0xFF450A0A)
val ErrorContainerDark = Color(0xFF7F1D1D)
val ErrorOnContainerDark = Color(0xFFFEE2E2)

// Semantic Aura & Card Surface Gradient Tokens
val AuraTopLight = Color(0xFFFFF7ED)
val AuraBlushLight = Color(0xFFFFF1F2)
val CardTopDark = Color(0xFF2B2025)
val CardHighlightedTopDark = Color(0xFF3A2528)
val CardHighlightedBottomLight = Color(0xFFFFFBF5)
val WarmSelectedDark = Color(0xFF3A272D)
val DarkHighlightSurfaceDark = Color(0xFF2D1B1E)

// Disabled Capsule & Light CTA Tokens
val DisabledDarkStart = Color(0xFF3E3136)
val DisabledDarkEnd = Color(0xFF32272B)
val DisabledLightStart = Color(0xFFE6DFE2)
val DisabledLightEnd = Color(0xFFD8D0D4)
val LightCtaTop = Color(0xFFFFFFFF)
val LightCtaMid = Color(0xFFFFFBF5)
val LightCtaDeep = Color(0xFFFFF1E6)
val LightCtaLedge = Color(0xFFE6D5C8)
val WarmFabTopDark = Color(0xFFFF936E)

// High-Contrast Birthday CTA Gradient (AA for white foreground text)
val BirthdayCtaTop = Color(0xFFC2410C)
val BirthdayCtaMid = Color(0xFFD94A16)
val BirthdayCtaDeep = Color(0xFFA15206)

// Status & Khata Semantic Palette (WCAG AA compliant in Light & Dark)
val SuccessLight = Color(0xFF047857)
val SuccessContainerLight = Color(0xFFD1FAE5)
val SuccessOnContainerLight = Color(0xFF064E3B)
val SuccessDark = Color(0xFF34D399)
val SuccessContainerDark = Color(0xFF064E3B)
val SuccessOnContainerDark = Color(0xFFD1FAE5)

val WarningLight = Color(0xFF9A3412)
val WarningContainerLight = Color(0xFFFEF3C7)
val WarningOnContainerLight = Color(0xFF78350F)
val WarningDark = Color(0xFFFBBF24)
val WarningContainerDark = Color(0xFF451A03)
val WarningOnContainerDark = Color(0xFFFEF3C7)

val InfoLight = Color(0xFF0369A1)
val InfoContainerLight = Color(0xFFE0F2FE)
val InfoOnContainerLight = Color(0xFF0C4A6E)
val InfoDark = Color(0xFF38BDF8)
val InfoContainerDark = Color(0xFF0C4A6E)
val InfoOnContainerDark = Color(0xFFE0F2FE)

val SlateDoneLight = Color(0xFF475569)
val SlateDoneDark = Color(0xFFCBD5E1)
val SlateMutedLight = Color(0xFF64748B)
val SlateMutedDark = Color(0xFF94A3B8)

val KhataGaveLight = Color(0xFFC84309)
val KhataGotLight = Color(0xFF047857)
val KhataGaveDark = Color(0xFFFFA15C)
val KhataGotDark = Color(0xFF34D399)

val DevRoseAccentLight = Color(0xFFE11D48)
val DevPeachAccentDark = Color(0xFFFDBA74)
val DevGoldAccent = Color(0xFFB45309)

