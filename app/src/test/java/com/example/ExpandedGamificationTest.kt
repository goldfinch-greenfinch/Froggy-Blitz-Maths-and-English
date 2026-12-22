package com.example

import com.example.audio.FrogCroakSynthesizer
import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.AccessoryRarity
import com.example.domain.frog.FrogAppearance
import com.example.domain.gamification.ChestLootItem
import com.example.domain.gamification.ChestTier
import com.example.domain.gamification.CollectibleRarity
import com.example.domain.gamification.FrogHopBonusPrize
import com.example.domain.gamification.FrogHopStepOutcome
import com.example.domain.gamification.FrogStampCatalog
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.domain.gamification.StampRarity
import com.example.domain.gamification.StampSetBonusEngine
import com.example.domain.gamification.TadpoleWheelPrize
import com.example.domain.gamification.TadpoleWheelSlice
import com.example.domain.gamification.WorldEncounter
import com.example.domain.gamification.WorldEncounterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class ExpandedGamificationTest {

    @Test
    fun worldEncounterPoolIncludesAllTwelvePondEncountersWithShopMostCommon() {
        val rng = Random(2026)
        val trials = 25_000
        var shops = 0
        var slots = 0
        var chests = 0
        var lilyPads = 0
        var frogHop = 0
        var flyFrenzy = 0
        var frogspawnDefence = 0
        var tadpoleDash = 0
        var croakChorus = 0
        var lilyPadLeap = 0
        var pebbleSkim = 0
        var fireflyConnect = 0

        repeat(trials) {
            when (WorldEncounterEngine.rollWorldEncounter(currentKeys = 1, ownedStampIds = emptySet(), rng = rng)) {
                is WorldEncounter.PondShop -> shops++
                is WorldEncounter.SlotMachine -> slots++
                is WorldEncounter.TreasureChest -> chests++
                is WorldEncounter.LuckyLilyPads -> lilyPads++
                is WorldEncounter.RiskOrKeepHop -> frogHop++
                is WorldEncounter.FlyFrenzy -> flyFrenzy++
                is WorldEncounter.FrogspawnDefence -> frogspawnDefence++
                is WorldEncounter.TadpoleDash -> tadpoleDash++
                is WorldEncounter.CroakChorus -> croakChorus++
                is WorldEncounter.LilyPadLeap -> lilyPadLeap++
                is WorldEncounter.PebbleSkim -> pebbleSkim++
                is WorldEncounter.FireflyConnect -> fireflyConnect++
                is WorldEncounter.SeasonalSurprise ->
                    throw AssertionError("SeasonalSurprise must not spawn when activeSeason is NONE")
                is WorldEncounter.TadpoleWheel ->
                    throw AssertionError("TadpoleWheel must only trigger on 15+ hot streak milestones")
            }
        }

        assertTrue("PondShop ~12%, got ${shops.toDouble() / trials}", shops.toDouble() / trials in 0.10..0.145)
        assertTrue("Slot ~8%, got ${slots.toDouble() / trials}", slots.toDouble() / trials in 0.06..0.10)
        assertTrue("LilyPads ~8%, got ${lilyPads.toDouble() / trials}", lilyPads.toDouble() / trials in 0.06..0.10)
        assertTrue("FrogHop ~8%, got ${frogHop.toDouble() / trials}", frogHop.toDouble() / trials in 0.06..0.10)
        assertTrue("Chest ~8%, got ${chests.toDouble() / trials}", chests.toDouble() / trials in 0.06..0.10)
        assertTrue("FlyFrenzy ~8%, got ${flyFrenzy.toDouble() / trials}", flyFrenzy.toDouble() / trials in 0.06..0.10)
        assertTrue("FrogspawnDefence ~8%, got ${frogspawnDefence.toDouble() / trials}", frogspawnDefence.toDouble() / trials in 0.06..0.10)
        assertTrue("TadpoleDash ~8%, got ${tadpoleDash.toDouble() / trials}", tadpoleDash.toDouble() / trials in 0.06..0.10)
        assertTrue("CroakChorus ~8%, got ${croakChorus.toDouble() / trials}", croakChorus.toDouble() / trials in 0.06..0.10)
        assertTrue("LilyPadLeap ~8%, got ${lilyPadLeap.toDouble() / trials}", lilyPadLeap.toDouble() / trials in 0.06..0.10)
        assertTrue("PebbleSkim ~8%, got ${pebbleSkim.toDouble() / trials}", pebbleSkim.toDouble() / trials in 0.06..0.10)
        assertTrue("FireflyConnect ~8%, got ${fireflyConnect.toDouble() / trials}", fireflyConnect.toDouble() / trials in 0.06..0.10)
        val others = listOf(slots, chests, lilyPads, frogHop, flyFrenzy, frogspawnDefence, tadpoleDash, croakChorus, lilyPadLeap, pebbleSkim, fireflyConnect)
        assertTrue("PondShop ($shops) must be strictly the commonest encounter vs $others", others.all { shops > it })
    }

    @Test
    fun tadpoleWheelTriggersStrictlyOnFifteenStreakMilestones() {
        for (streak in 0..65) {
            val expected = streak >= 15 && streak % 15 == 0
            assertEquals(
                "Unexpected wheel trigger for streak=$streak",
                expected,
                WorldEncounterEngine.shouldTriggerTadpoleWheel(streak)
            )
        }
    }

    @Test
    fun riskOrKeepFrogHopHasEscalatingPureChanceOddsAndDoublingPot() {
        val rng = Random(9001)
        val trials = 15_000

        // Step 1: 72% safe -> 8 stars
        var step1Safe = 0
        repeat(trials) {
            when (val res = WorldEncounterEngine.rollFrogHopStep(0, 0, emptySet(), emptySet(), rng)) {
                is FrogHopStepOutcome.Safe -> {
                    step1Safe++
                    assertEquals(1, res.stepReached)
                    assertEquals(8, res.newPotStars)
                    assertNull(res.bonusPrize)
                }
                is FrogHopStepOutcome.Splashed -> assertEquals(0, res.lostPotStars)
            }
        }
        assertTrue("Step 1 safe ~72%, got ${step1Safe.toDouble() / trials}", step1Safe.toDouble() / trials in 0.69..0.75)

        // Step 2: 58% safe -> 16 stars
        var step2Safe = 0
        repeat(trials) {
            when (val res = WorldEncounterEngine.rollFrogHopStep(1, 8, emptySet(), emptySet(), rng)) {
                is FrogHopStepOutcome.Safe -> {
                    step2Safe++
                    assertEquals(2, res.stepReached)
                    assertEquals(16, res.newPotStars)
                    assertNull(res.bonusPrize)
                }
                is FrogHopStepOutcome.Splashed -> assertEquals(8, res.lostPotStars)
            }
        }
        assertTrue("Step 2 safe ~58%, got ${step2Safe.toDouble() / trials}", step2Safe.toDouble() / trials in 0.55..0.61)

        // Step 3: 42% safe -> 32 stars + Pad 3 Mystery Bonus
        var step3Safe = 0
        var bonusGold = 0
        var bonusKeys = 0
        var bonusStamps = 0
        var bonusCollectibles = 0
        repeat(trials) {
            when (val res = WorldEncounterEngine.rollFrogHopStep(2, 16, emptySet(), emptySet(), rng)) {
                is FrogHopStepOutcome.Safe -> {
                    step3Safe++
                    assertEquals(3, res.stepReached)
                    assertEquals(32, res.newPotStars)
                    assertNotNull("Step 3 must award a bonus prize", res.bonusPrize)
                    when (val prize = res.bonusPrize) {
                        is FrogHopBonusPrize.ExtraGold -> {
                            assertEquals(18, prize.amount)
                            bonusGold++
                        }
                        is FrogHopBonusPrize.Key -> {
                            assertEquals(2, prize.count)
                            bonusKeys++
                        }
                        is FrogHopBonusPrize.Stamp -> bonusStamps++
                        is FrogHopBonusPrize.Collectible -> bonusCollectibles++
                        null -> throw AssertionError("Bonus prize cannot be null on Step 3")
                    }
                }
                is FrogHopStepOutcome.Splashed -> assertEquals(16, res.lostPotStars)
            }
        }
        assertTrue("Step 3 safe ~42%, got ${step3Safe.toDouble() / trials}", step3Safe.toDouble() / trials in 0.39..0.45)
        assertTrue("Bonus extra gold should be ~28% of Step 3 wins", bonusGold.toDouble() / step3Safe in 0.24..0.32)
        assertTrue("Bonus keys should be ~28% of Step 3 wins", bonusKeys.toDouble() / step3Safe in 0.24..0.32)
        assertTrue("Bonus stamps should be ~32% of Step 3 wins", bonusStamps.toDouble() / step3Safe in 0.28..0.36)
        assertTrue("Bonus collectibles should be ~12% of Step 3 wins", bonusCollectibles.toDouble() / step3Safe in 0.09..0.15)
    }

    @Test
    fun tadpoleWheelMatchesWeightedSliceDistribution() {
        val rng = Random(54321)
        val trials = 20_000
        val counts = TadpoleWheelSlice.entries.associateWith { 0 }.toMutableMap()

        repeat(trials) {
            val outcome = WorldEncounterEngine.rollTadpoleWheelOutcome(
                ownedStampIds = emptySet(),
                ownedCollectibleIds = emptySet(),
                rng = rng
            )
            counts[outcome.slice] = counts.getValue(outcome.slice) + 1
            assertEquals(outcome.slice.ordinal, outcome.sliceIndex)
            if (outcome.prize is TadpoleWheelPrize.GoldStars) {
                assertTrue("15-streak wheel should award at least 12★", outcome.prize.amount >= 12)
            }
        }

        val totalWeight = TadpoleWheelSlice.entries.sumOf { it.weight }.toDouble()
        assertEquals(100.0, totalWeight, 0.001)
        TadpoleWheelSlice.entries.forEach { slice ->
            val expected = slice.weight / totalWeight
            val actual = counts.getValue(slice).toDouble() / trials
            assertTrue(
                "Wheel slice $slice expected ~$expected, got $actual",
                abs(actual - expected) < 0.02
            )
        }
    }

    @Test
    fun stampSetBonusRulesAwardEachRarityOnceAndProtectExclusiveAccessories() {
        val exclusiveIds = StampSetBonusEngine.allDefinitions.map { it.exclusiveAccessoryId }.toSet()
        assertEquals(4, exclusiveIds.size)

        // Every exclusive accessory exists in AccessoryCatalog and is flagged isSetBonusExclusive = true
        exclusiveIds.forEach { accId ->
            val accessory = AccessoryCatalog.byId(accId)
            assertNotNull("Missing set-bonus accessory $accId in catalog", accessory)
            assertTrue("$accId must be marked isSetBonusExclusive", accessory!!.isSetBonusExclusive)
        }

        // Exclusive accessories must NEVER appear in random shop rolls or chest loot
        val rng = Random(777)
        repeat(500) {
            val shopItems = AccessoryCatalog.rollShopItems(ownedIds = emptySet(), count = 4, rng = rng)
            assertTrue(
                "Exclusive set-bonus accessory leaked into shop roll",
                shopItems.none { it.id in exclusiveIds }
            )
        }
        ChestTier.entries.forEach { tier ->
            repeat(500) {
                val loot = WorldEncounterEngine.rollChestLoot(tier, emptySet(), emptySet(), rng)
                val leaked = loot.filterIsInstance<ChestLootItem.Accessory>().any { it.accessory.id in exclusiveIds }
                assertFalse("Exclusive set-bonus accessory leaked into $tier chest", leaked)
            }
        }

        // Partial Common set unlocks nothing
        val commonStamps = FrogStampCatalog.byRarity(StampRarity.COMMON).map { it.id }
        val partialCommon = commonStamps.dropLast(1).toSet()
        assertTrue(
            StampSetBonusEngine.evaluateNewlyCompletedSets(partialCommon, emptySet()).isEmpty()
        )

        // Full Common set unlocks exactly Pond Naturalist (+125 stars, head_lily_crown)
        val completedCommon = StampSetBonusEngine.evaluateNewlyCompletedSets(commonStamps.toSet(), emptySet())
        assertEquals(1, completedCommon.size)
        assertEquals(StampRarity.COMMON, completedCommon.first().rarity)
        assertEquals(125, completedCommon.first().bonusStars)
        assertEquals("head_lily_crown", completedCommon.first().exclusiveAccessoryId)

        // Once claimed, Common set is never re-awarded
        assertTrue(
            StampSetBonusEngine.evaluateNewlyCompletedSets(
                ownedStampIds = commonStamps.toSet(),
                claimedRarityNames = setOf(StampRarity.COMMON.name)
            ).isEmpty()
        )

        // Completing all stamps when Common already claimed awards Rare, Epic, Mythic
        val allStampIds = FrogStampCatalog.all.map { it.id }.toSet()
        val remaining = StampSetBonusEngine.evaluateNewlyCompletedSets(
            ownedStampIds = allStampIds,
            claimedRarityNames = setOf(StampRarity.COMMON.name)
        )
        assertEquals(listOf(StampRarity.RARE, StampRarity.EPIC, StampRarity.MYTHIC), remaining.map { it.rarity })
        assertEquals(listOf(250, 400, 600), remaining.map { it.bonusStars })
    }

    @Test
    fun pondCollectibleMilestonesCritterCapAndRareSkinsWorkCorrectly() {
        // Level 24 does not unlock Glowing Firefly yet; Level 25 unlocks it
        assertTrue(PondCollectibleCatalog.evaluateMilestoneUnlocks(levelsCompleted = 24, alreadyUnlockedIds = emptySet()).isEmpty())
        val atLevel25 = PondCollectibleCatalog.evaluateMilestoneUnlocks(levelsCompleted = 25, alreadyUnlockedIds = emptySet())
        assertTrue(atLevel25.any { it.id == "critter_glowing_firefly" })

        // Already unlocked milestones are skipped
        val alreadyOwned = atLevel25.map { it.id }.toSet()
        assertTrue(PondCollectibleCatalog.evaluateMilestoneUnlocks(levelsCompleted = 25, alreadyUnlockedIds = alreadyOwned).isEmpty())

        // Equipping critters enforces max 3, deduplicates, and filters invalid IDs
        val raw = "critter_glowing_firefly,bad_id,critter_golden_dragonfly,critter_glowing_firefly,critter_pond_turtle,critter_axolotl"
        val parsed = PondCollectibleCatalog.parseEquippedCritterIds(raw)
        assertEquals(
            listOf("critter_glowing_firefly", "critter_golden_dragonfly", "critter_pond_turtle"),
            parsed
        )
        assertEquals(
            "critter_glowing_firefly,critter_golden_dragonfly,critter_pond_turtle",
            PondCollectibleCatalog.serializeEquippedCritterIds(parsed + "critter_axolotl")
        )

        // Rare skin overrides palette/texture/pattern cleanly
        val base = FrogAppearance.starterPresets.first().second
        val skinned = base.withRareSkin("skin_blue_poison_dart")
        val blueDart = PondCollectibleCatalog.skinById("skin_blue_poison_dart")!!
        assertEquals(blueDart.palette, skinned.color)
        assertEquals(blueDart.texture, skinned.texture)
        assertEquals(blueDart.pattern, skinned.pattern)
        assertEquals(base, base.withRareSkin(null))
    }

    @Test
    fun frogCroakSynthesizerCoversAllFortyStampsWithDistinctNonSilentAudio() {
        assertEquals(FrogStampCatalog.all.size, FrogCroakSynthesizer.allProfiles.size)
        assertEquals(40, FrogCroakSynthesizer.allProfiles.size)
        val distinctIds = FrogCroakSynthesizer.allProfiles.map { it.stampId }.toSet()
        assertEquals(40, distinctIds.size)

        FrogStampCatalog.all.forEach { stamp ->
            val profile = FrogCroakSynthesizer.profileFor(stamp.id)
            assertEquals("Missing dedicated croak profile for ${stamp.id}", stamp.id, profile.stampId)
            val pcm = FrogCroakSynthesizer.synthesizePcm(profile, sampleRate = 22050)
            assertTrue("Croak PCM for ${stamp.id} should not be empty", pcm.size > 2000)
            val peak = pcm.maxOf { abs(it.toInt()) }
            assertTrue("Croak PCM for ${stamp.id} should be audible (peak=$peak)", peak > 500)
        }
    }

    @Test
    fun chestTierStrictlyGatesAccessoryAndCollectibleRarities() {
        val rng = Random(202604)

        // Wooden chests must NEVER drop Rare/Epic/Legendary/Mythic accessories or Rare/Epic collectibles
        repeat(1_000) {
            val loot = WorldEncounterEngine.rollChestLoot(
                tier = ChestTier.WOODEN,
                ownedAccessoryIds = emptySet(),
                ownedStampIds = emptySet(),
                rng = rng,
                ownedCollectibleIds = emptySet()
            )
            loot.filterIsInstance<ChestLootItem.Accessory>().forEach { drop ->
                assertTrue(
                    "Wooden chest dropped ${drop.accessory.rarity} (${drop.accessory.name})",
                    drop.accessory.rarity == AccessoryRarity.COMMON || drop.accessory.rarity == AccessoryRarity.UNCOMMON
                )
            }
            loot.filterIsInstance<ChestLootItem.Collectible>().forEach { drop ->
                assertTrue(
                    "Wooden chest dropped ${drop.item.rarity} collectible (${drop.item.name})",
                    drop.item.rarity.ordinal <= CollectibleRarity.UNCOMMON.ordinal
                )
            }
        }

        // Royal chests can drop Epic/Legendary/Mythic gear and Epic collectibles
        var sawRoyalHighTierAcc = false
        var sawRoyalEpicCollectible = false
        repeat(1_500) {
            val loot = WorldEncounterEngine.rollChestLoot(
                tier = ChestTier.ROYAL,
                ownedAccessoryIds = emptySet(),
                ownedStampIds = emptySet(),
                rng = rng,
                ownedCollectibleIds = emptySet()
            )
            if (loot.filterIsInstance<ChestLootItem.Accessory>().any { it.accessory.rarity == AccessoryRarity.MYTHIC || it.accessory.rarity == AccessoryRarity.LEGENDARY }) {
                sawRoyalHighTierAcc = true
            }
            if (loot.filterIsInstance<ChestLootItem.Collectible>().any { it.item.rarity == CollectibleRarity.EPIC }) {
                sawRoyalEpicCollectible = true
            }
        }
        assertTrue("Royal chests should drop Legendary/Mythic accessories", sawRoyalHighTierAcc)
        assertTrue("Royal chests should drop Epic collectibles", sawRoyalEpicCollectible)

        // Early-level Royal chests respect the 5,000-level rarity cap for accessories
        repeat(600) {
            val earlyRoyalLoot = WorldEncounterEngine.rollChestLoot(
                tier = ChestTier.ROYAL,
                ownedAccessoryIds = emptySet(),
                ownedStampIds = emptySet(),
                rng = rng,
                ownedCollectibleIds = emptySet(),
                levelsCompleted = 50
            )
            earlyRoyalLoot.filterIsInstance<ChestLootItem.Accessory>().forEach { drop ->
                assertTrue(
                    "Early level 50 Royal chest should respect UNCOMMON accessory cap, got ${drop.accessory.rarity}",
                    drop.accessory.rarity.tier <= AccessoryRarity.UNCOMMON.tier
                )
            }
        }
    }

    @Test
    fun pondCollectibleMilestonesScaleMonotonicallyForCoolerRewards() {
        val critters = PondCollectibleCatalog.critters
        assertEquals(16, critters.size)
        assertEquals(16, critters.map { it.id }.toSet().size)

        val critterLevels = critters.mapNotNull { it.milestoneLevelsRequired }
        assertEquals(16, critterLevels.size)
        assertEquals(critterLevels.sorted(), critterLevels)
        assertEquals(critterLevels.distinct(), critterLevels)
        assertEquals(5000, PondCollectibleCatalog.MAX_PET_UNLOCK_LEVEL)
        assertEquals(5000, critterLevels.max())
        assertEquals(
            "critter_celestial_lotus_phoenix",
            critters.last().id
        )
        assertEquals(
            5000,
            PondCollectibleCatalog.critterById("critter_celestial_lotus_phoenix")!!.milestoneLevelsRequired
        )

        // Cooler pets strictly unlock later: rarities scale monotonically from Common -> Mythic
        val critterRarities = critters.map { it.rarity.ordinal }
        assertEquals(critterRarities.sorted(), critterRarities)
        assertEquals(CollectibleRarity.COMMON, critters.first().rarity)
        assertEquals(CollectibleRarity.MYTHIC, critters.last().rarity)

        // Early-level players opening chests/wheel stay within starter rarity bands
        val rng = Random(4242)
        repeat(400) {
            val earlyDrop = PondCollectibleCatalog.rollUnownedCollectible(
                ownedIds = emptySet(),
                maxRarity = CollectibleRarity.MYTHIC,
                levelsCompleted = 15,
                rng = rng
            )
            assertNotNull(earlyDrop)
            assertTrue(
                "Early level 15 drop should be Common/Uncommon, got ${earlyDrop!!.rarity} (${earlyDrop.name})",
                earlyDrop.rarity.ordinal <= CollectibleRarity.UNCOMMON.ordinal
            )
        }

        // Reaching level 4999 unlocks 15 pets; reaching level 5000 unlocks the final Celestial Lotus Phoenix
        val unlockedAt4999 = PondCollectibleCatalog.evaluateMilestoneUnlocks(
            levelsCompleted = 4999,
            alreadyUnlockedIds = emptySet()
        ).map { it.id }.toSet()
        assertFalse(unlockedAt4999.contains("critter_celestial_lotus_phoenix"))
        val unlockedAt5000 = PondCollectibleCatalog.evaluateMilestoneUnlocks(
            levelsCompleted = 5000,
            alreadyUnlockedIds = unlockedAt4999
        )
        assertEquals(listOf("critter_celestial_lotus_phoenix"), unlockedAt5000.map { it.id })

        val biomeLevels = PondCollectibleCatalog.biomes.mapNotNull { it.milestoneLevelsRequired }
        assertEquals(biomeLevels.sorted(), biomeLevels)
        assertTrue(
            "Bioluminescent Night Pond should be the hardest biome milestone",
            PondCollectibleCatalog.biomeById("biome_night_pond").milestoneLevelsRequired!! >
                PondCollectibleCatalog.biomeById("biome_sakura_garden").milestoneLevelsRequired!!
        )

        val skinLevels = PondCollectibleCatalog.skins.mapNotNull { it.milestoneLevelsRequired }
        assertEquals(skinLevels.sorted(), skinLevels)
        assertTrue(
            "Golden Mantella should require more levels than Crystal Glass Frog",
            PondCollectibleCatalog.skinById("skin_golden_mantella")!!.milestoneLevelsRequired!! >
                PondCollectibleCatalog.skinById("skin_glass_frog")!!.milestoneLevelsRequired!!
        )
    }
}

