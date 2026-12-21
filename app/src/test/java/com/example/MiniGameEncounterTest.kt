package com.example

import com.example.domain.gamification.ActiveFly
import com.example.domain.gamification.ChorusFrogPad
import com.example.domain.gamification.ChorusTapOutcome
import com.example.domain.gamification.CroakChorusEngine
import com.example.domain.gamification.FlyFrenzyEngine
import com.example.domain.gamification.FlyType
import com.example.domain.gamification.FrogspawnDefenceEngine
import com.example.domain.gamification.FrogspawnEgg
import com.example.domain.gamification.FrogspawnType
import com.example.domain.gamification.MiniGameId
import com.example.domain.gamification.MiniGameStatsEngine
import com.example.domain.gamification.PondPredator
import com.example.domain.gamification.PredatorType
import com.example.domain.gamification.StreamObject
import com.example.domain.gamification.StreamObjectType
import com.example.domain.gamification.TadpoleDashEngine
import com.example.domain.gamification.WorldEncounter
import com.example.domain.gamification.WorldEncounterEngine
import com.example.ui.components.FrogAnimationState
import com.example.ui.components.computeFlyFrenzyMouthOrigin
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
        assertEquals("Expected 5 distinct fly star values (incl. Ice Fly & Bumblebee)", 5, starValues.size)
        assertTrue(FlyType.ROYAL_GOLD_FLY.starValue > FlyType.STRIPE_HOVERFLY.starValue)
        assertTrue(FlyType.STRIPE_HOVERFLY.starValue > FlyType.POND_FLY.starValue)
        assertTrue(FlyType.ICE_FLY.isSlowMoPowerUp)
        assertTrue(FlyType.BUMBLEBEE.isHazardDecoy && FlyType.BUMBLEBEE.starValue < 0)

        val rng = Random(2026)
        val counts = mutableMapOf<FlyType, Int>()
        repeat(2000) { idx ->
            val fly = FlyFrenzyEngine.spawnFly(id = idx + 1, spawnInside = false, rng = rng)
            counts[fly.type] = (counts[fly.type] ?: 0) + 1
            val minExpectedSpeed = if (fly.type.isHazardDecoy) 0.35f else 0.40f
            assertTrue("Fly ${fly.type} must move briskly across screen (got ${fly.vx})", kotlin.math.abs(fly.vx) >= minExpectedSpeed)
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
        assertEquals(4 * 2 + 2 * 3 + 1 * 6, result.totalStars)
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
        assertEquals(3 * 3 + 2 * 6 + 2 * 10, fullSurvival.totalGold)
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

    @Test
    fun tadpoleDashLeavesOpenLaneCollectsTreasuresAndRespectsInvulnerability() {
        assertEquals(0, TadpoleDashEngine.laneForTapX(0.15f))
        assertEquals(1, TadpoleDashEngine.laneForTapX(0.50f))
        assertEquals(2, TadpoleDashEngine.laneForTapX(0.88f))
        assertTrue(TadpoleDashEngine.streamSpeedForElapsed(14f) > TadpoleDashEngine.streamSpeedForElapsed(0f))
        assertTrue(TadpoleDashEngine.spawnIntervalForElapsed(14f) < TadpoleDashEngine.spawnIntervalForElapsed(0f))

        // Even when two lanes already contain top-band hazards, spawning in the 3rd lane must NOT be a hazard
        val twoLogs = listOf(
            StreamObject(id = 1, type = StreamObjectType.MOSSY_LOG, lane = 0, y = 0.05f),
            StreamObject(id = 2, type = StreamObjectType.MOSSY_LOG, lane = 1, y = 0.08f)
        )
        val rng = Random(77)
        repeat(40) { idx ->
            val spawned = TadpoleDashEngine.spawnStreamObject(id = 10 + idx, existingObjects = twoLogs, rng = rng)
            assertEquals("Should choose the open 3rd lane", 2, spawned.lane)
            assertFalse("Must never block all 3 lanes with hazards", spawned.type.isHazard)
        }

        // Stepping into a treasure collects it; stepping into a log hits only when not invulnerable
        val objects = listOf(
            StreamObject(id = 1, type = StreamObjectType.DRAGONFLY_GEM, lane = 1, y = TadpoleDashEngine.TADPOLE_Y - 0.02f),
            StreamObject(id = 2, type = StreamObjectType.MOSSY_LOG, lane = 0, y = TadpoleDashEngine.TADPOLE_Y + 0.07f)
        )
        val step = TadpoleDashEngine.stepStream(
            objects = objects,
            tadpoleLane = 1,
            dtSec = 0.1f,
            elapsedSec = 2f,
            isInvulnerable = false
        )
        assertEquals(1, step.collected.size)
        assertEquals(StreamObjectType.DRAGONFLY_GEM, step.collected.first().type)
        assertFalse(step.hitHazard)
        assertEquals(1, step.hazardsDodged)

        // Log in tadpole's lane triggers hitHazard when vulnerable, ignored when invulnerable
        val incomingLog = listOf(
            StreamObject(id = 3, type = StreamObjectType.MOSSY_LOG, lane = 2, y = TadpoleDashEngine.TADPOLE_Y - 0.02f)
        )
        val vulnerableStep = TadpoleDashEngine.stepStream(incomingLog, tadpoleLane = 2, dtSec = 0.1f, elapsedSec = 4f, isInvulnerable = false)
        assertTrue(vulnerableStep.hitHazard)
        assertTrue(vulnerableStep.objects.isEmpty())

        val invulnerableStep = TadpoleDashEngine.stepStream(incomingLog, tadpoleLane = 2, dtSec = 0.1f, elapsedSec = 4f, isInvulnerable = true)
        assertFalse(invulnerableStep.hitHazard)

        val result = TadpoleDashEngine.calculateResult(
            collectedByType = mapOf(
                StreamObjectType.DEWDROP_PEARL to 3,
                StreamObjectType.LOTUS_BLOOM to 2,
                StreamObjectType.DRAGONFLY_GEM to 1,
                StreamObjectType.MOSSY_LOG to 5 // hazards must never add stars
            ),
            hazardsDodged = 6,
            hitsTaken = 1,
            bestCombo = 5
        )
        assertEquals(6, result.gemsCollected)
        assertEquals(2, result.comboBonusStars)
        assertEquals(3 * 2 + 2 * 3 + 1 * 6 + 2, result.totalStars)
        assertEquals(6, result.hazardsDodged)
        assertEquals(5, result.bestCombo)
    }

    @Test
    fun croakChorusEvaluatesRoundsCapsStarsAndReportsWrongPad() {
        val rng = Random(2026)
        val initial = CroakChorusEngine.createInitialSequence(rng)
        assertEquals(CroakChorusEngine.INITIAL_SEQUENCE_LENGTH, initial.size)
        assertTrue("Opening two frog notes should be distinct", initial[0] != initial[1])
        assertTrue(initial.all { it in ChorusFrogPad.entries.indices })

        val extended = CroakChorusEngine.appendNextStep(initial, rng)
        assertEquals(initial.size + 1, extended.size)

        // First correct tap advances step index
        val firstTap = CroakChorusEngine.evaluateTap(
            sequence = listOf(0, 2),
            currentInputIndex = 0,
            tappedPadIndex = 0,
            roundsClearedSoFar = 0,
            starsEarnedSoFar = 0
        )
        assertTrue(firstTap is ChorusTapOutcome.CorrectStep)
        assertEquals(1, (firstTap as ChorusTapOutcome.CorrectStep).nextInputIndex)

        // Final correct tap clears round 1 (+3★)
        val roundClear = CroakChorusEngine.evaluateTap(
            sequence = listOf(0, 2),
            currentInputIndex = 1,
            tappedPadIndex = 2,
            roundsClearedSoFar = 0,
            starsEarnedSoFar = 0
        )
        assertTrue(roundClear is ChorusTapOutcome.RoundCleared)
        roundClear as ChorusTapOutcome.RoundCleared
        assertEquals(1, roundClear.roundNumber)
        assertEquals(3, roundClear.starsAwardedThisRound)
        assertEquals(3, roundClear.totalStarsSoFar)

        // Star reward respects MAX_STAR_REWARD_CAP
        val cappedClear = CroakChorusEngine.evaluateTap(
            sequence = listOf(1),
            currentInputIndex = 0,
            tappedPadIndex = 1,
            roundsClearedSoFar = 7,
            starsEarnedSoFar = CroakChorusEngine.MAX_STAR_REWARD_CAP - 1
        ) as ChorusTapOutcome.RoundCleared
        assertEquals(1, cappedClear.starsAwardedThisRound)
        assertEquals(CroakChorusEngine.MAX_STAR_REWARD_CAP, cappedClear.totalStarsSoFar)

        // Wrong tap returns expected & tapped indices
        val wrong = CroakChorusEngine.evaluateTap(
            sequence = listOf(0, 3),
            currentInputIndex = 1,
            tappedPadIndex = 1,
            roundsClearedSoFar = 1,
            starsEarnedSoFar = 2
        )
        assertTrue(wrong is ChorusTapOutcome.WrongPad)
        wrong as ChorusTapOutcome.WrongPad
        assertEquals(3, wrong.expectedPadIndex)
        assertEquals(1, wrong.tappedPadIndex)

        val result = CroakChorusEngine.calculateResult(totalStars = 9, roundsCleared = 3, totalCorrectNotes = 9)
        assertEquals(9, result.totalStars)
        assertEquals(3, result.roundsCleared)
        assertEquals(4, result.longestPattern) // 2 + 3 - 1 = 4 notes
    }

    @Test
    fun miniGameStatsEngineCapturesHighScoresAndTracksBestRecords() {
        // First play with positive score sets high score
        val first = MiniGameStatsEngine.recordPlay(
            existing = null,
            gameId = MiniGameId.TADPOLE_DASH,
            score = 12,
            starsEarned = 12,
            detailValue = 7,
            nowMs = 1000L
        )
        assertTrue(first.isNewHighScore)
        assertEquals(0, first.previousHighScore)
        assertEquals(12, first.updated.highScore)
        assertEquals(12, first.updated.lastScore)
        assertEquals(1, first.updated.totalPlays)
        assertEquals(7, first.updated.bestDetailValue)
        assertEquals(1000L, first.updated.highScoreAchievedAt)

        // Lower or tied play preserves existing high score and does NOT flag new high score
        val lower = MiniGameStatsEngine.recordPlay(
            existing = first.updated,
            gameId = MiniGameId.TADPOLE_DASH,
            score = 10,
            starsEarned = 10,
            detailValue = 9,
            nowMs = 2000L
        )
        assertFalse(lower.isNewHighScore)
        assertEquals(12, lower.updated.highScore)
        assertEquals(10, lower.updated.lastScore)
        assertEquals(2, lower.updated.totalPlays)
        assertEquals(22, lower.updated.totalStarsEarned)
        assertEquals(9, lower.updated.bestDetailValue)
        assertEquals(1000L, lower.updated.highScoreAchievedAt)

        // Beating high score updates highScore, timestamp, and flags isNewHighScore
        val beaten = MiniGameStatsEngine.recordPlay(
            existing = lower.updated,
            gameId = MiniGameId.TADPOLE_DASH,
            score = 19,
            starsEarned = 19,
            detailValue = 11,
            nowMs = 3000L
        )
        assertTrue(beaten.isNewHighScore)
        assertEquals(12, beaten.previousHighScore)
        assertEquals(19, beaten.updated.highScore)
        assertEquals(3, beaten.updated.totalPlays)
        assertEquals(3000L, beaten.updated.highScoreAchievedAt)

        // Zero-score first run counts as played without flagging a new high score
        val zeroRun = MiniGameStatsEngine.recordPlay(
            existing = null,
            gameId = MiniGameId.CROAK_CHORUS,
            score = 0,
            starsEarned = 0,
            detailValue = 0,
            nowMs = 4000L
        )
        assertFalse(zeroRun.isNewHighScore)
        assertEquals(1, zeroRun.updated.totalPlays)
        assertEquals(0, zeroRun.updated.highScore)
    }

    @Test
    fun worldEncounterPoolReachesTadpoleDashAndCroakChorus() {
        val rng = Random(12345)
        var tadpoleCount = 0
        var chorusCount = 0
        var flyCount = 0
        var defenceCount = 0
        repeat(600) {
            when (WorldEncounterEngine.rollWorldEncounter(currentKeys = 1, ownedStampIds = emptySet(), rng = rng)) {
                is WorldEncounter.TadpoleDash -> tadpoleCount++
                is WorldEncounter.CroakChorus -> chorusCount++
                is WorldEncounter.FlyFrenzy -> flyCount++
                is WorldEncounter.FrogspawnDefence -> defenceCount++
                else -> Unit
            }
        }
        assertTrue("Expected TadpoleDash rolls, got $tadpoleCount", tadpoleCount > 20)
        assertTrue("Expected CroakChorus rolls, got $chorusCount", chorusCount > 20)
        assertTrue("Expected FlyFrenzy rolls, got $flyCount", flyCount > 20)
        assertTrue("Expected FrogspawnDefence rolls, got $defenceCount", defenceCount > 20)
    }

    @Test
    fun flyFrenzyTongueOriginAnchorsAtFrogMouthNotHead() {
        val frogLeft = 140f
        val frogTop = 220f
        val frogSize = 240f

        val restOrigin = computeFlyFrenzyMouthOrigin(
            frogLeftPx = frogLeft,
            frogTopPx = frogTop,
            frogSizePx = frogSize,
            anim = FrogAnimationState.STATIC
        )
        val localXRatio = (restOrigin.x - frogLeft) / frogSize
        val localYRatio = (restOrigin.y - frogTop) / frogSize

        // Horizontal center of frog mouth
        assertEquals(0.50f, localXRatio, 0.005f)
        // Frog eyes/forehead sit at <= 0.40 * frogSize; mouth sits at ~0.52 * frogSize
        assertTrue("Tongue must start below frog eyes/head, got localYRatio=$localYRatio", localYRatio > 0.47f)
        assertTrue("Tongue must stay inside frog mouth band, got localYRatio=$localYRatio", localYRatio < 0.57f)

        // Animated bob & head tilt shift the mouth origin smoothly rather than staying fixed
        val animatedOrigin = computeFlyFrenzyMouthOrigin(
            frogLeftPx = frogLeft,
            frogTopPx = frogTop,
            frogSizePx = frogSize,
            anim = FrogAnimationState.STATIC.copy(
                bobOffsetFrac = -0.02f,
                headTiltDeg = 6f,
                breathScaleX = 1.03f,
                breathScaleY = 0.98f
            )
        )
        assertTrue("Animated mouth Y should rise when bobbing upward", animatedOrigin.y < restOrigin.y)
        assertTrue("Animated mouth X should shift slightly with head tilt", animatedOrigin.x != restOrigin.x)
    }

    @Test
    fun skillBasedMiniGamesSpeedUpProgressivelyAcrossTimerAndRounds() {
        // 1. Fly Frenzy: speed & concurrency ramp up, spawn interval tightens, stepFlies obeys speedMultiplier
        val flyMultStart = FlyFrenzyEngine.speedMultiplierForElapsed(0f)
        val flyMultMid = FlyFrenzyEngine.speedMultiplierForElapsed(FlyFrenzyEngine.ROUND_DURATION_SECONDS * 0.5f)
        val flyMultEnd = FlyFrenzyEngine.speedMultiplierForElapsed(FlyFrenzyEngine.ROUND_DURATION_SECONDS)
        assertEquals(1.0f, flyMultStart, 0.001f)
        assertTrue("Fly speed should ramp at midpoint", flyMultMid > flyMultStart)
        assertTrue("Fly speed should ramp further by finish", flyMultEnd > flyMultMid && flyMultEnd >= 1.85f)
        assertTrue(
            "Fly spawn interval should tighten over time",
            FlyFrenzyEngine.spawnIntervalForElapsed(FlyFrenzyEngine.ROUND_DURATION_SECONDS) <
                FlyFrenzyEngine.spawnIntervalForElapsed(0f)
        )
        assertTrue(
            "Max active flies should scale up over time",
            FlyFrenzyEngine.maxActiveFliesForElapsed(FlyFrenzyEngine.ROUND_DURATION_SECONDS) >
                FlyFrenzyEngine.maxActiveFliesForElapsed(0f)
        )
        val sampleFly = ActiveFly(
            id = 1, type = FlyType.POND_FLY, x = 0.1f, y = 0.35f, baseY = 0.35f,
            vx = 0.4f, vy = 0f, bobAmplitude = 0f, bobFrequencyRad = 0f, bobPhase = 0f
        )
        val slowStep = FlyFrenzyEngine.stepFlies(listOf(sampleFly), dtSec = 0.25f, speedMultiplier = 1.0f).first()
        val fastStep = FlyFrenzyEngine.stepFlies(listOf(sampleFly), dtSec = 0.25f, speedMultiplier = 1.8f).first()
        assertTrue("Higher speedMultiplier must move fly further", fastStep.x > slowStep.x + 0.05f)

        // 2. Frogspawn Defence: predators accelerate & spawn faster over the timer
        val defMultStart = FrogspawnDefenceEngine.speedMultiplierForElapsed(0f)
        val defMultMid = FrogspawnDefenceEngine.speedMultiplierForElapsed(FrogspawnDefenceEngine.ROUND_DURATION_SECONDS * 0.5f)
        val defMultEnd = FrogspawnDefenceEngine.speedMultiplierForElapsed(FrogspawnDefenceEngine.ROUND_DURATION_SECONDS)
        assertEquals(1.0f, defMultStart, 0.001f)
        assertTrue(defMultMid > defMultStart)
        assertTrue(defMultEnd > defMultMid && defMultEnd >= 1.95f)
        assertTrue(
            FrogspawnDefenceEngine.spawnIntervalForElapsed(FrogspawnDefenceEngine.ROUND_DURATION_SECONDS) <
                FrogspawnDefenceEngine.spawnIntervalForElapsed(0f)
        )
        val egg = listOf(FrogspawnEgg(id = 1, type = FrogspawnType.GOLDEN, x = 0.50f, y = 0.50f, isAlive = true))
        val pred = PondPredator(
            id = 1, type = PredatorType.POND_FISH, x = 0.05f, y = 0.50f,
            vx = PredatorType.POND_FISH.speedPerSec, vy = 0f, angleRad = 0f, targetEggId = 1
        )
        val slowPredStep = FrogspawnDefenceEngine.stepSimulation(listOf(pred), egg, dtSec = 0.5f, speedMultiplier = 1.0f).predators.first()
        val fastPredStep = FrogspawnDefenceEngine.stepSimulation(listOf(pred), egg, dtSec = 0.5f, speedMultiplier = 1.8f).predators.first()
        assertTrue("Higher speedMultiplier must accelerate incoming predators", fastPredStep.x > slowPredStep.x + 0.04f)

        // 3. Tadpole Dash: stream speed doubles+ and spawn interval tightens across timer
        val dashSpeedStart = TadpoleDashEngine.streamSpeedForElapsed(0f)
        val dashSpeedMid = TadpoleDashEngine.streamSpeedForElapsed(TadpoleDashEngine.ROUND_DURATION_SECONDS * 0.5f)
        val dashSpeedEnd = TadpoleDashEngine.streamSpeedForElapsed(TadpoleDashEngine.ROUND_DURATION_SECONDS)
        assertTrue(dashSpeedMid > dashSpeedStart)
        assertTrue(dashSpeedEnd > dashSpeedMid)
        assertTrue(
            "Tadpole Dash should exceed 2× speed by finish",
            TadpoleDashEngine.speedMultiplierForElapsed(TadpoleDashEngine.ROUND_DURATION_SECONDS) >= 2.0f
        )
        assertTrue(
            TadpoleDashEngine.spawnIntervalForElapsed(TadpoleDashEngine.ROUND_DURATION_SECONDS) <
                TadpoleDashEngine.spawnIntervalForElapsed(0f)
        )

        // 4. Croak Chorus: playback delay shortens monotonically per round & stars scale cleanly
        assertTrue(CroakChorusEngine.playbackStepDelayMs(2) < CroakChorusEngine.playbackStepDelayMs(1))
        assertTrue(CroakChorusEngine.playbackStepDelayMs(5) < CroakChorusEngine.playbackStepDelayMs(2))
        assertTrue(CroakChorusEngine.tempoMultiplierForRound(6) > CroakChorusEngine.tempoMultiplierForRound(1))
        val roundRewards = (1..6).map { CroakChorusEngine.starsForRoundCleared(it) }
        assertTrue(
            "Croak Chorus round star rewards must never decrease on higher rounds: $roundRewards",
            roundRewards.zipWithNext().all { (a, b) -> b >= a }
        )
    }

    @Test
    fun flyFrenzyComboBonusAndDecoyClampingWorkCleanly() {
        assertEquals(0, FlyFrenzyEngine.comboBonusStarsFor(2))
        assertEquals(2, FlyFrenzyEngine.comboBonusStarsFor(3))
        assertEquals(4, FlyFrenzyEngine.comboBonusStarsFor(6))
        assertEquals(8, FlyFrenzyEngine.comboBonusStarsFor(10))

        // Decoy bumblebees never go below 0 total stars and do not inflate fliesCaught
        val bumpedOnly = FlyFrenzyEngine.calculateResult(
            caughtByType = mapOf(FlyType.BUMBLEBEE to 3),
            bestCombo = 0
        )
        assertEquals(0, bumpedOnly.totalStars)
        assertEquals(0, bumpedOnly.fliesCaught)
        assertEquals(3, bumpedOnly.beesBumped)

        val mixed = FlyFrenzyEngine.calculateResult(
            caughtByType = mapOf(
                FlyType.POND_FLY to 2,
                FlyType.ICE_FLY to 1,
                FlyType.BUMBLEBEE to 1
            ),
            bestCombo = 3
        )
        assertEquals(3, mixed.fliesCaught)
        assertEquals(1, mixed.beesBumped)
        assertEquals(2, mixed.comboBonusStars)
        assertEquals(2 * 2 + 4 - 2 + 2, mixed.totalStars)
    }

    @Test
    fun tadpoleDashComboMultiplierShieldAndCleanRunBonusWork() {
        assertEquals(2, TadpoleDashEngine.earnedStarsForPickup(StreamObjectType.DEWDROP_PEARL, newCombo = 1))
        assertEquals(4, TadpoleDashEngine.earnedStarsForPickup(StreamObjectType.DEWDROP_PEARL, newCombo = 6))
        assertEquals(6, TadpoleDashEngine.earnedStarsForPickup(StreamObjectType.DEWDROP_PEARL, newCombo = 9))
        assertEquals(0, TadpoleDashEngine.earnedStarsForPickup(StreamObjectType.MOSSY_LOG, newCombo = 10))

        // Bubble shield absorbs a mossy log hazard without reporting hitHazard
        val log = listOf(StreamObject(id = 9, type = StreamObjectType.MOSSY_LOG, lane = 1, y = TadpoleDashEngine.TADPOLE_Y - 0.02f))
        val shieldedStep = TadpoleDashEngine.stepStream(
            objects = log,
            tadpoleLane = 1,
            dtSec = 0.1f,
            elapsedSec = 5f,
            isInvulnerable = false,
            hasShield = true
        )
        assertFalse(shieldedStep.hitHazard)
        assertTrue(shieldedStep.absorbedByShield)
        assertEquals(1, shieldedStep.hazardsDodged)

        // Clean run bonus awards +6 when zero hits taken and awardCleanRunBonus = true
        val clean = TadpoleDashEngine.calculateResult(
            collectedByType = mapOf(StreamObjectType.BUBBLE_SHIELD to 1, StreamObjectType.LILY_BOOST to 1),
            hazardsDodged = 3,
            hitsTaken = 0,
            bestCombo = 2,
            comboMultiplierBonusStars = 4,
            awardCleanRunBonus = true
        )
        assertEquals(TadpoleDashEngine.CLEAN_RUN_BONUS_STARS, clean.cleanRunBonusStars)
        assertEquals(3 + 4 + 4 + TadpoleDashEngine.CLEAN_RUN_BONUS_STARS, clean.totalStars)

        // Any hit suppresses clean run bonus
        val bruised = TadpoleDashEngine.calculateResult(
            collectedByType = mapOf(StreamObjectType.DEWDROP_PEARL to 1),
            hazardsDodged = 1,
            hitsTaken = 1,
            bestCombo = 1,
            awardCleanRunBonus = true
        )
        assertEquals(0, bruised.cleanRunBonusStars)
    }

    @Test
    fun frogspawnRipplePushbackAndStreakBonusWork() {
        val predator = PondPredator(
            id = 1,
            type = PredatorType.DIVING_BEETLE,
            x = 0.30f,
            y = 0.50f,
            vx = 0.2f,
            vy = 0f,
            angleRad = 0f,
            targetEggId = 1,
            isFleeing = false
        )
        val nudged = FrogspawnDefenceEngine.nudgePredatorsFromRipple(
            predators = listOf(predator),
            tapX = 0.40f,
            tapY = 0.50f
        ).first()
        assertTrue("Nearby ripple should push predator outward (lower x)", nudged.x < predator.x)

        assertEquals(0, FrogspawnDefenceEngine.streakBonusGoldFor(2))
        assertEquals(2, FrogspawnDefenceEngine.streakBonusGoldFor(3))
        assertEquals(4, FrogspawnDefenceEngine.streakBonusGoldFor(5))
        assertEquals(6, FrogspawnDefenceEngine.streakBonusGoldFor(8))
    }
}
