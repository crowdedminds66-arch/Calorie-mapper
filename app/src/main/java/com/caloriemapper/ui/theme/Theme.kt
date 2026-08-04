package com.caloriemapper.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Brand colours
val Coral = Color(0xFFFF6B6B)
val CoralLight = Color(0xFFFFE5E5)
val Mint = Color(0xFF4ECDC4)
val MintLight = Color(0xFFE0FAF8)
val Sun = Color(0xFFFFD93D)
val SunLight = Color(0xFFFFF9DC)
val Grape = Color(0xFFA78BFA)
val GrapeLight = Color(0xFFEDE9FE)
val Sky = Color(0xFF60A5FA)
val Lime = Color(0xFF84CC16)
val Pink = Color(0xFFF472B6)
val Peach = Color(0xFFFB923C)
val BgCream = Color(0xFFFFF8F0)
val CardBorder = Color(0xFFF3E8D8)
val TextPrimary = Color(0xFF1F2937)
val TextMuted = Color(0xFF6B7280)

private val LightColorScheme = lightColorScheme(
    primary = Coral,
    onPrimary = Color.White,
    primaryContainer = CoralLight,
    onPrimaryContainer = Color(0xFF7F1D1D),
    secondary = Mint,
    onSecondary = Color.White,
    secondaryContainer = MintLight,
    tertiary = Grape,
    background = BgCream,
    surface = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = CardBorder,
)

val CalorieTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 32.sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 0.5.sp),
)

val CalorieShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun CalorieMapperTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = CalorieTypography,
        shapes = CalorieShapes,
        content = content,
    )
}
