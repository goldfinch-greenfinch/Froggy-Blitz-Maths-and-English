package com.example.domain.generator

import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import com.example.domain.model.QuestionVisual
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * Deterministic cognitive relative-scale calculators and generators for core
 * arithmetic & number strands: Counting, Number Bonds, Addition, Subtraction,
 * Multiplication, and Division.
 */
object ArithmeticGenerators {

    /**
     * Clever deterministic cognitive difficulty for addition `a + b` in [0.05, 1.0].
     * Explicitly accounts for cognitive shortcuts:
     * - Adding 0 or 1 is very easy.
     * - Round tens (e.g. 10 + 10, 20 + 30) are much easier than non-round sums like 9 + 9.
     * - Doubles (6 + 6) and bonds to 10 (7 + 3) are easier than bridging-10 non-doubles (9 + 8).
     * - Carrying across place-value columns raises cognitive load sharply.
     */
    fun computeAdditionScale(a: Int, b: Int): Double {
        val lo = min(a, b)
        val hi = max(a, b)
        if (lo == 0) return 0.06
        if (lo == 1) return 0.14
        if (a % 10 == 0 && b % 10 == 0) {
            val base = if (a == b) 0.16 else 0.24
            return (base + if (a + b > 100) 0.10 else 0.0).coerceIn(0.05, 1.0)
        }
        if (a % 10 == 0 || b % 10 == 0) {
            return if (lo <= 10) 0.26 else 0.36
        }

        val onesA = a % 10
        val onesB = b % 10
        val onesSum = onesA + onesB
        val bridgesTen = onesSum > 10
        val exactTen = onesSum == 10
        val isDouble = a == b

        var scale = 0.25
        // Digit awkwardness (6, 7, 8, 9 are harder mental facts than 2, 3, 4)
        val awkwardness = ((onesA.coerceAtLeast(1) + onesB.coerceAtLeast(1)) / 18.0) * 0.30
        scale += awkwardness

        if (bridgesTen) scale += 0.28
        if (exactTen) scale -= 0.12
        if (isDouble) scale -= 0.10

        // Multi-digit carrying
        if (a >= 10 && b >= 10) {
            val tensCarry = ((a / 10) % 10) + ((b / 10) % 10) + (if (bridgesTen) 1 else 0)
            scale += if (tensCarry >= 10) 0.22 else 0.10
        }
        if (a >= 100 || b >= 100) {
            scale += 0.12
        }

        return scale.coerceIn(0.05, 1.0)
    }

    /**
     * Clever deterministic cognitive difficulty for subtraction `a - b` in [0.05, 1.0].
     */
    fun computeSubtractionScale(a: Int, b: Int): Double {
        if (b == 0 || a == b) return 0.08
        if (b == 1 || a - b == 1) return 0.16
        if (a % 10 == 0 && b % 10 == 0) return if (a <= 100) 0.22 else 0.34
        if (b % 10 == 0) return 0.28
        if (a == b * 2) return 0.30 // exact halving

        val onesA = a % 10
        val onesB = b % 10
        val borrows = onesA < onesB

        var scale = 0.28
        scale += ((onesB.coerceAtLeast(1) + (10 - onesA).coerceAtMost(9)) / 18.0) * 0.24
        if (borrows) scale += 0.30
        if (a >= 20 && b >= 10) scale += 0.12
        if (a >= 100) scale += 0.12
        return scale.coerceIn(0.05, 1.0)
    }

    /**
     * Clever deterministic cognitive difficulty for multiplication `a × b` in [0.05, 1.0].
     * 1x, 2x, 5x, 10x, 11x(<=9) are significantly easier than 6×7, 7×8, 8×9, 12×8.
     */
    fun computeMultiplicationScale(a: Int, b: Int): Double {
        val lo = min(a, b)
        val hi = max(a, b)
        if (lo <= 1) return (0.06 + hi * 0.012).coerceAtMost(0.18)
        if (lo == 2) return (0.14 + hi * 0.025).coerceAtMost(0.42)
        if (lo == 10 || hi == 10) {
            val other = if (lo == 10) hi else lo
            return (0.16 + other * 0.022).coerceAtMost(0.40)
        }
        if (lo == 5 || hi == 5) {
            val other = if (lo == 5) hi else lo
            return (0.20 + other * 0.035).coerceAtMost(0.56)
        }
        if (hi == 11 && lo <= 9) return (0.34 + lo * 0.02).coerceAtMost(0.55)
        if (a % 10 == 0 || b % 10 == 0) {
            return (0.35 + computeMultiplicationScale(
                if (a % 10 == 0) a / 10 else a,
                if (b % 10 == 0) b / 10 else b
            ) * 0.45).coerceIn(0.20, 0.92)
        }

        val hardFacts = setOf(
            6 to 7, 6 to 8, 6 to 9, 7 to 8, 7 to 9, 8 to 9,
            7 to 12, 8 to 12, 9 to 12, 11 to 12, 12 to 12
        )
        var scale = when {
            (lo to hi) in hardFacts -> 0.88
            lo == hi -> 0.48 + (lo / 12.0) * 0.22 // squares are slightly easier to recall
            lo in 3..4 -> 0.38 + (hi / 12.0) * 0.25
            lo in 6..9 -> 0.65 + (hi / 12.0) * 0.25
            else -> 0.72
        }
        if (hi > 12) scale = (scale + 0.16).coerceAtMost(1.0)
        return scale.coerceIn(0.05, 1.0)
    }

    fun generateCounting(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val count = pickTargeted(1..5, targetScale, rng) { (it - 1) / 4.0 }
                val styleIdx = rng.nextInt(4)
                val isFrogspawn = styleIdx % 2 == 0
                val noun = if (isFrogspawn) "frogspawn" else "lily pads"
                MathQuestion(
                    id = id,
                    categoryId = "counting",
                    level = 1,
                    relativeScale = ((count - 1) / 4.0).coerceIn(0.1, 0.9),
                    prompt = "How many $noun can you see?",
                    visual = QuestionVisual.DotCluster(listOf(count), styleIdx),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = count.toString(),
                    explanation = "There are $count $noun."
                )
            }
            2 -> {
                val count = pickTargeted(6..12, targetScale, rng) { (it - 6) / 6.0 }
                val g1 = min(5, count)
                val g2 = count - g1
                val styleIdx = rng.nextInt(4)
                val isFrogspawn = styleIdx % 2 == 0
                val noun = if (isFrogspawn) "frogspawn" else "lily pads"
                MathQuestion(
                    id = id,
                    categoryId = "counting",
                    level = 2,
                    relativeScale = (0.25 + (count - 6) / 8.0).coerceIn(0.2, 0.95),
                    prompt = "Count all the $noun!",
                    visual = QuestionVisual.DotCluster(listOf(g1, g2).filter { it > 0 }, styleIdx),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = count.toString(),
                    explanation = "$g1 and $g2 makes $count $noun altogether."
                )
            }
            3 -> {
                val start = rng.nextInt(1, 25)
                val highlightIdx = rng.nextInt(1, 5)
                val answer = start + highlightIdx
                MathQuestion(
                    id = id,
                    categoryId = "counting",
                    level = 3,
                    relativeScale = (0.25 + (start / 35.0) * 0.55).coerceIn(0.2, 0.9),
                    prompt = "Which number goes in the mystery spot?",
                    visual = QuestionVisual.NumberLine(start = start, step = 1, count = 6, highlightIndex = highlightIdx),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = answer.toString(),
                    explanation = "Counting on by 1s from $start lands on $answer."
                )
            }
            4 -> {
                val steps = listOf(2, 5, 10)
                val step = steps[if (targetScale < 0.35) 2 else if (targetScale < 0.7) 1 else 0]
                val multStart = rng.nextInt(1, 6)
                val start = multStart * step
                val highlightIdx = rng.nextInt(2, 5)
                val answer = start + highlightIdx * step
                val scale = when (step) { 10 -> 0.30; 5 -> 0.52; else -> 0.68 }
                MathQuestion(
                    id = id,
                    categoryId = "counting",
                    level = 4,
                    relativeScale = scale,
                    prompt = "Count in ${step}s! What is the missing number?",
                    visual = QuestionVisual.NumberLine(start = start, step = step, count = 6, highlightIndex = highlightIdx),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = answer.toString(),
                    explanation = "Each jump adds $step, so the missing number is $answer."
                )
            }
            else -> {
                val useAwkwardGap = targetScale >= 0.65
                val (step, start, scale) = if (useAwkwardGap) {
                    val awkwardSteps = listOf(7, 8, 9, 15, 25)
                    val s = awkwardSteps[rng.nextInt(awkwardSteps.size)]
                    // Off-multiple start (e.g., 3, 28, 53, ?, 103) — genuinely harder stretch mental gap!
                    val offset = rng.nextInt(1, s.coerceAtMost(19))
                    val st = offset + if (s == 25) 0 else rng.nextInt(1, 3) * s
                    Triple(s, st, if (s == 25) 0.94 else 0.88)
                } else {
                    val cleanSteps = listOf(3, 4, 6, 8, 25)
                    val s = cleanSteps[rng.nextInt(cleanSteps.size)]
                    val st = if (s == 25) rng.nextInt(0, 5) * 25 else rng.nextInt(1, 5) * s
                    Triple(s, st, if (s == 25) 0.50 else (0.48 + s / 20.0).coerceAtMost(0.68))
                }
                val highlightIdx = rng.nextInt(2, 5)
                val answer = start + highlightIdx * step
                MathQuestion(
                    id = id,
                    categoryId = "counting",
                    level = 5,
                    relativeScale = scale,
                    prompt = "Spot the pattern! What goes in the mystery spot?",
                    visual = QuestionVisual.NumberLine(start = start, step = step, count = 6, highlightIndex = highlightIdx),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = answer.toString(),
                    explanation = "The sequence goes up by $step each time, giving $answer."
                )
            }
        }
    }

    fun generateNumberBonds(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val a = rng.nextInt(1, 5)
                val missing = 5 - a
                MathQuestion(
                    id = id,
                    categoryId = "number_bonds",
                    level = 1,
                    relativeScale = if (a == 4 || a == 1) 0.25 else 0.55,
                    prompt = "How many more frogspawn to make 5?",
                    visual = QuestionVisual.TenFrame(filledCount = a, totalSlots = 5),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    explanation = "$a + $missing = 5."
                )
            }
            2 -> {
                val a = rng.nextInt(1, 10)
                val missing = 10 - a
                val scale = if (a == 5 || a == 9 || a == 1) 0.28 else 0.62
                MathQuestion(
                    id = id,
                    categoryId = "number_bonds",
                    level = 2,
                    relativeScale = scale,
                    prompt = "How many more lily pads to make 10?",
                    visual = QuestionVisual.TenFrame(filledCount = a, totalSlots = 10),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    explanation = "$a + $missing = 10."
                )
            }
            3 -> {
                val a = rng.nextInt(1, 10)
                val missing = 10 - a
                val scale = if (a == 5 || a == 9 || a == 1) 0.30 else 0.70
                MathQuestion(
                    id = id,
                    categoryId = "number_bonds",
                    level = 3,
                    relativeScale = scale,
                    prompt = "Complete the bond to 10",
                    expression = "$a + ? = 10",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    explanation = "$a + $missing = 10."
                )
            }
            4 -> {
                val a = rng.nextInt(2, 19)
                val missing = 20 - a
                val scale = when {
                    a == 10 || a == 15 || a == 5 -> 0.30
                    a == 19 || a == 1 -> 0.25
                    else -> 0.72
                }
                MathQuestion(
                    id = id,
                    categoryId = "number_bonds",
                    level = 4,
                    relativeScale = scale,
                    prompt = "Make 20!",
                    expression = "$a + ? = 20",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    explanation = "$a + $missing = 20."
                )
            }
            else -> {
                val useRound = targetScale < 0.45
                val a = if (useRound) rng.nextInt(1, 10) * 10 else rng.nextInt(12, 89)
                val missing = 100 - a
                val scale = when {
                    a % 10 == 0 -> 0.30
                    a % 5 == 0 -> 0.55
                    else -> 0.85
                }
                MathQuestion(
                    id = id,
                    categoryId = "number_bonds",
                    level = 5,
                    relativeScale = scale,
                    prompt = "What pairs with $a to make 100?",
                    expression = "$a + ? = 100",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    explanation = "$a + $missing = 100."
                )
            }
        }
    }

    fun generateAddition(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val candidates = (1..12).map {
            when (level) {
                1 -> {
                    val sum = rng.nextInt(2, 11)
                    val a = rng.nextInt(0, sum + 1)
                    a to (sum - a)
                }
                2 -> {
                    val a = rng.nextInt(2, 10)
                    val b = rng.nextInt(2, 10)
                    a to b
                }
                3 -> {
                    val a = rng.nextInt(11, 89)
                    val b = rng.nextInt(2, 10)
                    a to b
                }
                4 -> {
                    val a = rng.nextInt(12, 79)
                    val b = rng.nextInt(10, 69)
                    a to b
                }
                else -> {
                    val a = rng.nextInt(110, 580)
                    val b = rng.nextInt(25, 390)
                    a to b
                }
            }
        }
        val (a, b) = candidates.minBy { (x, y) -> abs(computeAdditionScale(x, y) - targetScale) }
        val scale = computeAdditionScale(a, b)
        val ans = a + b
        return MathQuestion(
            id = UUID.randomUUID().toString(),
            categoryId = "addition",
            level = level,
            relativeScale = scale,
            prompt = "Add the numbers",
            expression = "$a + $b = ?",
            inputMode = InputMode.NUMBER_PAD,
            correctAnswer = ans.toString(),
            explanation = "$a + $b = $ans."
        )
    }

    fun generateSubtraction(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val candidates = (1..12).map {
            when (level) {
                1 -> {
                    val a = rng.nextInt(2, 11)
                    val b = rng.nextInt(1, a + 1)
                    a to b
                }
                2 -> {
                    val a = rng.nextInt(11, 20)
                    val b = rng.nextInt(2, min(10, a))
                    a to b
                }
                3 -> {
                    val a = rng.nextInt(21, 95)
                    val b = rng.nextInt(2, 10)
                    a to b
                }
                4 -> {
                    val a = rng.nextInt(32, 99)
                    val b = rng.nextInt(11, a - 4)
                    a to b
                }
                else -> {
                    val a = rng.nextInt(150, 790)
                    val b = rng.nextInt(25, a - 25)
                    a to b
                }
            }
        }
        val (a, b) = candidates.minBy { (x, y) -> abs(computeSubtractionScale(x, y) - targetScale) }
        val scale = computeSubtractionScale(a, b)
        val ans = a - b
        return MathQuestion(
            id = UUID.randomUUID().toString(),
            categoryId = "subtraction",
            level = level,
            relativeScale = scale,
            prompt = "Subtract to find the answer",
            expression = "$a − $b = ?",
            inputMode = InputMode.NUMBER_PAD,
            correctAnswer = ans.toString(),
            explanation = "$a − $b = $ans."
        )
    }

    fun generateMultiplication(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val candidates = (1..12).map {
            when (level) {
                1 -> {
                    // Start much lower: tiny 1×, 2×, and small 5× facts first (never 8×5 at Level 1!)
                    when {
                        targetScale < 0.45 -> {
                            val table = listOf(1, 2, 2)[rng.nextInt(3)]
                            val mult = rng.nextInt(1, 6)
                            mult to table
                        }
                        targetScale < 0.72 -> {
                            val table = listOf(2, 5)[rng.nextInt(2)]
                            val mult = rng.nextInt(1, 6)
                            mult to table
                        }
                        else -> {
                            val table = listOf(2, 5, 10)[rng.nextInt(3)]
                            val mult = rng.nextInt(2, 7)
                            mult to table
                        }
                    }
                }
                2 -> {
                    val table = listOf(2, 5, 10)[rng.nextInt(3)]
                    val mult = if (targetScale < 0.42) rng.nextInt(2, 7) else rng.nextInt(2, 11)
                    mult to table
                }
                3 -> {
                    val tables = if (targetScale < 0.45) listOf(3, 4) else listOf(3, 4, 8)
                    val table = tables[rng.nextInt(tables.size)]
                    val mult = rng.nextInt(2, 11)
                    mult to table
                }
                4 -> {
                    val a = rng.nextInt(3, 13)
                    val b = rng.nextInt(3, 13)
                    a to b
                }
                else -> {
                    if (targetScale < 0.55) {
                        val a = rng.nextInt(2, 10) * 10
                        val b = rng.nextInt(2, 10)
                        a to b
                    } else {
                        val a = rng.nextInt(13, 39)
                        val b = rng.nextInt(3, 9)
                        a to b
                    }
                }
            }
        }
        val (a, b) = candidates.minBy { (x, y) -> abs(computeMultiplicationScale(x, y) - targetScale) }
        val scale = computeMultiplicationScale(a, b)
        val ans = a * b
        val visual = if (level == 1 && a <= 5 && b <= 5) {
            QuestionVisual.ArrayGrid(rows = a, cols = b)
        } else null
        val visualNoun = if ((a + b) % 2 == 0) "lily pads" else "frogspawn"

        return MathQuestion(
            id = UUID.randomUUID().toString(),
            categoryId = "multiplication",
            level = level,
            relativeScale = scale,
            prompt = if (visual != null) "How many $visualNoun altogether?" else "Multiply the numbers",
            expression = "$a × $b = ?",
            visual = visual,
            inputMode = InputMode.NUMBER_PAD,
            correctAnswer = ans.toString(),
            explanation = "$a × $b = $ans."
        )
    }

    fun generateDivision(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val d = if (targetScale < 0.45) listOf(2, 5)[rng.nextInt(2)] else listOf(2, 5, 10)[rng.nextInt(3)]
                val q = if (targetScale < 0.45) rng.nextInt(1, 6) else rng.nextInt(1, 11)
                val n = d * q
                MathQuestion(
                    id = id,
                    categoryId = "division",
                    level = 1,
                    relativeScale = computeMultiplicationScale(d, q),
                    prompt = "Share equally",
                    expression = "$n ÷ $d = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = q.toString(),
                    explanation = "$n ÷ $d = $q because $q × $d = $n."
                )
            }
            2 -> {
                val d = listOf(3, 4, 8)[rng.nextInt(3)]
                val q = rng.nextInt(2, 11)
                val n = d * q
                MathQuestion(
                    id = id,
                    categoryId = "division",
                    level = 2,
                    relativeScale = computeMultiplicationScale(d, q),
                    prompt = "Divide the numbers",
                    expression = "$n ÷ $d = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = q.toString(),
                    explanation = "$n ÷ $d = $q."
                )
            }
            3 -> {
                val d = rng.nextInt(3, 13)
                val q = rng.nextInt(3, 13)
                val n = d * q
                MathQuestion(
                    id = id,
                    categoryId = "division",
                    level = 3,
                    relativeScale = computeMultiplicationScale(d, q),
                    prompt = "Work out the division",
                    expression = "$n ÷ $d = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = q.toString(),
                    explanation = "$n ÷ $d = $q because $d × $q = $n."
                )
            }
            4 -> {
                val d = rng.nextInt(3, 9)
                val q = rng.nextInt(3, 10)
                val rem = rng.nextInt(1, d)
                val n = d * q + rem
                val correct = "$q r $rem"
                val distractors = linkedSetOf(
                    "$q r ${(rem % (d - 1).coerceAtLeast(1)) + 1}",
                    "${q + 1} r $rem",
                    "${(q - 1).coerceAtLeast(1)} r ${(rem + 1).coerceAtMost(d - 1)}",
                    "$q r 0"
                ).filter { it != correct }.take(3)
                MathQuestion(
                    id = id,
                    categoryId = "division",
                    level = 4,
                    relativeScale = (0.55 + d * 0.04).coerceAtMost(0.95),
                    prompt = "Divide and find the remainder",
                    expression = "$n ÷ $d = ?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (distractors + correct).shuffled(rng),
                    explanation = "$d × $q = ${d * q}, with $rem left over ($correct)."
                )
            }
            else -> {
                val primes = listOf(11, 13, 17, 19, 23, 29, 31, 37)
                val composites = listOf(12, 15, 18, 21, 24, 27, 28, 33, 35, 39)
                val correctPrime = primes[rng.nextInt(primes.size)]
                val picks = composites.shuffled(rng).take(3) + correctPrime
                MathQuestion(
                    id = id,
                    categoryId = "division",
                    level = 5,
                    relativeScale = if (correctPrime > 20) 0.85 else 0.60,
                    prompt = "Which of these is a prime number?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correctPrime.toString(),
                    choices = picks.shuffled(rng).map { it.toString() },
                    explanation = "$correctPrime can only be divided evenly by 1 and itself."
                )
            }
        }
    }

    private fun pickTargeted(
        range: IntRange,
        targetScale: Double,
        rng: Random,
        scaleOf: (Int) -> Double
    ): Int {
        val sample = (1..5).map { rng.nextInt(range.first, range.last + 1) }
        return sample.minBy { abs(scaleOf(it) - targetScale) }
    }
}
