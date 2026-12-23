package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WebClonerLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = SurfaceWhite,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = EmeraldDark,
    onSecondary = SurfaceWhite,
    secondaryContainer = EmeraldTint,
    onSecondaryContainer = EmeraldDeep,
    tertiary = ProRed,
    onTertiary = SurfaceWhite,
    tertiaryContainer = ProRedSoft,
    onTertiaryContainer = ProRedDark,
    error = ProRed,
    onError = SurfaceWhite,
    errorContainer = ProRedTint,
    onErrorContainer = ProRedDark,
    background = BackgroundGray,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = TextSecondary,
    outline = BorderLight,
    outlineVariant = BorderLight,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun WebClonerTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = WebClonerLightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
