package com.example.domain.engine

import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion

data class QuestionHint(
    val tipText: String,
    val eliminatedChoiceIndices: Set<Int> = emptySet(),
    val revealedPrefix: String? = null
)

/**
 * Pure helper generating gentle, pre-mistake Frog Tips for any Maths or English question.
 */
object QuestionHintEngine {
    fun buildHint(question: MathQuestion): QuestionHint {
        val mode = question.inputMode
        val answer = question.correctAnswer.trim()

        // 1. Multiple-choice / Tap-word: eliminate up to half the wrong options (leaving 2 choices for 4-option Qs)
        if (mode == InputMode.MULTIPLE_CHOICE && question.choices.size >= 3) {
            val correctIdx = question.choices.indexOfFirst { it.equals(answer, ignoreCase = true) }
            val wrongIndices = question.choices.indices.filter { it != correctIdx }
            val eliminateCount = (wrongIndices.size - 1).coerceAtLeast(1).coerceAtMost(question.choices.size / 2)
            val eliminated = wrongIndices.take(eliminateCount).toSet()
            return QuestionHint(
                tipText = "Frog Tip: I hopped away $eliminateCount tricky choice${if (eliminateCount == 1) "" else "s"}!",
                eliminatedChoiceIndices = eliminated
            )
        }

        // 2. Number pad: reveal first digit (+ length)
        if (answer.isNotEmpty() && mode == InputMode.NUMBER_PAD) {
            val firstChar = if (answer.startsWith("-") && answer.length > 1) answer.take(2) else answer.take(1)
            val digitsLabel = if (answer.contains(".")) "decimal number" else "${answer.replace("-", "").length} digit${if (answer.replace("-", "").length == 1) "" else "s"}"
            val cue = question.focusText?.trim().orEmpty()
            val tip = if (cue.isNotBlank() && cue.length <= 42) {
                "Frog Tip: Starts with \"$firstChar\" ($digitsLabel). Check: $cue"
            } else {
                "Frog Tip: The answer starts with \"$firstChar\" ($digitsLabel)."
            }
            return QuestionHint(tipText = tip, revealedPrefix = firstChar)
        }

        // 3. Spelling / Letter tiles / Missing letters: reveal first letter
        if (answer.isNotEmpty() && (mode == InputMode.LETTER_SCRAMBLE || mode == InputMode.MISSING_LETTERS || mode == InputMode.AUDIO_SPELLING_TILES)) {
            val firstLetter = answer.first().uppercaseChar().toString()
            return QuestionHint(
                tipText = "Frog Tip: It starts with \"$firstLetter\" (${answer.length} letter${if (answer.length == 1) "" else "s"}).",
                revealedPrefix = firstLetter
            )
        }

        // 4. Sentence builder: reveal first word
        if (mode == InputMode.SENTENCE_BUILDER) {
            val firstWord = answer.split(" ").firstOrNull().orEmpty()
            return QuestionHint(
                tipText = if (firstWord.isNotBlank()) {
                    "Frog Tip: Try starting with \"$firstWord\"."
                } else {
                    "Frog Tip: Read the words aloud to check the sentence makes sense!"
                },
                revealedPrefix = firstWord.ifBlank { null }
            )
        }

        // 5. Punctuation drop or tap word in sentence
        if (mode == InputMode.PUNCTUATION_DROP && answer.isNotEmpty()) {
            return QuestionHint(
                tipText = "Frog Tip: Listen for how the sentence ends — is it asking, shouting, or telling?"
            )
        }

        if (mode == InputMode.TAP_WORD_IN_SENTENCE && answer.isNotEmpty()) {
            val firstLetter = answer.first().uppercaseChar().toString()
            return QuestionHint(
                tipText = "Frog Tip: Look for a word starting with \"$firstLetter\"!",
                revealedPrefix = firstLetter
            )
        }

        val actionHint = question.actionCue?.trim().orEmpty()
        return QuestionHint(
            tipText = when {
                actionHint.isNotBlank() -> "Frog Tip: $actionHint"
                answer.isNotEmpty() -> "Frog Tip: Starts with \"${answer.first()}\"!"
                else -> "Frog Tip: Take your time and read carefully!"
            },
            revealedPrefix = answer.take(1).ifBlank { null }
        )
    }
}
