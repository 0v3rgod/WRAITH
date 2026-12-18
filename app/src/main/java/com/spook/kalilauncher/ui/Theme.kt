package com.spook.kalilauncher.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// ── Paleta SPOOK (mesma do app SPOOK/PentestLink) ──────────────────────────
val SpookPink = Color(0xFFFF4D9A)        // primary
val SpookViolet = Color(0xFFE040FB)      // primary variant
val SpookCyan = Color(0xFF5CE1E6)        // secondary
val SpookOrange = Color(0xFFFF7A45)      // accent / tertiary
val SpookError = Color(0xFFFF5C6C)
val SpookLime = Color(0xFF9CFF57)        // neon extra
val SpookAmber = Color(0xFFFFC400)

val SpookBackground = Color(0xFF0B0A12)
val SpookSurface = Color(0xFF16141F)
val SpookSurfaceVariant = Color(0xFF1E1C2A)
val SpookOnSurface = Color(0xFFF4F1FF)
val SpookOnSurfaceVariant = Color(0xFFB8B4C8)
val SpookOutline = Color(0xFF3A3648)

private val SpookScheme = darkColorScheme(
    primary = SpookPink,
    onPrimary = SpookBackground,
    secondary = SpookCyan,
    onSecondary = SpookBackground,
    tertiary = SpookOrange,
    onTertiary = SpookBackground,
    background = SpookBackground,
    onBackground = SpookOnSurface,
    surface = SpookSurface,
    onSurface = SpookOnSurface,
    surfaceVariant = SpookSurfaceVariant,
    onSurfaceVariant = SpookOnSurfaceVariant,
    error = SpookError,
    onError = SpookBackground,
    outline = SpookOutline,
)

val SpookShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun KaliTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SpookScheme,
        shapes = SpookShapes,
        typography = Typography,
        content = content,
    )
}
