package com.example.domain.gamification

import java.util.Calendar
import java.util.Locale

/**
 * Global & UK Seasonal Events that dynamically theme the pond, unlock seasonal backgrounds,
 * showcase festive frog accessories, and spawn interactive seasonal surprise mini-games
 * throughout the year — including Heart-aversary at the end of June!
 */
enum class SeasonalEvent(
    val id: String,
    val displayName: String,
    val shortBadge: String,
    val greeting: String,
    val biomeId: String?,
    val accentHex: Long,
    val secondaryHex: Long,
    val badgeBgHex: Long,
    val badgeTextHex: Long,
    val dateRangeHint: String
) {
    NONE(
        id = "none",
        displayName = "Classic Pond",
        shortBadge = "Classic",
        greeting = "Sunny Lily Pond",
        biomeId = null,
        accentHex = 0xFF1E9E63,
        secondaryHex = 0xFF2FA4D7,
        badgeBgHex = 0xFFD9F7E8,
        badgeTextHex = 0xFF0A5C34,
        dateRangeHint = "Year-round"
    ),
    NEW_YEAR(
        id = "new_year",
        displayName = "New Year's",
        shortBadge = "New Year",
        greeting = "Happy New Year Pond!",
        biomeId = "biome_seasonal_new_year",
        accentHex = 0xFFD49B00,
        secondaryHex = 0xFF4F46E5,
        badgeBgHex = 0xFFFFF6D6,
        badgeTextHex = 0xFF5C4200,
        dateRangeHint = "27 Dec – 6 Jan"
    ),
    CHINESE_NEW_YEAR(
        id = "chinese_new_year",
        displayName = "Chinese New Year",
        shortBadge = "Lunar NY",
        greeting = "Gong Xi Fa Cai Pond!",
        biomeId = "biome_seasonal_chinese_new_year",
        accentHex = 0xFFC61D1D,
        secondaryHex = 0xFFFFB703,
        badgeBgHex = 0xFFFFE4E0,
        badgeTextHex = 0xFF7F1212,
        dateRangeHint = "19 Jan – 5 Feb"
    ),
    VALENTINES(
        id = "valentines",
        displayName = "Valentine's Day",
        shortBadge = "Valentine's",
        greeting = "Happy Valentine's Pond!",
        biomeId = "biome_seasonal_valentines",
        accentHex = 0xFFD81B60,
        secondaryHex = 0xFFF06292,
        badgeBgHex = 0xFFFFE4EE,
        badgeTextHex = 0xFF880E4F,
        dateRangeHint = "6–18 Feb"
    ),
    RAMADAN(
        id = "ramadan",
        displayName = "Ramadan",
        shortBadge = "Ramadan",
        greeting = "Ramadan Mubarak Pond!",
        biomeId = "biome_seasonal_ramadan",
        accentHex = 0xFF1E40AF,
        secondaryHex = 0xFFF59E0B,
        badgeBgHex = 0xFFE0ECFF,
        badgeTextHex = 0xFF172554,
        dateRangeHint = "19 Feb – 10 Mar"
    ),
    ST_PATRICKS(
        id = "st_patricks",
        displayName = "St. Patrick's Day",
        shortBadge = "St. Patrick's",
        greeting = "Lucky Shamrock Pond!",
        biomeId = "biome_seasonal_st_patricks",
        accentHex = 0xFF15803D,
        secondaryHex = 0xFFF59E0B,
        badgeBgHex = 0xFFDCFCE7,
        badgeTextHex = 0xFF064E3B,
        dateRangeHint = "11–19 Mar"
    ),
    HOLI(
        id = "holi",
        displayName = "Holi Colour Fest",
        shortBadge = "Holi",
        greeting = "Happy Holi Colour Pond!",
        biomeId = "biome_seasonal_holi",
        accentHex = 0xFFDB2777,
        secondaryHex = 0xFF06B6D4,
        badgeBgHex = 0xFFFCE7F3,
        badgeTextHex = 0xFF831843,
        dateRangeHint = "20–26 Mar"
    ),
    EASTER(
        id = "easter",
        displayName = "Easter Spring",
        shortBadge = "Easter",
        greeting = "Hoppy Easter Pond!",
        biomeId = "biome_seasonal_easter",
        accentHex = 0xFF7B4FD6,
        secondaryHex = 0xFFF5A623,
        badgeBgHex = 0xFFF2E8FF,
        badgeTextHex = 0xFF4A258C,
        dateRangeHint = "27 Mar – 25 Apr"
    ),
    SUMMER_SOLSTICE(
        id = "summer_solstice",
        displayName = "Summer Solstice",
        shortBadge = "Midsummer",
        greeting = "Radiant Midsummer Pond!",
        biomeId = "biome_seasonal_summer_solstice",
        accentHex = 0xFFE67E00,
        secondaryHex = 0xFF0EA5E9,
        badgeBgHex = 0xFFFFF3CC,
        badgeTextHex = 0xFF7A3E00,
        dateRangeHint = "10–19 Jun"
    ),
    HEART_AVERSARY(
        id = "heart_aversary",
        displayName = "Heart-aversary",
        shortBadge = "Heart-aversary",
        greeting = "Happy Heart-aversary!",
        biomeId = "biome_seasonal_heart_aversary",
        accentHex = 0xFFE63973,
        secondaryHex = 0xFFFFB703,
        badgeBgHex = 0xFFFFE8F0,
        badgeTextHex = 0xFF9E1644,
        dateRangeHint = "20–30 Jun"
    ),
    SUMMER_CARNIVAL(
        id = "summer_carnival",
        displayName = "Summer Carnival",
        shortBadge = "Summer Fun",
        greeting = "Sunny Beach Carnival!",
        biomeId = "biome_seasonal_summer_carnival",
        accentHex = 0xFF0284C7,
        secondaryHex = 0xFFFF6B6B,
        badgeBgHex = 0xFFE0F7FF,
        badgeTextHex = 0xFF0C4A6E,
        dateRangeHint = "20 Jul – 10 Aug"
    ),
    MID_AUTUMN(
        id = "mid_autumn",
        displayName = "Mid-Autumn Moon",
        shortBadge = "Mid-Autumn",
        greeting = "Happy Moon Festival!",
        biomeId = "biome_seasonal_mid_autumn",
        accentHex = 0xFFD97706,
        secondaryHex = 0xFF0D9488,
        badgeBgHex = 0xFFFEF3C7,
        badgeTextHex = 0xFF78350F,
        dateRangeHint = "18–30 Sep"
    ),
    HALLOWEEN(
        id = "halloween",
        displayName = "Halloween",
        shortBadge = "Halloween",
        greeting = "Spooky Frog Hollow!",
        biomeId = "biome_seasonal_halloween",
        accentHex = 0xFFE85D04,
        secondaryHex = 0xFF7209B7,
        badgeBgHex = 0xFFFFEDD5,
        badgeTextHex = 0xFF9A3412,
        dateRangeHint = "15 Oct – 2 Nov"
    ),
    BONFIRE_NIGHT(
        id = "bonfire_night",
        displayName = "Bonfire Night",
        shortBadge = "Bonfire",
        greeting = "Sparkling Bonfire Pond!",
        biomeId = "biome_seasonal_bonfire",
        accentHex = 0xFFEA580C,
        secondaryHex = 0xFFE11D48,
        badgeBgHex = 0xFFFFEDD5,
        badgeTextHex = 0xFF7C2D12,
        dateRangeHint = "3–6 Nov"
    ),
    DIWALI(
        id = "diwali",
        displayName = "Diwali",
        shortBadge = "Diwali",
        greeting = "Happy Diwali Lights!",
        biomeId = "biome_seasonal_diwali",
        accentHex = 0xFFC026D3,
        secondaryHex = 0xFFF59E0B,
        badgeBgHex = 0xFFFAE8FF,
        badgeTextHex = 0xFF701A75,
        dateRangeHint = "7–16 Nov"
    ),
    THANKSGIVING(
        id = "thanksgiving",
        displayName = "Thanksgiving",
        shortBadge = "Thanksgiving",
        greeting = "Happy Harvest Pond!",
        biomeId = "biome_seasonal_thanksgiving",
        accentHex = 0xFFB45309,
        secondaryHex = 0xFFDC2626,
        badgeBgHex = 0xFFFEF3C7,
        badgeTextHex = 0xFF78350F,
        dateRangeHint = "17–30 Nov"
    ),
    CHRISTMAS(
        id = "christmas",
        displayName = "Christmas",
        shortBadge = "Christmas",
        greeting = "Merry Froggy Christmas!",
        biomeId = "biome_seasonal_christmas",
        accentHex = 0xFFC62828,
        secondaryHex = 0xFF1B7A43,
        badgeBgHex = 0xFFFFE4E6,
        badgeTextHex = 0xFF881337,
        dateRangeHint = "1–19 & 23–26 Dec"
    ),
    WINTER_SOLSTICE(
        id = "winter_solstice",
        displayName = "Winter Solstice",
        shortBadge = "Midwinter",
        greeting = "Aurora Solstice Pond!",
        biomeId = "biome_seasonal_winter_solstice",
        accentHex = 0xFF0E7490,
        secondaryHex = 0xFF7C3AED,
        badgeBgHex = 0xFFCFFAFE,
        badgeTextHex = 0xFF164E63,
        dateRangeHint = "20–22 Dec"
    );

    val isActiveHoliday: Boolean get() = this != NONE
    val badgeBorderHex: Long get() = accentHex
    val dateRangeLabel: String get() = dateRangeHint
}

object SeasonalCalendar {

    val holidaySeasons: List<SeasonalEvent> = SeasonalEvent.entries.filter { it.isActiveHoliday }

    /**
     * Resolves which seasonal event is active for a given calendar date.
     * [monthOneBased] is 1..12 (January = 1, December = 12), [dayOfMonth] is 1..31.
     */
    fun seasonFor(monthOneBased: Int, dayOfMonth: Int): SeasonalEvent = when {
        // New Year's Celebration: Dec 27 -> Jan 6
        (monthOneBased == 12 && dayOfMonth >= 27) || (monthOneBased == 1 && dayOfMonth <= 6) ->
            SeasonalEvent.NEW_YEAR
        // Chinese New Year (Lunar New Year): Jan 19 -> Feb 5
        (monthOneBased == 1 && dayOfMonth >= 19) || (monthOneBased == 2 && dayOfMonth <= 5) ->
            SeasonalEvent.CHINESE_NEW_YEAR
        // Valentine's Day: Feb 6 -> Feb 18
        monthOneBased == 2 && dayOfMonth in 6..18 -> SeasonalEvent.VALENTINES
        // Ramadan: Feb 19 -> Mar 10
        (monthOneBased == 2 && dayOfMonth >= 19) || (monthOneBased == 3 && dayOfMonth <= 10) ->
            SeasonalEvent.RAMADAN
        // St. Patrick's Day: Mar 11 -> Mar 19
        monthOneBased == 3 && dayOfMonth in 11..19 -> SeasonalEvent.ST_PATRICKS
        // Holi Festival of Colours (Spring Equinox): Mar 20 -> Mar 26
        monthOneBased == 3 && dayOfMonth in 20..26 -> SeasonalEvent.HOLI
        // UK Easter & Spring Blossom: Mar 27 -> Apr 25
        (monthOneBased == 3 && dayOfMonth >= 27) || (monthOneBased == 4 && dayOfMonth <= 25) ->
            SeasonalEvent.EASTER
        // Summer Solstice (Midsummer): Jun 10 -> Jun 19
        monthOneBased == 6 && dayOfMonth in 10..19 -> SeasonalEvent.SUMMER_SOLSTICE
        // Heart-aversary: End of June (Jun 20 -> Jun 30)
        monthOneBased == 6 && dayOfMonth in 20..30 -> SeasonalEvent.HEART_AVERSARY
        // Summer Beach Carnival: Jul 20 -> Aug 10
        (monthOneBased == 7 && dayOfMonth >= 20) || (monthOneBased == 8 && dayOfMonth <= 10) ->
            SeasonalEvent.SUMMER_CARNIVAL
        // Mid-Autumn Moon Festival (Autumn Equinox): Sep 18 -> Sep 30
        monthOneBased == 9 && dayOfMonth in 18..30 -> SeasonalEvent.MID_AUTUMN
        // UK Halloween: Oct 15 -> Nov 2
        (monthOneBased == 10 && dayOfMonth >= 15) || (monthOneBased == 11 && dayOfMonth <= 2) ->
            SeasonalEvent.HALLOWEEN
        // UK Bonfire Night: Nov 3 -> Nov 6
        monthOneBased == 11 && dayOfMonth in 3..6 -> SeasonalEvent.BONFIRE_NIGHT
        // Diwali Festival of Lights: Nov 7 -> Nov 16
        monthOneBased == 11 && dayOfMonth in 7..16 -> SeasonalEvent.DIWALI
        // Thanksgiving Harvest: Nov 17 -> Nov 30
        monthOneBased == 11 && dayOfMonth in 17..30 -> SeasonalEvent.THANKSGIVING
        // Winter Solstice (Midwinter Aurora): Dec 20 -> Dec 22
        monthOneBased == 12 && dayOfMonth in 20..22 -> SeasonalEvent.WINTER_SOLSTICE
        // Christmas: Dec 1 -> Dec 19 & Dec 23 -> Dec 26
        monthOneBased == 12 && (dayOfMonth in 1..19 || dayOfMonth in 23..26) ->
            SeasonalEvent.CHRISTMAS
        else -> SeasonalEvent.NONE
    }

    fun currentSeason(calendar: Calendar = Calendar.getInstance()): SeasonalEvent {
        val monthOneBased = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return seasonFor(monthOneBased, day)
    }

    fun dateKeyFor(calendar: Calendar = Calendar.getInstance()): String {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun yesterdayDateKey(calendar: Calendar = Calendar.getInstance()): String {
        val clone = calendar.clone() as Calendar
        clone.add(Calendar.DAY_OF_YEAR, -1)
        return dateKeyFor(clone)
    }

    fun seasonForBiomeId(biomeId: String): SeasonalEvent? =
        holidaySeasons.firstOrNull { it.biomeId == biomeId }
}
