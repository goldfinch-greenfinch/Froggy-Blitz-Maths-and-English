package com.example.domain.gamification

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Distinct frogspawn egg types clustered in the centre of the pond.
 * Each surviving egg awards its gold value when the timer finishes!
 */
enum class FrogspawnType(
    val displayName: String,
    val shortName: String,
    val goldValue: Int,
    val jellyColorHex: Long,
    val coreColorHex: Long,
    val rimColorHex: Long,
    val radiusNorm: Float
) {
    PEARL(
        displayName = "Pearl Spawn",
        shortName = "Pearl",
        goldValue = 3,
        jellyColorHex = 0xFFD9F7EC,
        coreColorHex = 0xFF1F3B36,
        rimColorHex = 0xFF8BE2C8,
        radiusNorm = 0.044f
    ),
    EMERALD(
        displayName = "Emerald Spawn",
        shortName = "Emerald",
        goldValue = 6,
        jellyColorHex = 0xFFA6F4DC,
        coreColorHex = 0xFF0A6648,
        rimColorHex = 0xFF34D399,
        radiusNorm = 0.048f
    ),
    GOLDEN(
        displayName = "Golden Spawn",
        shortName = "Golden",
        goldValue = 10,
        jellyColorHex = 0xFFFFEFA8,
        coreColorHex = 0xFF8A5200,
        rimColorHex = 0xFFFFCA3A,
        radiusNorm = 0.052f
    )
}

/**
 * Pond predators that swim in from the outside rim toward the frogspawn cluster.
 * Tapping a predator scares it away with a splash!
 */
enum class PredatorType(
    val displayName: String,
    val speedPerSec: Float,
    val fleeSpeedPerSec: Float,
    val bodyColorHex: Long,
    val accentColorHex: Long,
    val spawnWeight: Int
) {
    POND_FISH(
        displayName = "Hungry Pike",
        speedPerSec = 0.165f,
        fleeSpeedPerSec = 0.62f,
        bodyColorHex = 0xFF3A5A6B,
        accentColorHex = 0xFFFF8C61,
        spawnWeight = 46
    ),
    DIVING_BEETLE(
        displayName = "Diving Beetle",
        speedPerSec = 0.215f,
        fleeSpeedPerSec = 0.70f,
        bodyColorHex = 0xFF282438,
        accentColorHex = 0xFF7B61FF,
        spawnWeight = 32
    ),
    SNAPPING_CRAYFISH(
        displayName = "Snappy Crayfish",
        speedPerSec = 0.185f,
        fleeSpeedPerSec = 0.64f,
        bodyColorHex = 0xFFD94A38,
        accentColorHex = 0xFFFFB563,
        spawnWeight = 22
    )
}

data class FrogspawnEgg(
    val id: Int,
    val type: FrogspawnType,
    val x: Float,
    val y: Float,
    val isAlive: Boolean = true
)

data class PondPredator(
    val id: Int,
    val type: PredatorType,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val angleRad: Float,
    val targetEggId: Int,
    val isFleeing: Boolean = false,
    val swimPhase: Float = 0f
)

data class FrogspawnStepOutcome(
    val predators: List<PondPredator>,
    val eggs: List<FrogspawnEgg>,
    val newlyEatenEggs: List<FrogspawnEgg>
)

data class PredatorRepelHit(
    val repelledPredator: PondPredator,
    val updatedPredators: List<PondPredator>
)

data class FrogspawnDefenceResult(
    val totalGold: Int,
    val survivingEggs: Int,
    val totalEggs: Int,
    val predatorsRepelled: Int,
    val survivingByType: Map<FrogspawnType, Int>,
    val bestRepelStreak: Int = 0,
    val streakBonusGold: Int = 0
)

object FrogspawnDefenceEngine {

    const val ROUND_DURATION_SECONDS = 14f
    const val INITIAL_EGG_COUNT = 7
    const val MAX_ACTIVE_PREDATORS = 9
    const val EAT_DISTANCE_NORM = 0.055f
    const val DEFAULT_REPEL_RADIUS_NORM = 0.135f
    const val MAX_SPEED_MULTIPLIER = 2.00f

    private const val CENTER_X = 0.5f
    private const val CENTER_Y = 0.5f

    /**
     * Generates a tidy, organic cluster of 7 frogspawn eggs in the middle of the pond:
     * 3 Pearl (3 Gold), 2 Emerald (6 Gold), and 2 Golden (10 Gold) -> up to 41 Gold total.
     */
    fun createInitialFrogspawn(rng: Random = Random.Default): List<FrogspawnEgg> {
        val types = listOf(
            FrogspawnType.GOLDEN,
            FrogspawnType.EMERALD,
            FrogspawnType.PEARL,
            FrogspawnType.EMERALD,
            FrogspawnType.PEARL,
            FrogspawnType.GOLDEN,
            FrogspawnType.PEARL
        ).shuffled(rng)

        // 1 central egg + 6 surrounding eggs in a cosy hexagon cluster
        val offsets = mutableListOf(0f to 0f)
        val ringRadius = 0.088f
        val startAngle = rng.nextFloat() * (PI.toFloat() / 3f)
        for (i in 0 until 6) {
            val angle = startAngle + i * (PI.toFloat() / 3f)
            val jitter = lerp(-0.008f, 0.008f, rng.nextFloat())
            offsets.add(
                (cos(angle) * (ringRadius + jitter)) to (sin(angle) * (ringRadius + jitter))
            )
        }

        return types.mapIndexed { idx, eggType ->
            val (dx, dy) = offsets[idx]
            FrogspawnEgg(
                id = idx + 1,
                type = eggType,
                x = CENTER_X + dx,
                y = CENTER_Y + dy,
                isAlive = true
            )
        }
    }

    /**
     * Progressive predator speed multiplier (1.0× at start → 2.0× by the finale) so
     * defending the frogspawn ramps up into an exciting final rush!
     */
    fun speedMultiplierForElapsed(elapsedSec: Float): Float {
        val progress = (elapsedSec / ROUND_DURATION_SECONDS).coerceIn(0f, 1f)
        val curved = 0.35f * progress + 0.65f * progress * progress
        return lerp(1.0f, MAX_SPEED_MULTIPLIER, curved)
    }

    /**
     * Spawn interval steadily quickens as the round progresses (1.12s → 0.44s).
     */
    fun spawnIntervalForElapsed(elapsedSec: Float): Float {
        val progress = (elapsedSec / ROUND_DURATION_SECONDS).coerceIn(0f, 1f)
        return lerp(1.12f, 0.44f, progress)
    }

    fun rollPredatorType(rng: Random = Random.Default): PredatorType {
        val totalWeight = PredatorType.entries.sumOf { it.spawnWeight }
        var roll = rng.nextInt(totalWeight)
        for (type in PredatorType.entries) {
            if (roll < type.spawnWeight) return type
            roll -= type.spawnWeight
        }
        return PredatorType.POND_FISH
    }

    /**
     * Spawns a predator along the outer perimeter of the pond aiming straight for a surviving egg.
     */
    fun spawnPredator(
        id: Int,
        eggs: List<FrogspawnEgg>,
        elapsedSec: Float = 0f,
        rng: Random = Random.Default
    ): PondPredator? {
        val livingEggs = eggs.filter { it.isAlive }
        if (livingEggs.isEmpty()) return null

        val type = rollPredatorType(rng)
        val edgeAngle = rng.nextFloat() * (2f * PI.toFloat())
        val spawnRadius = 0.56f
        val startX = (CENTER_X + cos(edgeAngle) * spawnRadius).coerceIn(-0.06f, 1.06f)
        val startY = (CENTER_Y + sin(edgeAngle) * spawnRadius).coerceIn(-0.06f, 1.06f)

        // Pick either the nearest living egg or a random living egg for varied attack lanes
        val targetEgg = if (rng.nextFloat() < 0.65f) {
            livingEggs.minBy { hypot(it.x - startX, it.y - startY) }
        } else {
            livingEggs[rng.nextInt(livingEggs.size)]
        }

        val speed = type.speedPerSec * speedMultiplierForElapsed(elapsedSec)
        val dx = targetEgg.x - startX
        val dy = targetEgg.y - startY
        val angle = atan2(dy, dx)

        return PondPredator(
            id = id,
            type = type,
            x = startX,
            y = startY,
            vx = cos(angle) * speed,
            vy = sin(angle) * speed,
            angleRad = angle,
            targetEggId = targetEgg.id,
            isFleeing = false,
            swimPhase = rng.nextFloat() * (2f * PI.toFloat())
        )
    }

    /**
     * Advances predators toward their targeted frogspawn (or out of the pond if fleeing).
     * When a predator reaches a live egg, it eats that egg and turns to swim away!
     */
    fun stepSimulation(
        predators: List<PondPredator>,
        eggs: List<FrogspawnEgg>,
        dtSec: Float,
        speedMultiplier: Float = 1f
    ): FrogspawnStepOutcome {
        if (dtSec <= 0f) {
            return FrogspawnStepOutcome(predators, eggs, emptyList())
        }

        val clampedSpeedMult = speedMultiplier.coerceAtLeast(1f)
        val mutableEggs = eggs.toMutableList()
        val eatenThisStep = mutableListOf<FrogspawnEgg>()
        val nextPredators = ArrayList<PondPredator>(predators.size)

        for (predator in predators) {
            val nextPhase = predator.swimPhase + dtSec * (if (predator.isFleeing) 18f else 9f * clampedSpeedMult)
            if (predator.isFleeing) {
                val nx = predator.x + predator.vx * dtSec
                val ny = predator.y + predator.vy * dtSec
                if (nx in -0.14f..1.14f && ny in -0.14f..1.14f) {
                    nextPredators.add(predator.copy(x = nx, y = ny, swimPhase = nextPhase))
                }
                continue
            }

            // Re-target if original egg was already eaten by another predator
            val targetIdx = mutableEggs.indexOfFirst { it.id == predator.targetEggId && it.isAlive }
                .takeIf { it >= 0 }
                ?: mutableEggs.indexOfFirst { it.isAlive }

            if (targetIdx < 0) {
                // No eggs left — swim off!
                val flee = makeFleeing(predator)
                nextPredators.add(flee.copy(swimPhase = nextPhase))
                continue
            }

            val targetEgg = mutableEggs[targetIdx]
            val dx = targetEgg.x - predator.x
            val dy = targetEgg.y - predator.y
            val dist = hypot(dx, dy)
            val baseAngle = atan2(dy, dx)
            val liveTargetSpeed = predator.type.speedPerSec * clampedSpeedMult
            val speed = maxOf(hypot(predator.vx, predator.vy), liveTargetSpeed)

            // Distinct movement patterns per predator (#18):
            // Pike swims in steady bursts, Beetle darts with a zig-zag, Crayfish flanks sideways.
            val steerOffset = when {
                dist < 0.14f -> 0f // Final straight lunge into egg
                predator.type == PredatorType.DIVING_BEETLE -> sin(nextPhase * 0.9f) * 0.42f
                predator.type == PredatorType.SNAPPING_CRAYFISH -> (if (predator.id % 2 == 0) 1f else -1f) * 0.34f * (dist / 0.55f).coerceIn(0f, 1f)
                else -> 0f
            }
            val speedPulse = when (predator.type) {
                PredatorType.POND_FISH -> 0.85f + 0.30f * (0.5f + 0.5f * sin(nextPhase * 0.45f))
                PredatorType.SNAPPING_CRAYFISH -> if (sin(nextPhase * 0.55f) > 0.72f) 0.45f else 1.15f
                PredatorType.DIVING_BEETLE -> 1.0f
            }
            val angle = baseAngle + steerOffset
            val stepSpeed = speed * speedPulse
            val nx = predator.x + cos(angle) * stepSpeed * dtSec
            val ny = predator.y + sin(angle) * stepSpeed * dtSec
            val postDist = hypot(targetEgg.x - nx, targetEgg.y - ny)

            if (dist <= EAT_DISTANCE_NORM || postDist <= EAT_DISTANCE_NORM) {
                val eaten = targetEgg.copy(isAlive = false)
                mutableEggs[targetIdx] = eaten
                eatenThisStep.add(eaten)
                val fleeingAfterMeal = makeFleeing(
                    predator.copy(x = nx, y = ny, targetEggId = targetEgg.id, swimPhase = nextPhase)
                )
                nextPredators.add(fleeingAfterMeal)
            } else {
                nextPredators.add(
                    predator.copy(
                        x = nx,
                        y = ny,
                        vx = cos(angle) * speed,
                        vy = sin(angle) * speed,
                        angleRad = angle,
                        targetEggId = targetEgg.id,
                        swimPhase = nextPhase
                    )
                )
            }
        }

        return FrogspawnStepOutcome(
            predators = nextPredators,
            eggs = mutableEggs,
            newlyEatenEggs = eatenThisStep
        )
    }

    /**
     * Taps to scare away the nearest incoming predator within [hitRadiusNorm].
     */
    fun tryRepelPredatorAt(
        predators: List<PondPredator>,
        tapX: Float,
        tapY: Float,
        hitRadiusNorm: Float = DEFAULT_REPEL_RADIUS_NORM
    ): PredatorRepelHit? {
        val candidate = predators
            .filter { !it.isFleeing }
            .mapNotNull { pred ->
                val dist = hypot(pred.x - tapX, pred.y - tapY)
                if (dist <= hitRadiusNorm) pred to dist else null
            }
            .minByOrNull { it.second }
            ?.first ?: return null

        val fleeing = makeFleeing(candidate)
        val updated = predators.map { if (it.id == candidate.id) fleeing else it }
        return PredatorRepelHit(
            repelledPredator = fleeing,
            updatedPredators = updated
        )
    }

    /**
     * Nudges nearby incoming predators slightly outward when the player taps empty water nearby,
     * making near-miss water ripples feel responsive and fair (#20).
     */
    fun nudgePredatorsFromRipple(
        predators: List<PondPredator>,
        tapX: Float,
        tapY: Float,
        rippleRadiusNorm: Float = 0.24f,
        pushDistanceNorm: Float = 0.055f
    ): List<PondPredator> {
        return predators.map { pred ->
            if (pred.isFleeing) return@map pred
            val dx = pred.x - tapX
            val dy = pred.y - tapY
            val dist = hypot(dx, dy)
            if (dist in 0.001f..rippleRadiusNorm) {
                val strength = (1f - dist / rippleRadiusNorm) * pushDistanceNorm
                pred.copy(
                    x = (pred.x + (dx / dist) * strength).coerceIn(-0.08f, 1.08f),
                    y = (pred.y + (dy / dist) * strength).coerceIn(-0.08f, 1.08f)
                )
            } else {
                pred
            }
        }
    }

    fun streakBonusGoldFor(bestStreak: Int): Int = when {
        bestStreak >= 8 -> 6
        bestStreak >= 5 -> 4
        bestStreak >= 3 -> 2
        else -> 0
    }

    fun makeAllPredatorsFlee(predators: List<PondPredator>): List<PondPredator> =
        predators.map { if (it.isFleeing) it else makeFleeing(it) }

    fun calculateResult(
        eggs: List<FrogspawnEgg>,
        predatorsRepelled: Int,
        bestRepelStreak: Int = 0
    ): FrogspawnDefenceResult {
        val surviving = eggs.filter { it.isAlive }
        val byType = FrogspawnType.entries.associateWith { type ->
            surviving.count { it.type == type }
        }.filterValues { it > 0 }
        val baseGold = surviving.sumOf { it.type.goldValue }
        val safeStreak = bestRepelStreak.coerceAtLeast(0)
        val bonusGold = streakBonusGoldFor(safeStreak)
        return FrogspawnDefenceResult(
            totalGold = baseGold + bonusGold,
            survivingEggs = surviving.size,
            totalEggs = eggs.size,
            predatorsRepelled = predatorsRepelled.coerceAtLeast(0),
            survivingByType = byType,
            bestRepelStreak = safeStreak,
            streakBonusGold = bonusGold
        )
    }

    private fun makeFleeing(predator: PondPredator): PondPredator {
        val outAngle = atan2(predator.y - CENTER_Y, predator.x - CENTER_X)
        val fleeSpeed = predator.type.fleeSpeedPerSec
        return predator.copy(
            isFleeing = true,
            angleRad = outAngle,
            vx = cos(outAngle) * fleeSpeed,
            vy = sin(outAngle) * fleeSpeed
        )
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}
