package com.tastyorder.lostfound.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val BrightColorScheme = lightColorScheme(
    primary = Color(0xFFFF6B35),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5DA),
    onPrimaryContainer = Color(0xFF4A1900),
    secondary = Color(0xFF00A896),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6F5F1),
    onSecondaryContainer = Color(0xFF003831),
    tertiary = Color(0xFF3A86FF),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDCE9FF),
    onTertiaryContainer = Color(0xFF00265E),
    background = Color(0xFFFFFBF7),
    onBackground = Color(0xFF1F242D),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1F242D),
    surfaceVariant = Color(0xFFF3F4F8),
    onSurfaceVariant = Color(0xFF5A6375),
    outline = Color(0xFFE0E4EC),
    error = Color(0xFFE63946),
    onError = Color.White,
    errorContainer = Color(0xFFFFE5E8),
    onErrorContainer = Color(0xFF6B0913)
)

private val AppTypography = Typography(
    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun TastyOrderTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BrightColorScheme,
        typography = AppTypography,
        content = content
    )
}
