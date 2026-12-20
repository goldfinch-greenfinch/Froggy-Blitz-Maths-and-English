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
    SeasonalEvent.NEW_YEAR -> LightColorScheme.copy(
        primary = Color(0xFF3730A3),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE0E7FF),
        onPrimaryContainer = Color(0xFF1E1B4B),
        secondary = Color(0xFFC28A00),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFF5CC),
        onSecondaryContainer = Color(0xFF523900),
        background = Color(0xFFF7F8FF),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFEEF1FF),
        outline = Color(0xFFC7D2FE),
        outlineVariant = Color(0xFFE0E7FF)
    )
    SeasonalEvent.CHINESE_NEW_YEAR -> LightColorScheme.copy(
        primary = Color(0xFFC61D1D),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFE2DC),
        onPrimaryContainer = Color(0xFF6B0A0A),
        secondary = Color(0xFFD98A00),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFF2C2),
        onSecondaryContainer = Color(0xFF593800),
        background = Color(0xFFFFF8F5),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFFFEDE6),
        outline = Color(0xFFF3C6B8),
        outlineVariant = Color(0xFFFADFD6)
    )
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
    SeasonalEvent.RAMADAN -> LightColorScheme.copy(
        primary = Color(0xFF1E40AF),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDBEAFE),
        onPrimaryContainer = Color(0xFF172554),
        secondary = Color(0xFFD97706),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFEF3C7),
        onSecondaryContainer = Color(0xFF6B3500),
        background = Color(0xFFF5F8FF),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFEAF0FF),
        outline = Color(0xFFBFDBFE),
        outlineVariant = Color(0xFFDBEAFE)
    )
    SeasonalEvent.ST_PATRICKS -> LightColorScheme.copy(
        primary = Color(0xFF15803D),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDCFCE7),
        onPrimaryContainer = Color(0xFF064E3B),
        secondary = Color(0xFFD97706),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFEF3C7),
        onSecondaryContainer = Color(0xFF6B3500),
        background = Color(0xFFF4FDF7),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE6FAEE),
        outline = Color(0xFFBBF7D0),
        outlineVariant = Color(0xFFDCFCE7)
    )
    SeasonalEvent.HOLI -> LightColorScheme.copy(
        primary = Color(0xFFDB2777),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFCE7F3),
        onPrimaryContainer = Color(0xFF70103D),
        secondary = Color(0xFF0891B2),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFCFFAFE),
        onSecondaryContainer = Color(0xFF0E4759),
        tertiary = Color(0xFFEAB308),
        tertiaryContainer = Color(0xFFFEF9C3),
        onTertiaryContainer = Color(0xFF5C4200),
        background = Color(0xFFFFF8FC),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFFDF0F8),
        outline = Color(0xFFF5C2DF),
        outlineVariant = Color(0xFFFCE7F3)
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
    SeasonalEvent.SUMMER_SOLSTICE -> LightColorScheme.copy(
        primary = Color(0xFFD97706),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFF0C2),
        onPrimaryContainer = Color(0xFF5C3100),
        secondary = Color(0xFF0284C7),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE0F2FE),
        onSecondaryContainer = Color(0xFF0C4A6E),
        background = Color(0xFFFFFBF0),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFFFF4D6),
        outline = Color(0xFFFDE68A),
        outlineVariant = Color(0xFFFEF3C7)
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
    SeasonalEvent.SUMMER_CARNIVAL -> LightColorScheme.copy(
        primary = Color(0xFF0284C7),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE0F2FE),
        onPrimaryContainer = Color(0xFF0C4A6E),
        secondary = Color(0xFFF43F5E),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFE4E6),
        onSecondaryContainer = Color(0xFF881337),
        tertiary = Color(0xFFF59E0B),
        tertiaryContainer = Color(0xFFFEF3C7),
        onTertiaryContainer = Color(0xFF6B3500),
        background = Color(0xFFF4FBFF),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE6F6FF),
        outline = Color(0xFFBAE6FD),
        outlineVariant = Color(0xFFE0F2FE)
    )
    SeasonalEvent.MID_AUTUMN -> LightColorScheme.copy(
        primary = Color(0xFFB45309),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFEF3C7),
        onPrimaryContainer = Color(0xFF5C2800),
        secondary = Color(0xFF0F766E),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFCCFBF1),
        onSecondaryContainer = Color(0xFF114B46),
        background = Color(0xFFFFFAF2),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFFEF3DE),
        outline = Color(0xFFF5D099),
        outlineVariant = Color(0xFFFAE6C2)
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
    SeasonalEvent.BONFIRE_NIGHT -> LightColorScheme.copy(
        primary = Color(0xFFEA580C),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFEDD5),
        onPrimaryContainer = Color(0xFF7C2D12),
        secondary = Color(0xFFE11D48),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFE4E6),
        onSecondaryContainer = Color(0xFF881337),
        background = Color(0xFFFFF8F3),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFFFEFE3),
        outline = Color(0xFFFED7AA),
        outlineVariant = Color(0xFFFFEDD5)
    )
    SeasonalEvent.DIWALI -> LightColorScheme.copy(
        primary = Color(0xFFA21CAF),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFAE8FF),
        onPrimaryContainer = Color(0xFF581C87),
        secondary = Color(0xFFD97706),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFEF3C7),
        onSecondaryContainer = Color(0xFF6B3500),
        background = Color(0xFFFFF8FE),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFFBEEFF),
        outline = Color(0xFFF0ABFC),
        outlineVariant = Color(0xFFFAE8FF)
    )
    SeasonalEvent.THANKSGIVING -> LightColorScheme.copy(
        primary = Color(0xFFB45309),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFEF3C7),
        onPrimaryContainer = Color(0xFF5C2800),
        secondary = Color(0xFFB91C1C),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFEE2E2),
        onSecondaryContainer = Color(0xFF6B1010),
        background = Color(0xFFFFFAF3),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFFDF1DF),
        outline = Color(0xFFF2CFA0),
        outlineVariant = Color(0xFFFAE6C8)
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
    SeasonalEvent.WINTER_SOLSTICE -> LightColorScheme.copy(
        primary = Color(0xFF0E7490),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFCFFAFE),
        onPrimaryContainer = Color(0xFF164E63),
        secondary = Color(0xFF6D28D9),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFEDE9FE),
        onSecondaryContainer = Color(0xFF3B0764),
        background = Color(0xFFF3FBFF),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE6F6FC),
        outline = Color(0xFFA5F3FC),
        outlineVariant = Color(0xFFCFFAFE)
    )
}

private fun seasonalDarkColorScheme(season: SeasonalEvent) = when (season) {
    SeasonalEvent.NONE -> DarkColorScheme
    SeasonalEvent.NEW_YEAR -> DarkColorScheme.copy(
        primary = Color(0xFFFFD54F),
        onPrimary = Color(0xFF3B2A00),
        primaryContainer = Color(0xFF2E2A6E),
        onPrimaryContainer = Color(0xFFE0E7FF),
        secondary = Color(0xFFA5B4FC),
        background = Color(0xFF0E1026),
        surface = Color(0xFF171A38),
        surfaceVariant = Color(0xFF232852),
        outline = Color(0xFF3F4680)
    )
    SeasonalEvent.CHINESE_NEW_YEAR -> DarkColorScheme.copy(
        primary = Color(0xFFFF7A70),
        onPrimary = Color(0xFF4A0808),
        primaryContainer = Color(0xFF6B1414),
        onPrimaryContainer = Color(0xFFFFE2DC),
        secondary = Color(0xFFFFD166),
        background = Color(0xFF1F0D0C),
        surface = Color(0xFF2D1412),
        surfaceVariant = Color(0xFF3D1D1A),
        outline = Color(0xFF63322D)
    )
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
    SeasonalEvent.RAMADAN -> DarkColorScheme.copy(
        primary = Color(0xFF93C5FD),
        onPrimary = Color(0xFF0B1F4D),
        primaryContainer = Color(0xFF1E3A8A),
        onPrimaryContainer = Color(0xFFDBEAFE),
        secondary = Color(0xFFFCD34D),
        background = Color(0xFF0C142B),
        surface = Color(0xFF14203F),
        surfaceVariant = Color(0xFF1E2E57),
        outline = Color(0xFF364E85)
    )
    SeasonalEvent.ST_PATRICKS -> DarkColorScheme.copy(
        primary = Color(0xFF4ADE80),
        onPrimary = Color(0xFF052E16),
        primaryContainer = Color(0xFF14532D),
        onPrimaryContainer = Color(0xFFDCFCE7),
        secondary = Color(0xFFFCD34D),
        background = Color(0xFF0B1D13),
        surface = Color(0xFF122B1D),
        surfaceVariant = Color(0xFF1B3B28),
        outline = Color(0xFF2F5E43)
    )
    SeasonalEvent.HOLI -> DarkColorScheme.copy(
        primary = Color(0xFFF472B6),
        onPrimary = Color(0xFF4A0A28),
        primaryContainer = Color(0xFF6D1742),
        onPrimaryContainer = Color(0xFFFCE7F3),
        secondary = Color(0xFF22D3EE),
        background = Color(0xFF1C0F1C),
        surface = Color(0xFF29172A),
        surfaceVariant = Color(0xFF38203A),
        outline = Color(0xFF5C365E)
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
    SeasonalEvent.SUMMER_SOLSTICE -> DarkColorScheme.copy(
        primary = Color(0xFFFBBF24),
        onPrimary = Color(0xFF3F2300),
        primaryContainer = Color(0xFF613B05),
        onPrimaryContainer = Color(0xFFFFF0C2),
        secondary = Color(0xFF38BDF8),
        background = Color(0xFF1D160B),
        surface = Color(0xFF2B2112),
        surfaceVariant = Color(0xFF3B2E19),
        outline = Color(0xFF5E4A2A)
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
    SeasonalEvent.SUMMER_CARNIVAL -> DarkColorScheme.copy(
        primary = Color(0xFF38BDF8),
        onPrimary = Color(0xFF062C42),
        primaryContainer = Color(0xFF0E4A6B),
        onPrimaryContainer = Color(0xFFE0F2FE),
        secondary = Color(0xFFFB7185),
        background = Color(0xFF0C1A24),
        surface = Color(0xFF132736),
        surfaceVariant = Color(0xFF1C374C),
        outline = Color(0xFF305978)
    )
    SeasonalEvent.MID_AUTUMN -> DarkColorScheme.copy(
        primary = Color(0xFFFBBF24),
        onPrimary = Color(0xFF3D2100),
        primaryContainer = Color(0xFF5E3407),
        onPrimaryContainer = Color(0xFFFEF3C7),
        secondary = Color(0xFF2DD4BF),
        background = Color(0xFF141824),
        surface = Color(0xFF1D2333),
        surfaceVariant = Color(0xFF293147),
        outline = Color(0xFF465373)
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
    SeasonalEvent.BONFIRE_NIGHT -> DarkColorScheme.copy(
        primary = Color(0xFFFB923C),
        onPrimary = Color(0xFF431407),
        primaryContainer = Color(0xFF6B240C),
        onPrimaryContainer = Color(0xFFFFEDD5),
        secondary = Color(0xFFFB7185),
        background = Color(0xFF1B100E),
        surface = Color(0xFF291815),
        surfaceVariant = Color(0xFF3A231F),
        outline = Color(0xFF5E3932)
    )
    SeasonalEvent.DIWALI -> DarkColorScheme.copy(
        primary = Color(0xFFE879F9),
        onPrimary = Color(0xFF4A044E),
        primaryContainer = Color(0xFF6B1472),
        onPrimaryContainer = Color(0xFFFAE8FF),
        secondary = Color(0xFFFBBF24),
        background = Color(0xFF1B0E24),
        surface = Color(0xFF281636),
        surfaceVariant = Color(0xFF38204C),
        outline = Color(0xFF5D377D)
    )
    SeasonalEvent.THANKSGIVING -> DarkColorScheme.copy(
        primary = Color(0xFFF59E0B),
        onPrimary = Color(0xFF3B1E00),
        primaryContainer = Color(0xFF5E3006),
        onPrimaryContainer = Color(0xFFFEF3C7),
        secondary = Color(0xFFF87171),
        background = Color(0xFF1C130C),
        surface = Color(0xFF2A1D12),
        surfaceVariant = Color(0xFF3B291A),
        outline = Color(0xFF5E432C)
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
    SeasonalEvent.WINTER_SOLSTICE -> DarkColorScheme.copy(
        primary = Color(0xFF22D3EE),
        onPrimary = Color(0xFF06323D),
        primaryContainer = Color(0xFF114D5E),
        onPrimaryContainer = Color(0xFFCFFAFE),
        secondary = Color(0xFFA78BFA),
        background = Color(0xFF091522),
        surface = Color(0xFF102236),
        surfaceVariant = Color(0xFF19324D),
        outline = Color(0xFF2D5378)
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
