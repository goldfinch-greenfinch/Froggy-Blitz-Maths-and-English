package com.example

import com.example.audio.QuestionSpeechFormatter
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.Subject
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.engine.SelectionReason
import com.example.domain.generator.ArithmeticGenerators
import com.example.domain.generator.QuestionGenerator
import com.example.domain.model.EnglishVisual
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class AdaptiveEngineTest {

    @Test
    fun `addition relative scale treats 10+10 as easier than 9+9 and 1+1 as easiest`() {
        val onePlusOne = ArithmeticGenerators.computeAdditionScale(1, 1)
        val tenPlusTen = ArithmeticGenerators.computeAdditionScale(10, 10)
        val ninePlusNine = ArithmeticGenerators.computeAdditionScale(9, 9)
        val ninePlusEight = ArithmeticGenerators.computeAdditionScale(9, 8)

        assertTrue("Expected 1+1 ($onePlusOne) < 10+10 ($tenPlusTen)", onePlusOne < tenPlusTen)
        assertTrue("Expected 10+10 ($tenPlusTen) < 9+9 ($ninePlusNine)", tenPlusTen < ninePlusNine)
        assertTrue("Expected 9+9 ($ninePlusNine) < 9+8 ($ninePlusEight)", ninePlusNine < ninePlusEight)
    }

    @Test
    fun `multiplication relative scale treats 10x and 2x as easier than 7x8`() {
        val tenTimesSix = ArithmeticGenerators.computeMultiplicationScale(10, 6)
        val twoTimesSeven = ArithmeticGenerators.computeMultiplicationScale(2, 7)
        val sevenTimesEight = ArithmeticGenerators.computeMultiplicationScale(7, 8)

        assertTrue(tenTimesSix < sevenTimesEight)
        assertTrue(twoTimesSeven < sevenTimesEight)
    }

    @Test
    fun `counting level 5 reserves awkward off-multiple gaps for high targetScale`() {
        val rngClean = Random(7)
        val rngHard = Random(7)
        val cleanQ = ArithmeticGenerators.generateCounting(level = 5, targetScale = 0.40, rng = rngClean)
        val awkwardQ = ArithmeticGenerators.generateCounting(level = 5, targetScale = 0.90, rng = rngHard)

        assertTrue("Clean L5 scale (${cleanQ.relativeScale}) should be < 0.72", cleanQ.relativeScale < 0.72)
        assertTrue("Awkward gap L5 scale (${awkwardQ.relativeScale}) should be >= 0.85", awkwardQ.relativeScale >= 0.85)
    }

    @Test
    fun `curriculum prerequisite graph is acyclic and strictly increasing in difficulty rank`() {
        val byId = CurriculumRegistry.categories.associateBy { it.id }
        for (cat in CurriculumRegistry.categories) {
            for (prereq in cat.prerequisites) {
                val parent = byId[prereq.categoryId]
                assertTrue("Missing prerequisite ${prereq.categoryId} on ${cat.id}", parent != null)
                assertTrue(
                    "Prerequisite ${parent!!.id} (${parent.baseDifficultyRank}) must rank easier than ${cat.id} (${cat.baseDifficultyRank})",
                    parent.baseDifficultyRank < cat.baseDifficultyRank
                )
            }
        }
    }

    @Test
    fun `dependent topics stay locked until prerequisite levels are achieved`() {
        val fresh = AdaptiveEngine.seedInitialProgress(1L, 0).associateBy { it.categoryId }

        assertFalse("Addition requires Counting L2 & Bonds L2", AdaptiveEngine.arePrerequisitesMet("addition", fresh))
        assertFalse("Subtraction requires Addition L2", AdaptiveEngine.arePrerequisitesMet("subtraction", fresh))
        assertFalse("Multiplication requires Addition L2, Doubles L2, Counting L3", AdaptiveEngine.arePrerequisitesMet("multiplication", fresh))
        assertFalse("Algebra requires L3 across all 4 core operations", AdaptiveEngine.arePrerequisitesMet("algebra_ratio", fresh))

        val afterRootsL2 = fresh.toMutableMap().apply {
            put("counting", getValue("counting").copy(masteryScore = 24.0, currentLevel = 2, isUnlocked = true))
            put("number_bonds", getValue("number_bonds").copy(masteryScore = 24.0, currentLevel = 2, isUnlocked = true))
        }
        assertTrue("Addition should be eligible once Counting L2 & Bonds L2 are met", AdaptiveEngine.arePrerequisitesMet("addition", afterRootsL2))
        assertFalse("Subtraction should STILL wait until Addition reaches L2", AdaptiveEngine.arePrerequisitesMet("subtraction", afterRootsL2))
    }

    @Test
    fun `outlier response times are clamped at category ceiling and fast answers earn higher gain`() {
        val initial = AdaptiveEngine.seedInitialProgress(1L, 1).first { it.categoryId == "addition" }
        val fastOutcome = AdaptiveEngine.scoreAttempt(
            current = initial,
            relativeScale = 0.85,
            isCorrect = true,
            rawResponseTimeMs = 1500L
        )
        val outlierOutcome = AdaptiveEngine.scoreAttempt(
            current = initial,
            relativeScale = 0.85,
            isCorrect = true,
            rawResponseTimeMs = 120_000L
        )

        val addCategory = CurriculumRegistry.getCategory("addition")
        assertEquals(addCategory.outlierCeilingMs, outlierOutcome.clampedTimeMs)
        assertTrue(
            "Fast gain (${fastOutcome.masteryDelta}) should exceed slow gain (${outlierOutcome.masteryDelta})",
            fastOutcome.masteryDelta > outlierOutcome.masteryDelta
        )
        assertTrue("Even slow correct answer should still advance gently", outlierOutcome.masteryDelta > 0.0)
    }

    @Test
    fun `consecutive wrong answers trigger confidence recovery pulling a mastered category`() {
        val seeded = AdaptiveEngine.seedInitialProgress(1L, 2).map { item ->
            when (item.categoryId) {
                "counting" -> item.copy(masteryScore = 92.0, currentLevel = 5, questionsAnswered = 10, isMastered = true, isUnlocked = true)
                "fractions" -> item.copy(masteryScore = 25.0, currentLevel = 2, questionsAnswered = 4, consecutiveWrong = 2, isUnlocked = true)
                else -> item
            }
        }

        val plan = AdaptiveEngine.selectNextQuestion(
            progressList = seeded,
            globalConsecutiveWrong = 2,
            lastCategoryId = "fractions",
            secondLastCategoryId = "fractions",
            rng = Random(42)
        )

        assertEquals(SelectionReason.CONFIDENCE_RECOVERY, plan.reason)
        assertEquals("counting", plan.question.categoryId)
        assertTrue("Confidence recovery should pick lower relative scale", plan.question.relativeScale <= 0.65)
    }

    @Test
    fun `prerequisite-gated spiral progression unlocks topics in sound order without premature hard spikes`() {
        var progress = AdaptiveEngine.seedInitialProgress(1L, 0).associateBy { it.categoryId }.toMutableMap()
        val rng = Random(99)
        var lastId: String? = null
        var secondLastId: String? = null
        val unlockOrder = mutableListOf<String>()
        var maxLevelInFirst20 = 1

        repeat(160) { step ->
            val plan = AdaptiveEngine.selectNextQuestion(
                progressList = progress.values.toList(),
                globalConsecutiveWrong = 0,
                lastCategoryId = lastId,
                secondLastCategoryId = secondLastId,
                rng = rng
            )
            plan.newlyUnlockedCategoryIds.forEach { unlockedId ->
                progress[unlockedId]?.let {
                    progress[unlockedId] = it.copy(isUnlocked = true)
                    unlockOrder += unlockedId
                }
            }
            val q = plan.question
            if (step < 20 && q.level > maxLevelInFirst20) {
                maxLevelInFirst20 = q.level
            }

            val cur = progress.getValue(q.categoryId)
            val outcome = AdaptiveEngine.scoreAttempt(
                current = cur,
                relativeScale = q.relativeScale,
                isCorrect = true,
                rawResponseTimeMs = 1900L,
                nowMs = 10_000L + step * 5000L
            )
            progress[q.categoryId] = outcome.updatedProgress
            secondLastId = lastId
            lastId = q.categoryId
        }

        assertTrue("Fast learner should progress past Level 2 within 20 quick answers (saw L$maxLevelInFirst20)", maxLevelInFirst20 >= 2)
        assertTrue("Addition should unlock before Subtraction", unlockOrder.indexOf("addition") in 0 until unlockOrder.indexOf("subtraction"))
        assertTrue("Subtraction should unlock before Multiplication", unlockOrder.indexOf("subtraction") in 0 until unlockOrder.indexOf("multiplication"))
        assertTrue("Multiplication should unlock before Division", unlockOrder.indexOf("multiplication") in 0 until unlockOrder.indexOf("division"))
        assertTrue("Division should unlock before Fractions", unlockOrder.indexOf("division") in 0 until unlockOrder.indexOf("fractions"))
        assertTrue("Should unlock at least 20 progressive KS1/KS2 topics without deadlocking", unlockOrder.size >= 20)
    }

    @Test
    fun `turns_compass stays locked until basic angles in shapes_geometry Level 3 are completed`() {
        val fresh = AdaptiveEngine.seedInitialProgress(1L, 0).associateBy { it.categoryId }.toMutableMap()

        assertFalse("turns_compass must be locked initially", AdaptiveEngine.arePrerequisitesMet("turns_compass", fresh))

        // At Level 2 (Sides & Corners) and Level 3 entry (40 pts, before completing Types of Angles), still locked
        fresh["shapes_geometry"] = fresh.getValue("shapes_geometry").copy(masteryScore = 45.0, currentLevel = 3, isUnlocked = true)
        assertFalse(
            "turns_compass must remain locked until basic angles (shapes_geometry L3) are completed",
            AdaptiveEngine.arePrerequisitesMet("turns_compass", fresh)
        )

        // Once shapes_geometry reaches Level 4 (60+ pts, basic angles learned), turns_compass is eligible
        fresh["shapes_geometry"] = fresh.getValue("shapes_geometry").copy(masteryScore = 62.0, currentLevel = 4, isUnlocked = true)
        assertTrue(
            "turns_compass should become eligible once basic angles are completed",
            AdaptiveEngine.arePrerequisitesMet("turns_compass", fresh)
        )
    }

    @Test
    fun `very quick answers receive substantially more weight than moderate or slow answers`() {
        val initial = AdaptiveEngine.seedInitialProgress(1L, 1).first { it.categoryId == "addition" }
        val veryQuick = AdaptiveEngine.scoreAttempt(
            current = initial,
            relativeScale = 0.60,
            isCorrect = true,
            rawResponseTimeMs = 1100L
        )
        val moderate = AdaptiveEngine.scoreAttempt(
            current = initial,
            relativeScale = 0.60,
            isCorrect = true,
            rawResponseTimeMs = 4500L
        )
        val slow = AdaptiveEngine.scoreAttempt(
            current = initial,
            relativeScale = 0.60,
            isCorrect = true,
            rawResponseTimeMs = 14000L
        )

        assertTrue(
            "Very quick gain (${veryQuick.masteryDelta}) should be >1.6x moderate gain (${moderate.masteryDelta})",
            veryQuick.masteryDelta > moderate.masteryDelta * 1.6
        )
        assertTrue(
            "Moderate gain (${moderate.masteryDelta}) should exceed slow gain (${slow.masteryDelta})",
            moderate.masteryDelta > slow.masteryDelta
        )
        assertTrue(
            "Very quick answer should give strong progression (>= 15 pts, got ${veryQuick.masteryDelta})",
            veryQuick.masteryDelta >= 15.0
        )
    }

    @Test
    fun `place value level 3 never generates duplicate digits in the 3-digit number`() {
        val rng = Random(2026)
        repeat(500) { idx ->
            val scale = if (idx % 2 == 0) 0.35 else 0.75
            val q = QuestionGenerator.generate("place_value", 3, scale, rng)
            val numStr = q.expression?.trim() ?: ""
            assertEquals("Expected 3-digit number in expression, got '$numStr'", 3, numStr.length)
            assertEquals(
                "All 3 digits in '$numStr' must be distinct to avoid ambiguity (prompt: ${q.prompt})",
                3,
                numStr.toSet().size
            )
        }
    }

    @Test
    fun `all 42 categories generate unambiguous valid questions across all 5 levels`() {
        assertEquals(42, CurriculumRegistry.categories.size)
        val rng = Random(1234)
        for (cat in CurriculumRegistry.categories) {
            for (lvl in 1..5) {
                repeat(40) { iter ->
                    val scale = (iter % 5) * 0.22 + 0.10
                    val q = QuestionGenerator.generate(cat.id, lvl, scale, rng)
                    assertEquals(cat.id, q.categoryId)
                    assertEquals(lvl, q.level)
                    assertTrue("Prompt blank for ${cat.id} L$lvl", q.prompt.isNotBlank())
                    assertTrue("Answer blank for ${cat.id} L$lvl", q.correctAnswer.isNotBlank())
                    assertTrue("Scale out of range for ${cat.id} L$lvl", q.relativeScale in 0.05..1.0)
                    if (q.choices.isNotEmpty()) {
                        assertTrue(
                            "Choices must contain correctAnswer for ${cat.id} L$lvl: ${q.correctAnswer} not in ${q.choices}",
                            q.correctAnswer in q.choices
                        )
                        assertEquals(
                            "Duplicate choice detected in ${cat.id} L$lvl: ${q.choices}",
                            q.choices.size,
                            q.choices.distinct().size
                        )
                        assertTrue(
                            "Expected at least 2 distinct choices for ${cat.id} L$lvl, got ${q.choices}",
                            q.choices.size >= 2
                        )
                    } else {
                        assertFalse(
                            "NUMBER_PAD answer should not be negative for ${cat.id} L$lvl: ${q.correctAnswer}",
                            q.correctAnswer.startsWith("-")
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `composite score maps smoothly to UK primary maths age range`() {
        assertEquals(54, AdaptiveEngine.compositeToMathsAgeMonths(0.0))
        assertEquals(138, AdaptiveEngine.compositeToMathsAgeMonths(100.0))
        assertEquals("7 yrs 6 mos", AdaptiveEngine.formatMathsAge(90))
        assertEquals("8 yrs", AdaptiveEngine.formatMathsAge(96))
    }

    @Test
    fun `question deduplication avoids answered correct questions and allows missed questions to repeat`() {
        val rng = Random(42)
        val progress = AdaptiveEngine.seedInitialProgress(1L, 0)
        val answeredCorrect = mutableSetOf<String>()
        val timestamps = mutableMapOf<String, Long>()
        var lastSig: String? = null
        val seenInFirstRun = mutableListOf<String>()

        // Run 15 Maths questions marking all correct — should avoid repeating already-answered signatures
        repeat(15) { step ->
            val plan = AdaptiveEngine.selectNextQuestion(
                progressList = progress,
                globalConsecutiveWrong = 0,
                lastCategoryId = null,
                secondLastCategoryId = null,
                subject = Subject.MATHS,
                recentQuestionSignatures = answeredCorrect.toSet(),
                lastQuestionSignature = lastSig,
                answeredTimestamps = timestamps.toMap(),
                rng = rng
            )
            val sig = AdaptiveEngine.questionSignature(plan.question)
            assertFalse("Should not immediately repeat previous question signature: $sig", sig == lastSig)
            seenInFirstRun += sig
            answeredCorrect += sig
            timestamps[sig] = 1000L + step * 100L
            lastSig = sig
        }

        // Expect very high uniqueness across 15 fresh Maths questions
        assertTrue(
            "Expected at least 13 distinct Maths questions in 15 turns, got ${seenInFirstRun.distinct().size}",
            seenInFirstRun.distinct().size >= 13
        )

        // Verify a pool with all questions answered still falls back cleanly without repeating lastSig immediately
        val singleCat = listOf(progress.first { it.categoryId == "eng_alphabet_order" })
        val allAlphaSigs = mutableSetOf<String>()
        val alphaTimes = mutableMapOf<String, Long>()
        val sampleRng = Random(11)
        repeat(60) { i ->
            val q = QuestionGenerator.generate("eng_alphabet_order", 1, 0.15, sampleRng)
            val sig = AdaptiveEngine.questionSignature(q)
            allAlphaSigs += sig
            alphaTimes[sig] = 100L + i * 10L
        }
        val oldestSig = alphaTimes.minByOrNull { it.value }!!.key
        val newestSig = alphaTimes.maxByOrNull { it.value }!!.key
        val fallbackPlan = AdaptiveEngine.selectNextQuestion(
            progressList = singleCat,
            globalConsecutiveWrong = 0,
            lastCategoryId = null,
            secondLastCategoryId = null,
            subject = Subject.ENGLISH,
            recentQuestionSignatures = allAlphaSigs,
            lastQuestionSignature = newestSig,
            answeredTimestamps = alphaTimes,
            rng = Random(7)
        )
        val fallbackSig = AdaptiveEngine.questionSignature(fallbackPlan.question)
        assertFalse("Fallback should avoid repeating newest/lastQuestionSignature when alternatives exist", fallbackSig == newestSig)
        assertTrue("Oldest signature ($oldestSig) should remain tracked", oldestSig.isNotBlank())
    }

    @Test
    fun `question speech formatter reads Maths equations and English prompts naturally without spoiling masked visuals`() {
        val mathsQ = MathQuestion(
            id = "m1",
            categoryId = "multiplication",
            level = 2,
            relativeScale = 0.5,
            prompt = "Work out the answer",
            expression = "6 × 4 = ?",
            inputMode = InputMode.NUMBER_PAD,
            correctAnswer = "24",
            explanation = "6 × 4 = 24"
        )
        val spokenMaths = QuestionSpeechFormatter.format(mathsQ)
        assertTrue("Expected 'times' in '$spokenMaths'", spokenMaths.contains("times"))
        assertTrue("Expected 'equals' in '$spokenMaths'", spokenMaths.contains("equals"))
        assertTrue("Expected 'what' in '$spokenMaths'", spokenMaths.contains("what"))

        val divQ = MathQuestion(
            id = "m2",
            categoryId = "division",
            level = 2,
            relativeScale = 0.5,
            prompt = "Solve:",
            expression = "24 ÷ 6 = ?",
            inputMode = InputMode.NUMBER_PAD,
            correctAnswer = "4",
            explanation = "24 ÷ 6 = 4"
        )
        val spokenDiv = QuestionSpeechFormatter.format(divQ)
        assertTrue("Expected 'divided by' in '$spokenDiv'", spokenDiv.contains("divided by"))

        val phonicsQ = MathQuestion(
            id = "e1",
            categoryId = "eng_digraphs_trigraphs",
            level = 2,
            relativeScale = 0.4,
            prompt = "Listen to 'boat'. Which vowel sound is missing?",
            englishVisual = EnglishVisual.PhonicsSoundButtons(
                segments = listOf("b", "?", "t"),
                highlightIndex = 1,
                barIndices = setOf(1)
            ),
            inputMode = InputMode.MISSING_LETTERS,
            correctAnswer = "oa",
            choices = listOf("oa", "ee", "ai", "oo"),
            explanation = "boat uses oa",
            speechText = "boat"
        )
        val spokenPhonics = QuestionSpeechFormatter.format(phonicsQ)
        assertTrue("Spoken phonics should include the prompt", spokenPhonics.contains("boat"))
        assertFalse("Spoken phonics must NOT read out '?' placeholder", spokenPhonics.contains(" ? "))

        // New symbols: square root, approximately equals, missing box, ratio colon (without breaking clock times)
        val ratioQ = MathQuestion(
            id = "m3",
            categoryId = "ratio_proportion",
            level = 2,
            relativeScale = 0.5,
            prompt = "Simplify the ratio",
            expression = "6 : 9 = ?",
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = "2 : 3",
            choices = listOf("2 : 3", "3 : 2"),
            explanation = "Divide by 3"
        )
        val spokenRatio = QuestionSpeechFormatter.format(ratioQ)
        assertTrue("Expected 'to' for ratio colon in '$spokenRatio'", spokenRatio.contains("6 to 9"))

        val rootText = QuestionSpeechFormatter.humanizeMathText("√36 ≈ 6 and □ + 2 = 5 at 09:30")
        assertTrue("Expected 'square root of' in '$rootText'", rootText.contains("square root of"))
        assertTrue("Expected 'approximately equals' in '$rootText'", rootText.contains("approximately equals"))
        assertTrue("Expected 'missing number' in '$rootText'", rootText.contains("missing number"))
        assertTrue("Digital time 09:30 should stay intact in '$rootText'", rootText.contains("09:30"))
    }

    @Test
    fun `year 0 to year 6 seeding keeps prerequisites sound and lets Year 4 and 5 starters unlock upper KS2 topics`() {
        for (year in 0..6) {
            val seeded = AdaptiveEngine.seedInitialProgress(1L, year)
            val mathsSeeded = seeded.filter { CurriculumRegistry.subjectOfCategory(it.categoryId) == Subject.MATHS }
            assertEquals("Expected 42 Maths rows for Year $year", 42, mathsSeeded.size)
            val unlockedMaths = mathsSeeded.filter { it.isUnlocked }
            assertTrue("Year $year should have unlocked Maths topics", unlockedMaths.isNotEmpty())
        }

        // Verify a Year 4 starter cleanly progresses and unlocks Year 5/6 topics (not blocked by pre-seeded mastery)
        val y4Progress = AdaptiveEngine.seedInitialProgress(1L, 4).associateBy { it.categoryId }.toMutableMap()
        val rng = Random(2026)
        var lastId: String? = null
        var secondLastId: String? = null
        val newlyUnlocked = mutableSetOf<String>()

        repeat(80) { step ->
            val plan = AdaptiveEngine.selectNextQuestion(
                progressList = y4Progress.values.toList(),
                globalConsecutiveWrong = 0,
                lastCategoryId = lastId,
                secondLastCategoryId = secondLastId,
                subject = Subject.MATHS,
                rng = rng
            )
            plan.newlyUnlockedCategoryIds.forEach { uid ->
                y4Progress[uid]?.let {
                    y4Progress[uid] = it.copy(isUnlocked = true)
                    newlyUnlocked += uid
                }
            }
            val q = plan.question
            val cur = y4Progress.getValue(q.categoryId)
            val outcome = AdaptiveEngine.scoreAttempt(
                current = cur,
                relativeScale = q.relativeScale,
                isCorrect = true,
                rawResponseTimeMs = 2000L,
                nowMs = 10_000L + step * 5000L
            )
            y4Progress[q.categoryId] = outcome.updatedProgress
            secondLastId = lastId
            lastId = q.categoryId
        }

        assertTrue(
            "Year 4 starter answering accurately should unlock new Upper KS2 categories (unlocked: $newlyUnlocked)",
            newlyUnlocked.size >= 4
        )
    }
}

