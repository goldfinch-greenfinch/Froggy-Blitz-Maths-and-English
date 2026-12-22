package com.example.domain.generator

import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import com.example.domain.model.QuestionVisual
import java.util.UUID
import kotlin.random.Random

/**
 * Dynamic question generators for 6 Upper KS2 UK Primary categories:
 * Squares & Cubes, Order of Operations (BIDMAS), Volume of Cuboids,
 * Angles/Triangles/Circles, Timetables/Line/Pie Graphs, and Mean (Averages).
 */
object UpperExtraGenerators {

    // 7. SQUARES & CUBES
    fun generateSquaresCubes(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val n = rng.nextInt(2, 5) // 2..4
                        val ans = n * n
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 1,
                            relativeScale = DifficultyPhasing.calibratedScale(0.16 + (n - 2) * 0.08, targetScale),
                            prompt = "Count the squares to find the square number",
                            expression = "${n}² = ?",
                            visual = QuestionVisual.SquareGridDiagram(sideLength = n),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${n}² means $n × $n = $ans."
                        )
                    }
                    1 -> {
                        val n = rng.nextInt(4, 7) // 4..6
                        val ans = n * n
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 1,
                            relativeScale = DifficultyPhasing.calibratedScale(0.46 + (n - 4) * 0.06, targetScale),
                            prompt = "Count the squares to find the square number",
                            expression = "${n}² = ?",
                            visual = QuestionVisual.SquareGridDiagram(sideLength = n),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${n}² means $n × $n = $ans."
                        )
                    }
                    else -> {
                        val n = rng.nextInt(3, 8) // 3..7
                        val ans = n * n
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 1,
                            relativeScale = DifficultyPhasing.calibratedScale(0.76 + (n - 3) * 0.04, targetScale),
                            prompt = "Find the side length of the square",
                            focusText = "This square grid has $ans small squares altogether. How many squares are along 1 side?",
                            visual = QuestionVisual.SquareGridDiagram(sideLength = n),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = n.toString(),
                            explanation = "$n × $n = $ans, so each side is $n squares long."
                        )
                    }
                }
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val pool = listOf(3, 4, 5, 6, 10)
                        val n = pool[rng.nextInt(pool.size)]
                        val ans = n * n
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Work out the square number",
                            expression = "${n}² = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${n}² = $n × $n = $ans."
                        )
                    }
                    1 -> {
                        if (rng.nextFloat() < 0.35f) {
                            val squares = listOf(16, 25, 36, 49, 64, 81, 100)
                            val nonSquares = listOf(18, 20, 24, 28, 32, 42, 48, 54, 60, 72, 80, 90)
                            val correct = squares[rng.nextInt(squares.size)]
                            val distractors = nonSquares.shuffled(rng).take(3)
                            val root = kotlin.math.sqrt(correct.toDouble()).toInt()
                            MathQuestion(
                                id = id,
                                categoryId = "squares_cubes",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Identify the square number",
                                focusText = "Which of these is a SQUARE number?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct.toString(),
                                choices = (distractors + correct).shuffled(rng).map { it.toString() },
                                explanation = "$correct is a square number because $root × $root = $correct."
                            )
                        } else {
                            val pool = listOf(6, 7, 8, 9, 11, 12)
                            val n = pool[rng.nextInt(pool.size)]
                            val ans = n * n
                            MathQuestion(
                                id = id,
                                categoryId = "squares_cubes",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Work out the square number",
                                expression = "${n}² = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "${n}² = $n × $n = $ans."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextFloat() < 0.30f) {
                            val squares = listOf(49, 64, 81, 121, 144)
                            val nonSquares = listOf(48, 54, 60, 72, 80, 90, 96, 110, 125, 130)
                            val correct = squares[rng.nextInt(squares.size)]
                            val distractors = nonSquares.shuffled(rng).take(3)
                            val root = kotlin.math.sqrt(correct.toDouble()).toInt()
                            MathQuestion(
                                id = id,
                                categoryId = "squares_cubes",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.82, targetScale),
                                prompt = "Identify the square number",
                                focusText = "Which of these is a SQUARE number?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct.toString(),
                                choices = (distractors + correct).shuffled(rng).map { it.toString() },
                                explanation = "$correct is a square number because $root × $root = $correct."
                            )
                        } else {
                            val pool = listOf(11, 12, 13, 14, 15, 20, 30)
                            val n = pool[rng.nextInt(pool.size)]
                            val ans = n * n
                            MathQuestion(
                                id = id,
                                categoryId = "squares_cubes",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                                prompt = "Work out the square number",
                                expression = "${n}² = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "${n}² = $n × $n = $ans."
                            )
                        }
                    }
                }
            }
            3 -> {
                val orderedRoots = listOf(2, 3, 4, 5, 10, 6, 7, 8, 9, 11, 12, 15, 20)
                val pick = DifficultyPhasing.pickOrdered(orderedRoots, targetScale, rng)
                val root = pick.value
                val sq = root * root
                val useInversePrompt = rng.nextFloat() < 0.35f
                MathQuestion(
                    id = id,
                    categoryId = "squares_cubes",
                    level = 3,
                    relativeScale = pick.scale,
                    prompt = if (useInversePrompt) "Find the number multiplied by itself" else "Find the square root",
                    expression = if (useInversePrompt) "? × ? = $sq" else "√$sq = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = root.toString(),
                    explanation = "$root × $root = $sq, so √$sq = $root."
                )
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val base = listOf(1, 2, 3, 10)[rng.nextInt(4)]
                        val ans = base * base * base
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Work out this cube number!",
                            expression = "${base}³ = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${base}³ = $base × $base × $base = $ans."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val base = listOf(2, 3, 4, 5, 10)[rng.nextInt(5)]
                            val ans = base * base * base
                            MathQuestion(
                                id = id,
                                categoryId = "squares_cubes",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                prompt = "Work out this cube number!",
                                expression = "${base}³ = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "${base}³ = $base × $base × $base = $ans."
                            )
                        } else {
                            val cubes = listOf(8 to 2, 27 to 3, 64 to 4, 125 to 5, 216 to 6, 1000 to 10)
                            val nonCubes = listOf(9, 12, 16, 18, 24, 32, 36, 48, 50, 72, 81, 100, 144, 200)
                            val (cube, base) = cubes[rng.nextInt(cubes.size)]
                            val distractors = nonCubes.shuffled(rng).take(3)
                            MathQuestion(
                                id = id,
                                categoryId = "squares_cubes",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Identify the cube number",
                                focusText = "Which of these is a CUBE number?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = cube.toString(),
                                choices = (distractors + cube).shuffled(rng).map { it.toString() },
                                explanation = "$cube is a cube number because $base × $base × $base = $cube."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextFloat() < 0.65f) {
                            val base = listOf(2, 3, 4, 5, 6, 10)[rng.nextInt(6)]
                            val cube = base * base * base
                            MathQuestion(
                                id = id,
                                categoryId = "squares_cubes",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                                prompt = "Find the cube root",
                                expression = "?³ = $cube",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = base.toString(),
                                explanation = "$base × $base × $base = $cube, so the number is $base."
                            )
                        } else {
                            val base = listOf(4, 5, 6)[rng.nextInt(3)]
                            val ans = base * base * base
                            MathQuestion(
                                id = id,
                                categoryId = "squares_cubes",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.82, targetScale),
                                prompt = "Work out this cube number!",
                                expression = "${base}³ = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "${base}³ = $base × $base × $base = $ans."
                            )
                        }
                    }
                }
            }
            else -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val a = rng.nextInt(2, 7)
                        val b = rng.nextInt(2, 7)
                        val ans = a * a + b * b
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "Add the square numbers",
                            expression = "${a}² + ${b}² = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${a}² = ${a * a} and ${b}² = ${b * b}, total = $ans."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val a = rng.nextInt(5, 11)
                            val b = rng.nextInt(2, a)
                            val ans = a * a - b * b
                            MathQuestion(
                                id = id,
                                categoryId = "squares_cubes",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Subtract the square numbers",
                                expression = "${a}² − ${b}² = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "${a}² = ${a * a} and ${b}² = ${b * b}, difference = $ans."
                            )
                        } else {
                            val root = rng.nextInt(3, 12)
                            val sq = root * root
                            val b = rng.nextInt(2, 8)
                            val ans = root + b * b
                            MathQuestion(
                                id = id,
                                categoryId = "squares_cubes",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Find the square root, then add the square",
                                expression = "√$sq + ${b}² = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "√$sq = $root and ${b}² = ${b * b}, so $root + ${b * b} = $ans."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val a = rng.nextInt(3, 10)
                            val b = listOf(2, 3, 4)[rng.nextInt(3)]
                            val ans = a * a + b * b * b
                            MathQuestion(
                                id = id,
                                categoryId = "squares_cubes",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                prompt = "Solve using squares and cubes",
                                expression = "${a}² + ${b}³ = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "${a}² = ${a * a} and ${b}³ = ${b * b * b}, total = $ans."
                            )
                        } else {
                            val b = listOf(3, 4, 5)[rng.nextInt(3)]
                            val cube = b * b * b
                            val maxA = when (b) { 3 -> 5; 4 -> 7; else -> 10 }
                            val a = rng.nextInt(2, maxA + 1)
                            val ans = cube - a * a
                            MathQuestion(
                                id = id,
                                categoryId = "squares_cubes",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.90, targetScale),
                                prompt = "Subtract the square from the cube",
                                expression = "${b}³ − ${a}² = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "${b}³ = $cube and ${a}² = ${a * a}, so $cube − ${a * a} = $ans."
                            )
                        }
                    }
                }
            }
        }
    }

    // 8. ORDER OF OPERATIONS (BIDMAS)
    fun generateBidmasOrder(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val a = rng.nextInt(2, 6)
                        val b = rng.nextInt(2, 6)
                        val c = rng.nextInt(2, 6)
                        val ans = (a + b) * c
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 1,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Solve the brackets first!",
                            expression = "($a + $b) × $c = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "First ($a + $b) = ${a + b}, then ${a + b} × $c = $ans."
                        )
                    }
                    1 -> {
                        val a = rng.nextInt(6, 13)
                        val b = rng.nextInt(2, a - 1)
                        val c = rng.nextInt(2, 7)
                        val ans = (a - b) * c
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 1,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Solve the brackets first!",
                            expression = "($a − $b) × $c = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "First ($a − $b) = ${a - b}, then ${a - b} × $c = $ans."
                        )
                    }
                    else -> {
                        val a = rng.nextInt(4, 10)
                        val b = rng.nextInt(3, 10)
                        val c = rng.nextInt(3, 8)
                        val ans = c * (a + b)
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 1,
                            relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                            prompt = "Solve the brackets first!",
                            expression = "$c × ($a + $b) = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "First ($a + $b) = ${a + b}, then $c × ${a + b} = $ans."
                        )
                    }
                }
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val b = DifficultyPhasing.phasedInt(2, 8, targetScale, rng)
                val c = DifficultyPhasing.phasedInt(2, 8, targetScale, rng)
                val prod = b * c
                when (tier) {
                    0 -> {
                        val a = rng.nextInt(3, 14)
                        val ans = prod + a
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Remember BIDMAS: multiply before adding!",
                            expression = "$b × $c + $a = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Multiply first: $b × $c = $prod, then add $a to get $ans."
                        )
                    }
                    1 -> {
                        val a = rng.nextInt(3, 18)
                        val ans = a + prod
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Remember BIDMAS: multiply before adding!",
                            expression = "$a + $b × $c = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Multiply first: $b × $c = $prod, then add $a to get $ans."
                        )
                    }
                    else -> {
                        val start = prod + rng.nextInt(2, 22)
                        val ans = start - prod
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Remember BIDMAS: multiply before subtracting!",
                            expression = "$start − $b × $c = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Multiply first: $b × $c = $prod, then $start − $prod = $ans."
                        )
                    }
                }
            }
            3 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val d = DifficultyPhasing.phasedInt(2, 8, targetScale, rng)
                val q = DifficultyPhasing.phasedInt(2, 10, targetScale, rng)
                val n = d * q
                val extra = rng.nextInt(3, 18)
                when (tier) {
                    0 -> {
                        val res = q + extra
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Divide before adding!",
                            expression = "$n ÷ $d + $extra = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = res.toString(),
                            explanation = "$n ÷ $d = $q, then $q + $extra = $res."
                        )
                    }
                    1 -> {
                        val res = extra + q
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Divide before adding!",
                            expression = "$extra + $n ÷ $d = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = res.toString(),
                            explanation = "$n ÷ $d = $q, then $extra + $q = $res."
                        )
                    }
                    else -> {
                        val start = q + rng.nextInt(4, 20)
                        val res = start - q
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Divide before subtracting!",
                            expression = "$start − $n ÷ $d = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = res.toString(),
                            explanation = "$n ÷ $d = $q, then $start − $q = $res."
                        )
                    }
                }
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val a = rng.nextInt(6, 14)
                        val b = rng.nextInt(2, a - 2)
                        val c = rng.nextInt(2, 6)
                        val d = rng.nextInt(2, 10)
                        val ans = (a - b) * c + d
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "Use BIDMAS to solve carefully",
                            expression = "($a − $b) × $c + $d = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "($a − $b) = ${a - b}; × $c = ${(a - b) * c}; + $d = $ans."
                        )
                    }
                    1 -> {
                        val d = rng.nextInt(2, 7)
                        val q = rng.nextInt(3, 10)
                        val sum = d * q
                        val a = rng.nextInt(2, sum - 1)
                        val b = sum - a
                        val c = rng.nextInt(2, 12)
                        val ans = q + c
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                            prompt = "Use BIDMAS: brackets, then divide, then add",
                            expression = "($a + $b) ÷ $d + $c = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "($a + $b) = $sum; $sum ÷ $d = $q; $q + $c = $ans."
                        )
                    }
                    else -> {
                        val a = rng.nextInt(2, 8)
                        val b = rng.nextInt(2, 7)
                        val c = rng.nextInt(6, 13)
                        val d = rng.nextInt(2, c - 1)
                        val ans = (a + b) * (c - d)
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Solve both brackets first, then multiply!",
                            expression = "($a + $b) × ($c − $d) = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "($a + $b) = ${a + b} and ($c − $d) = ${c - d}, so ${a + b} × ${c - d} = $ans."
                        )
                    }
                }
            }
            else -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val a = rng.nextInt(2, 5)
                        val b = rng.nextInt(2, 5)
                        val sq = (a + b) * (a + b)
                        val sub = rng.nextInt(3, (sq - 2).coerceAtMost(18))
                        val ans = sq - sub
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "Order: Brackets, then Powers (²), then Subtract",
                            expression = "($a + $b)² − $sub = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "($a + $b) = ${a + b}; ${a + b}² = $sq; $sq − $sub = $ans."
                        )
                    }
                    1 -> {
                        val base = rng.nextInt(2, 6)
                        val mult = rng.nextInt(2, 6)
                        val add = rng.nextInt(3, 15)
                        val ans = add + base * base * mult
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                            prompt = "Order: Powers (²), then Multiply, then Add",
                            expression = "$add + ${base}² × $mult = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${base}² = ${base * base}; × $mult = ${base * base * mult}; + $add = $ans."
                        )
                    }
                    else -> {
                        val base = rng.nextInt(3, 7)
                        val mult = rng.nextInt(2, 5)
                        val prod = base * base * mult
                        val sub = rng.nextInt(3, (prod - 2).coerceAtMost(24))
                        val ans = prod - sub
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                            prompt = "Order: Powers (²), then Multiply, then Subtract",
                            expression = "${base}² × $mult − $sub = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${base}² = ${base * base}; × $mult = $prod; − $sub = $ans."
                        )
                    }
                }
            }
        }
    }

    // 9. VOLUME OF CUBOIDS
    fun generateVolumeCuboids(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val l = DifficultyPhasing.phasedInt(2, 5, targetScale, rng, minSpan = 2)
                val w = DifficultyPhasing.phasedInt(1, 4, targetScale, rng, minSpan = 2)
                val vol = l * w
                val fraction = ((vol - 2).coerceAtLeast(0) / 18.0).coerceIn(0.10, 0.95)
                MathQuestion(
                    id = id,
                    categoryId = "volume_cuboids",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Each small cube is 1 cm³. What is the volume?",
                    visual = QuestionVisual.CuboidVolumeDiagram(l, w, 1, showUnitCubes = true),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vol.toString(),
                    unitSuffix = "cm³",
                    explanation = "$l × $w = $vol cubes, so the volume is $vol cm³."
                )
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (l, w, h) = when (tier) {
                    0 -> Triple(rng.nextInt(2, 4), rng.nextInt(2, 4), 2)
                    1 -> Triple(rng.nextInt(3, 6), rng.nextInt(2, 5), 2)
                    else -> Triple(rng.nextInt(3, 6), rng.nextInt(2, 5), 3)
                }
                val vol = l * w * h
                val layerPhrase = if (h == 2) "both layers" else "all $h layers"
                val fraction = when (tier) { 0 -> 0.22; 1 -> 0.54; else -> 0.86 }
                MathQuestion(
                    id = id,
                    categoryId = "volume_cuboids",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Count all the 1 cm³ unit cubes",
                    focusText = "Include $layerPhrase",
                    visual = QuestionVisual.CuboidVolumeDiagram(l, w, h, showUnitCubes = true),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vol.toString(),
                    unitSuffix = "cm³",
                    explanation = "Each layer has ${l * w} cubes × $h layers = $vol cm³."
                )
            }
            3 -> {
                val l = DifficultyPhasing.phasedInt(3, 9, targetScale, rng)
                val w = DifficultyPhasing.phasedInt(2, 6, targetScale, rng)
                val h = DifficultyPhasing.phasedInt(2, 6, targetScale, rng)
                val vol = l * w * h
                val fraction = ((l + w + h - 7).coerceAtLeast(0) / 14.0).coerceIn(0.12, 0.95)
                MathQuestion(
                    id = id,
                    categoryId = "volume_cuboids",
                    level = 3,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Calculate the volume of this cuboid (L × W × H)",
                    visual = QuestionVisual.CuboidVolumeDiagram(l, w, h, showUnitCubes = false),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vol.toString(),
                    unitSuffix = "cm³",
                    explanation = "$l × $w × $h = $vol cm³."
                )
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val boxes = listOf("gift box", "fish tank", "storage crate", "wooden brick", "lunchbox")
                when (tier) {
                    0 -> {
                        val side = listOf(2, 3, 4, 10)[rng.nextInt(4)]
                        val vol = side * side * side
                        MathQuestion(
                            id = id,
                            categoryId = "volume_cuboids",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "Find the volume of this cube",
                            visual = QuestionVisual.CuboidVolumeDiagram(side, side, side, showUnitCubes = false),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = vol.toString(),
                            unitSuffix = "cm³",
                            explanation = "$side × $side × $side = $vol cm³."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val side = listOf(3, 4, 5, 6, 10)[rng.nextInt(5)]
                            val vol = side * side * side
                            MathQuestion(
                                id = id,
                                categoryId = "volume_cuboids",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                prompt = "Find the volume of this cube",
                                visual = QuestionVisual.CuboidVolumeDiagram(side, side, side, showUnitCubes = false),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = vol.toString(),
                                unitSuffix = "cm³",
                                explanation = "$side × $side × $side = $vol cm³."
                            )
                        } else {
                            val l = rng.nextInt(4, 9)
                            val w = rng.nextInt(2, 6)
                            val h = rng.nextInt(2, 6)
                            val vol = l * w * h
                            val box = boxes[rng.nextInt(boxes.size)]
                            MathQuestion(
                                id = id,
                                categoryId = "volume_cuboids",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Find the volume of the cuboid",
                                focusText = "A cuboid $box is $l cm long, $w cm wide, and $h cm tall.",
                                visual = QuestionVisual.CuboidVolumeDiagram(l, w, h, showUnitCubes = false),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = vol.toString(),
                                unitSuffix = "cm³",
                                explanation = "Volume = $l × $w × $h = $vol cm³."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextFloat() < 0.55f) {
                            val side = rng.nextInt(2, 6)
                            val vol = side * side * side
                            MathQuestion(
                                id = id,
                                categoryId = "volume_cuboids",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Find the edge length of the cube",
                                focusText = "A cube has a volume of $vol cm³. How long is each edge?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = side.toString(),
                                unitSuffix = "cm",
                                explanation = "$side × $side × $side = $vol cm³, so each edge is $side cm."
                            )
                        } else {
                            val l = rng.nextInt(6, 11)
                            val w = rng.nextInt(4, 8)
                            val h = rng.nextInt(3, 7)
                            val vol = l * w * h
                            val box = boxes[rng.nextInt(boxes.size)]
                            MathQuestion(
                                id = id,
                                categoryId = "volume_cuboids",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.82, targetScale),
                                prompt = "Find the volume of the cuboid",
                                focusText = "A cuboid $box is $l cm long, $w cm wide, and $h cm tall.",
                                visual = QuestionVisual.CuboidVolumeDiagram(l, w, h, showUnitCubes = false),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = vol.toString(),
                                unitSuffix = "cm³",
                                explanation = "Volume = $l × $w × $h = $vol cm³."
                            )
                        }
                    }
                }
            }
            else -> {
                val l = DifficultyPhasing.phasedInt(3, 10, targetScale, rng)
                val w = DifficultyPhasing.phasedInt(2, 6, targetScale, rng)
                val h = DifficultyPhasing.phasedInt(2, 7, targetScale, rng)
                val vol = l * w * h
                val fraction = ((l + w + h - 7).coerceAtLeast(0) / 16.0).coerceIn(0.14, 0.95)
                MathQuestion(
                    id = id,
                    categoryId = "volume_cuboids",
                    level = 5,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Find the missing height of this cuboid",
                    focusText = "Total volume = $vol cm³",
                    visual = QuestionVisual.CuboidVolumeDiagram(l, w, h, showUnitCubes = false, hideHeightLabel = true),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = h.toString(),
                    unitSuffix = "cm",
                    explanation = "Base area = $l × $w = ${l * w} cm². Height = $vol ÷ ${l * w} = $h cm."
                )
            }
        }
    }

    // 10. ANGLES, TRIANGLES & CIRCLES
    fun generateAnglesTrianglesCircles(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        if (rng.nextFloat() < 0.45f) {
                            val vocab = listOf(
                                Triple(
                                    "What is the exact middle point inside a circle called?",
                                    "Centre",
                                    "Every point on the circle is the same distance from the centre."
                                ),
                                Triple(
                                    "What do we call a straight line from the exact centre of a circle to its outer edge?",
                                    "Radius",
                                    "The radius goes from the centre to the edge — half of the diameter."
                                ),
                                Triple(
                                    "What do we call a straight line passing through the centre from one edge of a circle to the opposite edge?",
                                    "Diameter",
                                    "The diameter goes right across a circle through its centre."
                                ),
                                Triple(
                                    "What is the name for the distance all the way around the outside edge of a circle?",
                                    "Circumference",
                                    "The circumference is the perimeter (outside edge) of a circle."
                                )
                            )
                            val (clue, correct, exp) = vocab[rng.nextInt(vocab.size)]
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                                prompt = "Identify the part of the circle",
                                focusText = clue,
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = listOf("Radius", "Diameter", "Circumference", "Centre").shuffled(rng),
                                explanation = exp
                            )
                        } else {
                            val r = rng.nextInt(2, 11)
                            val d = r * 2
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.26, targetScale),
                                prompt = "Find the diameter of this circle",
                                visual = QuestionVisual.CircleMeasureDiagram(showDiameter = false, valueCm = r),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = d.toString(),
                                unitSuffix = "cm",
                                explanation = "Diameter is double the radius: $r × 2 = $d cm."
                            )
                        }
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val r = rng.nextInt(8, 19)
                            val d = r * 2
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Find the diameter of this circle",
                                visual = QuestionVisual.CircleMeasureDiagram(showDiameter = false, valueCm = r),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = d.toString(),
                                unitSuffix = "cm",
                                explanation = "Diameter is double the radius: $r × 2 = $d cm."
                            )
                        } else {
                            val r = rng.nextInt(4, 14)
                            val d = r * 2
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Find the radius of this circle",
                                visual = QuestionVisual.CircleMeasureDiagram(showDiameter = true, valueCm = d),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = r.toString(),
                                unitSuffix = "cm",
                                explanation = "Radius is half the diameter: $d ÷ 2 = $r cm."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextFloat() < 0.65f) {
                            val r = rng.nextInt(13, 29)
                            val d = r * 2
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Find the radius of this circle",
                                visual = QuestionVisual.CircleMeasureDiagram(showDiameter = true, valueCm = d),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = r.toString(),
                                unitSuffix = "cm",
                                explanation = "Radius is half the diameter: $d ÷ 2 = $r cm."
                            )
                        } else {
                            val r = rng.nextInt(15, 29)
                            val d = r * 2
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.82, targetScale),
                                prompt = "Find the diameter of this circle",
                                visual = QuestionVisual.CircleMeasureDiagram(showDiameter = false, valueCm = r),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = d.toString(),
                                unitSuffix = "cm",
                                explanation = "Diameter is double the radius: $r × 2 = $d cm."
                            )
                        }
                    }
                }
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (known, fraction) = when (tier) {
                    0 -> (rng.nextInt(3, 16) * 10) to 0.24 // Clean multiples of 10°
                    1 -> {
                        val cands = (25..155 step 5).filter { it % 10 != 0 }
                        cands[rng.nextInt(cands.size)] to 0.56 // Multiples of 5°
                    }
                    else -> {
                        val cands = (22..158).filter { it % 5 != 0 }
                        cands[rng.nextInt(cands.size)] to 0.88 // Arbitrary non-round angles
                    }
                }
                val missing = 180 - known
                MathQuestion(
                    id = id,
                    categoryId = "angles_triangles_circles",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Angles on a straight line add up to 180°. Find the missing angle!",
                    visual = QuestionVisual.AngleDiagram(degrees = known, showStraightLineCompanion = true),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    unitSuffix = "°",
                    explanation = "180° − ${known}° = ${missing}°."
                )
            }
            3 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        // Vertically opposite angles (equal!) — direct visual/conceptual rule
                        val known = rng.nextInt(3, 15) * 10 // 30..140
                        MathQuestion(
                            id = id,
                            categoryId = "angles_triangles_circles",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "Find the vertically opposite angle",
                            focusText = "Two straight lines cross like an X.",
                            expression = "Opposite of ${known}° = ?",
                            visual = QuestionVisual.AngleDiagram(degrees = known, showCrossingLines = true),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = known.toString(),
                            unitSuffix = "°",
                            explanation = "Vertically opposite angles are always equal, so it is ${known}°."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            // Neighbouring angle on crossing lines (180 - known)
                            val known = rng.nextInt(6, 30) * 5 // 30..145
                            val ans = 180 - known
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 3,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Find the neighbouring angle on a straight line",
                                focusText = "Two straight lines cross like an X. Find the neighbouring angle.",
                                expression = "180° − ${known}° = ?",
                                visual = QuestionVisual.AngleDiagram(degrees = known, showCrossingLines = true),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                unitSuffix = "°",
                                explanation = "Neighbouring angles on a straight line add up to 180°: 180° − ${known}° = ${ans}°."
                            )
                        } else {
                            // 3 angles around a point with multiples of 10
                            val a = rng.nextInt(6, 16) * 10 // 60..150
                            val b = rng.nextInt(6, 15) * 10 // 60..140
                            val missing = 360 - a - b
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 3,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Angles around a full point add up to 360°",
                                focusText = "Find the 3rd angle around the point",
                                expression = "${a}° + ${b}° + ? = 360°",
                                visual = QuestionVisual.AngleDiagram(degrees = a, showFullTurnPoint = true),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = missing.toString(),
                                unitSuffix = "°",
                                explanation = "${a}° + ${b}° = ${a + b}°, and 360° − ${a + b}° = ${missing}°."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextFloat() < 0.60f) {
                            // 4 angles around a point
                            val a = rng.nextInt(6, 12) * 10 // 60..110
                            val b = rng.nextInt(6, 11) * 10 // 60..100
                            val c = rng.nextInt(5, 10) * 10 // 50..90
                            val missing = 360 - a - b - c
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 3,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Angles around a full point add up to 360°",
                                focusText = "Find the 4th angle around the point",
                                expression = "${a}° + ${b}° + ${c}° + ? = 360°",
                                visual = QuestionVisual.AngleDiagram(degrees = a, showFullTurnPoint = true),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = missing.toString(),
                                unitSuffix = "°",
                                explanation = "${a}° + ${b}° + ${c}° = ${a + b + c}°, and 360° − ${a + b + c}° = ${missing}°."
                            )
                        } else {
                            // 3 angles around a point with multiples of 5 (ending in 5)
                            val a = rng.nextInt(6, 15) * 10 + 5 // 65..145
                            val b = rng.nextInt(6, 14) * 10 + 5 // 65..135
                            val missing = 360 - a - b
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 3,
                                relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                prompt = "Angles around a full point add up to 360°",
                                focusText = "Find the 3rd angle around the point",
                                expression = "${a}° + ${b}° + ? = 360°",
                                visual = QuestionVisual.AngleDiagram(degrees = a, showFullTurnPoint = true),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = missing.toString(),
                                unitSuffix = "°",
                                explanation = "${a}° + ${b}° = ${a + b}°, and 360° − ${a + b}° = ${missing}°."
                            )
                        }
                    }
                }
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        if (rng.nextBoolean()) {
                            // Right-angled triangle with clean multiple of 10
                            val b = rng.nextInt(2, 8) * 10 // 20..70
                            val c = 90 - b
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                                prompt = "Find the missing angle in the right-angled triangle",
                                visual = QuestionVisual.TriangleAnglesDiagram(angleA = 90, angleB = b),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = c.toString(),
                                unitSuffix = "°",
                                explanation = "90° + ${b}° = ${90 + b}°, so 180° − ${90 + b}° = ${c}°."
                            )
                        } else {
                            // General triangle with clean multiples of 10
                            val a = rng.nextInt(3, 9) * 10 // 30..80
                            val b = rng.nextInt(3, 8) * 10 // 30..70
                            val c = 180 - a - b
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.28, targetScale),
                                prompt = "Angles inside a triangle always total 180°. Find the missing angle!",
                                visual = QuestionVisual.TriangleAnglesDiagram(angleA = a, angleB = b),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = c.toString(),
                                unitSuffix = "°",
                                explanation = "${a}° + ${b}° = ${a + b}°, so 180° − ${a + b}° = ${c}°."
                            )
                        }
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            // General triangle with multiples of 5
                            val a = rng.nextInt(6, 18) * 5 // 30..85
                            val b = rng.nextInt(6, 15) * 5 // 30..70
                            val c = 180 - a - b
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Angles inside a triangle always total 180°. Find the missing angle!",
                                visual = QuestionVisual.TriangleAnglesDiagram(angleA = a, angleB = b),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = c.toString(),
                                unitSuffix = "°",
                                explanation = "${a}° + ${b}° = ${a + b}°, so 180° − ${a + b}° = ${c}°."
                            )
                        } else {
                            // Isosceles triangle given two equal base angles -> find top
                            val base = rng.nextInt(7, 17) * 5 // 35..80
                            val top = 180 - 2 * base
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.60, targetScale),
                                prompt = "Find the missing angle in the isosceles triangle",
                                visual = QuestionVisual.TriangleAnglesDiagram(angleA = base, angleB = base),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = top.toString(),
                                unitSuffix = "°",
                                explanation = "${base}° + ${base}° = ${2 * base}°, so 180° − ${2 * base}° = ${top}°."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextFloat() < 0.65f) {
                            // Isosceles triangle: given top angle, find EACH equal base angle
                            val top = rng.nextInt(2, 13) * 10 // 20..120 even so (180-top)/2 is exact
                            val base = (180 - top) / 2
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.90, targetScale),
                                prompt = "Find the base angle of the isosceles triangle",
                                focusText = "Top angle = ${top}°. The two base angles are equal. What is EACH base angle?",
                                expression = "(180° − ${top}°) ÷ 2 = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = base.toString(),
                                unitSuffix = "°",
                                explanation = "180° − ${top}° = ${180 - top}°, split equally into 2 gives ${base}° each."
                            )
                        } else {
                            // Non-round general triangle angles
                            val a = rng.nextInt(32, 86)
                            val b = rng.nextInt(32, 74)
                            val c = 180 - a - b
                            MathQuestion(
                                id = id,
                                categoryId = "angles_triangles_circles",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                prompt = "Angles inside a triangle always total 180°. Find the missing angle!",
                                visual = QuestionVisual.TriangleAnglesDiagram(angleA = a, angleB = b),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = c.toString(),
                                unitSuffix = "°",
                                explanation = "${a}° + ${b}° = ${a + b}°, so 180° − ${a + b}° = ${c}°."
                            )
                        }
                    }
                }
            }
            else -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        // Two right angles + clean multiple of 10
                        val a = rng.nextInt(5, 15) * 10 // 50..140
                        val d = 180 - a
                        MathQuestion(
                            id = id,
                            categoryId = "angles_triangles_circles",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "Find the missing angle in the quadrilateral",
                            focusText = "Two angles are right angles (90° each). Find the 4th angle.",
                            expression = "90° + 90° + ${a}° + ? = 360°",
                            visual = QuestionVisual.QuadAnglesDiagram(listOf(90, 90, a)),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = d.toString(),
                            unitSuffix = "°",
                            explanation = "90° + 90° + ${a}° = ${180 + a}°, so 360° − ${180 + a}° = ${d}°."
                        )
                    }
                    1 -> {
                        // Three clean multiples of 10
                        val a = rng.nextInt(6, 12) * 10 // 60..110
                        val b = rng.nextInt(7, 11) * 10 // 70..100
                        val c = rng.nextInt(6, 10) * 10 // 60..90
                        val d = 360 - a - b - c
                        MathQuestion(
                            id = id,
                            categoryId = "angles_triangles_circles",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                            prompt = "Angles in a quadrilateral total 360°",
                            focusText = "Find the 4th angle",
                            expression = "${a}° + ${b}° + ${c}° + ? = 360°",
                            visual = QuestionVisual.QuadAnglesDiagram(listOf(a, b, c)),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = d.toString(),
                            unitSuffix = "°",
                            explanation = "${a}° + ${b}° + ${c}° = ${a + b + c}°, so 360° − ${a + b + c}° = ${d}°."
                        )
                    }
                    else -> {
                        // Three multiples of 5 (ending in 5) or non-round angles
                        val a = rng.nextInt(6, 11) * 10 + 5 // 65..105
                        val b = rng.nextInt(7, 11) * 10 + 5 // 75..105
                        val c = rng.nextInt(5, 10) * 10 + rng.nextInt(2, 9) // 52..98
                        val d = 360 - a - b - c
                        MathQuestion(
                            id = id,
                            categoryId = "angles_triangles_circles",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                            prompt = "Angles in a quadrilateral total 360°",
                            focusText = "Find the 4th angle",
                            expression = "${a}° + ${b}° + ${c}° + ? = 360°",
                            visual = QuestionVisual.QuadAnglesDiagram(listOf(a, b, c)),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = d.toString(),
                            unitSuffix = "°",
                            explanation = "${a}° + ${b}° + ${c}° = ${a + b + c}°, so 360° − ${a + b + c}° = ${d}°."
                        )
                    }
                }
            }
        }
    }

    // 11. TIMETABLES, LINE GRAPHS & PIE CHARTS
    fun generateTimetablesGraphs(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val routes = listOf(
            Triple("Village Bus Timetable", listOf("Bus A", "Bus B"), listOf("Town", "Park", "School", "Station")),
            Triple("Coastal Train Timetable", listOf("Train 1", "Train 2"), listOf("Harbour", "Cliff", "Pier", "Bay")),
            Triple("City Tram Timetable", listOf("Tram A", "Tram B"), listOf("Market", "Museum", "Bridge", "Zoo"))
        )
        return when (level) {
            1 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (title, vehicles, stops) = routes[rng.nextInt(routes.size)]
                val startH = rng.nextInt(7, 16)
                val startM = when (tier) {
                    0 -> listOf(0, 10, 15)[rng.nextInt(3)]
                    1 -> listOf(5, 15, 20, 25)[rng.nextInt(4)]
                    else -> listOf(30, 35, 40, 45)[rng.nextInt(4)]
                }
                val gapB = listOf(25, 30, 35)[rng.nextInt(3)]
                val l1 = rng.nextInt(8, 15)
                val l2 = rng.nextInt(10, 17)
                val l3 = rng.nextInt(10, 18)
                val offsets = listOf(0, l1, l1 + l2, l1 + l2 + l3)
                val rows = stops.indices.map { i ->
                    listOf(
                        stops[i],
                        formatHm(startH, startM + offsets[i]),
                        formatHm(startH, startM + gapB + offsets[i])
                    )
                }
                val rowIdx = when (tier) {
                    0 -> rng.nextInt(0, 2)
                    1 -> rng.nextInt(1, 3)
                    else -> rng.nextInt(2, 4)
                }
                val colIdx = when (tier) {
                    0 -> 1
                    1 -> rng.nextInt(1, 3)
                    else -> 2
                }
                val vehicleName = vehicles[colIdx - 1]
                val correct = rows[rowIdx][colIdx]
                val distractors = rows.flatMap { it.drop(1) }.filter { it != correct }.distinct().shuffled(rng).take(3)
                val fraction = when (tier) { 0 -> 0.22; 1 -> 0.54; else -> 0.84 }
                MathQuestion(
                    id = id,
                    categoryId = "timetables_graphs",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Read the timetable",
                    focusText = "What time does $vehicleName reach ${stops[rowIdx]}?",
                    visual = QuestionVisual.TimetableDiagram(title, listOf("Stop", vehicles[0], vehicles[1]), rows),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (distractors + correct).shuffled(rng),
                    explanation = "Look across the ${stops[rowIdx]} row under $vehicleName: $correct."
                )
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (title, vehicles, stops) = routes[rng.nextInt(routes.size)]
                val startH = rng.nextInt(8, 16)
                val startM = when (tier) {
                    0 -> listOf(0, 5, 10)[rng.nextInt(3)]
                    1 -> if (rng.nextBoolean()) listOf(0, 5, 10)[rng.nextInt(3)] else listOf(40, 45, 50)[rng.nextInt(3)]
                    else -> listOf(35, 40, 45, 50)[rng.nextInt(4)]
                }
                val legPool = if (tier == 0) listOf(10, 15, 20) else listOf(9, 11, 12, 14, 15, 17, 18)
                val leg1 = legPool[rng.nextInt(legPool.size)]
                val leg2 = legPool[rng.nextInt(legPool.size)]
                val leg3 = legPool[rng.nextInt(legPool.size)]
                val mins = listOf(0, leg1, leg1 + leg2, leg1 + leg2 + leg3)
                val rows = stops.indices.map { i ->
                    listOf(
                        stops[i],
                        formatHm(startH, startM + mins[i]),
                        formatHm(startH + 1, startM + mins[i])
                    )
                }
                val colIdx = rng.nextInt(1, 3)
                val vehicleName = vehicles[colIdx - 1]
                val (fromIdx, toIdx) = when (tier) {
                    0 -> {
                        val f = rng.nextInt(0, 3)
                        f to (f + 1)
                    }
                    1 -> {
                        val f = rng.nextInt(0, 2)
                        f to (f + 2)
                    }
                    else -> {
                        val f = rng.nextInt(0, 2)
                        val t = if (f == 0) rng.nextInt(2, 4) else 3
                        f to t
                    }
                }
                val diff = mins[toIdx] - mins[fromIdx]
                val fraction = when (tier) { 0 -> 0.24; 1 -> 0.56; else -> 0.88 }
                MathQuestion(
                    id = id,
                    categoryId = "timetables_graphs",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Calculate the journey time",
                    focusText = "How many minutes does $vehicleName take from ${stops[fromIdx]} to ${stops[toIdx]}?",
                    visual = QuestionVisual.TimetableDiagram(title, listOf("Stop", vehicles[0], vehicles[1]), rows),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = diff.toString(),
                    unitSuffix = "mins",
                    explanation = "From ${rows[fromIdx][colIdx]} to ${rows[toIdx][colIdx]} is $diff minutes."
                )
            }
            3 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val themes = listOf(
                    Triple("Daytime Temperature (°C)", listOf("9am", "11am", "1pm", "3pm", "5pm"), "°C"),
                    Triple("Rainfall Collected (mm)", listOf("Mon", "Tue", "Wed", "Thu", "Fri"), "mm"),
                    Triple("Pond Frogs Spotted", listOf("Apr", "May", "Jun", "Jul", "Aug"), "frogs")
                )
                val (title, xLabels, unit) = themes[rng.nextInt(themes.size)]
                val (maxY, stepY, vals, fraction) = when (tier) {
                    0 -> {
                        // On-grid even values with step 2
                        val v = List(5) { rng.nextInt(1, 7) * 2 }
                        Quad(12, 2, v, 0.22)
                    }
                    1 -> {
                        // Odd values halfway between step-2 grid lines
                        val v = List(5) { rng.nextInt(1, 6) * 2 + 1 }
                        Quad(12, 2, v, 0.56)
                    }
                    else -> {
                        // Halfway between step-4 grid lines (2, 6, 10, 14, 18)
                        val v = List(5) { rng.nextInt(1, 5) * 4 + 2 }
                        Quad(20, 4, v, 0.86)
                    }
                }
                val targetIdx = rng.nextInt(xLabels.size)
                val ans = vals[targetIdx]
                val questionPrompt = when (unit) {
                    "°C" -> "What was the temperature (°C) at ${xLabels[targetIdx]}?"
                    "mm" -> "How many mm of rain fell on ${xLabels[targetIdx]}?"
                    else -> "How many frogs were spotted in ${xLabels[targetIdx]}?"
                }
                MathQuestion(
                    id = id,
                    categoryId = "timetables_graphs",
                    level = 3,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Read the line graph",
                    focusText = questionPrompt,
                    visual = QuestionVisual.LineGraphDiagram(title, xLabels, vals, maxY = maxY, stepY = stepY),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    unitSuffix = unit,
                    explanation = "Reading up from ${xLabels[targetIdx]} hits $ans $unit."
                )
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val themes = listOf(
                    Triple("Plant Height (cm)", listOf("Mon", "Tue", "Wed", "Thu", "Fri"), "cm"),
                    Triple("Snow Depth (cm)", listOf("8am", "10am", "12pm", "2pm", "4pm"), "cm"),
                    Triple("Distance Walked (km)", listOf("Day 1", "Day 2", "Day 3", "Day 4", "Day 5"), "km")
                )
                val (title, xLabels, unit) = themes[rng.nextInt(themes.size)]
                val (vals, i1, i2, fraction) = when (tier) {
                    0 -> {
                        // On-grid multiples of 4, strictly increasing, adjacent days
                        val series = listOf(
                            listOf(4, 8, 12, 16, 20),
                            listOf(4, 8, 12, 16, 24),
                            listOf(4, 8, 12, 20, 24),
                            listOf(4, 8, 16, 20, 24),
                            listOf(4, 12, 16, 20, 24),
                            listOf(0, 4, 8, 16, 20),
                            listOf(0, 4, 12, 16, 24)
                        )[rng.nextInt(7)]
                        val s = rng.nextInt(0, 4)
                        Quad(series, s, s + 1, 0.24)
                    }
                    1 -> {
                        // Strictly increasing in steps of 2 or 4, staying within 0..24
                        val v0 = listOf(2, 4, 6)[rng.nextInt(3)]
                        val v1 = v0 + listOf(2, 4)[rng.nextInt(2)]
                        val v2 = v1 + listOf(2, 4)[rng.nextInt(2)]
                        val v3 = v2 + listOf(2, 4)[rng.nextInt(2)]
                        val v4 = (v3 + listOf(2, 4)[rng.nextInt(2)]).coerceAtMost(24).let { if (it <= v3) v3 + 2 else it }
                        val s = rng.nextInt(0, 3)
                        Quad(listOf(v0, v1, v2, v3, v4), s, (s + 2).coerceAtMost(4), 0.56)
                    }
                    else -> {
                        // Strictly increasing off-grid even values (2, 6, 10, 14, 18, 22) across wider spans
                        val series = listOf(
                            listOf(2, 6, 10, 14, 22),
                            listOf(2, 6, 10, 18, 22),
                            listOf(2, 6, 14, 18, 22),
                            listOf(2, 10, 14, 18, 22),
                            listOf(2, 6, 10, 14, 18),
                            listOf(6, 10, 14, 18, 22)
                        )[rng.nextInt(6)]
                        val s = rng.nextInt(0, 2)
                        val e = rng.nextInt(s + 2, 5)
                        Quad(series, s, e, 0.86)
                    }
                }
                val diff = vals[i2] - vals[i1]
                val actionPrompt = when (title) {
                    "Plant Height (cm)" -> "How many cm did the bean plant grow from ${xLabels[i1]} to ${xLabels[i2]}?"
                    "Snow Depth (cm)" -> "How many cm deeper did the snow get from ${xLabels[i1]} to ${xLabels[i2]}?"
                    else -> "How many more km were walked between ${xLabels[i1]} and ${xLabels[i2]}?"
                }
                MathQuestion(
                    id = id,
                    categoryId = "timetables_graphs",
                    level = 4,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Find the change on the line graph",
                    focusText = actionPrompt,
                    visual = QuestionVisual.LineGraphDiagram(title, xLabels, vals, maxY = 24, stepY = 4),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = diff.toString(),
                    unitSuffix = unit,
                    explanation = "${vals[i2]} $unit − ${vals[i1]} $unit = $diff $unit."
                )
            }
            else -> {
                val pieThemes = listOf(
                    Triple("Favourite Club", "pupils", listOf("Football", "Swim", "Dance", "Art")),
                    Triple("Favourite Fruit", "children", listOf("Apple", "Banana", "Grape", "Mango")),
                    Triple("Travel to School", "pupils", listOf("Walk", "Bus", "Bike", "Car")),
                    Triple("Library Books", "books", listOf("Mystery", "Sci-Fi", "Comics", "Nature")),
                    Triple("Pet Survey", "owners", listOf("Dogs", "Cats", "Fish", "Rabbits"))
                )
                val (title, groupNoun, allLabels) = pieThemes[rng.nextInt(pieThemes.size)]
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val total = listOf(16, 20, 24, 28, 32, 36, 40, 48, 60, 80)[rng.nextInt(10)]
                        val slices = listOf(total / 2, total / 4, total / 4)
                        val labels = allLabels.take(3)
                        val targetIdx = rng.nextInt(3)
                        val ans = slices[targetIdx]
                        val fracText = if (targetIdx == 0) "1/2" else "1/4"
                        MathQuestion(
                            id = id,
                            categoryId = "timetables_graphs",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(if (targetIdx == 0) 0.20 else 0.28, targetScale),
                            prompt = "Read the pie chart",
                            focusText = "$total $groupNoun took part. How many are in ${labels[targetIdx]}?",
                            visual = QuestionVisual.PieChartDiagram("$title ($total $groupNoun)", labels, slices, showPercentLabels = false, highlightSliceIndex = targetIdx),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${labels[targetIdx]} is $fracText of $total = $ans $groupNoun."
                        )
                    }
                    1 -> {
                        when (rng.nextInt(3)) {
                            0 -> {
                                val total = listOf(18, 24, 30, 36, 45, 60, 90)[rng.nextInt(7)]
                                val slices = listOf(total / 3, total / 3, total / 3)
                                val labels = allLabels.take(3)
                                val targetIdx = rng.nextInt(3)
                                val ans = slices[targetIdx]
                                MathQuestion(
                                    id = id,
                                    categoryId = "timetables_graphs",
                                    level = 5,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                    prompt = "Read the pie chart",
                                    focusText = "Split into 3 equal thirds ($total $groupNoun total). How many chose ${labels[targetIdx]}?",
                                    visual = QuestionVisual.PieChartDiagram("$title ($total $groupNoun)", labels, slices, showPercentLabels = false, highlightSliceIndex = targetIdx),
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = ans.toString(),
                                    explanation = "Each equal slice is 1/3 of $total: $total ÷ 3 = $ans."
                                )
                            }
                            1 -> {
                                val total = listOf(16, 20, 24, 32, 40, 48, 60, 80)[rng.nextInt(8)]
                                val slices = listOf((total * 3) / 4, total / 4)
                                val labels = allLabels.take(2)
                                val ans = slices[0]
                                MathQuestion(
                                    id = id,
                                    categoryId = "timetables_graphs",
                                    level = 5,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                    prompt = "Read the pie chart",
                                    focusText = "$total $groupNoun voted. Three-quarters (3/4) chose ${labels[0]}. How many $groupNoun is that?",
                                    visual = QuestionVisual.PieChartDiagram("$title ($total $groupNoun)", labels, slices, showPercentLabels = false, highlightSliceIndex = 0),
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = ans.toString(),
                                    explanation = "1/4 of $total = ${total / 4}, so 3/4 = 3 × ${total / 4} = $ans."
                                )
                            }
                            else -> {
                                val easyAngleTasks = listOf(
                                    Triple("1/2 (50%)", 180, listOf(180, 90, 90)),
                                    Triple("1/4 (25%)", 90, listOf(90, 180, 90)),
                                    Triple("1/3", 120, listOf(120, 120, 120))
                                )
                                val (desc, deg, degSlices) = easyAngleTasks[rng.nextInt(easyAngleTasks.size)]
                                val labels = allLabels.take(degSlices.size)
                                MathQuestion(
                                    id = id,
                                    categoryId = "timetables_graphs",
                                    level = 5,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.60, targetScale),
                                    prompt = "Find the angle in the pie chart",
                                    focusText = "A full circle is 360°. How many degrees is ${labels[0]} ($desc of the chart)?",
                                    visual = QuestionVisual.PieChartDiagram("$title (360°)", labels, degSlices, showPercentLabels = false, highlightSliceIndex = 0),
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = deg.toString(),
                                    unitSuffix = "°",
                                    explanation = "$desc of 360° = ${deg}°."
                                )
                            }
                        }
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            // Percentage pie chart
                            val pctPatterns = listOf(
                                listOf(50, 25, 15, 10),
                                listOf(40, 30, 20, 10),
                                listOf(45, 25, 20, 10),
                                listOf(50, 30, 10, 10)
                            )
                            val pcts = pctPatterns[rng.nextInt(pctPatterns.size)]
                            val total = listOf(20, 40, 60, 80, 100, 120, 200)[rng.nextInt(7)]
                            val slices = pcts.map { (total * it) / 100 }
                            val targetIdx = rng.nextInt(4)
                            val ans = slices[targetIdx]
                            val pct = pcts[targetIdx]
                            MathQuestion(
                                id = id,
                                categoryId = "timetables_graphs",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Read the percentage pie chart",
                                focusText = "$total $groupNoun in total. How many are in ${allLabels[targetIdx]} ($pct%)?",
                                visual = QuestionVisual.PieChartDiagram("$title ($total $groupNoun)", allLabels, slices, showPercentLabels = true, highlightSliceIndex = targetIdx),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "$pct% of $total = $ans $groupNoun."
                            )
                        } else {
                            // Harder pie chart angles (360° circle)
                            val angleTasks = listOf(
                                Triple("3/4 (75%)", 270, listOf(270, 90)),
                                Triple("1/5 (20%)", 72, listOf(72, 144, 144)),
                                Triple("1/6", 60, listOf(60, 150, 150)),
                                Triple("1/10 (10%)", 36, listOf(36, 162, 162)),
                                Triple("1/8 (12.5%)", 45, listOf(45, 135, 180))
                            )
                            val (desc, deg, degSlices) = angleTasks[rng.nextInt(angleTasks.size)]
                            val labels = allLabels.take(degSlices.size)
                            MathQuestion(
                                id = id,
                                categoryId = "timetables_graphs",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                                prompt = "Find the angle in the pie chart",
                                focusText = "A full circle is 360°. How many degrees is ${labels[0]} ($desc of the chart)?",
                                visual = QuestionVisual.PieChartDiagram("$title (360°)", labels, degSlices, showPercentLabels = false, highlightSliceIndex = 0),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = deg.toString(),
                                unitSuffix = "°",
                                explanation = "$desc of 360° = ${deg}°."
                            )
                        }
                    }
                }
            }
        }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    // 12. MEAN (AVERAGES)
    fun generateMeanAverages(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val mean = DifficultyPhasing.phasedInt(4, 24, targetScale, rng)
                val maxDiff = minOf(8, mean - 1).coerceAtLeast(2)
                val diff = DifficultyPhasing.phasedInt(1, maxDiff, targetScale, rng, minSpan = 2)
                val a = mean - diff
                val b = mean + diff
                val frac = ((mean - 4) / 20.0 * 0.7 + diff / 8.0 * 0.3).coerceIn(0.14, 0.94)
                MathQuestion(
                    id = id,
                    categoryId = "mean_averages",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Find the mean average of these 2 numbers",
                    focusText = "Add the numbers, then divide by 2",
                    expression = "$a,  $b",
                    visual = if (a <= 14 && b <= 14) QuestionVisual.MeanBlocksDiagram(listOf(a, b)) else null,
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = mean.toString(),
                    explanation = "Add them ($a + $b = ${a + b}) and divide by 2: ${a + b} ÷ 2 = $mean."
                )
            }
            2 -> {
                val mean = DifficultyPhasing.phasedInt(4, 20, targetScale, rng)
                val maxD = minOf(6, mean - 1).coerceAtLeast(2)
                val d1 = DifficultyPhasing.phasedInt(1, maxD, targetScale, rng, minSpan = 2)
                val d2 = rng.nextInt(1, maxD + 1)
                val c = mean + d1 - d2
                val nums = listOf(mean - d1, mean + d2, c).shuffled(rng)
                val sum = nums.sum()
                val frac = ((mean - 4) / 16.0 * 0.7 + d1 / 6.0 * 0.3).coerceIn(0.14, 0.94)
                MathQuestion(
                    id = id,
                    categoryId = "mean_averages",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Find the mean of these 3 numbers",
                    focusText = "Add all 3 numbers, then divide by 3",
                    expression = nums.joinToString(",  "),
                    visual = if (nums.all { it <= 14 }) QuestionVisual.MeanBlocksDiagram(nums) else null,
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = mean.toString(),
                    explanation = "Total = $sum. Divide by 3: $sum ÷ 3 = $mean."
                )
            }
            3 -> {
                val mean = DifficultyPhasing.phasedInt(5, 22, targetScale, rng)
                val maxD = minOf(6, mean - 1).coerceAtLeast(2)
                val d1 = DifficultyPhasing.phasedInt(1, maxD, targetScale, rng, minSpan = 2)
                val d2 = rng.nextInt(1, maxD + 1)
                val nums = listOf(mean - d1, mean + d1, mean - d2, mean + d2).shuffled(rng)
                val sum = nums.sum()
                val frac = ((mean - 5) / 17.0 * 0.7 + d1 / 6.0 * 0.3).coerceIn(0.14, 0.94)
                MathQuestion(
                    id = id,
                    categoryId = "mean_averages",
                    level = 3,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Calculate the mean of these 4 scores",
                    expression = nums.joinToString(",  "),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = mean.toString(),
                    explanation = "Total = $sum. Divide by 4: $sum ÷ 4 = $mean."
                )
            }
            4 -> {
                val mean = DifficultyPhasing.phasedInt(5, 22, targetScale, rng)
                val maxD = minOf(6, mean - 1).coerceAtLeast(2)
                val d1 = DifficultyPhasing.phasedInt(1, maxD, targetScale, rng, minSpan = 2)
                val d2 = rng.nextInt(1, maxD + 1)
                val nums = listOf(mean, mean - d1, mean + d1, mean - d2, mean + d2).shuffled(rng)
                val sum = nums.sum()
                val frac = ((mean - 5) / 17.0 * 0.7 + d1 / 6.0 * 0.3).coerceIn(0.14, 0.94)
                MathQuestion(
                    id = id,
                    categoryId = "mean_averages",
                    level = 4,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Find the mean of these 5 numbers",
                    expression = nums.joinToString(",  "),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = mean.toString(),
                    explanation = "Total = $sum. Divide by 5: $sum ÷ 5 = $mean."
                )
            }
            else -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val mean = rng.nextInt(5, 12)
                        val total = mean * 3
                        val a = mean - rng.nextInt(1, minOf(4, mean))
                        val b = mean + rng.nextInt(0, 4)
                        val missing = total - a - b
                        MathQuestion(
                            id = id,
                            categoryId = "mean_averages",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "Find the missing number from the mean",
                            focusText = "The mean of $a, $b and ? is $mean. Find ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = missing.toString(),
                            explanation = "Total must be 3 × $mean = $total. $total − ($a + $b) = $missing."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val mean = rng.nextInt(12, 22)
                            val total = mean * 3
                            val a = mean - rng.nextInt(2, 7)
                            val b = mean + rng.nextInt(1, 6)
                            val missing = total - a - b
                            MathQuestion(
                                id = id,
                                categoryId = "mean_averages",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Find the missing number from the mean",
                                focusText = "The mean of $a, $b and ? is $mean. Find ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = missing.toString(),
                                explanation = "Total must be 3 × $mean = $total. $total − ($a + $b) = $missing."
                            )
                        } else {
                            val mean = rng.nextInt(6, 12)
                            val total = mean * 4
                            val a = mean - rng.nextInt(1, 4)
                            val b = mean + rng.nextInt(1, 4)
                            val c = mean + rng.nextInt(-2, 3)
                            val missing = total - a - b - c
                            MathQuestion(
                                id = id,
                                categoryId = "mean_averages",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.60, targetScale),
                                prompt = "Find the missing number from the mean",
                                focusText = "The mean of $a, $b, $c and ? is $mean. Find ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = missing.toString(),
                                explanation = "Total must be 4 × $mean = $total. $total − ($a + $b + $c) = $missing."
                            )
                        }
                    }
                    else -> {
                        val mean = rng.nextInt(11, 21)
                        val total = mean * 4
                        val a = mean - rng.nextInt(2, 6)
                        val b = mean + rng.nextInt(1, 6)
                        val c = mean + rng.nextInt(-3, 5)
                        val missing = total - a - b - c
                        MathQuestion(
                            id = id,
                            categoryId = "mean_averages",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                            prompt = "Find the missing number from the mean",
                            focusText = "The mean of $a, $b, $c and ? is $mean. Find ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = missing.toString(),
                            explanation = "Total must be 4 × $mean = $total. $total − ($a + $b + $c) = $missing."
                        )
                    }
                }
            }
        }
    }

    private fun formatHm(hour: Int, totalMinutes: Int): String {
        val h = hour + totalMinutes / 60
        val m = totalMinutes % 60
        return "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
    }
}
