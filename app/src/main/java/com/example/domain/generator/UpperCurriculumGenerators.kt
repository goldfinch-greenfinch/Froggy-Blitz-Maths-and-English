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
                val den = listOf(2, 3, 4)[rng.nextInt(3)]
                val correct = "1/$den"
                val choices = listOf("1/2", "1/3", "1/4", "2/3").let { base ->
                    if (correct in base) base else (base.take(3) + correct)
                }.shuffled(rng)
                MathQuestion(
                    id = id,
                    categoryId = "fractions",
                    level = 1,
                    relativeScale = if (den == 2) 0.25 else if (den == 4) 0.45 else 0.62,
                    prompt = "What fraction of the shape is shaded?",
                    visual = QuestionVisual.FractionDiagram(1, den, style),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = choices,
                    explanation = "1 out of $den equal parts is shaded, which is $correct."
                )
            }
            2 -> {
                val den = listOf(4, 5, 6, 8)[rng.nextInt(4)]
                val num = rng.nextInt(2, den)
                val correct = "$num/$den"
                val distractors = linkedSetOf(
                    "${den - num}/$den",
                    "$num/${den + 1}",
                    "${(num - 1).coerceAtLeast(1)}/$den",
                    "1/$den",
                    "${(num + 1).coerceAtMost(den)}/$den",
                    "$num/${(den - 1).coerceAtLeast(2)}"
                ).filter { it != correct }.take(3)
                MathQuestion(
                    id = id,
                    categoryId = "fractions",
                    level = 2,
                    relativeScale = (0.40 + den * 0.06).coerceAtMost(0.90),
                    prompt = "Which fraction matches the shaded part?",
                    visual = QuestionVisual.FractionDiagram(num, den, style),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (distractors + correct).shuffled(rng),
                    explanation = "$num out of $den equal parts are shaded ($correct)."
                )
            }
            3 -> {
                val den = listOf(2, 3, 4, 5, 6)[rng.nextInt(5)]
                val num = if (targetScale < 0.5) 1 else rng.nextInt(1, den)
                val factor = rng.nextInt(2, 9)
                val total = den * factor
                val ans = num * factor
                MathQuestion(
                    id = id,
                    categoryId = "fractions",
                    level = 3,
                    relativeScale = if (num == 1) 0.48 else 0.80,
                    prompt = "Find the fraction of the amount",
                    expression = "$num/$den of $total = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$total ÷ $den = $factor, then $factor × $num = $ans."
                )
            }
            4 -> {
                val pairs = listOf(
                    Triple(1, 2, rng.nextInt(2, 7)),
                    Triple(1, 3, rng.nextInt(2, 6)),
                    Triple(2, 3, rng.nextInt(2, 6)),
                    Triple(3, 4, rng.nextInt(2, 5)),
                    Triple(2, 5, rng.nextInt(2, 5))
                )
                val (n, d, mult) = pairs[rng.nextInt(pairs.size)]
                val targetDen = d * mult
                val ans = n * mult
                MathQuestion(
                    id = id,
                    categoryId = "fractions",
                    level = 4,
                    relativeScale = if (n == 1) 0.55 else 0.82,
                    prompt = "Find the missing numerator for the equivalent fraction",
                    expression = "$n/$d = ?/$targetDen",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "Multiply top and bottom by $mult: $n/$d = $ans/$targetDen."
                )
            }
            else -> {
                val den = listOf(5, 6, 8, 10, 12)[rng.nextInt(5)]
                val a = rng.nextInt(1, den - 2)
                val b = rng.nextInt(1, den - a)
                val sum = a + b
                val correct = "$sum/$den"
                val distractors = linkedSetOf(
                    "$sum/${den * 2}",
                    "${(sum - 1).coerceAtLeast(1)}/$den",
                    "${(sum + 1).coerceAtMost(den)}/$den",
                    "$a/$den",
                    "$b/$den",
                    "$sum/${den + 1}"
                ).filter { it != correct }.take(3)
                MathQuestion(
                    id = id,
                    categoryId = "fractions",
                    level = 5,
                    relativeScale = 0.78,
                    prompt = "Add the fractions",
                    expression = "$a/$den + $b/$den = ?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (distractors + correct).shuffled(rng),
                    explanation = "Keep the same denominator ($den) and add the tops: $a + $b = $sum → $correct."
                )
            }
        }
    }

    fun generateDataCharts(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val sets = listOf(
            "Favourite Pets" to listOf("Dogs", "Cats", "Fish", "Birds"),
            "Fruit Basket" to listOf("Apples", "Pears", "Plums", "Berries"),
            "Books Read" to listOf("Sam", "Mia", "Leo", "Zoe")
        )
        val (title, labels) = sets[rng.nextInt(sets.size)]

        return when (level) {
            1 -> {
                val vals = List(4) { rng.nextInt(1, 9) }
                val idx = rng.nextInt(4)
                MathQuestion(
                    id = id,
                    categoryId = "data_charts",
                    level = 1,
                    relativeScale = 0.35,
                    prompt = "How many for ${labels[idx]}?",
                    visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = 10, stepScale = 2),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vals[idx].toString(),
                    explanation = "The bar for ${labels[idx]} goes up to ${vals[idx]}."
                )
            }
            2 -> {
                val distinctVals = (2..10).shuffled(rng).take(4)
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
                    relativeScale = 0.45,
                    prompt = if (askMost) "Which has the MOST?" else "Which has the FEWEST?",
                    visual = QuestionVisual.BarChartDiagram(title, labels, distinctVals, maxScale = 10, stepScale = 2),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = labels[targetIdx],
                    choices = labels,
                    explanation = "${labels[targetIdx]} has ${distinctVals[targetIdx]}, which is the ${if (askMost) "highest" else "lowest"}."
                )
            }
            3 -> {
                val step = if (targetScale < 0.5) 2 else 5
                val vals = List(4) { rng.nextInt(1, 6) * step }
                val idx = rng.nextInt(4)
                MathQuestion(
                    id = id,
                    categoryId = "data_charts",
                    level = 3,
                    relativeScale = if (step == 5) 0.72 else 0.52,
                    prompt = "Check the scale! What is the value for ${labels[idx]}?",
                    visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = step * 6, stepScale = step),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vals[idx].toString(),
                    explanation = "Reading across to the scale gives ${vals[idx]}."
                )
            }
            4 -> {
                val vals = (3..12).shuffled(rng).take(4)
                val hiIdx = vals.indices.maxBy { vals[it] }
                val loIdx = vals.indices.minBy { vals[it] }
                val diff = vals[hiIdx] - vals[loIdx]
                MathQuestion(
                    id = id,
                    categoryId = "data_charts",
                    level = 4,
                    relativeScale = 0.78,
                    prompt = "How many MORE for ${labels[hiIdx]} than ${labels[loIdx]}?",
                    visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = 12, stepScale = 2),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = diff.toString(),
                    explanation = "${vals[hiIdx]} − ${vals[loIdx]} = $diff more."
                )
            }
            else -> {
                // Guarantee clean integer mean
                val mean = rng.nextInt(4, 10)
                val v1 = (mean - 2).coerceAtLeast(1)
                val v2 = mean + 2
                val v3 = (mean - 1).coerceAtLeast(1)
                val v4 = mean + 1
                val vals = listOf(v1, v2, v3, v4).shuffled(rng)
                MathQuestion(
                    id = id,
                    categoryId = "data_charts",
                    level = 5,
                    relativeScale = 0.88,
                    prompt = "What is the mean (average) of all 4 bars?",
                    visual = QuestionVisual.BarChartDiagram(title, labels, vals, maxScale = 12, stepScale = 2),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = mean.toString(),
                    explanation = "Total is ${vals.sum()}, and ${vals.sum()} ÷ 4 = $mean."
                )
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
                    rng.nextInt(12, 95)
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
                val aTenths = rng.nextInt(11, 48)
                val bTenths = rng.nextInt(11, 42)
                val sumTenths = aTenths + bTenths
                val aStr = formatTenths(aTenths)
                val bStr = formatTenths(bTenths)
                val ansStr = formatTenths(sumTenths)
                val bridges = (aTenths % 10) + (bTenths % 10) >= 10
                MathQuestion(
                    id = id,
                    categoryId = "decimals_percent",
                    level = 2,
                    relativeScale = if (bridges) 0.82 else 0.48,
                    prompt = "Add the decimals",
                    expression = "$aStr + $bStr = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ansStr,
                    allowDecimal = true,
                    explanation = "$aStr + $bStr = $ansStr."
                )
            }
            3 -> {
                val pct = listOf(10, 25, 50)[rng.nextInt(3)]
                val base = when (pct) {
                    50 -> rng.nextInt(2, 16) * 2
                    25 -> rng.nextInt(2, 12) * 4
                    else -> rng.nextInt(2, 15) * 10
                }
                val ans = (base * pct) / 100
                MathQuestion(
                    id = id,
                    categoryId = "decimals_percent",
                    level = 3,
                    relativeScale = when (pct) { 50 -> 0.40; 10 -> 0.55; else -> 0.72 },
                    prompt = "Find the percentage",
                    expression = "$pct% of $base = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$pct% of $base is $ans."
                )
            }
            4 -> {
                val triples = listOf(
                    Triple("1/2", "50%", "0.5"),
                    Triple("1/4", "25%", "0.25"),
                    Triple("3/4", "75%", "0.75"),
                    Triple("1/5", "20%", "0.2"),
                    Triple("1/10", "10%", "0.1"),
                    Triple("2/5", "40%", "0.4")
                )
                val pick = triples[rng.nextInt(triples.size)]
                val distractors = triples.filter { it != pick }.shuffled(rng).take(3).map { it.second }
                MathQuestion(
                    id = id,
                    categoryId = "decimals_percent",
                    level = 4,
                    relativeScale = if (pick.first == "1/2" || pick.first == "1/4") 0.45 else 0.78,
                    prompt = "Which percentage equals ${pick.first}?",
                    expression = "${pick.first} = ?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = pick.second,
                    choices = (distractors + pick.second).shuffled(rng),
                    explanation = "${pick.first} = ${pick.third} = ${pick.second}."
                )
            }
            else -> {
                val pct = listOf(15, 20, 30, 75)[rng.nextInt(4)]
                val base = if (pct == 75) rng.nextInt(2, 11) * 4 else rng.nextInt(2, 10) * 20
                val ans = (base * pct) / 100
                MathQuestion(
                    id = id,
                    categoryId = "decimals_percent",
                    level = 5,
                    relativeScale = if (pct == 15) 0.92 else 0.78,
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
        return when (level) {
            1 -> {
                val missing = rng.nextInt(3, 15)
                val add = rng.nextInt(4, 15)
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
            2 -> {
                val k = rng.nextInt(3, 10)
                val n = rng.nextInt(2, 12)
                val rhs = k * n
                MathQuestion(
                    id = id,
                    categoryId = "algebra_ratio",
                    level = 2,
                    relativeScale = ArithmeticGenerators.computeMultiplicationScale(k, n),
                    prompt = "Solve for n",
                    expression = "${k}n = $rhs",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = n.toString(),
                    explanation = "Divide both sides by $k: n = $rhs ÷ $k = $n."
                )
            }
            3 -> {
                val k = rng.nextInt(2, 7)
                val n = rng.nextInt(2, 10)
                val c = rng.nextInt(3, 14)
                val rhs = k * n + c
                MathQuestion(
                    id = id,
                    categoryId = "algebra_ratio",
                    level = 3,
                    relativeScale = (0.62 + k * 0.04).coerceAtMost(0.92),
                    prompt = "Solve the two-step equation for n",
                    expression = "${k}n + $c = $rhs",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = n.toString(),
                    explanation = "First subtract $c (${rhs - c}), then divide by $k to get n = $n."
                )
            }
            4 -> {
                val r1 = rng.nextInt(2, 5)
                val r2 = rng.nextInt(2, 6).let { if (it == r1) it + 1 else it }
                val scaleMult = rng.nextInt(2, 7)
                val given = r1 * scaleMult
                val ans = r2 * scaleMult
                MathQuestion(
                    id = id,
                    categoryId = "algebra_ratio",
                    level = 4,
                    relativeScale = (0.55 + scaleMult * 0.05).coerceAtMost(0.90),
                    prompt = "Blue to yellow beads are in the ratio $r1 : $r2. If there are $given blue, how many yellow?",
                    expression = "$r1 : $r2  =  $given : ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$given is $r1 × $scaleMult, so multiply $r2 × $scaleMult = $ans."
                )
            }
            else -> {
                val a = rng.nextInt(2, 10)
                val b = rng.nextInt(2, 8)
                val c = rng.nextInt(2, 7)
                val ans = a + b * c
                MathQuestion(
                    id = id,
                    categoryId = "algebra_ratio",
                    level = 5,
                    relativeScale = 0.88,
                    prompt = "Remember order of operations (multiply first)!",
                    expression = "$a + $b × $c = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "Multiply first: $b × $c = ${b * c}, then $a + ${b * c} = $ans."
                )
            }
        }
    }

    private fun formatTenths(tenths: Int): String {
        val whole = tenths / 10
        val frac = tenths % 10
        return if (frac == 0) "$whole" else "$whole.$frac"
    }
}
