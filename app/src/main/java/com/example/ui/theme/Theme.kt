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
    secondary = BrushedSilver,
    onSecondary = ObsidianVoid,
    secondaryContainer = ObsidianElevated,
    onSecondaryContainer = BrushedSilver,
    tertiary = TitaniumSilver,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = BrushedSilver,
    surface = ObsidianSurface,
    onSurface = BrushedSilver,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TitaniumSilver,
    outline = GunmetalSilver,
    outlineVariant = HairlineSilver
)

private val Sl8Shapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun Sl8Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = Sl8DarkColorScheme,
        typography = Sl8Typography,
        shapes = Sl8Shapes,
        content = content
    )
}
