package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CloudPhoneDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = OnDeepCyan,
    secondary = CloudIndigo,
    onSecondary = ObsidianVoid,
    secondaryContainer = DeepIndigoContainer,
    onSecondaryContainer = OnDeepIndigo,
    tertiary = EmeraldLive,
    onTertiary = ObsidianVoid,
    tertiaryContainer = EmeraldLiveContainer,
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    outline = SlateBorder,
    outlineVariant = Color(0xFF1F2A3E),
    error = CoralAlert,
    onError = Color.White,
    errorContainer = CoralContainer,
    onErrorContainer = Color(0xFFFECDD3)
)

private val CloudPhoneLightColorScheme = lightColorScheme(
    primary = CloudLightPrimary,
    onPrimary = Color.White,
    primaryContainer = CloudLightPrimaryContainer,
    onPrimaryContainer = CloudLightOnPrimaryContainer,
    secondary = CloudLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF1E1B4B),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF064E3B),
    background = CloudLightBg,
    onBackground = CloudLightText,
    surface = CloudLightSurface,
    onSurface = CloudLightText,
    surfaceVariant = CloudLightSurfaceVariant,
    onSurfaceVariant = CloudLightTextSecondary,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = CloudLightSurface,
    surfaceContainerHigh = CloudLightSurfaceVariant,
    outline = CloudLightBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFE11D48),
    onError = Color.White
)

val CloudPhoneShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun CloudPhoneTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CloudPhoneDarkColorScheme else CloudPhoneLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CloudPhoneTypography,
        shapes = CloudPhoneShapes,
        content = content
    )
}
