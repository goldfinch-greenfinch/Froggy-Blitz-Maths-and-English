package com.example.domain.generator

import com.example.domain.model.FractionVisualStyle
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import com.example.domain.model.QuestionVisual
import java.util.UUID
import kotlin.random.Random

/**
 * Fractions, Charts & Data, Decimals & Percentages, and Algebra & Ratio generators.
 */
object UpperCurriculumGenerators {

    fun generateFractions(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val style = if (rng.nextBoolean()) FractionVisualStyle.PIE else FractionVisualStyle.BAR
        return when (level) {
            1 -> {
                val askCompare = targetScale >= 0.45 && rng.nextFloat() < 0.30f
                if (askCompare) {
                    val dens = listOf(2, 3, 4, 5, 6, 8, 10).shuffled(rng).take(4)
                    val askLargest = rng.nextBoolean()
                    val bestDen = if (askLargest) dens.min() else dens.max()
                    val correct = "1/$bestDen"
                    MathQuestion(
                        id = id,
                        categoryId = "fractions",
                        level = 1,
                        relativeScale = 0.58,
                        prompt = if (askLargest) "Which unit fraction is the LARGEST?" else "Which unit fraction is the SMALLEST?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = dens.map { "1/$it" }.shuffled(rng),
                        explanation = if (askLargest) "Fewer equal parts means each piece is bigger, so $correct is largest."
                        else "More equal parts means each piece is smaller, so $correct is smallest."
                    )
                } else {
                    val denPool = if (targetScale < 0.45) listOf(2, 3, 4, 5) else listOf(2, 3, 4, 5, 6, 8)
                    val den = denPool[rng.nextInt(denPool.size)]
                    val correct = "1/$den"
                    val distractors = listOf("1/2", "1/3", "1/4", "1/5", "1/6", "1/8", "2/3", "2/5")
                        .filter { !fractionsEqual(it, correct) }
                        .shuffled(rng)
                        .distinctBy { reducedFractionKey(it) }
                        .take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "fractions",
                        level = 1,
                        relativeScale = when (den) { 2 -> 0.24; 4 -> 0.38; 3 -> 0.46; else -> 0.60 },
                        prompt = "What fraction of the shape is shaded?",
                        visual = QuestionVisual.FractionDiagram(1, den, style),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = "1 out of $den equal parts is shaded, which is $correct."
                    )
                }
            }
            2 -> {
                val den = listOf(3, 4, 5, 6, 8, 9, 10)[rng.nextInt(7)]
                val num = rng.nextInt(2, den)
                val correct = "$num/$den"
                val candidates = linkedSetOf(
                    "${den - num}/$den",
                    "$num/${den + 1}",
                    "${(num - 1).coerceAtLeast(1)}/$den",
                    "1/$den",
                    "${(num + 1).coerceAtMost(den - 1)}/$den",
                    "$num/${(den - 1).coerceAtLeast(2)}",
                    "${(num + 2).coerceAtMost(den - 1)}/${den + 2}",
                    "1/${den + 1}"
                )
                val distractors = pickDistinctFractionDistractors(correct, candidates, rng)
                MathQuestion(
                    id = id,
                    categoryId = "fractions",
                    level = 2,
                    relativeScale = (0.38 + den * 0.05).coerceAtMost(0.88),
                    prompt = "Which fraction matches the shaded part?",
                    visual = QuestionVisual.FractionDiagram(num, den, style),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (distractors + correct).shuffled(rng),
                    explanation = "$num out of $den equal parts are shaded ($correct)."
                )
            }
            3 -> {
                val den = listOf(2, 3, 4, 5, 6, 7, 8, 9, 10)[rng.nextInt(9)]
                val reducedNums = (1 until den).filter { gcd(it, den) == 1 }
                val num = if (targetScale < 0.45) 1 else reducedNums[rng.nextInt(reducedNums.size)]
                val factor = rng.nextInt(2, 11)
                val total = den * factor
                val ans = num * factor
                MathQuestion(
                    id = id,
                    categoryId = "fractions",
                    level = 3,
                    relativeScale = if (num == 1) 0.46 else 0.78,
                    prompt = "Find the fraction of the amount",
                    expression = "$num/$den of $total = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$total ÷ $den = $factor, then $factor × $num = $ans."
                )
            }
            4 -> {
                val baseFractions = listOf(
                    1 to 2, 1 to 3, 2 to 3, 1 to 4, 3 to 4,
                    1 to 5, 2 to 5, 3 to 5, 4 to 5,
                    1 to 6, 5 to 6, 3 to 8, 5 to 8, 3 to 10, 7 to 10
                )
                val (n, d) = baseFractions[rng.nextInt(baseFractions.size)]
                val mult = rng.nextInt(2, 7)
                val bigNum = n * mult
                val bigDen = d * mult
                val simplify = targetScale >= 0.48 && rng.nextFloat() < 0.40f
                if (simplify) {
                    MathQuestion(
                        id = id,
                        categoryId = "fractions",
                        level = 4,
                        relativeScale = 0.78,
                        prompt = "Simplify the equivalent fraction",
                        expression = "$bigNum/$bigDen = ?/$d",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = n.toString(),
                        explanation = "Divide top and bottom by $mult: $bigNum/$bigDen = $n/$d."
                    )
                } else {
                    MathQuestion(
                        id = id,
                        categoryId = "fractions",
                        level = 4,
                        relativeScale = if (n == 1) 0.54 else 0.76,
                        prompt = "Find the missing numerator for the equivalent fraction",
                        expression = "$n/$d = ?/$bigDen",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = bigNum.toString(),
                        explanation = "Multiply top and bottom by $mult: $n/$d = $bigNum/$bigDen."
                    )
                }
            }
            else -> {
                val mode = when {
                    targetScale >= 0.65 && rng.nextFloat() < 0.30f -> 2
                    rng.nextBoolean() -> 0
                    else -> 1
                }
                when (mode) {
                    0 -> {
                        val den = listOf(5, 6, 7, 8, 9, 10, 12)[rng.nextInt(7)]
                        val a = rng.nextInt(1, den - 1)
                        val b = rng.nextInt(1, den - a + 1).coerceAtMost(den - a)
                        val sum = a + b
                        val correct = "$sum/$den"
                        val candidates = linkedSetOf(
                            "$sum/${den * 2}",
                            "${(sum - 1).coerceAtLeast(1)}/$den",
                            "${(sum + 1).coerceAtMost(den)}/$den",
                            "$a/$den",
                            "$b/$den",
                            "$sum/${den + 1}",
                            "${(sum - 2).coerceAtLeast(1)}/$den"
                        )
                        val distractors = pickDistinctFractionDistractors(correct, candidates, rng)
                        MathQuestion(
                            id = id,
                            categoryId = "fractions",
                            level = 5,
                            relativeScale = 0.68,
                            prompt = "Add the fractions",
                            expression = "$a/$den + $b/$den = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "Keep the same denominator ($den) and add the tops: $a + $b = $sum → $correct."
                        )
                    }
                    1 -> {
                        val den = listOf(5, 6, 7, 8, 9, 10, 12)[rng.nextInt(7)]
                        val a = rng.nextInt(2, den)
                        val b = rng.nextInt(1, a)
                        val diff = a - b
                        val correct = "$diff/$den"
                        val candidates = linkedSetOf(
                            "${(a + b).coerceAtMost(den)}/$den",
                            "${(diff + 1).coerceAtMost(den - 1)}/$den",
                            "${(diff - 1).coerceAtLeast(1)}/$den",
                            "$diff/${den * 2}",
                            "$a/$den",
                            "$b/$den",
                            "$diff/${den + 1}"
                        )
                        val distractors = pickDistinctFractionDistractors(correct, candidates, rng)
                        MathQuestion(
                            id = id,
                            categoryId = "fractions",
                            level = 5,
                            relativeScale = 0.74,
                            prompt = "Subtract the fractions",
                            expression = "$a/$den − $b/$den = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "Keep the same denominator ($den) and subtract the tops: $a − $b = $diff → $correct."
                        )
                    }
                    else -> {
                        // Related denominators whose exact answer is already in simplest form
                        val relatedTasks = listOf(
                            Triple("1/2 + 1/4", "3/4", "1/2 = 2/4, so 2/4 + 1/4 = 3/4."),
                            Triple("1/2 − 1/4", "1/4", "1/2 = 2/4, so 2/4 − 1/4 = 1/4."),
                            Triple("1/2 + 1/8", "5/8", "1/2 = 4/8, so 4/8 + 1/8 = 5/8."),
                            Triple("1/2 + 3/8", "7/8", "1/2 = 4/8, so 4/8 + 3/8 = 7/8."),
                            Triple("1/2 − 1/8", "3/8", "1/2 = 4/8, so 4/8 − 1/8 = 3/8."),
                            Triple("1/2 − 3/8", "1/8", "1/2 = 4/8, so 4/8 − 3/8 = 1/8."),
                            Triple("1/4 + 1/8", "3/8", "1/4 = 2/8, so 2/8 + 1/8 = 3/8."),
                            Triple("1/4 + 3/8", "5/8", "1/4 = 2/8, so 2/8 + 3/8 = 5/8."),
                            Triple("3/4 − 1/8", "5/8", "3/4 = 6/8, so 6/8 − 1/8 = 5/8."),
                            Triple("3/4 + 1/8", "7/8", "3/4 = 6/8, so 6/8 + 1/8 = 7/8."),
                            Triple("1/3 + 1/9", "4/9", "1/3 = 3/9, so 3/9 + 1/9 = 4/9."),
                            Triple("1/3 + 2/9", "5/9", "1/3 = 3/9, so 3/9 + 2/9 = 5/9."),
                            Triple("2/3 + 1/9", "7/9", "2/3 = 6/9, so 6/9 + 1/9 = 7/9."),
                            Triple("2/3 − 1/9", "5/9", "2/3 = 6/9, so 6/9 − 1/9 = 5/9."),
                            Triple("1/5 + 1/10", "3/10", "1/5 = 2/10, so 2/10 + 1/10 = 3/10."),
                            Triple("2/5 + 3/10", "7/10", "2/5 = 4/10, so 4/10 + 3/10 = 7/10."),
                            Triple("3/5 + 1/10", "7/10", "3/5 = 6/10, so 6/10 + 1/10 = 7/10."),
                            Triple("4/5 − 1/10", "7/10", "4/5 = 8/10, so 8/10 − 1/10 = 7/10."),
                            Triple("4/5 + 1/10", "9/10", "4/5 = 8/10, so 8/10 + 1/10 = 9/10.")
                        )
                        val (expr, correct, exp) = relatedTasks[rng.nextInt(relatedTasks.size)]
                        val parts = correct.split("/")
                        val num = parts[0].toInt()
                        val den = parts[1].toInt()
                        val candidates = linkedSetOf(
                            "${(num + 1).coerceAtMost(den - 1)}/$den",
                            "${(num - 1).coerceAtLeast(1)}/$den",
                            "${(num + 2).coerceAtMost(den - 1)}/$den",
                            "$num/${den + 2}",
                            "1/$den",
                            "${den - num}/$den",
                            "2/5",
                            "3/5"
                        )
                        val distractors = pickDistinctFractionDistractors(correct, candidates, rng)
                        MathQuestion(
                            id = id,
                            categoryId = "fractions",
                            level = 5,
                            relativeScale = 0.88,
                            prompt = "Match the denominators, then solve!",
                            expression = "$expr = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = exp
                        )
                    }
                }
            }
        }
    }

    fun generateDataCharts(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val sets = listOf(
            "Favourite Pets" to listOf("Dogs", "Cats", "Fish", "Birds"),
            "Fruit Basket" to listOf("Apples", "Pears", "Plums", "Berries"),
            "Books Read" to listOf("Sam", "Mia", "Leo", "Zoe"),
            "School Clubs" to listOf("Art", "Chess", "Choir", "Drama"),
            "Pond Spotting" to listOf("Frogs", "Newts", "Ducks", "Snails"),
            "Sports Day" to listOf("Red", "Blue", "Green", "Gold"),
            "Weather Days" to listOf("Sun", "Rain", "Cloud", "Wind"),
            "Bug Hunt" to listOf("Ants", "Bees", "Worms", "Beetles")
        )
        val (title, labels) = sets[rng.nextInt(sets.size)]

        return when (level) {
            1 -> {
                val vals = List(4) { rng.nextInt(1, 10) }
                val idx = rng.nextInt(4)
                MathQuestion(
                    id = id,
                    categoryId = "data_charts",
                    level = 1,
                    relativeScale = 0.32,
                    prompt = "How many for ${labels[idx]}?",
                    visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = 10, stepScale = 1),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vals[idx].toString(),
                    explanation = "The bar for ${labels[idx]} goes up to ${vals[idx]}."
                )
            }
            2 -> {
                val distinctVals = (1..10).shuffled(rng).take(4)
                val askMost = rng.nextBoolean()
                val targetIdx = if (askMost) {
                    distinctVals.indices.maxBy { distinctVals[it] }
                } else {
                    distinctVals.indices.minBy { distinctVals[it] }
                }
                MathQuestion(
                    id = id,
                    categoryId = "data_charts",
                    level = 2,
                    relativeScale = 0.44,
                    prompt = if (askMost) "Which has the MOST?" else "Which has the FEWEST?",
                    visual = QuestionVisual.BarChartDiagram(title, labels, distinctVals, maxScale = 10, stepScale = 1),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = labels[targetIdx],
                    choices = labels,
                    explanation = "${labels[targetIdx]} has ${distinctVals[targetIdx]}, which is the ${if (askMost) "highest" else "lowest"}."
                )
            }
            3 -> {
                val step = when {
                    targetScale < 0.42 -> 2
                    targetScale < 0.72 -> 5
                    else -> listOf(5, 10)[rng.nextInt(2)]
                }
                val vals = List(4) { rng.nextInt(1, 7) * step }
                val idx = rng.nextInt(4)
                MathQuestion(
                    id = id,
                    categoryId = "data_charts",
                    level = 3,
                    relativeScale = when (step) { 2 -> 0.48; 5 -> 0.68; else -> 0.78 },
                    prompt = "Check the scale! What is the value for ${labels[idx]}?",
                    visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = step * 6, stepScale = step),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vals[idx].toString(),
                    explanation = "Reading across to the scale gives ${vals[idx]}."
                )
            }
            4 -> {
                val useScaled = targetScale >= 0.55
                val stepScale = if (useScaled) 2 else 1
                val maxScale = if (useScaled) 20 else 12
                val vals = if (useScaled) {
                    (1..10).map { it * 2 }.shuffled(rng).take(4)
                } else {
                    (2..12).shuffled(rng).take(4)
                }
                val pair = (0..3).shuffled(rng).take(2)
                val hiIdx = if (vals[pair[0]] > vals[pair[1]]) pair[0] else pair[1]
                val loIdx = if (hiIdx == pair[0]) pair[1] else pair[0]
                val diff = vals[hiIdx] - vals[loIdx]
                val askMore = rng.nextBoolean()
                MathQuestion(
                    id = id,
                    categoryId = "data_charts",
                    level = 4,
                    relativeScale = if (useScaled) 0.78 else 0.64,
                    prompt = if (askMore) "How many MORE for ${labels[hiIdx]} than ${labels[loIdx]}?"
                    else "How many FEWER for ${labels[loIdx]} than ${labels[hiIdx]}?",
                    visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = maxScale, stepScale = stepScale),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = diff.toString(),
                    explanation = "${vals[hiIdx]} − ${vals[loIdx]} = $diff."
                )
            }
            else -> {
                if (targetScale < 0.45) {
                    val vals = List(4) { rng.nextInt(2, 10) }
                    val total = vals.sum()
                    MathQuestion(
                        id = id,
                        categoryId = "data_charts",
                        level = 5,
                        relativeScale = 0.60,
                        prompt = "What is the TOTAL of all 4 bars added together?",
                        visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = 10, stepScale = 1),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = total.toString(),
                        explanation = "${vals.joinToString(" + ")} = $total altogether."
                    )
                } else {
                    // Guarantee clean integer mean with every bar on a crisp 1-unit gridline
                    val mean = rng.nextInt(3, 11)
                    val maxOffset = minOf(mean - 1, 12 - mean).coerceAtLeast(1)
                    val d1 = rng.nextInt(1, maxOffset + 1)
                    val d2 = rng.nextInt(0, maxOffset + 1)
                    val vals = listOf(mean - d1, mean + d1, mean - d2, mean + d2).shuffled(rng)
                    MathQuestion(
                        id = id,
                        categoryId = "data_charts",
                        level = 5,
                        relativeScale = 0.86,
                        prompt = "What is the mean (average) of all 4 bars?",
                        visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = 12, stepScale = 1),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = mean.toString(),
                        explanation = "Total is ${vals.sum()}, and ${vals.sum()} ÷ 4 = $mean."
                    )
                }
            }
        }
    }

    fun generateDecimalsPercent(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val shaded = if (targetScale < 0.45) {
                    rng.nextInt(1, 10) * 10
                } else {
                    val cands = (11..99).filter { it % 10 != 0 }
                    cands[rng.nextInt(cands.size)]
                }
                val dec = if (shaded % 10 == 0) "0.${shaded / 10}" else String.format("0.%02d", shaded)
                MathQuestion(
                    id = id,
                    categoryId = "decimals_percent",
                    level = 1,
                    relativeScale = if (shaded % 10 == 0) 0.40 else 0.72,
                    prompt = "Write the shaded part of the hundred square as a decimal",
                    visual = QuestionVisual.HundredSquare(shaded),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = dec,
                    allowDecimal = true,
                    explanation = "$shaded out of 100 squares equals $dec."
                )
            }
            2 -> {
                val subtract = targetScale >= 0.55 && rng.nextBoolean()
                if (!subtract) {
                    var aTenths: Int
                    var bTenths: Int
                    do {
                        aTenths = rng.nextInt(11, 58)
                        bTenths = rng.nextInt(11, 48)
                    } while (aTenths % 10 == 0 || bTenths % 10 == 0 || (aTenths + bTenths) % 10 == 0)
                    val sumTenths = aTenths + bTenths
                    val aStr = formatTenths(aTenths)
                    val bStr = formatTenths(bTenths)
                    val ansStr = formatTenths(sumTenths)
                    val bridges = (aTenths % 10) + (bTenths % 10) >= 10
                    MathQuestion(
                        id = id,
                        categoryId = "decimals_percent",
                        level = 2,
                        relativeScale = if (bridges) 0.78 else 0.48,
                        prompt = "Add the decimals",
                        expression = "$aStr + $bStr = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ansStr,
                        allowDecimal = true,
                        explanation = "$aStr + $bStr = $ansStr."
                    )
                } else {
                    var aTenths: Int
                    var bTenths: Int
                    do {
                        aTenths = rng.nextInt(25, 89)
                        bTenths = rng.nextInt(11, aTenths - 4)
                    } while (aTenths % 10 == 0 || bTenths % 10 == 0 || (aTenths - bTenths) % 10 == 0)
                    val diffTenths = aTenths - bTenths
                    val aStr = formatTenths(aTenths)
                    val bStr = formatTenths(bTenths)
                    val ansStr = formatTenths(diffTenths)
                    val borrows = (aTenths % 10) < (bTenths % 10)
                    MathQuestion(
                        id = id,
                        categoryId = "decimals_percent",
                        level = 2,
                        relativeScale = if (borrows) 0.86 else 0.62,
                        prompt = "Subtract the decimals",
                        expression = "$aStr − $bStr = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ansStr,
                        allowDecimal = true,
                        explanation = "$aStr − $bStr = $ansStr."
                    )
                }
            }
            3 -> {
                val pct = when {
                    targetScale < 0.38 -> listOf(50, 10)[rng.nextInt(2)]
                    targetScale < 0.68 -> listOf(50, 10, 25)[rng.nextInt(3)]
                    else -> listOf(25, 10, 50)[rng.nextInt(3)]
                }
                val base = when (pct) {
                    50 -> rng.nextInt(2, 25) * 2
                    25 -> rng.nextInt(2, 16) * 4
                    else -> rng.nextInt(2, 20) * 10
                }
                val ans = (base * pct) / 100
                MathQuestion(
                    id = id,
                    categoryId = "decimals_percent",
                    level = 3,
                    relativeScale = when (pct) { 50 -> 0.40; 10 -> 0.55; else -> 0.74 },
                    prompt = "Find the percentage",
                    expression = "$pct% of $base = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = when (pct) {
                        50 -> "50% is half: $base ÷ 2 = $ans."
                        25 -> "25% is a quarter: $base ÷ 4 = $ans."
                        else -> "10% is one tenth: $base ÷ 10 = $ans."
                    }
                )
            }
            4 -> {
                val triples = listOf(
                    Triple("1/2", "50%", "0.5"),
                    Triple("1/4", "25%", "0.25"),
                    Triple("3/4", "75%", "0.75"),
                    Triple("1/5", "20%", "0.2"),
                    Triple("2/5", "40%", "0.4"),
                    Triple("3/5", "60%", "0.6"),
                    Triple("4/5", "80%", "0.8"),
                    Triple("1/10", "10%", "0.1"),
                    Triple("3/10", "30%", "0.3"),
                    Triple("7/10", "70%", "0.7"),
                    Triple("9/10", "90%", "0.9")
                )
                val pick = triples[rng.nextInt(triples.size)]
                val mode = rng.nextInt(4)
                val scale = if (pick.first in listOf("1/2", "1/4", "1/10")) 0.46 else 0.76
                when (mode) {
                    0 -> {
                        val distractors = triples.filter { it != pick }.shuffled(rng).take(3).map { it.second }
                        MathQuestion(
                            id = id,
                            categoryId = "decimals_percent",
                            level = 4,
                            relativeScale = scale,
                            prompt = "Which percentage equals ${pick.first}?",
                            expression = "${pick.first} = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = pick.second,
                            choices = (distractors + pick.second).shuffled(rng),
                            explanation = "${pick.first} = ${pick.third} = ${pick.second}."
                        )
                    }
                    1 -> {
                        val distractors = triples.filter { it != pick }.shuffled(rng).take(3).map { it.third }
                        MathQuestion(
                            id = id,
                            categoryId = "decimals_percent",
                            level = 4,
                            relativeScale = scale,
                            prompt = "Which decimal equals ${pick.first}?",
                            expression = "${pick.first} = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = pick.third,
                            choices = (distractors + pick.third).shuffled(rng),
                            explanation = "${pick.first} = ${pick.third} = ${pick.second}."
                        )
                    }
                    2 -> {
                        val distractors = triples.filter { it != pick }.shuffled(rng).take(3).map { it.second }
                        MathQuestion(
                            id = id,
                            categoryId = "decimals_percent",
                            level = 4,
                            relativeScale = scale,
                            prompt = "Which percentage equals ${pick.third}?",
                            expression = "${pick.third} = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = pick.second,
                            choices = (distractors + pick.second).shuffled(rng),
                            explanation = "${pick.third} = ${pick.second} = ${pick.first}."
                        )
                    }
                    else -> {
                        val distractors = triples.filter { it != pick }.shuffled(rng).take(3).map { it.first }
                        MathQuestion(
                            id = id,
                            categoryId = "decimals_percent",
                            level = 4,
                            relativeScale = (scale + 0.06).coerceAtMost(0.88),
                            prompt = "Which fraction equals ${pick.second}?",
                            expression = "${pick.second} = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = pick.first,
                            choices = (distractors + pick.first).shuffled(rng),
                            explanation = "${pick.second} = ${pick.third} = ${pick.first}."
                        )
                    }
                }
            }
            else -> {
                val pctPool = if (targetScale < 0.50) {
                    listOf(20, 30, 40, 60, 75, 80)
                } else {
                    listOf(5, 15, 20, 30, 35, 40, 60, 75, 80, 90)
                }
                val pct = pctPool[rng.nextInt(pctPool.size)]
                val base = when (pct) {
                    75 -> rng.nextInt(2, 21) * 4
                    5, 15, 35 -> rng.nextInt(2, 13) * 20
                    20, 40, 60, 80 -> rng.nextInt(2, 21) * 5
                    else -> rng.nextInt(2, 21) * 10
                }
                val ans = (base * pct) / 100
                MathQuestion(
                    id = id,
                    categoryId = "decimals_percent",
                    level = 5,
                    relativeScale = if (pct in listOf(5, 15, 35)) 0.90 else 0.78,
                    prompt = "Work out the percentage",
                    expression = "$pct% of $base = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$pct% of $base = $ans."
                )
            }
        }
    }

    fun generateAlgebraRatio(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val letters = listOf("n", "x", "a", "y")
        return when (level) {
            1 -> {
                val mode = if (targetScale < 0.45) rng.nextInt(2) else rng.nextInt(4)
                when (mode) {
                    0 -> {
                        val missing = rng.nextInt(3, 18)
                        val add = rng.nextInt(4, 18)
                        val total = missing + add
                        MathQuestion(
                            id = id,
                            categoryId = "algebra_ratio",
                            level = 1,
                            relativeScale = ArithmeticGenerators.computeSubtractionScale(total, add),
                            prompt = "What number belongs in the box?",
                            expression = "□ + $add = $total",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = missing.toString(),
                            explanation = "$total − $add = $missing, so □ = $missing."
                        )
                    }
                    1 -> {
                        val add = rng.nextInt(4, 18)
                        val missing = rng.nextInt(3, 18)
                        val total = add + missing
                        MathQuestion(
                            id = id,
                            categoryId = "algebra_ratio",
                            level = 1,
                            relativeScale = ArithmeticGenerators.computeSubtractionScale(total, add),
                            prompt = "What number belongs in the box?",
                            expression = "$add + □ = $total",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = missing.toString(),
                            explanation = "$total − $add = $missing, so □ = $missing."
                        )
                    }
                    2 -> {
                        val sub = rng.nextInt(3, 15)
                        val res = rng.nextInt(4, 18)
                        val missing = sub + res
                        MathQuestion(
                            id = id,
                            categoryId = "algebra_ratio",
                            level = 1,
                            relativeScale = 0.62,
                            prompt = "What number belongs in the box?",
                            expression = "□ − $sub = $res",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = missing.toString(),
                            explanation = "$res + $sub = $missing, so □ = $missing."
                        )
                    }
                    else -> {
                        val missing = rng.nextInt(3, 16)
                        val res = rng.nextInt(3, 16)
                        val total = missing + res
                        MathQuestion(
                            id = id,
                            categoryId = "algebra_ratio",
                            level = 1,
                            relativeScale = 0.66,
                            prompt = "What number belongs in the box?",
                            expression = "$total − □ = $res",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = missing.toString(),
                            explanation = "$total − $res = $missing, so □ = $missing."
                        )
                    }
                }
            }
            2 -> {
                val v = letters[rng.nextInt(letters.size)]
                when (rng.nextInt(4)) {
                    0 -> {
                        val k = rng.nextInt(3, 10)
                        val n = rng.nextInt(2, 13)
                        val rhs = k * n
                        MathQuestion(
                            id = id,
                            categoryId = "algebra_ratio",
                            level = 2,
                            relativeScale = ArithmeticGenerators.computeMultiplicationScale(k, n),
                            prompt = "Solve for $v",
                            expression = "${k}$v = $rhs",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = n.toString(),
                            explanation = "Divide both sides by $k: $v = $rhs ÷ $k = $n."
                        )
                    }
                    1 -> {
                        val c = rng.nextInt(5, 25)
                        val n = rng.nextInt(4, 30)
                        val rhs = n + c
                        MathQuestion(
                            id = id,
                            categoryId = "algebra_ratio",
                            level = 2,
                            relativeScale = 0.46,
                            prompt = "Solve for $v",
                            expression = "$v + $c = $rhs",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = n.toString(),
                            explanation = "Subtract $c from both sides: $v = $rhs − $c = $n."
                        )
                    }
                    2 -> {
                        val c = rng.nextInt(4, 22)
                        val rhs = rng.nextInt(5, 28)
                        val n = rhs + c
                        MathQuestion(
                            id = id,
                            categoryId = "algebra_ratio",
                            level = 2,
                            relativeScale = 0.54,
                            prompt = "Solve for $v",
                            expression = "$v − $c = $rhs",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = n.toString(),
                            explanation = "Add $c to both sides: $v = $rhs + $c = $n."
                        )
                    }
                    else -> {
                        val k = rng.nextInt(2, 9)
                        val res = rng.nextInt(3, 11)
                        val n = k * res
                        MathQuestion(
                            id = id,
                            categoryId = "algebra_ratio",
                            level = 2,
                            relativeScale = 0.64,
                            prompt = "Solve for $v",
                            expression = "$v ÷ $k = $res",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = n.toString(),
                            explanation = "Multiply both sides by $k: $v = $res × $k = $n."
                        )
                    }
                }
            }
            3 -> {
                val v = letters[rng.nextInt(letters.size)]
                val k = rng.nextInt(2, 8)
                val n = rng.nextInt(2, 11)
                val useMinus = targetScale >= 0.48 && rng.nextBoolean()
                if (!useMinus) {
                    val c = rng.nextInt(3, 16)
                    val rhs = k * n + c
                    MathQuestion(
                        id = id,
                        categoryId = "algebra_ratio",
                        level = 3,
                        relativeScale = (0.58 + k * 0.04).coerceAtMost(0.88),
                        prompt = "Solve the two-step equation for $v",
                        expression = "${k}$v + $c = $rhs",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = n.toString(),
                        explanation = "First subtract $c (${rhs - c}), then divide by $k to get $v = $n."
                    )
                } else {
                    val maxC = (k * n - 1).coerceAtMost(15)
                    val c = rng.nextInt(1, maxC + 1)
                    val rhs = k * n - c
                    MathQuestion(
                        id = id,
                        categoryId = "algebra_ratio",
                        level = 3,
                        relativeScale = (0.66 + k * 0.04).coerceAtMost(0.92),
                        prompt = "Solve the two-step equation for $v",
                        expression = "${k}$v − $c = $rhs",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = n.toString(),
                        explanation = "First add $c (${rhs + c}), then divide by $k to get $v = $n."
                    )
                }
            }
            4 -> {
                val coprimeRatios = listOf(
                    1 to 2, 1 to 3, 2 to 3, 1 to 4, 3 to 4,
                    1 to 5, 2 to 5, 3 to 5, 4 to 5, 2 to 7, 3 to 7
                )
                val contexts = listOf(
                    Triple("Blue", "yellow", "beads"),
                    Triple("Red", "green", "apples"),
                    Triple("Orange", "purple", "counters"),
                    Triple("Gold", "silver", "stickers"),
                    Triple("Oak", "birch", "trees")
                )
                val (r1, r2) = coprimeRatios[rng.nextInt(coprimeRatios.size)]
                val (firstLabel, secondLabel, noun) = contexts[rng.nextInt(contexts.size)]
                val scaleMult = rng.nextInt(2, 9)
                val askSecond = rng.nextBoolean()
                if (askSecond) {
                    val given = r1 * scaleMult
                    val ans = r2 * scaleMult
                    MathQuestion(
                        id = id,
                        categoryId = "algebra_ratio",
                        level = 4,
                        relativeScale = (0.54 + scaleMult * 0.04).coerceAtMost(0.88),
                        prompt = "$firstLabel to $secondLabel $noun are in the ratio $r1 : $r2. If there are $given ${firstLabel.lowercase()}, how many $secondLabel?",
                        expression = "$r1 : $r2  =  $given : ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "$given is $r1 × $scaleMult, so multiply $r2 × $scaleMult = $ans."
                    )
                } else {
                    val given = r2 * scaleMult
                    val ans = r1 * scaleMult
                    MathQuestion(
                        id = id,
                        categoryId = "algebra_ratio",
                        level = 4,
                        relativeScale = (0.58 + scaleMult * 0.04).coerceAtMost(0.90),
                        prompt = "$firstLabel to $secondLabel $noun are in the ratio $r1 : $r2. If there are $given $secondLabel, how many ${firstLabel.lowercase()}?",
                        expression = "$r1 : $r2  =  ? : $given",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "$given is $r2 × $scaleMult, so multiply $r1 × $scaleMult = $ans."
                    )
                }
            }
            else -> {
                // True SATs Algebra & Ratio (substitution, sharing in a ratio, and bracket equations)
                when (rng.nextInt(3)) {
                    0 -> {
                        val v = letters[rng.nextInt(letters.size)]
                        val valN = rng.nextInt(3, 12)
                        val k = rng.nextInt(2, 8)
                        val useMinus = rng.nextBoolean()
                        if (!useMinus) {
                            val c = rng.nextInt(3, 18)
                            val ans = k * valN + c
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 5,
                                relativeScale = 0.78,
                                prompt = "Substitute $v = $valN to find the value of the expression",
                                expression = "If $v = $valN,  ${k}$v + $c = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "${k} × $valN = ${k * valN}, then ${k * valN} + $c = $ans."
                            )
                        } else {
                            val c = rng.nextInt(2, (k * valN - 1).coerceAtMost(18).coerceAtLeast(3))
                            val ans = k * valN - c
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 5,
                                relativeScale = 0.82,
                                prompt = "Substitute $v = $valN to find the value of the expression",
                                expression = "If $v = $valN,  ${k}$v − $c = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "${k} × $valN = ${k * valN}, then ${k * valN} − $c = $ans."
                            )
                        }
                    }
                    1 -> {
                        val coprimeRatios = listOf(1 to 2, 1 to 3, 2 to 3, 1 to 4, 3 to 4, 2 to 5, 3 to 5, 4 to 5)
                        val (r1, r2) = coprimeRatios[rng.nextInt(coprimeRatios.size)]
                        val part = rng.nextInt(3, 13)
                        val total = (r1 + r2) * part
                        val names = listOf("Mia" to "Leo", "Sam" to "Zoe", "Amir" to "Ruby", "Noah" to "Freya")
                        val (p1, p2) = names[rng.nextInt(names.size)]
                        val items = listOf("stickers", "marbles", "cards", "tokens")
                        val item = items[rng.nextInt(items.size)]
                        val askFirst = rng.nextBoolean()
                        val targetName = if (askFirst) p1 else p2
                        val targetParts = if (askFirst) r1 else r2
                        val ans = targetParts * part
                        MathQuestion(
                            id = id,
                            categoryId = "algebra_ratio",
                            level = 5,
                            relativeScale = 0.88,
                            prompt = "Share $total $item between $p1 and $p2 in the ratio $r1 : $r2. How many does $targetName get?",
                            expression = "$total shared in $r1 : $r2",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            unitSuffix = item,
                            explanation = "$r1 + $r2 = ${r1 + r2} parts. 1 part = $total ÷ ${r1 + r2} = $part, so $targetName gets $targetParts × $part = $ans $item."
                        )
                    }
                    else -> {
                        val v = letters[rng.nextInt(letters.size)]
                        val k = rng.nextInt(2, 7)
                        val c = rng.nextInt(2, 9)
                        val useMinus = rng.nextBoolean()
                        if (!useMinus) {
                            val n = rng.nextInt(2, 11)
                            val rhs = k * (n + c)
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 5,
                                relativeScale = 0.90,
                                prompt = "Solve the bracket equation for $v",
                                expression = "$k($v + $c) = $rhs",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = n.toString(),
                                explanation = "Divide by $k: $v + $c = ${n + c}, then subtract $c to get $v = $n."
                            )
                        } else {
                            val n = c + rng.nextInt(2, 10)
                            val rhs = k * (n - c)
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 5,
                                relativeScale = 0.92,
                                prompt = "Solve the bracket equation for $v",
                                expression = "$k($v − $c) = $rhs",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = n.toString(),
                                explanation = "Divide by $k: $v − $c = ${n - c}, then add $c to get $v = $n."
                            )
                        }
                    }
                }
            }
        }
    }

    private fun gcd(a: Int, b: Int): Int {
        var x = a
        var y = b
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x
    }

    private fun reducedFractionKey(frac: String): Pair<Int, Int> {
        val parts = frac.split("/")
        if (parts.size != 2) return 0 to 1
        val n = parts[0].toIntOrNull() ?: 0
        val d = parts[1].toIntOrNull()?.coerceAtLeast(1) ?: 1
        val g = gcd(n, d).coerceAtLeast(1)
        return (n / g) to (d / g)
    }

    private fun fractionsEqual(a: String, b: String): Boolean =
        reducedFractionKey(a) == reducedFractionKey(b)

    private fun pickDistinctFractionDistractors(
        correct: String,
        candidates: Set<String>,
        rng: Random
    ): List<String> {
        val correctKey = reducedFractionKey(correct)
        val chosen = mutableListOf<String>()
        val usedKeys = mutableSetOf(correctKey)
        for (cand in candidates.shuffled(rng)) {
            val key = reducedFractionKey(cand)
            if (key !in usedKeys) {
                usedKeys += key
                chosen += cand
                if (chosen.size == 3) break
            }
        }
        // Fallback pool if needed
        val fallback = listOf("1/2", "1/3", "2/3", "1/4", "3/4", "1/5", "2/5", "3/5", "4/5", "1/6", "5/6", "1/8", "3/8", "5/8")
        for (fb in fallback.shuffled(rng)) {
            if (chosen.size >= 3) break
            val key = reducedFractionKey(fb)
            if (key !in usedKeys) {
                usedKeys += key
                chosen += fb
            }
        }
        return chosen
    }

    private fun formatTenths(tenths: Int): String {
        val whole = tenths / 10
        val frac = tenths % 10
        return if (frac == 0) "$whole" else "$whole.$frac"
    }
}
