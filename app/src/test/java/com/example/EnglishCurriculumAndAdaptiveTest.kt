package com.example

import com.example.audio.QuestionSpeechFormatter
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.Subject
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.engine.SelectionReason
import com.example.domain.generator.QuestionGenerator
import com.example.domain.model.EnglishVisual
import com.example.domain.model.InputMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EnglishCurriculumAndAdaptiveTest {

    @Test
    fun `all 40 UK English categories have valid acyclic prerequisite graph and 5 levels`() {
        val english = CurriculumRegistry.englishCategories
        assertEquals(40, english.size)
        assertEquals(82, CurriculumRegistry.allCategories.size)
        assertEquals(40, english.map { it.id }.distinct().size)
        assertEquals("curriculumOrder must be strictly 1..40", (1..40).toList(), english.map { it.curriculumOrder })

        val byId = english.associateBy { it.id }
        for (cat in english) {
            assertTrue("English category ID must start with eng_: ${cat.id}", cat.id.startsWith("eng_"))
            assertEquals("Subject must be ENGLISH for ${cat.id}", Subject.ENGLISH, cat.subject)
            assertEquals("Category ${cat.id} must have 5 level titles", 5, cat.levelTitles.size)
            for (prereq in cat.prerequisites) {
                val parent = byId[prereq.categoryId]
                assertTrue("Missing English prerequisite ${prereq.categoryId} on ${cat.id}", parent != null)
                assertTrue(
                    "Prerequisite ${parent!!.id} (${parent.baseDifficultyRank}) must rank easier than ${cat.id} (${cat.baseDifficultyRank})",
                    parent.baseDifficultyRank < cat.baseDifficultyRank
                )
            }
        }
    }

    @Test
    fun `all 40 English categories generate valid questions matching every InputMode contract across all 5 levels`() {
        val rng = Random(2026)
        val observedModes = mutableSetOf<InputMode>()

        for (cat in CurriculumRegistry.englishCategories) {
            for (lvl in 1..5) {
                repeat(25) { iter ->
                    val scale = (iter % 5) * 0.22 + 0.10
                    val q = QuestionGenerator.generate(cat.id, lvl, scale, rng)
                    observedModes += q.inputMode

                    assertEquals(cat.id, q.categoryId)
                    assertEquals(lvl, q.level)
                    assertTrue("Prompt blank for ${cat.id} L$lvl", q.prompt.isNotBlank())
                    assertTrue("Answer blank for ${cat.id} L$lvl", q.correctAnswer.isNotBlank())
                    assertTrue("Explanation blank for ${cat.id} L$lvl", q.explanation.isNotBlank())
                    assertTrue("Scale out of range for ${cat.id} L$lvl: ${q.relativeScale}", q.relativeScale in 0.05..1.0)

                    when (q.inputMode) {
                        InputMode.MULTIPLE_CHOICE, InputMode.MISSING_LETTERS -> {
                            assertTrue(
                                "Choices must contain correctAnswer for ${cat.id} L$lvl: '${q.correctAnswer}' not in ${q.choices}",
                                q.correctAnswer in q.choices
                            )
                            assertEquals(
                                "Duplicate choice in ${cat.id} L$lvl: ${q.choices}",
                                q.choices.size,
                                q.choices.distinct().size
                            )
                            assertTrue("At least 2 choices required for ${cat.id} L$lvl", q.choices.size >= 2)
                        }
                        InputMode.LETTER_SCRAMBLE, InputMode.AUDIO_SPELLING_TILES -> {
                            assertTrue("tilePool empty for ${cat.id} L$lvl", q.tilePool.isNotEmpty())
                            assertEquals(
                                "targetSlotCount must match answer length for ${cat.id} L$lvl (${q.correctAnswer})",
                                q.correctAnswer.length,
                                q.targetSlotCount
                            )
                            val available = q.tilePool.groupingBy { it.lowercase() }.eachCount()
                            val needed = q.correctAnswer.map { it.lowercase() }.groupingBy { it }.eachCount()
                            for ((ch, count) in needed) {
                                assertTrue(
                                    "tilePool ${q.tilePool} missing '$ch' ($count needed) for ${cat.id} L$lvl word '${q.correctAnswer}'",
                                    (available[ch] ?: 0) >= count
                                )
                            }
                        }
                        InputMode.SENTENCE_BUILDER -> {
                            assertTrue("Sentence builder needs >=2 tiles in ${cat.id} L$lvl", q.tilePool.size >= 2)
                            val sep = if (q.correctAnswer.contains(" → ")) " → " else " "
                            val expectedParts = q.correctAnswer.split(sep).sorted()
                            val poolParts = q.tilePool.sorted()
                            assertEquals(
                                "Sentence builder tilePool must match answer parts for ${cat.id} L$lvl",
                                expectedParts,
                                poolParts
                            )
                        }
                        InputMode.TAP_WORD_IN_SENTENCE -> {
                            assertTrue("sentenceTokens empty for ${cat.id} L$lvl", q.sentenceTokens.isNotEmpty())
                            val cleanedTokens = q.sentenceTokens.map { tok ->
                                tok.trim().trimEnd('.', ',', '?', '!', ';', ':', '"', '\'', '’').trimStart('"', '\'', '‘')
                            }
                            assertTrue(
                                "No cleaned token matches '${q.correctAnswer}' in ${q.sentenceTokens} for ${cat.id} L$lvl",
                                cleanedTokens.any { it.equals(q.correctAnswer, ignoreCase = true) }
                            )
                        }
                        InputMode.PUNCTUATION_DROP -> {
                            assertTrue("Need >=2 tokens for punctuation drop in ${cat.id} L$lvl", q.sentenceTokens.size >= 2)
                            val mark = q.punctuationMarkToPlace
                            assertTrue("punctuationMarkToPlace blank in ${cat.id} L$lvl", !mark.isNullOrBlank())
                            val candidates = q.sentenceTokens.dropLast(1).map { "$it$mark" }
                            assertTrue(
                                "No gap candidate matches '${q.correctAnswer}' in $candidates for ${cat.id} L$lvl",
                                candidates.any { it.equals(q.correctAnswer, ignoreCase = true) }
                            )
                        }
                        InputMode.NUMBER_PAD -> {
                            // Valid if used for e.g. syllable counts
                        }
                    }
                }
            }
        }

        // Verify all 7 English interactive mechanics are actively exercised!
        val expectedModes = setOf(
            InputMode.MULTIPLE_CHOICE,
            InputMode.LETTER_SCRAMBLE,
            InputMode.MISSING_LETTERS,
            InputMode.TAP_WORD_IN_SENTENCE,
            InputMode.SENTENCE_BUILDER,
            InputMode.PUNCTUATION_DROP,
            InputMode.AUDIO_SPELLING_TILES
        )
        assertTrue(
            "Expected all 7 English input modes to appear, missing: ${expectedModes - observedModes}",
            observedModes.containsAll(expectedModes)
        )
    }

    @Test
    fun `English adaptive spiral progression unlocks topics in order and keeps Maths completely isolated`() {
        val progress = AdaptiveEngine.seedInitialProgress(1L, 0).associateBy { it.categoryId }.toMutableMap()
        val initialMathsComposite = AdaptiveEngine.computeCompositeScore(progress.values.toList(), Subject.MATHS)
        assertEquals(82, progress.size)
        assertTrue(progress.getValue("eng_letter_sounds").isUnlocked)
        assertTrue(progress.getValue("eng_capitals_stops").isUnlocked)
        assertTrue(progress.getValue("eng_alphabet_order").isUnlocked)
        assertFalse(progress.getValue("eng_active_passive").isUnlocked)

        val rng = Random(77)
        var lastId: String? = null
        var secondLastId: String? = null
        val unlockOrder = mutableListOf<String>()
        val recentSigs = ArrayDeque<String>()

        val steps = 260
        repeat(steps) { step ->
            val plan = AdaptiveEngine.selectNextQuestion(
                progressList = progress.values.toList(),
                globalConsecutiveWrong = 0,
                lastCategoryId = lastId,
                secondLastCategoryId = secondLastId,
                subject = Subject.ENGLISH,
                recentQuestionSignatures = recentSigs.toSet(),
                rng = rng
            )
            assertEquals(
                "English session must only pick English categories, got ${plan.question.categoryId}",
                Subject.ENGLISH,
                CurriculumRegistry.subjectOfCategory(plan.question.categoryId)
            )
            plan.newlyUnlockedCategoryIds.forEach { unlockedId ->
                assertEquals(Subject.ENGLISH, CurriculumRegistry.subjectOfCategory(unlockedId))
                progress[unlockedId]?.let {
                    progress[unlockedId] = it.copy(isUnlocked = true)
                    unlockOrder += unlockedId
                }
            }

            val q = plan.question
            recentSigs.addLast("${q.categoryId}|${q.level}|${q.prompt}|${q.correctAnswer}")
            while (recentSigs.size > 40) recentSigs.removeFirst()

            val cur = progress.getValue(q.categoryId)
            val outcome = AdaptiveEngine.scoreAttempt(
                current = cur,
                relativeScale = q.relativeScale,
                isCorrect = true,
                rawResponseTimeMs = 2100L,
                nowMs = 10_000L + step * 5000L
            )
            progress[q.categoryId] = outcome.updatedProgress
            secondLastId = lastId
            lastId = q.categoryId
        }

        val mathsComposite = AdaptiveEngine.computeCompositeScore(progress.values.toList(), Subject.MATHS)
        val englishComposite = AdaptiveEngine.computeCompositeScore(progress.values.toList(), Subject.ENGLISH)

        assertEquals("Maths composite must stay untouched during English practice", initialMathsComposite, mathsComposite, 0.001)
        assertTrue("English composite should rise meaningfully (got $englishComposite)", englishComposite > 18.0)
        assertTrue("English spiral should unlock at least 18 topics without deadlocking (got ${unlockOrder.size})", unlockOrder.size >= 18)

        // Verify English, mastery & dual-subject Achievement Stamps unlock cleanly
        val earnedEnglishOnly = AdaptiveEngine.evaluateNewAchievements(
            alreadyUnlockedIds = emptySet(),
            totalQuestionsAnswered = steps,
            totalCorrect = steps,
            currentStreak = 10,
            sessionFastCount = 10,
            progressList = progress.values.toList(),
            startMathsAgeMonths = 54,
            newMathsAgeMonths = AdaptiveEngine.compositeToMathsAgeMonths(englishComposite),
            levelsCompleted = steps,
            bestStreak = 10
        ).map { it.id }.toSet()

        assertTrue("Should unlock eng_word_wizard", "eng_word_wizard" in earnedEnglishOnly)
        assertTrue("Should unlock first_mastery", "first_mastery" in earnedEnglishOnly)
        assertTrue("Should unlock level_50 and level_150", "level_50" in earnedEnglishOnly && "level_150" in earnedEnglishOnly)
        assertFalse("dual_explorer should wait until Maths also has answered questions", "dual_explorer" in earnedEnglishOnly)

        // Now answer 1 Maths question and verify dual_explorer unlocks!
        progress["counting"] = progress.getValue("counting").copy(questionsAnswered = 1, correctCount = 1)
        val earnedDual = AdaptiveEngine.evaluateNewAchievements(
            alreadyUnlockedIds = earnedEnglishOnly,
            totalQuestionsAnswered = steps + 1,
            totalCorrect = steps + 1,
            currentStreak = 11,
            sessionFastCount = 10,
            progressList = progress.values.toList(),
            startMathsAgeMonths = 54,
            newMathsAgeMonths = AdaptiveEngine.compositeToMathsAgeMonths(englishComposite),
            levelsCompleted = steps + 1,
            bestStreak = 11
        ).map { it.id }.toSet()
        assertTrue("Should unlock dual_explorer once both Maths & English are played", "dual_explorer" in earnedDual)

        // Verify Level 5,000 milestone unlocks the final Emperor achievement & progress bars compute cleanly
        val earnedAt5000 = AdaptiveEngine.evaluateNewAchievements(
            alreadyUnlockedIds = earnedEnglishOnly + earnedDual,
            totalQuestionsAnswered = 5200,
            totalCorrect = 5000,
            currentStreak = 22,
            sessionFastCount = 10,
            progressList = progress.values.toList(),
            startMathsAgeMonths = 54,
            newMathsAgeMonths = 138,
            levelsCompleted = 5000,
            bestStreak = 22
        ).map { it.id }.toSet()
        assertTrue("Should unlock level_4500", "level_4500" in earnedAt5000)
        assertTrue("Should unlock level_5000", "level_5000" in earnedAt5000)

        val halfwayProgress = AdaptiveEngine.evaluateAchievementProgress(
            achievementId = "level_2500",
            levelsCompleted = 1250,
            totalCorrect = 1250,
            bestStreak = 10,
            progressList = progress.values.toList(),
            isAlreadyUnlocked = false
        )!!
        assertEquals(1250, halfwayProgress.current)
        assertEquals(2500, halfwayProgress.target)
        assertEquals(0.5f, halfwayProgress.fraction, 0.001f)
    }

    @Test
    fun `English confidence recovery pulls a mastered English category after 2 wrong answers`() {
        val seeded = AdaptiveEngine.seedInitialProgress(1L, 0).map { item ->
            when (item.categoryId) {
                "eng_letter_sounds" -> item.copy(masteryScore = 94.0, currentLevel = 5, questionsAnswered = 10, isMastered = true, isUnlocked = true)
                "eng_capitals_stops" -> item.copy(masteryScore = 26.0, currentLevel = 2, questionsAnswered = 4, consecutiveWrong = 2, isUnlocked = true)
                else -> item
            }
        }

        val plan = AdaptiveEngine.selectNextQuestion(
            progressList = seeded,
            globalConsecutiveWrong = 2,
            lastCategoryId = "eng_capitals_stops",
            secondLastCategoryId = "eng_capitals_stops",
            subject = Subject.ENGLISH,
            rng = Random(42)
        )

        assertEquals(SelectionReason.CONFIDENCE_RECOVERY, plan.reason)
        assertEquals("eng_letter_sounds", plan.question.categoryId)
        assertTrue("Confidence recovery should pick gentler relative scale", plan.question.relativeScale <= 0.65)
    }

    @Test
    fun `alphabet order level 1 starts with early letters A to F asking AFTER and scales up`() {
        val rng = Random(2026)
        repeat(60) {
            val q = QuestionGenerator.generate("eng_alphabet_order", level = 1, targetScale = 0.15, rng = rng)
            val card = q.englishVisual as EnglishVisual.HighlightQuoteCard
            assertEquals("Low-scale alphabet L1 should ask AFTER, got: ${card.badgeLabel}", "Letter AFTER", card.badgeLabel)
            val anchorLetter = Regex("([A-Z])").find(card.text)?.groupValues?.get(1)?.first()
            assertTrue("Expected early letter A..F at low scale, got '$anchorLetter' in ${card.text}", anchorLetter in 'A'..'F')
        }

        val highLetters = (1..80).mapNotNull {
            val q = QuestionGenerator.generate("eng_alphabet_order", level = 1, targetScale = 0.90, rng = rng)
            val card = q.englishVisual as EnglishVisual.HighlightQuoteCard
            Regex("([A-Z])").find(card.text)?.groupValues?.get(1)?.first()
        }
        assertTrue("High-scale alphabet L1 should reach later letters past M", highLetters.any { it > 'M' })
    }

    @Test
    fun `sentence builder level 1 starts with 2-word sentences and scales up to longer sentences`() {
        val rng = Random(2026)
        repeat(40) {
            val starter = QuestionGenerator.generate("eng_sentence_types", level = 1, targetScale = 0.15, rng = rng)
            assertEquals(
                "Starter sentence builder should have 2 words, got: ${starter.tilePool}",
                2,
                starter.tilePool.size
            )
            val mid = QuestionGenerator.generate("eng_sentence_types", level = 1, targetScale = 0.50, rng = rng)
            assertEquals(
                "Mid-scale sentence builder should have 3 words, got: ${mid.tilePool}",
                3,
                mid.tilePool.size
            )
            val hard = QuestionGenerator.generate("eng_sentence_types", level = 1, targetScale = 0.90, rng = rng)
            assertTrue(
                "High-scale sentence builder should have 4+ words, got: ${hard.tilePool}",
                hard.tilePool.size >= 4
            )
        }
    }

    @Test
    fun `phonics progression masks target vowel and split digraphs and ranks Phase 2 before Phase 3 and 5`() {
        val letterSounds = CurriculumRegistry.getCategory("eng_letter_sounds")
        val digraphs = CurriculumRegistry.getCategory("eng_digraphs_trigraphs")
        assertTrue(
            "Phase 2 letter sounds (${letterSounds.baseDifficultyRank}) must rank before Phase 3/5 digraphs (${digraphs.baseDifficultyRank})",
            letterSounds.baseDifficultyRank < digraphs.baseDifficultyRank
        )

        val rng = Random(2026)
        // Check L2 vowel digraphs (e.g. oa, ee, ai) and L4 split digraphs (a_e, i_e, o_e) NEVER reveal the answer in visuals or prompts
        for (level in listOf(2, 4)) {
            var soundButtonsSeen = 0
            repeat(60) { idx ->
                val scale = (idx % 5) * 0.2 + 0.15
                val q = QuestionGenerator.generate("eng_digraphs_trigraphs", level = level, targetScale = scale, rng = rng)
                when (val visual = q.englishVisual) {
                    is EnglishVisual.PhonicsSoundButtons -> {
                        soundButtonsSeen++
                        assertFalse(
                            "Visual segments ${visual.segments} must NOT contain answer '${q.correctAnswer}' for L$level (${q.prompt})",
                            visual.segments.any { it.equals(q.correctAnswer, ignoreCase = true) }
                        )
                        assertTrue(
                            "Visual segments ${visual.segments} should contain '?' placeholder for L$level",
                            visual.segments.contains("?")
                        )
                        assertTrue(
                            "barIndices should mark the hidden digraph tile(s) for L$level",
                            visual.barIndices.isNotEmpty()
                        )
                    }
                    is EnglishVisual.MissingLettersWordCard -> {
                        assertTrue(
                            "MissingLettersWordCard slots ${visual.displaySlots} should contain '?' placeholder for L$level",
                            visual.displaySlots.contains("?")
                        )
                    }
                    else -> Unit
                }
                assertFalse(
                    "Prompt must not spoil answer '${q.correctAnswer}': ${q.prompt}",
                    q.prompt.contains("'${q.correctAnswer}'", ignoreCase = true)
                )
            }
            assertTrue("Expected PhonicsSoundButtons visuals to be tested for L$level", soundButtonsSeen > 0)
        }
    }

    @Test
    fun `no FANBOYS acronym appears in English curriculum or generated conjunction prompts`() {
        for (cat in CurriculumRegistry.englishCategories) {
            assertFalse("Category ${cat.id} title contains FANBOYS", cat.title.contains("FANBOYS", ignoreCase = true))
            assertFalse("Category ${cat.id} description contains FANBOYS", cat.description.contains("FANBOYS", ignoreCase = true))
            assertFalse("Category ${cat.id} levelTitles contain FANBOYS", cat.levelTitles.any { it.contains("FANBOYS", ignoreCase = true) })
        }
        val rng = Random(99)
        for (lvl in 1..5) {
            repeat(40) {
                val q = QuestionGenerator.generate("eng_conjunctions", level = lvl, targetScale = 0.5, rng = rng)
                assertFalse("Prompt contains FANBOYS: ${q.prompt}", q.prompt.contains("FANBOYS", ignoreCase = true))
                assertFalse("Explanation contains FANBOYS: ${q.explanation}", q.explanation.contains("FANBOYS", ignoreCase = true))
            }
        }
    }

    @Test
    fun `spelling, vocabulary, grammar, and punctuation generators align with registry and avoid answer leaks`() {
        val rng = Random(2026)

        // Suffixes L1, L3, L4, L5 must mask suffix tile with '-?' so suffix spelling is not spoiled
        for (lvl in listOf(1, 3, 4, 5)) {
            repeat(30) {
                val q = QuestionGenerator.generate("eng_suffixes", level = lvl, targetScale = 0.5, rng = rng)
                val visual = q.englishVisual as EnglishVisual.WordPartsDiagram
                assertEquals("Suffix tile must be masked in eng_suffixes L$lvl", "-?", visual.parts.last().first)
            }
        }

        // Prefixes must not leak parenthetical spelling rules like '(before p/m)' in prompt or choices
        for (lvl in 1..5) {
            repeat(30) {
                val q = QuestionGenerator.generate("eng_prefixes", level = lvl, targetScale = 0.5, rng = rng)
                assertFalse("Prefix prompt leaks rule hint: ${q.prompt}", q.prompt.contains("(before "))
                assertFalse("Prefix choice leaks rule hint: ${q.choices}", q.choices.any { it.contains("(before ") })
            }
        }

        // Silent Letters L5 masks the exact unstressed vowel in 'chocolate' (index 4) and 'vegetable' (index 3)
        repeat(120) {
            val q = QuestionGenerator.generate("eng_silent_letters", level = 5, targetScale = 0.5, rng = rng)
            val card = q.englishVisual as EnglishVisual.MissingLettersWordCard
            when (q.speechText) {
                "chocolate" -> assertEquals("chocolate should mask middle 'o' at index 4", 4, card.displaySlots.indexOf("?"))
                "vegetable" -> assertEquals("vegetable should mask middle 'e' at index 3", 3, card.displaySlots.indexOf("?"))
            }
        }

        // Apostrophes L1 expands short forms; L2 creates contractions (matches EnglishCurriculumRegistry)
        repeat(25) {
            val l1 = QuestionGenerator.generate("eng_apostrophes", level = 1, targetScale = 0.5, rng = rng)
            assertTrue("Apostrophes L1 should expand short forms, got: ${l1.prompt}", l1.prompt.contains("Expand", ignoreCase = true))
            val l2 = QuestionGenerator.generate("eng_apostrophes", level = 2, targetScale = 0.5, rng = rng)
            assertTrue("Apostrophes L2 should make contractions, got: ${l2.prompt}", l2.prompt.contains("Contract", ignoreCase = true))
        }

        // Figurative Language L2 ("Metaphors vs Similes") must generate BOTH Metaphors and Similes
        val l2Answers = (1..60).map {
            QuestionGenerator.generate("eng_figurative_language", level = 2, targetScale = 0.5, rng = rng).correctAnswer
        }.toSet()
        assertEquals(setOf("Metaphor", "Simile"), l2Answers)

        // Pronouns & Determiners L2 ("Articles a vs an") offers strictly a/an choices
        repeat(25) {
            val q = QuestionGenerator.generate("eng_pronouns_determiners", level = 2, targetScale = 0.5, rng = rng)
            assertEquals(setOf("a", "an"), q.choices.toSet())
        }

        // Every one of all 200 English tiers (40 categories x 5 levels) has strong variety (>= 6 distinct items)
        for (cat in CurriculumRegistry.englishCategories) {
            for (lvl in 1..5) {
                val distinctItems = (1..180).map { iter ->
                    val scale = (iter % 5) * 0.20 + 0.10
                    val q = QuestionGenerator.generate(cat.id, lvl, scale, rng)
                    "${q.prompt}|${q.focusText}|${q.correctAnswer}|${q.englishVisual}|${q.sentenceTokens}"
                }.toSet()
                assertTrue(
                    "Expected >= 6 distinct questions for ${cat.id} L$lvl, found only ${distinctItems.size}",
                    distinctItems.size >= 6
                )
            }
        }
    }

    @Test
    fun `all 6 new UK primary English statutory categories and expanded pools generate rich curriculum content`() {
        val rng = Random(2026)
        val newIds = listOf(
            "eng_phonics_screening",
            "eng_ks1_spelling_patterns",
            "eng_noun_phrases",
            "eng_ks2_spelling_patterns",
            "eng_cohesion_paragraphs",
            "eng_poetry_drama"
        )
        for (id in newIds) {
            val cat = CurriculumRegistry.getCategory(id)
            assertEquals(Subject.ENGLISH, cat.subject)
            for (lvl in 1..5) {
                val distinct = (1..100).map {
                    val q = QuestionGenerator.generate(id, lvl, (it % 5) * 0.20 + 0.10, rng)
                    assertTrue("Blank prompt in $id L$lvl", q.prompt.isNotBlank())
                    assertTrue("Blank answer in $id L$lvl", q.correctAnswer.isNotBlank())
                    "${q.prompt}|${q.focusText}|${q.correctAnswer}|${q.englishVisual}"
                }.toSet()
                assertTrue("New category $id L$lvl should have >= 6 distinct items (got ${distinct.size})", distinct.size >= 6)
            }
        }

        // Year 1 Phonics Screening Check L5 should exercise Real vs Alien words
        val screeningL5Answers = (1..80).map {
            QuestionGenerator.generate("eng_phonics_screening", level = 5, targetScale = 0.5, rng = rng).correctAnswer
        }.toSet()
        assertTrue("Phonics screening L5 should test real vs alien words: $screeningL5Answers", screeningL5Answers.size >= 2)

        // Expanded Year 3/4 and Year 5/6 statutory word lists should cover rich DfE pools (60+ distinct words sampled across L1-L4)
        val y34Words = (1..4).flatMap { lvl ->
            (1..120).mapNotNull { QuestionGenerator.generate("eng_statutory_y34", lvl, 0.5, rng).speechText?.lowercase() }
        }.toSet()
        assertTrue("Expected >= 65 distinct Y3/4 statutory words across L1-L4, got ${y34Words.size}", y34Words.size >= 65)

        val y56Words = (1..4).flatMap { lvl ->
            (1..120).mapNotNull { QuestionGenerator.generate("eng_statutory_y56", lvl, 0.5, rng).speechText?.lowercase() }
        }.toSet()
        assertTrue("Expected >= 65 distinct Y5/6 statutory words across L1-L4, got ${y56Words.size}", y56Words.size >= 65)

        // Year 5 verb prefixes de- and over- appear in eng_prefixes
        val prefixAnswers = (1..5).flatMap { lvl ->
            (1..80).map { QuestionGenerator.generate("eng_prefixes", lvl, 0.5, rng).correctAnswer }
        }.toSet()
        assertTrue("Expected Y5 prefix 'de-' in eng_prefixes, got $prefixAnswers", "de-" in prefixAnswers)
        assertTrue("Expected Y5 prefix 'over-' in eng_prefixes, got $prefixAnswers", "over-" in prefixAnswers)

        // Year 6 bullet points & complex-list semicolons appear in eng_advanced_punctuation L5
        val advL5Prompts = (1..150).map {
            val q = QuestionGenerator.generate("eng_advanced_punctuation", 5, 0.5, rng)
            "${q.prompt} ${q.focusText.orEmpty()} ${q.explanation}"
        }
        assertTrue("Expected bullet-point punctuation coverage in eng_advanced_punctuation L5", advL5Prompts.any { it.contains("bullet", ignoreCase = true) })
        assertTrue("Expected complex-list semicolon coverage in eng_advanced_punctuation L5", advL5Prompts.any { it.contains("complex list", ignoreCase = true) || it.contains("semicolon", ignoreCase = true) })

        // Reading Domain 2f text-structure contribution appears in eng_reading_summary L5
        val summaryL5Explanations = (1..120).map {
            QuestionGenerator.generate("eng_reading_summary", 5, 0.5, rng).explanation
        }
        assertTrue("Expected Reading Domain 2f coverage in eng_reading_summary L5", summaryL5Explanations.any { it.contains("2f", ignoreCase = true) })
    }

    @Test
    fun `capital-letter questions never show capitalised words in options and have no ambiguous second capitals`() {
        val rng = Random(2026)
        for (level in listOf(1, 3)) {
            repeat(80) { iter ->
                val scale = (iter % 5) * 0.20 + 0.10
                val q = QuestionGenerator.generate("eng_capitals_stops", level = level, targetScale = scale, rng = rng)
                assertEquals("Capital-letter question L$level should use MULTIPLE_CHOICE", InputMode.MULTIPLE_CHOICE, q.inputMode)
                assertEquals("Needs CAPITAL letter", q.actionCue)
                assertTrue("Expected >= 3 choices for capital-letter question L$level, got ${q.choices}", q.choices.size >= 3)
                assertTrue("correctAnswer '${q.correctAnswer}' must be in ${q.choices}", q.correctAnswer in q.choices)
                for (choice in q.choices) {
                    assertFalse(
                        "Capital-letter option must NOT contain uppercase letters: '$choice' in ${q.choices}",
                        choice.any { it.isUpperCase() }
                    )
                }
                val quote = q.englishVisual as EnglishVisual.HighlightQuoteCard
                val words = quote.text.split(Regex("\\s+"))
                val midSentenceCapitals = words.drop(1).filter { token -> token.any { it.isUpperCase() } }
                assertTrue(
                    "Capital-letter sentence should not have ambiguous mid-sentence capitals like 'Mr Patel': '${quote.text}' (found $midSentenceCapitals)",
                    midSentenceCapitals.isEmpty()
                )
            }
        }
    }

    @Test
    fun `English questions expose pertinent verb action cues for BEFORE AFTER and MISSING letters`() {
        val rng = Random(2026)
        var sawBefore = false
        var sawAfter = false
        repeat(80) { iter ->
            val scale = if (iter < 40) 0.20 else 0.85
            val q = QuestionGenerator.generate("eng_alphabet_order", level = 1, targetScale = scale, rng = rng)
            val card = q.englishVisual as EnglishVisual.HighlightQuoteCard
            if (card.text.startsWith("?")) {
                assertEquals("Letter BEFORE", q.actionCue)
                assertEquals("Letter BEFORE", card.badgeLabel)
                sawBefore = true
            } else {
                assertEquals("Letter AFTER", q.actionCue)
                assertEquals("Letter AFTER", card.badgeLabel)
                sawAfter = true
            }
        }
        assertTrue("Expected to see both Letter BEFORE and Letter AFTER cues", sawBefore && sawAfter)

        // Single missing letter vs multi-letter missing chunk
        repeat(40) {
            val q = QuestionGenerator.generate("eng_letter_sounds", level = 2, targetScale = 0.5, rng = rng)
            if (q.inputMode == InputMode.MISSING_LETTERS) {
                val expectedCue = if (q.correctAnswer.length == 1) "Find MISSING letter" else "Find MISSING letters"
                assertEquals(expectedCue, q.actionCue)
            }
        }
        repeat(40) {
            val q = QuestionGenerator.generate("eng_digraphs_trigraphs", level = 1, targetScale = 0.5, rng = rng)
            if (q.inputMode == InputMode.MISSING_LETTERS) {
                val expectedCue = if (q.correctAnswer.length == 1) "Find MISSING letter" else "Find MISSING letters"
                assertEquals(expectedCue, q.actionCue)
            }
        }
    }

    @Test
    fun `all 200 English levels keep top prompts generic and place facts centrally in focus`() {
        val rng = Random(20261220)
        val violations = mutableListOf<String>()

        for (cat in CurriculumRegistry.englishCategories) {
            for (lvl in 1..5) {
                repeat(30) { iter ->
                    val scale = 0.12 + (iter % 6) * 0.15
                    val q = QuestionGenerator.generate(cat.id, lvl, scale, rng)
                    val tag = "${cat.id} L$lvl"
                    if (q.prompt.contains('\n')) {
                        violations += "$tag prompt contains newline: '${q.prompt}'"
                    }
                    if (q.prompt.contains('"')) {
                        violations += "$tag prompt contains quoted dialogue: '${q.prompt}'"
                    }
                    if (q.prompt.length > 95) {
                        violations += "$tag prompt too long (${q.prompt.length} chars): '${q.prompt}'"
                    }
                    val hasCentralFocus = q.englishVisual != null ||
                        !q.expression.isNullOrBlank() ||
                        !q.focusText.isNullOrBlank() ||
                        q.inputMode in setOf(
                            InputMode.TAP_WORD_IN_SENTENCE,
                            InputMode.PUNCTUATION_DROP,
                            InputMode.SENTENCE_BUILDER
                        )
                    if (!hasCentralFocus) {
                        violations += "$tag missing central focus: '${q.prompt}'"
                    }
                }
            }
        }

        assertTrue(
            "Found English prompt/focus violations (${violations.size}):\n" + violations.take(15).joinToString("\n"),
            violations.isEmpty()
        )

        // Verify reading comprehension speaks passage before the focus question without duplication
        val readingQ = QuestionGenerator.generate("eng_reading_retrieval", 1, 0.5, Random(42))
        val passage = (readingQ.englishVisual as EnglishVisual.ReadingPassageCard).passage
        val focus = readingQ.focusText!!
        val spoken = QuestionSpeechFormatter.format(readingQ)
        val passageIdx = spoken.indexOf(passage.trimEnd('.'))
        val focusIdx = spoken.indexOf(focus.trimEnd('.'))
        assertTrue("Reading speech should contain passage: '$spoken'", passageIdx >= 0)
        assertTrue("Reading speech should contain focus question: '$spoken'", focusIdx >= 0)
        assertTrue("Reading speech should speak passage before focus question: '$spoken'", passageIdx < focusIdx)
    }

    @Test
    fun `english audit regression checks prevent answer leaks badge contradictions and ambiguity`() {
        val rng = Random(20261222)

        // 1. eng_nouns_verbs_adj L5 does not leak "NOUN or VERB?" when 4 word classes are offered
        repeat(40) {
            val q = QuestionGenerator.generate("eng_nouns_verbs_adj", 5, 0.5, rng)
            assertFalse("Badge/actionCue must not eliminate 2 of 4 choices", q.actionCue.orEmpty().contains("NOUN or VERB", ignoreCase = true))
            val card = q.englishVisual as EnglishVisual.HighlightQuoteCard
            assertFalse("Card badge must not say NOUN or VERB?", card.badgeLabel.orEmpty().contains("NOUN or VERB", ignoreCase = true))
        }

        // 2. eng_tenses L3 does not ask "Which progressive tense" when Simple choices are shown
        repeat(40) {
            val q = QuestionGenerator.generate("eng_tenses", 3, 0.5, rng)
            assertFalse("eng_tenses L3 prompt must not eliminate Simple choices: ${q.prompt}", q.prompt.contains("progressive", ignoreCase = true))
        }

        // 3. eng_conjunctions L4 offers only Main clause & Subordinate clause
        repeat(40) {
            val q = QuestionGenerator.generate("eng_conjunctions", 4, 0.5, rng)
            assertEquals(listOf("Main clause", "Subordinate clause"), q.choices)
        }

        // 4. eng_plurals_inflections L1 verb items ("(with 'he'/'she'/'it')") use verb-ending prompt/cue
        repeat(80) { i ->
            val q = QuestionGenerator.generate("eng_plurals_inflections", 1, 0.15 + (i % 8) * 0.10, rng)
            val card = q.englishVisual as EnglishVisual.HighlightQuoteCard
            if (card.text.contains("(with ")) {
                assertFalse("Verb item must not say plural: ${q.prompt}", q.prompt.contains("plural", ignoreCase = true))
                assertEquals("Add VERB ENDING", q.actionCue)
            }
        }

        // 5. eng_word_families L4 does not leak "(using -ise/-ify/-ate)"
        repeat(80) { i ->
            val q = QuestionGenerator.generate("eng_word_families", 4, 0.15 + (i % 8) * 0.10, rng)
            assertFalse("eng_word_families L4 must not leak suffix in prompt: ${q.focusText}", q.focusText.orEmpty().contains("using -"))
        }

        // 6. eng_advanced_punctuation L2 does not leak "well-known" in the prompt
        repeat(80) { i ->
            val q = QuestionGenerator.generate("eng_advanced_punctuation", 2, 0.15 + (i % 8) * 0.10, rng)
            assertFalse("eng_advanced_punctuation L2 must not leak hyphenated answer: ${q.focusText}", q.focusText.orEmpty().contains("well-known"))
        }

        // 7. eng_pronouns_determiners L4 and eng_modal_verbs L4 vary target word positions (not always index 0)
        val detNonZero = (1..80).any { i ->
            val q = QuestionGenerator.generate("eng_pronouns_determiners", 4, 0.15 + (i % 8) * 0.10, rng)
            val firstWord = q.sentenceTokens.firstOrNull()?.replace(Regex("[^A-Za-z']"), "").orEmpty()
            !firstWord.equals(q.correctAnswer, ignoreCase = true)
        }
        assertTrue("eng_pronouns_determiners L4 should not always place target determiner at index 0", detNonZero)

        val modNonZero = (1..80).any { i ->
            val q = QuestionGenerator.generate("eng_modal_verbs", 4, 0.15 + (i % 8) * 0.10, rng)
            val firstWord = q.sentenceTokens.firstOrNull()?.replace(Regex("[^A-Za-z']"), "").orEmpty()
            !firstWord.equals(q.correctAnswer, ignoreCase = true)
        }
        assertTrue("eng_modal_verbs L4 should not always place target adverb at index 0", modNonZero)

        // 8. eng_phonics_screening L4 clues never leak the target chunk via repeated word/rhyming word
        repeat(80) { i ->
            val q = QuestionGenerator.generate("eng_phonics_screening", 4, 0.15 + (i % 8) * 0.10, rng)
            val clue = (q.englishVisual as? EnglishVisual.PhonicsSoundButtons)?.clueText.orEmpty() + " " + q.focusText.orEmpty()
            assertFalse("Clue leaked 'sand': $clue", clue.contains("sand ", ignoreCase = true) || clue.trim().endsWith("sand", ignoreCase = true))
            assertFalse("Clue leaked 'wood': $clue", clue.contains("wood ", ignoreCase = true) || clue.trim().endsWith("wood", ignoreCase = true))
            assertFalse("Clue leaked 'night': $clue", clue.contains("night", ignoreCase = true))
        }
    }
}



