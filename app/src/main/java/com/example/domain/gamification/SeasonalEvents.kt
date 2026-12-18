package com.example.domain.gamification

import java.util.Calendar
import java.util.Locale

/**
 * UK Seasonal Events that dynamically theme the pond, unlock seasonal backgrounds,
 * and highlight festive frog accessories throughout the year — including Heart-aversary
 * at the end of June!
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
        dateRangeHint = "1–18 Feb"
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
        dateRangeHint = "20 Mar – 25 Apr"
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
        dateRangeHint = "20–30 June"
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
        dateRangeHint = "1 Dec – 5 Jan"
    );

    val isActiveHoliday: Boolean get() = this != NONE
    val badgeBorderHex: Long get() = accentHex
    val dateRangeLabel: String get() = dateRangeHint
}

object SeasonalCalendar {

    val holidaySeasons: List<SeasonalEvent> = SeasonalEvent.entries.filter { it.isActiveHoliday }

    /**
     * Resolves which UK seasonal event is active for a given calendar date.
     * [monthOneBased] is 1..12 (January = 1, December = 12), [dayOfMonth] is 1..31.
     */
    fun seasonFor(monthOneBased: Int, dayOfMonth: Int): SeasonalEvent = when {
        // Christmas & New Year Frost: Dec 1 -> Jan 5
        monthOneBased == 12 || (monthOneBased == 1 && dayOfMonth <= 5) -> SeasonalEvent.CHRISTMAS
        // Valentine's Day: Feb 1 -> Feb 18
        monthOneBased == 2 && dayOfMonth in 1..18 -> SeasonalEvent.VALENTINES
        // UK Easter & Spring Blossom: Mar 20 -> Apr 25
        (monthOneBased == 3 && dayOfMonth >= 20) || (monthOneBased == 4 && dayOfMonth <= 25) -> SeasonalEvent.EASTER
        // Heart-aversary: End of June (June 20 -> June 30)
        monthOneBased == 6 && dayOfMonth in 20..30 -> SeasonalEvent.HEART_AVERSARY
        // UK Halloween: Oct 15 -> Nov 2
        (monthOneBased == 10 && dayOfMonth >= 15) || (monthOneBased == 11 && dayOfMonth <= 2) -> SeasonalEvent.HALLOWEEN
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
