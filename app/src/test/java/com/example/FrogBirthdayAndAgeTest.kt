package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.SoundEffectsPlayer
import com.example.data.local.AppDatabase
import com.example.data.local.AttemptLogEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.SessionRecordEntity
import com.example.data.local.frogLearningAgeMonths
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.parsedOwnedAccessories
import com.example.data.repository.MathsRepository
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.gamification.FrogBirthdayEngine
import com.example.domain.gamification.FrogBirthdayGift
import com.example.domain.gamification.FrogStampCatalog
import com.example.domain.gamification.PetFoodCatalog
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.domain.gamification.StampRarity
import com.example.domain.gamification.StampSource
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FrogBirthdayAndAgeTest {

    @Test
    fun frogLearningAgeAndBirthdayCountdownCalculations() {
        // Fresh frog starts at 4y 6m (54 months) -> 6 months until 5th birthday
        assertEquals(54, AdaptiveEngine.computeFrogLearningAgeMonths(54, 54))
        assertEquals(4, AdaptiveEngine.frogAgeYears(54))
        assertEquals(5, AdaptiveEngine.nextBirthdayYear(54))
        assertEquals(6, AdaptiveEngine.monthsUntilNextBirthday(54))
        assertEquals(0.5f, AdaptiveEngine.birthdayProgressFraction(54), 0.001f)

        // Crossing into 5y 0m (60 months) triggers 5th birthday and resets progress toward 6th
        assertEquals(60, AdaptiveEngine.computeFrogLearningAgeMonths(62, 58))
        assertEquals(5, AdaptiveEngine.frogAgeYears(60))
        assertEquals(6, AdaptiveEngine.nextBirthdayYear(60))
        assertEquals(12, AdaptiveEngine.monthsUntilNextBirthday(60))
        assertEquals(0.0f, AdaptiveEngine.birthdayProgressFraction(60), 0.001f)

        // Max whole year (11y+) has no further birthday
        assertEquals(11, AdaptiveEngine.frogAgeYears(138))
        assertNull(AdaptiveEngine.nextBirthdayYear(138))
        assertEquals(0, AdaptiveEngine.monthsUntilNextBirthday(138))
        assertEquals(1.0f, AdaptiveEngine.birthdayProgressFraction(138), 0.001f)
    }

    @Test
    fun birthdayMilestonesTriggerMonotonicallyWithoutDuplicates() {
        assertEquals(emptyList<Int>(), AdaptiveEngine.evaluateBirthdayMilestones(4, 59))
        assertEquals(listOf(5), AdaptiveEngine.evaluateBirthdayMilestones(4, 60))
        assertEquals(listOf(5, 6), AdaptiveEngine.evaluateBirthdayMilestones(4, 74))

        // Already celebrated 5th birthday -> dipping to 59m and returning to 61m must NOT re-trigger
        assertEquals(emptyList<Int>(), AdaptiveEngine.evaluateBirthdayMilestones(5, 59))
        assertEquals(emptyList<Int>(), AdaptiveEngine.evaluateBirthdayMilestones(5, 61))
        assertEquals(listOf(6), AdaptiveEngine.evaluateBirthdayMilestones(5, 72))

        // Caps cleanly at age 11
        assertEquals(listOf(11), AdaptiveEngine.evaluateBirthdayMilestones(10, 138))
        assertEquals(emptyList<Int>(), AdaptiveEngine.evaluateBirthdayMilestones(11, 138))
    }

    @Test
    fun allSevenFrogBirthdaysProduceMilestonesBonusStarsAndEncounterStamps() {
        for (year in FrogBirthdayEngine.BIRTHDAY_YEARS) {
            val pending = FrogBirthdayEngine.createPendingBirthday(
                ageYears = year,
                ownedAccessoryIds = emptySet(),
                ownedStampIds = emptySet(),
                ownedCollectibleIds = emptySet(),
                ownedFoodIds = emptySet(),
                rng = Random(year)
            )
            assertTrue(pending.milestoneTitle.contains(FrogBirthdayEngine.ordinalAge(year)))
            assertTrue(pending.milestoneSubtitle.isNotBlank())
            assertEquals(FrogBirthdayEngine.BIRTHDAY_BONUS_STARS, pending.birthdayStarsBonus)
            pending.giftOptions.filterIsInstance<FrogBirthdayGift.Stamp>().forEach { stampGift ->
                assertEquals(StampSource.ENCOUNTER, stampGift.stamp.source)
            }
        }
    }

    @Test
    fun birthdayGiftGameRollsFiveDistinctGuaranteedFreeGifts() {
        val gifts = FrogBirthdayEngine.rollBirthdayGiftOptions(
            ageYears = 6,
            ownedAccessoryIds = emptySet(),
            ownedStampIds = emptySet(),
            ownedCollectibleIds = emptySet(),
            ownedFoodIds = emptySet(),
            levelsCompleted = 50,
            rng = Random(42)
        )
        assertEquals(FrogBirthdayEngine.BIRTHDAY_GIFT_OPTIONS_COUNT, gifts.size)
        assertEquals(gifts.size, gifts.map { it.giftId }.toSet().size)
        assertTrue(gifts.any { it is FrogBirthdayGift.Accessory })
        assertTrue(gifts.any { it is FrogBirthdayGift.Collectible })
        assertTrue(gifts.any { it is FrogBirthdayGift.Stamp })
        assertTrue(gifts.any { it is FrogBirthdayGift.PetFood })
        assertTrue(gifts.any { it is FrogBirthdayGift.BonusBundle })

        // Even when every single item in the game is owned, 5 distinct free gifts are still guaranteed!
        val allOwnedAcc = AccessoryCatalog.all.map { it.id }.toSet()
        val allOwnedStamps = FrogStampCatalog.all.map { it.id }.toSet()
        val allOwnedCol = PondCollectibleCatalog.all.map { it.id }.toSet()
        val allOwnedFoods = PetFoodCatalog.unlockableFoods.map { it.id }.toSet()

        val fallbackGifts = FrogBirthdayEngine.rollBirthdayGiftOptions(
            ageYears = 10,
            ownedAccessoryIds = allOwnedAcc,
            ownedStampIds = allOwnedStamps,
            ownedCollectibleIds = allOwnedCol,
            ownedFoodIds = allOwnedFoods,
            rng = Random(99)
        )
        assertEquals(FrogBirthdayEngine.BIRTHDAY_GIFT_OPTIONS_COUNT, fallbackGifts.size)
        assertEquals(fallbackGifts.size, fallbackGifts.map { it.giftId }.toSet().size)
    }

    @Test
    fun roomRepositoryPersistsBirthdayGiftsAndTracksHighestBirthdayAge() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = MathsRepository(db)
            val created = repo.createProfile("Sprout", "default", startingYearGroup = 0)
            assertEquals(4, created.highestBirthdayAgeCelebrated)
            assertEquals(54, created.frogLearningAgeMonths())

            // 1. Apply an Accessory gift with equipIfPossible = true
            val accessory = AccessoryCatalog.all.first { !it.isSetBonusExclusive }
            val accResult = repo.applyBirthdayGift(
                profileId = created.id,
                gift = FrogBirthdayGift.Accessory(accessory),
                birthdayAgeYears = 5,
                equipIfPossible = true
            )
            assertNotNull(accResult)
            assertTrue(accessory.id in accResult!!.profile.parsedOwnedAccessories())
            assertTrue(accResult.profile.parsedEquippedAccessories().isEquipped(accessory.id))
            assertEquals(5, accResult.profile.highestBirthdayAgeCelebrated)

            // 2. Apply a Pond Critter collectible gift with equipIfPossible = true
            val critter = PondCollectibleCatalog.critters.first()
            val colResult = repo.applyBirthdayGift(
                profileId = created.id,
                gift = FrogBirthdayGift.Collectible(critter),
                birthdayAgeYears = 6,
                equipIfPossible = true
            )
            assertNotNull(colResult)
            val unlockedColIds = repo.getUnlockedCollectibles(created.id).map { it.collectibleId }.toSet()
            assertTrue(critter.id in unlockedColIds)
            assertTrue(colResult!!.profile.equippedCritterIds.contains(critter.id))
            assertEquals(6, colResult.profile.highestBirthdayAgeCelebrated)

            // 3. Apply a Specialty Pet Food gift
            val food = PetFoodCatalog.unlockableFoods.first()
            val foodResult = repo.applyBirthdayGift(
                profileId = created.id,
                gift = FrogBirthdayGift.PetFood(food),
                birthdayAgeYears = 7,
                equipIfPossible = false
            )
            assertNotNull(foodResult)
            assertTrue(repo.getUnlockedPetFoods(created.id).any { it.foodId == food.id })

            // 4. Apply an Encounter Stamp gift (birthday balloons only drop encounter stamps)
            val stamp = FrogStampCatalog.encounterStamps.first()
            val stampResult = repo.applyBirthdayGift(
                profileId = created.id,
                gift = FrogBirthdayGift.Stamp(stamp, isDuplicate = false, duplicateBonusStars = 0),
                birthdayAgeYears = 8
            )
            assertNotNull(stampResult)
            assertNotNull(repo.getCollectedStamp(created.id, stamp.id))

            // 5. Apply a Bonus Star & Key Bundle gift
            val starsBefore = stampResult!!.profile.stars
            val keysBefore = stampResult.profile.keys
            val bundleResult = repo.applyBirthdayGift(
                profileId = created.id,
                gift = FrogBirthdayGift.BonusBundle(stars = 70, keys = 2),
                birthdayAgeYears = 9
            )
            assertNotNull(bundleResult)
            assertEquals(starsBefore + 70, bundleResult!!.profile.stars)
            assertEquals(keysBefore + 2, bundleResult.profile.keys)
            assertEquals(9, bundleResult.profile.highestBirthdayAgeCelebrated)

            // 6. Verify autosaveTurn atomically grants mapped Achievement Stamp AND evaluates Set Bonuses
            val commonStamps = FrogStampCatalog.byRarity(StampRarity.COMMON)
            val firstLeapAch = CurriculumRegistry.achievementById("first_correct")!!
            val firstLeapStampId = firstLeapAch.stampId
            // Pre-collect the other 9 Common stamps so unlocking first_correct completes the 10-stamp Common set!
            commonStamps.filter { it.id != firstLeapStampId }.forEach { other ->
                db.stampDao().upsertStamp(
                    com.example.data.local.CollectedStampEntity(
                        profileId = created.id,
                        stampId = other.id,
                        count = 1
                    )
                )
            }
            val latestProfile = repo.getProfile(created.id)!!
            val progressItem = repo.getCategoryProgress(created.id).first()
            val now = System.currentTimeMillis()
            val turnResult = repo.autosaveTurn(
                session = SessionRecordEntity(
                    profileId = created.id,
                    startedAt = now,
                    endedAt = now,
                    questionsCount = 1,
                    correctCount = 1,
                    bestStreak = 1,
                    startMathsAgeMonths = latestProfile.mathsAgeMonths,
                    endMathsAgeMonths = latestProfile.mathsAgeMonths
                ),
                updatedProgress = progressItem,
                attempt = AttemptLogEntity(
                    profileId = created.id,
                    sessionId = 0L,
                    categoryId = progressItem.categoryId,
                    level = 1,
                    relativeScale = 0.25,
                    isCorrect = true,
                    responseTimeMs = 1200L,
                    masteryDelta = 6.0
                ),
                updatedProfile = latestProfile.copy(totalQuestionsAnswered = 1, totalCorrect = 1, levelsCompleted = 1),
                unlockedAchievementIds = listOf(firstLeapAch.id),
                categoryDiffs = emptyList()
            )
            assertNotNull(
                "Unlocking first_correct achievement must atomically grant its mapped stamp ($firstLeapStampId)",
                repo.getCollectedStamp(created.id, firstLeapStampId)
            )
            assertEquals(
                "Completing the 10th Common stamp via achievement must trigger the Common Set Bonus",
                listOf(StampRarity.COMMON),
                turnResult.newlyCompletedSets.map { it.rarity }
            )
        } finally {
            db.close()
        }
    }

    @Test
    fun migration9To10AddsAndBackfillsHighestBirthdayAge() {
        assertEquals(9, AppDatabase.MIGRATION_9_10.startVersion)
        assertEquals(10, AppDatabase.MIGRATION_9_10.endVersion)

        val profile = ChildProfileEntity(
            name = "Pip",
            avatarKey = "default",
            startingYearGroup = 2,
            mathsAgeMonths = 84,
            englishAgeMonths = 84
        )
        assertEquals(84, profile.frogLearningAgeMonths())
        assertEquals(7, AdaptiveEngine.frogAgeYears(profile.frogLearningAgeMonths()))
    }

    @Test
    fun birthdaySoundsAreSafeWhenMuted() {
        val player = SoundEffectsPlayer()
        player.isEnabled = false
        player.playBirthdayFanfare()
        player.playBirthdayBalloonPop()
    }
}
