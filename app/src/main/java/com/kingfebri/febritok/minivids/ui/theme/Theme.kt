package com.kingfebri.febritok.minivids.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MiniVidsColors {
    val Background = Color(0xFF000000)
    val Surface = Color(0xFF121214)
    val SurfaceElevated = Color(0xFF1C1C20)
    val Border = Color(0xFF2B2B31)
    val AccentRed = Color(0xFFFE2C55)
    val AccentCyan = Color(0xFF25F4EE)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB3B3BC)
    val TextMuted = Color(0xFF7B7B85)
    val NavBarBackground = Color(0xFF09090B)
    val Watermark = Color(0x9EFFFFFF)
}

private val MiniVidsDarkColorScheme = darkColorScheme(
    primary = MiniVidsColors.AccentRed,
    onPrimary = Color.White,
    secondary = MiniVidsColors.AccentCyan,
    onSecondary = Color.Black,
    background = MiniVidsColors.Background,
    onBackground = MiniVidsColors.TextPrimary,
    surface = MiniVidsColors.Surface,
    onSurface = MiniVidsColors.TextPrimary,
    surfaceVariant = MiniVidsColors.SurfaceElevated,
    onSurfaceVariant = MiniVidsColors.TextSecondary,
    outline = MiniVidsColors.Border
)

@Composable
fun MiniVidsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MiniVidsDarkColorScheme,
        content = content
    )
}
