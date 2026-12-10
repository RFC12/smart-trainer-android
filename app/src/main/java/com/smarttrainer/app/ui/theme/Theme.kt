package com.smarttrainer.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object Brand {
    val Black = Color(0xFF0D0D0D)
    val Black2 = Color(0xFF171717)
    val Yellow = Color(0xFFFFCC00)
    val YellowBright = Color(0xFFFFD600)
    val White = Color(0xFFFFFFFF)
    val GreyDark = Color(0xFF262626)
    val Grey = Color(0xFFA0A0A0)
    val Green = Color(0xFF22C55E)
    val Red = Color(0xFFEF4444)
    val Orange = Color(0xFFF59E0B)
}

private val Dark = darkColorScheme(
    primary = Brand.Yellow, onPrimary = Brand.Black, primaryContainer = Brand.YellowBright, onPrimaryContainer = Brand.Black,
    secondary = Brand.Orange, onSecondary = Brand.Black,
    tertiary = Brand.Green, onTertiary = Brand.Black,
    error = Brand.Red, onError = Brand.White,
    background = Brand.Black, onBackground = Brand.White,
    surface = Brand.Black2, onSurface = Brand.White,
    surfaceVariant = Brand.GreyDark, onSurfaceVariant = Brand.Grey,
    surfaceContainer = Brand.Black2, surfaceContainerHigh = Brand.GreyDark, surfaceContainerHighest = Color(0xFF303030),
    surfaceContainerLow = Color(0xFF131313), surfaceContainerLowest = Brand.Black,
    outline = Color(0xFF3A3A3A), outlineVariant = Color(0xFF2C2C2C),
)

private val Light = lightColorScheme(
    primary = Color(0xFF8A6D00), onPrimary = Brand.White, primaryContainer = Brand.Yellow, onPrimaryContainer = Brand.Black,
    secondary = Color(0xFFB45309), tertiary = Color(0xFF15803D),
    error = Color(0xFFDC2626),
    background = Color(0xFFF7F7F5), onBackground = Brand.Black,
    surface = Brand.White, onSurface = Brand.Black,
    surfaceVariant = Color(0xFFEDEDEA), onSurfaceVariant = Color(0xFF555555),
    surfaceContainer = Brand.White, surfaceContainerHigh = Color(0xFFF0F0EC),
)

private val AppTypography = Typography().let { t ->
    t.copy(
        displaySmall = t.displaySmall.copy(fontWeight = FontWeight.Black),
        headlineLarge = t.headlineLarge.copy(fontWeight = FontWeight.Black),
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
        headlineSmall = t.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = t.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
    )
}

val LocalReduceMotion = compositionLocalOf { false }

val TimerDigits = TextStyle(fontSize = 64.sp, fontWeight = FontWeight.Black)

@Composable
fun SmartTrainerTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, typography = AppTypography, content = content)
}
