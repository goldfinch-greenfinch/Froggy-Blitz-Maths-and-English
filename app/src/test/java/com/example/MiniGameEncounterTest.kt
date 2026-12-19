package com.example

import com.example.domain.gamification.ActiveFly
import com.example.domain.gamification.FlyFrenzyEngine
import com.example.domain.gamification.FlyType
import com.example.domain.gamification.FrogspawnDefenceEngine
import com.example.domain.gamification.FrogspawnEgg
import com.example.domain.gamification.FrogspawnType
import com.example.domain.gamification.PondPredator
import com.example.domain.gamification.PredatorType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot
import kotlin.random.Random

class MiniGameEncounterTest {

    @Test
    fun flyFrenzyHasDistinctStarValuesAndFastMovingFlies() {
        val starValues = FlyType.entries.map { it.starValue }.toSet()
        assertEquals("Expected 3 distinct fly star values", 3, starValues.size)
        assertTrue(FlyType.ROYAL_GOLD_FLY.starValue > FlyType.STRIPE_HOVERFLY.starValue)
        assertTrue(FlyType.STRIPE_HOVERFLY.starValue > FlyType.POND_FLY.starValue)

        val rng = Random(2026)
        val counts = mutableMapOf<FlyType, Int>()
        repeat(2000) { idx ->
            val fly = FlyFrenzyEngine.spawnFly(id = idx + 1, spawnInside = false, rng = rng)
            counts[fly.type] = (counts[fly.type] ?: 0) + 1
            assertTrue("Fly must move quickly across screen", kotlin.math.abs(fly.vx) >= 0.40f)
        }
        FlyType.entries.forEach { type ->
            assertTrue("Expected spawns for $type", (counts[type] ?: 0) > 50)
        }
    }

    @Test
    fun flyFrenzyStepMovesFliesAcrossScreenAndExits() {
        val fastFly = ActiveFly(
            id = 1,
            type = FlyType.POND_FLY,
            x = 0.0f,
            y = 0.35f,
            baseY = 0.35f,
            vx = 0.60f,
            vy = 0f,
            bobAmplitude = 0.03f,
            bobFrequencyRad = 6f,
            bobPhase = 0f
        )
        val afterHalfSec = FlyFrenzyEngine.stepFlies(listOf(fastFly), dtSec = 0.5f)
        assertEquals(1, afterHalfSec.size)
        assertEquals(0.30f, afterHalfSec.first().x, 0.001f)

        // After 2 more seconds, fly has zipped past x > 1.10 and exits the arena
        val afterExit = FlyFrenzyEngine.stepFlies(afterHalfSec, dtSec = 2.0f)
        assertTrue("Fly should exit arena after crossing screen", afterExit.isEmpty())
    }

    @Test
    fun flyFrenzyTapCatchesFlyAndPrefersHigherStarValueOnOverlap() {
        val common = ActiveFly(
            id = 1,
            type = FlyType.POND_FLY,
            x = 0.50f,
            y = 0.40f,
            baseY = 0.40f,
            vx = 0.5f,
            vy = 0f,
            bobAmplitude = 0f,
            bobFrequencyRad = 0f,
            bobPhase = 0f
        )
        val golden = common.copy(id = 2, type = FlyType.ROYAL_GOLD_FLY, x = 0.52f, y = 0.41f)

        val miss = FlyFrenzyEngine.tryCatchFlyAt(listOf(common, golden), tapX = 0.10f, tapY = 0.10f)
        assertNull(miss)

        val hit = FlyFrenzyEngine.tryCatchFlyAt(listOf(common, golden), tapX = 0.51f, tapY = 0.40f)
        assertNotNull(hit)
        assertEquals(FlyType.ROYAL_GOLD_FLY, hit!!.caughtFly.type)
        assertEquals(listOf(common), hit.remainingFlies)

        val result = FlyFrenzyEngine.calculateResult(
            mapOf(
                FlyType.POND_FLY to 4,
                FlyType.STRIPE_HOVERFLY to 2,
                FlyType.ROYAL_GOLD_FLY to 1
            )
        )
        assertEquals(7, result.fliesCaught)
        assertEquals(4 * 1 + 2 * 2 + 1 * 4, result.totalStars)
    }

    @Test
    fun frogspawnDefenceSpawnsCentralClusterWithMultipleGoldTiers() {
        val rng = Random(404)
        val eggs = FrogspawnDefenceEngine.createInitialFrogspawn(rng)
        assertEquals(FrogspawnDefenceEngine.INITIAL_EGG_COUNT, eggs.size)
        assertTrue(eggs.all { it.isAlive })

        // All frogspawn must sit clustered near the middle of the pond (0.5, 0.5)
        eggs.forEach { egg ->
            val distFromCenter = hypot(egg.x - 0.5f, egg.y - 0.5f)
            assertTrue("Frogspawn should be near pond center, dist=$distFromCenter", distFromCenter <= 0.14f)
        }

        // Different frogspawn tiers award different gold amounts
        val goldValues = FrogspawnType.entries.map { it.goldValue }.toSet()
        assertEquals(3, goldValues.size)
        assertEquals(3, eggs.count { it.type == FrogspawnType.PEARL })
        assertEquals(2, eggs.count { it.type == FrogspawnType.EMERALD })
        assertEquals(2, eggs.count { it.type == FrogspawnType.GOLDEN })

        val fullSurvival = FrogspawnDefenceEngine.calculateResult(eggs, predatorsRepelled = 9)
        assertEquals(7, fullSurvival.survivingEggs)
        assertEquals(3 * 2 + 2 * 4 + 2 * 6, fullSurvival.totalGold)
        assertEquals(9, fullSurvival.predatorsRepelled)
    }

    @Test
    fun frogspawnPredatorsSwimFromOutsideCanBeRepelledOrEatSpawn() {
        val rng = Random(99)
        val eggs = listOf(
            FrogspawnEgg(id = 1, type = FrogspawnType.PEARL, x = 0.50f, y = 0.50f, isAlive = true),
            FrogspawnEgg(id = 2, type = FrogspawnType.GOLDEN, x = 0.56f, y = 0.50f, isAlive = true)
        )

        val spawned = FrogspawnDefenceEngine.spawnPredator(id = 1, eggs = eggs, elapsedSec = 2f, rng = rng)
        assertNotNull(spawned)
        val spawnDist = hypot(spawned!!.x - 0.5f, spawned.y - 0.5f)
        assertTrue("Predators must start outside near pond rim, dist=$spawnDist", spawnDist >= 0.45f)

        // Tapping a predator scares it away (sets isFleeing = true)
        val repel = FrogspawnDefenceEngine.tryRepelPredatorAt(
            predators = listOf(spawned),
            tapX = spawned.x,
            tapY = spawned.y
        )
        assertNotNull(repel)
        assertTrue(repel!!.repelledPredator.isFleeing)
        assertTrue(repel.updatedPredators.first().isFleeing)

        // An un-tapped predator right next to an egg eats it and swims away
        val hungryPred = PondPredator(
            id = 2,
            type = PredatorType.POND_FISH,
            x = 0.46f,
            y = 0.50f,
            vx = 0.20f,
            vy = 0f,
            angleRad = 0f,
            targetEggId = 1,
            isFleeing = false
        )
        val step = FrogspawnDefenceEngine.stepSimulation(listOf(hungryPred), eggs, dtSec = 0.1f)
        assertEquals(1, step.newlyEatenEggs.size)
        assertEquals(1, step.newlyEatenEggs.first().id)
        assertFalse(step.eggs.first { it.id == 1 }.isAlive)
        assertTrue(step.eggs.first { it.id == 2 }.isAlive)
        assertTrue("Predator should swim away after eating one egg", step.predators.first().isFleeing)

        // Only the surviving Golden egg (6 Gold) awards gold!
        val partialResult = FrogspawnDefenceEngine.calculateResult(step.eggs, predatorsRepelled = 1)
        assertEquals(1, partialResult.survivingEggs)
        assertEquals(FrogspawnType.GOLDEN.goldValue, partialResult.totalGold)
    }
}
