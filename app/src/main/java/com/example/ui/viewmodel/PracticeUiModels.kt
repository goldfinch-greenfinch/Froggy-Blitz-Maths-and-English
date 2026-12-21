package com.example.ui.viewmodel

import com.example.domain.curriculum.AchievementDefinition
import com.example.domain.curriculum.Subject
import com.example.domain.engine.SelectionReason
import com.example.domain.frog.FrogAccessory
import com.example.domain.gamification.PendingFrogBirthday
import com.example.domain.gamification.StampSetBonusDefinition
import com.example.domain.gamification.WorldEncounter
import com.example.domain.model.MathQuestion
import com.example.ui.components.PendingFoodUnlockReveal
import com.example.ui.components.PendingFrogRewardReveal
import com.example.ui.components.PendingPetReveal
import com.example.ui.components.PendingStampReveal

sealed interface AnswerFeedback {
    data object Idle : AnswerFeedback
    data class Correct(val message: String, val isFast: Boolean) : AnswerFeedback
    data class Incorrect(val correctAnswer: String, val explanation: String) : AnswerFeedback
}

data class StarBurstEvent(
    val id: Long,
    val amount: Int,
    val label: String
)

data class ShopUiState(
    val isActive: Boolean = false,
    val milestoneLevel: Int = 10,
    val offeredItems: List<FrogAccessory> = emptyList(),
    val purchasedIds: Set<String> = emptySet(),
    val previewAccessoryId: String? = null,
    val justUnlockedWardrobe: Boolean = false,
    val pendingRewardReveal: PendingFrogRewardReveal? = null
)

sealed interface SessionLootItem {
    val label: String
    val subtitle: String

    data class StampLoot(
        val stampId: String,
        override val label: String,
        override val subtitle: String,
        val isFoilUpgrade: Boolean = false
    ) : SessionLootItem

    data class PetLoot(
        val critterId: String,
        override val label: String,
        override val subtitle: String
    ) : SessionLootItem

    data class FoodLoot(
        val foodId: String,
        override val label: String,
        override val subtitle: String
    ) : SessionLootItem

    data class GearLoot(
        val accessoryId: String,
        override val label: String,
        override val subtitle: String
    ) : SessionLootItem

    data class BiomeLoot(
        val biomeId: String,
        override val label: String,
        override val subtitle: String
    ) : SessionLootItem

    data class SkinLoot(
        val skinId: String,
        override val label: String,
        override val subtitle: String
    ) : SessionLootItem

    data class TraitLoot(
        override val label: String,
        override val subtitle: String
    ) : SessionLootItem

    data class BonusStarsLoot(
        val stars: Int,
        override val label: String,
        override val subtitle: String
    ) : SessionLootItem
}

/**
 * Single item inside the consolidated multi-reward reveal carousel (item 11).
 */
sealed interface BatchedRewardItem {
    data class AchievementStamp(val reveal: PendingStampReveal) : BatchedRewardItem
    data class Pet(val reveal: PendingPetReveal) : BatchedRewardItem
    data class Food(val reveal: PendingFoodUnlockReveal) : BatchedRewardItem
    data class FrogReward(val reveal: PendingFrogRewardReveal) : BatchedRewardItem
    data class SetBonus(val bonus: StampSetBonusDefinition) : BatchedRewardItem
}

data class PracticeUiState(
    val isActive: Boolean = false,
    val activeSubject: Subject = Subject.MATHS,
    val focusedCategoryId: String? = null,
    val focusedCategoryTitle: String? = null,
    val currentQuestion: MathQuestion? = null,
    val selectionReason: SelectionReason = SelectionReason.FRONTIER,
    val userInput: String = "",
    val selectedTileIndices: List<Int> = emptyList(),
    val feedback: AnswerFeedback = AnswerFeedback.Idle,
    val wrongAnswerShakeToken: Int = 0,
    val hintUsedForCurrentQuestion: Boolean = false,
    val hintText: String? = null,
    val eliminatedChoiceIndices: Set<Int> = emptySet(),
    val hintRevealedPrefix: String? = null,
    val currentStreak: Int = 0,
    val bestSessionStreak: Int = 0,
    val sessionQuestionsCount: Int = 0,
    val sessionCorrectCount: Int = 0,
    val currentLevelNumber: Int = 1,
    val levelsCompletedTotal: Int = 0,
    val pendingEncounter: WorldEncounter? = null,
    val pendingStampReveal: PendingStampReveal? = null,
    val pendingPetReveal: PendingPetReveal? = null,
    val pendingFoodUnlock: PendingFoodUnlockReveal? = null,
    val pendingFrogReward: PendingFrogRewardReveal? = null,
    val pendingSetBonus: StampSetBonusDefinition? = null,
    val pendingBatchedRewards: List<BatchedRewardItem> = emptyList(),
    val pendingBirthday: PendingFrogBirthday? = null,
    val newlyUnlockedTopicNotice: String? = null,
    val newlyUnlockedTopicNoticeId: Long = 0L
)

data class CategoryDiffUi(
    val categoryId: String,
    val title: String,
    val startScore: Double,
    val endScore: Double,
    val startLevel: Int,
    val endLevel: Int,
    val questionsAnswered: Int,
    val correctCount: Int
) {
    val scoreDelta: Double get() = endScore - startScore
    val levelDelta: Int get() = endLevel - startLevel
}

data class SessionSummaryUiState(
    val subject: Subject = Subject.MATHS,
    val questionsCount: Int,
    val correctCount: Int,
    val bestStreak: Int,
    val startMathsAgeMonths: Int,
    val endMathsAgeMonths: Int,
    val categoryDiffs: List<CategoryDiffUi>,
    val achievementsEarned: List<AchievementDefinition>,
    val starsEarnedInSession: Int = 0,
    val celebratedBirthdayAges: List<Int> = emptyList(),
    val sessionLoot: List<SessionLootItem> = emptyList(),
    val dailyGoalJustCompleted: Boolean = false,
    val dailyGoalAnsweredToday: Int = 0,
    val dailyGoalTarget: Int = 10
) {
    /**
     * Effort-aware 1–3 star ribbon: requires both solid accuracy AND real practice volume
     * so a quick 1/1 exit gives 1 honest star rather than a full 3-star trophy!
     */
    val earnedStarsRibbon: Int
        get() {
            if (questionsCount <= 0) return 0
            val accuracy = correctCount.toFloat() / questionsCount.toFloat()
            return when {
                questionsCount >= 8 && accuracy >= 0.80f -> 3
                questionsCount >= 4 && accuracy >= 0.60f -> 2
                else -> 1
            }
        }
}
