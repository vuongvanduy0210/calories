package com.example.calories.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme as materialDarkColorScheme
import androidx.compose.material3.lightColorScheme as materialLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewParameterProvider

object AppTheme {
  val colorScheme: ColorScheme
    @Composable @ReadOnlyComposable
    get() = LocalAppColorScheme.current

  val typography: AppTypography
    @Composable @ReadOnlyComposable
    get() = LocalAppTypography.current
}

private val LocalAppColorScheme = staticCompositionLocalOf<ColorScheme> {
    error("No AppColorScheme provided") 
}
private val LocalAppTypography = compositionLocalOf<AppTypography> { 
    error("No AppTypography provided") 
}

@Composable
fun AppTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val appColorScheme = if (darkTheme) darkAppColorScheme() else lightAppColorScheme()
  
  val appTypography = appTypographyDefault()

  CompositionLocalProvider(
    LocalAppColorScheme provides appColorScheme,
    LocalAppTypography provides appTypography,
  ) {
    val materialColorScheme = if (darkTheme) {
      materialDarkColorScheme(
        background = appColorScheme.background,
        onBackground = appColorScheme.onBackground,
        surface = appColorScheme.surface,
        onSurface = appColorScheme.onBackground,
        surfaceContainer = appColorScheme.surfaceVariant,
      )
    } else {
      materialLightColorScheme(
        background = appColorScheme.background,
        onBackground = appColorScheme.onBackground,
        surface = appColorScheme.surface,
        onSurface = appColorScheme.onBackground,
        surfaceContainer = appColorScheme.surfaceVariant,
      )
    }

    MaterialTheme(
      colorScheme = materialColorScheme,
      typography = Typography(),
      content = content,
    )
  }
}

class EnableStatePreviewParameterProvider : PreviewParameterProvider<Boolean> {
  override val values = sequenceOf(true, false)
}