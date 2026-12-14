package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldDark,
    secondary = TurquoiseSecondary,
    onSecondary = Color.White,
    secondaryContainer = TurquoiseContainer,
    onSecondaryContainer = EmeraldDark,
    tertiary = WheatAccent,
    onTertiary = Color.White,
    tertiaryContainer = WheatLight,
    onTertiaryContainer = WheatDark,
    background = IvoryBackground,
    onBackground = ForestText,
    surface = IvorySurface,
    onSurface = ForestText,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = ForestTextMuted,
    outline = WheatBorder,
    outlineVariant = WheatBorder.copy(alpha = 0.65f),
    error = BurgundyAlert,
    onError = Color.White,
    errorContainer = BurgundyAlertBg,
    onErrorContainer = BurgundyAlert
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun HamaServicesTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
