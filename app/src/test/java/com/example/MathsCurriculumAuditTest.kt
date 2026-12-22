package com.example

import com.example.audio.QuestionSpeechFormatter
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.generator.QuestionGenerator
import com.example.domain.model.InputMode
import com.example.domain.model.QuestionVisual
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Exhaustive automated audit of all 42 UK Primary Maths categories × 5 levels (210 levels):
 * - Curriculum ordering, startYearGroup monotonicity & prerequisite DAG integrity
 * - Mathematical, grammatical, and visual diagram invariants across 25,000+ generated questions
 * - Regression guards for previously broken/duplicate/ambiguous levels
 * - Question pool variability across all 210 levels to prevent repeats
 */
class MathsCurriculumAuditTest {

    @Test
    fun `maths curriculum ordering aligns strictly with difficulty rank and prerequisites`() {
        val cats = CurriculumRegistry.categories
        assertEquals("Expected 42 Maths categories", 42, cats.size)

        val orders = cats.map { it.curriculumOrder }
        assertEquals("curriculumOrder must be strictly 1..42 in sequence", (1..42).toList(), orders)

        val byId = cats.associateBy { it.id }
        for (i in 1 until cats.size) {
            val prev = cats[i - 1]
            val curr = cats[i]
            assertTrue(
                "Category ${curr.id} (order ${curr.curriculumOrder}, rank ${curr.baseDifficultyRank}) " +
                    "must have higher baseDifficultyRank than ${prev.id} (order ${prev.curriculumOrder}, rank ${prev.baseDifficultyRank})",
                curr.baseDifficultyRank > prev.baseDifficultyRank
            )
        }

        for (cat in cats) {
            assertEquals("Category ${cat.id} must have exactly 5 level titles", 5, cat.levelTitles.size)
            assertTrue("All level titles for ${cat.id} must be non-blank", cat.levelTitles.all { it.isNotBlank() })
            assertEquals(
                "All level titles for ${cat.id} must be distinct: ${cat.levelTitles}",
                5,
                cat.levelTitles.distinct().size
            )
            for (prereq in cat.prerequisites) {
                val parent = byId[prereq.categoryId]
                assertTrue("Missing prerequisite ${prereq.categoryId} on ${cat.id}", parent != null)
                assertTrue("Prerequisite minLevel out of range on ${cat.id}", prereq.minLevel in 1..5)
                assertTrue(
                    "Prerequisite ${parent!!.id} (order ${parent.curriculumOrder}) must precede ${cat.id} (order ${cat.curriculumOrder})",
                    parent.curriculumOrder < cat.curriculumOrder
                )
                assertTrue(
                    "Prerequisite ${parent.id} (Y${parent.startYearGroup}) must not start later than ${cat.id} (Y${cat.startYearGroup})",
                    parent.startYearGroup <= cat.startYearGroup
                )
            }
        }
    }

    @Test
    fun `all 210 maths levels satisfy math visual and input invariants with no broken questions`() {
        val rng = Random(20261216)
        val fracRegex = Regex("""^\d+/\d+$""")

        for (cat in CurriculumRegistry.categories) {
            for (lvl in 1..5) {
                repeat(120) { iter ->
                    val scale = 0.10 + (iter % 10) * 0.095
                    val q = QuestionGenerator.generate(cat.id, lvl, scale, rng)
                    val tag = "${cat.id} L$lvl (scale=${"%.2f".format(scale)}, prompt='${q.prompt}', expr='${q.expression}', ans='${q.correctAnswer}')"

                    assertEquals(cat.id, q.categoryId)
                    assertEquals(lvl, q.level)
                    assertTrue("Blank prompt in $tag", q.prompt.isNotBlank())
                    assertTrue("Blank answer in $tag", q.correctAnswer.isNotBlank())
                    assertTrue("Blank explanation in $tag", q.explanation.isNotBlank())
                    assertTrue("Scale ${q.relativeScale} out of [0.05, 1.0] in $tag", q.relativeScale in 0.05..1.0)
                    assertFalse("Currency prefix '£' must not be in unitSuffix (renders after number) in $tag", q.unitSuffix == "£")

                    if (q.inputMode == InputMode.NUMBER_PAD) {
                        assertFalse("Negative NUMBER_PAD answer in $tag", q.correctAnswer.startsWith("-"))
                        if (q.correctAnswer.contains(".")) {
                            assertTrue("Decimal NUMBER_PAD answer requires allowDecimal=true in $tag", q.allowDecimal)
                        }
                    }

                    if (q.inputMode == InputMode.MULTIPLE_CHOICE) {
                        assertTrue("MC needs >= 2 choices in $tag", q.choices.size >= 2)
                        assertTrue("MC choices must contain correctAnswer in $tag: ${q.choices}", q.correctAnswer in q.choices)
                        assertEquals("Duplicate MC choices in $tag: ${q.choices}", q.choices.size, q.choices.distinct().size)

                        if (q.choices.all { fracRegex.matches(it) }) {
                            val reduced = q.choices.map { reducedFrac(it) }
                            assertEquals(
                                "Equivalent fraction choices detected in $tag: ${q.choices}",
                                q.choices.size,
                                reduced.distinct().size
                            )
                        }
                    }

                    // Visual invariants
                    when (val v = q.visual) {
                        is QuestionVisual.BeakerDiagram -> {
                            assertTrue("Beaker maxMl > 0 in $tag", v.maxMl > 0)
                            assertTrue("Beaker stepMl > 0 in $tag", v.stepMl > 0)
                            assertTrue("Beaker minorStepMl > 0 in $tag", v.minorStepMl > 0)
                            assertEquals("Beaker stepMl must divide by minorStepMl in $tag", 0, v.stepMl % v.minorStepMl)
                            assertTrue("Beaker filledMl (${v.filledMl}) out of range in $tag", v.filledMl in v.minorStepMl..v.maxMl)
                            assertEquals("Beaker filledMl (${v.filledMl}) must sit on minorStepMl (${v.minorStepMl}) tick in $tag", 0, v.filledMl % v.minorStepMl)
                        }
                        is QuestionVisual.RulerDiagram -> {
                            assertTrue("Ruler startCm >= 0 in $tag", v.startCm >= 0f)
                            assertTrue("Ruler startCm < endCm in $tag", v.startCm < v.endCm)
                            assertTrue("Ruler endCm <= maxCm in $tag", v.endCm <= v.maxCm.toFloat())
                        }
                        is QuestionVisual.DialScaleDiagram -> {
                            assertTrue("Dial maxGrams > 0 in $tag", v.maxGrams > 0)
                            assertTrue("Dial stepGrams > 0 in $tag", v.stepGrams > 0)
                            assertTrue("Dial pointerGrams out of range in $tag", v.pointerGrams in 1..v.maxGrams)
                            assertEquals("Dial pointerGrams must sit on stepGrams tick in $tag", 0, v.pointerGrams % v.stepGrams)
                        }
                        is QuestionVisual.BarChartDiagram -> {
                            assertEquals("BarChart labels/values mismatch in $tag", v.labels.size, v.values.size)
                            assertTrue("BarChart values out of 1..${v.maxScale} in $tag: ${v.values}", v.values.all { it in 1..v.maxScale })
                            if (cat.id == "data_charts" && lvl in listOf(1, 2)) {
                                assertEquals("data_charts L$lvl should use stepScale=1 for exact reading in $tag", 1, v.stepScale)
                            }
                            if (cat.id == "data_charts" && lvl in listOf(3, 4)) {
                                assertTrue("BarChart scaled values must align with stepScale=${v.stepScale} in $tag: ${v.values}", v.values.all { it % v.stepScale == 0 })
                            }
                        }
                        is QuestionVisual.LineGraphDiagram -> {
                            assertEquals("LineGraph xLabels/yValues mismatch in $tag", v.xLabels.size, v.yValues.size)
                            assertTrue("LineGraph yValues out of 0..${v.maxY} in $tag: ${v.yValues}", v.yValues.all { it in 0..v.maxY })
                            assertTrue("LineGraph stepY > 0 in $tag", v.stepY > 0)
                        }
                        is QuestionVisual.TriangleAnglesDiagram -> {
                            assertTrue("Triangle angles invalid (${v.angleA}, ${v.angleB}) in $tag", v.angleA > 0 && v.angleB > 0 && v.angleA + v.angleB < 180)
                        }
                        is QuestionVisual.FractionDiagram -> {
                            assertTrue("FractionDiagram invalid (${v.numerator}/${v.denominator}) in $tag", v.numerator in 1 until v.denominator)
                        }
                        is QuestionVisual.CalendarDiagram -> {
                            assertTrue("Calendar daysInMonth invalid in $tag", v.daysInMonth in 28..31)
                            assertTrue("Calendar highlightDay (${v.highlightDay}) invalid in $tag", v.highlightDay in 1..v.daysInMonth)
                            assertTrue("Calendar startWeekdayIndex invalid in $tag", v.startWeekdayIndex in 0..6)
                        }
                        is QuestionVisual.PieChartDiagram -> {
                            assertEquals("PieChart labels/values mismatch in $tag", v.sliceLabels.size, v.sliceValues.size)
                            assertTrue("PieChart sliceValues must be positive in $tag", v.sliceValues.all { it > 0 })
                        }
                        is QuestionVisual.CuboidVolumeDiagram -> {
                            assertTrue("Cuboid dimensions must be positive in $tag", v.length > 0 && v.width > 0 && v.height > 0)
                        }
                        is QuestionVisual.ThermometerDiagram -> {
                            assertTrue("Thermometer currentTemp out of range in $tag", v.currentTemp in v.minTemp..v.maxTemp)
                        }
                        is QuestionVisual.CoordinateGridDiagram -> {
                            assertTrue("Coordinate point out of range in $tag", v.pointX in v.minCoord..v.maxCoord && v.pointY in v.minCoord..v.maxCoord)
                        }
                        is QuestionVisual.TallyChartDiagram -> {
                            assertEquals("Tally labels/counts mismatch in $tag", v.labels.size, v.counts.size)
                            assertTrue("Tally counts must be positive in $tag", v.counts.all { it > 0 })
                        }
                        is QuestionVisual.PictogramDiagram -> {
                            assertEquals("Pictogram labels/values mismatch in $tag", v.labels.size, v.values.size)
                            assertTrue("Pictogram keyUnit must be positive in $tag", v.keyUnit > 0)
                            assertTrue("Pictogram values must be positive in $tag", v.values.all { it > 0 })
                        }
                        is QuestionVisual.VennDiagram -> {
                            assertTrue("Venn labels must be non-blank in $tag", v.leftLabel.isNotBlank() && v.rightLabel.isNotBlank())
                            assertTrue("Venn diagram must contain at least one item in $tag", (v.leftOnly + v.both + v.rightOnly + v.outside).isNotEmpty())
                        }
                        is QuestionVisual.RectilinearLShapeDiagram -> {
                            assertTrue("L-shape outer must exceed notch in $tag", v.totalWidth > v.cutWidth && v.totalHeight > v.cutHeight)
                            assertTrue("L-shape notch must be positive in $tag", v.cutWidth > 0 && v.cutHeight > 0)
                        }
                        is QuestionVisual.TriangleAreaDiagram -> {
                            assertTrue("Triangle dimensions must be positive in $tag", v.base > 0 && v.height > 0)
                        }
                        is QuestionVisual.ParallelogramAreaDiagram -> {
                            assertTrue("Parallelogram dimensions must be positive in $tag", v.base > 0 && v.height > 0)
                        }
                        else -> Unit
                    }

                    // Specific regression guards
                    if (cat.id == "counting" && lvl == 1) {
                        assertFalse("Plural grammar bug in $tag", q.prompt.contains("1 lily pads") || q.prompt.contains("1 frogspawn eggs"))
                    }
                    if (cat.id == "uk_money" && lvl == 2) {
                        val pence = q.correctAnswer.toIntOrNull() ?: 0
                        assertTrue("UK Money L2 ('Coins to 99p') must stay <= 99p, got $pence in $tag", pence in 1..99)
                    }
                    if (cat.id == "measurement_length" && lvl == 4) {
                        assertFalse("Measurement Length L4 should not duplicate BeakerDiagram in $tag", q.visual is QuestionVisual.BeakerDiagram)
                    }
                    if (cat.id == "division" && lvl == 4) {
                        assertFalse("Remainder 'r 0' should never appear in $tag", q.choices.any { it.endsWith("r 0") } || q.correctAnswer.endsWith("r 0"))
                    }
                    if (cat.id == "division" && lvl == 5) {
                        assertFalse("Division L5 should not duplicate Prime Numbers in $tag", q.prompt.contains("PRIME", ignoreCase = true))
                    }
                    if (cat.id == "symmetry_3d" && lvl == 2) {
                        assertFalse("Awkward wording 'regular rectangle' in $tag", q.prompt.contains("regular rectangle", ignoreCase = true))
                    }
                    if (cat.id == "decimals_percent" && lvl == 2) {
                        assertTrue("Decimal Sums L2 expression must contain decimals in $tag", q.expression?.contains(".") == true)
                        assertTrue("Decimal Sums L2 answer must contain decimal in $tag", q.correctAnswer.contains("."))
                    }
                    if (cat.id == "algebra_ratio" && lvl == 5) {
                        assertFalse("Algebra & Ratio L5 should not duplicate BIDMAS in $tag", q.prompt.contains("order of operations", ignoreCase = true))
                    }
                    if (cat.id == "place_value" && lvl == 5) {
                        val n = q.expression?.replace(",", "")?.trim()?.toIntOrNull()
                        val roundingText = "${q.prompt} ${q.focusText.orEmpty()}"
                        if (n != null) {
                            when {
                                roundingText.contains("nearest 1,000") -> assertTrue("Already rounded to 1,000 in $tag", n % 1000 != 0)
                                roundingText.contains("nearest 100") -> assertTrue("Already rounded to 100 in $tag", n % 100 != 0)
                                roundingText.contains("nearest 10") -> assertTrue("Already rounded to 10 in $tag", n % 10 != 0)
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun `updated level splits actually cover their promised topic variety`() {
        val rng = Random(777)

        // calendar_dates L2 ("Months & Seasons") must include Seasons
        val calL2Text = (1..80).map {
            val q = QuestionGenerator.generate("calendar_dates", 2, 0.5, rng)
            "${q.prompt} ${q.focusText.orEmpty()}"
        }
        assertTrue("calendar_dates L2 should include UK seasons questions", calL2Text.any { it.contains("season", ignoreCase = true) })

        // bidmas_order L2 ("× Before + and −") must include subtraction
        val bidmasL2Exprs = (1..80).map { QuestionGenerator.generate("bidmas_order", 2, 0.7, rng).expression.orEmpty() }
        assertTrue("bidmas_order L2 should include subtraction (−)", bidmasL2Exprs.any { it.contains("−") })

        // fractions L5 ("Add & Subtract") must include both + and −
        val fracL5Exprs = (1..80).map { QuestionGenerator.generate("fractions", 5, 0.6, rng).expression.orEmpty() }
        assertTrue("fractions L5 should include addition (+)", fracL5Exprs.any { it.contains("+") })
        assertTrue("fractions L5 should include subtraction (−)", fracL5Exprs.any { it.contains("−") })

        // data_charts L5 ("Totals & Mean") must include both Totals and Mean
        val chartL5Low = (1..30).map {
            val q = QuestionGenerator.generate("data_charts", 5, 0.30, rng)
            "${q.prompt} ${q.focusText.orEmpty()}"
        }
        val chartL5High = (1..30).map {
            val q = QuestionGenerator.generate("data_charts", 5, 0.75, rng)
            "${q.prompt} ${q.focusText.orEmpty()}"
        }
        assertTrue("data_charts L5 low scale should ask Totals", chartL5Low.any { it.contains("TOTAL", ignoreCase = true) })
        assertTrue("data_charts L5 high scale should ask Mean", chartL5High.any { it.contains("mean", ignoreCase = true) })

        // volume_cuboids L4 ("Cubes & Cuboids") must include both cubes and cuboids
        val volL4Text = (1..60).map {
            val q = QuestionGenerator.generate("volume_cuboids", 4, 0.6, rng)
            "${q.prompt} ${q.focusText.orEmpty()} ${q.explanation}"
        }
        assertTrue("volume_cuboids L4 should include cubes", volL4Text.any { it.contains("cube", ignoreCase = true) && !it.contains("cuboid", ignoreCase = true) })
        assertTrue("volume_cuboids L4 should include cuboids", volL4Text.any { it.contains("cuboid", ignoreCase = true) })

        // timetables_graphs L5 ("Pie Charts") should include percentage-labelled pie charts and 360° pie angles
        val pieL5Questions = (1..80).map { QuestionGenerator.generate("timetables_graphs", 5, 0.85, rng) }
        val pieL5Visuals = pieL5Questions.mapNotNull { it.visual as? QuestionVisual.PieChartDiagram }
        assertTrue("timetables_graphs L5 should include percentage pie charts", pieL5Visuals.any { it.showPercentLabels })
        assertTrue("timetables_graphs L5 should include 360° pie angle questions", pieL5Questions.any { it.unitSuffix == "°" })

        // time_clocks L4 must include Roman numeral clocks; L5 must include unit conversions
        val romanClocks = (1..80).mapNotNull { QuestionGenerator.generate("time_clocks", 4, 0.5, rng).visual as? QuestionVisual.AnalogueClock }
        assertTrue("time_clocks L4 should include Roman numeral clocks", romanClocks.any { it.useRomanNumerals })
        val timeL5Units = (1..80).mapNotNull { QuestionGenerator.generate("time_clocks", 5, 0.5, rng).unitSuffix }
        assertTrue("time_clocks L5 should include seconds/hours conversions", timeL5Units.any { it == "secs" || it == "hrs" })

        // uk_money L3 must visually render UK banknotes alongside coins in UkCoinsDiagram
        val moneyL3Questions = (1..60).map { QuestionGenerator.generate("uk_money", 3, 0.5, rng) }
        val moneyL3Visuals = moneyL3Questions.mapNotNull { it.visual as? QuestionVisual.UkCoinsDiagram }
        assertTrue("uk_money L3 should render UK banknotes visually in UkCoinsDiagram", moneyL3Visuals.any { it.notesPounds.isNotEmpty() })
        for (q in moneyL3Questions) {
            val diagram = q.visual as? QuestionVisual.UkCoinsDiagram
            if (diagram != null && diagram.notesPounds.isNotEmpty()) {
                assertTrue("Banknotes must be valid UK polymer denominations", diagram.notesPounds.all { it in setOf(5, 10, 20, 50) })
                assertFalse("uk_money L3 prompt must NOT leak specific banknote values: '${q.prompt}'", Regex("£\\d+").containsMatchIn(q.prompt))
            }
        }

        // factors_primes L5 must include prime factors
        val fpL5Text = (1..60).map {
            val q = QuestionGenerator.generate("factors_primes", 5, 0.6, rng)
            "${q.prompt} ${q.focusText.orEmpty()}"
        }
        assertTrue("factors_primes L5 should include prime factor questions", fpL5Text.any { it.contains("PRIME FACTOR", ignoreCase = true) })

        // powers_of_ten L4 & L5 must include decimals ×/÷ 1000
        val p10L4Exprs = (1..40).map { QuestionGenerator.generate("powers_of_ten", 4, 0.85, rng).expression.orEmpty() }
        val p10L5Exprs = (1..60).map { QuestionGenerator.generate("powers_of_ten", 5, 0.85, rng).expression.orEmpty() }
        assertTrue("powers_of_ten L4 should include decimals × 1000", p10L4Exprs.any { it.contains("× 1000") })
        assertTrue("powers_of_ten L5 should include ÷ 1000", p10L5Exprs.any { it.contains("÷ 1000") })

        // angles_triangles_circles L3 must include vertically opposite angles
        val angleL3Text = (1..60).map {
            val q = QuestionGenerator.generate("angles_triangles_circles", 3, 0.5, rng)
            "${q.prompt} ${q.focusText.orEmpty()}"
        }
        assertTrue("angles_triangles_circles L3 should include vertically opposite angles", angleL3Text.any { it.contains("cross", ignoreCase = true) || it.contains("opposite", ignoreCase = true) })

        // algebra_ratio L1 function machines, L4 formulae, L5 two unknowns
        val algL1Text = (1..60).map {
            val q = QuestionGenerator.generate("algebra_ratio", 1, 0.7, rng)
            "${q.prompt} ${q.focusText.orEmpty()}"
        }
        val algL4Text = (1..60).map {
            val q = QuestionGenerator.generate("algebra_ratio", 4, 0.6, rng)
            "${q.prompt} ${q.focusText.orEmpty()} ${q.expression.orEmpty()}"
        }
        val algL5Exprs = (1..60).map { QuestionGenerator.generate("algebra_ratio", 5, 0.7, rng).expression.orEmpty() }
        assertTrue("algebra_ratio L1 should include function machines", algL1Text.any { it.contains("function machine", ignoreCase = true) })
        assertTrue("algebra_ratio L4 should include formulae", algL4Text.any { it.contains("formula", ignoreCase = true) || it.contains("T =") || it.contains("C =") })
        assertTrue("algebra_ratio L5 should include two-unknown equations", algL5Exprs.any { it.contains("a + b") })

        // All 8 new UK KS1/KS2 statutory gap categories must exist and produce rich visuals/content
        val newGapIds = listOf(
            "odd_even_ordering",
            "pictograms_tallies",
            "lines_polygons",
            "large_numbers_rounding",
            "decimal_mastery",
            "fraction_operations",
            "area_perimeter_plus",
            "ratio_proportion"
        )
        for (newId in newGapIds) {
            assertTrue("New category $newId should be registered", CurriculumRegistry.categories.any { it.id == newId })
        }
    }

    @Test
    fun `all 210 maths levels keep top prompts generic and place facts centrally in focus`() {
        val rng = Random(20261220)
        val currencyRegex = Regex("£\\d+|\\b\\d+p\\b")
        val violations = mutableListOf<String>()

        for (cat in CurriculumRegistry.categories) {
            for (lvl in 1..5) {
                repeat(40) { iter ->
                    val scale = 0.12 + (iter % 8) * 0.11
                    val q = QuestionGenerator.generate(cat.id, lvl, scale, rng)
                    val tag = "${cat.id} L$lvl"
                    if (q.prompt.contains('\n')) {
                        violations += "$tag prompt contains newline: '${q.prompt}'"
                    }
                    if (currencyRegex.containsMatchIn(q.prompt)) {
                        violations += "$tag prompt contains specific currency amount: '${q.prompt}'"
                    }
                    if (q.prompt.contains('=')) {
                        violations += "$tag prompt contains equation '=': '${q.prompt}'"
                    }
                    if (q.prompt.length > 95) {
                        violations += "$tag prompt too long (${q.prompt.length} chars): '${q.prompt}'"
                    }
                    val hasCentralFocus = q.visual != null || !q.expression.isNullOrBlank() || !q.focusText.isNullOrBlank()
                    if (!hasCentralFocus) {
                        violations += "$tag missing central focus (visual/expression/focusText): '${q.prompt}'"
                    }
                }
            }
        }

        assertTrue(
            "Found Maths prompt/focus violations (${violations.size}):\n" + violations.take(15).joinToString("\n"),
            violations.isEmpty()
        )

        // Speech formatter speaks focusText for Maths word problems without duplicating prompt
        val sampleMoneyChange = QuestionGenerator.generate("uk_money", 4, 0.5, Random(42))
        val spoken = QuestionSpeechFormatter.format(sampleMoneyChange)
        val focus = sampleMoneyChange.focusText
        assertTrue("uk_money L4 should carry question details in focusText", !focus.isNullOrBlank())
        val expectedSpokenFocus = QuestionSpeechFormatter.humanizeMathText(focus!!).trimEnd('.')
        assertTrue(
            "Spoken Maths text should include focusText '$expectedSpokenFocus': '$spoken'",
            spoken.contains(expectedSpokenFocus, ignoreCase = true)
        )
    }

    @Test
    fun `every single maths level across all 42 categories has strong question variability`() {
        val rng = Random(98765)
        val lowVarietyFailures = mutableListOf<String>()

        for (cat in CurriculumRegistry.categories) {
            for (lvl in 1..5) {
                val signatures = mutableSetOf<String>()
                repeat(160) { i ->
                    val scale = 0.12 + (i % 9) * 0.10
                    val q = QuestionGenerator.generate(cat.id, lvl, scale, rng)
                    signatures += AdaptiveEngine.questionSignature(q)
                }
                if (signatures.size < 10) {
                    lowVarietyFailures += "${cat.id} L$lvl (${cat.levelTitles[lvl - 1]}): only ${signatures.size} distinct questions"
                }
            }
        }

        assertTrue(
            "Found Maths levels with insufficient question variety (< 10 distinct):\n" + lowVarietyFailures.joinToString("\n"),
            lowVarietyFailures.isEmpty()
        )
    }

    @Test
    fun `maths audit regression checks prevent leaks grammar bugs and impossible values`() {
        val rng = Random(20261222)

        // 1. multiplication L1 never emits an ArrayGrid with 0 rows or 0 columns
        repeat(120) { i ->
            val q = QuestionGenerator.generate("multiplication", 1, 0.10 + (i % 9) * 0.10, rng)
            val arr = q.visual as? QuestionVisual.ArrayGrid
            if (arr != null) {
                assertTrue("ArrayGrid rows/cols must be > 0, got ${arr.rows}x${arr.cols}", arr.rows > 0 && arr.cols > 0)
            }
        }

        // 2. division L4 never includes r 0 in choices
        repeat(80) { i ->
            val q = QuestionGenerator.generate("division", 4, 0.15 + (i % 8) * 0.10, rng)
            assertFalse("division L4 should never offer r 0: ${q.choices}", q.choices.any { it.endsWith("r 0") })
        }

        // 3. shapes_geometry L3 uses "an acute" / "an obtuse"
        repeat(80) { i ->
            val q = QuestionGenerator.generate("shapes_geometry", 3, 0.15 + (i % 8) * 0.10, rng)
            assertFalse("Grammar bug in shapes_geometry L3: ${q.explanation}", q.explanation.contains("a acute") || q.explanation.contains("a obtuse"))
        }

        // 4. uk_money L4 & L5 use "an" before vowel-starting items
        for (lvl in listOf(4, 5)) {
            repeat(100) { i ->
                val q = QuestionGenerator.generate("uk_money", lvl, 0.15 + (i % 8) * 0.10, rng)
                val text = q.focusText.orEmpty()
                assertFalse("Article bug in uk_money L$lvl: $text", text.contains("A apple") || text.contains("A art set") || text.contains("a art set"))
            }
        }

        // 5. calendar_dates L4 February clarifies non-leap year
        repeat(120) {
            val q = QuestionGenerator.generate("calendar_dates", 4, 0.15, rng)
            val text = q.focusText.orEmpty()
            if (text.contains("February")) {
                assertTrue("February days question must clarify non-leap year: $text", text.contains("non-leap", ignoreCase = true))
            }
        }

        // 6. timetables_graphs L1 does not spotlight the answer cell, and L4 growth is strictly positive
        repeat(80) { i ->
            val q1 = QuestionGenerator.generate("timetables_graphs", 1, 0.15 + (i % 8) * 0.10, rng)
            val table = q1.visual as QuestionVisual.TimetableDiagram
            assertEquals("timetables_graphs L1 must not highlight answer row", -1, table.highlightRow)
            assertEquals("timetables_graphs L1 must not highlight answer col", -1, table.highlightCol)

            val q4 = QuestionGenerator.generate("timetables_graphs", 4, 0.15 + (i % 8) * 0.10, rng)
            assertTrue("timetables_graphs L4 change must be > 0, got ${q4.correctAnswer}", q4.correctAnswer.toInt() > 0)
        }

        // 7. angles_triangles_circles L1 pure vocab definitions do not attach a leaking diagram
        repeat(80) {
            val q = QuestionGenerator.generate("angles_triangles_circles", 1, 0.15, rng)
            if (q.inputMode == InputMode.MULTIPLE_CHOICE) {
                assertTrue("Circle vocab definition should not attach leaking CircleMeasureDiagram", q.visual == null)
            }
        }

        // 8. lines_polygons L4 mid tier mixes angle types (not 100% Reflex)
        val lpL4Answers = (1..80).map { QuestionGenerator.generate("lines_polygons", 4, 0.50, rng).correctAnswer }.toSet()
        assertTrue("lines_polygons L4 mid tier should mix Reflex with other angle types: $lpL4Answers", lpL4Answers.size >= 3)

        // 9. ratio_proportion L5 low tier specifies "long and ... wide"
        repeat(80) {
            val q = QuestionGenerator.generate("ratio_proportion", 5, 0.15, rng)
            val text = q.focusText.orEmpty()
            if (text.contains("rectangle", ignoreCase = true)) {
                assertTrue("ratio_proportion L5 rectangle must specify long and wide: $text", text.contains("long and") && text.contains("wide"))
            }
        }
    }

    private fun reducedFrac(s: String): Pair<Int, Int> {
        val parts = s.split("/")
        val n = parts[0].toInt()
        val d = parts[1].toInt()
        var a = n
        var b = d
        while (b != 0) {
            val t = a % b
            a = b
            b = t
        }
        return (n / a) to (d / a)
    }
}
