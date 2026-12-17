package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SproutEmerald,
    onPrimary = Color.White,
    primaryContainer = SproutEmeraldSoft,
    onPrimaryContainer = SproutEmeraldOnSoft,
    secondary = SkyCerulean,
    onSecondary = Color.White,
    secondaryContainer = SkyCeruleanSoft,
    onSecondaryContainer = SkyCeruleanOnSoft,
    tertiary = SunnyAmber,
    onTertiary = InkCharcoal,
    tertiaryContainer = SunnyAmberSoft,
    onTertiaryContainer = SunnyAmberOnSoft,
    error = GentleCoral,
    onError = Color.White,
    errorContainer = GentleCoralSoft,
    onErrorContainer = GentleCoralOnSoft,
    background = WarmCream,
    onBackground = InkCharcoal,
    surface = WarmPaper,
    onSurface = InkCharcoal,
    surfaceVariant = WarmSand,
    onSurfaceVariant = InkMuted,
    outline = WarmBorder,
    outlineVariant = Color(0xFFDCECE0)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF42C994),
    onPrimary = Color(0xFF053322),
    primaryContainer = Color(0xFF0E5138),
    onPrimaryContainer = Color(0xFFD2FAE8),
    secondary = Color(0xFF6BC9E8),
    onSecondary = Color(0xFF063142),
    secondaryContainer = Color(0xFF13485C),
    onSecondaryContainer = Color(0xFFD7F4FC),
    tertiary = Color(0xFFFFC857),
    onTertiary = Color(0xFF452A00),
    tertiaryContainer = Color(0xFF613D00),
    onTertiaryContainer = Color(0xFFFFF0D1),
    error = Color(0xFFFF8F7E),
    onError = Color(0xFF5A140B),
    errorContainer = Color(0xFF7A2419),
    onErrorContainer = Color(0xFFFFE5E0),
    background = TwilightBg,
    onBackground = TwilightText,
    surface = TwilightSurface,
    onSurface = TwilightText,
    surfaceVariant = TwilightCard,
    onSurfaceVariant = TwilightMuted,
    outline = TwilightBorder,
    outlineVariant = Color(0xFF213C31)
)

val NumberSproutShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun NumberSproutTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = NumberSproutShapes,
        content = content
    )
}
