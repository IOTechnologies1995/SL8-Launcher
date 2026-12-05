package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val Sl8DarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = CyanSubtle,
    onPrimaryContainer = CyanBright,
    secondary = CyberWhite,
    onSecondary = ObsidianVoid,
    secondaryContainer = ObsidianElevated,
    onSecondaryContainer = CyberWhite,
    tertiary = TitaniumSilver,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = CyberWhite,
    surface = ObsidianSurface,
    onSurface = CyberWhite,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TitaniumSilver,
    outline = GunmetalSilver,
    outlineVariant = HairlineSilver
)

private val Sl8Shapes = Shapes(
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

@Composable
fun Sl8Theme(
    personalization: Sl8Personalization? = null,
    content: @Composable () -> Unit
) {
    val scheme = if (personalization == null || (personalization.pack == Sl8ThemePack.CYBER_CYAN && personalization.accent == ElectricCyan)) Sl8DarkColorScheme else Sl8DarkColorScheme.copy(
        primary = personalization.accent,
        onPrimary = if (personalization.accent.red * 0.299f + personalization.accent.green * 0.587f + personalization.accent.blue * 0.114f > 0.5f) ObsidianVoid else CyberWhite,
        surface = androidx.compose.ui.graphics.Color(personalization.pack.surface),
        primaryContainer = personalization.accent.copy(alpha = 0.15f),
        onPrimaryContainer = personalization.accent
    )
    androidx.compose.runtime.CompositionLocalProvider(LocalSl8Personalization provides personalization) {
    MaterialTheme(
        colorScheme = scheme,
        typography = Sl8Typography,
        shapes = Sl8Shapes,
        content = content
    )
    }
}
