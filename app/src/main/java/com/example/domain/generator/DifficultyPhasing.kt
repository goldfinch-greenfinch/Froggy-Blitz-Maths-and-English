package com.example.domain.generator

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Shared intra-level difficulty phasing utilities used across all 42 Maths and 40 English
 * question generators so every level progresses smoothly from foundational/accessible items
 * (low [targetScale], e.g. 0.15–0.35) through core practice (~0.50) to stretch challenges
 * (high [targetScale], e.g. 0.72–0.95).
 */
object DifficultyPhasing {

    data class PhasedPick<T>(
        val value: T,
        val scale: Double,
        val index: Int
    )

    /**
     * Picks an item from [orderedItems] (which MUST be sorted easiest -> hardest) using a
     * sliding difficulty window driven by [targetScale] (0.05..0.98).
     *
     * - Low scale (<= 0.35): stays strictly in the easiest ~45% of items (min 4 items).
     * - Mid scale (~0.50): broad overlapping middle band (~75–80%) for rich variety.
     * - High scale (>= 0.70): focuses on the hardest ~45% of items (min 4 items).
     *
     * Returns both the chosen item and a calibrated `relativeScale` reflecting its true
     * position in the progression.
     */
    fun <T> pickOrdered(
        orderedItems: List<T>,
        targetScale: Double,
        rng: Random,
        minWindowSize: Int = 4
    ): PhasedPick<T> {
        require(orderedItems.isNotEmpty()) { "orderedItems must not be empty" }
        val n = orderedItems.size
        if (n == 1) return PhasedPick(orderedItems[0], targetScale.coerceIn(0.10, 0.96), 0)

        val s = targetScale.coerceIn(0.05, 0.98)
        val last = n - 1
        val minSpan = (minWindowSize - 1).coerceAtMost(last)

        val (rawStart, rawEnd) = when {
            s < 0.36 -> {
                val endIdx = floor(last * 0.45).toInt().coerceAtLeast(minSpan).coerceAtMost(last)
                0 to endIdx
            }
            s < 0.68 -> {
                val startIdx = floor(last * 0.10).toInt().coerceIn(0, last)
                val endIdx = ceil(last * 0.90).toInt().coerceIn(startIdx, last)
                startIdx to endIdx
            }
            else -> {
                val startIdx = ceil(last * 0.55).toInt().coerceAtMost(last - minSpan).coerceAtLeast(0)
                startIdx to last
            }
        }

        val start = rawStart.coerceIn(0, last)
        val end = rawEnd.coerceIn(start, last)
        val idx = if (start == end) start else rng.nextInt(start, end + 1)
        val pos = idx.toDouble() / last.toDouble()
        val calibratedScale = (0.14 + pos * 0.74 + (s - 0.5) * 0.14).coerceIn(0.12, 0.96)
        return PhasedPick(orderedItems[idx], calibratedScale, idx)
    }

    /**
     * Picks an integer inside `[minVal, maxVal]` phased by [targetScale]:
     * lower scales prefer smaller numbers, higher scales prefer larger numbers,
     * while preserving enough spread in every band to avoid question repeats.
     */
    fun phasedInt(
        minVal: Int,
        maxVal: Int,
        targetScale: Double,
        rng: Random,
        minSpan: Int = 3
    ): Int {
        if (maxVal <= minVal) return minVal
        val total = maxVal - minVal
        val span = minSpan.coerceAtMost(total)
        val s = targetScale.coerceIn(0.05, 0.98)
        val (lo, hi) = when {
            s < 0.36 -> minVal to (minVal + (total * 0.45).roundToInt().coerceAtLeast(span)).coerceAtMost(maxVal)
            s < 0.68 -> (minVal + (total * 0.15).roundToInt()).coerceAtMost(maxVal - span) to
                (minVal + (total * 0.85).roundToInt()).coerceAtLeast(minVal + span).coerceAtMost(maxVal)
            else -> (maxVal - (total * 0.45).roundToInt().coerceAtLeast(span)).coerceAtLeast(minVal) to maxVal
        }
        return if (lo >= hi) lo else rng.nextInt(lo, hi + 1)
    }

    /**
     * Maps a normalized item complexity [fraction] (0.0 easiest .. 1.0 hardest) and [targetScale]
     * into a well-calibrated question `relativeScale` in `[0.12, 0.96]`.
     */
    fun calibratedScale(fraction: Double, targetScale: Double): Double {
        val f = fraction.coerceIn(0.0, 1.0)
        val s = targetScale.coerceIn(0.05, 0.98)
        return (0.16 + f * 0.68 + (s - 0.5) * 0.16).coerceIn(0.12, 0.96)
    }

    /**
     * Selects a tier index `0, 1, or 2` (Easy / Core / Stretch) cleanly phased by [targetScale],
     * with soft overlap at mid-scale so tests sampling around 0.50 exercise core and bridging tiers.
     */
    fun pickTier3(targetScale: Double, rng: Random): Int = when {
        targetScale < 0.34 -> 0
        targetScale < 0.66 -> {
            val roll = rng.nextDouble()
            when {
                roll < 0.25 -> 0
                roll < 0.78 -> 1
                else -> 2
            }
        }
        else -> if (rng.nextDouble() < 0.22) 1 else 2
    }

    /**
     * Selects a tier index `0` (Easy) or `1` (Stretch) cleanly phased by [targetScale],
     * with overlap around mid-scale so both sub-skills are covered near 0.50.
     */
    fun pickTier2(targetScale: Double, rng: Random): Int = when {
        targetScale < 0.36 -> 0
        targetScale < 0.66 -> if (rng.nextDouble() < 0.50) 0 else 1
        else -> 1
    }
}
