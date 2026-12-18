package com.example

import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.CurriculumStrand
import com.example.domain.curriculum.Subject
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.engine.AnswerMatcher
import com.example.domain.engine.SelectionReason
import com.example.domain.generator.QuestionGenerator
import com.example.domain.generator.english.EnglishGenHelpers
import com.example.domain.model.EnglishVisual
import com.example.domain.model.InputMode
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Exhaustive consistency, outlier, answer-leak, and adaptive sequencing audit
 * covering all 82 categories (42 Maths + 40 English), all 410 levels, and full
 * adaptive progression simulations across Years 0–6.
 */
class CurriculumAndAdaptiveConsistencyTest {

    @Test
    fun `audit all 82 categories metadata parameters and prerequisite consistency`() {
        val issues = mutableListOf<String>()

        for (subject in listOf(Subject.MATHS, Subject.ENGLISH)) {
            val cats = CurriculumRegistry.categoriesFor(subject)
            val byId = cats.associateBy { it.id }

            // Check strict ordering & rank monotonicity
            for (i in 1 until cats.size) {
                val prev = cats[i - 1]
                val curr = cats[i]
                if (curr.baseDifficultyRank <= prev.baseDifficultyRank) {
                    issues += "[$subject] Rank non-increasing: ${prev.id}(${prev.baseDifficultyRank}) -> ${curr.id}(${curr.baseDifficultyRank})"
                }
                val gap = curr.baseDifficultyRank - prev.baseDifficultyRank
                if (gap > 0.60) {
                    issues += "[$subject] Large baseDifficultyRank jump ($gap): ${prev.id} -> ${curr.id}"
                }
                if (curr.startYearGroup < prev.startYearGroup) {
                    issues += "[$subject] startYearGroup regression: ${prev.id}(Y${prev.startYearGroup}) -> ${curr.id}(Y${curr.startYearGroup})"
                }
            }

            // Check roots count
            val roots = cats.filter { it.prerequisites.isEmpty() }
            if (roots.size != 3) {
                issues += "[$subject] Expected 3 prerequisite-free root categories, found ${roots.size}: ${roots.map { it.id }}"
            }

            for (cat in cats) {
                if (cat.subject != subject) issues += "Wrong subject on ${cat.id}"
                val expectedStrandPrefix = subject == Subject.ENGLISH
                val isEngStrand = cat.strand.name.startsWith("ENG_")
                if (expectedStrandPrefix != isEngStrand) {
                    issues += "Strand mismatch on ${cat.id}: ${cat.strand}"
                }
                if (cat.startYearGroup !in 0..6) issues += "Invalid startYearGroup on ${cat.id}: ${cat.startYearGroup}"
                if (cat.levelSlope !in 0.75..1.15) issues += "Outlier levelSlope on ${cat.id}: ${cat.levelSlope}"
                if (cat.weight !in 0.70..1.40) issues += "Outlier weight on ${cat.id}: ${cat.weight}"
                if (cat.targetFluencyMs !in 3000L..12000L) issues += "Outlier targetFluencyMs on ${cat.id}: ${cat.targetFluencyMs}"
                if (cat.outlierCeilingMs < cat.targetFluencyMs * 2.5 || cat.outlierCeilingMs > 45000L) {
                    issues += "Outlier outlierCeilingMs on ${cat.id}: ${cat.outlierCeilingMs} (target=${cat.targetFluencyMs})"
                }
                if (cat.levelTitles.size != 5 || cat.levelTitles.any { it.isBlank() } || cat.levelTitles.distinct().size != 5) {
                    issues += "Invalid levelTitles on ${cat.id}: ${cat.levelTitles}"
                }

                // Prerequisite DAG & startYearGroup checks
                for (prereq in cat.prerequisites) {
                    val parent = byId[prereq.categoryId]
                    if (parent == null) {
                        issues += "[$subject] Missing prerequisite ${prereq.categoryId} on ${cat.id}"
                        continue
                    }
                    if (prereq.minLevel !in 1..5) {
                        issues += "[$subject] Invalid minLevel ${prereq.minLevel} on ${cat.id} -> ${parent.id}"
                    }
                    if (parent.curriculumOrder >= cat.curriculumOrder) {
                        issues += "[$subject] Prerequisite order inversion: ${parent.id}(${parent.curriculumOrder}) -> ${cat.id}(${cat.curriculumOrder})"
                    }
                    if (parent.baseDifficultyRank >= cat.baseDifficultyRank) {
                        issues += "[$subject] Prerequisite rank inversion: ${parent.id}(${parent.baseDifficultyRank}) -> ${cat.id}(${cat.baseDifficultyRank})"
                    }
                    if (parent.startYearGroup > cat.startYearGroup) {
                        issues += "[$subject] Prerequisite year inversion: ${parent.id}(Y${parent.startYearGroup}) -> ${cat.id}(Y${cat.startYearGroup})"
                    }
                }
            }
        }

        assertTrue("Curriculum metadata issues found (${issues.size}):\n" + issues.joinToString("\n"), issues.isEmpty())
    }

    @Test
    fun `audit all 410 levels across Maths and English for input contracts leaks and formatting`() {
        val rng = Random(20261218)
        val issues = mutableListOf<String>()
        val numPadRegex = Regex("""^\d+(\.\d+)?$""")
        val badTokenRegex = Regex("""\b(null|NaN|Infinity)\b""")
        val spoilerHintRegex = Regex("""\((remember:|UK -|2 [a-z]'s|1 [a-z]'s|1 collar|drop the|no '[a-z]'|con \+|UK double)""", RegexOption.IGNORE_CASE)
        val rhymeTagRegex = Regex("""\([A-D]\)""")

        for (cat in CurriculumRegistry.allCategories) {
            for (lvl in 1..5) {
                val reportedForLevel = mutableSetOf<String>()
                fun report(key: String, msg: String) {
                    if (reportedForLevel.add(key)) {
                        issues += "[${cat.id} L$lvl] $msg"
                    }
                }

                repeat(80) { iter ->
                    val scale = 0.08 + (iter % 10) * 0.095
                    val q = QuestionGenerator.generate(cat.id, lvl, scale, rng)

                    // 1. Core text & scale integrity
                    if (q.prompt.isBlank()) report("blank_prompt", "Blank prompt")
                    if (q.correctAnswer.isBlank()) report("blank_ans", "Blank answer")
                    if (q.explanation.isBlank()) report("blank_exp", "Blank explanation")
                    if (q.relativeScale !in 0.05..1.0) report("scale", "relativeScale=${q.relativeScale} out of [0.05,1.0]")

                    val allTexts = listOfNotNull(q.prompt, q.expression, q.explanation, q.correctAnswer) + q.choices
                    if (allTexts.any { badTokenRegex.containsMatchIn(it) }) {
                        report("bad_token", "Suspicious null/NaN/Infinity in question: prompt='${q.prompt}', expr='${q.expression}', ans='${q.correctAnswer}', exp='${q.explanation}'")
                    }

                    // Grammar plural checks
                    if (q.explanation.contains("1 litres") || q.prompt.contains("1 litres")) {
                        report("plural_litres", "Unnatural plural '1 litres' in prompt/explanation")
                    }
                    if (q.prompt.contains("regular triangle", ignoreCase = true) || q.explanation.contains("regular triangle", ignoreCase = true)) {
                        report("regular_triangle", "Non-standard term 'regular triangle' instead of 'equilateral triangle'")
                    }
                    if (q.prompt.contains("nearest 1000")) {
                        report("nearest_1000", "Missing comma in 'nearest 1000': ${q.prompt}")
                    }

                    // 2. InputMode strict contracts
                    when (q.inputMode) {
                        InputMode.NUMBER_PAD -> {
                            if (!numPadRegex.matches(q.correctAnswer)) {
                                report("numpad_format", "NUMBER_PAD answer '${q.correctAnswer}' doesn't match ^\\d+(\\.\\d+)?$")
                            }
                            if (q.correctAnswer.contains(".") && !q.allowDecimal) {
                                report("numpad_dec", "Decimal answer '${q.correctAnswer}' without allowDecimal=true")
                            }
                            if (q.correctAnswer.length > 8) {
                                report("numpad_len", "Very long NUMBER_PAD answer '${q.correctAnswer}' (${q.correctAnswer.length} chars)")
                            }
                            if (!AnswerMatcher.answersMatch(q.correctAnswer, q.correctAnswer)) {
                                report("numpad_match", "AnswerMatcher failed self-match for '${q.correctAnswer}'")
                            }
                        }
                        InputMode.MULTIPLE_CHOICE -> {
                            if (q.choices.size !in 2..4) {
                                report("mc_size", "MC choice count=${q.choices.size} (${q.choices})")
                            }
                            if (q.correctAnswer !in q.choices) {
                                report("mc_missing", "correctAnswer '${q.correctAnswer}' not in ${q.choices}")
                            }
                            if (q.choices.distinct().size != q.choices.size) {
                                report("mc_dup", "Duplicate MC choices: ${q.choices}")
                            }
                            // Case-insensitive duplicate check (allow intentional capitalisation tests in eng_capitals_stops and eng_direct_speech,
                            // verifying case-sensitive AnswerMatcher rejects wrong-case distractors)
                            val hasCaseOnlyDup = q.choices.map { it.lowercase() }.distinct().size != q.choices.size
                            if (hasCaseOnlyDup) {
                                if (cat.id != "eng_capitals_stops" && cat.id != "eng_direct_speech") {
                                    report("mc_case_dup", "Case-only duplicate MC choices: ${q.choices}")
                                } else {
                                    val wrongCase = q.choices.filter { it != q.correctAnswer && it.equals(q.correctAnswer, ignoreCase = true) }
                                    if (wrongCase.any { AnswerMatcher.answersMatch(it, q.correctAnswer, caseSensitive = true) }) {
                                        report("mc_case_accept", "Case-sensitive matcher falsely accepted $wrongCase for '${q.correctAnswer}'")
                                    }
                                }
                            }
                            if (cat.id == "fractions" && lvl == 5 && q.expression?.contains("+") == true) {
                                val parts = q.correctAnswer.split("/")
                                if (parts.size == 2 && parts[0] == parts[1]) {
                                    report("frac_whole_unsimplified", "Unsimplified whole fraction '${q.correctAnswer}' in fractions L5")
                                }
                            }
                            if (cat.id == "eng_plurals_inflections" && lvl == 1) {
                                val hq = q.englishVisual as? EnglishVisual.HighlightQuoteCard
                                if (hq != null && hq.text.contains(" + ") && q.actionCue != "Add VERB ENDING") {
                                    report("verb_labeled_plural", "Verb item '${hq.text}' mislabelled with cue '${q.actionCue}'")
                                }
                            }
                        }
                        InputMode.MISSING_LETTERS -> {
                            if (q.choices.size !in 2..4) report("ml_size", "MISSING_LETTERS choice count=${q.choices.size}")
                            if (q.correctAnswer !in q.choices) report("ml_missing", "correctAnswer '${q.correctAnswer}' not in ${q.choices}")
                            if (q.choices.distinct().size != q.choices.size) report("ml_dup", "Duplicate choices: ${q.choices}")
                            val card = q.englishVisual as? EnglishVisual.MissingLettersWordCard
                            if (card != null && !card.displaySlots.contains("?")) {
                                report("ml_no_qmark", "MissingLettersWordCard has no '?' slot: ${card.displaySlots}")
                            }
                            if (card?.clueText != null && spoilerHintRegex.containsMatchIn(card.clueText)) {
                                report("ml_spoiler", "Clue leaks spelling rule: '${card.clueText}'")
                            }
                        }
                        InputMode.LETTER_SCRAMBLE, InputMode.AUDIO_SPELLING_TILES -> {
                            if (q.targetSlotCount != q.correctAnswer.length) {
                                report("tiles_len", "targetSlotCount=${q.targetSlotCount} != '${q.correctAnswer}'.length")
                            }
                            if (q.inputMode == InputMode.LETTER_SCRAMBLE && q.correctAnswer.length > 1 && q.tilePool.joinToString("").equals(q.correctAnswer, ignoreCase = true)) {
                                report("scramble_unshuffled", "LETTER_SCRAMBLE tilePool already spells '${q.correctAnswer}'")
                            }
                            if (q.inputMode == InputMode.AUDIO_SPELLING_TILES && q.speechText.isNullOrBlank()) {
                                report("audio_no_speech", "AUDIO_SPELLING_TILES missing speechText")
                            }
                            val hq = q.englishVisual as? EnglishVisual.HighlightQuoteCard
                            if (hq != null) {
                                if (spoilerHintRegex.containsMatchIn(hq.text)) {
                                    report("tiles_spoiler", "Clue leaks spelling rule: '${hq.text}'")
                                }
                                if (hq.text.contains(" + ")) {
                                    report("tiles_split_leak", "Clue leaks compound word split: '${hq.text}'")
                                }
                            }
                        }
                        InputMode.SENTENCE_BUILDER -> {
                            if (q.tilePool.size < 2) report("sb_small", "SENTENCE_BUILDER tilePool < 2")
                            val sep = if (q.correctAnswer.contains(" → ")) " → " else " "
                            if (q.tilePool.joinToString(sep) == q.correctAnswer) {
                                report("sb_unshuffled", "SENTENCE_BUILDER tilePool already in exact answer order: ${q.tilePool}")
                            }
                        }
                        InputMode.TAP_WORD_IN_SENTENCE -> {
                            val cleaned = q.sentenceTokens.map { EnglishGenHelpers.cleanToken(it) }
                            val matches = cleaned.count { it.equals(q.correctAnswer, ignoreCase = true) }
                            if (matches == 0) {
                                report("tap_no_match", "No token matches '${q.correctAnswer}' in ${q.sentenceTokens}")
                            }
                            // Check if ViewModel's older cleanToken logic would fail on quotes/parens
                            val oldCleaned = q.sentenceTokens.map {
                                it.trim().trimEnd('.', ',', '!', '?', ';', ':', '"', '\'', '’').trimStart('"', '\'', '‘')
                            }
                            if (oldCleaned.none { it.equals(q.correctAnswer, ignoreCase = true) }) {
                                report("tap_old_clean_mismatch", "Token '${q.correctAnswer}' requires full cleanToken (quotes/parens) in ${q.sentenceTokens}")
                            }
                        }
                        InputMode.PUNCTUATION_DROP -> {
                            val mark = q.punctuationMarkToPlace.orEmpty()
                            val candidates = q.sentenceTokens.dropLast(1).map { "$it$mark" }
                            val matchCount = candidates.count { it.equals(q.correctAnswer, ignoreCase = true) }
                            if (matchCount == 0) {
                                report("punc_no_match", "No gap candidate matches '${q.correctAnswer}' in ${q.sentenceTokens}")
                            }
                            if (matchCount > 1) {
                                report("punc_dup_token", "Ambiguous PUNCTUATION_DROP: '${q.correctAnswer}' appears $matchCount times in ${q.sentenceTokens}")
                            }
                        }
                    }

                    // 3. Visual & speech answer-leak checks
                    val passage = q.englishVisual as? EnglishVisual.ReadingPassageCard
                    if (passage != null) {
                        if (rhymeTagRegex.containsMatchIn(passage.passage)) {
                            report("poem_rhyme_leak", "Poem passage leaks rhyme-scheme letters (A)/(B)/(C): '${passage.title}'")
                        }
                        if (q.prompt.contains("type of text", ignoreCase = true) &&
                            passage.genreTag.equals(q.correctAnswer, ignoreCase = true)
                        ) {
                            report("genre_badge_leak", "ReadingPassageCard genreTag '${passage.genreTag}' leaks answer '${q.correctAnswer}'")
                        }
                        if (q.prompt.contains("rhyme", ignoreCase = true) &&
                            passage.title.contains(q.correctAnswer, ignoreCase = true) &&
                            q.correctAnswer.length >= 3
                        ) {
                            report("poem_title_leak", "Poem title '${passage.title}' leaks rhyming answer '${q.correctAnswer}'")
                        }
                    }

                    // Speech leaks for prefix / inflection MCQs
                    if (cat.id == "eng_prefixes" && q.correctAnswer.endsWith("-") && !q.speechText.isNullOrBlank()) {
                        report("prefix_speech_leak", "eng_prefixes leaks full word '${q.speechText}' via speechText when asking for prefix '${q.correctAnswer}'")
                    }
                    if (cat.id == "eng_plurals_inflections" && q.inputMode == InputMode.MULTIPLE_CHOICE && !q.speechText.isNullOrBlank()) {
                        report("plural_speech_leak", "eng_plurals_inflections leaks answer '${q.speechText}' via speechText")
                    }

                    // Check Maths specific rounding degenerate case
                    if (cat.id == "large_numbers_rounding" && lvl == 4) {
                        val exprNum = q.expression?.replace(",", "")?.trim()?.toIntOrNull()
                        val roundBase = when {
                            q.prompt.contains("1,000,000") -> 1_000_000
                            q.prompt.contains("100,000") -> 100_000
                            q.prompt.contains("10,000") -> 10_000
                            q.prompt.contains("1,000") -> 1_000
                            else -> null
                        }
                        if (exprNum != null && roundBase != null && exprNum % roundBase == 0) {
                            report("degenerate_rounding", "Already exact multiple: Round $exprNum to nearest $roundBase")
                        }
                    }

                    // Check fraction_operations L3 backwards subtraction explanation
                    if (cat.id == "fraction_operations" && lvl == 3 && q.expression?.contains("−") == true) {
                        val m = Regex("""(\d+)/(\d+)\s*−\s*(\d+)/(\d+)\s*gives\s*(\d+)/(\d+)""").find(q.explanation)
                        if (m != null) {
                            val leftN = m.groupValues[1].toInt()
                            val rightN = m.groupValues[3].toInt()
                            val resN = m.groupValues[5].toInt()
                            if (leftN - rightN != resN) {
                                report("frac_exp_backwards", "Backwards subtraction explanation: '${q.explanation}' for expr '${q.expression}'")
                            }
                        }
                    }
                }
            }
        }

        assertTrue("Found ${issues.size} question consistency/leak issues:\n" + issues.joinToString("\n"), issues.isEmpty())
    }

    @Test
    fun `audit adaptive sequencing unlocks every single category across Reception to Year 6 without deadlock or spikes`() {
        val issues = mutableListOf<String>()

        for (subject in listOf(Subject.MATHS, Subject.ENGLISH)) {
            val cats = CurriculumRegistry.categoriesFor(subject)
            // 1. Verify full Reception (Year 0) -> full mastery progression unlocks ALL categories
            val progress = AdaptiveEngine.seedInitialProgress(1L, 0).associateBy { it.categoryId }.toMutableMap()
            val rng = Random(if (subject == Subject.MATHS) 101 else 202)
            var lastId: String? = null
            var secondLastId: String? = null
            val recentSigs = ArrayDeque<String>()
            val answeredTimestamps = mutableMapOf<String, Long>()
            var spacedReviewBackToBack = 0
            var tripleCategoryRepeats = 0

            val maxSteps = 520
            for (step in 0 until maxSteps) {
                val nowMs = 100_000L + step * 5_000L
                val plan = AdaptiveEngine.selectNextQuestion(
                    progressList = progress.values.toList(),
                    globalConsecutiveWrong = 0,
                    lastCategoryId = lastId,
                    secondLastCategoryId = secondLastId,
                    subject = subject,
                    recentQuestionSignatures = recentSigs.toSet(),
                    rng = rng,
                    lastQuestionSignature = recentSigs.lastOrNull(),
                    answeredTimestamps = answeredTimestamps
                )

                val q = plan.question
                if (CurriculumRegistry.subjectOfCategory(q.categoryId) != subject) {
                    issues += "[$subject] Cross-subject leak: picked ${q.categoryId}"
                    break
                }
                if (plan.reason == SelectionReason.SPACED_REVIEW && q.categoryId == lastId) {
                    val unlockedCount = progress.values.count {
                        CurriculumRegistry.subjectOfCategory(it.categoryId) == subject && it.isUnlocked
                    }
                    if (unlockedCount > 1) {
                        spacedReviewBackToBack++
                    }
                }
                if (lastId != null && lastId == secondLastId && q.categoryId == lastId) {
                    val unlockedCount = progress.values.count {
                        CurriculumRegistry.subjectOfCategory(it.categoryId) == subject && it.isUnlocked
                    }
                    if (unlockedCount > 1) {
                        tripleCategoryRepeats++
                    }
                }

                plan.newlyUnlockedCategoryIds.forEach { uid ->
                    val cur = progress[uid]
                    if (cur != null) {
                        // Verify prerequisites truly met at unlock time!
                        if (!AdaptiveEngine.arePrerequisitesMet(uid, progress)) {
                            issues += "[$subject] Unlocked $uid before prerequisites were met at step $step"
                        }
                        progress[uid] = cur.copy(isUnlocked = true)
                    }
                }

                val sig = AdaptiveEngine.questionSignature(q)
                recentSigs.addLast(sig)
                while (recentSigs.size > 60) recentSigs.removeFirst()
                answeredTimestamps[sig] = nowMs

                val cur = progress.getValue(q.categoryId)
                val catDef = CurriculumRegistry.getCategory(q.categoryId)
                // Simulate a bright, fluent learner (~55% of target fluency)
                val outcome = AdaptiveEngine.scoreAttempt(
                    current = cur,
                    relativeScale = q.relativeScale,
                    isCorrect = true,
                    rawResponseTimeMs = (catDef.targetFluencyMs * 0.55).toLong(),
                    nowMs = nowMs
                )
                progress[q.categoryId] = outcome.updatedProgress
                secondLastId = lastId
                lastId = q.categoryId
            }

            val unlockedAll = cats.count { progress.getValue(it.id).isUnlocked }
            val masteredAll = cats.count { progress.getValue(it.id).isMastered }
            if (unlockedAll < cats.size) {
                val stillLocked = cats.filter { !progress.getValue(it.id).isUnlocked }.map { it.id }
                issues += "[$subject] Deadlock/stall from Reception: only $unlockedAll/${cats.size} unlocked after $maxSteps steps. Still locked: $stillLocked"
            }
            if (masteredAll < (cats.size * 0.85).toInt()) {
                issues += "[$subject] Low mastery throughput after $maxSteps fast correct steps: only $masteredAll/${cats.size} mastered"
            }
            if (spacedReviewBackToBack > 0) {
                issues += "[$subject] SPACED_REVIEW repeated lastCategoryId back-to-back $spacedReviewBackToBack times"
            }
            if (tripleCategoryRepeats > 0) {
                issues += "[$subject] Selected same category 3 times in a row $tripleCategoryRepeats times"
            }

            // 2. Verify Year 1..6 seeded profiles never crash, respect subject isolation, and serve appropriate year-group topics
            for (startYear in 1..6) {
                val seeded = AdaptiveEngine.seedInitialProgress(1L, startYear).associateBy { it.categoryId }.toMutableMap()
                val yearRng = Random(startYear * 997 + subject.ordinal)
                var yLast: String? = null
                var ySecondLast: String? = null
                val pickedYears = mutableListOf<Int>()

                repeat(30) { step ->
                    val plan = AdaptiveEngine.selectNextQuestion(
                        progressList = seeded.values.toList(),
                        globalConsecutiveWrong = 0,
                        lastCategoryId = yLast,
                        secondLastCategoryId = ySecondLast,
                        subject = subject,
                        rng = yearRng
                    )
                    val q = plan.question
                    val catDef = CurriculumRegistry.getCategory(q.categoryId)
                    pickedYears += catDef.startYearGroup
                    plan.newlyUnlockedCategoryIds.forEach { uid ->
                        seeded[uid]?.let { seeded[uid] = it.copy(isUnlocked = true) }
                    }
                    val outcome = AdaptiveEngine.scoreAttempt(
                        current = seeded.getValue(q.categoryId),
                        relativeScale = q.relativeScale,
                        isCorrect = true,
                        rawResponseTimeMs = (catDef.targetFluencyMs * 0.8).toLong(),
                        nowMs = 50_000L + step * 5_000L
                    )
                    seeded[q.categoryId] = outcome.updatedProgress
                    ySecondLast = yLast
                    yLast = q.categoryId
                }

                // A Year 4-6 starter should encounter topics at or near their starting year, not be trapped in Reception L1
                if (startYear >= 4 && pickedYears.none { it >= startYear - 1 }) {
                    issues += "[$subject] Year $startYear starter never received a Y${startYear - 1}..Y$startYear topic in first 30 Qs (got years: ${pickedYears.distinct().sorted()})"
                }
            }
        }

        assertTrue("Adaptive sequencing issues found (${issues.size}):\n" + issues.joinToString("\n"), issues.isEmpty())
    }
}
