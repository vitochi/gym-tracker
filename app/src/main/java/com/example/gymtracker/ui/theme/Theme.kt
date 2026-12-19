package com.example.gymtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Volt,
    onPrimary = OnVolt,
    primaryContainer = VoltContainer,
    onPrimaryContainer = OnVoltContainer,
    secondary = Ember,
    onSecondary = OnEmber,
    secondaryContainer = EmberContainer,
    onSecondaryContainer = OnEmberContainer,
    tertiary = Recovery,
    onTertiary = OnRecovery,
    tertiaryContainer = RecoveryContainer,
    onTertiaryContainer = OnRecoveryContainer,
    background = InkBackground,
    onBackground = InkOnSurface,
    surface = InkSurface,
    onSurface = InkOnSurface,
    surfaceVariant = InkOutlineVariant,
    onSurfaceVariant = InkOnSurfaceVariant,
    surfaceDim = InkBackground,
    surfaceBright = InkSurfaceHighest,
    surfaceContainerLowest = ColorTokens.DarkLowest,
    surfaceContainerLow = InkSurface,
    surfaceContainer = InkSurfaceContainer,
    surfaceContainerHigh = InkSurfaceHigh,
    surfaceContainerHighest = InkSurfaceHighest,
    outline = InkOutline,
    outlineVariant = InkOutlineVariant,
    error = InkError,
    onError = InkOnError,
    errorContainer = InkErrorContainer,
    onErrorContainer = InkOnErrorContainer,
    inverseSurface = InkOnSurface,
    inverseOnSurface = InkSurfaceHighest,
    inversePrimary = Olive,
    scrim = ColorTokens.Scrim,
)

private val LightColorScheme = lightColorScheme(
    primary = Olive,
    onPrimary = OnOlive,
    primaryContainer = OliveContainer,
    onPrimaryContainer = OnOliveContainer,
    secondary = Rust,
    onSecondary = OnRust,
    secondaryContainer = RustContainer,
    onSecondaryContainer = OnRustContainer,
    tertiary = Teal,
    onTertiary = OnTeal,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = OnTealContainer,
    background = PaperBackground,
    onBackground = PaperOnSurface,
    surface = PaperSurface,
    onSurface = PaperOnSurface,
    surfaceVariant = PaperOutlineVariant,
    onSurfaceVariant = PaperOnSurfaceVariant,
    surfaceDim = PaperSurfaceHighest,
    surfaceBright = PaperBackground,
    surfaceContainerLowest = ColorTokens.LightLowest,
    surfaceContainerLow = PaperSurfaceContainer,
    surfaceContainer = PaperSurfaceContainer,
    surfaceContainerHigh = PaperSurfaceHigh,
    surfaceContainerHighest = PaperSurfaceHighest,
    outline = PaperOutline,
    outlineVariant = PaperOutlineVariant,
    error = PaperError,
    onError = PaperOnError,
    errorContainer = PaperErrorContainer,
    onErrorContainer = PaperOnErrorContainer,
    inverseSurface = PaperOnSurface,
    inverseOnSurface = PaperBackground,
    inversePrimary = Volt,
    scrim = ColorTokens.Scrim,
)

@Composable
fun GymTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = GymTypography,
        shapes = GymShapes,
        content = content,
    )
}

private object ColorTokens {
    val DarkLowest = androidx.compose.ui.graphics.Color(0xFF0A0D06)
    val LightLowest = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    val Scrim = androidx.compose.ui.graphics.Color(0xFF000000)
}
