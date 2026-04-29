package com.example.calories.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import calories.composeapp.generated.resources.BeVietnamPro_Bold
import calories.composeapp.generated.resources.BeVietnamPro_Medium
import calories.composeapp.generated.resources.BeVietnamPro_Regular
import calories.composeapp.generated.resources.BeVietnamPro_SemiBold
import calories.composeapp.generated.resources.Res
import calories.composeapp.generated.resources.SF_Pro_Rounded_Bold
import calories.composeapp.generated.resources.SF_Pro_Rounded_Medium
import calories.composeapp.generated.resources.SF_Pro_Rounded_Regular
import calories.composeapp.generated.resources.SF_Pro_Rounded_Semibold
import org.jetbrains.compose.resources.Font

@Composable
fun getSfProDisplayFontFamily() = FontFamily(
  Font(Res.font.SF_Pro_Rounded_Regular, FontWeight.Normal),
  Font(Res.font.SF_Pro_Rounded_Medium, FontWeight.Medium),
  Font(Res.font.SF_Pro_Rounded_Semibold, FontWeight.SemiBold),
  Font(Res.font.SF_Pro_Rounded_Bold, FontWeight.Bold),
)

@Composable
internal fun appTypographyDefault(): AppTypography {
  val sfProDisplay = getSfProDisplayFontFamily()

  return AppTypography(
    title30Bold = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Bold, fontSize = 30.sp),
    title32Bold = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Bold, fontSize = 32.sp),
    title24Bold = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Bold, fontSize = 24.sp),
    title20Bold = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    title20Semibold = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),

    subtitle18Medium = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Medium, fontSize = 18.sp),
    subtitle18Semibold = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    subtitle18Bold = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Bold, fontSize = 18.sp),

    subtitle16Regular = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Normal, fontSize = 16.sp),
    subtitle16Medium = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Medium, fontSize = 16.sp),
    subtitle16Semibold = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    subtitle16Bold = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Bold, fontSize = 16.sp),

    body14Regular = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    body14Medium = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    body14Semibold = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    body14Bold = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Bold, fontSize = 14.sp),

    caption12Regular = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Normal, fontSize = 12.sp),
    caption12Medium = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    caption12Semibold = TextStyle(fontFamily = sfProDisplay, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),


  )
}

@Immutable
data class AppTypography(
  val title30Bold: TextStyle,
  val title32Bold: TextStyle,
  val title24Bold: TextStyle,
  val title20Bold: TextStyle,
  val title20Semibold: TextStyle,
  val subtitle18Medium: TextStyle,
  val subtitle18Semibold: TextStyle,
  val subtitle18Bold: TextStyle,
  val subtitle16Regular: TextStyle,
  val subtitle16Medium: TextStyle,
  val subtitle16Semibold: TextStyle,
  val subtitle16Bold: TextStyle,
  val body14Regular: TextStyle,
  val body14Medium: TextStyle,
  val body14Semibold: TextStyle,
  val body14Bold: TextStyle,
  val caption12Regular: TextStyle,
  val caption12Medium: TextStyle,
  val caption12Semibold: TextStyle,
)