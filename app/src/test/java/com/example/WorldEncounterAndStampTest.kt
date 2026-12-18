package com.example

import com.example.domain.gamification.ChestLootItem
import com.example.domain.gamification.ChestTier
import com.example.domain.gamification.FrogStampCatalog
import com.example.domain.gamification.SlotOutcome
import com.example.domain.gamification.StampRarity
import com.example.domain.gamification.WorldEncounterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WorldEncounterAndStampTest {

    @Test
    fun stampCatalogHas36UniqueStampsAcrossAllFourRarities() {
        val all = FrogStampCatalog.all
        assertEquals(36, all.size)
        assertEquals(36, all.map { it.id }.toSet().size)
        assertEquals(36, all.map { it.name }.toSet().size)
        assertEquals(36, all.map { it.scientificName }.toSet().size)
        assertEquals(36, all.map { it.marking }.toSet().size)
        assertEquals((1..36).toList(), all.map { it.number })
        StampRarity.entries.forEach { rarity ->
            assertTrue("Missing stamps for $rarity", FrogStampCatalog.byRarity(rarity).isNotEmpty())
        }

        // Rarity must escalate cleanly from #1 to #36 (no Common stamps appearing after Mythic!)
        val rarityOrdinals = all.map { it.rarity.ordinal }
        assertEquals(rarityOrdinals.sorted(), rarityOrdinals)

        // Later Mythic stamps (#30-#36) must strictly increase in prestigeLevel
        val mythicPrestige = FrogStampCatalog.byRarity(StampRarity.MYTHIC).map { it.prestigeLevel }
        assertEquals(7, mythicPrestige.size)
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
    fun slotMachineMatchesRequestedPureChanceOddsAndLowSkewedGold() {
        val rng = Random(42)
        val trials = 20_000
        var nothingCount = 0
        var goldCount = 0
        var keyCount = 0
        var stampCount = 0
        var lowGoldCount = 0
        var highGoldCount = 0

        repeat(trials) {
            when (val outcome = WorldEncounterEngine.rollSlotOutcome(emptySet(), rng)) {
                is SlotOutcome.Nothing -> nothingCount++
                is SlotOutcome.GoldStars -> {
                    goldCount++
                    assertTrue("Gold out of range: ${outcome.amount}", outcome.amount in 2..40)
                    if (outcome.amount <= 9) lowGoldCount++
                    if (outcome.amount >= 18) highGoldCount++
                }
                is SlotOutcome.Key -> keyCount++
                is SlotOutcome.Stamp -> stampCount++
            }
        }

        val nothingPct = nothingCount.toDouble() / trials
        val goldPct = goldCount.toDouble() / trials
        val keyPct = keyCount.toDouble() / trials
        val stampPct = stampCount.toDouble() / trials

        assertTrue("Expected ~72% nothing, got $nothingPct", nothingPct in 0.69..0.75)
        assertTrue("Expected ~20% gold, got $goldPct", goldPct in 0.17..0.23)
        assertTrue("Expected ~5% key, got $keyPct", keyPct in 0.035..0.065)
        assertTrue("Expected ~3% stamp, got $stampPct", stampPct in 0.02..0.045)
        assertTrue("Gold must be heavily weighted toward low amounts", lowGoldCount > highGoldCount * 10)
    }

    @Test
    fun encountersStayInfrequentUntilAtLeastEightCorrectAnswers() {
        val rng = Random(77)
        for (count in 0..7) {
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
        assertTrue("Expected encounters roughly every 10..14 correct answers, got $avgSpacing", avgSpacing in 10.0..14.0)
    }

    @Test
    fun treasureChestsRespectItemBoundsAndRareStamps() {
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
                stamps += loot.count { it is ChestLootItem.Stamp }
            }
            val stampRate = stamps.toDouble() / totalItems
            ratesByTier[tier] = stampRate
            val expectedRange = when (tier) {
                ChestTier.WOODEN -> 0.04..0.11
                ChestTier.EMERALD -> 0.09..0.16
                ChestTier.ROYAL -> 0.14..0.22
            }
            assertTrue("Expected stamps to remain rare/special in ${tier.title}, got $stampRate", stampRate in expectedRange)
        }
        assertTrue(
            "Royal chest should have a meaningfully higher stamp rate than Wooden chest",
            ratesByTier.getValue(ChestTier.ROYAL) > ratesByTier.getValue(ChestTier.WOODEN) + 0.05
        )
    }
}
