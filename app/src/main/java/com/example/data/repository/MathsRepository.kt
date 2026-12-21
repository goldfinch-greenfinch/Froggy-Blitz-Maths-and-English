package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AnsweredQuestionEntity
import com.example.data.local.AppDatabase
import com.example.data.local.AttemptLogEntity
import com.example.data.local.CategoryProgressEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.ClaimedStampSetBonusEntity
import com.example.data.local.CollectedStampEntity
import com.example.data.local.MiniGameStatEntity
import com.example.data.local.PetCareEntity
import com.example.data.local.SessionCategoryDiffEntity
import com.example.data.local.SessionRecordEntity
import com.example.data.local.UnlockedAchievementEntity
import com.example.data.local.UnlockedPetFoodEntity
import com.example.data.local.UnlockedPondCollectibleEntity
import com.example.data.local.toEntity
import com.example.data.local.toSnapshot
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.Subject
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.EquippedAccessories
import com.example.domain.gamification.ChestLootItem
import com.example.domain.gamification.ChestTier
import com.example.domain.gamification.CollectibleRarity
import com.example.domain.gamification.FrogBirthdayEngine
import com.example.domain.gamification.FrogBirthdayGift
import com.example.domain.gamification.FrogHopBonusPrize
import com.example.domain.gamification.FrogSkin
import com.example.domain.gamification.FrogStamp
import com.example.domain.gamification.FrogStampCatalog
import com.example.domain.gamification.LilyPadPrize
import com.example.domain.gamification.MiniGameId
import com.example.domain.gamification.MiniGameStatsEngine
import com.example.domain.gamification.PetCareAction
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PetCareSnapshot
import com.example.domain.gamification.PetFoodCatalog
import com.example.domain.gamification.PetFoodItem
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.domain.gamification.PondCollectibleItem
import com.example.domain.gamification.PondCritter
import com.example.domain.gamification.SeasonalEncounterEngine
import com.example.domain.gamification.SeasonalEncounterPrize
import com.example.domain.gamification.SeasonalEvent
import com.example.domain.gamification.SlotOutcome
import com.example.domain.gamification.StampSetBonusDefinition
import com.example.domain.gamification.StampSetBonusEngine
import com.example.domain.gamification.TadpoleWheelOutcome
import com.example.domain.gamification.TadpoleWheelPrize
import kotlinx.coroutines.flow.Flow

data class RewardApplyResult(
    val profile: ChildProfileEntity,
    val newlyCompletedSets: List<StampSetBonusDefinition> = emptyList(),
    val newlyUnlockedCollectibles: List<PondCollectibleItem> = emptyList(),
    val newlyUnlockedFoods: List<PetFoodItem> = emptyList(),
    val isNewMiniGameHighScore: Boolean = false,
    val miniGameHighScore: Int = 0,
    val previousMiniGameHighScore: Int = 0
)

class MathsRepository(private val db: AppDatabase) {

    private val profileDao = db.profileDao()
    private val progressDao = db.progressDao()
    private val sessionDao = db.sessionDao()
    private val stampDao = db.stampDao()
    private val pondCollectibleDao = db.pondCollectibleDao()
    private val petCareDao = db.petCareDao()
    private val petFoodDao = db.petFoodDao()
    private val miniGameStatDao = db.miniGameStatDao()

    fun observeAllProfiles(): Flow<List<ChildProfileEntity>> = profileDao.observeAllProfiles()

    fun observeProfile(profileId: Long): Flow<ChildProfileEntity?> = profileDao.observeProfile(profileId)

    fun observeCategoryProgress(profileId: Long): Flow<List<CategoryProgressEntity>> =
        progressDao.observeProgressForProfile(profileId)

    fun observeRecentSessions(profileId: Long): Flow<List<SessionRecordEntity>> =
        sessionDao.observeRecentSessions(profileId)

    fun observeAchievements(profileId: Long): Flow<List<UnlockedAchievementEntity>> =
        sessionDao.observeAchievements(profileId)

    fun observeCategoryAttempts(profileId: Long, categoryId: String): Flow<List<AttemptLogEntity>> =
        sessionDao.observeRecentAttemptsForCategory(profileId, categoryId)

    fun observeCollectedStamps(profileId: Long): Flow<List<CollectedStampEntity>> =
        stampDao.observeStampsForProfile(profileId)

    suspend fun getCollectedStamps(profileId: Long): List<CollectedStampEntity> =
        stampDao.getStampsForProfile(profileId)

    suspend fun getCollectedStamp(profileId: Long, stampId: String): CollectedStampEntity? =
        stampDao.getStamp(profileId, stampId)

    fun observeUnlockedCollectibles(profileId: Long): Flow<List<UnlockedPondCollectibleEntity>> =
        pondCollectibleDao.observeUnlockedCollectibles(profileId)

    fun observePetCareStates(profileId: Long): Flow<List<PetCareEntity>> =
        petCareDao.observePetCareForProfile(profileId)

    fun observeUnlockedPetFoods(profileId: Long): Flow<List<UnlockedPetFoodEntity>> =
        petFoodDao.observeUnlockedFoods(profileId)

    fun observeMiniGameStats(profileId: Long): Flow<List<MiniGameStatEntity>> =
        miniGameStatDao.observeStatsForProfile(profileId)

    suspend fun getMiniGameStats(profileId: Long): List<MiniGameStatEntity> =
        miniGameStatDao.getStatsForProfile(profileId)

    suspend fun getUnlockedPetFoods(profileId: Long): List<UnlockedPetFoodEntity> =
        petFoodDao.getUnlockedFoods(profileId)

    suspend fun getUnlockedCollectibles(profileId: Long): List<UnlockedPondCollectibleEntity> =
        pondCollectibleDao.getUnlockedCollectibles(profileId)

    fun observeClaimedSetBonuses(profileId: Long): Flow<List<ClaimedStampSetBonusEntity>> =
        pondCollectibleDao.observeClaimedSetBonuses(profileId)

    suspend fun getClaimedSetBonuses(profileId: Long): List<ClaimedStampSetBonusEntity> =
        pondCollectibleDao.getClaimedSetBonuses(profileId)

    suspend fun getProfile(profileId: Long): ChildProfileEntity? = profileDao.getProfileById(profileId)

    suspend fun getCategoryProgress(profileId: Long): List<CategoryProgressEntity> =
        progressDao.getProgressForProfile(profileId)

    suspend fun getUnlockedAchievements(profileId: Long): List<UnlockedAchievementEntity> =
        sessionDao.getAchievements(profileId)

    suspend fun getAnsweredQuestions(profileId: Long): List<AnsweredQuestionEntity> =
        sessionDao.getAnsweredQuestionsForProfile(profileId)

    suspend fun createProfile(
        name: String,
        avatarKey: String,
        startingYearGroup: Int
    ): ChildProfileEntity = db.withTransaction {
        val trimmed = name.trim().ifEmpty { "Explorer" }
        val provisionalProfile = ChildProfileEntity(
            name = trimmed,
            avatarKey = avatarKey,
            startingYearGroup = startingYearGroup
        )
        val profileId = profileDao.insertProfile(provisionalProfile)
        val initialProgress = AdaptiveEngine.seedInitialProgress(profileId, startingYearGroup)
        progressDao.upsertAllProgress(initialProgress)

        val mathsComposite = AdaptiveEngine.computeCompositeScore(initialProgress, Subject.MATHS)
        val mathsAge = AdaptiveEngine.compositeToMathsAgeMonths(mathsComposite)
        val engComposite = AdaptiveEngine.computeCompositeScore(initialProgress, Subject.ENGLISH)
        val engAge = AdaptiveEngine.compositeToMathsAgeMonths(engComposite)
        val initialFrogAgeYears = AdaptiveEngine.frogAgeYears(
            AdaptiveEngine.computeFrogLearningAgeMonths(mathsAge, engAge)
        )
        val finalized = provisionalProfile.copy(
            id = profileId,
            compositeScore = mathsComposite,
            mathsAgeMonths = mathsAge,
            englishCompositeScore = engComposite,
            englishAgeMonths = engAge,
            highestBirthdayAgeCelebrated = maxOf(4, initialFrogAgeYears)
        )
        profileDao.updateProfile(finalized)
        finalized
    }

    suspend fun ensureAllCategoriesSeeded(profileId: Long): List<CategoryProgressEntity> = db.withTransaction {
        val existing = progressDao.getProgressForProfile(profileId)
        val workingById = existing.associateBy { it.categoryId }.toMutableMap()

        val missing = CurriculumRegistry.allCategories
            .sortedBy { it.curriculumOrder }
            .filter { it.id !in workingById }
            .map { cat ->
                val canUnlock = cat.prerequisites.isEmpty() ||
                    AdaptiveEngine.arePrerequisitesMet(cat.id, workingById)
                val entity = CategoryProgressEntity(
                    profileId = profileId,
                    categoryId = cat.id,
                    masteryScore = if (canUnlock) 6.0 else 0.0,
                    currentLevel = 1,
                    isUnlocked = canUnlock
                )
                workingById[cat.id] = entity
                entity
            }
        if (missing.isNotEmpty()) {
            progressDao.insertMissingProgress(missing)
            return@withTransaction progressDao.getProgressForProfile(profileId)
        }
        existing
    }

    suspend fun deleteProfile(profileId: Long) {
        profileDao.deleteProfileById(profileId)
    }

    suspend fun setSoundEnabled(profileId: Long, enabled: Boolean) {
        profileDao.updateSoundEnabled(profileId, enabled)
    }

    suspend fun setTtsEnabled(profileId: Long, enabled: Boolean) {
        profileDao.updateTtsEnabled(profileId, enabled)
    }

    suspend fun updateProfile(profile: ChildProfileEntity) {
        profileDao.updateProfile(profile)
    }

    suspend fun upsertProgress(progress: CategoryProgressEntity) {
        progressDao.upsertProgress(progress)
    }

    suspend fun upsertAllProgress(items: List<CategoryProgressEntity>) {
        progressDao.upsertAllProgress(items)
    }

    data class AutosaveTurnResult(
        val sessionId: Long,
        val newlyCompletedSets: List<StampSetBonusDefinition> = emptyList()
    )

    /**
     * Atomically persists a single answered turn together with the complete, up-to-date
     * session record, category diffs, unlocked achievements, and their mapped Achievement Stamps
     * so that exiting the app at any point without tapping Finish still leaves a complete saved session.
     */
    suspend fun autosaveTurn(
        session: SessionRecordEntity,
        updatedProgress: CategoryProgressEntity,
        attempt: AttemptLogEntity,
        updatedProfile: ChildProfileEntity,
        unlockedAchievementIds: List<String>,
        categoryDiffs: List<SessionCategoryDiffEntity>,
        questionSignature: String = ""
    ): AutosaveTurnResult = db.withTransaction {
        val savedSessionId = if (session.id == 0L) {
            sessionDao.insertSession(session)
        } else {
            sessionDao.updateSession(session)
            session.id
        }

        progressDao.upsertProgress(updatedProgress)
        sessionDao.insertAttempt(attempt.copy(sessionId = savedSessionId))
        profileDao.updateProfile(updatedProfile)

        if (questionSignature.isNotBlank()) {
            val prev = sessionDao.getAnsweredQuestion(updatedProfile.id, questionSignature)
            sessionDao.upsertAnsweredQuestion(
                AnsweredQuestionEntity(
                    profileId = updatedProfile.id,
                    signature = questionSignature,
                    categoryId = attempt.categoryId,
                    level = attempt.level,
                    lastWasCorrect = attempt.isCorrect,
                    wrongCount = (prev?.wrongCount ?: 0) + if (attempt.isCorrect) 0 else 1,
                    lastAnsweredAt = attempt.timestamp
                )
            )
        }

        var grantedAchievementStamp = false
        for (achId in unlockedAchievementIds) {
            sessionDao.insertAchievement(
                UnlockedAchievementEntity(
                    profileId = updatedProfile.id,
                    achievementId = achId,
                    sessionId = savedSessionId
                )
            )
            val stampId = CurriculumRegistry.achievementById(achId)?.stampId
            if (!stampId.isNullOrBlank() && stampDao.getStamp(updatedProfile.id, stampId) == null) {
                upsertCollectedStamp(updatedProfile.id, stampId, attempt.timestamp)
                grantedAchievementStamp = true
            }
        }

        val newlyCompletedSets = if (grantedAchievementStamp) {
            val (profileWithSetBonuses, sets) = evaluateAndApplyStampSetBonuses(updatedProfile, attempt.timestamp)
            if (sets.isNotEmpty()) {
                profileDao.updateProfile(profileWithSetBonuses)
            }
            sets
        } else {
            emptyList()
        }

        sessionDao.deleteCategoryDiffsForSession(savedSessionId)
        if (categoryDiffs.isNotEmpty()) {
            sessionDao.insertCategoryDiffs(categoryDiffs.map { it.copy(sessionId = savedSessionId) })
        }

        AutosaveTurnResult(
            sessionId = savedSessionId,
            newlyCompletedSets = newlyCompletedSets
        )
    }

    suspend fun updateSessionEndedAt(sessionId: Long, endedAt: Long) {
        if (sessionId <= 0L) return
        sessionDao.updateSessionEndedAt(sessionId, endedAt)
    }

    suspend fun finishSession(
        session: SessionRecordEntity,
        diffs: List<SessionCategoryDiffEntity>
    ) = db.withTransaction {
        val savedSessionId = if (session.id == 0L) {
            sessionDao.insertSession(session)
        } else {
            sessionDao.updateSession(session)
            session.id
        }
        sessionDao.deleteCategoryDiffsForSession(savedSessionId)
        if (diffs.isNotEmpty()) {
            sessionDao.insertCategoryDiffs(diffs.map { it.copy(sessionId = savedSessionId) })
        }
    }

    suspend fun getSessionDiffs(sessionId: Long): List<SessionCategoryDiffEntity> =
        sessionDao.getCategoryDiffs(sessionId)

    /**
     * Atomically verifies star balance & ownership, deducts stars, adds the accessory to inventory,
     * and optionally equips it immediately (or only if its slot is empty).
     * Returns the updated profile if purchased, or null if insufficient stars / already owned.
     */
    suspend fun purchaseAccessory(
        profileId: Long,
        accessory: com.example.domain.frog.FrogAccessory,
        equipImmediately: Boolean = false,
        autoEquipIfSlotEmpty: Boolean = false
    ): ChildProfileEntity? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val owned = com.example.domain.frog.AccessoryCatalog.parseOwnedIds(profile.ownedAccessoryIds)
        if (accessory.id in owned) return@withTransaction null
        if (profile.stars < accessory.price) return@withTransaction null

        val nextOwned = owned + accessory.id
        val currentEquipped = com.example.domain.frog.EquippedAccessories.deserialize(profile.equippedAccessories)
        val nextEquipped = when {
            equipImmediately -> currentEquipped.withEquipped(accessory)
            autoEquipIfSlotEmpty && currentEquipped.accessoryIdFor(accessory.category) == null ->
                currentEquipped.withEquipped(accessory)
            else -> currentEquipped
        }

        val updated = profile.copy(
            stars = profile.stars - accessory.price,
            ownedAccessoryIds = com.example.domain.frog.AccessoryCatalog.serializeOwnedIds(nextOwned),
            equippedAccessories = nextEquipped.serialize()
        )
        profileDao.updateProfile(updated)
        updated
    }

    suspend fun updateEquippedAccessories(
        profileId: Long,
        equipped: com.example.domain.frog.EquippedAccessories
    ): ChildProfileEntity? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val owned = com.example.domain.frog.AccessoryCatalog.parseOwnedIds(profile.ownedAccessoryIds)
        // Guard: only allow equipping items actually owned by this profile
        val sanitizedSlots = equipped.slots.filterValues { it in owned }
        val updated = profile.copy(
            equippedAccessories = com.example.domain.frog.EquippedAccessories(sanitizedSlots).serialize()
        )
        profileDao.updateProfile(updated)
        updated
    }

    suspend fun equipOwnedAccessory(
        profileId: Long,
        accessory: com.example.domain.frog.FrogAccessory
    ): ChildProfileEntity? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val owned = com.example.domain.frog.AccessoryCatalog.parseOwnedIds(profile.ownedAccessoryIds)
        if (accessory.id !in owned) return@withTransaction null
        val currentEquipped = com.example.domain.frog.EquippedAccessories.deserialize(profile.equippedAccessories)
        val updated = profile.copy(
            equippedAccessories = currentEquipped.withEquipped(accessory).serialize()
        )
        profileDao.updateProfile(updated)
        updated
    }

    suspend fun applyFrogTraitAppearance(
        profileId: Long,
        transform: (com.example.domain.frog.FrogAppearance) -> com.example.domain.frog.FrogAppearance
    ): ChildProfileEntity? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val current = com.example.domain.frog.FrogAppearance.fromKey(profile.avatarKey)
        val updated = profile.copy(
            avatarKey = transform(current).toKey(),
            // Clear rare skin override if the player equips a custom colour/texture/pattern directly
            equippedSkinId = ""
        )
        profileDao.updateProfile(updated)
        updated
    }

    private suspend fun upsertCollectedStamp(profileId: Long, stampId: String, now: Long) {
        val existing = stampDao.getStamp(profileId, stampId)
        val entity = if (existing == null) {
            CollectedStampEntity(
                profileId = profileId,
                stampId = stampId,
                count = 1,
                firstCollectedAt = now,
                lastCollectedAt = now
            )
        } else {
            existing.copy(count = existing.count + 1, lastCollectedAt = now)
        }
        stampDao.upsertStamp(entity)
    }

    private suspend fun insertUnlockedCollectible(
        profileId: Long,
        item: PondCollectibleItem,
        now: Long
    ) {
        pondCollectibleDao.insertCollectible(
            UnlockedPondCollectibleEntity(
                profileId = profileId,
                collectibleId = item.id,
                collectibleType = item.type.name,
                unlockedAt = now
            )
        )
    }

    /**
     * Inserts a newly unlocked pet food for this profile if not already owned.
     * Returns true when the food is brand new so callers can trigger the achievement pop-up.
     */
    private suspend fun insertUnlockedPetFoodIfNew(
        profileId: Long,
        food: PetFoodItem,
        sourceLabel: String,
        now: Long
    ): Boolean {
        if (food.isStarter) return false
        val rowId = petFoodDao.insertUnlockedFood(
            UnlockedPetFoodEntity(
                profileId = profileId,
                foodId = food.id,
                sourceLabel = sourceLabel,
                unlockedAt = now
            )
        )
        return rowId != -1L
    }

    /**
     * Rolls an optional bonus pet food discovery inside an encounter transaction.
     */
    private suspend fun maybeUnlockBonusEncounterFood(
        profileId: Long,
        chance: Float,
        sourceLabel: String,
        maxRarity: CollectibleRarity,
        now: Long
    ): PetFoodItem? {
        val ownedFoods = petFoodDao.getUnlockedFoods(profileId).map { it.foodId }.toSet()
        val ownedCritters = pondCollectibleDao.getUnlockedCollectibles(profileId)
            .map { it.collectibleId }
            .filter { PondCollectibleCatalog.critterById(it) != null }
            .toSet()
        val rolled = PetFoodCatalog.rollEncounterBonusFood(
            encounterSourceChance = chance,
            ownedFoodIds = ownedFoods,
            ownedCritterIds = ownedCritters,
            maxRarity = maxRarity
        ) ?: return null
        return if (insertUnlockedPetFoodIfNew(profileId, rolled, sourceLabel, now)) rolled else null
    }

    /**
     * Checks whether any Frog Stamp Book rarity set became complete after collecting a stamp.
     * Awards bonus stars + exclusive frog accessory and marks each completed set as claimed.
     * Must be invoked inside an active Room transaction.
     */
    private suspend fun evaluateAndApplyStampSetBonuses(
        profile: ChildProfileEntity,
        now: Long
    ): Pair<ChildProfileEntity, List<StampSetBonusDefinition>> {
        val collectedIds = stampDao.getStampsForProfile(profile.id).map { it.stampId }.toSet()
        val claimedIds = pondCollectibleDao.getClaimedSetBonuses(profile.id).map { it.rarityId }.toSet()
        val newlyCompleted = StampSetBonusEngine.evaluateNewlyCompletedSets(
            ownedStampIds = collectedIds,
            claimedRarityNames = claimedIds
        )
        if (newlyCompleted.isEmpty()) return profile to emptyList()

        var bonusStars = 0
        val ownedAcc = AccessoryCatalog.parseOwnedIds(profile.ownedAccessoryIds).toMutableSet()
        for (bonus in newlyCompleted) {
            bonusStars += bonus.bonusStars
            ownedAcc.add(bonus.exclusiveAccessoryId)
            pondCollectibleDao.insertClaimedSetBonus(
                ClaimedStampSetBonusEntity(
                    profileId = profile.id,
                    rarityId = bonus.rarity.name,
                    claimedAt = now
                )
            )
        }
        val updated = profile.copy(
            stars = profile.stars + bonusStars,
            ownedAccessoryIds = AccessoryCatalog.serializeOwnedIds(ownedAcc)
        )
        return updated to newlyCompleted
    }

    suspend fun applySlotMachineOutcome(
        profileId: Long,
        outcome: SlotOutcome
    ): RewardApplyResult? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val now = System.currentTimeMillis()
        var grantedStamp = false
        val unlockedFoods = mutableListOf<PetFoodItem>()
        val baseUpdated = when (outcome) {
            is SlotOutcome.Nothing -> profile
            is SlotOutcome.GoldStars -> profile.copy(stars = profile.stars + outcome.amount)
            is SlotOutcome.Key -> profile.copy(keys = profile.keys + outcome.count)
            is SlotOutcome.Stamp -> {
                grantedStamp = true
                upsertCollectedStamp(profileId, outcome.stamp.id, now)
                profile.copy(stars = profile.stars + outcome.duplicateBonusStars)
            }
        }
        // Winning a Pond Slot Machine spin can also pop out a surprise unlockable pet treat!
        if (outcome !is SlotOutcome.Nothing) {
            val bonusFood = maybeUnlockBonusEncounterFood(
                profileId = profileId,
                chance = 0.42f,
                sourceLabel = "Pond Slot Machine",
                maxRarity = CollectibleRarity.EPIC,
                now = now
            )
            if (bonusFood != null) unlockedFoods.add(bonusFood)
        }
        val (finalProfile, completedSets) = if (grantedStamp) {
            evaluateAndApplyStampSetBonuses(baseUpdated, now)
        } else {
            baseUpdated to emptyList()
        }
        profileDao.updateProfile(finalProfile)
        RewardApplyResult(
            profile = finalProfile,
            newlyCompletedSets = completedSets,
            newlyUnlockedFoods = unlockedFoods
        )
    }

    suspend fun unlockChestAndApplyLoot(
        profileId: Long,
        tier: ChestTier,
        loot: List<ChestLootItem>
    ): RewardApplyResult? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        if (profile.keys < tier.keysRequired) return@withTransaction null

        val now = System.currentTimeMillis()
        var addedStars = 0
        var grantedStamp = false
        val unlockedCollectibles = mutableListOf<PondCollectibleItem>()
        val unlockedFoods = mutableListOf<PetFoodItem>()
        val ownedAcc = AccessoryCatalog.parseOwnedIds(profile.ownedAccessoryIds).toMutableSet()

        for (item in loot) {
            when (item) {
                is ChestLootItem.GoldStars -> addedStars += item.amount
                is ChestLootItem.Accessory -> ownedAcc.add(item.accessory.id)
                is ChestLootItem.Stamp -> {
                    grantedStamp = true
                    upsertCollectedStamp(profileId, item.stamp.id, now)
                    addedStars += item.duplicateBonusStars
                }
                is ChestLootItem.Collectible -> {
                    insertUnlockedCollectible(profileId, item.item, now)
                    unlockedCollectibles.add(item.item)
                }
                is ChestLootItem.PetFood -> {
                    if (insertUnlockedPetFoodIfNew(profileId, item.food, tier.title, now)) {
                        unlockedFoods.add(item.food)
                    }
                }
            }
        }

        val baseUpdated = profile.copy(
            keys = (profile.keys - tier.keysRequired).coerceAtLeast(0),
            stars = profile.stars + addedStars,
            ownedAccessoryIds = AccessoryCatalog.serializeOwnedIds(ownedAcc)
        )
        val (finalProfile, completedSets) = if (grantedStamp) {
            evaluateAndApplyStampSetBonuses(baseUpdated, now)
        } else {
            baseUpdated to emptyList()
        }
        profileDao.updateProfile(finalProfile)
        RewardApplyResult(
            profile = finalProfile,
            newlyCompletedSets = completedSets,
            newlyUnlockedCollectibles = unlockedCollectibles,
            newlyUnlockedFoods = unlockedFoods
        )
    }

    suspend fun applyLilyPadOutcome(
        profileId: Long,
        prize: LilyPadPrize
    ): RewardApplyResult? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val now = System.currentTimeMillis()
        var grantedStamp = false
        val unlockedFoods = mutableListOf<PetFoodItem>()
        val baseUpdated = when (prize) {
            LilyPadPrize.Splash -> profile
            is LilyPadPrize.GoldStars -> profile.copy(stars = profile.stars + prize.amount)
            is LilyPadPrize.Key -> profile.copy(keys = profile.keys + prize.count)
            is LilyPadPrize.PetFood -> {
                if (insertUnlockedPetFoodIfNew(profileId, prize.food, "Lucky Lily Pads", now)) {
                    unlockedFoods.add(prize.food)
                }
                profile
            }
            is LilyPadPrize.Stamp -> {
                grantedStamp = true
                upsertCollectedStamp(profileId, prize.stamp.id, now)
                profile.copy(stars = profile.stars + prize.duplicateBonusStars)
            }
        }
        val (finalProfile, completedSets) = if (grantedStamp) {
            evaluateAndApplyStampSetBonuses(baseUpdated, now)
        } else {
            baseUpdated to emptyList()
        }
        profileDao.updateProfile(finalProfile)
        RewardApplyResult(
            profile = finalProfile,
            newlyCompletedSets = completedSets,
            newlyUnlockedFoods = unlockedFoods
        )
    }

    suspend fun applySeasonalSurpriseOutcome(
        profileId: Long,
        season: SeasonalEvent,
        prize: SeasonalEncounterPrize
    ): RewardApplyResult? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val now = System.currentTimeMillis()
        val sourceLabel = SeasonalEncounterEngine.specFor(season).gameTitle
        var grantedStamp = false
        val unlockedFoods = mutableListOf<PetFoodItem>()
        val baseUpdated = when (prize) {
            is SeasonalEncounterPrize.GoldStars -> profile.copy(stars = profile.stars + prize.amount)
            is SeasonalEncounterPrize.Key -> profile.copy(keys = profile.keys + prize.count)
            is SeasonalEncounterPrize.Accessory -> {
                val owned = AccessoryCatalog.parseOwnedIds(profile.ownedAccessoryIds).toMutableSet()
                owned.add(prize.accessory.id)
                profile.copy(ownedAccessoryIds = AccessoryCatalog.serializeOwnedIds(owned))
            }
            is SeasonalEncounterPrize.PetFood -> {
                if (insertUnlockedPetFoodIfNew(profileId, prize.food, sourceLabel, now)) {
                    unlockedFoods.add(prize.food)
                }
                profile
            }
            is SeasonalEncounterPrize.Stamp -> {
                grantedStamp = true
                upsertCollectedStamp(profileId, prize.stamp.id, now)
                profile.copy(stars = profile.stars + prize.duplicateBonusStars)
            }
        }
        val (finalProfile, completedSets) = if (grantedStamp) {
            evaluateAndApplyStampSetBonuses(baseUpdated, now)
        } else {
            baseUpdated to emptyList()
        }
        profileDao.updateProfile(finalProfile)
        RewardApplyResult(
            profile = finalProfile,
            newlyCompletedSets = completedSets,
            newlyUnlockedFoods = unlockedFoods
        )
    }

    suspend fun applyFrogHopBankOutcome(
        profileId: Long,
        potStars: Int,
        bonusPrize: FrogHopBonusPrize?
    ): RewardApplyResult? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val now = System.currentTimeMillis()
        var addedStars = potStars.coerceAtLeast(0)
        var addedKeys = 0
        var grantedStamp = false
        val unlockedCollectibles = mutableListOf<PondCollectibleItem>()
        val unlockedFoods = mutableListOf<PetFoodItem>()

        when (bonusPrize) {
            null -> Unit
            is FrogHopBonusPrize.Key -> addedKeys += bonusPrize.count
            is FrogHopBonusPrize.Stamp -> {
                grantedStamp = true
                upsertCollectedStamp(profileId, bonusPrize.stamp.id, now)
                addedStars += bonusPrize.duplicateBonusStars
            }
            is FrogHopBonusPrize.Collectible -> {
                insertUnlockedCollectible(profileId, bonusPrize.item, now)
                unlockedCollectibles.add(bonusPrize.item)
            }
            is FrogHopBonusPrize.ExtraGold -> addedStars += bonusPrize.amount
        }

        // Bold Frog Hop runs (Pad 2+ or Pad 3 conquer) can forage a new pet treat!
        val forageChance = when {
            bonusPrize != null -> 0.72f
            potStars >= 6 -> 0.45f
            potStars > 0 -> 0.22f
            else -> 0f
        }
        val bonusFood = maybeUnlockBonusEncounterFood(
            profileId = profileId,
            chance = forageChance,
            sourceLabel = "Risk-or-Keep Frog Hop",
            maxRarity = if (bonusPrize != null) CollectibleRarity.LEGENDARY else CollectibleRarity.RARE,
            now = now
        )
        if (bonusFood != null) unlockedFoods.add(bonusFood)

        val baseUpdated = profile.copy(
            stars = profile.stars + addedStars,
            keys = profile.keys + addedKeys
        )
        val (finalProfile, completedSets) = if (grantedStamp) {
            evaluateAndApplyStampSetBonuses(baseUpdated, now)
        } else {
            baseUpdated to emptyList()
        }
        profileDao.updateProfile(finalProfile)
        RewardApplyResult(
            profile = finalProfile,
            newlyCompletedSets = completedSets,
            newlyUnlockedCollectibles = unlockedCollectibles,
            newlyUnlockedFoods = unlockedFoods
        )
    }

    suspend fun applyMiniGameEncounterReward(
        profileId: Long,
        starsEarned: Int,
        sourceLabel: String
    ): RewardApplyResult? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val safeStars = starsEarned.coerceAtLeast(0)
        val now = System.currentTimeMillis()
        val unlockedFoods = mutableListOf<PetFoodItem>()

        // Strong mini-game runs can also forage a surprise pond pet treat!
        val forageChance = when {
            safeStars >= 16 -> 0.55f
            safeStars >= 8 -> 0.30f
            else -> 0f
        }
        val bonusFood = maybeUnlockBonusEncounterFood(
            profileId = profileId,
            chance = forageChance,
            sourceLabel = sourceLabel,
            maxRarity = if (safeStars >= 18) CollectibleRarity.EPIC else CollectibleRarity.RARE,
            now = now
        )
        if (bonusFood != null) unlockedFoods.add(bonusFood)

        val updatedProfile = profile.copy(stars = profile.stars + safeStars)
        profileDao.updateProfile(updatedProfile)
        RewardApplyResult(
            profile = updatedProfile,
            newlyUnlockedFoods = unlockedFoods
        )
    }

    /**
     * Atomically records a completed mini-game run (always updating play count & high-score
     * stats, even when [score] is 0), awards earned stars + optional bonus pet food, and returns
     * whether this run set a brand-new personal high score.
     */
    suspend fun recordMiniGamePlayAndReward(
        profileId: Long,
        gameId: MiniGameId,
        score: Int,
        starsEarned: Int,
        detailValue: Int,
        sourceLabel: String
    ): RewardApplyResult? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val safeStars = starsEarned.coerceAtLeast(0)
        val now = System.currentTimeMillis()

        val existingEntity = miniGameStatDao.getStat(profileId, gameId.id)
        val recordOutcome = MiniGameStatsEngine.recordPlay(
            existing = existingEntity?.toSnapshot(),
            gameId = gameId,
            score = score,
            starsEarned = safeStars,
            detailValue = detailValue,
            nowMs = now
        )
        miniGameStatDao.upsertStat(recordOutcome.updated.toEntity(profileId))

        val unlockedFoods = mutableListOf<PetFoodItem>()
        if (safeStars > 0) {
            val forageChance = when {
                safeStars >= 16 -> 0.55f
                safeStars >= 8 -> 0.30f
                else -> 0f
            }
            val bonusFood = maybeUnlockBonusEncounterFood(
                profileId = profileId,
                chance = forageChance,
                sourceLabel = sourceLabel,
                maxRarity = if (safeStars >= 18) CollectibleRarity.EPIC else CollectibleRarity.RARE,
                now = now
            )
            if (bonusFood != null) unlockedFoods.add(bonusFood)
        }

        val updatedProfile = if (safeStars > 0) {
            profile.copy(stars = profile.stars + safeStars).also { profileDao.updateProfile(it) }
        } else {
            profile
        }
        RewardApplyResult(
            profile = updatedProfile,
            newlyUnlockedFoods = unlockedFoods,
            isNewMiniGameHighScore = recordOutcome.isNewHighScore,
            miniGameHighScore = recordOutcome.updated.highScore,
            previousMiniGameHighScore = recordOutcome.previousHighScore
        )
    }

    suspend fun applyTadpoleWheelOutcome(
        profileId: Long,
        outcome: TadpoleWheelOutcome
    ): RewardApplyResult? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val now = System.currentTimeMillis()
        var grantedStamp = false
        val unlockedCollectibles = mutableListOf<PondCollectibleItem>()
        val unlockedFoods = mutableListOf<PetFoodItem>()

        val baseUpdated = when (val prize = outcome.prize) {
            is TadpoleWheelPrize.GoldStars -> profile.copy(stars = profile.stars + prize.amount)
            is TadpoleWheelPrize.Key -> profile.copy(keys = profile.keys + prize.count)
            is TadpoleWheelPrize.Stamp -> {
                grantedStamp = true
                upsertCollectedStamp(profileId, prize.stamp.id, now)
                profile.copy(stars = profile.stars + prize.duplicateBonusStars)
            }
            is TadpoleWheelPrize.Collectible -> {
                insertUnlockedCollectible(profileId, prize.item, now)
                unlockedCollectibles.add(prize.item)
                profile
            }
        }
        // Big 15-streak Tadpole Wheel celebration grants a high chance at a special gourmet pet food!
        val bonusFood = maybeUnlockBonusEncounterFood(
            profileId = profileId,
            chance = 0.85f,
            sourceLabel = "Tadpole Wheel of Fortune",
            maxRarity = CollectibleRarity.LEGENDARY,
            now = now
        )
        if (bonusFood != null) unlockedFoods.add(bonusFood)

        val (finalProfile, completedSets) = if (grantedStamp) {
            evaluateAndApplyStampSetBonuses(baseUpdated, now)
        } else {
            baseUpdated to emptyList()
        }
        profileDao.updateProfile(finalProfile)
        RewardApplyResult(
            profile = finalProfile,
            newlyCompletedSets = completedSets,
            newlyUnlockedCollectibles = unlockedCollectibles,
            newlyUnlockedFoods = unlockedFoods
        )
    }

    /**
     * Atomically awards the randomly picked free Frog Birthday gift from the Birthday Balloon Pop
     * mini-game and optionally equips an unlocked accessory, skin, biome, or pond pet right away.
     */
    suspend fun applyBirthdayGift(
        profileId: Long,
        gift: FrogBirthdayGift,
        birthdayAgeYears: Int,
        equipIfPossible: Boolean = false
    ): RewardApplyResult? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val now = System.currentTimeMillis()
        val sourceLabel = "${FrogBirthdayEngine.ordinalAge(birthdayAgeYears)} Frog Birthday Gift"

        var addedStars = 0
        var addedKeys = 0
        var grantedStamp = false
        val ownedAcc = AccessoryCatalog.parseOwnedIds(profile.ownedAccessoryIds).toMutableSet()
        var equippedAcc = EquippedAccessories.deserialize(profile.equippedAccessories)
        var equippedSkinId = profile.equippedSkinId
        var equippedBiomeId = profile.equippedBiomeId
        val equippedCritters = PondCollectibleCatalog.parseEquippedCritterIds(profile.equippedCritterIds).toMutableList()
        val unlockedCollectibles = mutableListOf<PondCollectibleItem>()
        val unlockedFoods = mutableListOf<PetFoodItem>()

        when (gift) {
            is FrogBirthdayGift.Accessory -> {
                ownedAcc.add(gift.accessory.id)
                if (equipIfPossible) {
                    equippedAcc = equippedAcc.withEquipped(gift.accessory)
                }
            }
            is FrogBirthdayGift.Collectible -> {
                insertUnlockedCollectible(profileId, gift.item, now)
                unlockedCollectibles.add(gift.item)
                if (equipIfPossible) {
                    when (val item = gift.item) {
                        is FrogSkin -> equippedSkinId = item.id
                        is PondBiome -> equippedBiomeId = item.id
                        is PondCritter -> {
                            if (item.id !in equippedCritters) {
                                if (equippedCritters.size >= PondCollectibleCatalog.MAX_EQUIPPED_CRITTERS) {
                                    equippedCritters.removeAt(0)
                                }
                                equippedCritters.add(item.id)
                            }
                        }
                    }
                }
            }
            is FrogBirthdayGift.PetFood -> {
                if (insertUnlockedPetFoodIfNew(profileId, gift.food, sourceLabel, now)) {
                    unlockedFoods.add(gift.food)
                }
            }
            is FrogBirthdayGift.Stamp -> {
                grantedStamp = true
                upsertCollectedStamp(profileId, gift.stamp.id, now)
                addedStars += gift.duplicateBonusStars
            }
            is FrogBirthdayGift.BonusBundle -> {
                addedStars += gift.stars.coerceAtLeast(0)
                addedKeys += gift.keys.coerceAtLeast(0)
            }
        }

        val baseUpdated = profile.copy(
            stars = profile.stars + addedStars,
            keys = profile.keys + addedKeys,
            ownedAccessoryIds = AccessoryCatalog.serializeOwnedIds(ownedAcc),
            equippedAccessories = equippedAcc.serialize(),
            equippedSkinId = equippedSkinId,
            equippedBiomeId = equippedBiomeId,
            equippedCritterIds = PondCollectibleCatalog.serializeEquippedCritterIds(equippedCritters),
            highestBirthdayAgeCelebrated = maxOf(profile.highestBirthdayAgeCelebrated, birthdayAgeYears)
        )
        val (finalProfile, completedSets) = if (grantedStamp) {
            evaluateAndApplyStampSetBonuses(baseUpdated, now)
        } else {
            baseUpdated to emptyList()
        }
        profileDao.updateProfile(finalProfile)
        RewardApplyResult(
            profile = finalProfile,
            newlyCompletedSets = completedSets,
            newlyUnlockedCollectibles = unlockedCollectibles,
            newlyUnlockedFoods = unlockedFoods
        )
    }

    suspend fun unlockCollectiblesIfMilestoneReached(
        profileId: Long,
        levelsCompleted: Int
    ): List<PondCollectibleItem> = db.withTransaction {
        val ownedIds = pondCollectibleDao.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()
        val newlyUnlocked = PondCollectibleCatalog.evaluateMilestoneUnlocks(
            levelsCompleted = levelsCompleted,
            alreadyUnlockedIds = ownedIds
        )
        if (newlyUnlocked.isNotEmpty()) {
            val now = System.currentTimeMillis()
            pondCollectibleDao.insertCollectibles(
                newlyUnlocked.map { item ->
                    UnlockedPondCollectibleEntity(
                        profileId = profileId,
                        collectibleId = item.id,
                        collectibleType = item.type.name,
                        unlockedAt = now
                    )
                }
            )
        }
        newlyUnlocked
    }

    suspend fun toggleEquipCritter(
        profileId: Long,
        critterId: String
    ): ChildProfileEntity? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val ownedIds = pondCollectibleDao.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()
        if (critterId !in ownedIds) return@withTransaction null
        if (PondCollectibleCatalog.critterById(critterId) == null) return@withTransaction null

        val current = PondCollectibleCatalog.parseEquippedCritterIds(profile.equippedCritterIds).toMutableList()
        if (critterId in current) {
            current.remove(critterId)
        } else {
            if (current.size >= PondCollectibleCatalog.MAX_EQUIPPED_CRITTERS) {
                current.removeAt(0)
            }
            current.add(critterId)
        }
        val updated = profile.copy(
            equippedCritterIds = PondCollectibleCatalog.serializeEquippedCritterIds(current)
        )
        profileDao.updateProfile(updated)
        updated
    }

    suspend fun setEquippedBiome(
        profileId: Long,
        biomeId: String,
        activeSeason: com.example.domain.gamification.SeasonalEvent =
            com.example.domain.gamification.SeasonalCalendar.currentSeason()
    ): ChildProfileEntity? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val canonicalId = if (biomeId == PondCollectibleCatalog.EXPLICIT_DEFAULT_BIOME_ID) {
            PondCollectibleCatalog.DEFAULT_BIOME_ID
        } else {
            biomeId
        }
        val biome = PondCollectibleCatalog.biomes.firstOrNull { it.id == canonicalId } ?: return@withTransaction null
        val ownedIds = pondCollectibleDao.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()
        if (!PondCollectibleCatalog.isBiomeAvailable(biome, ownedIds, activeSeason)) {
            return@withTransaction null
        }
        val storedBiomeId = if (biome.id == PondCollectibleCatalog.DEFAULT_BIOME_ID) {
            PondCollectibleCatalog.EXPLICIT_DEFAULT_BIOME_ID
        } else {
            biome.id
        }
        val updated = profile.copy(equippedBiomeId = storedBiomeId)
        profileDao.updateProfile(updated)
        updated
    }

    suspend fun setEquippedSkin(
        profileId: Long,
        skinId: String?
    ): ChildProfileEntity? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val sanitizedSkinId = if (skinId.isNullOrBlank()) {
            ""
        } else {
            val ownedIds = pondCollectibleDao.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()
            if (skinId !in ownedIds || PondCollectibleCatalog.skinById(skinId) == null) {
                return@withTransaction null
            }
            skinId
        }
        val updated = profile.copy(equippedSkinId = sanitizedSkinId)
        profileDao.updateProfile(updated)
        updated
    }

    suspend fun equipCritter(
        profileId: Long,
        critterId: String
    ): ChildProfileEntity? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val ownedIds = pondCollectibleDao.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()
        if (critterId !in ownedIds || PondCollectibleCatalog.critterById(critterId) == null) {
            return@withTransaction null
        }
        val current = PondCollectibleCatalog.parseEquippedCritterIds(profile.equippedCritterIds).toMutableList()
        if (critterId !in current) {
            if (current.size >= PondCollectibleCatalog.MAX_EQUIPPED_CRITTERS) {
                current.removeAt(0)
            }
            current.add(critterId)
        }
        val updated = profile.copy(
            equippedCritterIds = PondCollectibleCatalog.serializeEquippedCritterIds(current)
        )
        profileDao.updateProfile(updated)
        updated
    }

    suspend fun renamePet(
        profileId: Long,
        critterId: String,
        newName: String
    ): PetCareSnapshot? = db.withTransaction {
        if (PondCollectibleCatalog.critterById(critterId) == null) return@withTransaction null
        val ownedIds = pondCollectibleDao.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()
        if (critterId !in ownedIds) return@withTransaction null

        val now = System.currentTimeMillis()
        val sanitized = PetCareEngine.sanitizePetName(newName)
        val existing = petCareDao.getPetCare(profileId, critterId)?.toSnapshot()
            ?: PetCareEngine.defaultSnapshot(critterId, now)
        val drifted = PetCareEngine.withTimeDrift(existing, now)
        val updated = drifted.copy(customName = sanitized, lastUpdatedAt = now)
        petCareDao.upsertPetCare(updated.toEntity(profileId))
        updated
    }

    suspend fun setSelectedPetFood(
        profileId: Long,
        critterId: String,
        foodId: String
    ): PetCareSnapshot? = db.withTransaction {
        if (PondCollectibleCatalog.critterById(critterId) == null) return@withTransaction null
        val ownedIds = pondCollectibleDao.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()
        if (critterId !in ownedIds) return@withTransaction null

        val unlockedFoodIds = petFoodDao.getUnlockedFoods(profileId).map { it.foodId }.toSet()
        val resolvedFood = PetFoodCatalog.resolveSelectedFood(
            critterId = critterId,
            selectedFoodId = foodId,
            unlockedFoodIds = unlockedFoodIds
        )
        val now = System.currentTimeMillis()
        val existing = petCareDao.getPetCare(profileId, critterId)?.toSnapshot()
            ?: PetCareEngine.defaultSnapshot(critterId, now)
        val updated = existing.copy(selectedFoodId = resolvedFood.id)
        petCareDao.upsertPetCare(updated.toEntity(profileId))
        updated
    }

    data class PetCareActionResult(
        val snapshot: PetCareSnapshot,
        val bondLevelUp: PetCareEngine.BondLevelUpEvent? = null,
        val updatedStars: Int? = null
    )

    suspend fun performPetCareAction(
        profileId: Long,
        critterId: String,
        action: PetCareAction,
        foodId: String? = null
    ): PetCareSnapshot? = performPetCareActionWithReward(profileId, critterId, action, foodId)?.snapshot

    suspend fun performPetCareActionWithReward(
        profileId: Long,
        critterId: String,
        action: PetCareAction,
        foodId: String? = null
    ): PetCareActionResult? = db.withTransaction {
        if (PondCollectibleCatalog.critterById(critterId) == null) return@withTransaction null
        val ownedIds = pondCollectibleDao.getUnlockedCollectibles(profileId).map { it.collectibleId }.toSet()
        if (critterId !in ownedIds) return@withTransaction null

        val now = System.currentTimeMillis()
        val existing = petCareDao.getPetCare(profileId, critterId)?.toSnapshot()
            ?: PetCareEngine.defaultSnapshot(critterId, now)
        val selectedFood = if (action == PetCareAction.FEED) {
            val unlockedFoodIds = petFoodDao.getUnlockedFoods(profileId).map { it.foodId }.toSet()
            PetFoodCatalog.resolveSelectedFood(
                critterId = critterId,
                selectedFoodId = foodId?.takeIf { it.isNotBlank() } ?: existing.selectedFoodId,
                unlockedFoodIds = unlockedFoodIds
            )
        } else {
            null
        }
        val baseUpdated = PetCareEngine.applyAction(existing, action, now, food = selectedFood)
        val updated = if (selectedFood != null) {
            baseUpdated.copy(selectedFoodId = selectedFood.id)
        } else {
            baseUpdated
        }
        petCareDao.upsertPetCare(updated.toEntity(profileId))

        val levelUp = PetCareEngine.detectBondLevelUp(existing, updated)
        var newStars: Int? = null
        if (levelUp != null && levelUp.bonusStars > 0) {
            val profile = profileDao.getProfileById(profileId)
            if (profile != null) {
                newStars = profile.stars + levelUp.bonusStars
                profileDao.updateProfile(profile.copy(stars = newStars))
            }
        }
        PetCareActionResult(snapshot = updated, bondLevelUp = levelUp, updatedStars = newStars)
    }

    /**
     * Atomically ticks off today's Daily Pond Bonus, advances the player's consecutive-day streak,
     * and awards stars, keys, and milestone gifts (including UK seasonal accessories/biomes,
     * frog stamps, and pet treats!). Returns null if already claimed today.
     */
    suspend fun claimDailyBonus(
        profileId: Long,
        todayKey: String = com.example.domain.gamification.SeasonalCalendar.dateKeyFor(),
        yesterdayKey: String = com.example.domain.gamification.SeasonalCalendar.yesterdayDateKey(),
        activeSeason: com.example.domain.gamification.SeasonalEvent =
            com.example.domain.gamification.SeasonalCalendar.currentSeason()
    ): com.example.domain.gamification.DailyBonusClaimOutcome? = db.withTransaction {
        val profile = profileDao.getProfileById(profileId) ?: return@withTransaction null
        val status = com.example.domain.gamification.DailyBonusEngine.evaluateStatus(
            dailyBonusStreak = profile.dailyBonusStreak,
            lastDailyBonusDate = profile.lastDailyBonusDate,
            totalDailyBonusesClaimed = profile.totalDailyBonusesClaimed,
            todayKey = todayKey,
            yesterdayKey = yesterdayKey
        )
        if (!status.canClaimToday) return@withTransaction null

        val def = com.example.domain.gamification.DailyBonusEngine.definitionForDay(status.todayCycleDay)
        var starsToAdd = def.stars
        val keysToAdd = def.keys
        val ownedAcc = AccessoryCatalog.parseOwnedIds(profile.ownedAccessoryIds).toMutableSet()
        var unlockedAcc: com.example.domain.frog.FrogAccessory? = null
        var unlockedBiome: PondBiome? = null
        var unlockedCollectible: PondCollectibleItem? = null
        var unlockedStamp: FrogStamp? = null
        var stampDup = false
        var stampDupBonus = 0
        var unlockedFood: PetFoodItem? = null
        val now = System.currentTimeMillis()

        val ownedCollectibleIds = pondCollectibleDao.getUnlockedCollectibles(profileId).map { it.collectibleId }.toMutableSet()

        when (def.extraType) {
            com.example.domain.gamification.DailyBonusExtraType.NONE -> Unit

            com.example.domain.gamification.DailyBonusExtraType.SEASONAL_OR_STAMP -> {
                val unownedSeasonal = AccessoryCatalog.seasonalAccessoriesFor(activeSeason)
                    .filter { it.id !in ownedAcc }
                if (unownedSeasonal.isNotEmpty()) {
                    val picked = unownedSeasonal.first()
                    ownedAcc.add(picked.id)
                    unlockedAcc = picked
                } else {
                    val ownedStamps = stampDao.getStampsForProfile(profileId).map { it.stampId }.toSet()
                    val stampRoll = FrogStampCatalog.rollStamp(
                        ownedStampIds = ownedStamps,
                        boostedRarity = false
                    )
                    val existing = stampDao.getStamp(profileId, stampRoll.id)
                    if (existing == null) {
                        stampDao.upsertStamp(CollectedStampEntity(profileId, stampRoll.id, 1, now, now))
                    } else {
                        stampDao.upsertStamp(existing.copy(count = existing.count + 1, lastCollectedAt = now))
                        stampDup = true
                        stampDupBonus = 10
                        starsToAdd += stampDupBonus
                    }
                    unlockedStamp = stampRoll
                }
            }

            com.example.domain.gamification.DailyBonusExtraType.PET_FOOD_TREAT -> {
                val ownedFoods = petFoodDao.getUnlockedFoods(profileId).map { it.foodId }.toSet()
                val unownedFoods = PetFoodCatalog.unlockableFoods.filter { it.id !in ownedFoods }
                if (unownedFoods.isNotEmpty()) {
                    val picked = unownedFoods.random()
                    petFoodDao.insertUnlockedFood(
                        UnlockedPetFoodEntity(
                            profileId = profileId,
                            foodId = picked.id,
                            sourceLabel = "Day 5 Daily Bonus",
                            unlockedAt = now
                        )
                    )
                    unlockedFood = picked
                } else {
                    starsToAdd += 25
                }
            }

            com.example.domain.gamification.DailyBonusExtraType.MYSTERY_STAMP -> {
                val ownedStamps = stampDao.getStampsForProfile(profileId).map { it.stampId }.toSet()
                val stampRoll = FrogStampCatalog.rollStamp(
                    ownedStampIds = ownedStamps,
                    boostedRarity = true
                )
                val existing = stampDao.getStamp(profileId, stampRoll.id)
                if (existing == null) {
                    stampDao.upsertStamp(CollectedStampEntity(profileId, stampRoll.id, 1, now, now))
                } else {
                    stampDao.upsertStamp(existing.copy(count = existing.count + 1, lastCollectedAt = now))
                    stampDup = true
                    stampDupBonus = 15
                    starsToAdd += stampDupBonus
                }
                unlockedStamp = stampRoll
            }

            com.example.domain.gamification.DailyBonusExtraType.GRAND_STREAK_GIFT -> {
                // Prioritize permanently unlocking the active UK seasonal biome, then an unowned seasonal accessory,
                // then any unowned pond collectible, else a generous bonus star burst!
                val seasonalBiome = PondCollectibleCatalog.seasonalBiomeFor(activeSeason)
                if (seasonalBiome != null && seasonalBiome.id !in ownedCollectibleIds) {
                    pondCollectibleDao.insertCollectible(
                        UnlockedPondCollectibleEntity(
                            profileId = profileId,
                            collectibleId = seasonalBiome.id,
                            collectibleType = seasonalBiome.type.id,
                            unlockedAt = now
                        )
                    )
                    ownedCollectibleIds.add(seasonalBiome.id)
                    unlockedBiome = seasonalBiome
                } else {
                    val unownedSeasonalAcc = AccessoryCatalog.seasonalAccessoriesFor(activeSeason)
                        .filter { it.id !in ownedAcc }
                    if (unownedSeasonalAcc.isNotEmpty()) {
                        val picked = unownedSeasonalAcc.first()
                        ownedAcc.add(picked.id)
                        unlockedAcc = picked
                    } else {
                        val rolledCollectible = PondCollectibleCatalog.rollUnownedCollectible(
                            ownedIds = ownedCollectibleIds,
                            maxRarity = CollectibleRarity.RARE,
                            levelsCompleted = profile.levelsCompleted,
                            activeSeason = activeSeason
                        )
                        if (rolledCollectible != null) {
                            pondCollectibleDao.insertCollectible(
                                UnlockedPondCollectibleEntity(
                                    profileId = profileId,
                                    collectibleId = rolledCollectible.id,
                                    collectibleType = rolledCollectible.type.id,
                                    unlockedAt = now
                                )
                            )
                            unlockedCollectible = rolledCollectible
                        } else {
                            starsToAdd += 40
                        }
                    }
                }
            }
        }

        // Check stamp set completion bonuses if a stamp was granted
        val newlyCompletedSets = mutableListOf<StampSetBonusDefinition>()
        if (unlockedStamp != null) {
            val allOwnedStamps = stampDao.getStampsForProfile(profileId).map { it.stampId }.toSet()
            val claimedSets = pondCollectibleDao.getClaimedSetBonuses(profileId).map { it.rarityId }.toSet()
            val completed = StampSetBonusEngine.evaluateNewlyCompletedSets(allOwnedStamps, claimedSets)
            completed.forEach { setDef ->
                pondCollectibleDao.insertClaimedSetBonus(
                    ClaimedStampSetBonusEntity(profileId, setDef.rarity.name, now)
                )
                starsToAdd += setDef.bonusStars
                ownedAcc.add(setDef.exclusiveAccessoryId)
                newlyCompletedSets.add(setDef)
            }
        }

        val updatedProfile = profile.copy(
            stars = profile.stars + starsToAdd,
            keys = profile.keys + keysToAdd,
            ownedAccessoryIds = AccessoryCatalog.serializeOwnedIds(ownedAcc),
            dailyBonusStreak = status.nextStreakOnClaim,
            lastDailyBonusDate = todayKey,
            totalDailyBonusesClaimed = profile.totalDailyBonusesClaimed + 1
        )
        profileDao.updateProfile(updatedProfile)

        val headline = when {
            status.todayCycleDay == 7 -> "7-Day Mega Streak Collected!"
            status.nextStreakOnClaim >= 2 -> "${status.nextStreakOnClaim}-Day Streak Bonus!"
            else -> "Daily Pond Bonus Collected!"
        }

        com.example.domain.gamification.DailyBonusClaimOutcome(
            dayNumber = status.todayCycleDay,
            newStreak = status.nextStreakOnClaim,
            starsAwarded = starsToAdd,
            keysAwarded = keysToAdd,
            unlockedAccessory = unlockedAcc,
            unlockedBiome = unlockedBiome,
            unlockedCollectible = unlockedCollectible,
            unlockedStamp = unlockedStamp,
            stampWasDuplicate = stampDup,
            stampDuplicateBonusStars = stampDupBonus,
            unlockedFood = unlockedFood,
            newlyCompletedSets = newlyCompletedSets,
            headline = headline
        )
    }
}


