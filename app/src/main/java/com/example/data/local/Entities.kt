package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.curriculum.Subject
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondCollectibleCatalog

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
    val equippedBiomeId: String = PondCollectibleCatalog.DEFAULT_BIOME_ID,
    val equippedSkinId: String = "",
    val dailyBonusStreak: Int = 0,
    val lastDailyBonusDate: String = "",
    val totalDailyBonusesClaimed: Int = 0,
    val highestBirthdayAgeCelebrated: Int = 4,
    val ttsEnabled: Boolean = true,
    val dailyGoalDate: String = "",
    val dailyGoalCount: Int = 0,
    val dailyGoalClaimedDate: String = ""
)

fun ChildProfileEntity.frogLearningAgeMonths(): Int =
    com.example.domain.engine.AdaptiveEngine.computeFrogLearningAgeMonths(mathsAgeMonths, englishAgeMonths)

fun ChildProfileEntity.parsedOwnedAccessories(): Set<String> =
    AccessoryCatalog.parseOwnedIds(ownedAccessoryIds)

fun ChildProfileEntity.parsedEquippedAccessories(): EquippedAccessories =
    EquippedAccessories.deserialize(equippedAccessories)

fun ChildProfileEntity.hasUnlockedWardrobe(): Boolean =
    parsedOwnedAccessories().isNotEmpty()

fun ChildProfileEntity.parsedEquippedCritterIds(): List<String> =
    PondCollectibleCatalog.parseEquippedCritterIds(equippedCritterIds)

fun ChildProfileEntity.resolvedEquippedBiome(): PondBiome =
    PondCollectibleCatalog.biomeById(equippedBiomeId)

fun ChildProfileEntity.resolvedActiveBiome(
    activeSeason: com.example.domain.gamification.SeasonalEvent =
        com.example.domain.gamification.SeasonalCalendar.currentSeason()
): PondBiome = PondCollectibleCatalog.effectiveBiome(equippedBiomeId, activeSeason)

fun ChildProfileEntity.resolvedFrogAppearance(): FrogAppearance =
    FrogAppearance.fromKey(avatarKey).withRareSkin(equippedSkinId.ifBlank { null })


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
    val subject: String = Subject.MATHS.id
) {
    fun resolvedSubject(): Subject = Subject.fromId(subject)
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

@Entity(
    tableName = "pet_care_states",
    primaryKeys = ["profileId", "critterId"],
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
data class PetCareEntity(
    val profileId: Long,
    val critterId: String,
    val customName: String = "",
    val fullness: Int = com.example.domain.gamification.PetCareEngine.DEFAULT_STAT,
    val happiness: Int = com.example.domain.gamification.PetCareEngine.DEFAULT_STAT,
    val cleanliness: Int = com.example.domain.gamification.PetCareEngine.DEFAULT_STAT,
    val bondXp: Int = 0,
    val timesFed: Int = 0,
    val timesPetted: Int = 0,
    val timesCleaned: Int = 0,
    val lastUpdatedAt: Long = System.currentTimeMillis(),
    val selectedFoodId: String = ""
)

fun PetCareEntity.toSnapshot(): com.example.domain.gamification.PetCareSnapshot =
    com.example.domain.gamification.PetCareSnapshot(
        critterId = critterId,
        customName = customName,
        fullness = fullness,
        happiness = happiness,
        cleanliness = cleanliness,
        bondXp = bondXp,
        timesFed = timesFed,
        timesPetted = timesPetted,
        timesCleaned = timesCleaned,
        lastUpdatedAt = lastUpdatedAt,
        selectedFoodId = selectedFoodId
    )

fun com.example.domain.gamification.PetCareSnapshot.toEntity(profileId: Long): PetCareEntity =
    PetCareEntity(
        profileId = profileId,
        critterId = critterId,
        customName = customName,
        fullness = fullness,
        happiness = happiness,
        cleanliness = cleanliness,
        bondXp = bondXp,
        timesFed = timesFed,
        timesPetted = timesPetted,
        timesCleaned = timesCleaned,
        lastUpdatedAt = lastUpdatedAt,
        selectedFoodId = selectedFoodId
    )

@Entity(
    tableName = "unlocked_pet_foods",
    primaryKeys = ["profileId", "foodId"],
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
data class UnlockedPetFoodEntity(
    val profileId: Long,
    val foodId: String,
    val sourceLabel: String = "",
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "mini_game_stats",
    primaryKeys = ["profileId", "gameId"],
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
data class MiniGameStatEntity(
    val profileId: Long,
    val gameId: String,
    val highScore: Int = 0,
    val lastScore: Int = 0,
    val totalPlays: Int = 0,
    val totalStarsEarned: Int = 0,
    val bestDetailValue: Int = 0,
    val lastPlayedAt: Long = 0L,
    val highScoreAchievedAt: Long = 0L
)

fun MiniGameStatEntity.toSnapshot(): com.example.domain.gamification.MiniGameStatSnapshot? {
    val parsedId = com.example.domain.gamification.MiniGameId.fromId(gameId) ?: return null
    return com.example.domain.gamification.MiniGameStatSnapshot(
        gameId = parsedId,
        highScore = highScore,
        lastScore = lastScore,
        totalPlays = totalPlays,
        totalStarsEarned = totalStarsEarned,
        bestDetailValue = bestDetailValue,
        lastPlayedAt = lastPlayedAt,
        highScoreAchievedAt = highScoreAchievedAt
    )
}

fun com.example.domain.gamification.MiniGameStatSnapshot.toEntity(profileId: Long): MiniGameStatEntity =
    MiniGameStatEntity(
        profileId = profileId,
        gameId = gameId.id,
        highScore = highScore,
        lastScore = lastScore,
        totalPlays = totalPlays,
        totalStarsEarned = totalStarsEarned,
        bestDetailValue = bestDetailValue,
        lastPlayedAt = lastPlayedAt,
        highScoreAchievedAt = highScoreAchievedAt
    )



