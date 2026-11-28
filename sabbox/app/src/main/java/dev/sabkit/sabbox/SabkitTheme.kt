package dev.sabkit.sabbox

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Surfaces
val SabBg = Color(0xFF0A0A0F)
val SabSurface = Color(0xFF14141F)
val SabSurfaceElevated = Color(0xFF1E1E2E)
val SabBorder = Color(0xFF2A2A3C)

// Texte
val SabTextPrimary = Color(0xFFF0F0F5)
val SabTextSecondary = Color(0xFF9090A8)
val SabTextMuted = Color(0xFF5A5A72)

// Accent
val SabAccent = Color(0xFF7C5CFC)
val SabAccentSoft = Color(0x207C5CFC)
val SabAccentText = Color(0xFFC4B5FF)

// Sémantique
val SabSuccess = Color(0xFF34D399)
val SabError = Color(0xFFF87171)

private val SabColorScheme = darkColorScheme(
    primary = SabAccent,
    onPrimary = Color.White,
    background = SabBg,
    onBackground = SabTextPrimary,
    surface = SabSurface,
    onSurface = SabTextPrimary,
    surfaceVariant = SabSurfaceElevated,
    onSurfaceVariant = SabTextSecondary,
    outline = SabBorder,
)

private val SabTypography = Typography(
    headlineSmall = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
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
        content = content,
    )
}