package com.example.domain.gamification

import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Distinct black fly species that buzz across the pond during the Fly Frenzy mini-game.
 * Faster, rarer flies award more stars!
 */
enum class FlyType(
    val displayName: String,
    val starValue: Int,
    val spawnWeight: Int,
    val minSpeedPerSec: Float,
    val maxSpeedPerSec: Float,
    val visualRadiusDp: Float
) {
    POND_FLY(
        displayName = "Black Pond Fly",
        starValue = 2,
        spawnWeight = 56,
        minSpeedPerSec = 0.42f,
        maxSpeedPerSec = 0.58f,
        visualRadiusDp = 12f
    ),
    STRIPE_HOVERFLY(
        displayName = "Zippy Hoverfly",
        starValue = 3,
        spawnWeight = 31,
        minSpeedPerSec = 0.58f,
        maxSpeedPerSec = 0.76f,
        visualRadiusDp = 13.5f
    ),
    ROYAL_GOLD_FLY(
        displayName = "Golden Crown Fly",
        starValue = 6,
        spawnWeight = 13,
        minSpeedPerSec = 0.72f,
        maxSpeedPerSec = 0.92f,
        visualRadiusDp = 14.5f
    )
}

/**
 * A single fly buzzing across the normalized arena space (x in 0..1, y in 0..1).
 * The frog sits near the bottom centre (0.5f, 0.86f), so flies stay in y in 0.10..0.68.
 */
data class ActiveFly(
    val id: Int,
    val type: FlyType,
    val x: Float,
    val y: Float,
    val baseY: Float,
    val vx: Float,
    val vy: Float,
    val bobAmplitude: Float,
    val bobFrequencyRad: Float,
    val bobPhase: Float,
    val ageSec: Float = 0f
)

data class FlyCatchHit(
    val caughtFly: ActiveFly,
    val remainingFlies: List<ActiveFly>
)

data class FlyFrenzyResult(
    val totalStars: Int,
    val fliesCaught: Int,
    val caughtByType: Map<FlyType, Int>
)

object FlyFrenzyEngine {

    const val ROUND_DURATION_SECONDS = 12f
    const val SPAWN_INTERVAL_SECONDS = 0.36f
    const val MAX_ACTIVE_FLIES = 10
    const val INITIAL_FLIES_COUNT = 5
    const val DEFAULT_HIT_RADIUS_NORM = 0.125f
    const val MIN_SPEED_MULTIPLIER = 1.0f
    const val MAX_SPEED_MULTIPLIER = 1.90f

    private const val MIN_FLY_Y = 0.11f
    private const val MAX_FLY_Y = 0.66f

    /**
     * Progressive speed-up curve across the round timer (1.0× at start → 1.9× at finish)
     * so flies zip faster and faster during the final rush!
     */
    fun speedMultiplierForElapsed(elapsedSec: Float): Float {
        val progress = (elapsedSec / ROUND_DURATION_SECONDS).coerceIn(0f, 1f)
        val curved = 0.40f * progress + 0.60f * progress * progress
        return lerp(MIN_SPEED_MULTIPLIER, MAX_SPEED_MULTIPLIER, curved)
    }

    /**
     * Spawns arrive steadily faster as the timer counts down (0.42s → 0.20s).
     */
    fun spawnIntervalForElapsed(elapsedSec: Float): Float {
        val progress = (elapsedSec / ROUND_DURATION_SECONDS).coerceIn(0f, 1f)
        return lerp(0.42f, 0.20f, progress)
    }

    /**
     * Concurrent flies in the pond scale from 6 up to 10 by the finale.
     */
    fun maxActiveFliesForElapsed(elapsedSec: Float): Int {
        val progress = (elapsedSec / ROUND_DURATION_SECONDS).coerceIn(0f, 1f)
        return lerp(6f, MAX_ACTIVE_FLIES.toFloat(), progress).toInt().coerceIn(6, MAX_ACTIVE_FLIES)
    }

    fun rollFlyType(rng: Random = Random.Default): FlyType {
        val totalWeight = FlyType.entries.sumOf { it.spawnWeight }
        var roll = rng.nextInt(totalWeight)
        for (type in FlyType.entries) {
            if (roll < type.spawnWeight) return type
            roll -= type.spawnWeight
        }
        return FlyType.POND_FLY
    }

    /**
     * Spawns a fly either from the left or right edge (or initially mid-screen if [spawnInside] is true).
     */
    fun spawnFly(
        id: Int,
        spawnInside: Boolean = false,
        rng: Random = Random.Default
    ): ActiveFly {
        val type = rollFlyType(rng)
        val fromLeft = rng.nextBoolean()
        val speed = lerp(type.minSpeedPerSec, type.maxSpeedPerSec, rng.nextFloat())
        val startX = when {
            spawnInside -> lerp(0.14f, 0.86f, rng.nextFloat())
            fromLeft -> -0.05f
            else -> 1.05f
        }
        val baseY = lerp(MIN_FLY_Y + 0.04f, MAX_FLY_Y - 0.04f, rng.nextFloat())
        val vx = if (fromLeft) speed else -speed
        val vy = lerp(-0.12f, 0.12f, rng.nextFloat())
        val bobAmp = when (type) {
            FlyType.POND_FLY -> lerp(0.025f, 0.05f, rng.nextFloat())
            FlyType.STRIPE_HOVERFLY -> lerp(0.04f, 0.075f, rng.nextFloat())
            FlyType.ROYAL_GOLD_FLY -> lerp(0.055f, 0.09f, rng.nextFloat())
        }
        val bobFreq = when (type) {
            FlyType.POND_FLY -> lerp(4.5f, 7.0f, rng.nextFloat())
            FlyType.STRIPE_HOVERFLY -> lerp(6.5f, 9.5f, rng.nextFloat())
            FlyType.ROYAL_GOLD_FLY -> lerp(8.0f, 11.5f, rng.nextFloat())
        }
        val bobPhase = rng.nextFloat() * (2f * PI.toFloat())
        return ActiveFly(
            id = id,
            type = type,
            x = startX,
            y = baseY,
            baseY = baseY,
            vx = vx,
            vy = vy,
            bobAmplitude = bobAmp,
            bobFrequencyRad = bobFreq,
            bobPhase = bobPhase
        )
    }

    fun createInitialFlies(
        startId: Int = 1,
        rng: Random = Random.Default
    ): List<ActiveFly> = List(INITIAL_FLIES_COUNT) { idx ->
        spawnFly(id = startId + idx, spawnInside = true, rng = rng)
    }

    /**
     * Advances all active flies by [dtSec] scaled by [speedMultiplier], removing flies that zipped off-screen.
     */
    fun stepFlies(
        flies: List<ActiveFly>,
        dtSec: Float,
        speedMultiplier: Float = 1f
    ): List<ActiveFly> {
        if (dtSec <= 0f) return flies
        val effectiveDt = dtSec * speedMultiplier.coerceAtLeast(0.1f)
        val updated = ArrayList<ActiveFly>(flies.size)
        for (fly in flies) {
            val nextAge = fly.ageSec + effectiveDt
            val nextX = fly.x + fly.vx * effectiveDt
            var nextBaseY = fly.baseY + fly.vy * effectiveDt
            var nextVy = fly.vy
            if (nextBaseY < MIN_FLY_Y) {
                nextBaseY = MIN_FLY_Y
                nextVy = kotlin.math.abs(nextVy)
            } else if (nextBaseY > MAX_FLY_Y) {
                nextBaseY = MAX_FLY_Y
                nextVy = -kotlin.math.abs(nextVy)
            }
            val waveY = sin(nextAge * fly.bobFrequencyRad + fly.bobPhase) * fly.bobAmplitude
            val nextY = (nextBaseY + waveY).coerceIn(0.07f, 0.70f)

            // Keep fly until it completely leaves the arena margins
            if (nextX in -0.10f..1.10f) {
                updated.add(
                    fly.copy(
                        x = nextX,
                        y = nextY,
                        baseY = nextBaseY,
                        vy = nextVy,
                        ageSec = nextAge
                    )
                )
            }
        }
        return updated
    }

    /**
     * Attempts to catch the closest fly within [hitRadiusNorm] of ([tapX], [tapY]).
     * Higher-value flies win ties when overlapping inside the tap circle.
     */
    fun tryCatchFlyAt(
        flies: List<ActiveFly>,
        tapX: Float,
        tapY: Float,
        hitRadiusNorm: Float = DEFAULT_HIT_RADIUS_NORM
    ): FlyCatchHit? {
        val candidates = flies.mapNotNull { fly ->
            val dist = hypot(fly.x - tapX, fly.y - tapY)
            if (dist <= hitRadiusNorm) fly to dist else null
        }
        if (candidates.isEmpty()) return null
        val best = candidates.minWith(
            compareByDescending<Pair<ActiveFly, Float>> { it.first.type.starValue }
                .thenBy { it.second }
        ).first
        return FlyCatchHit(
            caughtFly = best,
            remainingFlies = flies.filterNot { it.id == best.id }
        )
    }

    fun calculateResult(caughtByType: Map<FlyType, Int>): FlyFrenzyResult {
        val sanitized = FlyType.entries.associateWith { (caughtByType[it] ?: 0).coerceAtLeast(0) }
        val totalCaught = sanitized.values.sum()
        val totalStars = sanitized.entries.sumOf { (type, count) -> type.starValue * count }
        return FlyFrenzyResult(
            totalStars = totalStars,
            fliesCaught = totalCaught,
            caughtByType = sanitized.filterValues { it > 0 }
        )
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}
