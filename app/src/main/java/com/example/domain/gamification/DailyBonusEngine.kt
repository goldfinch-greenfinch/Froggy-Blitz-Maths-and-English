package com.example.domain.gamification

import com.example.domain.frog.FrogAccessory
import java.util.Calendar

enum class DailyBonusSlotState {
    CLAIMED,
    CLAIMABLE_TODAY,
    UPCOMING
}

enum class DailyBonusExtraType {
    NONE,
    MYSTERY_STAMP,
    SEASONAL_OR_STAMP,
    PET_FOOD_TREAT,
    GRAND_STREAK_GIFT
}

data class DailyBonusDayDefinition(
    val dayNumber: Int, // 1..7
    val title: String,
    val stars: Int,
    val keys: Int,
    val extraType: DailyBonusExtraType,
    val badgeSummary: String
) {
    val bonusPrizeLabel: String?
        get() = when (extraType) {
            DailyBonusExtraType.NONE -> null
            DailyBonusExtraType.MYSTERY_STAMP -> "Stamp"
            DailyBonusExtraType.SEASONAL_OR_STAMP -> "Gift"
            DailyBonusExtraType.PET_FOOD_TREAT -> "Treat"
            DailyBonusExtraType.GRAND_STREAK_GIFT -> "Mega Prize"
        }
}

data class DailyBonusDaySlot(
    val definition: DailyBonusDayDefinition,
    val state: DailyBonusSlotState
)

data class DailyBonusStatus(
    val currentStreak: Int,
    val nextStreakOnClaim: Int,
    val todayCycleDay: Int, // 1..7
    val canClaimToday: Boolean,
    val streakWasReset: Boolean,
    val totalClaimedDays: Int,
    val todayDateKey: String,
    val slots: List<DailyBonusDaySlot>
) {
    val nextDayInCycle: Int get() = todayCycleDay
}

data class DailyBonusClaimOutcome(
    val dayNumber: Int,
    val newStreak: Int,
    val starsAwarded: Int,
    val keysAwarded: Int,
    val unlockedAccessory: FrogAccessory? = null,
    val unlockedBiome: PondBiome? = null,
    val unlockedCollectible: PondCollectibleItem? = null,
    val unlockedStamp: FrogStamp? = null,
    val stampWasDuplicate: Boolean = false,
    val stampDuplicateBonusStars: Int = 0,
    val unlockedFood: PetFoodItem? = null,
    val newlyCompletedSets: List<StampSetBonusDefinition> = emptyList(),
    val headline: String
) {
    val dayInCycle: Int get() = dayNumber
    val bonusItemSummary: String?
        get() = when {
            unlockedBiome != null -> "Unlocked Pond: ${unlockedBiome.name}!"
            unlockedAccessory != null -> "Unlocked Gear: ${unlockedAccessory.name}!"
            unlockedCollectible != null -> "Unlocked: ${unlockedCollectible.name}!"
            unlockedFood != null -> "New Pet Treat: ${unlockedFood.name}!"
            unlockedStamp != null && stampWasDuplicate ->
                "${unlockedStamp.name} Stamp (+$stampDuplicateBonusStars ★ bonus!)"
            unlockedStamp != null -> "New Frog Stamp: ${unlockedStamp.name}!"
            else -> null
        }
}

/**
 * Pure domain logic for the 7-day consecutive Daily Pond Bonus calendar.
 * Players tick off each day they return to play, building consecutive streaks for escalating
 * stars, treasure keys, pet treats, frog stamps, and UK seasonal rewards!
 */
object DailyBonusEngine {

    val sevenDayRewards: List<DailyBonusDayDefinition> = listOf(
        DailyBonusDayDefinition(
            dayNumber = 1,
            title = "Day 1",
            stars = 15,
            keys = 0,
            extraType = DailyBonusExtraType.NONE,
            badgeSummary = "+15 ★"
        ),
        DailyBonusDayDefinition(
            dayNumber = 2,
            title = "Day 2",
            stars = 15,
            keys = 1,
            extraType = DailyBonusExtraType.NONE,
            badgeSummary = "+15 ★ & 1 Key"
        ),
        DailyBonusDayDefinition(
            dayNumber = 3,
            title = "Day 3",
            stars = 25,
            keys = 0,
            extraType = DailyBonusExtraType.SEASONAL_OR_STAMP,
            badgeSummary = "+25 ★ & Gift"
        ),
        DailyBonusDayDefinition(
            dayNumber = 4,
            title = "Day 4",
            stars = 20,
            keys = 2,
            extraType = DailyBonusExtraType.NONE,
            badgeSummary = "+20 ★ & 2 Keys"
        ),
        DailyBonusDayDefinition(
            dayNumber = 5,
            title = "Day 5",
            stars = 35,
            keys = 0,
            extraType = DailyBonusExtraType.PET_FOOD_TREAT,
            badgeSummary = "+35 ★ & Treat"
        ),
        DailyBonusDayDefinition(
            dayNumber = 6,
            title = "Day 6",
            stars = 30,
            keys = 2,
            extraType = DailyBonusExtraType.MYSTERY_STAMP,
            badgeSummary = "+30 ★ & Stamp"
        ),
        DailyBonusDayDefinition(
            dayNumber = 7,
            title = "Day 7!",
            stars = 75,
            keys = 2,
            extraType = DailyBonusExtraType.GRAND_STREAK_GIFT,
            badgeSummary = "+75 ★ & Mega Prize"
        )
    )

    fun definitionForDay(dayNumber: Int): DailyBonusDayDefinition =
        sevenDayRewards[((dayNumber - 1).coerceAtLeast(0)) % sevenDayRewards.size]

    fun evaluateStatus(
        dailyBonusStreak: Int,
        lastDailyBonusDate: String,
        totalDailyBonusesClaimed: Int,
        calendar: Calendar = Calendar.getInstance()
    ): DailyBonusStatus = evaluateStatus(
        dailyBonusStreak = dailyBonusStreak,
        lastDailyBonusDate = lastDailyBonusDate,
        totalDailyBonusesClaimed = totalDailyBonusesClaimed,
        todayKey = SeasonalCalendar.dateKeyFor(calendar),
        yesterdayKey = SeasonalCalendar.yesterdayDateKey(calendar)
    )

    fun evaluateStatus(
        dailyBonusStreak: Int,
        lastDailyBonusDate: String,
        totalDailyBonusesClaimed: Int,
        todayKey: String,
        yesterdayKey: String
    ): DailyBonusStatus {
        val cleanLastDate = lastDailyBonusDate.trim()
        val alreadyClaimedToday = cleanLastDate == todayKey && dailyBonusStreak > 0

        if (alreadyClaimedToday) {
            val activeStreak = dailyBonusStreak.coerceAtLeast(1)
            val completedSlot = ((activeStreak - 1) % 7) + 1
            val slots = sevenDayRewards.map { def ->
                val state = if (def.dayNumber <= completedSlot) {
                    DailyBonusSlotState.CLAIMED
                } else {
                    DailyBonusSlotState.UPCOMING
                }
                DailyBonusDaySlot(def, state)
            }
            return DailyBonusStatus(
                currentStreak = activeStreak,
                nextStreakOnClaim = activeStreak,
                todayCycleDay = completedSlot,
                canClaimToday = false,
                streakWasReset = false,
                totalClaimedDays = totalDailyBonusesClaimed,
                todayDateKey = todayKey,
                slots = slots
            )
        }

        val isConsecutive = cleanLastDate == yesterdayKey && dailyBonusStreak > 0
        val nextStreak = if (isConsecutive) dailyBonusStreak + 1 else 1
        val streakWasReset = !isConsecutive && cleanLastDate.isNotEmpty() && dailyBonusStreak > 0
        val todaySlot = ((nextStreak - 1) % 7) + 1

        val slots = sevenDayRewards.map { def ->
            val state = when {
                def.dayNumber < todaySlot -> DailyBonusSlotState.CLAIMED
                def.dayNumber == todaySlot -> DailyBonusSlotState.CLAIMABLE_TODAY
                else -> DailyBonusSlotState.UPCOMING
            }
            DailyBonusDaySlot(def, state)
        }

        return DailyBonusStatus(
            currentStreak = if (isConsecutive) dailyBonusStreak else 0,
            nextStreakOnClaim = nextStreak,
            todayCycleDay = todaySlot,
            canClaimToday = true,
            streakWasReset = streakWasReset,
            totalClaimedDays = totalDailyBonusesClaimed,
            todayDateKey = todayKey,
            slots = slots
        )
    }

    /**
     * Resolves where the app should land immediately after the loading screen finishes.
     * - Single frog profile with an unclaimed daily reward: open Daily Reward directly.
     * - Single frog profile already claimed today: skip the detour and land straight on Home!
     * - Zero or multiple frog profiles: open Profiles so the player can pick or create a frog.
     */
    fun resolveStartupRoute(
        profileIds: List<Long>,
        canClaimDailyByProfileId: Map<Long, Boolean> = emptyMap()
    ): StartupRouteDecision =
        if (profileIds.size == 1) {
            val id = profileIds.first()
            val shouldClaim = canClaimDailyByProfileId[id] ?: true
            if (shouldClaim) {
                StartupRouteDecision.OpenDailyReward(id)
            } else {
                StartupRouteDecision.OpenHome(id)
            }
        } else {
            StartupRouteDecision.OpenProfiles
        }
}

sealed class StartupRouteDecision {
    data class OpenDailyReward(val profileId: Long) : StartupRouteDecision()
    data class OpenHome(val profileId: Long) : StartupRouteDecision()
    data object OpenProfiles : StartupRouteDecision()
}

