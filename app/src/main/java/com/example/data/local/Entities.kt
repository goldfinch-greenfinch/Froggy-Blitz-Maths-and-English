package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val avatarKey: String,
    val startingYearGroup: Int, // 0 = Reception, 1..6 = Year 1..6
    val createdAt: Long = System.currentTimeMillis(),
    val soundEnabled: Boolean = true,
    val totalQuestionsAnswered: Int = 0,
    val totalCorrect: Int = 0,
    val bestStreak: Int = 0,
    val compositeScore: Double = 0.0,
    val mathsAgeMonths: Int = 54,
    val englishCompositeScore: Double = 0.0,
    val englishAgeMonths: Int = 54,
    val stars: Int = 0,
    val levelsCompleted: Int = 0,
    val ownedAccessoryIds: String = "",
    val equippedAccessories: String = "",
    val keys: Int = 0,
    val slotPityCount: Int = 0,
    val stashedChests: String = "",
    val equippedCritterIds: String = "",
    val equippedBiomeId: String = com.example.domain.gamification.PondCollectibleCatalog.DEFAULT_BIOME_ID,
    val equippedSkinId: String = ""
)

fun ChildProfileEntity.parsedOwnedAccessories(): Set<String> =
    com.example.domain.frog.AccessoryCatalog.parseOwnedIds(ownedAccessoryIds)

fun ChildProfileEntity.parsedEquippedAccessories(): com.example.domain.frog.EquippedAccessories =
    com.example.domain.frog.EquippedAccessories.deserialize(equippedAccessories)

fun ChildProfileEntity.hasUnlockedWardrobe(): Boolean =
    parsedOwnedAccessories().isNotEmpty()

fun ChildProfileEntity.parsedEquippedCritterIds(): List<String> =
    com.example.domain.gamification.PondCollectibleCatalog.parseEquippedCritterIds(equippedCritterIds)

fun ChildProfileEntity.resolvedEquippedBiome(): com.example.domain.gamification.PondBiome =
    com.example.domain.gamification.PondCollectibleCatalog.biomeById(equippedBiomeId)

fun ChildProfileEntity.resolvedFrogAppearance(): com.example.domain.frog.FrogAppearance =
    com.example.domain.frog.FrogAppearance.fromKey(avatarKey).withRareSkin(equippedSkinId.ifBlank { null })


@Entity(
    tableName = "category_progress",
    primaryKeys = ["profileId", "categoryId"],
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"])]
)
data class CategoryProgressEntity(
    val profileId: Long,
    val categoryId: String,
    val masteryScore: Double = 0.0, // 0.0..100.0
    val currentLevel: Int = 1, // 1..5
    val questionsAnswered: Int = 0,
    val correctCount: Int = 0,
    val avgFluencyMs: Double = 0.0,
    val consecutiveWrong: Int = 0,
    val consecutiveRight: Int = 0,
    val lastPractisedAt: Long = 0L,
    val isMastered: Boolean = false,
    val isUnlocked: Boolean = false
)

@Entity(
    tableName = "session_records",
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"])]
)
data class SessionRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val startedAt: Long,
    val endedAt: Long,
    val questionsCount: Int,
    val correctCount: Int,
    val bestStreak: Int,
    val startMathsAgeMonths: Int,
    val endMathsAgeMonths: Int,
    val subject: String = com.example.domain.curriculum.Subject.MATHS.id
) {
    fun resolvedSubject(): com.example.domain.curriculum.Subject =
        com.example.domain.curriculum.Subject.fromId(subject)
}

@Entity(
    tableName = "session_category_diffs",
    foreignKeys = [
        ForeignKey(
            entity = SessionRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sessionId"])]
)
data class SessionCategoryDiffEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val categoryId: String,
    val startMasteryScore: Double,
    val endMasteryScore: Double,
    val startLevel: Int,
    val endLevel: Int,
    val questionsAnswered: Int,
    val correctCount: Int
)

@Entity(
    tableName = "attempt_logs",
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"]), Index(value = ["profileId", "categoryId"])]
)
data class AttemptLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val sessionId: Long,
    val categoryId: String,
    val level: Int,
    val relativeScale: Double,
    val isCorrect: Boolean,
    val responseTimeMs: Long,
    val masteryDelta: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "unlocked_achievements",
    primaryKeys = ["profileId", "achievementId"],
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"])]
)
data class UnlockedAchievementEntity(
    val profileId: Long,
    val achievementId: String,
    val unlockedAt: Long = System.currentTimeMillis(),
    val sessionId: Long = 0L
)

@Entity(
    tableName = "answered_questions",
    primaryKeys = ["profileId", "signature"],
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"])]
)
data class AnsweredQuestionEntity(
    val profileId: Long,
    val signature: String,
    val categoryId: String,
    val level: Int,
    val lastWasCorrect: Boolean,
    val wrongCount: Int = 0,
    val lastAnsweredAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "collected_stamps",
    primaryKeys = ["profileId", "stampId"],
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"])]
)
data class CollectedStampEntity(
    val profileId: Long,
    val stampId: String,
    val count: Int = 1,
    val firstCollectedAt: Long = System.currentTimeMillis(),
    val lastCollectedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "unlocked_pond_collectibles",
    primaryKeys = ["profileId", "collectibleId"],
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"])]
)
data class UnlockedPondCollectibleEntity(
    val profileId: Long,
    val collectibleId: String,
    val collectibleType: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "claimed_stamp_set_bonuses",
    primaryKeys = ["profileId", "rarityId"],
    foreignKeys = [
        ForeignKey(
            entity = ChildProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"])]
)
data class ClaimedStampSetBonusEntity(
    val profileId: Long,
    val rarityId: String,
    val claimedAt: Long = System.currentTimeMillis()
)

