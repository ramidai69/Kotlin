package com.cbe.cbebirrtransfer.kotlin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val CbePurple = Color(0xFF7A1C7D)
val CbePurpleBright = Color(0xFF9C27B0)
val CbePurpleDark = Color(0xFF561059)
val CbePurpleDeep = Color(0xFF3A0A3D)
val CbePurpleSoft = Color(0xFFF6ECFA)
val CbePurpleBorder = Color(0xFFE4D2EA)
val CbeGold = Color(0xFFE8B931)
val CbeGoldSoft = Color(0xFFFFF8E1)
val CbeSurface = Color(0xFFF7F4F9)
val CbeCard = Color(0xFFFFFFFF)
val CbeInk = Color(0xFF1F1724)
val CbeMuted = Color(0xFF6B6273)
val CbeGreen = Color(0xFF138A53)
val CbeGreenSoft = Color(0xFFE6F6EE)
val CbeRed = Color(0xFFC62828)
val CbeRedSoft = Color(0xFFFDECEC)

private val LightPalette = lightColorScheme(
    primary = CbePurple,
    onPrimary = Color.White,
    primaryContainer = CbePurpleSoft,
    onPrimaryContainer = CbePurpleDeep,
    secondary = CbeGold,
    onSecondary = CbeInk,
    secondaryContainer = CbeGoldSoft,
    onSecondaryContainer = CbeInk,
    background = CbeSurface,
    onBackground = CbeInk,
    surface = CbeCard,
    onSurface = CbeInk,
    surfaceVariant = Color(0xFFEFE8F3),
    onSurfaceVariant = CbeMuted,
    outline = CbePurpleBorder,
    error = CbeRed,
    onError = Color.White,
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        color = CbeInk,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        color = CbeInk,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = CbeInk,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = CbeInk,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        color = CbeInk,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = CbeMuted,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)

@Composable
fun CbeBirrTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightPalette,
        typography = AppTypography,
        content = content,
    )
}
