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
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                if (tier == 2) {
                    val dens = listOf(2, 3, 4, 5, 6, 8, 10).shuffled(rng).take(4)
                    val askLargest = rng.nextBoolean()
                    val bestDen = if (askLargest) dens.min() else dens.max()
                    val correct = "1/$bestDen"
                    MathQuestion(
                        id = id,
                        categoryId = "fractions",
                        level = 1,
                        relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                        prompt = "Compare the unit fractions",
                        focusText = if (askLargest) "Which unit fraction is the LARGEST?" else "Which unit fraction is the SMALLEST?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = dens.map { "1/$it" }.shuffled(rng),
                        explanation = if (askLargest) "Fewer equal parts means each piece is bigger, so $correct is largest."
                        else "More equal parts means each piece is smaller, so $correct is smallest."
                    )
                } else {
                    val denPool = if (tier == 0) listOf(2, 4, 3) else listOf(3, 4, 5, 6, 8)
                    val den = denPool[rng.nextInt(denPool.size)]
                    val correct = "1/$den"
                    val distractors = listOf("1/2", "1/3", "1/4", "1/5", "1/6", "1/8", "2/3", "2/5")
                        .filter { !fractionsEqual(it, correct) }
                        .shuffled(rng)
                        .distinctBy { reducedFractionKey(it) }
                        .take(3)
                    val fraction = if (tier == 0) {
                        when (den) { 2 -> 0.16; 4 -> 0.24; else -> 0.30 }
                    } else {
                        when (den) { 3, 4 -> 0.46; 5, 6 -> 0.54; else -> 0.62 }
                    }
                    MathQuestion(
                        id = id,
                        categoryId = "fractions",
                        level = 1,
                        relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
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
                val orderedDens = listOf(3, 4, 5, 6, 8, 9, 10)
                val pick = DifficultyPhasing.pickOrdered(orderedDens, targetScale, rng, minWindowSize = 3)
                val den = pick.value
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
                    relativeScale = pick.scale,
                    prompt = "Which fraction matches the shaded part?",
                    visual = QuestionVisual.FractionDiagram(num, den, style),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (distractors + correct).shuffled(rng),
                    explanation = "$num out of $den equal parts are shaded ($correct)."
                )
            }
            3 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (num, den, factor) = when (tier) {
                    0 -> {
                        val d = listOf(2, 4, 5, 10)[rng.nextInt(4)]
                        Triple(1, d, rng.nextInt(2, 8))
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val d = listOf(3, 6, 7, 8, 9)[rng.nextInt(5)]
                            Triple(1, d, rng.nextInt(2, 10))
                        } else {
                            val pair = listOf(2 to 3, 3 to 4, 2 to 5, 3 to 5)[rng.nextInt(4)]
                            Triple(pair.first, pair.second, rng.nextInt(2, 9))
                        }
                    }
                    else -> {
                        val d = listOf(4, 5, 6, 7, 8, 9, 10)[rng.nextInt(7)]
                        val nonUnit = (2 until d).filter { gcd(it, d) == 1 }
                        val n = nonUnit[rng.nextInt(nonUnit.size)]
                        Triple(n, d, rng.nextInt(3, 11))
                    }
                }
                val total = den * factor
                val ans = num * factor
                val fraction = when (tier) {
                    0 -> 0.22
                    1 -> if (num == 1) 0.48 else 0.58
                    else -> 0.84
                }
                MathQuestion(
                    id = id,
                    categoryId = "fractions",
                    level = 3,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Find the fraction of the amount",
                    expression = "$num/$den of $total = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$total ÷ $den = $factor, then $factor × $num = $ans."
                )
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val unitBases = listOf(1 to 2, 1 to 3, 1 to 4, 1 to 5, 1 to 6)
                val nonUnitBases = listOf(2 to 3, 3 to 4, 2 to 5, 3 to 5, 4 to 5, 5 to 6, 3 to 8, 5 to 8, 3 to 10, 7 to 10)
                when (tier) {
                    0 -> {
                        val (n, d) = unitBases[rng.nextInt(unitBases.size)]
                        val mult = rng.nextInt(2, 5)
                        val bigNum = n * mult
                        val bigDen = d * mult
                        MathQuestion(
                            id = id,
                            categoryId = "fractions",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Find the missing numerator for the equivalent fraction",
                            expression = "$n/$d = ?/$bigDen",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = bigNum.toString(),
                            explanation = "Multiply top and bottom by $mult: $n/$d = $bigNum/$bigDen."
                        )
                    }
                    1 -> {
                        val (n, d) = nonUnitBases[rng.nextInt(nonUnitBases.size)]
                        val mult = rng.nextInt(2, 6)
                        val bigNum = n * mult
                        val bigDen = d * mult
                        MathQuestion(
                            id = id,
                            categoryId = "fractions",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Find the missing numerator for the equivalent fraction",
                            expression = "$n/$d = ?/$bigDen",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = bigNum.toString(),
                            explanation = "Multiply top and bottom by $mult: $n/$d = $bigNum/$bigDen."
                        )
                    }
                    else -> {
                        val (n, d) = (unitBases + nonUnitBases)[rng.nextInt(unitBases.size + nonUnitBases.size)]
                        val mult = rng.nextInt(2, 7)
                        val bigNum = n * mult
                        val bigDen = d * mult
                        MathQuestion(
                            id = id,
                            categoryId = "fractions",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                            prompt = "Simplify the equivalent fraction",
                            expression = "$bigNum/$bigDen = ?/$d",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = n.toString(),
                            explanation = "Divide top and bottom by $mult: $bigNum/$bigDen = $n/$d."
                        )
                    }
                }
            }
            else -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val den = listOf(4, 5, 6, 8, 10)[rng.nextInt(5)]
                        val a = rng.nextInt(1, den - 1)
                        val b = rng.nextInt(1, den - a)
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
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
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
                        if (rng.nextBoolean()) {
                            val a = rng.nextInt(1, den - 1)
                            val b = rng.nextInt(1, den - a)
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
                                relativeScale = DifficultyPhasing.calibratedScale(0.48, targetScale),
                                prompt = "Add the fractions",
                                expression = "$a/$den + $b/$den = ?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = (distractors + correct).shuffled(rng),
                                explanation = "Keep the same denominator ($den) and add the tops: $a + $b = $sum → $correct."
                            )
                        } else {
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
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Subtract the fractions",
                                expression = "$a/$den − $b/$den = ?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = (distractors + correct).shuffled(rng),
                                explanation = "Keep the same denominator ($den) and subtract the tops: $a − $b = $diff → $correct."
                            )
                        }
                    }
                    else -> {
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
                        val pick = DifficultyPhasing.pickOrdered(relatedTasks, targetScale, rng)
                        val (expr, correct, exp) = pick.value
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
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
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
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val maxScale = when (tier) { 0 -> 6; 1 -> 10; else -> 12 }
                val vals = (1..maxScale).shuffled(rng).take(4)
                val idx = rng.nextInt(4)
                if (tier == 2) {
                    MathQuestion(
                        id = id,
                        categoryId = "data_charts",
                        level = 1,
                        relativeScale = DifficultyPhasing.calibratedScale(0.82, targetScale),
                        prompt = "Read the bar chart",
                        focusText = "Which bar has a value of exactly ${vals[idx]}?",
                        visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = maxScale, stepScale = 1),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = labels[idx],
                        choices = labels,
                        explanation = "Reading across from ${vals[idx]} hits the bar for ${labels[idx]}."
                    )
                } else {
                    val fraction = if (tier == 0) 0.22 else 0.54
                    MathQuestion(
                        id = id,
                        categoryId = "data_charts",
                        level = 1,
                        relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                        prompt = "Read the bar chart",
                        focusText = "How many did ${labels[idx]} get?",
                        visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = maxScale, stepScale = 1),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = vals[idx].toString(),
                        explanation = "The bar for ${labels[idx]} goes up to ${vals[idx]}."
                    )
                }
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val distinctVals = when (tier) {
                    0 -> listOf(1, 3, 6, 9).map { (it + rng.nextInt(0, 2)).coerceAtMost(10) }.distinct().let {
                        if (it.size == 4) it.shuffled(rng) else listOf(2, 4, 7, 10).shuffled(rng)
                    }
                    1 -> (1..10).shuffled(rng).take(4)
                    else -> {
                        val base = rng.nextInt(2, 7)
                        listOf(base, base + 1, base + 2, base + 3).shuffled(rng)
                    }
                }
                val askMost = when (tier) {
                    0 -> true
                    1 -> rng.nextBoolean()
                    else -> rng.nextFloat() < 0.35f
                }
                val targetIdx = if (askMost) {
                    distinctVals.indices.maxBy { distinctVals[it] }
                } else {
                    distinctVals.indices.minBy { distinctVals[it] }
                }
                val fraction = when (tier) {
                    0 -> 0.20
                    1 -> 0.52
                    else -> 0.84
                }
                MathQuestion(
                    id = id,
                    categoryId = "data_charts",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Compare the bars on the chart",
                    focusText = if (askMost) "Which has the MOST?" else "Which has the FEWEST?",
                    visual = QuestionVisual.BarChartDiagram(title, labels, distinctVals, maxScale = 10, stepScale = 1),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = labels[targetIdx],
                    choices = labels,
                    explanation = "${labels[targetIdx]} has ${distinctVals[targetIdx]}, which is the ${if (askMost) "highest" else "lowest"}."
                )
            }
            3 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val step = when (tier) {
                    0 -> 2
                    1 -> 5
                    else -> listOf(5, 10)[rng.nextInt(2)]
                }
                val maxMult = if (tier == 0) 5 else 6
                val vals = List(4) { rng.nextInt(1, maxMult + 1) * step }
                val idx = rng.nextInt(4)
                val fraction = when (tier) {
                    0 -> 0.22
                    1 -> 0.54
                    else -> if (step == 10) 0.88 else 0.80
                }
                MathQuestion(
                    id = id,
                    categoryId = "data_charts",
                    level = 3,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Read the scaled bar chart",
                    focusText = "What is the value for ${labels[idx]}?",
                    visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = step * 6, stepScale = step),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vals[idx].toString(),
                    explanation = "Reading across to the scale gives ${vals[idx]}."
                )
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val useScaled = tier == 2
                val stepScale = if (useScaled) 2 else 1
                val maxScale = when (tier) { 0 -> 10; 1 -> 12; else -> 20 }
                val vals = if (useScaled) {
                    (1..10).map { it * 2 }.shuffled(rng).take(4)
                } else {
                    (1..maxScale).shuffled(rng).take(4)
                }
                val pair = (0..3).shuffled(rng).take(2)
                val hiIdx = if (vals[pair[0]] > vals[pair[1]]) pair[0] else pair[1]
                val loIdx = if (hiIdx == pair[0]) pair[1] else pair[0]
                val diff = vals[hiIdx] - vals[loIdx]
                val askMore = if (tier == 0) true else rng.nextBoolean()
                val fraction = when (tier) {
                    0 -> 0.22
                    1 -> 0.54
                    else -> 0.86
                }
                MathQuestion(
                    id = id,
                    categoryId = "data_charts",
                    level = 4,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Find the difference on the bar chart",
                    focusText = if (askMore) "How many MORE for ${labels[hiIdx]} than ${labels[loIdx]}?"
                    else "How many FEWER for ${labels[loIdx]} than ${labels[hiIdx]}?",
                    visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = maxScale, stepScale = stepScale),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = diff.toString(),
                    explanation = "${vals[hiIdx]} − ${vals[loIdx]} = $diff."
                )
            }
            else -> {
                val askMean = when {
                    targetScale < 0.42 -> false
                    targetScale >= 0.68 -> true
                    else -> rng.nextBoolean()
                }
                if (!askMean) {
                    val maxBar = if (targetScale < 0.36) 7 else 10
                    val vals = List(4) { rng.nextInt(2, maxBar + 1) }
                    val total = vals.sum()
                    val fraction = if (targetScale < 0.36) 0.24 else 0.50
                    MathQuestion(
                        id = id,
                        categoryId = "data_charts",
                        level = 5,
                        relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                        prompt = "Analyse the bar chart",
                        focusText = "What is the TOTAL of all 4 bars added together?",
                        visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = 10, stepScale = 1),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = total.toString(),
                        explanation = "${vals.joinToString(" + ")} = $total altogether."
                    )
                } else {
                    val mean = DifficultyPhasing.phasedInt(3, 11, targetScale, rng)
                    val maxOffset = minOf(mean - 1, 12 - mean).coerceAtLeast(1)
                    val d1 = rng.nextInt(1, maxOffset + 1)
                    val d2 = rng.nextInt(0, maxOffset + 1)
                    val vals = listOf(mean - d1, mean + d1, mean - d2, mean + d2).shuffled(rng)
                    val fraction = if (targetScale >= 0.68) 0.86 else 0.62
                    MathQuestion(
                        id = id,
                        categoryId = "data_charts",
                        level = 5,
                        relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                        prompt = "Analyse the bar chart",
                        focusText = "What is the mean (average) of all 4 bars?",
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
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val shaded = when (tier) {
                    0 -> rng.nextInt(1, 10) * 10
                    1 -> {
                        val cands = (11..59).filter { it % 10 != 0 }
                        cands[rng.nextInt(cands.size)]
                    }
                    else -> {
                        val cands = ((1..9) + (61..99).filter { it % 10 != 0 })
                        cands[rng.nextInt(cands.size)]
                    }
                }
                val dec = if (shaded % 10 == 0) "0.${shaded / 10}" else String.format("0.%02d", shaded)
                val fraction = when {
                    shaded % 10 == 0 -> 0.18 + (shaded / 10) * 0.015
                    shaded < 10 -> 0.90
                    else -> (0.45 + shaded * 0.004).coerceAtMost(0.88)
                }
                MathQuestion(
                    id = id,
                    categoryId = "decimals_percent",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Write the shaded part of the hundred square as a decimal",
                    visual = QuestionVisual.HundredSquare(shaded),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = dec,
                    allowDecimal = true,
                    explanation = "$shaded out of 100 squares equals $dec."
                )
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        // Addition without bridging a whole number
                        var aTenths: Int
                        var bTenths: Int
                        do {
                            val aWhole = rng.nextInt(1, 5)
                            val bWhole = rng.nextInt(1, 4)
                            val aFrac = rng.nextInt(1, 8)
                            val bFrac = rng.nextInt(1, 9 - aFrac)
                            aTenths = aWhole * 10 + aFrac
                            bTenths = bWhole * 10 + bFrac
                        } while (aTenths % 10 == 0 || bTenths % 10 == 0 || (aTenths + bTenths) % 10 == 0)
                        val sumTenths = aTenths + bTenths
                        val aStr = formatTenths(aTenths)
                        val bStr = formatTenths(bTenths)
                        val ansStr = formatTenths(sumTenths)
                        MathQuestion(
                            id = id,
                            categoryId = "decimals_percent",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "Add the decimals",
                            expression = "$aStr + $bStr = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ansStr,
                            allowDecimal = true,
                            explanation = "$aStr + $bStr = $ansStr."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            // Addition bridging across a whole number
                            var aTenths: Int
                            var bTenths: Int
                            do {
                                val aWhole = rng.nextInt(1, 6)
                                val bWhole = rng.nextInt(1, 5)
                                val aFrac = rng.nextInt(3, 10)
                                val bFrac = rng.nextInt(11 - aFrac, 10)
                                aTenths = aWhole * 10 + aFrac
                                bTenths = bWhole * 10 + bFrac
                            } while (aTenths % 10 == 0 || bTenths % 10 == 0 || (aTenths + bTenths) % 10 == 0)
                            val sumTenths = aTenths + bTenths
                            val aStr = formatTenths(aTenths)
                            val bStr = formatTenths(bTenths)
                            val ansStr = formatTenths(sumTenths)
                            MathQuestion(
                                id = id,
                                categoryId = "decimals_percent",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Add the decimals",
                                expression = "$aStr + $bStr = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ansStr,
                                allowDecimal = true,
                                explanation = "$aStr + $bStr = $ansStr."
                            )
                        } else {
                            // Subtraction without borrowing
                            var aTenths: Int
                            var bTenths: Int
                            do {
                                val aWhole = rng.nextInt(3, 9)
                                val bWhole = rng.nextInt(1, aWhole)
                                val aFrac = rng.nextInt(3, 10)
                                val bFrac = rng.nextInt(1, aFrac)
                                aTenths = aWhole * 10 + aFrac
                                bTenths = bWhole * 10 + bFrac
                            } while (aTenths % 10 == 0 || bTenths % 10 == 0 || (aTenths - bTenths) % 10 == 0)
                            val diffTenths = aTenths - bTenths
                            val aStr = formatTenths(aTenths)
                            val bStr = formatTenths(bTenths)
                            val ansStr = formatTenths(diffTenths)
                            MathQuestion(
                                id = id,
                                categoryId = "decimals_percent",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Subtract the decimals",
                                expression = "$aStr − $bStr = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ansStr,
                                allowDecimal = true,
                                explanation = "$aStr − $bStr = $ansStr."
                            )
                        }
                    }
                    else -> {
                        // Subtraction WITH borrowing across a whole number
                        var aTenths: Int
                        var bTenths: Int
                        do {
                            val aWhole = rng.nextInt(4, 10)
                            val bWhole = rng.nextInt(1, aWhole - 1)
                            val aFrac = rng.nextInt(1, 8)
                            val bFrac = rng.nextInt(aFrac + 1, 10)
                            aTenths = aWhole * 10 + aFrac
                            bTenths = bWhole * 10 + bFrac
                        } while (aTenths % 10 == 0 || bTenths % 10 == 0 || (aTenths - bTenths) % 10 == 0)
                        val diffTenths = aTenths - bTenths
                        val aStr = formatTenths(aTenths)
                        val bStr = formatTenths(bTenths)
                        val ansStr = formatTenths(diffTenths)
                        MathQuestion(
                            id = id,
                            categoryId = "decimals_percent",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Subtract the decimals",
                            expression = "$aStr − $bStr = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ansStr,
                            allowDecimal = true,
                            explanation = "$aStr − $bStr = $ansStr."
                        )
                    }
                }
            }
            3 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (pct, base, fraction) = when (tier) {
                    0 -> {
                        if (rng.nextFloat() < 0.65f) {
                            val b = rng.nextInt(2, 16) * 2
                            Triple(50, b, 0.22)
                        } else {
                            val b = rng.nextInt(2, 11) * 10
                            Triple(10, b, 0.28)
                        }
                    }
                    1 -> {
                        when (rng.nextInt(3)) {
                            0 -> Triple(10, rng.nextInt(6, 21) * 10, 0.50)
                            1 -> Triple(25, rng.nextInt(2, 10) * 4, 0.58)
                            else -> Triple(50, rng.nextInt(15, 35) * 2, 0.52)
                        }
                    }
                    else -> {
                        if (rng.nextFloat() < 0.65f) {
                            Triple(25, rng.nextInt(8, 21) * 4, 0.86)
                        } else {
                            Triple(10, rng.nextInt(12, 31) * 10, 0.78)
                        }
                    }
                }
                val ans = (base * pct) / 100
                MathQuestion(
                    id = id,
                    categoryId = "decimals_percent",
                    level = 3,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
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
                // Ordered developmentally: halves/quarters/tenths -> fifths -> twentieths/hundredths -> eighths
                val triples = listOf(
                    Triple("1/2", "50%", "0.5"),
                    Triple("1/4", "25%", "0.25"),
                    Triple("1/10", "10%", "0.1"),
                    Triple("3/4", "75%", "0.75"),
                    Triple("1/5", "20%", "0.2"),
                    Triple("3/10", "30%", "0.3"),
                    Triple("7/10", "70%", "0.7"),
                    Triple("9/10", "90%", "0.9"),
                    Triple("2/5", "40%", "0.4"),
                    Triple("3/5", "60%", "0.6"),
                    Triple("4/5", "80%", "0.8"),
                    Triple("1/20", "5%", "0.05"),
                    Triple("1/100", "1%", "0.01"),
                    Triple("1/8", "12.5%", "0.125"),
                    Triple("3/8", "37.5%", "0.375")
                )
                val picked = DifficultyPhasing.pickOrdered(triples, targetScale, rng)
                val pick = picked.value
                val mode = if (targetScale < 0.36) rng.nextInt(3) else rng.nextInt(4)
                val scale = (picked.scale + if (mode == 3) 0.05 else 0.0).coerceAtMost(0.96)
                when (mode) {
                    0 -> {
                        val distractors = triples.filter { it != pick }.shuffled(rng).take(3).map { it.second }
                        MathQuestion(
                            id = id,
                            categoryId = "decimals_percent",
                            level = 4,
                            relativeScale = scale,
                            prompt = "Match the equivalent value",
                            focusText = "Choose the matching percentage",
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
                            prompt = "Match the equivalent value",
                            focusText = "Choose the matching decimal",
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
                            prompt = "Match the equivalent value",
                            focusText = "Choose the matching percentage",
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
                            relativeScale = scale,
                            prompt = "Match the equivalent value",
                            focusText = "Choose the matching fraction",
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
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val pctPool = listOf(20, 30, 40, 60, 75, 80, 90)
                        val pct = pctPool[rng.nextInt(pctPool.size)]
                        val base = when (pct) {
                            75 -> rng.nextInt(2, 13) * 4
                            20, 40, 60, 80 -> rng.nextInt(2, 13) * 5
                            else -> rng.nextInt(2, 13) * 10
                        }
                        val ans = (base * pct) / 100
                        MathQuestion(
                            id = id,
                            categoryId = "decimals_percent",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "Work out the percentage",
                            expression = "$pct% of $base = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "$pct% of $base = $ans."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val pct = listOf(5, 15, 35, 75)[rng.nextInt(4)]
                            val base = if (pct == 75) rng.nextInt(6, 21) * 4 else rng.nextInt(2, 13) * 20
                            val ans = (base * pct) / 100
                            MathQuestion(
                                id = id,
                                categoryId = "decimals_percent",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Work out the percentage",
                                expression = "$pct% of $base = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "$pct% of $base = $ans."
                            )
                        } else {
                            val pct = listOf(10, 20, 25, 50)[rng.nextInt(4)]
                            val base = when (pct) {
                                25 -> rng.nextInt(4, 15) * 4
                                20 -> rng.nextInt(4, 15) * 5
                                10 -> rng.nextInt(3, 13) * 10
                                else -> rng.nextInt(5, 21) * 2
                            }
                            val delta = (base * pct) / 100
                            val isDiscount = rng.nextBoolean()
                            val ans = if (isDiscount) base - delta else base + delta
                            val items = listOf("coat", "scooter", "bike helmet", "backpack", "trainers", "jacket")
                            val item = items[rng.nextInt(items.size)]
                            MathQuestion(
                                id = id,
                                categoryId = "decimals_percent",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.60, targetScale),
                                prompt = "Work out the percentage change",
                                focusText = if (isDiscount) {
                                    "A $item costs £$base and has $pct% off in a sale. What is the new price in pounds?"
                                } else {
                                    "Increase $base by $pct%."
                                },
                                expression = if (isDiscount) "£$base − $pct% = ?" else "$base + $pct% = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                unitPrefix = if (isDiscount) "£" else null,
                                explanation = "$pct% of $base = $delta. ${if (isDiscount) "$base − $delta" else "$base + $delta"} = $ans."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextFloat() < 0.60f) {
                            // UK Y6 reverse percentage ("25% of a number is 18. What is the whole number?")
                            val pct = listOf(10, 20, 25, 50)[rng.nextInt(4)]
                            val mult = 100 / pct
                            val part = rng.nextInt(4, 24)
                            val whole = part * mult
                            MathQuestion(
                                id = id,
                                categoryId = "decimals_percent",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.90, targetScale),
                                prompt = "Find the whole number from the percentage",
                                focusText = "$pct% of a mystery number is $part. What is the whole number?",
                                expression = "$pct% of ? = $part",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = whole.toString(),
                                explanation = "$pct% is 1/$mult of the number, so multiply by $mult: $part × $mult = $whole."
                            )
                        } else {
                            // Larger percentage increase / discount
                            val pct = listOf(10, 20, 25, 50)[rng.nextInt(4)]
                            val base = when (pct) {
                                25 -> rng.nextInt(10, 25) * 4
                                20 -> rng.nextInt(10, 25) * 5
                                10 -> rng.nextInt(8, 22) * 10
                                else -> rng.nextInt(15, 41) * 2
                            }
                            val delta = (base * pct) / 100
                            val isDiscount = rng.nextBoolean()
                            val ans = if (isDiscount) base - delta else base + delta
                            val items = listOf("coat", "scooter", "bike helmet", "backpack", "trainers", "jacket")
                            val item = items[rng.nextInt(items.size)]
                            MathQuestion(
                                id = id,
                                categoryId = "decimals_percent",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                prompt = "Work out the percentage change",
                                focusText = if (isDiscount) {
                                    "A $item costs £$base and has $pct% off in a sale. What is the new price in pounds?"
                                } else {
                                    "Increase $base by $pct%."
                                },
                                expression = if (isDiscount) "£$base − $pct% = ?" else "$base + $pct% = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                unitPrefix = if (isDiscount) "£" else null,
                                explanation = "$pct% of $base = $delta. ${if (isDiscount) "$base − $delta" else "$base + $delta"} = $ans."
                            )
                        }
                    }
                }
            }
        }
    }

    fun generateAlgebraRatio(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val letters = listOf("n", "x", "a", "y")
        return when (level) {
            1 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val missing = rng.nextInt(2, 12)
                        val add = rng.nextInt(2, 11)
                        val total = missing + add
                        val leftBox = rng.nextBoolean()
                        MathQuestion(
                            id = id,
                            categoryId = "algebra_ratio",
                            level = 1,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "What number belongs in the box?",
                            expression = if (leftBox) "□ + $add = $total" else "$add + □ = $total",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = missing.toString(),
                            explanation = "$total − $add = $missing, so □ = $missing."
                        )
                    }
                    1 -> {
                        when (rng.nextInt(3)) {
                            0 -> {
                                // Forward function machine
                                val input = rng.nextInt(2, 13)
                                val mult = rng.nextInt(2, 6)
                                val add = rng.nextInt(2, 12)
                                val output = input * mult + add
                                MathQuestion(
                                    id = id,
                                    categoryId = "algebra_ratio",
                                    level = 1,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                    prompt = "Follow the function machine! What is the output?",
                                    visual = QuestionVisual.FunctionMachineDiagram(
                                        inputText = input.toString(),
                                        steps = listOf("× $mult", "+ $add"),
                                        outputText = "?"
                                    ),
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = output.toString(),
                                    explanation = "$input × $mult = ${input * mult}, then + $add = $output."
                                )
                            }
                            1 -> {
                                val sub = rng.nextInt(3, 15)
                                val res = rng.nextInt(4, 18)
                                val missing = sub + res
                                MathQuestion(
                                    id = id,
                                    categoryId = "algebra_ratio",
                                    level = 1,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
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
                                    relativeScale = DifficultyPhasing.calibratedScale(0.60, targetScale),
                                    prompt = "What number belongs in the box?",
                                    expression = "$total − □ = $res",
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = missing.toString(),
                                    explanation = "$total − $res = $missing, so □ = $missing."
                                )
                            }
                        }
                    }
                    else -> {
                        if (rng.nextFloat() < 0.65f) {
                            // Reverse function machine
                            val input = rng.nextInt(2, 12)
                            val mult = rng.nextInt(2, 6)
                            val add = rng.nextInt(2, 10)
                            val output = input * mult + add
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Work backwards through the function machine! What was the input?",
                                expression = "? → × $mult → + $add → $output",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = input.toString(),
                                explanation = "Undo + $add (${output - add}), then undo × $mult: ${output - add} ÷ $mult = $input."
                            )
                        } else {
                            val missing = rng.nextInt(8, 22)
                            val res = rng.nextInt(8, 22)
                            val total = missing + res
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.82, targetScale),
                                prompt = "What number belongs in the box?",
                                expression = "$total − □ = $res",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = missing.toString(),
                                explanation = "$total − $res = $missing, so □ = $missing."
                            )
                        }
                    }
                }
            }
            2 -> {
                val v = letters[rng.nextInt(letters.size)]
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        if (rng.nextBoolean()) {
                            val c = rng.nextInt(3, 16)
                            val n = rng.nextInt(3, 18)
                            val rhs = n + c
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                                prompt = "Solve the one-step equation",
                                expression = "$v + $c = $rhs",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = n.toString(),
                                explanation = "Subtract $c from both sides: $v = $rhs − $c = $n."
                            )
                        } else {
                            val k = listOf(2, 3, 4, 5, 10)[rng.nextInt(5)]
                            val n = rng.nextInt(2, 10)
                            val rhs = k * n
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.28, targetScale),
                                prompt = "Solve the one-step equation",
                                expression = "${k}$v = $rhs",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = n.toString(),
                                explanation = "Divide both sides by $k: $v = $rhs ÷ $k = $n."
                            )
                        }
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val c = rng.nextInt(5, 22)
                            val rhs = rng.nextInt(5, 28)
                            val n = rhs + c
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Solve the one-step equation",
                                expression = "$v − $c = $rhs",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = n.toString(),
                                explanation = "Add $c to both sides: $v = $rhs + $c = $n."
                            )
                        } else {
                            val k = listOf(6, 7, 8, 9)[rng.nextInt(4)]
                            val n = rng.nextInt(3, 13)
                            val rhs = k * n
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Solve the one-step equation",
                                expression = "${k}$v = $rhs",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = n.toString(),
                                explanation = "Divide both sides by $k: $v = $rhs ÷ $k = $n."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val k = rng.nextInt(3, 10)
                            val res = rng.nextInt(3, 12)
                            val n = k * res
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                prompt = "Solve the one-step equation",
                                expression = "$v ÷ $k = $res",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = n.toString(),
                                explanation = "Multiply both sides by $k: $v = $res × $k = $n."
                            )
                        } else {
                            // UK Y6 writing algebraic expressions from words
                            val k = rng.nextInt(2, 7)
                            var c = rng.nextInt(2, 12)
                            if (c == k) c = if (k < 11) k + 1 else k - 1
                            val plus = rng.nextBoolean()
                            val phrase = if (plus) {
                                "$c more than $k times $v"
                            } else {
                                "$c less than $k times $v"
                            }
                            val correct = if (plus) "${k}$v + $c" else "${k}$v − $c"
                            val distractors = linkedSetOf(
                                if (plus) "${k}$v − $c" else "${k}$v + $c",
                                if (plus) "${c}$v + $k" else "$c − ${k}$v",
                                "${k}($v + $c)",
                                "$v + ${k + c}",
                                if (plus) "$c − ${k}$v" else "${c}$v − $k"
                            ).filter { it != correct }.take(3)
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Write the matching algebraic expression",
                                focusText = "\"$phrase\"",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = (distractors + correct).shuffled(rng),
                                explanation = "\"$k times $v\" is ${k}$v, and ${if (plus) "adding" else "subtracting"} $c gives $correct."
                            )
                        }
                    }
                }
            }
            3 -> {
                val v = letters[rng.nextInt(letters.size)]
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val useMinus = when (tier) {
                    0 -> false
                    1 -> rng.nextBoolean()
                    else -> true
                }
                val k = when (tier) {
                    0 -> rng.nextInt(2, 5)
                    1 -> rng.nextInt(3, 7)
                    else -> rng.nextInt(4, 9)
                }
                val n = when (tier) {
                    0 -> rng.nextInt(2, 7)
                    1 -> rng.nextInt(3, 10)
                    else -> rng.nextInt(4, 12)
                }
                if (!useMinus) {
                    val c = DifficultyPhasing.phasedInt(2, 16, targetScale, rng)
                    val rhs = k * n + c
                    val frac = if (tier == 0) 0.24 else 0.54
                    MathQuestion(
                        id = id,
                        categoryId = "algebra_ratio",
                        level = 3,
                        relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                        prompt = "Solve the two-step equation",
                        expression = "${k}$v + $c = $rhs",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = n.toString(),
                        explanation = "First subtract $c (${rhs - c}), then divide by $k to get $v = $n."
                    )
                } else {
                    val maxC = (k * n - 1).coerceAtMost(15)
                    val c = rng.nextInt(1, maxC + 1)
                    val rhs = k * n - c
                    val frac = if (tier == 1) 0.62 else 0.88
                    MathQuestion(
                        id = id,
                        categoryId = "algebra_ratio",
                        level = 3,
                        relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                        prompt = "Solve the two-step equation",
                        expression = "${k}$v − $c = $rhs",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = n.toString(),
                        explanation = "First add $c (${rhs + c}), then divide by $k to get $v = $n."
                    )
                }
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        if (rng.nextBoolean()) {
                            // Simple single-variable addition substitution
                            val v = letters[rng.nextInt(letters.size)]
                            val valN = rng.nextInt(2, 8)
                            val k = rng.nextInt(2, 6)
                            val c = rng.nextInt(2, 10)
                            val ans = k * valN + c
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                                prompt = "Substitute into the expression",
                                expression = "If $v = $valN,  ${k}$v + $c = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "$k × $valN = ${k * valN}, then ${k * valN} + $c = $ans."
                            )
                        } else {
                            // Perimeter formula P = 2l + 2w with small numbers
                            val l = rng.nextInt(4, 11)
                            val w = rng.nextInt(2, l)
                            val p = 2 * l + 2 * w
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.28, targetScale),
                                prompt = "Use the formula to find the answer",
                                focusText = "Rectangle perimeter: find P when l = $l and w = $w.",
                                expression = "P = 2l + 2w  (l = $l, w = $w)",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = p.toString(),
                                explanation = "P = (2 × $l) + (2 × $w) = ${2 * l} + ${2 * w} = $p."
                            )
                        }
                    }
                    1 -> {
                        if (rng.nextFloat() < 0.60f) {
                            // Taxi / hiring cost formula C = k*m + b
                            val rate = rng.nextInt(2, 6)
                            val fixed = rng.nextInt(3, 12)
                            val units = rng.nextInt(3, 10)
                            val cost = rate * units + fixed
                            val contexts = listOf(
                                Triple("A taxi charges C = ${rate}m + $fixed pounds for m miles.", "m", "pounds"),
                                Triple("Bike hire costs C = ${rate}h + $fixed pounds for h hours.", "h", "pounds"),
                                Triple("Printing costs C = ${rate}n + $fixed pence for n pages.", "n", "p")
                            )
                            val (story, vName, unit) = contexts[rng.nextInt(contexts.size)]
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Use the formula to find the answer",
                                focusText = "$story Find C when $vName = $units.",
                                expression = "C = ${rate}$vName + $fixed  ($vName = $units)",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = cost.toString(),
                                unitSuffix = unit,
                                explanation = "C = $rate × $units + $fixed = ${rate * units} + $fixed = $cost $unit."
                            )
                        } else {
                            // Single-variable subtraction substitution
                            val v = letters[rng.nextInt(letters.size)]
                            val valN = rng.nextInt(3, 12)
                            val k = rng.nextInt(3, 8)
                            val c = rng.nextInt(2, (k * valN - 1).coerceAtMost(18).coerceAtLeast(3))
                            val ans = k * valN - c
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Substitute into the expression",
                                expression = "If $v = $valN,  ${k}$v − $c = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "$k × $valN = ${k * valN}, then ${k * valN} − $c = $ans."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextFloat() < 0.60f) {
                            // Cooking / roast time formula T = 40w + 20 (classic UK SATs formula!)
                            val minsPerKg = listOf(20, 30, 40, 45)[rng.nextInt(4)]
                            val extra = listOf(15, 20, 25, 30)[rng.nextInt(4)]
                            val w = rng.nextInt(2, 8)
                            val total = minsPerKg * w + extra
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                                prompt = "Use the formula to find the answer",
                                focusText = "Cooking time in minutes is T = ${minsPerKg}w + $extra for weight w kg. Find T when w = $w.",
                                expression = "T = ${minsPerKg}w + $extra  (w = $w)",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = total.toString(),
                                unitSuffix = "mins",
                                explanation = "T = $minsPerKg × $w + $extra = ${minsPerKg * w} + $extra = $total mins."
                            )
                        } else {
                            val rate = rng.nextInt(4, 9)
                            val fixed = rng.nextInt(8, 20)
                            val units = rng.nextInt(6, 14)
                            val cost = rate * units + fixed
                            val contexts = listOf(
                                Triple("A taxi charges C = ${rate}m + $fixed pounds for m miles.", "m", "pounds"),
                                Triple("Bike hire costs C = ${rate}h + $fixed pounds for h hours.", "h", "pounds"),
                                Triple("Printing costs C = ${rate}n + $fixed pence for n pages.", "n", "p")
                            )
                            val (story, vName, unit) = contexts[rng.nextInt(contexts.size)]
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                prompt = "Use the formula to find the answer",
                                focusText = "$story Find C when $vName = $units.",
                                expression = "C = ${rate}$vName + $fixed  ($vName = $units)",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = cost.toString(),
                                unitSuffix = unit,
                                explanation = "C = $rate × $units + $fixed = ${rate * units} + $fixed = $cost $unit."
                            )
                        }
                    }
                }
            }
            else -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        // Two-variable substitution: ka + mb with small values
                        val a = rng.nextInt(2, 8)
                        val b = rng.nextInt(2, 8)
                        val k = rng.nextInt(2, 5)
                        val m = rng.nextInt(2, 5)
                        val ans = k * a + m * b
                        MathQuestion(
                            id = id,
                            categoryId = "algebra_ratio",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "Substitute both values into the expression",
                            focusText = "a = $a and b = $b",
                            expression = "${k}a + ${m}b = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${k}a = ${k * a} and ${m}b = ${m * b}. ${k * a} + ${m * b} = $ans."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            // Bracket equation k(v + c) = rhs
                            val v = letters[rng.nextInt(letters.size)]
                            val k = rng.nextInt(2, 6)
                            val c = rng.nextInt(2, 8)
                            val n = rng.nextInt(2, 10)
                            val rhs = k * (n + c)
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Solve the bracket equation",
                                expression = "$k($v + $c) = $rhs",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = n.toString(),
                                explanation = "Divide by $k: $v + $c = ${n + c}, then subtract $c to get $v = $n."
                            )
                        } else {
                            // 2a + b = rhs1 and a + b = rhs2 -> find a
                            val aVal = rng.nextInt(3, 11)
                            val bVal = rng.nextInt(2, 10)
                            val rhs1 = 2 * aVal + bVal
                            val rhs2 = aVal + bVal
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.60, targetScale),
                                prompt = "Solve the pair of equations",
                                focusText = "Find the value of a",
                                expression = "2a + b = $rhs1,  a + b = $rhs2",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = aVal.toString(),
                                explanation = "The difference between 2a + b and a + b is just a: $rhs1 − $rhs2 = $aVal."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextFloat() < 0.60f) {
                            // Two-unknown equations (a + b = sum, a − b = diff)
                            val bVal = rng.nextInt(2, 12)
                            val diff = rng.nextInt(2, 10)
                            val aVal = bVal + diff
                            val sum = aVal + bVal
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.90, targetScale),
                                prompt = "Solve the pair of equations",
                                focusText = "Find the value of a",
                                expression = "a + b = $sum,  a − b = $diff",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = aVal.toString(),
                                explanation = "Add the two clues: 2a = ${sum + diff}, so a = $aVal (and b = $bVal)."
                            )
                        } else {
                            // Subtraction bracket equation k(v − c) = rhs
                            val v = letters[rng.nextInt(letters.size)]
                            val k = rng.nextInt(3, 8)
                            val c = rng.nextInt(2, 9)
                            val n = c + rng.nextInt(2, 10)
                            val rhs = k * (n - c)
                            MathQuestion(
                                id = id,
                                categoryId = "algebra_ratio",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                                prompt = "Solve the bracket equation",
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
