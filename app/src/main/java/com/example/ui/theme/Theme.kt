package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SamarthCyberColorScheme = darkColorScheme(
    primary = CyberGlowCyan,
    onPrimary = CyberVoid,
    primaryContainer = CyberPanelElevated,
    onPrimaryContainer = CyberSilver,
    secondary = CyberElectricBlue,
    onSecondary = CyberVoid,
    secondaryContainer = CyberPanelDark,
    onSecondaryContainer = CyberSilver,
    tertiary = CyberEmerald,
    onTertiary = CyberVoid,
    tertiaryContainer = CyberPanelElevated,
    onTertiaryContainer = CyberEmerald,
    background = CyberVoid,
    onBackground = CyberSilver,
    surface = CyberDeepNavy,
    onSurface = CyberSilver,
    surfaceVariant = CyberPanelDark,
    onSurfaceVariant = CyberTextMuted,
    surfaceContainerLowest = CyberVoid,
    surfaceContainerLow = CyberDeepNavy,
    surfaceContainer = CyberPanelDark,
    surfaceContainerHigh = CyberPanelElevated,
    outline = CyberBorderBlue,
    outlineVariant = CyberBorderBlue.copy(alpha = 0.45f),
    error = CyberCoral,
    onError = CyberVoid,
)

private val SamarthShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun SamarthTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SamarthCyberColorScheme,
        typography = SamarthTypography,
        shapes = SamarthShapes,
        content = content,
    )
}
