package com.example.domain.gamification

import kotlin.math.abs
import kotlin.random.Random

enum class RiverRowKind {
    START_BANK,
    CALM_PADS,
    DRIFTING_PADS,
    RAPID_PADS
}

enum class LeapPadKind(
    val halfWidthFrac: Float,
    val starValue: Int,
    val label: String
) {
    CLASSIC(halfWidthFrac = 0.088f, starValue = 2, label = "Lily Pad"),
    FRAGILE(halfWidthFrac = 0.082f, starValue = 3, label = "Cracked Pad"),
    MUSHROOM(halfWidthFrac = 0.082f, starValue = 4, label = "Bouncy Shroom")
}

data class LeapPad(
    val id: Int,
    val kind: LeapPadKind,
    val x: Float,                  // 0..1 horizontal center
    val halfWidthFrac: Float = kind.halfWidthFrac,
    val hasDragonfly: Boolean = false,
    val dragonflyCollected: Boolean = false,
    val flowerSeed: Int = 0,
    val crackTimerSec: Float = 0f  // Counts up while standing on FRAGILE pad
)

data class RiverRow(
    val rowIndex: Int,             // 0 = south bank, 1, 2, 3... heading UP
    val kind: RiverRowKind,
    val flowSpeedPerSec: Float,    // + right, - left (0 for stationary bank/calm)
    val pads: List<LeapPad>
)

sealed interface RowJumpOutcome {
    data class Landed(
        val row: RiverRow,
        val pad: LeapPad,
        val starsGained: Int,
        val caughtDragonfly: Boolean,
        val isMushroomSuperBounce: Boolean,
        val isPerfectCenter: Boolean
    ) : RowJumpOutcome

    data object Splashed : RowJumpOutcome
}

data class LilyPadLeapResult(
    val totalStars: Int,
    val padsLanded: Int,
    val dragonfliesCaught: Int,
    val bestCombo: Int,
    val splashedOut: Boolean = false
)

object LilyPadLeapEngine {

    const val ROUND_DURATION_SECONDS = 32f
    const val MAX_STAR_REWARD_CAP = 75
    const val INITIAL_LIVES = 1
    const val DRAGONFLY_BONUS_STARS = 3
    const val FRAGILE_SINK_TIME_SEC = 0.95f
    const val MUSHROOM_SQUISH_DELAY_SEC = 0.14f

    /**
     * Generates a horizontal river row for [rowIndex] strictly using lily pads
     * (classic, cracked fragile, and occasional bouncy mushrooms) with brisk Easy → Hard scaling:
     * - Row 0: Wide mossy south bank
     * - Rows 1..2: Stationary classic lily pads (fast warm-up)
     * - Rows 3..6: Drifting alternating lily pads getting noticeably faster each row
     * - Rows 7+: Fast alternating rapid currents with narrower pads, fewer pads, cracked pads & mushrooms
     */
    fun generateRow(
        rowIndex: Int,
        nextPadId: () -> Int,
        rng: Random = Random.Default
    ): RiverRow {
        if (rowIndex <= 0) {
            return RiverRow(
                rowIndex = 0,
                kind = RiverRowKind.START_BANK,
                flowSpeedPerSec = 0f,
                pads = listOf(
                    LeapPad(
                        id = nextPadId(),
                        kind = LeapPadKind.CLASSIC,
                        x = 0.50f,
                        halfWidthFrac = 0.55f
                    )
                )
            )
        }

        val direction = if (rowIndex % 2 == 0) 1f else -1f

        if (rowIndex <= 2) {
            // Brief 2-row calm intro with clear water gaps between 3 lily pads
            val xs = if (rowIndex == 1) listOf(0.22f, 0.50f, 0.78f) else listOf(0.28f, 0.72f)
            val dragonIdx = if (rowIndex == 2) rng.nextInt(xs.size) else -1
            val pads = xs.mapIndexed { idx, px ->
                LeapPad(
                    id = nextPadId(),
                    kind = LeapPadKind.CLASSIC,
                    x = px,
                    halfWidthFrac = 0.095f,
                    hasDragonfly = idx == dragonIdx,
                    flowerSeed = rng.nextInt(100)
                )
            }
            return RiverRow(
                rowIndex = rowIndex,
                kind = RiverRowKind.CALM_PADS,
                flowSpeedPerSec = 0f,
                pads = pads
            )
        }

        val isRapid = rowIndex >= 7
        val speed = if (!isRapid) {
            val ramp = (rowIndex - 3).coerceIn(0, 3) / 3f
            direction * (0.085f + ramp * 0.070f)
        } else {
            val ramp = ((rowIndex - 7).coerceAtLeast(0) / 10f).coerceIn(0f, 1f)
            direction * (0.175f + ramp * 0.130f)
        }

        val padCount = when {
            rowIndex <= 5 -> 3
            rowIndex <= 9 -> if (rng.nextFloat() < 0.55f) 2 else 3
            else -> 2
        }

        val spacing = 1.16f / padCount
        val startOffset = rng.nextFloat() * 0.24f
        val mushroomSlot = if (rowIndex >= 4 && rowIndex % 2 == 1 && rng.nextFloat() < 0.28f) {
            rng.nextInt(padCount)
        } else -1
        val fragileSlot = if (isRapid && rng.nextFloat() < 0.42f) {
            (0 until padCount).filter { it != mushroomSlot }.randomOrNull(rng) ?: -1
        } else -1
        val dragonflySlot = if (rng.nextFloat() < 0.36f) rng.nextInt(padCount) else -1

        val widthTrim = ((rowIndex - 3).coerceAtLeast(0) / 14f).coerceIn(0f, 1f) * 0.018f
        val pads = (0 until padCount).map { i ->
            val kind = when {
                i == mushroomSlot -> LeapPadKind.MUSHROOM
                i == fragileSlot -> LeapPadKind.FRAGILE
                else -> LeapPadKind.CLASSIC
            }
            LeapPad(
                id = nextPadId(),
                kind = kind,
                x = ((startOffset + i * spacing) % 1.16f) - 0.08f,
                halfWidthFrac = (kind.halfWidthFrac - widthTrim).coerceAtLeast(0.066f),
                hasDragonfly = i == dragonflySlot,
                flowerSeed = rng.nextInt(100)
            )
        }

        return RiverRow(
            rowIndex = rowIndex,
            kind = if (isRapid) RiverRowKind.RAPID_PADS else RiverRowKind.DRIFTING_PADS,
            flowSpeedPerSec = speed,
            pads = pads
        )
    }

    /**
     * Advances horizontally drifting rows by [dtSec] and wraps pads smoothly across riverbanks.
     */
    fun stepRows(rows: List<RiverRow>, dtSec: Float): List<RiverRow> {
        val dt = dtSec.coerceIn(0f, 0.05f)
        return rows.map { row ->
            if (row.flowSpeedPerSec == 0f) {
                row
            } else {
                val dx = row.flowSpeedPerSec * dt
                val updatedPads = row.pads.map { pad ->
                    var nx = pad.x + dx
                    if (row.flowSpeedPerSec > 0f && nx - pad.halfWidthFrac > 1.10f) {
                        nx -= 1.20f + pad.halfWidthFrac * 2f
                    } else if (row.flowSpeedPerSec < 0f && nx + pad.halfWidthFrac < -0.10f) {
                        nx += 1.20f + pad.halfWidthFrac * 2f
                    }
                    pad.copy(x = nx)
                }
                row.copy(pads = updatedPads)
            }
        }
    }

    /**
     * Honest lily-pad collision check — no giant invisible margin so tapping open water splashes!
     */
    fun evaluateLanding(
        targetX: Float,
        targetRow: RiverRow,
        currentCombo: Int
    ): RowJumpOutcome {
        val forgivingPadMargin = when {
            targetRow.rowIndex <= 2 -> 0.012f
            targetRow.rowIndex <= 6 -> 0.008f
            else -> 0.004f
        }
        val hitPad = targetRow.pads
            .minByOrNull { abs(it.x - targetX) }
            ?.takeIf { abs(it.x - targetX) <= it.halfWidthFrac + forgivingPadMargin }
            ?: return RowJumpOutcome.Splashed

        val isPerfect = targetRow.kind != RiverRowKind.START_BANK &&
            abs(hitPad.x - targetX) <= hitPad.halfWidthFrac * 0.40f
        val caughtDragonfly = hitPad.hasDragonfly && !hitPad.dragonflyCollected
        val comboBonus = if (currentCombo >= 3) 1 else 0
        val stars = hitPad.kind.starValue +
            (if (caughtDragonfly) DRAGONFLY_BONUS_STARS else 0) +
            (if (isPerfect) 1 else 0) +
            comboBonus

        return RowJumpOutcome.Landed(
            row = targetRow,
            pad = hitPad,
            starsGained = stars,
            caughtDragonfly = caughtDragonfly,
            isMushroomSuperBounce = hitPad.kind == LeapPadKind.MUSHROOM,
            isPerfectCenter = isPerfect
        )
    }

    /**
     * Picks the cleanest destination pad for a bouncy mushroom launch:
     * prefers an on-screen classic lily pad closest to [fromX] so the frog never chain-bounces
     * weirdly or warps off-screen.
     */
    fun pickMushroomLandingPad(targetRow: RiverRow, fromX: Float): LeapPad? {
        val onScreen = targetRow.pads.filter { it.x in 0.14f..0.86f }
        val pool = onScreen.ifEmpty { targetRow.pads }
        return pool
            .filter { it.kind == LeapPadKind.CLASSIC }
            .minByOrNull { abs(it.x - fromX) }
            ?: pool.minByOrNull { abs(it.x - fromX) }
    }

    fun calculateResult(
        rawStars: Int,
        padsLanded: Int,
        dragonfliesCaught: Int,
        bestCombo: Int,
        splashedOut: Boolean
    ): LilyPadLeapResult = LilyPadLeapResult(
        totalStars = rawStars.coerceIn(0, MAX_STAR_REWARD_CAP),
        padsLanded = padsLanded.coerceAtLeast(0),
        dragonfliesCaught = dragonfliesCaught.coerceAtLeast(0),
        bestCombo = bestCombo.coerceAtLeast(0),
        splashedOut = splashedOut
    )
}
