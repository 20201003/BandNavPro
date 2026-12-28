package com.bandnav.pro.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ObsidianBg = Color(0xFF070A0F)
val CardSurface = Color(0xFF111722)
val CardSurfaceHigh = Color(0xFF1A2333)
val CardBorder = Color(0xFF253147)
val ElectricLime = Color(0xFFC6FF00)
val HudCyan = Color(0xFF00E5FF)
val NotifOrange = Color(0xFFFF9500)
val TextPrimary = Color(0xFFF4F7FB)
val TextSecondary = Color(0xFF8E9BB0)
val StatusGreen = Color(0xFF2EE59D)
val StatusAmber = Color(0xFFFFB74D)

private val BandNavDarkColors = darkColorScheme(
    primary = ElectricLime,
    onPrimary = Color(0xFF0A0E00),
    secondary = HudCyan,
    onSecondary = Color(0xFF001418),
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder
)

@Composable
fun BandNavTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BandNavDarkColors,
        content = content
    )
}
