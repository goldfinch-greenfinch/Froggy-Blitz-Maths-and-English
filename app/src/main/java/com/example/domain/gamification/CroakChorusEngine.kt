package com.example.domain.gamification

import kotlin.random.Random

/**
 * The 4 singing amphibians around the twilight firefly pond in the Croak Chorus mini-game.
 * Each frog has a distinct colour, silhouette, note label, and musical croak pitch.
 */
enum class ChorusFrogPad(
    val padIndex: Int,
    val frogName: String,
    val noteLabel: String,
    val baseColorHex: Long,
    val glowColorHex: Long,
    val bellyColorHex: Long,
    val pitchHz: Double
) {
    EMERALD_TREE(
        padIndex = 0,
        frogName = "Emerald",
        noteLabel = "Do",
        baseColorHex = 0xFF169859,
        glowColorHex = 0xFF7CF7B5,
        bellyColorHex = 0xFFD9F7E8,
        pitchHz = 392.0 // G4
    ),
    SUNNY_TOAD(
        padIndex = 1,
        frogName = "Sunny",
        noteLabel = "Re",
        baseColorHex = 0xFFE59A00,
        glowColorHex = 0xFFFFE57F,
        bellyColorHex = 0xFFFFF5D6,
        pitchHz = 493.88 // B4
    ),
    SKY_GLASS(
        padIndex = 2,
        frogName = "Sky",
        noteLabel = "Mi",
        baseColorHex = 0xFF1C8CD1,
        glowColorHex = 0xFF8BE2FF,
        bellyColorHex = 0xFFDCF5FF,
        pitchHz = 587.33 // D5
    ),
    BERRY_DART(
        padIndex = 3,
        frogName = "Berry",
        noteLabel = "So",
        baseColorHex = 0xFF8A4FD6,
        glowColorHex = 0xFFD4B5FF,
        bellyColorHex = 0xFFF2E8FF,
        pitchHz = 783.99 // G5
    );

    companion object {
        fun fromIndex(index: Int): ChorusFrogPad =
            entries[index.coerceIn(0, entries.lastIndex)]
    }
}

sealed interface ChorusTapOutcome {
    data class CorrectStep(val nextInputIndex: Int) : ChorusTapOutcome
    data class RoundCleared(
        val roundNumber: Int,
        val starsAwardedThisRound: Int,
        val totalStarsSoFar: Int
    ) : ChorusTapOutcome
    data class WrongPad(
        val expectedPadIndex: Int,
        val tappedPadIndex: Int
    ) : ChorusTapOutcome
}

data class CroakChorusResult(
    val totalStars: Int,
    val roundsCleared: Int,
    val longestPattern: Int,
    val totalCorrectNotes: Int
)

object CroakChorusEngine {

    const val INITIAL_SEQUENCE_LENGTH = 2
    const val MAX_STAR_REWARD_CAP = 60
    const val BASE_STEP_DELAY_MS = 580L
    const val MIN_STEP_DELAY_MS = 260L

    /**
     * Generates the starting musical frog pattern (2 croaks so even younger kids score right away).
     */
    fun createInitialSequence(rng: Random = Random.Default): List<Int> {
        val first = rng.nextInt(ChorusFrogPad.entries.size)
        // Prefer a distinct second frog so the opening melody feels lively
        val secondChoices = ChorusFrogPad.entries.indices.filter { it != first }
        val second = secondChoices[rng.nextInt(secondChoices.size)]
        return listOf(first, second)
    }

    /**
     * Extends the chorus sequence by 1 new frog croak for the next round.
     */
    fun appendNextStep(
        currentSequence: List<Int>,
        rng: Random = Random.Default
    ): List<Int> {
        val next = rng.nextInt(ChorusFrogPad.entries.size)
        return currentSequence + next
    }

    /**
     * Stars awarded for clearing [roundNumber] (1-indexed: Round 1 -> +3★, Round 2 -> +5★,
     * Round 3 -> +7★, Round 4 -> +9★, Round 5 -> +11★, Round 6+ -> +12★).
     */
    fun starsForRoundCleared(roundNumber: Int): Int = when {
        roundNumber <= 0 -> 0
        roundNumber == 1 -> 3
        roundNumber == 2 -> 5
        roundNumber == 3 -> 7
        roundNumber == 4 -> 9
        roundNumber == 5 -> 11
        else -> 12
    }

    /**
     * Playback beat duration progressively speeds up each round (580ms → 260ms)
     * so longer melodies feel snappier and more challenging!
     */
    fun playbackStepDelayMs(roundNumber: Int): Long =
        (BASE_STEP_DELAY_MS - ((roundNumber - 1).coerceAtLeast(0) * 50L)).coerceAtLeast(MIN_STEP_DELAY_MS)

    fun tempoMultiplierForRound(roundNumber: Int): Float =
        BASE_STEP_DELAY_MS.toFloat() / playbackStepDelayMs(roundNumber).toFloat()

    /**
     * Evaluates a single frog pad tap during the player's repeat turn.
     */
    fun evaluateTap(
        sequence: List<Int>,
        currentInputIndex: Int,
        tappedPadIndex: Int,
        roundsClearedSoFar: Int,
        starsEarnedSoFar: Int
    ): ChorusTapOutcome {
        if (sequence.isEmpty() || currentInputIndex !in sequence.indices) {
            return ChorusTapOutcome.WrongPad(expectedPadIndex = 0, tappedPadIndex = tappedPadIndex)
        }
        val expected = sequence[currentInputIndex]
        if (tappedPadIndex != expected) {
            return ChorusTapOutcome.WrongPad(
                expectedPadIndex = expected,
                tappedPadIndex = tappedPadIndex
            )
        }

        val nextIndex = currentInputIndex + 1
        if (nextIndex >= sequence.size) {
            val newRound = roundsClearedSoFar + 1
            val rawBonus = starsForRoundCleared(newRound)
            val cappedTotal = (starsEarnedSoFar + rawBonus).coerceAtMost(MAX_STAR_REWARD_CAP)
            val actualAwarded = (cappedTotal - starsEarnedSoFar).coerceAtLeast(0)
            return ChorusTapOutcome.RoundCleared(
                roundNumber = newRound,
                starsAwardedThisRound = actualAwarded,
                totalStarsSoFar = cappedTotal
            )
        }
        return ChorusTapOutcome.CorrectStep(nextInputIndex = nextIndex)
    }

    fun calculateResult(
        totalStars: Int,
        roundsCleared: Int,
        totalCorrectNotes: Int
    ): CroakChorusResult {
        val safeRounds = roundsCleared.coerceAtLeast(0)
        val longestPattern = if (safeRounds == 0) 0 else INITIAL_SEQUENCE_LENGTH + safeRounds - 1
        return CroakChorusResult(
            totalStars = totalStars.coerceIn(0, MAX_STAR_REWARD_CAP),
            roundsCleared = safeRounds,
            longestPattern = longestPattern,
            totalCorrectNotes = totalCorrectNotes.coerceAtLeast(0)
        )
    }
}
