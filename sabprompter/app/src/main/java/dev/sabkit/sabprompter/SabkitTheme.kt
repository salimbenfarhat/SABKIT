package dev.sabkit.sabprompter

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// SABKIT Brand Core Tokens
val SabBrandBlack = Color(0xFF0A0A0C)
val SabBrandWhite = Color(0xFFFAFAFC)
val SabBrandGold = Color(0xFFD4AF37)
val SabBrandGoldLight = Color(0xFFB89218)

// Dark Theme Surfaces
val SabBgDark = Color(0xFF0A0A0C)
val SabSurfaceDark = Color(0xFF121216)
val SabSurfaceElevatedDark = Color(0xFF1C1C24)

// Light Theme Surfaces
val SabBgLight = Color(0xFFF8F9FA)
val SabSurfaceLight = Color(0xFFFFFFFF)
val SabSurfaceElevatedLight = Color(0xFFF1F3F5)

// Borders
val SabBorderDark = Color(0xFF2E2E38)
val SabBorderLight = Color(0xFFE9ECEF)

// Text Colors
val SabTextPrimaryDark = Color(0xFFF8F9FA)
val SabTextSecondaryDark = Color(0xFFCED4DA)
val SabTextMutedDark = Color(0xFF868E96)

val SabTextPrimaryLight = Color(0xFF1A1A1E)
val SabTextSecondaryLight = Color(0xFF495057)
val SabTextMutedLight = Color(0xFF868E96)

// Active Theme State Resolvers
var isDarkThemeGlobal = true

val SabBg: Color @Composable get() = if (isDarkThemeGlobal) SabBgDark else SabBgLight
val SabSurface: Color @Composable get() = if (isDarkThemeGlobal) SabSurfaceDark else SabSurfaceLight
val SabSurfaceElevated: Color @Composable get() = if (isDarkThemeGlobal) SabSurfaceElevatedDark else SabSurfaceElevatedLight
val SabBorder: Color @Composable get() = if (isDarkThemeGlobal) SabBorderDark else SabBorderLight
val SabBorderControl: Color @Composable get() = if (isDarkThemeGlobal) Color(0xFF4A4A58) else Color(0xFFCED4DA)

val SabTextPrimary: Color @Composable get() = if (isDarkThemeGlobal) SabTextPrimaryDark else SabTextPrimaryLight
val SabTextSecondary: Color @Composable get() = if (isDarkThemeGlobal) SabTextSecondaryDark else SabTextSecondaryLight
val SabTextMuted: Color @Composable get() = if (isDarkThemeGlobal) SabTextMutedDark else SabTextMutedLight

val SabAccent = SabBrandGold
val SabAccentSoft: Color @Composable get() = if (isDarkThemeGlobal) Color(0xFF2E250E) else Color(0xFFFFF9E6)
val SabAccentText: Color @Composable get() = if (isDarkThemeGlobal) SabBrandGold else SabBrandGoldLight
val SabOnAccent = Color(0xFF000000)

private val SabDarkColorScheme = darkColorScheme(
    primary = SabAccent,
    onPrimary = SabOnAccent,
    background = SabBgDark,
    onBackground = SabTextPrimaryDark,
    surface = SabSurfaceDark,
    onSurface = SabTextPrimaryDark,
    surfaceVariant = SabSurfaceElevatedDark,
    onSurfaceVariant = SabTextSecondaryDark,
    outline = SabBorderDark,
    outlineVariant = SabBorderDark
)

private val SabLightColorScheme = lightColorScheme(
    primary = SabAccent,
    onPrimary = SabOnAccent,
    background = SabBgLight,
    onBackground = SabTextPrimaryLight,
    surface = SabSurfaceLight,
    onSurface = SabTextPrimaryLight,
    surfaceVariant = SabSurfaceElevatedLight,
    onSurfaceVariant = SabTextSecondaryLight,
    outline = SabBorderLight,
    outlineVariant = SabBorderLight
)

private val SabTypography = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal)
)

private val SabShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)

@Composable
fun SabkitTheme(
    darkTheme: Boolean = isDarkThemeGlobal,
    content: @Composable () -> Unit
) {
    isDarkThemeGlobal = darkTheme
    val colorScheme = if (darkTheme) SabDarkColorScheme else SabLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SabTypography,
        shapes = SabShapes,
        content = content,
    )
}
