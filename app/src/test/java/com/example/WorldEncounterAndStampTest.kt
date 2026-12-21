package com.example

import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.gamification.ChestLootItem
import com.example.domain.gamification.ChestTier
import com.example.domain.gamification.FrogStampCatalog
import com.example.domain.gamification.SlotOutcome
import com.example.domain.gamification.StampRarity
import com.example.domain.gamification.StampSource
import com.example.domain.gamification.WorldEncounterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WorldEncounterAndStampTest {

    @Test
    fun stampCatalogHas40UniqueStampsSplit5050BetweenEncountersAndAchievements() {
        val all = FrogStampCatalog.all
        assertEquals(40, all.size)
        assertEquals(40, all.map { it.id }.toSet().size)
        assertEquals(40, all.map { it.name }.toSet().size)
        assertEquals(40, all.map { it.scientificName }.toSet().size)
        assertEquals(40, all.map { it.marking }.toSet().size)
        assertEquals((1..40).toList(), all.map { it.number })

        // Exact 50/50 split overall (20 Encounter + 20 Achievement) and 5+5 per rarity tier
        assertEquals(20, FrogStampCatalog.encounterStamps.size)
        assertEquals(20, FrogStampCatalog.achievementStamps.size)
        StampRarity.entries.forEach { rarity ->
            val tier = FrogStampCatalog.byRarity(rarity)
            assertEquals("Expected 10 stamps in $rarity", 10, tier.size)
            assertEquals("Expected 5 encounter stamps in $rarity", 5, tier.count { it.source == StampSource.ENCOUNTER })
            assertEquals("Expected 5 achievement stamps in $rarity", 5, tier.count { it.source == StampSource.ACHIEVEMENT })
        }

        // Strict 1-to-1 bijection between CurriculumRegistry.achievements and achievementStamps
        val achievements = CurriculumRegistry.achievements
        assertEquals(20, achievements.size)
        assertEquals(20, achievements.map { it.id }.toSet().size)
        assertEquals(
            FrogStampCatalog.achievementStamps.map { it.id }.toSet(),
            achievements.map { it.stampId }.toSet()
        )
        achievements.forEach { ach ->
            val stamp = FrogStampCatalog.byId(ach.stampId)
            assertNotNull("Achievement ${ach.id} references unknown stamp ${ach.stampId}", stamp)
            assertEquals(StampSource.ACHIEVEMENT, stamp!!.source)
            assertEquals(ach, CurriculumRegistry.achievementByStampId(stamp.id))
        }

        // Level-milestone achievements span cleanly up to the Level 5,000 cap
        val levelHints = achievements.mapNotNull { it.targetLevelHint }
        assertTrue("Expected at least 10 level-milestone achievements", levelHints.size >= 10)
        assertEquals(levelHints.sorted(), levelHints)
        assertEquals(5000, levelHints.max())

        // Rarity must escalate cleanly from #1 to #40 (no Common stamps appearing after Mythic!)
        val rarityOrdinals = all.map { it.rarity.ordinal }
        assertEquals(rarityOrdinals.sorted(), rarityOrdinals)

        // All 10 Mythic stamps (#31-#40) must strictly increase in prestigeLevel
        val mythicPrestige = FrogStampCatalog.byRarity(StampRarity.MYTHIC).map { it.prestigeLevel }
        assertEquals(10, mythicPrestige.size)
        assertTrue(
            "Mythic prestige levels must strictly escalate",
            mythicPrestige.zipWithNext().all { (a, b) -> b > a }
        )

        // Diverse amphibian body plans beyond frogs/toads must be well represented
        val bodyPlans = all.map { it.bodyPlan }.toSet()
        assertTrue("Expected at least 10 distinct amphibian body plans, got ${bodyPlans.size}", bodyPlans.size >= 10)
        assertTrue("Legacy IDs must resolve cleanly", FrogStampCatalog.byId("stamp_koi_lotus") != null)
    }

    @Test
    fun encounterRollsOnlyDropEncounterStampsWithStrongUnownedProtection() {
        val rng = Random(2026)
        // Normal & boosted rolls must NEVER drop Achievement stamps
        repeat(2_000) { idx ->
            val stamp = FrogStampCatalog.rollStamp(
                ownedStampIds = emptySet(),
                boostedRarity = idx % 2 == 0,
                rng = rng
            )
            assertEquals(
                "Encounter roll leaked an Achievement stamp: ${stamp.id}",
                StampSource.ENCOUNTER,
                stamp.source
            )
        }

        // Cross-tier redirect: when all Common & Rare encounter stamps are owned, rolls strongly favour unowned Epic/Mythic!
        val ownedCommonRare = (FrogStampCatalog.byRarity(StampRarity.COMMON) + FrogStampCatalog.byRarity(StampRarity.RARE))
            .filter { it.source == StampSource.ENCOUNTER }
            .map { it.id }
            .toSet()
        var unownedHits = 0
        val trials = 1_000
        repeat(trials) {
            val rolled = FrogStampCatalog.rollStamp(
                ownedStampIds = ownedCommonRare,
                boostedRarity = false,
                rng = rng
            )
            assertEquals(StampSource.ENCOUNTER, rolled.source)
            if (rolled.id !in ownedCommonRare) unownedHits++
        }
        val unownedRate = unownedHits.toDouble() / trials
        assertTrue(
            "Expected strong cross-tier unowned redirect (> 80%), got $unownedRate",
            unownedRate > 0.80
        )
    }

    @Test
    fun slotMachineMatchesBoostedEncounterStampOddsAndLowSkewedGold() {
        val rng = Random(42)
        val trials = 20_000
        var nothingCount = 0
        var goldCount = 0
        var keyCount = 0
        var stampCount = 0
        var lowGoldCount = 0
        var jackpotGoldCount = 0
        var goldSum = 0L

        repeat(trials) {
            when (val outcome = WorldEncounterEngine.rollSlotOutcome(emptySet(), rng)) {
                is SlotOutcome.Nothing -> nothingCount++
                is SlotOutcome.GoldStars -> {
                    goldCount++
                    goldSum += outcome.amount
                    assertTrue("Gold out of range: ${outcome.amount}", outcome.amount in 10..80)
                    if (outcome.amount <= 26) lowGoldCount++
                    if (outcome.isJackpot) {
                        assertTrue("Jackpot must be >= 40★, got ${outcome.amount}", outcome.amount >= 40)
                        jackpotGoldCount++
                    }
                }
                is SlotOutcome.Key -> keyCount++
                is SlotOutcome.Stamp -> {
                    assertEquals(StampSource.ENCOUNTER, outcome.stamp.source)
                    stampCount++
                }
            }
        }

        val nothingPct = nothingCount.toDouble() / trials
        val goldPct = goldCount.toDouble() / trials
        val keyPct = keyCount.toDouble() / trials
        val stampPct = stampCount.toDouble() / trials
        val avgGold = goldSum.toDouble() / goldCount

        assertTrue("Expected ~44% nothing, got $nothingPct", nothingPct in 0.41..0.47)
        assertTrue("Expected ~32% gold, got $goldPct", goldPct in 0.29..0.35)
        assertTrue("Expected ~10% key, got $keyPct", keyPct in 0.085..0.115)
        assertTrue("Expected ~14% stamp, got $stampPct", stampPct in 0.12..0.16)
        assertTrue("Expected generous average slot gold (25..40★), got $avgGold", avgGold in 25.0..40.0)
        assertTrue("Lower gold wins should remain more common than big jackpots", lowGoldCount > jackpotGoldCount)
        assertTrue("Big jackpots (>= 40★) should still trigger meaningfully", jackpotGoldCount > goldCount / 10)

        // Verify rollWeightedGold distributes smoothly across higher ranges (e.g. Royal Chest 24..60)
        val royalRolls = List(2000) { WorldEncounterEngine.rollWeightedGold(min = 24, max = 60, rng = rng) }
        assertTrue("All Royal gold rolls must stay in 24..60", royalRolls.all { it in 24..60 })
        assertTrue("Royal gold average should sit meaningfully above minimum", royalRolls.average() > 32.0)
        assertTrue("Royal gold should reach upper jackpot band (>= 54)", royalRolls.any { it >= 54 })
    }

    @Test
    fun encountersAverageAroundTenCorrectAnswersWithMinGapSeven() {
        val rng = Random(77)
        for (count in 0..6) {
            repeat(200) {
                assertFalse("Should not trigger encounter at count=$count", WorldEncounterEngine.shouldTriggerEncounter(count, rng))
            }
        }
        // Simulate average spacing between encounters
        var encounters = 0
        var sinceLast = 0
        val totalCorrect = 15_000
        repeat(totalCorrect) {
            sinceLast++
            if (WorldEncounterEngine.shouldTriggerEncounter(sinceLast, rng)) {
                encounters++
                sinceLast = 0
            }
        }
        val avgSpacing = totalCorrect.toDouble() / encounters
        assertTrue("Expected encounters roughly every 10 correct answers (9.2..10.8), got $avgSpacing", avgSpacing in 9.2..10.8)
    }

    @Test
    fun treasureChestsRespectItemBoundsAndBoostedEncounterStamps() {
        val rng = Random(123)
        val ratesByTier = mutableMapOf<ChestTier, Double>()
        ChestTier.entries.forEach { tier ->
            var totalItems = 0
            var stamps = 0
            repeat(2000) {
                val loot = WorldEncounterEngine.rollChestLoot(tier, emptySet(), emptySet(), rng)
                assertTrue(
                    "${tier.title} loot count ${loot.size} outside ${tier.minItems}..${tier.maxItems}",
                    loot.size in tier.minItems..tier.maxItems
                )
                totalItems += loot.size
                loot.filterIsInstance<ChestLootItem.Stamp>().forEach { drop ->
                    assertEquals(StampSource.ENCOUNTER, drop.stamp.source)
                    stamps++
                }
            }
            val stampRate = stamps.toDouble() / totalItems
            ratesByTier[tier] = stampRate
            val expectedRange = when (tier) {
                ChestTier.WOODEN -> 0.14..0.23
                ChestTier.EMERALD -> 0.21..0.32
                ChestTier.ROYAL -> 0.29..0.42
            }
            assertTrue("Expected boosted stamp odds in ${tier.title}, got $stampRate", stampRate in expectedRange)
        }
        assertTrue(
            "Royal chest should have a meaningfully higher stamp rate than Wooden chest",
            ratesByTier.getValue(ChestTier.ROYAL) > ratesByTier.getValue(ChestTier.WOODEN) + 0.10
        )
    }
}
