package com.example

import com.example.domain.gamification.FireflyConnectEngine
import com.example.domain.gamification.FireflyKind
import com.example.domain.gamification.LeapPad
import com.example.domain.gamification.LeapPadKind
import com.example.domain.gamification.LilyPadLeapEngine
import com.example.domain.gamification.MiniGameId
import com.example.domain.gamification.PebbleSkimEngine
import com.example.domain.gamification.RiverRow
import com.example.domain.gamification.RiverRowKind
import com.example.domain.gamification.RowJumpOutcome
import com.example.domain.gamification.SkimObjectKind
import com.example.domain.gamification.SkimTarget
import com.example.domain.gamification.SwarmFirefly
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class NewMiniGamesEngineTest {

    @Test
    fun lilyPadLeapEscalatesBrisklyWithSingleFallAndLilyPadsOnly() {
        assertEquals(1, LilyPadLeapEngine.INITIAL_LIVES)
        assertEquals(
            setOf(LeapPadKind.CLASSIC, LeapPadKind.FRAGILE, LeapPadKind.MUSHROOM),
            LeapPadKind.entries.toSet()
        )

        var nextId = 1
        val bank = LilyPadLeapEngine.generateRow(0, { nextId++ }, Random(1))
        assertEquals(RiverRowKind.START_BANK, bank.kind)
        assertEquals(0f, bank.flowSpeedPerSec, 0.001f)

        val calm = LilyPadLeapEngine.generateRow(2, { nextId++ }, Random(2))
        assertEquals(RiverRowKind.CALM_PADS, calm.kind)
        assertEquals(0f, calm.flowSpeedPerSec, 0.001f)

        val drifting = LilyPadLeapEngine.generateRow(5, { nextId++ }, Random(3))
        assertEquals(RiverRowKind.DRIFTING_PADS, drifting.kind)
        assertTrue(kotlin.math.abs(drifting.flowSpeedPerSec) >= 0.13f)

        val rapid = LilyPadLeapEngine.generateRow(12, { nextId++ }, Random(4))
        assertEquals(RiverRowKind.RAPID_PADS, rapid.kind)
        assertTrue(kotlin.math.abs(rapid.flowSpeedPerSec) > kotlin.math.abs(drifting.flowSpeedPerSec))
    }

    @Test
    fun lilyPadLeapEvaluatesTightHitboxesMushroomsAndTargetSelection() {
        val row = RiverRow(
            rowIndex = 4,
            kind = RiverRowKind.DRIFTING_PADS,
            flowSpeedPerSec = 0.11f,
            pads = listOf(
                LeapPad(id = 10, kind = LeapPadKind.MUSHROOM, x = 0.50f, hasDragonfly = true)
            )
        )

        val landed = LilyPadLeapEngine.evaluateLanding(targetX = 0.50f, targetRow = row, currentCombo = 4)
        assertTrue(landed is RowJumpOutcome.Landed)
        landed as RowJumpOutcome.Landed
        assertTrue(landed.isMushroomSuperBounce)
        assertTrue(landed.caughtDragonfly)
        assertTrue(landed.isPerfectCenter)
        // Mushroom (4) + Dragonfly (3) + Perfect (1) + Combo (1) = 9
        assertEquals(9, landed.starsGained)

        // Just outside the pad edge (0.50 + 0.082 + 0.008 = 0.59) must splash into open water!
        val edgeSplash = LilyPadLeapEngine.evaluateLanding(targetX = 0.62f, targetRow = row, currentCombo = 0)
        assertTrue(edgeSplash is RowJumpOutcome.Splashed)

        // Mushroom bounce picker prefers on-screen CLASSIC lily pad over another mushroom or off-screen pad
        val targetRow = RiverRow(
            rowIndex = 6,
            kind = RiverRowKind.DRIFTING_PADS,
            flowSpeedPerSec = 0.15f,
            pads = listOf(
                LeapPad(id = 20, kind = LeapPadKind.MUSHROOM, x = 0.48f),
                LeapPad(id = 21, kind = LeapPadKind.CLASSIC, x = 0.66f),
                LeapPad(id = 22, kind = LeapPadKind.CLASSIC, x = 0.98f)
            )
        )
        val picked = LilyPadLeapEngine.pickMushroomLandingPad(targetRow, fromX = 0.50f)
        assertNotNull(picked)
        assertEquals(21, picked?.id)
    }

    @Test
    fun pebbleSkimChallengesWithTightTargetsWindAndEarlyLogGate() {
        assertEquals(4, PebbleSkimEngine.TOTAL_PEBBLES)
        assertEquals(1, PebbleSkimEngine.POND_CLEAR_BONUS_STONES)

        assertEquals(0f, PebbleSkimEngine.windForRound(0, Random(1)), 0.001f)
        val windR1 = PebbleSkimEngine.windForRound(1, Random(2))
        val windR2 = PebbleSkimEngine.windForRound(2, Random(3))
        assertTrue(kotlin.math.abs(windR1) >= 0.22f)
        assertTrue(kotlin.math.abs(windR2) >= 0.34f)

        val r0Targets = PebbleSkimEngine.generatePondTargets(0, Random(5))
        assertEquals(2, r0Targets.count { it.kind == SkimObjectKind.REED_CLUSTER })
        // No free straight-down-the-middle target on Round 0!
        assertTrue(r0Targets.none { !it.kind.isHazard && kotlin.math.abs(it.x - 0.50f) < 0.08f })

        val r1Targets = PebbleSkimEngine.generatePondTargets(1, Random(6))
        assertTrue(r1Targets.any { it.kind == SkimObjectKind.MOSS_BOULDER })
        assertTrue(r1Targets.any { it.kind == SkimObjectKind.MOVING_LOG })

        // Slingshot rejects tiny drags and shoots upward on pull-down
        assertNull(PebbleSkimEngine.velocityFromPull(0.01f, 0.01f))
        val vel = PebbleSkimEngine.velocityFromPull(0f, 0.18f)
        assertNotNull(vel)
        assertTrue(vel!!.second < -0.4f)

        // Boulder bounce grants bounce bonus and deflects pebble cleanly
        val boulder = SkimTarget(id = 9, kind = SkimObjectKind.MOSS_BOULDER, x = 0.50f, y = 0.50f)
        val peb = PebbleSkimEngine.launchPebble(0f, -0.7f).copy(x = 0.50f, y = 0.56f)
        val bounce = PebbleSkimEngine.stepPebble(peb, listOf(boulder), dtSec = 0.02f)
        assertTrue(bounce.bouncedOffBankOrRock)
        assertEquals(SkimObjectKind.MOSS_BOULDER.starValue, bounce.starsGainedThisStep)

        // Cross-wind curves horizontal velocity
        val straight = PebbleSkimEngine.launchPebble(0f, -0.8f)
        val curved = PebbleSkimEngine.stepPebble(straight, emptyList(), dtSec = 0.05f, windAccelX = 0.40f)
        assertTrue(curved.pebble.vx > 0f)
    }

    @Test
    fun fireflySwarmEscalatesSmoothlyAndBalancesEdgeReplacements() {
        assertEquals(listOf(FireflyKind.GOLD, FireflyKind.MINT), FireflyConnectEngine.activeColorKinds(2f))
        assertEquals(0, FireflyConnectEngine.targetGnatCount(2f))
        assertEquals(3, FireflyConnectEngine.activeColorKinds(14f).size)
        assertTrue(FireflyConnectEngine.targetGnatCount(14f) >= 1)
        assertTrue(FireflyConnectEngine.targetGnatCount(25f) >= 2)
        assertTrue(FireflyConnectEngine.speedMultiplierForElapsed(26f) > FireflyConnectEngine.speedMultiplierForElapsed(2f))

        // Balanced replacement picks the rarest active colour instead of randomising wildly
        val skewed = listOf(
            SwarmFirefly(1, FireflyKind.GOLD, 0.2f, 0.2f, 0f, 0f),
            SwarmFirefly(2, FireflyKind.GOLD, 0.3f, 0.2f, 0f, 0f),
            SwarmFirefly(3, FireflyKind.GOLD, 0.4f, 0.2f, 0f, 0f),
            SwarmFirefly(4, FireflyKind.MINT, 0.5f, 0.2f, 0f, 0f)
        )
        assertEquals(
            FireflyKind.MINT,
            FireflyConnectEngine.pickBalancedReplacementKind(skewed, elapsedSec = 2f, rng = Random(1))
        )

        val edgeSpawn = FireflyConnectEngine.spawnFirefly(99, FireflyKind.GOLD, elapsedSec = 5f, fromEdge = true, rng = Random(2))
        assertEquals(0f, edgeSpawn.spawnProgress, 0.001f)

        val g1 = SwarmFirefly(1, FireflyKind.GOLD, 0.2f, 0.2f, 0f, 0f)
        val g2 = SwarmFirefly(2, FireflyKind.GOLD, 0.3f, 0.2f, 0f, 0f)
        val m1 = SwarmFirefly(3, FireflyKind.MINT, 0.4f, 0.2f, 0f, 0f)
        val prism = SwarmFirefly(4, FireflyKind.RAINBOW, 0.5f, 0.2f, 0f, 0f)
        val gnat = SwarmFirefly(5, FireflyKind.STORM_GNAT, 0.6f, 0.2f, 0f, 0f)

        assertTrue(FireflyConnectEngine.canAddToChain(listOf(g1), g2))
        assertFalse(FireflyConnectEngine.canAddToChain(listOf(g1), m1))
        assertTrue(FireflyConnectEngine.canAddToChain(listOf(g1), prism))
        assertFalse(FireflyConnectEngine.canAddToChain(listOf(g1), gnat))

        val valid = FireflyConnectEngine.evaluateChainRelease(listOf(g1, prism, g2))
        assertTrue(valid.accepted)
        assertEquals(FireflyConnectEngine.starsForChain(3, includesRainbow = true), valid.starsAwarded)

        val tooShort = FireflyConnectEngine.evaluateChainRelease(listOf(g1))
        assertFalse(tooShort.accepted)
    }

    @Test
    fun miniGameIdRoundTripsNewEntries() {
        assertEquals(MiniGameId.LILY_PAD_LEAP, MiniGameId.fromId("lily_pad_leap"))
        assertEquals(MiniGameId.PEBBLE_SKIM, MiniGameId.fromId("pebble_skim"))
        assertEquals(MiniGameId.FIREFLY_CONNECT, MiniGameId.fromId("firefly_connect"))
    }
}
