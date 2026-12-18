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
import com.example.domain.gamification.SeasonalCalendar
import com.example.domain.gamification.SeasonalEvent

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

private fun seasonalLightColorScheme(season: SeasonalEvent) = when (season) {
    SeasonalEvent.NONE -> LightColorScheme
    SeasonalEvent.VALENTINES -> LightColorScheme.copy(
        primary = Color(0xFFC2185B),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFD9E8),
        onPrimaryContainer = Color(0xFF5D0A2B),
        secondary = Color(0xFFE84A7F),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFE5EE),
        onSecondaryContainer = Color(0xFF6B1033),
        background = Color(0xFFFFF7FA),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFFDEBF1),
        outline = Color(0xFFF0C6D6),
        outlineVariant = Color(0xFFF8DCE7)
    )
    SeasonalEvent.EASTER -> LightColorScheme.copy(
        primary = Color(0xFF6D42C7),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFEDE4FF),
        onPrimaryContainer = Color(0xFF2D1263),
        secondary = Color(0xFF1F9E78),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD9F7EC),
        onSecondaryContainer = Color(0xFF0A4A36),
        tertiary = Color(0xFFE09F1F),
        tertiaryContainer = Color(0xFFFFF3C4),
        onTertiaryContainer = Color(0xFF4F3400),
        background = Color(0xFFFAF7FF),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFF3ECFF),
        outline = Color(0xFFD8C9F2),
        outlineVariant = Color(0xFFEAE1FA)
    )
    SeasonalEvent.HEART_AVERSARY -> LightColorScheme.copy(
        primary = Color(0xFFD81E5B),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDCE8),
        onPrimaryContainer = Color(0xFF680A2A),
        secondary = Color(0xFF0D9488),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD6F7F2),
        onSecondaryContainer = Color(0xFF084C46),
        tertiary = Color(0xFFF59E0B),
        tertiaryContainer = Color(0xFFFFF0C2),
        onTertiaryContainer = Color(0xFF5C3800),
        background = Color(0xFFFFF8FA),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFFFEDF2),
        outline = Color(0xFFF2C2D4),
        outlineVariant = Color(0xFFFBE0EA)
    )
    SeasonalEvent.HALLOWEEN -> LightColorScheme.copy(
        primary = Color(0xFFD95309),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFE5D0),
        onPrimaryContainer = Color(0xFF5C1E00),
        secondary = Color(0xFF6B21A8),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF1E4FF),
        onSecondaryContainer = Color(0xFF340C59),
        background = Color(0xFFFCF8FF),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFF5ECFB),
        outline = Color(0xFFDECBE8),
        outlineVariant = Color(0xFFEDE0F5)
    )
    SeasonalEvent.CHRISTMAS -> LightColorScheme.copy(
        primary = Color(0xFF157A46),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD7F5E3),
        onPrimaryContainer = Color(0xFF073E22),
        secondary = Color(0xFFC62828),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFE2E2),
        onSecondaryContainer = Color(0xFF6B0F0F),
        tertiary = Color(0xFFD99407),
        tertiaryContainer = Color(0xFFFFF0C7),
        onTertiaryContainer = Color(0xFF4F3300),
        background = Color(0xFFF6FBF9),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE9F4F0),
        outline = Color(0xFFC6DED5),
        outlineVariant = Color(0xFFDCEEE7)
    )
}

private fun seasonalDarkColorScheme(season: SeasonalEvent) = when (season) {
    SeasonalEvent.NONE -> DarkColorScheme
    SeasonalEvent.VALENTINES -> DarkColorScheme.copy(
        primary = Color(0xFFFF7AA8),
        onPrimary = Color(0xFF3F061D),
        primaryContainer = Color(0xFF5E1636),
        onPrimaryContainer = Color(0xFFFFD9E8),
        secondary = Color(0xFFFFA3C2),
        background = Color(0xFF1A0E16),
        surface = Color(0xFF251621),
        surfaceVariant = Color(0xFF331E2D),
        outline = Color(0xFF523247)
    )
    SeasonalEvent.EASTER -> DarkColorScheme.copy(
        primary = Color(0xFFC4A6FF),
        onPrimary = Color(0xFF230C4F),
        primaryContainer = Color(0xFF3D2470),
        onPrimaryContainer = Color(0xFFEDE4FF),
        secondary = Color(0xFF5CE0B8),
        background = Color(0xFF151122),
        surface = Color(0xFF201A32),
        surfaceVariant = Color(0xFF2D2545),
        outline = Color(0xFF4A3F6B)
    )
    SeasonalEvent.HEART_AVERSARY -> DarkColorScheme.copy(
        primary = Color(0xFFFF75A0),
        onPrimary = Color(0xFF42061B),
        primaryContainer = Color(0xFF631736),
        onPrimaryContainer = Color(0xFFFFDCE8),
        secondary = Color(0xFF5EEAD4),
        tertiary = Color(0xFFFFD166),
        background = Color(0xFF1B1018),
        surface = Color(0xFF271823),
        surfaceVariant = Color(0xFF362131),
        outline = Color(0xFF57354D)
    )
    SeasonalEvent.HALLOWEEN -> DarkColorScheme.copy(
        primary = Color(0xFFFF9248),
        onPrimary = Color(0xFF3B1300),
        primaryContainer = Color(0xFF5C2606),
        onPrimaryContainer = Color(0xFFFFE5D0),
        secondary = Color(0xFFC084FC),
        background = Color(0xFF140D1E),
        surface = Color(0xFF1F162D),
        surfaceVariant = Color(0xFF2C2040),
        outline = Color(0xFF4B3769)
    )
    SeasonalEvent.CHRISTMAS -> DarkColorScheme.copy(
        primary = Color(0xFF5BE09A),
        onPrimary = Color(0xFF043019),
        primaryContainer = Color(0xFF114D2E),
        onPrimaryContainer = Color(0xFFD7F5E3),
        secondary = Color(0xFFFF7B7B),
        secondaryContainer = Color(0xFF5E1B1B),
        onSecondaryContainer = Color(0xFFFFE2E2),
        background = Color(0xFF0C1A16),
        surface = Color(0xFF142721),
        surfaceVariant = Color(0xFF1E362E),
        outline = Color(0xFF315246)
    )
}

@Composable
fun NumberSproutTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    activeSeason: SeasonalEvent = SeasonalCalendar.currentSeason(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        seasonalDarkColorScheme(activeSeason)
    } else {
        seasonalLightColorScheme(activeSeason)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = NumberSproutShapes,
        content = content
    )
}
