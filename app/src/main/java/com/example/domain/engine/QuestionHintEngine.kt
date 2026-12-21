package com.example.domain.engine

import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion

data class QuestionHint(
    val tipText: String,
    val eliminatedChoiceIndices: Set<Int> = emptySet(),
    val revealedPrefix: String? = null
)

/**
 * Pure helper generating pedagogical, spoiler-free Frog Tips for any Maths or English question.
 */
object QuestionHintEngine {
    fun buildHint(question: MathQuestion): QuestionHint {
        val mode = question.inputMode
        val answer = question.correctAnswer.trim()

        // 1. Multiple-choice: eliminate up to half the wrong options + add a gentle strategy tip
        if (mode == InputMode.MULTIPLE_CHOICE && question.choices.size >= 3) {
            val correctIdx = question.choices.indexOfFirst { it.equals(answer, ignoreCase = true) }
            val wrongIndices = question.choices.indices.filter { it != correctIdx }
            val eliminateCount = (wrongIndices.size - 1).coerceAtLeast(1).coerceAtMost(question.choices.size / 2)
            val eliminated = wrongIndices.take(eliminateCount).toSet()
            val strategy = strategyForCategory(question.categoryId)
            val tip = if (strategy != null) {
                "Frog Tip: I hopped away $eliminateCount tricky choice${if (eliminateCount == 1) "" else "s"}! $strategy"
            } else {
                "Frog Tip: I hopped away $eliminateCount tricky choice${if (eliminateCount == 1) "" else "s"}!"
            }
            return QuestionHint(
                tipText = tip,
                eliminatedChoiceIndices = eliminated
            )
        }

        // 2. Punctuation drop: mid-sentence pause/break guidance (NEVER end-of-sentence advice!)
        if (mode == InputMode.PUNCTUATION_DROP && answer.isNotEmpty()) {
            val mark = question.punctuationMarkToPlace?.trim() ?: ","
            val tip = when (mark) {
                "," -> "Frog Tip: Read the sentence aloud and tap where a short natural pause or list break belongs."
                ":" -> "Frog Tip: Tap right before a list, explanation, or extra detail is introduced."
                ";" -> "Frog Tip: Tap between two closely linked complete thoughts that could almost be separate sentences."
                else -> "Frog Tip: Read aloud and tap the spot where \"$mark\" separates ideas cleanly."
            }
            return QuestionHint(tipText = tip)
        }

        // 3. Missing letters: pedagogical clue without spoiling 1-letter answers
        if (mode == InputMode.MISSING_LETTERS) {
            val tip = when (question.categoryId) {
                "eng_silent_letters" -> "Frog Tip: Say the word slowly — one of the letters is quiet and hides when spoken!"
                "eng_vowels_rhymes", "eng_digraphs_trigraphs", "eng_split_digraphs" ->
                    "Frog Tip: Sound out the whole word aloud and listen for the vowel sound inside the gap."
                else -> strategyForCategory(question.categoryId)
                    ?: "Frog Tip: Say the word aloud and test each tile inside the gap to see which looks right."
            }
            return QuestionHint(tipText = tip)
        }

        // 4. Number pad: pedagogical strategy hint without giving away 1-digit answers
        if (answer.isNotEmpty() && mode == InputMode.NUMBER_PAD) {
            val digitCount = answer.replace("-", "").replace(".", "").length
            val strategy = strategyForCategory(question.categoryId)
            val isMultiDigit = digitCount >= 3 && !answer.contains(".")
            val tip = when {
                strategy != null && answer.contains(".") ->
                    "Frog Tip: $strategy Remember to include the decimal point."
                strategy != null -> "Frog Tip: $strategy"
                answer.contains(".") -> "Frog Tip: This answer is a decimal number — check the tenths and hundredths carefully."
                isMultiDigit -> "Frog Tip: The answer has $digitCount digits. Check each place-value column!"
                else -> "Frog Tip: Work it out step by step, then check if your answer looks sensible."
            }
            return QuestionHint(tipText = tip)
        }

        // 5. Letter scramble / Audio spelling tiles: avoid redundant length echoing; reveal first letter only for longer words
        if (answer.isNotEmpty() && (mode == InputMode.LETTER_SCRAMBLE || mode == InputMode.AUDIO_SPELLING_TILES)) {
            val revealFirst = answer.length >= 4
            val firstLetter = answer.first().uppercaseChar().toString()
            return QuestionHint(
                tipText = if (revealFirst) {
                    "Frog Tip: Sound out the first syllable slowly — this word begins with \"$firstLetter\"."
                } else {
                    "Frog Tip: Listen closely to the beginning, middle, and ending sounds."
                },
                revealedPrefix = if (revealFirst) firstLetter else null
            )
        }

        // 6. Sentence builder: give ordering guidance rather than spoiling 2-item orders
        if (mode == InputMode.SENTENCE_BUILDER) {
            val tip = when {
                question.categoryId == "eng_alphabet_order" ->
                    "Frog Tip: Compare the very first letter of each word (then the 2nd letter if they tie) along A–Z!"
                question.categoryId == "eng_reading_summary" ->
                    "Frog Tip: Think about what MUST happen first before the next step can happen."
                else -> {
                    val firstWord = answer.split(" ").firstOrNull().orEmpty()
                    if (firstWord.isNotBlank() && question.tilePool.size >= 4) {
                        "Frog Tip: Try starting with \"$firstWord\", then read the sentence aloud."
                    } else {
                        "Frog Tip: Read the words aloud to check which order makes the best sense."
                    }
                }
            }
            return QuestionHint(tipText = tip)
        }

        // 7. Tap word in sentence: grammar/meaning clue instead of giving away the first letter
        if (mode == InputMode.TAP_WORD_IN_SENTENCE) {
            val actionHint = question.actionCue?.trim().orEmpty()
            val tip = strategyForCategory(question.categoryId) ?: when {
                actionHint.contains("SUBJECT", ignoreCase = true) ->
                    "Frog Tip: Ask yourself: who or what is doing the main action?"
                actionHint.contains("OBJECT", ignoreCase = true) ->
                    "Frog Tip: Ask yourself: who or what is receiving the action?"
                actionHint.contains("AGENT", ignoreCase = true) ->
                    "Frog Tip: In a passive sentence, look right after the word \"by\"."
                actionHint.contains("MISSPELLED", ignoreCase = true) ->
                    "Frog Tip: Scan slowly for doubled letters, silent letters, or swapped vowels."
                actionHint.contains("CAPITAL", ignoreCase = true) ->
                    "Frog Tip: Check names of people, places, days, months, and the start of the sentence."
                actionHint.isNotBlank() -> "Frog Tip: Read each word carefully — goal: $actionHint."
                else -> "Frog Tip: Read the whole sentence aloud and check each word one by one."
            }
            return QuestionHint(tipText = tip)
        }

        val actionHint = question.actionCue?.trim().orEmpty()
        val strategy = strategyForCategory(question.categoryId)
        return QuestionHint(
            tipText = when {
                strategy != null -> "Frog Tip: $strategy"
                actionHint.isNotBlank() -> "Frog Tip: $actionHint"
                else -> "Frog Tip: Take your time and read carefully!"
            }
        )
    }

    private fun strategyForCategory(categoryId: String): String? = when (categoryId) {
        "place_value", "large_numbers_rounding" -> "Check the column of the highlighted digit (Ones, Tens, Hundreds, Thousands…)."
        "powers_of_ten" -> "Multiplying shifts digits LEFT (bigger); dividing shifts digits RIGHT (smaller)."
        "mean_averages" -> "Add all the numbers together first, then divide by how many numbers there are."
        "factors_primes" -> "Try dividing evenly with no remainder — factors always come in pairs."
        "bidmas_order" -> "Follow the order: Brackets, Indices (powers like ²), Divide/Multiply, Add/Subtract."
        "area_perimeter_plus", "shapes_geometry" -> "Perimeter is the distance AROUND the outside edge; area is the space INSIDE."
        "fraction_operations", "fractions" -> "Match the bottom numbers (denominators) before comparing, adding, or subtracting."
        "ratio_proportion" -> "Find the value of 1 single share/part first, then multiply up."
        "angles_triangles_circles" -> "Key facts: straight line = 180°, triangle = 180°, full turn / quadrilateral = 360°."
        "negative_temp" -> "Jump to 0°C first, then count the remaining steps past zero."
        "time_clocks" -> "Count forward in jumps to the next whole hour, then add the leftover minutes."
        "capacity_jugs", "mass_scales" -> "Count the equal gaps between two labelled numbers to find what each small tick is worth."
        "uk_money" -> "Remember £1 = 100p. Count the largest coins/notes first!"
        "doubles_halves" -> "Break the number into tens and ones, double or halve each part, then recombine."
        "eng_active_passive" -> "Active: the doer comes FIRST. Passive: the receiver comes first (often with \"was/were ... by\")."
        "eng_subject_object" -> "Find the verb first, then ask who DOES it (subject) and who RECEIVES it (object)."
        "eng_reading_inference" -> "Look for action and body-language clues that show feelings without naming them."
        "eng_poetry_drama" -> "Say the last word of each line aloud to hear matching rhymes."
        "eng_statutory_y34", "eng_statutory_y56" -> "Check for sneaky silent letters, double consonants, or UK spellings (-our, -re, -ise)."
        "eng_capital_letters" -> "Proper nouns (names, places, days, months) and sentence starts always need capitals."
        else -> null
    }
}
