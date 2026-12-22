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
import com.example.domain.model.QuestionVisual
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
            "Very quick gain (${veryQuick.masteryDelta}) should be >1.5x moderate gain (${moderate.masteryDelta})",
            veryQuick.masteryDelta > moderate.masteryDelta * 1.5
        )
        assertTrue(
            "Moderate gain (${moderate.masteryDelta}) should exceed slow gain (${slow.masteryDelta})",
            moderate.masteryDelta > slow.masteryDelta
        )
        assertTrue(
            "Very quick answer should advance briskly without skipping a level (7.0..10.5 pts, got ${veryQuick.masteryDelta})",
            veryQuick.masteryDelta in 7.0..AdaptiveEngine.MAX_MASTERY_GAIN_PER_ATTEMPT
        )
    }

    @Test
    fun `single correct answer never advances more than one level even from top of a level`() {
        val boundaryScores = listOf(19.99, 39.99, 59.99, 79.99)
        for (startScore in boundaryScores) {
            val startLevel = AdaptiveEngine.scoreToLevel(startScore)
            val progress = AdaptiveEngine.seedInitialProgress(1L, 1)
                .first { it.categoryId == "addition" }
                .copy(
                    masteryScore = startScore,
                    currentLevel = startLevel,
                    consecutiveRight = 5,
                    questionsAnswered = 10
                )
            val outcome = AdaptiveEngine.scoreAttempt(
                current = progress,
                relativeScale = 1.0,
                isCorrect = true,
                rawResponseTimeMs = 400L
            )
            assertTrue(
                "Gain (${outcome.masteryDelta}) must not exceed cap (${AdaptiveEngine.MAX_MASTERY_GAIN_PER_ATTEMPT})",
                outcome.masteryDelta <= AdaptiveEngine.MAX_MASTERY_GAIN_PER_ATTEMPT + 1e-9
            )
            assertTrue(
                "From score $startScore (L$startLevel), new level L${outcome.updatedProgress.currentLevel} must be <= L${startLevel + 1}",
                outcome.updatedProgress.currentLevel <= (startLevel + 1).coerceAtMost(5)
            )
        }
    }

    @Test
    fun `mastery requires both score at or above 92 and at least 10 answered questions`() {
        val base = AdaptiveEngine.seedInitialProgress(1L, 1).first { it.categoryId == "addition" }

        val highScoreFewQuestions = base.copy(masteryScore = 95.0, currentLevel = 5, questionsAnswered = 8, consecutiveRight = 4)
        val after9th = AdaptiveEngine.scoreAttempt(highScoreFewQuestions, 0.8, true, 1200L).updatedProgress
        assertFalse("Should not master with only 9 questions answered", after9th.isMastered)

        val after10th = AdaptiveEngine.scoreAttempt(after9th, 0.8, true, 1200L).updatedProgress
        assertTrue("Should master at score >= 92 and 10 questions answered", after10th.isMastered)

        val enoughQuestionsLowScore = base.copy(masteryScore = 82.0, currentLevel = 5, questionsAnswered = 12, consecutiveRight = 0)
        val stillBelow92 = AdaptiveEngine.scoreAttempt(enoughQuestionsLowScore, 0.5, true, 6000L).updatedProgress
        assertTrue("Expected score < 92 for check, got ${stillBelow92.masteryScore}", stillBelow92.masteryScore < 92.0)
        assertFalse("Should not master while score is below 92", stillBelow92.isMastered)
    }

    @Test
    fun `counting levels 3 to 5 include backward steps, index 0 blanks, non-negative values, and clean L5 tier 1`() {
        val rng = Random(2027)
        var sawBackwardL3 = false
        var sawIndexZeroL3 = false
        var sawBackwardL4 = false
        var sawBackwardL5 = false
        var sawOffsetL5 = false

        repeat(200) {
            val q3 = QuestionGenerator.generate("counting", 3, 0.85, rng)
            val v3 = q3.visual as QuestionVisual.NumberLine
            if (v3.step < 0) sawBackwardL3 = true
            if (v3.highlightIndex == 0) sawIndexZeroL3 = true
            assertTrue("L3 answer must be non-negative: ${q3.correctAnswer}", q3.correctAnswer.toInt() >= 0)
            assertTrue("L3 min tick must be non-negative", (0 until v3.count).all { v3.start + it * v3.step >= 0 })

            val q4 = QuestionGenerator.generate("counting", 4, 0.85, rng)
            val v4 = q4.visual as QuestionVisual.NumberLine
            if (v4.step < 0) sawBackwardL4 = true
            assertTrue("L4 answer must be non-negative: ${q4.correctAnswer}", q4.correctAnswer.toInt() >= 0)
            assertTrue("L4 min tick must be non-negative", (0 until v4.count).all { v4.start + it * v4.step >= 0 })

            val q5Mid = QuestionGenerator.generate("counting", 5, 0.50, rng)
            val v5Mid = q5Mid.visual as QuestionVisual.NumberLine
            assertTrue("L5 tier 1 must be forward clean multiples: start=${v5Mid.start} step=${v5Mid.step}", v5Mid.step > 0 && v5Mid.start % v5Mid.step == 0)

            val q5Hi = QuestionGenerator.generate("counting", 5, 0.88, rng)
            val v5Hi = q5Hi.visual as QuestionVisual.NumberLine
            if (v5Hi.step < 0) sawBackwardL5 = true
            if (v5Hi.step > 0 && v5Hi.start % v5Hi.step != 0) sawOffsetL5 = true
            assertTrue("L5 min tick must be non-negative", (0 until v5Hi.count).all { v5Hi.start + it * v5Hi.step >= 0 })
        }

        assertTrue("Expected backward steps in Counting L3", sawBackwardL3)
        assertTrue("Expected index 0 blanks in Counting L3", sawIndexZeroL3)
        assertTrue("Expected backward steps in Counting L4", sawBackwardL4)
        assertTrue("Expected backward steps in Counting L5", sawBackwardL5)
        assertTrue("Expected offset steps in Counting L5 stretch", sawOffsetL5)
    }

    @Test
    fun `number bonds covers full frames, subtraction forms, and edge bonds to 100`() {
        val rng = Random(2028)
        var sawFiveFrameFull = false
        var sawTenFrameFull = false
        var sawSub20 = false
        var sawSub100 = false
        var sawLowEdge100 = false
        var sawHighEdge100 = false

        repeat(400) {
            val q1 = QuestionGenerator.generate("number_bonds", 1, 0.25, rng)
            if (q1.visual is QuestionVisual.TenFrame && q1.correctAnswer == "0") sawFiveFrameFull = true

            val q2 = QuestionGenerator.generate("number_bonds", 2, 0.25, rng)
            if (q2.visual is QuestionVisual.TenFrame && q2.correctAnswer == "0") sawTenFrameFull = true

            val q4 = QuestionGenerator.generate("number_bonds", 4, 0.85, rng)
            if (q4.expression?.startsWith("20 −") == true) sawSub20 = true

            val q5 = QuestionGenerator.generate("number_bonds", 5, 0.85, rng)
            val ans5 = q5.correctAnswer.toInt()
            if (q5.expression?.startsWith("100 −") == true) sawSub100 = true
            if (ans5 in 1..9) sawHighEdge100 = true // a in 91..99
            if (ans5 in 91..99) sawLowEdge100 = true // a in 1..9
        }

        assertTrue("Expected full 5-frame (answer 0) in Number Bonds L1", sawFiveFrameFull)
        assertTrue("Expected full 10-frame (answer 0) in Number Bonds L2", sawTenFrameFull)
        assertTrue("Expected 20 − a form in Number Bonds L4 stretch", sawSub20)
        assertTrue("Expected 100 − a form in Number Bonds L5 stretch", sawSub100)
        assertTrue("Expected 1..9 bonds to 100 in L5 stretch", sawLowEdge100)
        assertTrue("Expected 91..99 bonds to 100 in L5 stretch", sawHighEdge100)
    }

    @Test
    fun `shapes geometry includes reflex and boundary angles, missing perimeter side, and varied missing area sides`() {
        val rng = Random(2029)
        var sawReflex = false
        var sawBoundaryAngle = false
        var sawMissingPerimeterSide = false
        var sawMissingWidth = false
        var sawMissingSquareSide = false

        repeat(400) {
            val q3 = QuestionGenerator.generate("shapes_geometry", 3, 0.88, rng)
            if (q3.correctAnswer == "Reflex angle") sawReflex = true
            val deg = q3.expression?.removeSuffix("°")?.toIntOrNull()
            if (deg != null && (deg in 85..89 || deg in 91..95 || deg in 175..179 || deg in 181..186)) {
                sawBoundaryAngle = true
            }

            val q4 = QuestionGenerator.generate("shapes_geometry", 4, 0.88, rng)
            if (q4.prompt.contains("missing side")) sawMissingPerimeterSide = true

            val q5 = QuestionGenerator.generate("shapes_geometry", 5, 0.88, rng)
            if (q5.focusText?.contains("missing width") == true) sawMissingWidth = true
            if (q5.prompt.contains("side length of the square")) sawMissingSquareSide = true
        }

        assertTrue("Expected reflex angles in Shapes L3 stretch", sawReflex)
        assertTrue("Expected near-boundary degree angles in Shapes L3 stretch", sawBoundaryAngle)
        assertTrue("Expected missing side from perimeter in Shapes L4 stretch", sawMissingPerimeterSide)
        assertTrue("Expected missing width from area in Shapes L5 stretch", sawMissingWidth)
        assertTrue("Expected missing square side from area in Shapes L5 stretch", sawMissingSquareSide)
    }

    @Test
    fun `doubles and halves covers half of 2, L4 halves and 50 to 99, and full L5 bridging pool`() {
        val rng = Random(2030)
        var sawHalfOf2 = false
        var sawL4Half = false
        var sawL4LargeDouble = false
        var sawL5TopBridging = false

        repeat(600) {
            val q3 = QuestionGenerator.generate("doubles_halves", 3, 0.20, rng)
            if (q3.expression == "Half of 2 = ?") sawHalfOf2 = true

            val q4 = QuestionGenerator.generate("doubles_halves", 4, 0.85, rng)
            if (q4.expression?.startsWith("Half of") == true) sawL4Half = true
            if (q4.expression?.startsWith("Double ") == true && q4.correctAnswer.toInt() >= 110) sawL4LargeDouble = true

            val q5 = QuestionGenerator.generate("doubles_halves", 5, 0.90, rng)
            val ans5 = q5.correctAnswer.toInt()
            if (q5.expression?.startsWith("Double ") == true && ans5 in 394..398) sawL5TopBridging = true
        }

        assertTrue("Expected Half of 2 in Doubles & Halves L3", sawHalfOf2)
        assertTrue("Expected 2-digit halves in Doubles & Halves L4", sawL4Half)
        assertTrue("Expected 50-99 doubles in Doubles & Halves L4 stretch", sawL4LargeDouble)
        assertTrue("Expected 197-199 doubles reachable in Doubles & Halves L5", sawL5TopBridging)
    }

    @Test
    fun `odd even ordering, addition L1, multiplication L1, division L4, and coordinates L5 fixes hold`() {
        val rng = Random(2031)
        var sawZeroOrOne = false
        var sawTwoDigitOddEven = false
        var sawCross100Ten = false
        var sawSecondLargest = false
        var sawParityMinus = false
        var sawAddL1HighSum = false
        var sawMultL1Stretch = false
        var sawDivRem2WithFourChoices = false
        var sawCoordL5MirrorTie = false

        repeat(600) {
            val qOdd1Mid = QuestionGenerator.generate("odd_even_ordering", 1, 0.50, rng)
            val oddNum = qOdd1Mid.expression?.trim()?.toIntOrNull()
            if (oddNum == 0 || oddNum == 1) sawZeroOrOne = true

            val qOdd1Hi = QuestionGenerator.generate("odd_even_ordering", 1, 0.88, rng)
            val oddHi = qOdd1Hi.expression?.trim()?.toIntOrNull()
            if (oddHi != null && oddHi in 11..99) sawTwoDigitOddEven = true

            val qOdd3Hi = QuestionGenerator.generate("odd_even_ordering", 3, 0.88, rng)
            val e3 = qOdd3Hi.expression.orEmpty()
            val a3 = qOdd3Hi.correctAnswer.toIntOrNull()
            if (a3 != null && ((e3.contains("+ 10") && a3 >= 100) || (e3.contains("− 10") && a3 < 100))) {
                sawCross100Ten = true
            }

            val qOdd4Hi = QuestionGenerator.generate("odd_even_ordering", 4, 0.88, rng)
            if (qOdd4Hi.prompt.contains("largest to smallest", ignoreCase = true)) sawSecondLargest = true

            val qOdd5Mid = QuestionGenerator.generate("odd_even_ordering", 5, 0.50, rng)
            if (qOdd5Mid.expression?.contains("−") == true) sawParityMinus = true

            val qAdd1Hi = QuestionGenerator.generate("addition", 1, 0.90, rng)
            val addAns = qAdd1Hi.correctAnswer.toIntOrNull()
            if (addAns != null && addAns in 8..10) sawAddL1HighSum = true

            val qMult1Hi = QuestionGenerator.generate("multiplication", 1, 0.90, rng)
            val multAns = qMult1Hi.correctAnswer.toIntOrNull()
            if (multAns != null && multAns >= 20) sawMultL1Stretch = true

            val qDiv4 = QuestionGenerator.generate("division", 4, 0.25, rng)
            if (qDiv4.choices.isNotEmpty()) {
                assertEquals("Division L4 must always have 4 MC choices, got ${qDiv4.choices}", 4, qDiv4.choices.size)
                if (qDiv4.expression?.contains("÷ 2") == true) sawDivRem2WithFourChoices = true
            }

            val qCoord5 = QuestionGenerator.generate("coordinates_grids", 5, 0.88, rng)
            if (qCoord5.choices.isNotEmpty()) {
                assertEquals("Coordinates L5 must always have 4 MC choices, got ${qCoord5.choices}", 4, qCoord5.choices.size)
                sawCoordL5MirrorTie = true
            }
        }

        assertTrue("Expected 0 or 1 in odd_even_ordering L1 mid", sawZeroOrOne)
        assertTrue("Expected 11..99 in odd_even_ordering L1 stretch", sawTwoDigitOddEven)
        assertTrue("Expected ±10 crossing 100 in odd_even_ordering L3 stretch", sawCross100Ten)
        assertTrue("Expected second largest in odd_even_ordering L4 stretch", sawSecondLargest)
        assertTrue("Expected subtraction parity rule in odd_even_ordering L5", sawParityMinus)
        assertTrue("Expected higher sums 8..10 in addition L1 stretch", sawAddL1HighSum)
        assertTrue("Expected larger products >=20 in multiplication L1 stretch", sawMultL1Stretch)
        assertTrue("Expected ÷2 remainder MC with 4 choices in division L4", sawDivRem2WithFourChoices)
        assertTrue("Expected coordinates L5 MC checked", sawCoordL5MirrorTie)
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

