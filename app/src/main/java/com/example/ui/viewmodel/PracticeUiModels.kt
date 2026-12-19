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

data class PracticeUiState(
    val isActive: Boolean = false,
    val activeSubject: Subject = Subject.MATHS,
    val currentQuestion: MathQuestion? = null,
    val selectionReason: SelectionReason = SelectionReason.FRONTIER,
    val userInput: String = "",
    val selectedTileIndices: List<Int> = emptyList(),
    val feedback: AnswerFeedback = AnswerFeedback.Idle,
    val currentStreak: Int = 0,
    val bestSessionStreak: Int = 0,
    val sessionQuestionsCount: Int = 0,
    val sessionCorrectCount: Int = 0,
    val currentLevelNumber: Int = 1,
    val levelsCompletedTotal: Int = 0,
    val pendingAchievement: AchievementDefinition? = null,
    val pendingShopOfferMilestone: Int? = null,
    val pendingEncounter: WorldEncounter? = null,
    val pendingStampReveal: PendingStampReveal? = null,
    val pendingPetReveal: PendingPetReveal? = null,
    val pendingFoodUnlock: PendingFoodUnlockReveal? = null,
    val pendingFrogReward: PendingFrogRewardReveal? = null,
    val pendingSetBonus: StampSetBonusDefinition? = null,
    val pendingBirthday: PendingFrogBirthday? = null,
    val newlyUnlockedTopicNotice: String? = null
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
    val celebratedBirthdayAges: List<Int> = emptyList()
)
