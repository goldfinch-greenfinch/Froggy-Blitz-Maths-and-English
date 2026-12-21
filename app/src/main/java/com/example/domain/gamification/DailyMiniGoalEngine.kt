package com.example.domain.gamification

import java.util.Calendar

data class DailyMiniGoalStatus(
    val todayDateKey: String,
    val answeredToday: Int,
    val targetQuestions: Int = DailyMiniGoalEngine.TARGET_QUESTIONS,
    val isClaimedToday: Boolean
) {
    val progressFraction: Float
        get() = (answeredToday.toFloat() / targetQuestions.toFloat()).coerceIn(0f, 1f)

    val isComplete: Boolean
        get() = answeredToday >= targetQuestions

    val remainingQuestions: Int
        get() = (targetQuestions - answeredToday).coerceAtLeast(0)
}

data class DailyMiniGoalAdvanceResult(
    val newDateKey: String,
    val newCount: Int,
    val newClaimedDate: String,
    val justCompleted: Boolean,
    val starsAwarded: Int,
    val keysAwarded: Int
)

/**
 * Pure domain logic for the gentle Daily Mini-Goal ("Answer 10 questions today for +10 ★ & 1 Key").
 */
object DailyMiniGoalEngine {
    const val TARGET_QUESTIONS = 10
    const val REWARD_STARS = 10
    const val REWARD_KEYS = 1

    fun todayKey(calendar: Calendar = Calendar.getInstance()): String =
        SeasonalCalendar.dateKeyFor(calendar)

    fun evaluateStatus(
        dailyGoalDate: String,
        dailyGoalCount: Int,
        dailyGoalClaimedDate: String,
        todayKey: String = todayKey()
    ): DailyMiniGoalStatus {
        val countToday = if (dailyGoalDate == todayKey) dailyGoalCount.coerceAtLeast(0) else 0
        val claimedToday = dailyGoalClaimedDate == todayKey
        return DailyMiniGoalStatus(
            todayDateKey = todayKey,
            answeredToday = countToday,
            targetQuestions = TARGET_QUESTIONS,
            isClaimedToday = claimedToday
        )
    }

    fun recordAnsweredQuestion(
        dailyGoalDate: String,
        dailyGoalCount: Int,
        dailyGoalClaimedDate: String,
        todayKey: String = todayKey()
    ): DailyMiniGoalAdvanceResult {
        val currentCount = if (dailyGoalDate == todayKey) dailyGoalCount.coerceAtLeast(0) else 0
        val nextCount = currentCount + 1
        val alreadyClaimed = dailyGoalClaimedDate == todayKey
        val justCompleted = !alreadyClaimed && nextCount >= TARGET_QUESTIONS
        return DailyMiniGoalAdvanceResult(
            newDateKey = todayKey,
            newCount = nextCount,
            newClaimedDate = if (justCompleted) todayKey else dailyGoalClaimedDate,
            justCompleted = justCompleted,
            starsAwarded = if (justCompleted) REWARD_STARS else 0,
            keysAwarded = if (justCompleted) REWARD_KEYS else 0
        )
    }
}
