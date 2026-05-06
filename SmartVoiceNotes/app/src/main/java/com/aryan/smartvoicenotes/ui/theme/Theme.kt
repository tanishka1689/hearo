package com.aryan.smartvoicenotes.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = AppPrimary,
    onPrimary = AppSurface,
    primaryContainer = AppPrimarySoft,
    onPrimaryContainer = AppTextPrimary,
    tertiary = AppAccent,
    onTertiary = AppSurface,
    background = AppBackground,
    onBackground = AppTextPrimary,
    surface = AppSurface,
    onSurface = AppTextPrimary,
    surfaceVariant = AppSurfaceAlt,
    onSurfaceVariant = AppSecondaryText,
    outline = AppDivider,
    outlineVariant = AppDivider
)

@Composable
fun SmartVoiceNotesTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        shapes = AppShapes,
        typography = Typography,
        content = content
    )
}
