package com.example.calories.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

private object DarkColorTokens {
  val Background = Color(0xFFFAFAFA)
  val Surface = Color(0xFFFFFFFF)
  val SurfaceVariant = Color(0xFF20272B)
  val OnBackground = Color(0xFFE0E6EB)
  val OnBackgroundSecondary = Color(0xFFA6ACB1)
  val OnBackgroundTertiary = Color(0xFF70767B)
  val Primary = Color(0xFF98CBFF)
  val PrimaryVivid = Color(0xFF15A4FF)
  val NavBarBackground = Color(0xCC0F172A)
  val NavActiveItemBackground = Color(0x3306B6D4)
  val buttonBackground = Color(0xFF222222)
  val disableButtonBackground = Color(0xFFC5C7CA)
}

private object LightColorTokens {
  val Background = Color(0xFFFAFAFA)
  val Surface = Color(0xFFFFFFFF)
  val SurfaceVariant = Color(0xFFE8E9ED)
  val OnBackground = Color(0xFF1F1E28)
  val OnBackgroundSecondary = Color(0xFF5B5B60)
  val OnBackgroundTertiary = Color(0xFFAFB0B4)
  val Primary = Color(0xFF5F8CFE)
  val PrimaryVivid = Color(0xFF4566FF)
  val NavBarBackground = Color(0xF2FFFFFF)
  val NavActiveItemBackground = Color(0x1A4566FF)
  val buttonBackground = Color(0xFF222222)
  val disableButtonBackground = Color(0xFFC5C7CA)
}

@Immutable
data class ColorScheme(
  val background: Color,
  val surface: Color,
  val surfaceVariant: Color,
  val onBackground: Color,
  val onBackgroundSecondary: Color,
  val onBackgroundTertiary: Color,
  val primary: Color,
  val primaryVivid: Color,
  val navBarBackground: Color,
  val navActiveItemBackground: Color,
  val buttonBackground: Color,
  val disableButtonBackground: Color
)

internal fun darkAppColorScheme() = ColorScheme(
  background = DarkColorTokens.Background,
  surface = DarkColorTokens.Surface,
  surfaceVariant = DarkColorTokens.SurfaceVariant,
  onBackground = DarkColorTokens.OnBackground,
  onBackgroundSecondary = DarkColorTokens.OnBackgroundSecondary,
  onBackgroundTertiary = DarkColorTokens.OnBackgroundTertiary,
  primary = DarkColorTokens.Primary,
  primaryVivid = DarkColorTokens.PrimaryVivid,
  navBarBackground = DarkColorTokens.NavBarBackground,
  navActiveItemBackground = DarkColorTokens.NavActiveItemBackground,
  buttonBackground = DarkColorTokens.buttonBackground,
  disableButtonBackground = DarkColorTokens.disableButtonBackground
)

internal fun lightAppColorScheme() = ColorScheme(
    background = LightColorTokens.Background,
    surface = LightColorTokens.Surface,
    surfaceVariant = LightColorTokens.SurfaceVariant,
    onBackground = LightColorTokens.OnBackground,
    onBackgroundSecondary = LightColorTokens.OnBackgroundSecondary,
    onBackgroundTertiary = LightColorTokens.OnBackgroundTertiary,
    primary = LightColorTokens.Primary,
    primaryVivid = LightColorTokens.PrimaryVivid,
    navBarBackground = LightColorTokens.NavBarBackground,
    navActiveItemBackground = LightColorTokens.NavActiveItemBackground,
    buttonBackground = LightColorTokens.buttonBackground,
    disableButtonBackground = LightColorTokens.disableButtonBackground,
)