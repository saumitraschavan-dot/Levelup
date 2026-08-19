package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SystemColorScheme = darkColorScheme(
    primary = CyanGlow,
    onPrimary = SystemBackground,
    primaryContainer = ElectricBlue.copy(alpha = 0.3f),
    onPrimaryContainer = SoftBlue,
    secondary = ShadowPurple,
    onSecondary = TextPrimary,
    secondaryContainer = ShadowPurple.copy(alpha = 0.25f),
    onSecondaryContainer = ShadowPurpleGlow,
    tertiary = ElectricBlue,
    onTertiary = TextPrimary,
    background = SystemBackground,
    onBackground = TextPrimary,
    surface = SystemSurface,
    onSurface = TextPrimary,
    surfaceVariant = SystemSurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = SystemBorder,
    outlineVariant = SystemBorderGlow.copy(alpha = 0.4f),
    error = SystemError,
    onError = TextPrimary
)

@Composable
fun SystemTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SystemColorScheme,
        typography = Typography,
        content = content
    )
}
