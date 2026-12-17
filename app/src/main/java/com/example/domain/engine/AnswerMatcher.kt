package com.example.domain.engine

import kotlin.math.abs

/**
 * Pure answer normalization, numeric/text matching, and keypad auto-submit rules.
 */
object AnswerMatcher {
    private val WHITESPACE_REGEX = Regex("\\s+")

    fun normalize(raw: String): String =
        raw.trim()
            .replace('’', '\'')
            .replace('‘', '\'')
            .replace(WHITESPACE_REGEX, " ")

    fun answersMatch(submitted: String, expected: String, caseSensitive: Boolean = false): Boolean {
        val cleanSub = normalize(submitted)
        val cleanExp = normalize(expected)
        if (if (caseSensitive) cleanSub == cleanExp else cleanSub.equals(cleanExp, ignoreCase = true)) {
            return true
        }
        val numSub = cleanSub.toDoubleOrNull()
        val numExp = cleanExp.toDoubleOrNull()
        if (numSub != null && numExp != null) {
            return abs(numSub - numExp) < 0.0001
        }
        return false
    }

    /**
     * Determines whether a keypad entry should auto-submit immediately.
     * Prevents premature evaluation while the child is mid-decimal (e.g., "0." or "3.").
     */
    fun shouldAutoSubmitKeypad(input: String, expectedAnswer: String): Boolean {
        if (input.isEmpty() || input.endsWith(".") || input == "-") return false
        val expectedLength = expectedAnswer.trim().length
        return answersMatch(input, expectedAnswer) || input.length >= expectedLength
    }
}
