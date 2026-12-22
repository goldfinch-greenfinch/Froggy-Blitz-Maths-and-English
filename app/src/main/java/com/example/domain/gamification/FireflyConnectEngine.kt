package com.example.domain.gamification

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Distinct glowing twilight firefly types for the instant-action Firefly Chain game.
 * (No Simon-Says memory sequence — completely distinct from Croak Chorus!)
 */
enum class FireflyKind(
    val colorHex: Long,
    val glowHex: Long,
    val label: String,
    val isHazard: Boolean = false,
    val isWild: Boolean = false
) {
    GOLD(0xFFFFD54F, 0xFFFFF59D, "Gold"),
    MINT(0xFF4DD0A7, 0xFFA7FFEB, "Mint"),
    ROSE(0xFFFF7EB3, 0xFFFFC1E3, "Rose"),
    RAINBOW(0xFFFFFFFF, 0xFF80D8FF, "Wild", isWild = true),
    STORM_GNAT(0xFF5E35B1, 0xFFD500F9, "Gnat", isHazard = true)
}

data class SwarmFirefly(
    val id: Int,
    val kind: FireflyKind,
    val x: Float,              // 0.08..0.92
    val y: Float,              // 0.14..0.86
    val vx: Float,
    val vy: Float,
    val radiusFrac: Float = 0.068f,
    val wingPhase: Float = 0f,
    val spawnProgress: Float = 1f // 0..1 smooth fade/scale-in from pond edges
)

data class FireflyChainOutcome(
    val accepted: Boolean,
    val starsAwarded: Int,
    val isHazardHit: Boolean
)

data class FireflyConnectResult(
    val totalStars: Int,
    val constellationsCleared: Int,   // Number of chains captured!
    val longestPath: Int,             // Longest single chain swept!
    val totalLinksMade: Int           // Total fireflies caught!
)

object FireflyConnectEngine {

    const val ROUND_DURATION_SECONDS = 28f
    const val MAX_STAR_REWARD_CAP = 70
    const val MIN_CHAIN_LENGTH = 2

    /**
     * Progressive difficulty helpers across the 28-second twilight swarm:
     * - Early (0..10s): Calm 2 colours (GOLD, MINT), zero gnats, gentle drift.
     * - Mid (10..19s): Adds ROSE (3rd colour) + 1 storm gnat (announced with a wave banner!).
     * - Late (19..28s): Faster breeze, up to 3 storm gnats, and steady Rainbow wildcards.
     */
    fun activeColorKinds(elapsedSec: Float): List<FireflyKind> = when {
        elapsedSec < 10f -> listOf(FireflyKind.GOLD, FireflyKind.MINT)
        else -> listOf(FireflyKind.GOLD, FireflyKind.MINT, FireflyKind.ROSE)
    }

    fun targetSwarmSize(elapsedSec: Float): Int = when {
        elapsedSec < 10f -> 8
        elapsedSec < 19f -> 10
        else -> 11
    }

    fun targetGnatCount(elapsedSec: Float): Int = when {
        elapsedSec < 10f -> 0
        elapsedSec < 19f -> 1
        elapsedSec < 24f -> 2
        else -> 3
    }

    fun speedMultiplierForElapsed(elapsedSec: Float): Float {
        val t = (elapsedSec / ROUND_DURATION_SECONDS).coerceIn(0f, 1f)
        return 1.0f + t * 0.90f
    }

    /**
     * Picks the rarest currently-active colour so matching a pair always keeps the board
     * balanced and playable instead of flooding random colours after every catch!
     */
    fun pickBalancedReplacementKind(
        currentSwarm: List<SwarmFirefly>,
        elapsedSec: Float,
        rng: Random = Random.Default
    ): FireflyKind {
        val activeKinds = activeColorKinds(elapsedSec)
        val hasWild = currentSwarm.any { it.kind.isWild }
        if (!hasWild && elapsedSec >= 8f && rng.nextFloat() < 0.14f) {
            return FireflyKind.RAINBOW
        }
        val counts = activeKinds.associateWith { kind -> currentSwarm.count { it.kind == kind } }
        val minCount = counts.values.minOrNull() ?: 0
        val rarest = counts.filterValues { it == minCount }.keys.toList()
        return rarest[rng.nextInt(rarest.size)]
    }

    fun createInitialSwarm(nextId: () -> Int, rng: Random = Random.Default): List<SwarmFirefly> {
        val list = mutableListOf<SwarmFirefly>()
        // Guarantee balanced matching clusters right from the very first frame!
        repeat(4) { list.add(spawnFirefly(nextId(), FireflyKind.GOLD, elapsedSec = 0f, fromEdge = false, rng = rng)) }
        repeat(4) { list.add(spawnFirefly(nextId(), FireflyKind.MINT, elapsedSec = 0f, fromEdge = false, rng = rng)) }
        return list
    }

    fun spawnFirefly(
        id: Int,
        forcedKind: FireflyKind? = null,
        elapsedSec: Float,
        fromEdge: Boolean = true,
        rng: Random = Random.Default
    ): SwarmFirefly {
        val kinds = activeColorKinds(elapsedSec)
        val kind = forcedKind ?: kinds[rng.nextInt(kinds.size)]
        val speedScale = if (kind.isHazard) 0.135f else 0.082f
        val mult = speedMultiplierForElapsed(elapsedSec)

        // Replacements glide calmly inward from the pond edges so they never pop mid-screen!
        val sx: Float
        val sy: Float
        val angle: Float
        if (fromEdge) {
            when (rng.nextInt(4)) {
                0 -> { // left edge moving right
                    sx = 0.09f
                    sy = 0.20f + rng.nextFloat() * 0.60f
                    angle = (rng.nextFloat() - 0.5f) * 1.1f
                }
                1 -> { // right edge moving left
                    sx = 0.91f
                    sy = 0.20f + rng.nextFloat() * 0.60f
                    angle = Math.PI.toFloat() + (rng.nextFloat() - 0.5f) * 1.1f
                }
                2 -> { // top edge moving down
                    sx = 0.18f + rng.nextFloat() * 0.64f
                    sy = 0.16f
                    angle = (Math.PI.toFloat() / 2f) + (rng.nextFloat() - 0.5f) * 1.1f
                }
                else -> { // bottom edge moving up
                    sx = 0.18f + rng.nextFloat() * 0.64f
                    sy = 0.84f
                    angle = -(Math.PI.toFloat() / 2f) + (rng.nextFloat() - 0.5f) * 1.1f
                }
            }
        } else {
            sx = 0.14f + rng.nextFloat() * 0.72f
            sy = 0.18f + rng.nextFloat() * 0.64f
            angle = rng.nextFloat() * 6.28318f
        }

        return SwarmFirefly(
            id = id,
            kind = kind,
            x = sx,
            y = sy,
            vx = cos(angle) * speedScale * mult,
            vy = sin(angle) * speedScale * mult,
            radiusFrac = if (kind.isHazard) 0.056f else if (elapsedSec < 10f) 0.072f else 0.064f,
            wingPhase = rng.nextFloat() * 6.28318f,
            spawnProgress = if (fromEdge) 0f else 1f
        )
    }

    /**
     * Advances drifting fireflies & storm gnats smoothly, bouncing gently off twilight pond edges.
     */
    fun stepSwarm(swarm: List<SwarmFirefly>, dtSec: Float): List<SwarmFirefly> {
        val dt = dtSec.coerceIn(0f, 0.05f)
        return swarm.map { f ->
            var nx = f.x + f.vx * dt
            var ny = f.y + f.vy * dt
            var nvx = f.vx
            var nvy = f.vy
            if (nx < 0.08f) {
                nx = 0.08f
                nvx = abs(nvx)
            } else if (nx > 0.92f) {
                nx = 0.92f
                nvx = -abs(nvx)
            }
            if (ny < 0.14f) {
                ny = 0.14f
                nvy = abs(nvy)
            } else if (ny > 0.86f) {
                ny = 0.86f
                nvy = -abs(nvy)
            }
            f.copy(
                x = nx,
                y = ny,
                vx = nvx,
                vy = nvy,
                wingPhase = f.wingPhase + dt * 11f,
                spawnProgress = (f.spawnProgress + dt * 2.4f).coerceAtMost(1f)
            )
        }
    }

    /**
     * Checks whether [candidate] can legally extend the active dragged chain [selected].
     * Wild prism fireflies match ANY colour! Storm Gnats are always rejected as hazards.
     */
    fun canAddToChain(
        selected: List<SwarmFirefly>,
        candidate: SwarmFirefly
    ): Boolean {
        if (candidate.kind.isHazard) return false
        if (selected.any { it.id == candidate.id }) return false
        if (selected.isEmpty()) return true
        val activeColor = selected.firstOrNull { !it.kind.isWild }?.kind
        return activeColor == null || candidate.kind.isWild || candidate.kind == activeColor
    }

    /**
     * Evaluates releasing a swept chain of fireflies into the frog's glass lantern!
     */
    fun starsForChain(chainLength: Int, includesRainbow: Boolean): Int {
        if (chainLength < MIN_CHAIN_LENGTH) return 0
        val base = when (chainLength) {
            2 -> 3
            3 -> 6
            4 -> 10
            5 -> 15
            else -> 15 + (chainLength - 5) * 4
        }
        return base + if (includesRainbow) 2 else 0
    }

    fun evaluateChainRelease(selected: List<SwarmFirefly>): FireflyChainOutcome {
        if (selected.any { it.kind.isHazard }) {
            return FireflyChainOutcome(accepted = false, starsAwarded = 0, isHazardHit = true)
        }
        if (selected.size < MIN_CHAIN_LENGTH) {
            return FireflyChainOutcome(accepted = false, starsAwarded = 0, isHazardHit = false)
        }
        val stars = starsForChain(
            chainLength = selected.size,
            includesRainbow = selected.any { it.kind.isWild }
        )
        return FireflyChainOutcome(accepted = true, starsAwarded = stars, isHazardHit = false)
    }

    fun calculateResult(
        rawStars: Int,
        chainsCleared: Int,
        longestChain: Int,
        totalCaught: Int
    ): FireflyConnectResult = FireflyConnectResult(
        totalStars = rawStars.coerceIn(0, MAX_STAR_REWARD_CAP),
        constellationsCleared = chainsCleared.coerceAtLeast(0),
        longestPath = longestChain.coerceAtLeast(0),
        totalLinksMade = totalCaught.coerceAtLeast(0)
    )
}
