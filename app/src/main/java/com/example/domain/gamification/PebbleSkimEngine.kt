package com.example.domain.gamification

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt
import kotlin.random.Random

enum class SkimObjectKind(
    val radiusFrac: Float,
    val starValue: Int,
    val isHazard: Boolean,
    val isBouncer: Boolean = false
) {
    RIPPLE_RING(radiusFrac = 0.048f, starValue = 4, isHazard = false),
    BIG_LOTUS(radiusFrac = 0.052f, starValue = 5, isHazard = false),
    GOLD_STAR(radiusFrac = 0.038f, starValue = 8, isHazard = false),
    REED_CLUSTER(radiusFrac = 0.058f, starValue = 0, isHazard = true),
    MOSS_BOULDER(radiusFrac = 0.056f, starValue = 2, isHazard = false, isBouncer = true),
    MOVING_LOG(radiusFrac = 0.088f, starValue = 0, isHazard = true)
}

data class SkimTarget(
    val id: Int,
    val kind: SkimObjectKind,
    val x: Float,              // 0.08..0.92
    val y: Float,              // 0.14..0.64
    val radiusFrac: Float = kind.radiusFrac,
    val vxPerSec: Float = 0f,  // Moving targets & logs
    val hit: Boolean = false
)

data class SkimPebble(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val energy: Float,         // 1f down to 0f (determines remaining skips)
    val skipsCount: Int = 0,
    val skipTimerSec: Float = 0f,
    val bankBounces: Int = 0,
    val active: Boolean = true
)

data class SkimStepOutcome(
    val pebble: SkimPebble,
    val targets: List<SkimTarget>,
    val starsGainedThisStep: Int,
    val targetsHitThisStep: Int,
    val skippedThisStep: Boolean,
    val bouncedOffBankOrRock: Boolean,
    val hitHazard: Boolean,
    val ended: Boolean
)

data class PebbleSkimResult(
    val totalStars: Int,
    val targetsHit: Int,
    val totalSkips: Int,
    val bestShotSkips: Int
)

object PebbleSkimEngine {

    const val TOTAL_PEBBLES = 4
    const val POND_CLEAR_BONUS_STONES = 1
    const val MAX_STAR_REWARD_CAP = 70
    const val LAUNCH_X = 0.50f
    const val LAUNCH_Y = 0.80f
    const val PEBBLE_RADIUS_FRAC = 0.024f
    const val MIN_LAUNCH_SPEED = 0.54f
    const val MAX_LAUNCH_SPEED = 1.28f
    const val SKIP_INTERVAL_SEC = 0.20f
    const val DRAG_PER_SEC = 0.56f

    /**
     * Cross-wind acceleration (normalized width/s²) that challenges players right from Pond 2.
     */
    fun windForRound(roundIndex: Int, rng: Random = Random.Default): Float = when {
        roundIndex <= 0 -> 0f
        roundIndex == 1 -> (if (rng.nextBoolean()) 1f else -1f) * (0.22f + rng.nextFloat() * 0.12f)
        else -> (if (rng.nextBoolean()) 1f else -1f) * (0.34f + rng.nextFloat() * 0.18f)
    }

    /**
     * Converts a slingshot drag delta (pull-back vector from launch point) into initial velocity.
     * Dragging DOWN-LEFT flicks the pebble UP-RIGHT. Returns null if pull is too tiny.
     */
    fun velocityFromPull(pullDx: Float, pullDy: Float): Pair<Float, Float>? {
        val len = hypot(pullDx, pullDy)
        if (len < 0.045f) return null
        val normalized = ((len - 0.045f) / 0.22f).coerceIn(0f, 1f)
        val speed = MIN_LAUNCH_SPEED + (MAX_LAUNCH_SPEED - MIN_LAUNCH_SPEED) * normalized
        val dirX = (-pullDx / len)
        val dirY = (-pullDy / len)
        if (dirY > -0.22f) return null
        val vx = dirX * speed
        val vy = dirY * speed
        val mag = sqrt(vx * vx + vy * vy).coerceAtLeast(0.001f)
        return (vx / mag) * speed to (vy / mag) * speed
    }

    /**
     * Creates a fresh pebble ready at the frog's mossy jetty.
     */
    fun launchPebble(vx: Float, vy: Float): SkimPebble {
        val speed = hypot(vx, vy)
        val powerRatio = ((speed - MIN_LAUNCH_SPEED) / (MAX_LAUNCH_SPEED - MIN_LAUNCH_SPEED)).coerceIn(0f, 1f)
        // Weak throws sink quickly (0.26 energy); full crisp pulls skim deep into the pond!
        val energy = 0.26f + powerRatio * 0.74f
        return SkimPebble(
            x = LAUNCH_X,
            y = LAUNCH_Y,
            vx = vx,
            vy = vy,
            energy = energy.coerceIn(0.26f, 1f),
            skipsCount = 1,
            skipTimerSec = SKIP_INTERVAL_SEC,
            active = true
        )
    }

    /**
     * Generates pond layouts with crisp, skillful Easy → Hard progression:
     * - Round 0 (Calm Cove): Offset targets (no free dead-center sweep!) + 2 flanking reed clusters.
     * - Round 1 (Breezy Run): Adds cross-wind, moving log gate, drifting targets & bouncy moss boulder.
     * - Round 2+ (Rapids Run): Strong cross-wind, faster moving targets/logs, 2 boulders & up to 3 reeds!
     */
    fun generatePondTargets(
        roundIndex: Int,
        rng: Random = Random.Default
    ): List<SkimTarget> {
        val results = mutableListOf<SkimTarget>()
        var nextId = 1

        if (roundIndex <= 0) {
            // Skillful angled lanes — no free straight-up center double-hit!
            results.add(SkimTarget(nextId++, SkimObjectKind.GOLD_STAR, 0.76f, 0.19f))
            results.add(SkimTarget(nextId++, SkimObjectKind.BIG_LOTUS, 0.24f, 0.29f, vxPerSec = 0.06f))
            results.add(SkimTarget(nextId++, SkimObjectKind.RIPPLE_RING, 0.62f, 0.36f))
            results.add(SkimTarget(nextId++, SkimObjectKind.RIPPLE_RING, 0.34f, 0.49f))
            results.add(SkimTarget(nextId++, SkimObjectKind.REED_CLUSTER, 0.50f, 0.55f))
            results.add(SkimTarget(nextId++, SkimObjectKind.REED_CLUSTER, 0.20f, 0.58f))
            return results
        }

        fun canPlace(x: Float, y: Float, radius: Float): Boolean =
            results.none { other ->
                hypot(other.x - x, other.y - y) < (other.radiusFrac + radius + 0.085f)
            }

        // 1–2 Bouncy mossy boulders for angled bank trick shots
        val boulderCount = if (roundIndex >= 2) 2 else 1
        var placedBoulders = 0
        var attempts = 0
        while (placedBoulders < boulderCount && attempts < 50) {
            attempts++
            val bx = if (placedBoulders == 0) 0.18f + rng.nextFloat() * 0.14f else 0.68f + rng.nextFloat() * 0.14f
            val by = 0.28f + rng.nextFloat() * 0.22f
            if (canPlace(bx, by, SkimObjectKind.MOSS_BOULDER.radiusFrac)) {
                results.add(SkimTarget(nextId++, SkimObjectKind.MOSS_BOULDER, bx, by))
                placedBoulders++
            }
        }

        // Sliding river log gate starting right from Round 1!
        val logDir = if (rng.nextBoolean()) 1f else -1f
        results.add(
            SkimTarget(
                id = nextId++,
                kind = SkimObjectKind.MOVING_LOG,
                x = 0.50f,
                y = 0.47f,
                vxPerSec = logDir * (0.16f + (roundIndex - 1).coerceAtMost(4) * 0.045f)
            )
        )

        // Scoring targets (moving steadily in Round 1+)
        val scoreCount = (4 + (roundIndex / 2)).coerceAtMost(6)
        attempts = 0
        while (results.count { !it.kind.isHazard && !it.kind.isBouncer } < scoreCount && attempts < 100) {
            attempts++
            val isGold = results.none { it.kind == SkimObjectKind.GOLD_STAR }
            val kind = when {
                isGold -> SkimObjectKind.GOLD_STAR
                rng.nextFloat() < 0.48f -> SkimObjectKind.RIPPLE_RING
                rng.nextFloat() < 0.80f -> SkimObjectKind.BIG_LOTUS
                else -> SkimObjectKind.GOLD_STAR
            }
            val x = 0.16f + rng.nextFloat() * 0.68f
            val y = 0.15f + rng.nextFloat() * 0.24f
            val moveSpeed = (if (rng.nextBoolean()) 1f else -1f) *
                (0.11f + roundIndex.coerceAtMost(4) * 0.035f)
            if (canPlace(x, y, kind.radiusFrac)) {
                results.add(SkimTarget(nextId++, kind, x, y, vxPerSec = moveSpeed))
            }
        }

        // Tighter reed hazards guarding launch lanes
        val reedCount = (2 + (roundIndex / 2)).coerceAtMost(3)
        attempts = 0
        while (results.count { it.kind == SkimObjectKind.REED_CLUSTER } < reedCount && attempts < 60) {
            attempts++
            val rx = 0.15f + rng.nextFloat() * 0.70f
            val ry = 0.42f + rng.nextFloat() * 0.18f
            if (canPlace(rx, ry, SkimObjectKind.REED_CLUSTER.radiusFrac)) {
                results.add(SkimTarget(nextId++, SkimObjectKind.REED_CLUSTER, rx, ry))
            }
        }

        return results
    }

    /**
     * Moves any drifting targets / sliding logs smoothly across the pond even while aiming!
     */
    fun stepTargets(targets: List<SkimTarget>, dtSec: Float): List<SkimTarget> {
        val dt = dtSec.coerceIn(0f, 0.05f)
        return targets.map { t ->
            if (t.hit || t.vxPerSec == 0f) return@map t
            var nx = t.x + t.vxPerSec * dt
            var nvx = t.vxPerSec
            if (nx < 0.12f) {
                nx = 0.12f
                nvx = abs(nvx)
            } else if (nx > 0.88f) {
                nx = 0.88f
                nvx = -abs(nvx)
            }
            t.copy(x = nx, vxPerSec = nvx)
        }
    }

    /**
     * Advances a skipping pebble with cross-wind curving, tighter wall bounces, boulder ricochets & hazards.
     */
    fun stepPebble(
        pebble: SkimPebble,
        targets: List<SkimTarget>,
        dtSec: Float,
        windAccelX: Float = 0f
    ): SkimStepOutcome {
        if (!pebble.active) {
            return SkimStepOutcome(pebble, targets, 0, 0, false, false, false, true)
        }
        val dt = dtSec.coerceIn(0f, 0.05f)
        var nvx = pebble.vx + windAccelX * dt
        var nvy = pebble.vy
        var nx = pebble.x + nvx * dt
        var ny = pebble.y + nvy * dt
        var bankBounces = pebble.bankBounces
        var bounced = false

        // Firm ricochet off left/right pond banks (loses noticeable momentum)
        if (nx < 0.06f) {
            nx = 0.06f
            nvx = abs(nvx) * 0.72f
            bankBounces += 1
            bounced = true
        } else if (nx > 0.94f) {
            nx = 0.94f
            nvx = -abs(nvx) * 0.72f
            bankBounces += 1
            bounced = true
        }

        val speed = hypot(nvx, nvy)
        val dragFactor = (1f - DRAG_PER_SEC * dt).coerceAtLeast(0.45f)
        nvx *= dragFactor
        nvy *= dragFactor

        var nEnergy = (pebble.energy - 0.50f * dt).coerceAtLeast(0f)
        var nSkipTimer = pebble.skipTimerSec - dt
        var nSkips = pebble.skipsCount
        var skippedThisStep = false

        if (nSkipTimer <= 0f && nEnergy > 0.12f && ny in 0.06f..0.90f) {
            nSkips += 1
            nSkipTimer = SKIP_INTERVAL_SEC
            skippedThisStep = true
        }

        var starsGained = 0
        var targetsHit = 0
        var hitHazard = false
        val updatedTargets = targets.map { target ->
            if (target.hit) return@map target
            val dist = hypot(target.x - nx, target.y - ny)
            if (dist <= target.radiusFrac + PEBBLE_RADIUS_FRAC) {
                when {
                    target.kind.isHazard -> {
                        hitHazard = true
                        target.copy(hit = target.kind == SkimObjectKind.REED_CLUSTER)
                    }
                    target.kind.isBouncer -> {
                        // Bounce cleanly away from the mossy boulder + trick shot bonus!
                        val dx = (nx - target.x).let { if (abs(it) < 0.001f) 0.01f else it }
                        val dy = (ny - target.y).let { if (abs(it) < 0.001f) -0.01f else it }
                        val d = hypot(dx, dy).coerceAtLeast(0.001f)
                        val curSpeed = hypot(nvx, nvy).coerceAtLeast(0.50f)
                        nvx = (dx / d) * curSpeed * 0.88f
                        nvy = (dy / d) * curSpeed * 0.88f
                        nx = target.x + (dx / d) * (target.radiusFrac + PEBBLE_RADIUS_FRAC + 0.012f)
                        ny = target.y + (dy / d) * (target.radiusFrac + PEBBLE_RADIUS_FRAC + 0.012f)
                        bankBounces += 1
                        bounced = true
                        starsGained += target.kind.starValue
                        nEnergy = (nEnergy + 0.03f).coerceAtMost(1f)
                        target
                    }
                    else -> {
                        targetsHit++
                        val skipBonus = if (nSkips >= 3) 1 else 0
                        val bankBonus = if (bankBounces >= 1) 3 else 0
                        starsGained += target.kind.starValue + skipBonus + bankBonus
                        target.copy(hit = true)
                    }
                }
            } else {
                target
            }
        }

        val outOfBounds = ny < 0.04f || ny > 0.94f
        val sunk = nEnergy <= 0.03f || speed < 0.22f
        val ended = hitHazard || outOfBounds || sunk

        val updatedPebble = pebble.copy(
            x = nx,
            y = ny,
            vx = nvx,
            vy = nvy,
            energy = if (ended) 0f else nEnergy,
            skipsCount = nSkips,
            skipTimerSec = nSkipTimer,
            bankBounces = bankBounces,
            active = !ended
        )

        return SkimStepOutcome(
            pebble = updatedPebble,
            targets = updatedTargets,
            starsGainedThisStep = starsGained,
            targetsHitThisStep = targetsHit,
            skippedThisStep = skippedThisStep,
            bouncedOffBankOrRock = bounced,
            hitHazard = hitHazard,
            ended = ended
        )
    }

    fun calculateResult(
        rawStars: Int,
        targetsHit: Int,
        totalSkips: Int,
        bestShotSkips: Int
    ): PebbleSkimResult = PebbleSkimResult(
        totalStars = rawStars.coerceIn(0, MAX_STAR_REWARD_CAP),
        targetsHit = targetsHit.coerceAtLeast(0),
        totalSkips = totalSkips.coerceAtLeast(0),
        bestShotSkips = bestShotSkips.coerceAtLeast(0)
    )
}
