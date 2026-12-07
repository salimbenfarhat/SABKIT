package dev.sabkit.sabprompter

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// SABKIT Brand Tokens
val SabBrandBlack = Color(0xFF000000)
val SabBrandWhite = Color(0xFFFFFFFF)
val SabBrandGold = Color(0xFFD4AF37)

// Surfaces
val SabBg = Color(0xFF000000)
val SabSurface = Color(0xFF121212)
val SabSurfaceElevated = Color(0xFF1C1C1C)
val SabSurfaceHover = Color(0xFF282828)

// Borders
val SabBorder = Color(0xFF353535)
val SabBorderControl = Color(0xFF767676)

// Text
val SabTextPrimary = Color(0xFFFFFFFF)
val SabTextSecondary = Color(0xFFCCCCCC)
val SabTextMuted = Color(0xFFA3A3A3)

// Accent (SABLAB Gold)
val SabAccent = Color(0xFFD4AF37)
val SabAccentHover = Color(0xFFE7C65D)
val SabAccentSoft = Color(0xFF30270F)
val SabAccentText = Color(0xFFD4AF37)
val SabOnAccent = Color(0xFF000000)

// Status
val SabSuccess = Color(0xFFFFFFFF)
val SabError = Color(0xFFFF4D4D)

private val SabColorScheme = darkColorScheme(
    primary = SabAccent,
    onPrimary = SabOnAccent,
    background = SabBg,
    onBackground = SabTextPrimary,
    surface = SabSurface,
    onSurface = SabTextPrimary,
    surfaceVariant = SabSurfaceElevated,
    onSurfaceVariant = SabTextSecondary,
    outline = SabBorder,
    outlineVariant = SabBorderControl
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
fun SabkitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SabColorScheme,
        typography = SabTypography,
        shapes = SabShapes,
        content = content
    )
}
