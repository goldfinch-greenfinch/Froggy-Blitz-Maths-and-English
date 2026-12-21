package com.example.domain.gamification

import kotlin.math.abs
import kotlin.random.Random

/**
 * Items drifting down the 3-lane pond stream during the Tadpole Dash mini-game.
 * Collect glowing pond treasures for Stars and dodge mossy logs!
 */
enum class StreamObjectType(
    val displayName: String,
    val shortName: String,
    val starValue: Int,
    val isHazard: Boolean,
    val spawnWeight: Int,
    val isShieldPickup: Boolean = false,
    val isBoostPickup: Boolean = false
) {
    DEWDROP_PEARL(
        displayName = "Dewdrop Pearl",
        shortName = "Pearl",
        starValue = 2,
        isHazard = false,
        spawnWeight = 34
    ),
    LOTUS_BLOOM(
        displayName = "Lotus Bloom",
        shortName = "Lotus",
        starValue = 3,
        isHazard = false,
        spawnWeight = 22
    ),
    DRAGONFLY_GEM(
        displayName = "Dragonfly Gem",
        shortName = "Gem",
        starValue = 6,
        isHazard = false,
        spawnWeight = 12
    ),
    BUBBLE_SHIELD(
        displayName = "Bubble Shield",
        shortName = "Shield",
        starValue = 3,
        isHazard = false,
        spawnWeight = 7,
        isShieldPickup = true
    ),
    LILY_BOOST(
        displayName = "Lily Whirlpool",
        shortName = "Boost",
        starValue = 4,
        isHazard = false,
        spawnWeight = 6,
        isBoostPickup = true
    ),
    MOSSY_LOG(
        displayName = "Mossy Log",
        shortName = "Log",
        starValue = 0,
        isHazard = true,
        spawnWeight = 32
    )
}

/**
 * A single drifting treasure or obstacle in one of 3 river lanes (0 = Left, 1 = Centre, 2 = Right).
 * `y` runs from -0.08 (top spawn) to 1.12 (exited bottom); the tadpole swims at `TADPOLE_Y = 0.80f`.
 */
data class StreamObject(
    val id: Int,
    val type: StreamObjectType,
    val lane: Int,
    val y: Float,
    val wobblePhase: Float = 0f
)

data class TadpoleStepOutcome(
    val objects: List<StreamObject>,
    val collected: List<StreamObject>,
    val hitHazard: Boolean,
    val hazardsDodged: Int,
    val absorbedByShield: Boolean = false
)

data class TadpoleDashResult(
    val totalStars: Int,
    val gemsCollected: Int,
    val hazardsDodged: Int,
    val hitsTaken: Int,
    val bestCombo: Int,
    val collectedByType: Map<StreamObjectType, Int>,
    val comboBonusStars: Int = 0,
    val cleanRunBonusStars: Int = 0,
    val comboMultiplierBonusStars: Int = 0
)

object TadpoleDashEngine {

    const val ROUND_DURATION_SECONDS = 14f
    const val LANE_COUNT = 3
    const val TADPOLE_Y = 0.80f
    const val HIT_WINDOW_Y = 0.085f
    const val INVULNERABLE_DURATION_SEC = 0.95f
    const val SHIELD_DURATION_SEC = 4.5f
    const val BOOST_DURATION_SEC = 2.6f
    const val CLEAN_RUN_BONUS_STARS = 6
    const val MAX_ACTIVE_OBJECTS = 14
    const val BASE_STREAM_SPEED = 0.44f
    const val MAX_STREAM_SPEED = 0.96f

    fun laneCenterX(lane: Int): Float = when (lane.coerceIn(0, LANE_COUNT - 1)) {
        0 -> 0.19f
        1 -> 0.50f
        else -> 0.81f
    }

    fun laneForTapX(normX: Float): Int = when {
        normX < 0.34f -> 0
        normX < 0.66f -> 1
        else -> 2
    }

    /**
     * Progressive stream acceleration across the round timer (0.44 → 0.96, ~2.18× by finale)
     * so dodging mossy logs gets noticeably faster and more thrilling!
     */
    fun streamSpeedForElapsed(elapsedSec: Float): Float {
        val progress = (elapsedSec / ROUND_DURATION_SECONDS).coerceIn(0f, 1f)
        val curved = 0.35f * progress + 0.65f * progress * progress
        return lerp(BASE_STREAM_SPEED, MAX_STREAM_SPEED, curved)
    }

    fun speedMultiplierForElapsed(elapsedSec: Float): Float =
        streamSpeedForElapsed(elapsedSec) / BASE_STREAM_SPEED

    fun spawnIntervalForElapsed(elapsedSec: Float): Float {
        val progress = (elapsedSec / ROUND_DURATION_SECONDS).coerceIn(0f, 1f)
        return lerp(0.56f, 0.24f, progress)
    }

    fun rollObjectType(rng: Random = Random.Default): StreamObjectType {
        val total = StreamObjectType.entries.sumOf { it.spawnWeight }
        var roll = rng.nextInt(total)
        for (type in StreamObjectType.entries) {
            if (roll < type.spawnWeight) return type
            roll -= type.spawnWeight
        }
        return StreamObjectType.DEWDROP_PEARL
    }

    /**
     * Spawns a new stream object at the top of the river, guaranteeing that all 3 lanes
     * are NEVER simultaneously blocked by hazards at the same row.
     */
    fun spawnStreamObject(
        id: Int,
        existingObjects: List<StreamObject>,
        rng: Random = Random.Default
    ): StreamObject {
        val topBand = existingObjects.filter { it.y < 0.22f }
        val occupiedTopLanes = topBand.map { it.lane }.toSet()
        val hazardTopLanes = topBand.filter { it.type.isHazard }.map { it.lane }.toSet()

        val candidateLanes = (0 until LANE_COUNT).filter { it !in occupiedTopLanes }
            .ifEmpty { (0 until LANE_COUNT).toList() }
        val lane = candidateLanes[rng.nextInt(candidateLanes.size)]

        var type = rollObjectType(rng)
        // Always leave at least one safe open lane!
        if (type.isHazard && hazardTopLanes.size >= LANE_COUNT - 1) {
            type = StreamObjectType.DEWDROP_PEARL
        }

        return StreamObject(
            id = id,
            type = type,
            lane = lane,
            y = -0.06f,
            wobblePhase = rng.nextFloat() * 6.283f
        )
    }

    fun createInitialObjects(
        startId: Int = 1,
        rng: Random = Random.Default
    ): List<StreamObject> {
        val firstTreasure = StreamObject(
            id = startId,
            type = StreamObjectType.DEWDROP_PEARL,
            lane = 1,
            y = 0.24f,
            wobblePhase = rng.nextFloat() * 6.283f
        )
        val sideGem = StreamObject(
            id = startId + 1,
            type = StreamObjectType.LOTUS_BLOOM,
            lane = if (rng.nextBoolean()) 0 else 2,
            y = 0.04f,
            wobblePhase = rng.nextFloat() * 6.283f
        )
        return listOf(firstTreasure, sideGem)
    }

    /**
     * Advances all stream objects downward by [dtSec], collecting treasures in the tadpole's lane
     * and checking hazard bonks (respecting [isInvulnerable]).
     */
    fun stepStream(
        objects: List<StreamObject>,
        tadpoleLane: Int,
        dtSec: Float,
        elapsedSec: Float,
        isInvulnerable: Boolean,
        hasShield: Boolean = false,
        speedBoostFactor: Float = 1f
    ): TadpoleStepOutcome {
        if (dtSec <= 0f) {
            return TadpoleStepOutcome(objects, emptyList(), hitHazard = false, hazardsDodged = 0)
        }
        val speed = streamSpeedForElapsed(elapsedSec) * speedBoostFactor.coerceAtLeast(1f)
        val remaining = ArrayList<StreamObject>(objects.size)
        val collected = mutableListOf<StreamObject>()
        var hitHazard = false
        var absorbedByShield = false
        var dodged = 0

        for (obj in objects) {
            val prevY = obj.y
            val nextY = prevY + speed * dtSec
            val nextPhase = obj.wobblePhase + dtSec * 5.2f

            val sameLane = obj.lane == tadpoleLane
            val inHitZone = abs(nextY - TADPOLE_Y) <= HIT_WINDOW_Y ||
                (prevY < TADPOLE_Y - HIT_WINDOW_Y && nextY > TADPOLE_Y + HIT_WINDOW_Y)

            if (sameLane && inHitZone) {
                if (obj.type.isHazard) {
                    if (hasShield && !isInvulnerable) {
                        absorbedByShield = true
                        dodged += 1
                    } else if (!isInvulnerable) {
                        hitHazard = true
                    }
                    // Consume the bonked log so it doesn't hit twice
                    continue
                } else {
                    collected.add(obj.copy(y = nextY, wobblePhase = nextPhase))
                    continue
                }
            }

            if (obj.type.isHazard && prevY <= TADPOLE_Y + HIT_WINDOW_Y && nextY > TADPOLE_Y + HIT_WINDOW_Y) {
                dodged += 1
            }

            if (nextY <= 1.12f) {
                remaining.add(obj.copy(y = nextY, wobblePhase = nextPhase))
            }
        }

        return TadpoleStepOutcome(
            objects = remaining,
            collected = collected,
            hitHazard = hitHazard,
            hazardsDodged = dodged,
            absorbedByShield = absorbedByShield
        )
    }

    fun comboMultiplierFor(combo: Int): Int = when {
        combo >= 9 -> 3
        combo >= 6 -> 2
        else -> 1
    }

    fun comboBonusStarsFor(combo: Int): Int = when {
        combo < 3 -> 0
        combo < 6 -> 2
        combo < 9 -> 4
        else -> 6
    }

    /**
     * Awards real combo-multiplied stars for each pickup (1× for combo 1–5, 2× for 6–8, 3× for 9+)
     * plus flat combo milestone bonus and an optional clean-run bonus when finishing with 0 hits.
     */
    fun earnedStarsForPickup(type: StreamObjectType, newCombo: Int): Int {
        if (type.isHazard) return 0
        return type.starValue * comboMultiplierFor(newCombo)
    }

    fun calculateResult(
        collectedByType: Map<StreamObjectType, Int>,
        hazardsDodged: Int,
        hitsTaken: Int,
        bestCombo: Int,
        comboBonusStars: Int = comboBonusStarsFor(bestCombo),
        comboMultiplierBonusStars: Int = 0,
        awardCleanRunBonus: Boolean = false
    ): TadpoleDashResult {
        val sanitized = StreamObjectType.entries
            .filter { !it.isHazard }
            .associateWith { (collectedByType[it] ?: 0).coerceAtLeast(0) }
        val totalCollected = sanitized.values.sum()
        val baseStars = sanitized.entries.sumOf { (type, count) -> type.starValue * count }
        val safeBonus = comboBonusStars.coerceAtLeast(0)
        val safeMultBonus = comboMultiplierBonusStars.coerceAtLeast(0)
        val safeHits = hitsTaken.coerceAtLeast(0)
        val safeDodged = hazardsDodged.coerceAtLeast(0)
        val cleanRunBonus = if (awardCleanRunBonus && safeHits == 0 && (totalCollected > 0 || safeDodged > 0)) {
            CLEAN_RUN_BONUS_STARS
        } else {
            0
        }
        return TadpoleDashResult(
            totalStars = baseStars + safeMultBonus + safeBonus + cleanRunBonus,
            gemsCollected = totalCollected,
            hazardsDodged = safeDodged,
            hitsTaken = safeHits,
            bestCombo = bestCombo.coerceAtLeast(0),
            collectedByType = sanitized.filterValues { it > 0 },
            comboBonusStars = safeBonus,
            cleanRunBonusStars = cleanRunBonus,
            comboMultiplierBonusStars = safeMultBonus
        )
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}
