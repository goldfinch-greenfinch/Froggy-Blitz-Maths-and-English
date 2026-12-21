package com.example.domain.generator.english

import com.example.domain.generator.DifficultyPhasing
import com.example.domain.model.EnglishVisual
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import java.util.UUID
import kotlin.random.Random

/**
 * Shared builders & deterministic helpers for all 40 UK Primary English generators.
 */
object EnglishGenHelpers {

    fun nextId(prefix: String): String = "${prefix}_${UUID.randomUUID().toString().take(8)}"

    fun <T> pick(items: List<T>, rng: Random): T = items[rng.nextInt(items.size)]

    /**
     * Picks an item from a developmentally ordered list (easy -> challenging)
     * using [DifficultyPhasing.pickOrdered] and returns both item and calibrated scale.
     */
    fun <T> pickPhased(
        orderedItems: List<T>,
        scale: Double,
        rng: Random,
        minWindowSize: Int = 4
    ): DifficultyPhasing.PhasedPick<T> =
        DifficultyPhasing.pickOrdered(orderedItems, scale, rng, minWindowSize)

    fun uniqueChoices(correct: String, distractors: List<String>, count: Int = 4, rng: Random): List<String> {
        val cleanCorrect = correct.trim()
        val filtered = distractors
            .map { it.trim() }
            .filter { it.isNotEmpty() && it != cleanCorrect }
            .distinct()
            .shuffled(rng)
            .take((count - 1).coerceAtLeast(1))
        return (listOf(cleanCorrect) + filtered).shuffled(rng)
    }

    /**
     * Shuffles characters of [word] cleanly so the starting tile order never matches [word].
     */
    fun scrambleLetters(word: String, rng: Random): List<String> {
        val chars = word.lowercase().map { it.toString() }
        if (chars.size <= 1 || chars.toSet().size <= 1) return chars
        var attempt = chars.shuffled(rng)
        var tries = 0
        while (attempt.joinToString("") == word.lowercase() && tries < 10) {
            attempt = chars.shuffled(rng)
            tries++
        }
        return attempt
    }

    /**
     * Builds a curated letter-tile pool containing every letter of [word] plus [extraCount]
     * plausible distractor letters (for audio spelling without an OS soft keyboard).
     */
    fun spellingTilePool(word: String, extraCount: Int = 2, rng: Random): List<String> {
        val base = word.lowercase().map { it.toString() }
        val poolCandidates = listOf("a", "e", "i", "o", "u", "s", "t", "r", "n", "l", "c", "h", "d", "m", "p", "g", "y")
        val extras = poolCandidates
            .filter { it !in base }
            .shuffled(rng)
            .take(extraCount.coerceIn(0, 3))
        val combined = (base + extras).shuffled(rng)
        return combined
    }

    fun shuffleDistinctOrder(items: List<String>, rng: Random): List<String> {
        if (items.size <= 1) return items
        var shuffled = items.shuffled(rng)
        var tries = 0
        while (shuffled == items && tries < 10) {
            shuffled = items.shuffled(rng)
            tries++
        }
        return shuffled
    }

    fun letterScrambleQuestion(
        categoryId: String,
        level: Int,
        scale: Double,
        word: String,
        clue: String,
        sentence: String? = null,
        prompt: String = "Rearrange the letters to spell the word!",
        explanation: String,
        autoSpeak: Boolean = true,
        actionCue: String = "SPELL the word",
        rng: Random
    ): MathQuestion = MathQuestion(
        id = nextId(categoryId),
        categoryId = categoryId,
        level = level,
        relativeScale = scale,
        prompt = prompt,
        englishVisual = EnglishVisual.HighlightQuoteCard(
            text = clue,
            badgeLabel = actionCue
        ),
        inputMode = InputMode.LETTER_SCRAMBLE,
        correctAnswer = word.lowercase(),
        explanation = explanation,
        speechText = word,
        speechSentence = sentence,
        autoSpeak = autoSpeak,
        tilePool = scrambleLetters(word, rng),
        targetSlotCount = word.length,
        actionCue = actionCue
    )

    fun audioSpellingQuestion(
        categoryId: String,
        level: Int,
        scale: Double,
        word: String,
        clue: String,
        sentence: String,
        explanation: String,
        extraTiles: Int = 2,
        actionCue: String = "LISTEN & SPELL",
        rng: Random
    ): MathQuestion = MathQuestion(
        id = nextId(categoryId),
        categoryId = categoryId,
        level = level,
        relativeScale = scale,
        prompt = "Listen and tap the letters to spell the word!",
        englishVisual = EnglishVisual.HighlightQuoteCard(
            text = clue,
            badgeLabel = actionCue
        ),
        inputMode = InputMode.AUDIO_SPELLING_TILES,
        correctAnswer = word.lowercase(),
        explanation = explanation,
        speechText = word,
        speechSentence = sentence,
        autoSpeak = true,
        tilePool = spellingTilePool(word, extraTiles, rng),
        targetSlotCount = word.length,
        actionCue = actionCue
    )

    fun missingLettersQuestion(
        categoryId: String,
        level: Int,
        scale: Double,
        word: String,
        missingChunk: String,
        distractorChunks: List<String>,
        clue: String,
        sentence: String? = null,
        explanation: String,
        autoSpeak: Boolean = false,
        missingIndex: Int? = null,
        actionCue: String? = null,
        rng: Random
    ): MathQuestion {
        val lowerWord = word.lowercase()
        val lowerChunk = missingChunk.lowercase()
        val idx = when {
            missingIndex != null &&
                missingIndex >= 0 &&
                missingIndex + lowerChunk.length <= lowerWord.length &&
                lowerWord.substring(missingIndex, missingIndex + lowerChunk.length) == lowerChunk -> missingIndex
            else -> lowerWord.indexOf(lowerChunk)
        }
        val slots = if (idx >= 0) {
            val before = word.substring(0, idx).map { it.toString() }
            val after = word.substring(idx + missingChunk.length).map { it.toString() }
            before + listOf("?") + after
        } else {
            listOf("?") + word.drop(1).map { it.toString() }
        }
        val isSingleLetter = missingChunk.length == 1
        val resolvedCue = actionCue ?: if (isSingleLetter) "Find MISSING letter" else "Find MISSING letters"
        val resolvedPrompt = if (isSingleLetter) {
            "Pick the missing letter to complete the word!"
        } else {
            "Pick the missing letters to complete the word!"
        }
        return MathQuestion(
            id = nextId(categoryId),
            categoryId = categoryId,
            level = level,
            relativeScale = scale,
            prompt = resolvedPrompt,
            englishVisual = EnglishVisual.MissingLettersWordCard(
                displaySlots = slots,
                clueText = clue
            ),
            inputMode = InputMode.MISSING_LETTERS,
            correctAnswer = missingChunk,
            contextualAnswer = word,
            choices = uniqueChoices(missingChunk, distractorChunks, 4, rng),
            explanation = explanation,
            speechText = word,
            speechSentence = sentence,
            autoSpeak = autoSpeak,
            actionCue = resolvedCue
        )
    }

    fun clozeMcqQuestion(
        categoryId: String,
        level: Int,
        scale: Double,
        prompt: String,
        beforeBlank: String,
        afterBlank: String,
        correct: String,
        distractors: List<String>,
        explanation: String,
        speechSentence: String? = null,
        rng: Random,
        actionCue: String = "Fill MISSING word",
        focusText: String? = null
    ): MathQuestion = MathQuestion(
        id = nextId(categoryId),
        categoryId = categoryId,
        level = level,
        relativeScale = scale,
        prompt = prompt,
        focusText = focusText,
        englishVisual = EnglishVisual.ClozeSentenceCard(
            beforeBlank = beforeBlank,
            afterBlank = afterBlank
        ),
        inputMode = InputMode.MULTIPLE_CHOICE,
        correctAnswer = correct,
        contextualAnswer = if (correct in setOf(".", "?", "!", ",", ":", ";", "—", "…")) {
            "${beforeBlank.trimEnd()}$correct ${afterBlank.trimStart()}".trim()
        } else null,
        choices = uniqueChoices(correct, distractors, 4, rng),
        explanation = explanation,
        speechSentence = speechSentence,
        actionCue = actionCue
    )

    /**
     * Capital-letter identification question: displays the full sentence in the question card
     * and offers ONLY non-capitalised (lowercase) words from the sentence as answer choices,
     * so already-capitalised words (like the sentence opener) never appear as confusing options.
     */
    fun capitalLetterQuestion(
        categoryId: String,
        level: Int,
        scale: Double,
        prompt: String,
        sentence: String,
        targetWord: String,
        explanation: String,
        rng: Random,
        actionCue: String = "Needs CAPITAL letter"
    ): MathQuestion {
        val cleanTarget = cleanToken(targetWord)
        val lowercaseWords = sentence.trim()
            .split(Regex("\\s+"))
            .map { cleanToken(it) }
            .filter { tok -> tok.isNotEmpty() && tok.none { it.isUpperCase() } }
            .distinct()
        val distractors = lowercaseWords.filter { it != cleanTarget }
        val choiceCount = (distractors.size + 1).coerceIn(2, 4)
        return MathQuestion(
            id = nextId(categoryId),
            categoryId = categoryId,
            level = level,
            relativeScale = scale,
            prompt = prompt,
            englishVisual = EnglishVisual.HighlightQuoteCard(
                text = sentence,
                badgeLabel = actionCue
            ),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = cleanTarget,
            contextualAnswer = cleanTarget.replaceFirstChar { it.uppercase() },
            choices = uniqueChoices(cleanTarget, distractors, choiceCount, rng),
            explanation = explanation,
            speechText = sentence,
            actionCue = actionCue
        )
    }

    fun tapWordQuestion(
        categoryId: String,
        level: Int,
        scale: Double,
        prompt: String,
        sentence: String,
        targetWord: String,
        explanation: String,
        passageCard: EnglishVisual.ReadingPassageCard? = null,
        actionCue: String? = null,
        focusText: String? = null
    ): MathQuestion {
        val tokens = sentence.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return MathQuestion(
            id = nextId(categoryId),
            categoryId = categoryId,
            level = level,
            relativeScale = scale,
            prompt = prompt,
            focusText = focusText,
            englishVisual = passageCard,
            inputMode = InputMode.TAP_WORD_IN_SENTENCE,
            correctAnswer = cleanToken(targetWord),
            explanation = explanation,
            sentenceTokens = tokens,
            speechText = if (passageCard == null) sentence else passageCard.passage,
            actionCue = actionCue
        )
    }

    fun sentenceBuilderQuestion(
        categoryId: String,
        level: Int,
        scale: Double,
        prompt: String,
        orderedTokens: List<String>,
        joinWithArrow: Boolean = false,
        explanation: String,
        badgeHint: String? = null,
        rng: Random,
        actionCue: String = if (joinWithArrow) "Order A → Z" else "BUILD sentence"
    ): MathQuestion {
        val separator = if (joinWithArrow) " → " else " "
        val correct = orderedTokens.joinToString(separator)
        val shuffled = shuffleDistinctOrder(orderedTokens, rng)
        return MathQuestion(
            id = nextId(categoryId),
            categoryId = categoryId,
            level = level,
            relativeScale = scale,
            prompt = prompt,
            englishVisual = badgeHint?.let {
                EnglishVisual.HighlightQuoteCard(text = it, badgeLabel = actionCue)
            },
            inputMode = InputMode.SENTENCE_BUILDER,
            correctAnswer = correct,
            explanation = explanation,
            tilePool = shuffled,
            targetSlotCount = orderedTokens.size,
            actionCue = actionCue
        )
    }

    fun punctuationGapQuestion(
        categoryId: String,
        level: Int,
        scale: Double,
        prompt: String,
        tokens: List<String>,
        markToPlace: String,
        afterTokenIndex: Int,
        explanation: String,
        actionCue: String? = null
    ): MathQuestion {
        val safeIdx = afterTokenIndex.coerceIn(0, tokens.lastIndex)
        val expected = "${tokens[safeIdx]}$markToPlace"
        return MathQuestion(
            id = nextId(categoryId),
            categoryId = categoryId,
            level = level,
            relativeScale = scale,
            prompt = prompt,
            inputMode = InputMode.PUNCTUATION_DROP,
            correctAnswer = expected,
            contextualAnswer = tokens.mapIndexed { idx, tok ->
                if (idx == safeIdx) "$tok$markToPlace" else tok
            }.joinToString(" "),
            explanation = explanation,
            sentenceTokens = tokens,
            punctuationMarkToPlace = markToPlace,
            speechText = tokens.joinToString(" "),
            actionCue = actionCue ?: "Place '$markToPlace'"
        )
    }

    fun cleanToken(raw: String): String =
        raw.trim().trimStart('"', '\'', '“', '‘', '(').trimEnd('.', ',', '!', '?', ';', ':', '"', '\'', '”', '’', ')')
}
