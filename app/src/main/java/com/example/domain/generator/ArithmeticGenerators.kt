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
                val pluralNoun = if (isFrogspawn) "frogspawn eggs" else "lily pads"
                val singularNoun = if (isFrogspawn) "frogspawn egg" else "lily pad"
                val groups = when {
                    count == 4 && rng.nextBoolean() -> listOf(2, 2)
                    count == 5 && rng.nextBoolean() -> listOf(3, 2)
                    else -> listOf(count)
                }
                val explanation = if (count == 1) {
                    "There is 1 $singularNoun."
                } else {
                    "There are $count $pluralNoun."
                }
                val prompt = if (rng.nextBoolean()) {
                    "How many $pluralNoun can you see?"
                } else {
                    "Count the $pluralNoun in the pond!"
                }
                MathQuestion(
                    id = id,
                    categoryId = "counting",
                    level = 1,
                    relativeScale = ((count - 1) / 4.0).coerceIn(0.10, 0.90),
                    prompt = prompt,
                    visual = QuestionVisual.DotCluster(groups, styleIdx),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = count.toString(),
                    explanation = explanation
                )
            }
            2 -> {
                val count = pickTargeted(6..12, targetScale, rng) { (it - 6) / 6.0 }
                val g1 = if (rng.nextBoolean()) min(5, count) else count / 2
                val g2 = count - g1
                val styleIdx = rng.nextInt(4)
                val isFrogspawn = styleIdx % 2 == 0
                val noun = if (isFrogspawn) "frogspawn eggs" else "lily pads"
                val prompt = if (rng.nextBoolean()) {
                    "Count all the $noun!"
                } else {
                    "How many $noun are there altogether?"
                }
                MathQuestion(
                    id = id,
                    categoryId = "counting",
                    level = 2,
                    relativeScale = (0.25 + (count - 6) / 8.0).coerceIn(0.20, 0.95),
                    prompt = prompt,
                    visual = QuestionVisual.DotCluster(listOf(g1, g2).filter { it > 0 }, styleIdx),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = count.toString(),
                    explanation = "$g1 and $g2 makes $count $noun altogether."
                )
            }
            3 -> {
                val countBackward = targetScale >= 0.62 && rng.nextBoolean()
                val step = if (countBackward) -1 else 1
                val start = if (countBackward) {
                    DifficultyPhasing.phasedInt(10, 50, targetScale, rng, minSpan = 6)
                } else {
                    DifficultyPhasing.phasedInt(1, 46, targetScale, rng, minSpan = 6)
                }
                val highlightIdx = if (targetScale >= 0.45) rng.nextInt(0, 6) else rng.nextInt(1, 6)
                val answer = start + highlightIdx * step
                val lastVal = start + 5 * step
                val crossesDecade = (start / 10) != (lastVal / 10)
                val scale = (0.18 +
                    (start / 50.0) * 0.56 +
                    (if (crossesDecade) 0.10 else 0.0) +
                    (if (countBackward) 0.08 else 0.0) +
                    (if (highlightIdx == 0) 0.06 else 0.0)).coerceIn(0.18, 0.95)
                val prompt = when {
                    countBackward && highlightIdx == 0 -> "Count backwards! What is the first missing number?"
                    countBackward -> "Count backwards! Which number goes in the mystery spot?"
                    highlightIdx == 0 -> "What number comes right before the pattern?"
                    else -> "Which number goes in the mystery spot?"
                }
                val explanation = if (countBackward) {
                    "Counting back by 1s from $start lands on $answer."
                } else {
                    "Counting on by 1s from $start lands on $answer."
                }
                MathQuestion(
                    id = id,
                    categoryId = "counting",
                    level = 3,
                    relativeScale = scale,
                    prompt = prompt,
                    visual = QuestionVisual.NumberLine(start = start, step = step, count = 6, highlightIndex = highlightIdx),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = answer.toString(),
                    explanation = explanation
                )
            }
            4 -> {
                val useOffTen = targetScale >= 0.68 && rng.nextDouble() < 0.40
                val highlightIdx = if (targetScale >= 0.36) rng.nextInt(0, 6) else rng.nextInt(1, 6)
                if (useOffTen) {
                    val countBackward = rng.nextDouble() < 0.30
                    val step = if (countBackward) -10 else 10
                    val offset = rng.nextInt(1, 10)
                    val start = if (countBackward) {
                        offset + rng.nextInt(5, 9) * 10
                    } else {
                        offset + rng.nextInt(0, 4) * 10
                    }
                    val answer = start + highlightIdx * step
                    MathQuestion(
                        id = id,
                        categoryId = "counting",
                        level = 4,
                        relativeScale = if (countBackward) 0.90 else 0.80,
                        prompt = if (countBackward) {
                            "Count back in 10s! What is the missing number?"
                        } else {
                            "Count on in 10s! What is the missing number?"
                        },
                        visual = QuestionVisual.NumberLine(start = start, step = step, count = 6, highlightIndex = highlightIdx),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = answer.toString(),
                        explanation = if (countBackward) {
                            "Subtracting 10 each jump only changes the tens digit, giving $answer."
                        } else {
                            "Adding 10 each jump only changes the tens digit, giving $answer."
                        }
                    )
                } else {
                    val stepPool = when {
                        targetScale < 0.36 -> listOf(2, 10)
                        targetScale < 0.68 -> listOf(2, 10, 5)
                        else -> listOf(5, 10, 2)
                    }
                    val absStep = stepPool[rng.nextInt(stepPool.size)]
                    val countBackward = targetScale >= 0.68 && rng.nextBoolean()
                    val step = if (countBackward) -absStep else absStep
                    val multLow = when (absStep) {
                        10 -> DifficultyPhasing.phasedInt(1, 5, targetScale, rng, minSpan = 2)
                        5 -> DifficultyPhasing.phasedInt(1, 10, targetScale, rng, minSpan = 3)
                        else -> DifficultyPhasing.phasedInt(1, 12, targetScale, rng, minSpan = 3)
                    }
                    val start = if (countBackward) (multLow + 5) * absStep else multLow * absStep
                    val answer = start + highlightIdx * step
                    val baseScale = when (absStep) {
                        2 -> 0.26
                        10 -> 0.34
                        else -> 0.52
                    }
                    val scale = (baseScale +
                        (multLow / 12.0) * 0.14 +
                        (if (countBackward) 0.12 else 0.0) +
                        (if (highlightIdx == 0) 0.05 else 0.0)).coerceIn(0.24, 0.90)
                    MathQuestion(
                        id = id,
                        categoryId = "counting",
                        level = 4,
                        relativeScale = scale,
                        prompt = if (countBackward) {
                            "Count backwards in equal steps! What is the missing number?"
                        } else {
                            "Count in equal steps! What is the missing number?"
                        },
                        visual = QuestionVisual.NumberLine(start = start, step = step, count = 6, highlightIndex = highlightIdx),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = answer.toString(),
                        explanation = if (countBackward) {
                            "Each jump subtracts $absStep, so the missing number is $answer."
                        } else {
                            "Each jump adds $absStep, so the missing number is $answer."
                        }
                    )
                }
            }
            else -> {
                val tier = when {
                    targetScale < 0.36 -> 0
                    targetScale < 0.70 -> 1
                    else -> 2
                }
                val (step, start, scale) = when (tier) {
                    0 -> {
                        val easySteps = listOf(50, 25, 3, 4)
                        val s = easySteps[rng.nextInt(easySteps.size)]
                        val st = when (s) {
                            50 -> rng.nextInt(1, 5) * 50
                            25 -> rng.nextInt(0, 5) * 25
                            else -> rng.nextInt(1, 6) * s
                        }
                        Triple(s, st, if (s == 50 || s == 25) 0.28 else 0.38)
                    }
                    1 -> {
                        // Clean multiples of harder steps before introducing offsets or reversals
                        val coreSteps = listOf(6, 7, 8, 9, 12, 15, 25)
                        val s = coreSteps[rng.nextInt(coreSteps.size)]
                        val st = if (s == 25) rng.nextInt(1, 7) * 25 else rng.nextInt(1, 6) * s
                        Triple(s, st, (0.50 + s.coerceAtMost(15) / 75.0).coerceAtMost(0.70))
                    }
                    else -> {
                        val useBackward = rng.nextBoolean()
                        if (useBackward) {
                            val backSteps = listOf(3, 4, 6, 7, 8, 9, 12, 15, 25, 50)
                            val s = backSteps[rng.nextInt(backSteps.size)]
                            val minMult = if (s == 50 || s == 25) 5 else 6
                            val st = rng.nextInt(minMult, minMult + 4) * s
                            Triple(-s, st, if (s in listOf(7, 8, 9, 12, 15)) 0.94 else 0.86)
                        } else {
                            val offsetSteps = listOf(6, 7, 8, 9, 12, 15, 25)
                            val s = offsetSteps[rng.nextInt(offsetSteps.size)]
                            val offset = rng.nextInt(1, s.coerceAtMost(19))
                            val st = offset + if (s == 25) rng.nextInt(0, 2) * 25 else rng.nextInt(1, 4) * s
                            Triple(s, st, if (s == 25) 0.94 else 0.86)
                        }
                    }
                }
                val highlightIdx = if (tier == 0) rng.nextInt(1, 6) else rng.nextInt(0, 6)
                val answer = start + highlightIdx * step
                val absStep = abs(step)
                val isBackward = step < 0
                MathQuestion(
                    id = id,
                    categoryId = "counting",
                    level = 5,
                    relativeScale = scale,
                    prompt = if (isBackward) {
                        "Spot the backwards pattern! What goes in the mystery spot?"
                    } else {
                        "Spot the pattern! What goes in the mystery spot?"
                    },
                    visual = QuestionVisual.NumberLine(start = start, step = step, count = 6, highlightIndex = highlightIdx),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = answer.toString(),
                    explanation = if (isBackward) {
                        "The sequence goes down by $absStep each time, giving $answer."
                    } else {
                        "The sequence goes up by $absStep each time, giving $answer."
                    }
                )
            }
        }
    }

    fun generateNumberBonds(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val useExpression = targetScale >= 0.66 || (targetScale >= 0.45 && rng.nextBoolean())
                if (useExpression) {
                    val pool = if (targetScale < 0.68) listOf(1, 2, 3, 4) else listOf(2, 3, 1, 4)
                    val a = pool[rng.nextInt(pool.size)]
                    val missing = 5 - a
                    MathQuestion(
                        id = id,
                        categoryId = "number_bonds",
                        level = 1,
                        relativeScale = if (a == 4 || a == 1) 0.58 else 0.76,
                        prompt = "Complete the number bond to 5",
                        expression = "$a + ? = 5",
                        visual = QuestionVisual.DotCluster(listOf(a), rng.nextInt(4)),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = missing.toString(),
                        explanation = "$a + $missing = 5."
                    )
                } else {
                    val a = if (targetScale < 0.36) {
                        listOf(0, 1, 4, 5)[rng.nextInt(4)]
                    } else {
                        rng.nextInt(0, 6)
                    }
                    val missing = 5 - a
                    val prompt = if (rng.nextBoolean()) {
                        "How many more frogspawn to make 5?"
                    } else {
                        "How many empty spaces in the 5-frame?"
                    }
                    MathQuestion(
                        id = id,
                        categoryId = "number_bonds",
                        level = 1,
                        relativeScale = if (a == 0 || a == 4 || a == 1 || a == 5) 0.22 else 0.44,
                        prompt = prompt,
                        visual = QuestionVisual.TenFrame(filledCount = a, totalSlots = 5),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = missing.toString(),
                        explanation = "$a + $missing = 5."
                    )
                }
            }
            2 -> {
                val pool = when {
                    targetScale < 0.36 -> listOf(0, 5, 10, 9, 1, 8, 2)
                    targetScale < 0.68 -> (0..10).toList()
                    else -> listOf(3, 4, 6, 7, 2, 8)
                }
                val a = pool[rng.nextInt(pool.size)]
                val missing = 10 - a
                val scale = when (a) {
                    0, 5, 10, 9, 1 -> 0.24
                    2, 8 -> 0.46
                    else -> 0.72
                }
                val prompt = if (rng.nextBoolean()) {
                    "How many more lily pads to make 10?"
                } else {
                    "How many empty boxes to fill the ten-frame?"
                }
                MathQuestion(
                    id = id,
                    categoryId = "number_bonds",
                    level = 2,
                    relativeScale = scale,
                    prompt = prompt,
                    visual = QuestionVisual.TenFrame(filledCount = a, totalSlots = 10),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    explanation = "$a + $missing = 10."
                )
            }
            3 -> {
                val pool = when {
                    targetScale < 0.36 -> listOf(5, 9, 1, 8, 2)
                    targetScale < 0.68 -> (1..9).toList()
                    else -> listOf(3, 4, 6, 7, 2, 8)
                }
                val a = pool[rng.nextInt(pool.size)]
                val missing = 10 - a
                val variant = when {
                    targetScale < 0.36 -> 0
                    targetScale < 0.66 -> rng.nextInt(2)
                    else -> rng.nextInt(1, 3)
                }
                val baseScale = when (a) {
                    5, 9, 1 -> 0.24
                    2, 8 -> 0.42
                    else -> 0.62
                }
                val variantBonus = when (variant) { 0 -> 0.0; 1 -> 0.12; else -> 0.22 }
                val (prompt, expr, exp) = when (variant) {
                    0 -> Triple("Complete the bond to 10", "$a + ? = 10", "$a + $missing = 10.")
                    1 -> Triple("Find the missing partner to 10", "? + $a = 10", "$missing + $a = 10.")
                    else -> Triple("Use your bonds to 10!", "10 − $a = ?", "Since $a + $missing = 10, 10 − $a = $missing.")
                }
                MathQuestion(
                    id = id,
                    categoryId = "number_bonds",
                    level = 3,
                    relativeScale = (baseScale + variantBonus).coerceIn(0.20, 0.90),
                    prompt = prompt,
                    expression = expr,
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    explanation = exp
                )
            }
            4 -> {
                val candidates = (1..19).toList()
                val a = pickNearScale(candidates, targetScale, rng) { v ->
                    when {
                        v == 10 || v == 15 || v == 5 -> 0.24
                        v == 19 || v == 1 || v == 18 || v == 2 -> 0.36
                        else -> 0.76
                    }
                }
                val missing = 20 - a
                val variant = when {
                    targetScale < 0.42 -> 0
                    targetScale < 0.72 -> rng.nextInt(2)
                    else -> rng.nextInt(1, 3)
                }
                val variantBonus = when (variant) { 0 -> 0.0; 1 -> 0.06; else -> 0.12 }
                val scale = (when {
                    a == 10 || a == 15 || a == 5 -> 0.24
                    a == 19 || a == 1 || a == 18 || a == 2 -> 0.36
                    else -> 0.72
                } + variantBonus).coerceAtMost(0.92)
                val (prompt, expr, exp) = when (variant) {
                    0 -> Triple("Make 20!", "$a + ? = 20", "$a + $missing = 20.")
                    1 -> Triple("Make 20!", "? + $a = 20", "$missing + $a = 20.")
                    else -> Triple("Use your bonds to 20!", "20 − $a = ?", "Since $a + $missing = 20, 20 − $a = $missing.")
                }
                MathQuestion(
                    id = id,
                    categoryId = "number_bonds",
                    level = 4,
                    relativeScale = scale,
                    prompt = prompt,
                    expression = expr,
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    explanation = exp
                )
            }
            else -> {
                val nonFivePool = (1..99).filter { it % 5 != 0 }
                val a = when {
                    targetScale < 0.38 -> rng.nextInt(1, 10) * 10
                    targetScale < 0.60 -> rng.nextInt(1, 19) * 5
                    else -> nonFivePool[rng.nextInt(nonFivePool.size)]
                }
                val missing = 100 - a
                val variant = when {
                    targetScale < 0.42 -> 0
                    targetScale < 0.70 -> rng.nextInt(2)
                    else -> rng.nextInt(1, 3)
                }
                val variantBonus = when (variant) { 0 -> 0.0; 1 -> 0.04; else -> 0.08 }
                val scale = (when {
                    a % 10 == 0 -> 0.30
                    a % 5 == 0 -> 0.55
                    else -> 0.84
                } + variantBonus).coerceAtMost(0.94)
                val (prompt, expr, exp) = when (variant) {
                    0 -> Triple("Complete the number bond to 100", "$a + ? = 100", "$a + $missing = 100.")
                    1 -> Triple("Complete the number bond to 100", "? + $a = 100", "$missing + $a = 100.")
                    else -> Triple("Use your bonds to 100!", "100 − $a = ?", "Since $a + $missing = 100, 100 − $a = $missing.")
                }
                MathQuestion(
                    id = id,
                    categoryId = "number_bonds",
                    level = 5,
                    relativeScale = scale,
                    prompt = prompt,
                    expression = expr,
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    explanation = exp
                )
            }
        }
    }

    fun generateAddition(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val candidates = (1..18).map { idx ->
            when (level) {
                1 -> {
                    val sum = DifficultyPhasing.phasedInt(2, 10, targetScale, rng, minSpan = 3)
                    val a = if (targetScale >= 0.65 && sum >= 3) rng.nextInt(1, sum) else rng.nextInt(0, sum + 1)
                    a to (sum - a)
                }
                2 -> {
                    // Bridging 10 (sums 11..19): 10 + n & doubles at low scale -> bridging non-doubles at high scale
                    when {
                        targetScale < 0.38 && idx % 3 == 0 -> {
                            val b = rng.nextInt(1, 10)
                            if (rng.nextBoolean()) 10 to b else b to 10
                        }
                        targetScale < 0.45 && idx % 3 == 1 -> {
                            val d = rng.nextInt(6, 10)
                            d to d
                        }
                        else -> {
                            val a = rng.nextInt(3, 10)
                            val minB = (11 - a).coerceAtLeast(2)
                            val b = rng.nextInt(minB, 10)
                            a to b
                        }
                    }
                }
                3 -> {
                    if (targetScale < 0.38 && idx % 2 == 0) {
                        val tens = rng.nextInt(1, 9) * 10
                        val ones = rng.nextInt(1, 6)
                        val b = rng.nextInt(1, 9 - ones)
                        (tens + ones) to b
                    } else {
                        val a = rng.nextInt(11, 89)
                        val b = rng.nextInt(2, 10)
                        if (rng.nextInt(4) == 0) b to a else a to b
                    }
                }
                4 -> {
                    if (targetScale < 0.38 && idx % 2 == 0) {
                        if (rng.nextBoolean()) {
                            (rng.nextInt(1, 6) * 10) to (rng.nextInt(1, 5) * 10)
                        } else {
                            val t1 = rng.nextInt(1, 6)
                            val t2 = rng.nextInt(1, 4)
                            val o1 = rng.nextInt(1, 6)
                            val o2 = rng.nextInt(1, 9 - o1)
                            (t1 * 10 + o1) to (t2 * 10 + o2)
                        }
                    } else {
                        val a = rng.nextInt(12, 84)
                        val b = rng.nextInt(10, 69)
                        a to b
                    }
                }
                else -> {
                    if (targetScale < 0.38 && idx % 2 == 0) {
                        (rng.nextInt(1, 6) * 100 + rng.nextInt(1, 5) * 10) to (rng.nextInt(1, 4) * 100 + rng.nextInt(1, 5) * 10)
                    } else {
                        val a = rng.nextInt(110, 640)
                        val b = rng.nextInt(25, 355)
                        a to b
                    }
                }
            }
        }
        if (level == 5) {
            val mode = when {
                targetScale >= 0.72 -> rng.nextInt(4)
                targetScale >= 0.45 -> rng.nextInt(3)
                else -> 0
            }
            when (mode) {
                1 -> {
                    // UK Y4-Y6 4-digit addition
                    val a = rng.nextInt(1150, 4850)
                    val b = rng.nextInt(1050, 3950)
                    val ans = a + b
                    return MathQuestion(
                        id = UUID.randomUUID().toString(),
                        categoryId = "addition",
                        level = 5,
                        relativeScale = 0.86,
                        prompt = "Add the 4-digit numbers",
                        expression = "$a + $b = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "$a + $b = $ans."
                    )
                }
                2 -> {
                    // Mental 3-addend addition with friendly ten-pair
                    val ones = rng.nextInt(1, 9)
                    val a = rng.nextInt(1, 5) * 10 + ones
                    val c = rng.nextInt(1, 4) * 10 + (10 - ones)
                    val b = rng.nextInt(12, 48)
                    val ans = a + b + c
                    return MathQuestion(
                        id = UUID.randomUUID().toString(),
                        categoryId = "addition",
                        level = 5,
                        relativeScale = 0.72,
                        prompt = "Add all three numbers (spot a friendly pair!)",
                        expression = "$a + $b + $c = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Pair $a + $c = ${a + c}, then add $b to get $ans."
                    )
                }
                3 -> {
                    // Mental compensation (+99, +199, +299)
                    val a = rng.nextInt(145, 785)
                    val comp = listOf(99, 199, 299)[rng.nextInt(3)]
                    val ans = a + comp
                    return MathQuestion(
                        id = UUID.randomUUID().toString(),
                        categoryId = "addition",
                        level = 5,
                        relativeScale = 0.80,
                        prompt = "Use a mental trick to add quickly!",
                        expression = "$a + $comp = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Add ${comp + 1} to get ${a + comp + 1}, then subtract 1 = $ans."
                    )
                }
                else -> Unit
            }
        }
        val (a, b) = pickNearScale(candidates, targetScale, rng) { (x, y) -> computeAdditionScale(x, y) }
        val scale = if (level == 1) {
            val baseFrac = (((a + b) - 2) / 8.0 + when {
                a == 0 || b == 0 -> -0.15
                a == b -> -0.06
                a + b == 10 -> -0.04
                else -> 0.08
            }).coerceIn(0.0, 1.0)
            DifficultyPhasing.calibratedScale(baseFrac, targetScale)
        } else {
            computeAdditionScale(a, b)
        }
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
        val candidates = (1..18).map { idx ->
            when (level) {
                1 -> {
                    val a = rng.nextInt(2, 11)
                    val b = rng.nextInt(1, a + 1)
                    a to b
                }
                2 -> {
                    if (targetScale < 0.38 && idx % 2 == 0) {
                        val a = rng.nextInt(12, 20)
                        val b = rng.nextInt(1, (a % 10).coerceAtLeast(2))
                        a to b
                    } else {
                        val a = rng.nextInt(11, 20)
                        val b = rng.nextInt(2, min(10, a))
                        a to b
                    }
                }
                3 -> {
                    if (targetScale < 0.38 && idx % 2 == 0) {
                        val tens = rng.nextInt(2, 9) * 10
                        val ones = rng.nextInt(4, 10)
                        val b = rng.nextInt(1, ones)
                        (tens + ones) to b
                    } else {
                        val a = rng.nextInt(21, 95)
                        val b = rng.nextInt(2, 10)
                        a to b
                    }
                }
                4 -> {
                    if (targetScale < 0.38 && idx % 2 == 0) {
                        if (rng.nextBoolean()) {
                            val a = rng.nextInt(4, 10) * 10
                            val b = rng.nextInt(1, a / 10) * 10
                            a to b
                        } else {
                            val t1 = rng.nextInt(4, 10)
                            val t2 = rng.nextInt(1, t1)
                            val o1 = rng.nextInt(4, 10)
                            val o2 = rng.nextInt(1, o1)
                            (t1 * 10 + o1) to (t2 * 10 + o2)
                        }
                    } else {
                        val a = rng.nextInt(32, 99)
                        val b = rng.nextInt(11, a - 4)
                        a to b
                    }
                }
                else -> {
                    if (targetScale < 0.38 && idx % 2 == 0) {
                        val a = rng.nextInt(3, 9) * 100 + rng.nextInt(4, 10) * 10
                        val b = rng.nextInt(1, a / 100) * 100 + rng.nextInt(1, 4) * 10
                        a to b
                    } else {
                        val a = rng.nextInt(150, 790)
                        val b = rng.nextInt(25, a - 25)
                        a to b
                    }
                }
            }
        }
        if (level == 5) {
            val mode = if (targetScale >= 0.55) rng.nextInt(3) else 0
            when (mode) {
                1 -> {
                    // 4-digit subtraction (UK Y4-Y6)
                    val a = rng.nextInt(2450, 8950)
                    val b = rng.nextInt(1050, a - 420)
                    val ans = a - b
                    return MathQuestion(
                        id = UUID.randomUUID().toString(),
                        categoryId = "subtraction",
                        level = 5,
                        relativeScale = 0.88,
                        prompt = "Subtract the 4-digit numbers",
                        expression = "$a − $b = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "$a − $b = $ans."
                    )
                }
                2 -> {
                    // Subtracting across zeros (1000, 2000, 3000, 5000)
                    val top = listOf(1000, 2000, 3000, 4000, 5000)[rng.nextInt(5)]
                    val sub = rng.nextInt(125, top - 150).let { if (it % 10 == 0) it + 7 else it }
                    val ans = top - sub
                    return MathQuestion(
                        id = UUID.randomUUID().toString(),
                        categoryId = "subtraction",
                        level = 5,
                        relativeScale = 0.90,
                        prompt = "Subtract across the zeros carefully!",
                        expression = "$top − $sub = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "$top − $sub = $ans (check: $ans + $sub = $top)."
                    )
                }
                else -> Unit
            }
        }
        val (a, b) = pickNearScale(candidates, targetScale, rng) { (x, y) -> computeSubtractionScale(x, y) }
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
        val candidates = (1..16).map {
            when (level) {
                1 -> {
                    // Starter tiny 0×, 1×, 2×, 5×, and 10× facts phased cleanly
                    when {
                        targetScale < 0.40 -> {
                            val table = listOf(1, 2, 2)[rng.nextInt(3)]
                            val mult = rng.nextInt(1, 6)
                            mult to table
                        }
                        targetScale < 0.72 -> {
                            val table = listOf(0, 2, 5, 10)[rng.nextInt(4)]
                            val mult = if (table == 0) rng.nextInt(1, 10) else rng.nextInt(2, 7)
                            mult to table
                        }
                        else -> {
                            val table = listOf(2, 5, 10)[rng.nextInt(3)]
                            val mult = rng.nextInt(4, 11)
                            mult to table
                        }
                    }
                }
                2 -> {
                    val tablePool = when {
                        targetScale < 0.36 -> listOf(10, 2)
                        targetScale < 0.68 -> listOf(2, 5, 10)
                        else -> listOf(5, 2, 10)
                    }
                    val table = tablePool[rng.nextInt(tablePool.size)]
                    val mult = DifficultyPhasing.phasedInt(2, 12, targetScale, rng, minSpan = 4)
                    if (rng.nextBoolean()) mult to table else table to mult
                }
                3 -> {
                    val tables = when {
                        targetScale < 0.36 -> listOf(3, 4)
                        targetScale < 0.68 -> listOf(3, 4, 8)
                        else -> listOf(8, 4, 3)
                    }
                    val table = tables[rng.nextInt(tables.size)]
                    val mult = DifficultyPhasing.phasedInt(2, 12, targetScale, rng, minSpan = 4)
                    if (rng.nextBoolean()) mult to table else table to mult
                }
                4 -> {
                    val a = when {
                        targetScale < 0.36 -> listOf(3, 4, 5, 10, 11)[rng.nextInt(5)]
                        targetScale < 0.68 -> rng.nextInt(3, 13)
                        else -> listOf(6, 7, 8, 9, 12)[rng.nextInt(5)]
                    }
                    val b = DifficultyPhasing.phasedInt(3, 12, targetScale, rng, minSpan = 4)
                    if (rng.nextBoolean()) a to b else b to a
                }
                else -> {
                    if (targetScale < 0.55) {
                        val a = DifficultyPhasing.phasedInt(2, 9, targetScale, rng, minSpan = 3) * 10
                        val b = DifficultyPhasing.phasedInt(2, 9, targetScale, rng, minSpan = 3)
                        if (rng.nextBoolean()) a to b else b to a
                    } else {
                        val a = rng.nextInt(13, 46)
                        val b = rng.nextInt(3, 9)
                        a to b
                    }
                }
            }
        }
        if (level == 5) {
            val mode = when {
                targetScale < 0.42 -> rng.nextInt(2) // 0=existing x10s, 1=3-number product
                targetScale < 0.72 -> rng.nextInt(3) // 0=existing, 1=3-number, 2=3d x 1d
                else -> rng.nextInt(1, 4)            // 1=3-number, 2=3d x 1d, 3=2d x 2d
            }
            when (mode) {
                1 -> {
                    // UK Y4 associative 3-number multiplication
                    val triples = listOf(
                        Triple(2, 7, 5), Triple(4, 6, 5), Triple(2, 9, 5), Triple(5, 8, 2),
                        Triple(4, 7, 5), Triple(2, 8, 5), Triple(4, 9, 5), Triple(5, 6, 2),
                        Triple(3, 4, 5), Triple(2, 3, 10), Triple(4, 3, 5), Triple(2, 6, 5),
                        Triple(3, 2, 7), Triple(4, 2, 8), Triple(5, 3, 4)
                    )
                    val (x, y, z) = triples[rng.nextInt(triples.size)]
                    val ans = x * y * z
                    return MathQuestion(
                        id = UUID.randomUUID().toString(),
                        categoryId = "multiplication",
                        level = 5,
                        relativeScale = 0.64,
                        prompt = "Multiply all three numbers together!",
                        expression = "$x × $y × $z = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "$x × $y × $z = $ans."
                    )
                }
                2 -> {
                    // UK Y4-Y5 3-digit x 1-digit
                    val a = rng.nextInt(112, 348)
                    val b = rng.nextInt(3, 8)
                    val ans = a * b
                    return MathQuestion(
                        id = UUID.randomUUID().toString(),
                        categoryId = "multiplication",
                        level = 5,
                        relativeScale = 0.84,
                        prompt = "Multiply the 3-digit number",
                        expression = "$a × $b = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "$a × $b = $ans."
                    )
                }
                3 -> {
                    // UK Y5-Y6 2-digit x 2-digit long multiplication
                    val a = rng.nextInt(12, 26)
                    val b = rng.nextInt(11, 20)
                    val ans = a * b
                    return MathQuestion(
                        id = UUID.randomUUID().toString(),
                        categoryId = "multiplication",
                        level = 5,
                        relativeScale = 0.94,
                        prompt = "Work out this 2-digit × 2-digit multiplication",
                        expression = "$a × $b = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "$a × $b = $ans."
                    )
                }
                else -> Unit
            }
        }
        val (a, b) = pickNearScale(candidates, targetScale, rng) { (x, y) -> computeMultiplicationScale(x, y) }
        val scale = if (level == 1) {
            val lo = min(a, b)
            val hi = max(a, b)
            val frac = when {
                lo == 0 -> 0.42
                lo == 1 -> 0.10 + hi * 0.02
                lo == 2 -> 0.25 + hi * 0.05
                lo == 10 || hi == 10 -> 0.35 + min(lo, hi).let { if (it == 10) 10 else it } * 0.05
                else -> 0.45 + hi * 0.05
            }.coerceIn(0.0, 1.0)
            DifficultyPhasing.calibratedScale(frac, targetScale)
        } else {
            computeMultiplicationScale(a, b)
        }
        val ans = a * b
        val visual = if (level == 1 && a in 1..5 && b in 1..5) {
            QuestionVisual.ArrayGrid(rows = a, cols = b)
        } else null
        val visualNoun = if ((a + b) % 2 == 0) "lily pads" else "frogspawn eggs"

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
                val candidates = (1..14).map {
                    val d = when {
                        targetScale < 0.36 -> listOf(10, 2)[rng.nextInt(2)]
                        targetScale < 0.68 -> listOf(2, 5, 10)[rng.nextInt(3)]
                        else -> listOf(5, 2, 10)[rng.nextInt(3)]
                    }
                    val q = DifficultyPhasing.phasedInt(1, 12, targetScale, rng, minSpan = 4)
                    d to q
                }
                val (d, q) = pickNearScale(candidates, targetScale, rng) { (div, quot) -> computeMultiplicationScale(div, quot) }
                val n = d * q
                MathQuestion(
                    id = id,
                    categoryId = "division",
                    level = 1,
                    relativeScale = computeMultiplicationScale(d, q),
                    prompt = "Share equally",
                    expression = "$n ÷ $d = ?",
                    visual = if (n <= 24 && d <= 6) QuestionVisual.EqualSharingDiagram(totalItems = n, groups = d) else null,
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = q.toString(),
                    explanation = "$n ÷ $d = $q because $q × $d = $n."
                )
            }
            2 -> {
                val candidates = (1..14).map {
                    val d = when {
                        targetScale < 0.36 -> listOf(3, 4)[rng.nextInt(2)]
                        targetScale < 0.68 -> listOf(3, 4, 8)[rng.nextInt(3)]
                        else -> listOf(8, 4, 3)[rng.nextInt(3)]
                    }
                    val q = DifficultyPhasing.phasedInt(2, 12, targetScale, rng, minSpan = 4)
                    d to q
                }
                val (d, q) = pickNearScale(candidates, targetScale, rng) { (div, quot) -> computeMultiplicationScale(div, quot) }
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
                val candidates = (1..14).map {
                    val d = when {
                        targetScale < 0.36 -> listOf(3, 4, 5, 10, 11)[rng.nextInt(5)]
                        targetScale < 0.68 -> rng.nextInt(3, 13)
                        else -> listOf(6, 7, 8, 9, 12)[rng.nextInt(5)]
                    }
                    val q = DifficultyPhasing.phasedInt(3, 12, targetScale, rng, minSpan = 4)
                    d to q
                }
                val (d, q) = pickNearScale(candidates, targetScale, rng) { (div, quot) -> computeMultiplicationScale(div, quot) }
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
                val d = when {
                    targetScale < 0.36 -> listOf(2, 3, 4, 5)[rng.nextInt(4)]
                    targetScale < 0.68 -> rng.nextInt(3, 8)
                    else -> rng.nextInt(6, 10)
                }
                val q = DifficultyPhasing.phasedInt(2, 11, targetScale, rng, minSpan = 3)
                val rem = rng.nextInt(1, d)
                val n = d * q + rem
                val correct = "$q r $rem"
                val otherRem = if (rem + 1 < d) rem + 1 else (rem - 1).coerceAtLeast(1)
                val altRem = if (rem - 1 >= 1) rem - 1 else (rem + 1).coerceAtMost(d - 1)
                val distractors = linkedSetOf(
                    "$q r $otherRem",
                    "${q + 1} r $rem",
                    "${(q - 1).coerceAtLeast(1)} r $altRem",
                    "${(q - 1).coerceAtLeast(1)} r $rem",
                    "${q + 1} r $otherRem",
                    "${q + 2} r $rem",
                    "$q r $d",
                    "${q + 2} r $otherRem"
                ).filter { it != correct }.take(3)
                MathQuestion(
                    id = id,
                    categoryId = "division",
                    level = 4,
                    relativeScale = (0.24 + (d - 2) * 0.065 + (q - 2) * 0.025).coerceIn(0.24, 0.94),
                    prompt = "Divide and find the remainder",
                    expression = "$n ÷ $d = ?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (distractors + correct).shuffled(rng),
                    explanation = "$d × $q = ${d * q}, with $rem left over ($correct)."
                )
            }
            else -> {
                // Big mental & written division: ÷ multiples of 10, 3-digit ÷ 1-digit, and Y6 2-digit divisors
                when {
                    targetScale < 0.42 -> {
                        val d = rng.nextInt(2, 10)
                        val tensQuot = rng.nextInt(2, 10)
                        val q = tensQuot * 10
                        val n = d * q
                        MathQuestion(
                            id = id,
                            categoryId = "division",
                            level = 5,
                            relativeScale = (0.45 + computeMultiplicationScale(d, tensQuot) * 0.35).coerceIn(0.42, 0.72),
                            prompt = "Use related times-table facts to divide!",
                            expression = "$n ÷ $d = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = q.toString(),
                            explanation = "${d * tensQuot} ÷ $d = $tensQuot, so $n ÷ $d = $q."
                        )
                    }
                    targetScale < 0.72 -> {
                        val d = rng.nextInt(3, 10)
                        val q = rng.nextInt(13, 52)
                        val n = d * q
                        MathQuestion(
                            id = id,
                            categoryId = "division",
                            level = 5,
                            relativeScale = (0.64 + (d / 35.0)).coerceAtMost(0.88),
                            prompt = "Work out this short division!",
                            expression = "$n ÷ $d = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = q.toString(),
                            explanation = "$d × $q = $n, so $n ÷ $d = $q."
                        )
                    }
                    else -> {
                        // UK Y6 dividing by 2-digit numbers (long division facts)
                        val d = listOf(11, 12, 15, 20, 25)[rng.nextInt(5)]
                        val q = rng.nextInt(12, 32)
                        val n = d * q
                        MathQuestion(
                            id = id,
                            categoryId = "division",
                            level = 5,
                            relativeScale = 0.92,
                            prompt = "Divide by the 2-digit number!",
                            expression = "$n ÷ $d = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = q.toString(),
                            explanation = "$d × $q = $n, so $n ÷ $d = $q."
                        )
                    }
                }
            }
        }
    }

    private fun pickTargeted(
        range: IntRange,
        targetScale: Double,
        rng: Random,
        scaleOf: (Int) -> Double
    ): Int {
        val sample = (1..6).map { rng.nextInt(range.first, range.last + 1) }
        return pickNearScale(sample, targetScale, rng, scaleOf)
    }

    /**
     * Picks randomly among the closest distinct candidates to [targetScale] so difficulty
     * targeting stays accurate without collapsing onto a single repetitive fact.
     */
    private fun <T> pickNearScale(
        candidates: List<T>,
        targetScale: Double,
        rng: Random,
        scaleOf: (T) -> Double
    ): T {
        val distinct = candidates.distinct()
        val withinBand = distinct.filter { abs(scaleOf(it) - targetScale) <= 0.14 }
        val pool = if (withinBand.size >= 3) {
            withinBand
        } else {
            distinct.sortedBy { abs(scaleOf(it) - targetScale) }.take(3.coerceAtMost(distinct.size))
        }
        return pool[rng.nextInt(pool.size)]
    }
}
