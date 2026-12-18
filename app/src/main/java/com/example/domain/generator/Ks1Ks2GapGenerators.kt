package com.example.domain.generator

import com.example.domain.model.InputMode
import com.example.domain.model.LineRelationType
import com.example.domain.model.MathQuestion
import com.example.domain.model.PolygonKind
import com.example.domain.model.QuestionVisual
import com.example.domain.model.Solid3DType
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

internal fun nextId(prefix: String): String = "${prefix}_${java.util.UUID.randomUUID()}"

/**
 * Generators for UK KS1 & Lower-KS2 National Curriculum gap categories:
 * 1. odd_even_ordering (Y1–Y3: odd/even, ordinals, number words, 1/10 more/less, ordering, parity rules)
 * 2. pictograms_tallies (Y2–Y5: tally charts, scaled pictograms, half-symbols, Venn diagrams, two-way tables)
 * 3. lines_polygons (Y3–Y6: horizontal/vertical/parallel/perpendicular, triangles, quadrilaterals, regular/reflex, 3D nets)
 * 4. large_numbers_rounding (Y4–Y6: 4-digit to 10,000,000 place value, rounding to 10k/100k/1m, ordering & estimation)
 */
object Ks1Ks2GapGenerators {

    private val ukNumberFormat: NumberFormat
        get() = NumberFormat.getIntegerInstance(Locale.UK)

    private fun fmtUk(n: Int): String = ukNumberFormat.format(n)

    private val numberWordsTo20 = listOf(
        "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
        "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen", "twenty"
    )

    private val tensWords = mapOf(
        20 to "twenty", 30 to "thirty", 40 to "forty", 50 to "fifty",
        60 to "sixty", 70 to "seventy", 80 to "eighty", 90 to "ninety"
    )

    private val ordinalWords = listOf(
        "first", "second", "third", "fourth", "fifth", "sixth", "seventh", "eighth", "ninth", "tenth",
        "eleventh", "twelfth", "thirteenth", "fourteenth", "fifteenth", "sixteenth", "seventeenth", "eighteenth", "nineteenth", "twentieth"
    )

    private fun ordinalSuffix(n: Int): String = when {
        n % 100 in 11..13 -> "${n}th"
        n % 10 == 1 -> "${n}st"
        n % 10 == 2 -> "${n}nd"
        n % 10 == 3 -> "${n}rd"
        else -> "${n}th"
    }

    private fun numberToUkWords(n: Int): String {
        if (n in 0..20) return numberWordsTo20[n]
        val t = (n / 10) * 10
        val u = n % 10
        val tWord = tensWords[t] ?: return n.toString()
        return if (u == 0) tWord else "$tWord-${numberWordsTo20[u]}"
    }

    // ==================== 1. ODD, EVEN & ORDERING ====================

    fun generateOddEvenOrdering(level: Int, targetScale: Double, rng: Random): MathQuestion {
        return when (level) {
            1 -> {
                val variant = rng.nextInt(3)
                if (variant == 0) {
                    val n = if (targetScale < 0.5) rng.nextInt(2, 11) else rng.nextInt(5, 13)
                    val isEven = n % 2 == 0
                    val ans = if (isEven) "Even" else "Odd"
                    val pairs = n / 2
                    val rem = n % 2
                    val groups = buildList {
                        repeat(pairs) { add(2) }
                        if (rem == 1) add(1)
                    }
                    MathQuestion(
                        id = nextId("oe"),
                        categoryId = "odd_even_ordering",
                        level = 1,
                        relativeScale = 0.25,
                        prompt = "Count the pond counters. Is $n odd or even?",
                        visual = QuestionVisual.DotCluster(groups = groups, dotColorIndex = rng.nextInt(4)),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = listOf("Even", "Odd"),
                        explanation = if (isEven) "$n makes $pairs equal pairs with none left over, so it is even." else "$n makes $pairs pairs with 1 left over, so it is odd."
                    )
                } else if (variant == 1) {
                    val n = rng.nextInt(1, 21)
                    val ans = if (n % 2 == 0) "Even" else "Odd"
                    MathQuestion(
                        id = nextId("oe"),
                        categoryId = "odd_even_ordering",
                        level = 1,
                        relativeScale = 0.42,
                        prompt = "Is this number odd or even?",
                        expression = "$n",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = listOf("Even", "Odd"),
                        explanation = "Even numbers end in 0, 2, 4, 6 or 8. Odd numbers end in 1, 3, 5, 7 or 9. So $n is ${ans.lowercase()}."
                    )
                } else {
                    val askEven = rng.nextBoolean()
                    val evens = (2..20 step 2).shuffled(rng)
                    val odds = (1..19 step 2).shuffled(rng)
                    val correct = if (askEven) evens.first() else odds.first()
                    val distractors = if (askEven) odds.take(3) else evens.take(3)
                    val choices = (distractors + correct).map { it.toString() }.shuffled(rng)
                    MathQuestion(
                        id = nextId("oe"),
                        categoryId = "odd_even_ordering",
                        level = 1,
                        relativeScale = 0.58,
                        prompt = if (askEven) "Which of these numbers is EVEN?" else "Which of these numbers is ODD?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct.toString(),
                        choices = choices,
                        explanation = if (askEven) "$correct can be shared equally into 2 groups, so it is even." else "$correct cannot be shared equally into 2 whole groups, so it is odd."
                    )
                }
            }
            2 -> {
                val variant = rng.nextInt(3)
                if (variant == 0) {
                    // Number words to figures (Y1/Y2 statutory)
                    val n = if (targetScale < 0.5) rng.nextInt(11, 21) else rng.nextInt(21, 99)
                    val word = numberToUkWords(n)
                    MathQuestion(
                        id = nextId("oe"),
                        categoryId = "odd_even_ordering",
                        level = 2,
                        relativeScale = if (n <= 20) 0.35 else 0.62,
                        prompt = "Write this number word in figures:",
                        expression = word.replaceFirstChar { it.uppercase() },
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = n.toString(),
                        explanation = "'$word' written in digits is $n."
                    )
                } else if (variant == 1) {
                    // Ordinal word <-> shorthand (1st..20th)
                    val pos = if (targetScale < 0.5) rng.nextInt(1, 11) else rng.nextInt(1, 21)
                    val word = ordinalWords[pos - 1]
                    val ans = ordinalSuffix(pos)
                    val distractorNums = (1..20).filter { it != pos }.shuffled(rng).take(3)
                    val choices = (distractorNums.map { ordinalSuffix(it) } + ans).shuffled(rng)
                    MathQuestion(
                        id = nextId("oe"),
                        categoryId = "odd_even_ordering",
                        level = 2,
                        relativeScale = 0.45,
                        prompt = "Which ordinal matches the word '$word'?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = choices,
                        explanation = "'$word' is written as $ans."
                    )
                } else {
                    // Position in a queue
                    val pos = rng.nextInt(2, 16)
                    val after = rng.nextBoolean()
                    val ansNum = if (after) pos + 1 else pos - 1
                    val ans = ordinalSuffix(ansNum)
                    val distractors = listOf(pos, ansNum + 1, (ansNum - 1).coerceAtLeast(1), pos + 2)
                        .distinct()
                        .filter { it != ansNum }
                        .take(3)
                    val choices = (distractors.map { ordinalSuffix(it) } + ans).shuffled(rng)
                    MathQuestion(
                        id = nextId("oe"),
                        categoryId = "odd_even_ordering",
                        level = 2,
                        relativeScale = 0.52,
                        prompt = if (after) {
                            "A frog is ${ordinalSuffix(pos)} in the race. What place is right AFTER it?"
                        } else {
                            "A frog is ${ordinalSuffix(pos)} in the race. What place is right BEFORE it?"
                        },
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = choices,
                        explanation = if (after) "Right after ${ordinalSuffix(pos)} comes $ans." else "Right before ${ordinalSuffix(pos)} comes $ans."
                    )
                }
            }
            3 -> {
                val useTen = targetScale >= 0.45 || rng.nextBoolean()
                val more = rng.nextBoolean()
                if (!useTen) {
                    // 1 more / 1 less (include boundary numbers like 19, 29, 30, 50)
                    val n = if (rng.nextInt(3) == 0) {
                        val base = rng.nextInt(1, 10) * 10
                        if (more) base - 1 else base
                    } else {
                        rng.nextInt(5, 99)
                    }
                    val ans = if (more) n + 1 else n - 1
                    MathQuestion(
                        id = nextId("oe"),
                        categoryId = "odd_even_ordering",
                        level = 3,
                        relativeScale = if (n % 10 == 0 || n % 10 == 9) 0.55 else 0.35,
                        prompt = if (more) "What is 1 more than $n?" else "What is 1 less than $n?",
                        expression = if (more) "$n + 1 = ?" else "$n − 1 = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = if (more) "1 more than $n is $ans." else "1 less than $n is $ans."
                    )
                } else {
                    val n = if (more) rng.nextInt(12, 90) else rng.nextInt(15, 99)
                    val ans = if (more) n + 10 else n - 10
                    MathQuestion(
                        id = nextId("oe"),
                        categoryId = "odd_even_ordering",
                        level = 3,
                        relativeScale = 0.62,
                        prompt = if (more) "What is 10 more than $n?" else "What is 10 less than $n?",
                        expression = if (more) "$n + 10 = ?" else "$n − 10 = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Adding or taking away 10 changes only the tens digit: $n ${if (more) "+" else "−"} 10 = $ans."
                    )
                }
            }
            4 -> {
                val askSmallest = rng.nextBoolean()
                val baseTens = rng.nextInt(2, 8)
                val a = baseTens * 10 + rng.nextInt(1, 9)
                val swapped = (a % 10) * 10 + (a / 10)
                val pool = mutableSetOf(a)
                if (swapped in 10..99) pool.add(swapped)
                while (pool.size < 4) {
                    val candidate = (baseTens + rng.nextInt(-1, 3)).coerceIn(1, 9) * 10 + rng.nextInt(0, 10)
                    pool.add(candidate)
                }
                val nums = pool.toList().shuffled(rng)
                val sorted = nums.sorted()
                val variant = if (targetScale >= 0.65) rng.nextInt(2) else 0
                if (variant == 0) {
                    val ans = if (askSmallest) sorted.first() else sorted.last()
                    MathQuestion(
                        id = nextId("oe"),
                        categoryId = "odd_even_ordering",
                        level = 4,
                        relativeScale = 0.50,
                        prompt = if (askSmallest) "Which of these numbers is the SMALLEST?" else "Which of these numbers is the LARGEST?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans.toString(),
                        choices = nums.map { it.toString() },
                        explanation = "In order from smallest to largest: ${sorted.joinToString(", ")}. So $ans is the ${if (askSmallest) "smallest" else "largest"}."
                    )
                } else {
                    val ans = sorted[1]
                    MathQuestion(
                        id = nextId("oe"),
                        categoryId = "odd_even_ordering",
                        level = 4,
                        relativeScale = 0.72,
                        prompt = "Put these in order from smallest to largest:\n${nums.joinToString(", ")}\nWhich number comes SECOND?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans.toString(),
                        choices = nums.map { it.toString() },
                        explanation = "Smallest to largest is ${sorted.joinToString(", ")}, so $ans is second."
                    )
                }
            }
            else -> {
                val variant = rng.nextInt(3)
                if (variant == 0) {
                    // Odd/Even general rule
                    val rules = listOf(
                        Triple("Odd + Odd = ?", "Always even", "Two odd numbers have two leftover 1s that pair up to make an even total."),
                        Triple("Even + Even = ?", "Always even", "Adding two even numbers keeps every pair complete, so the answer is always even."),
                        Triple("Even + Odd = ?", "Always odd", "An even number plus an odd number always leaves 1 left over, so it is always odd."),
                        Triple("Odd − Odd = ?", "Always even", "Subtracting an odd number from an odd number cancels the extra 1, leaving an even number."),
                        Triple("Odd × Odd = ?", "Always odd", "An odd number of odd groups always makes an odd product (e.g. 3 × 5 = 15)."),
                        Triple("Even × Odd = ?", "Always even", "Multiplying any whole number by an even number makes an even product.")
                    )
                    val (expr, ans, exp) = rules[rng.nextInt(rules.size)]
                    MathQuestion(
                        id = nextId("oe"),
                        categoryId = "odd_even_ordering",
                        level = 5,
                        relativeScale = 0.70,
                        prompt = "What is always true about this calculation?",
                        expression = expr,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = listOf("Always even", "Always odd", "Sometimes even, sometimes odd").shuffled(rng),
                        explanation = exp
                    )
                } else if (variant == 1) {
                    // Big sum parity check without needing full addition
                    val a = rng.nextInt(111, 799)
                    val b = rng.nextInt(111, 799)
                    val sumEven = (a + b) % 2 == 0
                    val ans = if (sumEven) "Even" else "Odd"
                    MathQuestion(
                        id = nextId("oe"),
                        categoryId = "odd_even_ordering",
                        level = 5,
                        relativeScale = 0.65,
                        prompt = "Without doing the whole sum, is the answer odd or even?",
                        expression = "$a + $b",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = listOf("Even", "Odd"),
                        explanation = "Look at the ones digits: ${a % 10} + ${b % 10} = ${(a % 10) + (b % 10)}, which is ${ans.lowercase()}."
                    )
                } else {
                    // 3-digit ordering with close place-value digits
                    val h = rng.nextInt(2, 9)
                    val d1 = rng.nextInt(1, 9)
                    val d2 = ((d1 + rng.nextInt(1, 7)) % 9) + 1
                    val nums = listOf(
                        h * 100 + d1 * 10 + d2,
                        h * 100 + d2 * 10 + d1,
                        h * 100 + d1 * 10,
                        h * 100 + d2
                    ).distinct().let { list ->
                        val s = list.toMutableSet()
                        while (s.size < 4) s.add(h * 100 + rng.nextInt(1, 99))
                        s.toList().shuffled(rng)
                    }
                    val sorted = nums.sorted()
                    val askLargest = rng.nextBoolean()
                    val ans = if (askLargest) sorted.last() else sorted.first()
                    MathQuestion(
                        id = nextId("oe"),
                        categoryId = "odd_even_ordering",
                        level = 5,
                        relativeScale = 0.78,
                        prompt = if (askLargest) "Which 3-digit number is the LARGEST?" else "Which 3-digit number is the SMALLEST?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans.toString(),
                        choices = nums.map { it.toString() },
                        explanation = "Compare hundreds, then tens, then ones: ${sorted.joinToString(", ")}. So $ans is ${if (askLargest) "largest" else "smallest"}."
                    )
                }
            }
        }
    }

    // ==================== 2. TALLIES, PICTOGRAMS & SORTING ====================

    fun generatePictogramsTallies(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val labelSets = listOf(
            "Pond Creatures" to listOf("Frogs", "Newts", "Ducks", "Snails"),
            "Favourite Fruit" to listOf("Apples", "Pears", "Plums", "Berries"),
            "Pets in Class" to listOf("Dogs", "Cats", "Fish", "Rabbits"),
            "Ways to School" to listOf("Walk", "Bike", "Bus", "Car")
        )
        val (title, allLabels) = labelSets[rng.nextInt(labelSets.size)]
        val labels = allLabels.take(if (level <= 2) 3 else 4)

        return when (level) {
            1 -> {
                val counts = mutableListOf<Int>()
                while (counts.size < labels.size) {
                    val c = rng.nextInt(3, 18)
                    if (c !in counts) counts.add(c)
                }
                val askSum = targetScale >= 0.65 && rng.nextBoolean()
                if (!askSum) {
                    val idx = rng.nextInt(labels.size)
                    val ans = counts[idx]
                    MathQuestion(
                        id = nextId("pic"),
                        categoryId = "pictograms_tallies",
                        level = 1,
                        relativeScale = 0.35,
                        prompt = "Count the tally marks. How many ${labels[idx]} are there?",
                        visual = QuestionVisual.TallyChartDiagram(title, labels, counts),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Each crossed tally gate is 5. ${counts[idx] / 5} × 5 + ${counts[idx] % 5} = $ans."
                    )
                } else {
                    val i1 = rng.nextInt(labels.size)
                    val i2 = (i1 + 1) % labels.size
                    val ans = counts[i1] + counts[i2]
                    MathQuestion(
                        id = nextId("pic"),
                        categoryId = "pictograms_tallies",
                        level = 1,
                        relativeScale = 0.62,
                        prompt = "How many ${labels[i1]} and ${labels[i2]} are there ALTOGETHER?",
                        visual = QuestionVisual.TallyChartDiagram(title, labels, counts),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "${labels[i1]} = ${counts[i1]} and ${labels[i2]} = ${counts[i2]}. Together: ${counts[i1]} + ${counts[i2]} = $ans."
                    )
                }
            }
            2 -> {
                val keyUnit = listOf(2, 5, 10)[rng.nextInt(3)]
                val symCounts = (1..6).shuffled(rng).take(labels.size)
                val values = symCounts.map { it * keyUnit }
                val idx = rng.nextInt(labels.size)
                val askDiff = targetScale >= 0.60 && rng.nextBoolean()
                if (!askDiff) {
                    val ans = values[idx]
                    MathQuestion(
                        id = nextId("pic"),
                        categoryId = "pictograms_tallies",
                        level = 2,
                        relativeScale = 0.45,
                        prompt = "Each symbol stands for $keyUnit. How many ${labels[idx]} are shown?",
                        visual = QuestionVisual.PictogramDiagram(title, keyUnit, "circle", labels, values),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "${symCounts[idx]} symbols × $keyUnit = $ans."
                    )
                } else {
                    val i1 = values.indices.maxBy { values[it] }
                    val i2 = values.indices.minBy { values[it] }
                    val ans = values[i1] - values[i2]
                    MathQuestion(
                        id = nextId("pic"),
                        categoryId = "pictograms_tallies",
                        level = 2,
                        relativeScale = 0.68,
                        prompt = "How many MORE ${labels[i1]} than ${labels[i2]} are there?",
                        visual = QuestionVisual.PictogramDiagram(title, keyUnit, "circle", labels, values),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "${labels[i1]} = ${values[i1]} and ${labels[i2]} = ${values[i2]}. ${values[i1]} − ${values[i2]} = $ans."
                    )
                }
            }
            3 -> {
                val keyUnit = listOf(2, 4, 10)[rng.nextInt(3)]
                val half = keyUnit / 2
                // Ensure at least two rows have half-symbols
                val rawVals = mutableListOf<Int>()
                val halfRows = setOf(0, 2)
                for (i in labels.indices) {
                    val full = rng.nextInt(1, 5)
                    val v = if (i in halfRows) full * keyUnit + half else full * keyUnit
                    rawVals.add(v)
                }
                val targetIdx = if (rng.nextBoolean()) 0 else 2
                val askTotal = targetScale >= 0.65 && rng.nextBoolean()
                if (!askTotal) {
                    val ans = rawVals[targetIdx]
                    val fulls = ans / keyUnit
                    MathQuestion(
                        id = nextId("pic"),
                        categoryId = "pictograms_tallies",
                        level = 3,
                        relativeScale = 0.58,
                        prompt = "1 full symbol = $keyUnit, so half a symbol = $half. How many ${labels[targetIdx]}?",
                        visual = QuestionVisual.PictogramDiagram(title, keyUnit, "circle", labels, rawVals),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "$fulls full symbols (${fulls * keyUnit}) + 1 half symbol ($half) = $ans."
                    )
                } else {
                    val otherIdx = (targetIdx + 1) % labels.size
                    val ans = rawVals[targetIdx] + rawVals[otherIdx]
                    MathQuestion(
                        id = nextId("pic"),
                        categoryId = "pictograms_tallies",
                        level = 3,
                        relativeScale = 0.75,
                        prompt = "Find the total of ${labels[targetIdx]} and ${labels[otherIdx]} (1 symbol = $keyUnit).",
                        visual = QuestionVisual.PictogramDiagram(title, keyUnit, "circle", labels, rawVals),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "${rawVals[targetIdx]} + ${rawVals[otherIdx]} = $ans."
                    )
                }
            }
            4 -> {
                // Venn diagram sorting by 2 mathematical rules
                data class RulePair(
                    val leftName: String,
                    val rightName: String,
                    val leftPred: (Int) -> Boolean,
                    val rightPred: (Int) -> Boolean,
                    val range: IntRange
                )
                val pairs = listOf(
                    RulePair("Even", "Multiple of 5", { it % 2 == 0 }, { it % 5 == 0 }, 2..30),
                    RulePair("Even", "Multiple of 3", { it % 2 == 0 }, { it % 3 == 0 }, 2..24),
                    RulePair("Multiple of 3", "Multiple of 4", { it % 3 == 0 }, { it % 4 == 0 }, 3..36),
                    RulePair("Odd", "Multiple of 5", { it % 2 == 1 }, { it % 5 == 0 }, 3..35),
                    RulePair("Less than 15", "Even", { it < 15 }, { it % 2 == 0 }, 4..26)
                )
                val rp = pairs[rng.nextInt(pairs.size)]
                val pool = rp.range.shuffled(rng)
                val leftOnly = pool.filter { rp.leftPred(it) && !rp.rightPred(it) }.take(rng.nextInt(2, 4))
                val both = pool.filter { rp.leftPred(it) && rp.rightPred(it) }.take(rng.nextInt(1, 3))
                val rightOnly = pool.filter { !rp.leftPred(it) && rp.rightPred(it) }.take(rng.nextInt(2, 4))
                val outside = pool.filter { !rp.leftPred(it) && !rp.rightPred(it) }.take(2)

                val diagram = QuestionVisual.VennDiagram(
                    leftLabel = rp.leftName,
                    rightLabel = rp.rightName,
                    leftOnly = leftOnly.map { it.toString() },
                    both = both.map { it.toString() },
                    rightOnly = rightOnly.map { it.toString() },
                    outside = outside.map { it.toString() }
                )
                val qType = rng.nextInt(3)
                when (qType) {
                    0 -> MathQuestion(
                        id = nextId("pic"),
                        categoryId = "pictograms_tallies",
                        level = 4,
                        relativeScale = 0.55,
                        prompt = "How many numbers are in the '${rp.leftName}' circle ALTOGETHER (including the overlap)?",
                        visual = diagram,
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = (leftOnly.size + both.size).toString(),
                        explanation = "Left only (${leftOnly.size}) + middle overlap (${both.size}) = ${leftOnly.size + both.size}."
                    )
                    1 -> MathQuestion(
                        id = nextId("pic"),
                        categoryId = "pictograms_tallies",
                        level = 4,
                        relativeScale = 0.62,
                        prompt = "How many numbers are in '${rp.rightName}' ONLY (not in '${rp.leftName}')?",
                        visual = diagram,
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = rightOnly.size.toString(),
                        explanation = "Look only at the right-hand part outside the overlap: there are ${rightOnly.size} numbers."
                    )
                    else -> {
                        val candidateInBoth = pool.firstOrNull { rp.leftPred(it) && rp.rightPred(it) && it !in both } ?: both.first()
                        val d1 = leftOnly.first()
                        val d2 = rightOnly.first()
                        val d3 = outside.first()
                        val choices = listOf(candidateInBoth, d1, d2, d3).distinct().map { it.toString() }.shuffled(rng)
                        MathQuestion(
                            id = nextId("pic"),
                            categoryId = "pictograms_tallies",
                            level = 4,
                            relativeScale = 0.72,
                            prompt = "Which number belongs in the MIDDLE overlap (both '${rp.leftName}' AND '${rp.rightName}')?",
                            visual = diagram,
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = candidateInBoth.toString(),
                            choices = choices,
                            explanation = "$candidateInBoth fits both '${rp.leftName}' and '${rp.rightName}'."
                        )
                    }
                }
            }
            else -> {
                // Two-way tables (UK Y5 statutory) using TimetableDiagram
                val themes = listOf(
                    Triple("School Clubs", listOf("Art", "Sport"), listOf("Year 5", "Year 6")),
                    Triple("Pond Survey", listOf("Green", "Spotted"), listOf("Frogs", "Toads")),
                    Triple("Lunch Choices", listOf("Hot Meal", "Packed"), listOf("Boys", "Girls")),
                    Triple("Book Club", listOf("Fiction", "Fact"), listOf("Class A", "Class B"))
                )
                val (tTitle, cols2, rows2) = themes[rng.nextInt(themes.size)]
                val a = rng.nextInt(6, 22)
                val b = rng.nextInt(6, 22)
                val c = rng.nextInt(6, 22)
                val d = rng.nextInt(6, 22)
                val r1Tot = a + b
                val r2Tot = c + d
                val c1Tot = a + c
                val c2Tot = b + d
                val grand = r1Tot + r2Tot

                val hideSlot = rng.nextInt(4) // 0=a, 1=b, 2=c, 3=d
                val ans = listOf(a, b, c, d)[hideSlot]
                val sA = if (hideSlot == 0) "?" else a.toString()
                val sB = if (hideSlot == 1) "?" else b.toString()
                val sC = if (hideSlot == 2) "?" else c.toString()
                val sD = if (hideSlot == 3) "?" else d.toString()

                val diagram = QuestionVisual.TimetableDiagram(
                    title = tTitle,
                    columns = listOf("Group", cols2[0], cols2[1], "Total"),
                    rows = listOf(
                        listOf(rows2[0], sA, sB, r1Tot.toString()),
                        listOf(rows2[1], sC, sD, r2Tot.toString()),
                        listOf("Total", c1Tot.toString(), c2Tot.toString(), grand.toString())
                    ),
                    highlightRow = if (hideSlot < 2) 0 else 1
                )
                MathQuestion(
                    id = nextId("pic"),
                    categoryId = "pictograms_tallies",
                    level = 5,
                    relativeScale = 0.72,
                    prompt = "Use the row and column totals in this two-way table to find the missing value (?):",
                    visual = diagram,
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = when (hideSlot) {
                        0 -> "Row total is $r1Tot: $r1Tot − $b = $ans (and column check: $c1Tot − $c = $ans)."
                        1 -> "Row total is $r1Tot: $r1Tot − $a = $ans (and column check: $c2Tot − $d = $ans)."
                        2 -> "Row total is $r2Tot: $r2Tot − $d = $ans (and column check: $c1Tot − $a = $ans)."
                        else -> "Row total is $r2Tot: $r2Tot − $c = $ans (and column check: $c2Tot − $b = $ans)."
                    }
                )
            }
        }
    }

    // ==================== 3. LINES, POLYGONS & NETS ====================

    fun generateLinesPolygons(level: Int, targetScale: Double, rng: Random): MathQuestion {
        return when (level) {
            1 -> {
                if (rng.nextInt(3) < 2) {
                    val types = LineRelationType.entries
                    val target = types[rng.nextInt(types.size)]
                    val distractors = types.filter { it != target }.shuffled(rng).take(3).map { it.displayName }
                    val choices = (distractors + target.displayName).shuffled(rng)
                    val prompt = when (target) {
                        LineRelationType.PARALLEL, LineRelationType.PERPENDICULAR ->
                            "Look at this pair of lines. How are they related?"
                        else ->
                            "Which word describes the direction of this straight line?"
                    }
                    MathQuestion(
                        id = nextId("lp"),
                        categoryId = "lines_polygons",
                        level = 1,
                        relativeScale = 0.35,
                        prompt = prompt,
                        visual = QuestionVisual.LineRelationDiagram(target),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = target.displayName,
                        choices = choices,
                        explanation = when (target) {
                            LineRelationType.HORIZONTAL -> "A horizontal line goes straight across from left to right (like the horizon)."
                            LineRelationType.VERTICAL -> "A vertical line goes straight up and down."
                            LineRelationType.DIAGONAL -> "A diagonal line slants across at an angle."
                            LineRelationType.PARALLEL -> "Parallel lines stay the exact same distance apart and never meet."
                            LineRelationType.PERPENDICULAR -> "Perpendicular lines meet at an exact 90° right angle."
                        }
                    )
                } else {
                    val facts = listOf(
                        Triple("Two straight lines that stay the same distance apart and NEVER meet are called...", "Parallel", "Parallel lines run side by side like train tracks and never cross."),
                        Triple("Two lines that meet at a 90° right angle are called...", "Perpendicular", "Perpendicular lines meet at a square 90° corner."),
                        Triple("A line going straight across from left to right like the horizon is...", "Horizontal", "Horizontal goes left to right."),
                        Triple("A line going straight up and down like a flagpole is...", "Vertical", "Vertical goes straight up and down."),
                        Triple("How many pairs of parallel sides does a rectangle have?", "2", "Top & bottom are parallel, and left & right are parallel — 2 pairs."),
                        Triple("How many pairs of parallel sides does a trapezium have?", "1", "A trapezium has exactly 1 pair of parallel sides.")
                    )
                    val (q, ans, exp) = facts[rng.nextInt(facts.size)]
                    val choices = if (ans in listOf("1", "2")) {
                        listOf("0", "1", "2", "4")
                    } else {
                        listOf("Parallel", "Perpendicular", "Horizontal", "Vertical").shuffled(rng)
                    }
                    MathQuestion(
                        id = nextId("lp"),
                        categoryId = "lines_polygons",
                        level = 1,
                        relativeScale = 0.50,
                        prompt = q,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = choices,
                        explanation = exp
                    )
                }
            }
            2 -> {
                val triKinds = listOf(
                    PolygonKind.EQUILATERAL_TRIANGLE,
                    PolygonKind.ISOSCELES_TRIANGLE,
                    PolygonKind.SCALENE_TRIANGLE,
                    PolygonKind.RIGHT_ANGLED_TRIANGLE
                )
                if (rng.nextBoolean()) {
                    val target = triKinds[rng.nextInt(triKinds.size)]
                    MathQuestion(
                        id = nextId("lp"),
                        categoryId = "lines_polygons",
                        level = 2,
                        relativeScale = 0.45,
                        prompt = "Look at the side marks and corners. Which type of triangle is this?",
                        visual = QuestionVisual.PolygonClassifyDiagram(target, showTickMarks = true),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = target.displayName,
                        choices = triKinds.map { it.displayName }.shuffled(rng),
                        explanation = when (target) {
                            PolygonKind.EQUILATERAL_TRIANGLE -> "Equilateral triangles have all 3 sides equal and all 3 angles 60°."
                            PolygonKind.ISOSCELES_TRIANGLE -> "Isosceles triangles have 2 equal sides and 2 equal angles."
                            PolygonKind.SCALENE_TRIANGLE -> "Scalene triangles have 3 different side lengths and 3 different angles."
                            else -> "A right-angled triangle has one 90° square corner."
                        }
                    )
                } else {
                    val s1 = rng.nextInt(4, 12)
                    val s2 = s1 + rng.nextInt(2, 5)
                    val s3 = s2 + rng.nextInt(1, 3)
                    val cases = listOf(
                        Triple("A triangle has sides $s1 cm, $s1 cm and $s1 cm. What type is it?", PolygonKind.EQUILATERAL_TRIANGLE.displayName, "All 3 sides are $s1 cm, so it is equilateral."),
                        Triple("A triangle has sides $s2 cm, $s2 cm and $s1 cm. What type is it?", PolygonKind.ISOSCELES_TRIANGLE.displayName, "Exactly 2 sides are equal ($s2 cm), so it is isosceles."),
                        Triple("A triangle has sides $s1 cm, $s2 cm and $s3 cm. What type is it?", PolygonKind.SCALENE_TRIANGLE.displayName, "All 3 sides are different lengths, so it is scalene."),
                        Triple("A triangle has angles 90°, 35° and 55°. What type is it?", PolygonKind.RIGHT_ANGLED_TRIANGLE.displayName, "It contains a 90° right angle, so it is a right-angled triangle.")
                    )
                    val (prompt, ans, exp) = cases[rng.nextInt(cases.size)]
                    MathQuestion(
                        id = nextId("lp"),
                        categoryId = "lines_polygons",
                        level = 2,
                        relativeScale = 0.62,
                        prompt = prompt,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = triKinds.map { it.displayName }.shuffled(rng),
                        explanation = exp
                    )
                }
            }
            3 -> {
                val quadKinds = listOf(
                    PolygonKind.PARALLELOGRAM,
                    PolygonKind.RHOMBUS,
                    PolygonKind.TRAPEZIUM,
                    PolygonKind.KITE
                )
                if (rng.nextBoolean()) {
                    val target = quadKinds[rng.nextInt(quadKinds.size)]
                    MathQuestion(
                        id = nextId("lp"),
                        categoryId = "lines_polygons",
                        level = 3,
                        relativeScale = 0.52,
                        prompt = "Identify this special quadrilateral:",
                        visual = QuestionVisual.PolygonClassifyDiagram(target, showTickMarks = true),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = target.displayName,
                        choices = quadKinds.map { it.displayName }.shuffled(rng),
                        explanation = when (target) {
                            PolygonKind.PARALLELOGRAM -> "A parallelogram has 2 pairs of parallel sides and opposite sides equal."
                            PolygonKind.RHOMBUS -> "A rhombus has 4 equal sides and 2 pairs of parallel sides."
                            PolygonKind.TRAPEZIUM -> "A trapezium has exactly 1 pair of parallel sides."
                            else -> "A kite has 2 pairs of adjacent (touching) equal sides."
                        }
                    )
                } else {
                    val clues = listOf(
                        Triple("Which quadrilateral has EXACTLY 1 pair of parallel sides?", "Trapezium", "A trapezium has only one pair of parallel sides."),
                        Triple("Which quadrilateral has 4 equal sides, opposite sides parallel, and NO right angles?", "Rhombus", "A rhombus is like a slanted square: 4 equal sides."),
                        Triple("Which quadrilateral has 2 pairs of adjacent equal sides and 1 line of symmetry?", "Kite", "A kite has two pairs of neighbouring equal sides."),
                        Triple("Which quadrilateral has 2 pairs of parallel sides with opposite sides equal, but no right angles?", "Parallelogram", "A parallelogram has opposite sides parallel and equal."),
                        Triple("Which quadrilateral has 4 equal sides AND 4 right angles?", "Square", "A square has 4 equal sides and four 90° right angles."),
                        Triple("Which quadrilateral has 4 right angles and opposite sides equal (not all 4 equal)?", "Rectangle", "A rectangle has four 90° corners and two pairs of equal opposite sides.")
                    )
                    val (prompt, ans, exp) = clues[rng.nextInt(clues.size)]
                    val allQuads = listOf("Parallelogram", "Rhombus", "Trapezium", "Kite", "Square", "Rectangle")
                    val choices = (allQuads.filter { it != ans }.shuffled(rng).take(3) + ans).shuffled(rng)
                    MathQuestion(
                        id = nextId("lp"),
                        categoryId = "lines_polygons",
                        level = 3,
                        relativeScale = 0.65,
                        prompt = prompt,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = choices,
                        explanation = exp
                    )
                }
            }
            4 -> {
                val variant = rng.nextInt(3)
                if (variant == 0) {
                    val polyKinds = listOf(
                        PolygonKind.REGULAR_PENTAGON,
                        PolygonKind.IRREGULAR_PENTAGON,
                        PolygonKind.REGULAR_HEXAGON,
                        PolygonKind.IRREGULAR_HEXAGON
                    )
                    val target = polyKinds[rng.nextInt(polyKinds.size)]
                    MathQuestion(
                        id = nextId("lp"),
                        categoryId = "lines_polygons",
                        level = 4,
                        relativeScale = 0.55,
                        prompt = "Count the sides and check if they are equal. Name this polygon:",
                        visual = QuestionVisual.PolygonClassifyDiagram(target, showTickMarks = true),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = target.displayName,
                        choices = polyKinds.map { it.displayName }.shuffled(rng),
                        explanation = "A regular polygon has ALL sides equal and ALL interior angles equal. An irregular polygon does not."
                    )
                } else if (variant == 1) {
                    // UK Y5 Reflex angles (> 180° and < 360°)
                    val deg = listOf(195, 210, 225, 240, 255, 270, 285, 300, 315, 330, 345)[rng.nextInt(11)]
                    MathQuestion(
                        id = nextId("lp"),
                        categoryId = "lines_polygons",
                        level = 4,
                        relativeScale = 0.60,
                        prompt = "What type of angle is $deg°?",
                        expression = "$deg°",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = "Reflex",
                        choices = listOf("Acute", "Obtuse", "Right angle", "Reflex").shuffled(rng),
                        explanation = "Any angle bigger than 180° and less than 360° is a reflex angle."
                    )
                } else {
                    // Find reflex angle matching an acute/obtuse angle around a point
                    val smallAngle = listOf(30, 40, 45, 50, 60, 75, 80, 90, 110, 120, 135, 140, 150)[rng.nextInt(13)]
                    val reflex = 360 - smallAngle
                    MathQuestion(
                        id = nextId("lp"),
                        categoryId = "lines_polygons",
                        level = 4,
                        relativeScale = 0.76,
                        prompt = "Two lines meet at an angle of $smallAngle°. How big is the REFLEX angle on the outside?",
                        expression = "360° − $smallAngle° = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = reflex.toString(),
                        unitSuffix = "°",
                        explanation = "Angles around a point total 360°. 360° − $smallAngle° = $reflex°."
                    )
                }
            }
            else -> {
                // UK Y6 3D Shape Nets
                val netSolids = listOf(
                    Solid3DType.CUBE,
                    Solid3DType.CUBOID,
                    Solid3DType.SQUARE_PYRAMID,
                    Solid3DType.TETRAHEDRON,
                    Solid3DType.TRIANGULAR_PRISM,
                    Solid3DType.CYLINDER,
                    Solid3DType.CONE
                )
                if (rng.nextInt(3) < 2) {
                    val target = netSolids[rng.nextInt(netSolids.size)]
                    val distractors = netSolids.filter { it != target }.shuffled(rng).take(3)
                    val choices = (distractors + target).map { it.displayName }.shuffled(rng)
                    MathQuestion(
                        id = nextId("lp"),
                        categoryId = "lines_polygons",
                        level = 5,
                        relativeScale = 0.68,
                        prompt = "If you fold this 2D net along the dashed lines, which 3D shape does it make?",
                        visual = QuestionVisual.Net3DDiagram(target, variant = rng.nextInt(2)),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = target.displayName,
                        choices = choices,
                        explanation = "A ${target.displayName} unfolds into ${target.faces} faces matching this net."
                    )
                } else {
                    val netRiddles = listOf(
                        Triple("Which 3D shape has a net made of 6 identical squares?", "Cube", "A cube has 6 equal square faces."),
                        Triple("Which 3D shape has a net made of 1 square and 4 triangles?", "Square Pyramid", "A square-based pyramid has 1 square base and 4 triangular sides."),
                        Triple("Which 3D shape has a net made of 4 triangles?", "Triangular Pyramid", "A tetrahedron (triangular pyramid) has 4 triangular faces."),
                        Triple("Which 3D shape has a net made of 3 rectangles and 2 triangles?", "Triangular Prism", "A triangular prism has 2 triangular ends joined by 3 rectangular faces."),
                        Triple("Which 3D shape has a net made of 1 rectangle and 2 circles?", "Cylinder", "A cylinder unrolls into 1 curved rectangular sheet and 2 circular ends."),
                        Triple("Which 3D shape has a net made of 6 rectangles (not all equal)?", "Cuboid", "A cuboid has 6 rectangular faces in 3 opposite matching pairs.")
                    )
                    val (prompt, ans, exp) = netRiddles[rng.nextInt(netRiddles.size)]
                    val choices = (netSolids.map { it.displayName }.filter { it != ans }.shuffled(rng).take(3) + ans).shuffled(rng)
                    MathQuestion(
                        id = nextId("lp"),
                        categoryId = "lines_polygons",
                        level = 5,
                        relativeScale = 0.78,
                        prompt = prompt,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = choices,
                        explanation = exp
                    )
                }
            }
        }
    }

    // ==================== 4. BIG NUMBERS & ROUNDING (Y4–Y6) ====================

    fun generateLargeNumbersRounding(level: Int, targetScale: Double, rng: Random): MathQuestion {
        return when (level) {
            1 -> {
                val variant = rng.nextInt(3)
                if (variant == 0) {
                    val more = rng.nextBoolean()
                    val base = if (more) rng.nextInt(1250, 8990) else rng.nextInt(2050, 9950)
                    val ans = if (more) base + 1000 else base - 1000
                    MathQuestion(
                        id = nextId("big"),
                        categoryId = "large_numbers_rounding",
                        level = 1,
                        relativeScale = 0.35,
                        prompt = if (more) "What is 1,000 MORE than ${fmtUk(base)}?" else "What is 1,000 LESS than ${fmtUk(base)}?",
                        expression = "${fmtUk(base)} ${if (more) "+" else "−"} 1,000 = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Only the thousands digit changes by 1: ${fmtUk(base)} ${if (more) "+" else "−"} 1,000 = ${fmtUk(ans)}."
                    )
                } else if (variant == 1) {
                    val digits = (1..9).shuffled(rng).take(4)
                    val num = digits[0] * 1000 + digits[1] * 100 + digits[2] * 10 + digits[3]
                    val pos = rng.nextInt(4) // 0=Th, 1=H, 2=T, 3=O
                    val mult = listOf(1000, 100, 10, 1)[pos]
                    val targetDigit = digits[pos]
                    val ans = targetDigit * mult
                    MathQuestion(
                        id = nextId("big"),
                        categoryId = "large_numbers_rounding",
                        level = 1,
                        relativeScale = 0.48,
                        prompt = "What is the value of the digit $targetDigit in ${fmtUk(num)}?",
                        expression = fmtUk(num),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "The digit $targetDigit is in the ${listOf("thousands", "hundreds", "tens", "ones")[pos]} column, so its value is ${fmtUk(ans)}."
                    )
                } else {
                    val th = rng.nextInt(1, 9)
                    val h = rng.nextInt(1, 9)
                    val t = rng.nextInt(1, 9)
                    val o = rng.nextInt(1, 9)
                    val ans = th * 1000 + h * 100 + t * 10 + o
                    MathQuestion(
                        id = nextId("big"),
                        categoryId = "large_numbers_rounding",
                        level = 1,
                        relativeScale = 0.42,
                        prompt = "Recombine this partitioned 4-digit number:",
                        expression = "${fmtUk(th * 1000)} + ${h * 100} + ${t * 10} + $o = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Put the digits in place-value order: ${fmtUk(ans)}."
                    )
                }
            }
            2 -> {
                // 5- and 6-digit numbers up to 1,000,000 (UK Y5)
                if (rng.nextBoolean()) {
                    val digits = (1..9).shuffled(rng).take(6)
                    val num = digits[0] * 100_000 + digits[1] * 10_000 + digits[2] * 1_000 +
                        digits[3] * 100 + digits[4] * 10 + digits[5]
                    val pos = rng.nextInt(3) // 0=100k, 1=10k, 2=1k
                    val mult = listOf(100_000, 10_000, 1_000)[pos]
                    val d = digits[pos]
                    val ans = d * mult
                    val distractors = listOf(d * 100, d * 1_000, d * 10_000, d * 100_000, d * 1_000_000)
                        .filter { it != ans }.shuffled(rng).take(3)
                    val choices = (distractors + ans).map { fmtUk(it) }.shuffled(rng)
                    MathQuestion(
                        id = nextId("big"),
                        categoryId = "large_numbers_rounding",
                        level = 2,
                        relativeScale = 0.55,
                        prompt = "What is the value of the digit $d in ${fmtUk(num)}?",
                        expression = fmtUk(num),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = fmtUk(ans),
                        choices = choices,
                        explanation = "$d is in the ${listOf("hundred-thousands", "ten-thousands", "thousands")[pos]} column = ${fmtUk(ans)}."
                    )
                } else {
                    val step = if (rng.nextBoolean()) 10_000 else 100_000
                    val more = rng.nextBoolean()
                    val base = if (step == 10_000) rng.nextInt(120_000, 880_000) else rng.nextInt(200_000, 850_000)
                    val roundedBase = (base / 100) * 100
                    val ans = if (more) roundedBase + step else roundedBase - step
                    MathQuestion(
                        id = nextId("big"),
                        categoryId = "large_numbers_rounding",
                        level = 2,
                        relativeScale = 0.62,
                        prompt = if (more) "What is ${fmtUk(step)} MORE than ${fmtUk(roundedBase)}?" else "What is ${fmtUk(step)} LESS than ${fmtUk(roundedBase)}?",
                        expression = "${fmtUk(roundedBase)} ${if (more) "+" else "−"} ${fmtUk(step)} = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "${fmtUk(roundedBase)} ${if (more) "+" else "−"} ${fmtUk(step)} = ${fmtUk(ans)}."
                    )
                }
            }
            3 -> {
                // Numbers to 10,000,000 (UK Y6 statutory)
                val variant = rng.nextInt(2)
                if (variant == 0) {
                    val millions = rng.nextInt(1, 10)
                    val hTh = rng.nextInt(0, 10)
                    val tTh = rng.nextInt(1, 10)
                    val th = if (rng.nextBoolean()) 0 else rng.nextInt(1, 10)
                    val ans = millions * 1_000_000 + hTh * 100_000 + tTh * 10_000 + th * 1_000
                    val thouPart = hTh * 100 + tTh * 10 + th
                    val thouWords = buildString {
                        if (hTh > 0) {
                            append("${numberWordsTo20[hTh]} hundred")
                            if (tTh > 0 || th > 0) append(" and ")
                        }
                        val rem = tTh * 10 + th
                        if (rem > 0) append(numberToUkWords(rem))
                        append(" thousand")
                    }
                    val words = "${numberWordsTo20[millions]} million, $thouWords"
                    val d1 = millions * 1_000_000 + tTh * 100_000 + hTh * 10_000 + th * 1_000
                    val d2 = millions * 1_000_000 + thouPart * 100
                    val d3 = millions * 100_000 + thouPart * 1_000
                    val distractors = mutableSetOf(d1, d2, d3).apply { remove(ans) }
                    while (distractors.size < 3) {
                        val extra = millions * 1_000_000 + rng.nextInt(10, 999) * 1_000
                        if (extra != ans) distractors.add(extra)
                    }
                    val choices = (distractors.take(3) + ans).map { fmtUk(it) }.shuffled(rng)
                    MathQuestion(
                        id = nextId("big"),
                        categoryId = "large_numbers_rounding",
                        level = 3,
                        relativeScale = 0.65,
                        prompt = "Which number in figures matches:\n'${words.replaceFirstChar { it.uppercase() }}'?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = fmtUk(ans),
                        choices = choices,
                        explanation = "$millions million = ${fmtUk(millions * 1_000_000)}, plus $thouPart thousand = ${fmtUk(ans)}."
                    )
                } else {
                    val digits = (1..9).shuffled(rng).take(7)
                    val num = digits[0] * 1_000_000 + digits[1] * 100_000 + digits[2] * 10_000 +
                        digits[3] * 1_000 + digits[4] * 100 + digits[5] * 10 + digits[6]
                    val pos = rng.nextInt(3) // 0=M, 1=100k, 2=10k
                    val mult = listOf(1_000_000, 100_000, 10_000)[pos]
                    val d = digits[pos]
                    val ans = d * mult
                    val distractors = listOf(d * 1_000, d * 10_000, d * 100_000, d * 1_000_000)
                        .filter { it != ans }
                    val choices = (distractors + ans).map { fmtUk(it) }.shuffled(rng)
                    MathQuestion(
                        id = nextId("big"),
                        categoryId = "large_numbers_rounding",
                        level = 3,
                        relativeScale = 0.70,
                        prompt = "What is the value of the digit $d in ${fmtUk(num)}?",
                        expression = fmtUk(num),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = fmtUk(ans),
                        choices = choices,
                        explanation = "$d is in the ${listOf("millions", "hundred-thousands", "ten-thousands")[pos]} place = ${fmtUk(ans)}."
                    )
                }
            }
            4 -> {
                // Rounding to nearest 1,000 / 10,000 / 100,000 / 1,000,000
                val roundBase = when {
                    targetScale < 0.35 -> 1_000
                    targetScale < 0.65 -> listOf(1_000, 10_000)[rng.nextInt(2)]
                    else -> listOf(10_000, 100_000, 1_000_000)[rng.nextInt(3)]
                }
                var num = when (roundBase) {
                    1_000 -> rng.nextInt(1_100, 98_900)
                    10_000 -> rng.nextInt(12_000, 985_000)
                    100_000 -> rng.nextInt(120_000, 9_850_000)
                    else -> rng.nextInt(1_150_000, 8_950_000)
                }
                if (num % roundBase == 0) {
                    num += rng.nextInt(roundBase / 10, (roundBase * 9) / 10)
                }
                val rem = num % roundBase
                val ans = if (rem >= roundBase / 2) num - rem + roundBase else num - rem
                val down = num - rem
                val up = down + roundBase
                val distractors = mutableSetOf(
                    if (ans == up) down else up,
                    (ans + roundBase),
                    (ans - roundBase).coerceAtLeast(roundBase)
                ).apply { remove(ans) }
                while (distractors.size < 3) {
                    val alt = ans + (rng.nextInt(2, 5) * roundBase)
                    if (alt != ans) distractors.add(alt)
                }
                val choices = (distractors.take(3) + ans).map { fmtUk(it) }.shuffled(rng)
                MathQuestion(
                    id = nextId("big"),
                    categoryId = "large_numbers_rounding",
                    level = 4,
                    relativeScale = when (roundBase) {
                        1_000 -> 0.50
                        10_000 -> 0.65
                        100_000 -> 0.78
                        else -> 0.85
                    },
                    prompt = "Round ${fmtUk(num)} to the nearest ${fmtUk(roundBase)}:",
                    expression = fmtUk(num),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = fmtUk(ans),
                    choices = choices,
                    explanation = "${fmtUk(num)} lies between ${fmtUk(down)} and ${fmtUk(up)}. Because the deciding part is ${fmtUk(rem)}, it rounds to ${fmtUk(ans)}."
                )
            }
            else -> {
                val variant = rng.nextInt(3)
                if (variant == 0) {
                    // Ordering 6-digit numbers with close zero-trap digits
                    val a = rng.nextInt(2, 9)
                    val b = ((a + rng.nextInt(1, 6)) % 9) + 1
                    val c = rng.nextInt(1, 9)
                    val nums = listOf(
                        a * 100_000 + b * 10_000 + c * 100,
                        a * 100_000 + b * 1_000 + c * 100,
                        a * 100_000 + b * 10_000 + c * 1_000,
                        a * 100_000 + c * 10_000 + b * 100
                    ).distinct().let { list ->
                        val s = list.toMutableSet()
                        while (s.size < 4) s.add(a * 100_000 + rng.nextInt(1, 99) * 1_000)
                        s.toList().shuffled(rng)
                    }
                    val askLargest = rng.nextBoolean()
                    val sorted = nums.sorted()
                    val ans = if (askLargest) sorted.last() else sorted.first()
                    MathQuestion(
                        id = nextId("big"),
                        categoryId = "large_numbers_rounding",
                        level = 5,
                        relativeScale = 0.72,
                        prompt = if (askLargest) "Which large number is the LARGEST?" else "Which large number is the SMALLEST?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = fmtUk(ans),
                        choices = nums.map { fmtUk(it) },
                        explanation = "Compare column by column from left to right: ${fmtUk(ans)} is ${if (askLargest) "largest" else "smallest"}."
                    )
                } else if (variant == 1) {
                    // Estimation by rounding to nearest 1,000
                    val k1 = rng.nextInt(2, 9)
                    val k2 = rng.nextInt(2, 8)
                    val n1 = k1 * 1000 + rng.nextInt(-180, 180)
                    val n2 = k2 * 1000 + rng.nextInt(-180, 180)
                    val add = rng.nextBoolean() || k1 <= k2
                    val ans = if (add) (k1 + k2) * 1000 else abs(k1 - k2) * 1000
                    val op = if (add) "+" else "−"
                    val first = if (!add && n1 < n2) n2 else n1
                    val second = if (!add && n1 < n2) n1 else n2
                    val rFirst = ((first + 500) / 1000) * 1000
                    val rSecond = ((second + 500) / 1000) * 1000
                    val finalAns = if (add) rFirst + rSecond else rFirst - rSecond
                    MathQuestion(
                        id = nextId("big"),
                        categoryId = "large_numbers_rounding",
                        level = 5,
                        relativeScale = 0.78,
                        prompt = "Estimate the answer by rounding each number to the nearest 1,000 first:",
                        expression = "${fmtUk(first)} $op ${fmtUk(second)} ≈ ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = finalAns.toString(),
                        explanation = "${fmtUk(first)} ≈ ${fmtUk(rFirst)} and ${fmtUk(second)} ≈ ${fmtUk(rSecond)}. ${fmtUk(rFirst)} $op ${fmtUk(rSecond)} = ${fmtUk(finalAns)}."
                    )
                } else {
                    // Rounding bounds (SATs reasoning!)
                    val roundTo = if (rng.nextBoolean()) 100 else 1000
                    val mult = rng.nextInt(2, 9)
                    val target = mult * roundTo
                    val askMax = rng.nextBoolean()
                    val ans = if (askMax) target + (roundTo / 2) - 1 else target - (roundTo / 2)
                    MathQuestion(
                        id = nextId("big"),
                        categoryId = "large_numbers_rounding",
                        level = 5,
                        relativeScale = 0.88,
                        prompt = if (askMax) {
                            "What is the LARGEST whole number that rounds to ${fmtUk(target)} to the nearest ${fmtUk(roundTo)}?"
                        } else {
                            "What is the SMALLEST whole number that rounds to ${fmtUk(target)} to the nearest ${fmtUk(roundTo)}?"
                        },
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Numbers from ${fmtUk(target - roundTo / 2)} to ${fmtUk(target + roundTo / 2 - 1)} round to ${fmtUk(target)}."
                    )
                }
            }
        }
    }
}
