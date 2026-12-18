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
                val n = rng.nextInt(2, 8) // 2..7
                val ans = n * n
                val askSide = targetScale >= 0.45 && rng.nextFloat() < 0.38f
                if (askSide) {
                    MathQuestion(
                        id = id,
                        categoryId = "squares_cubes",
                        level = 1,
                        relativeScale = (0.35 + (n - 2) * 0.08).coerceAtMost(0.78),
                        prompt = "This square grid has $ans small squares altogether. How many squares are along 1 side?",
                        visual = QuestionVisual.SquareGridDiagram(sideLength = n),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = n.toString(),
                        explanation = "$n × $n = $ans, so each side is $n squares long."
                    )
                } else {
                    MathQuestion(
                        id = id,
                        categoryId = "squares_cubes",
                        level = 1,
                        relativeScale = (0.22 + (n - 2) * 0.10).coerceAtMost(0.74),
                        prompt = "Count the squares in this ${n}×${n} grid! What is ${n}²?",
                        expression = "${n}² = ?",
                        visual = QuestionVisual.SquareGridDiagram(sideLength = n),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "${n}² means $n × $n = $ans."
                    )
                }
            }
            2 -> {
                val askIdentify = rng.nextFloat() < 0.25f
                if (askIdentify) {
                    val squares = listOf(16, 25, 36, 49, 64, 81, 100, 121, 144)
                    val nonSquares = listOf(18, 20, 24, 28, 32, 42, 48, 54, 60, 72, 80, 90, 96, 110, 125, 130)
                    val correct = squares[rng.nextInt(squares.size)]
                    val distractors = nonSquares.shuffled(rng).take(3)
                    val root = kotlin.math.sqrt(correct.toDouble()).toInt()
                    MathQuestion(
                        id = id,
                        categoryId = "squares_cubes",
                        level = 2,
                        relativeScale = 0.62,
                        prompt = "Which of these is a SQUARE number?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct.toString(),
                        choices = (distractors + correct).shuffled(rng).map { it.toString() },
                        explanation = "$correct is a square number because $root × $root = $correct."
                    )
                } else {
                    val pool = if (targetScale < 0.55) {
                        (3..12).toList()
                    } else {
                        listOf(6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 20, 30)
                    }
                    val n = pool[rng.nextInt(pool.size)]
                    val ans = n * n
                    MathQuestion(
                        id = id,
                        categoryId = "squares_cubes",
                        level = 2,
                        relativeScale = (0.40 + (n.coerceAtMost(15) - 3) * 0.04).coerceAtMost(0.90),
                        prompt = "Work out the square number",
                        expression = "${n}² = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "${n}² = $n × $n = $ans."
                    )
                }
            }
            3 -> {
                val roots = if (targetScale < 0.65) (2..12).toList() else (3..12).toList() + listOf(15, 20)
                val root = roots[rng.nextInt(roots.size)]
                val sq = root * root
                val useInversePrompt = rng.nextFloat() < 0.35f
                MathQuestion(
                    id = id,
                    categoryId = "squares_cubes",
                    level = 3,
                    relativeScale = (0.40 + root.coerceAtMost(15) * 0.032).coerceAtMost(0.90),
                    prompt = if (useInversePrompt) "Which number multiplied by itself makes $sq?"
                    else "What is the square root of $sq?",
                    expression = if (useInversePrompt) "? × ? = $sq" else "√$sq = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = root.toString(),
                    explanation = "$root × $root = $sq, so √$sq = $root."
                )
            }
            4 -> {
                val bases = listOf(1, 2, 3, 4, 5, 6, 10)
                when (rng.nextInt(10)) {
                    in 0..4 -> {
                        val base = bases[rng.nextInt(bases.size)]
                        val ans = base * base * base
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 4,
                            relativeScale = if (base in listOf(1, 2, 10)) 0.54 else 0.80,
                            prompt = "Work out this cube number!",
                            expression = "${base}³ = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${base}³ = $base × $base × $base = $ans."
                        )
                    }
                    in 5..7 -> {
                        val base = listOf(2, 3, 4, 5, 6, 10)[rng.nextInt(6)]
                        val cube = base * base * base
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 4,
                            relativeScale = 0.78,
                            prompt = "Which number cubed equals $cube?",
                            expression = "?³ = $cube",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = base.toString(),
                            explanation = "$base × $base × $base = $cube, so the number is $base."
                        )
                    }
                    else -> {
                        val cubes = listOf(8 to 2, 27 to 3, 64 to 4, 125 to 5, 216 to 6, 1000 to 10)
                        val nonCubes = listOf(9, 12, 16, 18, 24, 32, 36, 48, 50, 72, 81, 100, 144, 200)
                        val (cube, base) = cubes[rng.nextInt(cubes.size)]
                        val distractors = nonCubes.shuffled(rng).take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 4,
                            relativeScale = 0.76,
                            prompt = "Which of these is a CUBE number?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = cube.toString(),
                            choices = (distractors + cube).shuffled(rng).map { it.toString() },
                            explanation = "$cube is a cube number because $base × $base × $base = $cube."
                        )
                    }
                }
            }
            else -> {
                when (rng.nextInt(5)) {
                    0 -> {
                        val a = rng.nextInt(2, 10)
                        val b = listOf(2, 3, 4)[rng.nextInt(3)]
                        val ans = a * a + b * b * b
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 5,
                            relativeScale = 0.88,
                            prompt = "Solve using squares and cubes",
                            expression = "${a}² + ${b}³ = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${a}² = ${a * a} and ${b}³ = ${b * b * b}, total = $ans."
                        )
                    }
                    1 -> {
                        val a = rng.nextInt(4, 12)
                        val b = rng.nextInt(2, a)
                        val ans = a * a - b * b
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 5,
                            relativeScale = 0.84,
                            prompt = "Subtract the square numbers",
                            expression = "${a}² − ${b}² = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${a}² = ${a * a} and ${b}² = ${b * b}, difference = $ans."
                        )
                    }
                    2 -> {
                        val a = rng.nextInt(2, 10)
                        val b = rng.nextInt(2, 10)
                        val ans = a * a + b * b
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 5,
                            relativeScale = 0.80,
                            prompt = "Add the square numbers",
                            expression = "${a}² + ${b}² = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${a}² = ${a * a} and ${b}² = ${b * b}, total = $ans."
                        )
                    }
                    3 -> {
                        val b = listOf(3, 4, 5)[rng.nextInt(3)]
                        val cube = b * b * b
                        val maxA = when (b) { 3 -> 5; 4 -> 7; else -> 10 }
                        val a = rng.nextInt(2, maxA + 1)
                        val ans = cube - a * a
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 5,
                            relativeScale = 0.90,
                            prompt = "Subtract the square from the cube",
                            expression = "${b}³ − ${a}² = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${b}³ = $cube and ${a}² = ${a * a}, so $cube − ${a * a} = $ans."
                        )
                    }
                    else -> {
                        val root = rng.nextInt(3, 13)
                        val sq = root * root
                        val b = rng.nextInt(2, 9)
                        val ans = root + b * b
                        MathQuestion(
                            id = id,
                            categoryId = "squares_cubes",
                            level = 5,
                            relativeScale = 0.86,
                            prompt = "Find the square root, then add the square",
                            expression = "√$sq + ${b}² = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "√$sq = $root and ${b}² = ${b * b}, so $root + ${b * b} = $ans."
                        )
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
                when (rng.nextInt(3)) {
                    0 -> {
                        val a = rng.nextInt(2, 9)
                        val b = rng.nextInt(2, 9)
                        val c = rng.nextInt(2, 7)
                        val ans = (a + b) * c
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 1,
                            relativeScale = 0.40,
                            prompt = "Solve the brackets first!",
                            expression = "($a + $b) × $c = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "First ($a + $b) = ${a + b}, then ${a + b} × $c = $ans."
                        )
                    }
                    1 -> {
                        val a = rng.nextInt(6, 15)
                        val b = rng.nextInt(2, a - 1)
                        val c = rng.nextInt(2, 7)
                        val ans = (a - b) * c
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 1,
                            relativeScale = 0.46,
                            prompt = "Solve the brackets first!",
                            expression = "($a − $b) × $c = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "First ($a − $b) = ${a - b}, then ${a - b} × $c = $ans."
                        )
                    }
                    else -> {
                        val a = rng.nextInt(2, 9)
                        val b = rng.nextInt(2, 9)
                        val c = rng.nextInt(2, 7)
                        val ans = c * (a + b)
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 1,
                            relativeScale = 0.44,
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
                val useMinus = targetScale >= 0.48 && rng.nextBoolean()
                val b = rng.nextInt(2, 8)
                val c = rng.nextInt(2, 8)
                val prod = b * c
                if (useMinus) {
                    val start = prod + rng.nextInt(2, 22)
                    val ans = start - prod
                    MathQuestion(
                        id = id,
                        categoryId = "bidmas_order",
                        level = 2,
                        relativeScale = 0.64,
                        prompt = "Remember BIDMAS: multiply before subtracting!",
                        expression = "$start − $b × $c = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Multiply first: $b × $c = $prod, then $start − $prod = $ans."
                    )
                } else {
                    val a = rng.nextInt(3, 18)
                    val ans = a + prod
                    val expr = if (rng.nextBoolean()) "$a + $b × $c = ?" else "$b × $c + $a = ?"
                    MathQuestion(
                        id = id,
                        categoryId = "bidmas_order",
                        level = 2,
                        relativeScale = 0.56,
                        prompt = "Remember BIDMAS: multiply before adding!",
                        expression = expr,
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Multiply first: $b × $c = $prod, then add $a to get $ans."
                    )
                }
            }
            3 -> {
                val d = rng.nextInt(2, 8)
                val q = rng.nextInt(2, 10)
                val n = d * q
                val extra = rng.nextInt(3, 18)
                if (targetScale > 0.52 && rng.nextBoolean()) {
                    val start = q + rng.nextInt(4, 20)
                    val res = start - q
                    MathQuestion(
                        id = id,
                        categoryId = "bidmas_order",
                        level = 3,
                        relativeScale = 0.68,
                        prompt = "Divide before subtracting!",
                        expression = "$start − $n ÷ $d = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = res.toString(),
                        explanation = "$n ÷ $d = $q, then $start − $q = $res."
                    )
                } else {
                    val res = extra + q
                    MathQuestion(
                        id = id,
                        categoryId = "bidmas_order",
                        level = 3,
                        relativeScale = 0.60,
                        prompt = "Divide before adding!",
                        expression = "$extra + $n ÷ $d = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = res.toString(),
                        explanation = "$n ÷ $d = $q, then $extra + $q = $res."
                    )
                }
            }
            4 -> {
                when (rng.nextInt(3)) {
                    0 -> {
                        val a = rng.nextInt(6, 16)
                        val b = rng.nextInt(2, a - 2)
                        val c = rng.nextInt(2, 7)
                        val d = rng.nextInt(2, 12)
                        val ans = (a - b) * c + d
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 4,
                            relativeScale = 0.78,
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
                            relativeScale = 0.76,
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
                            relativeScale = 0.82,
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
                when (rng.nextInt(3)) {
                    0 -> {
                        val base = rng.nextInt(2, 7)
                        val mult = rng.nextInt(2, 6)
                        val add = rng.nextInt(3, 15)
                        val ans = add + base * base * mult
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 5,
                            relativeScale = 0.90,
                            prompt = "Full BIDMAS: Indices, then Multiply, then Add!",
                            expression = "$add + ${base}² × $mult = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${base}² = ${base * base}; × $mult = ${base * base * mult}; + $add = $ans."
                        )
                    }
                    1 -> {
                        val a = rng.nextInt(2, 6)
                        val b = rng.nextInt(2, 6)
                        val sq = (a + b) * (a + b)
                        val sub = rng.nextInt(3, (sq - 2).coerceAtMost(25))
                        val ans = sq - sub
                        MathQuestion(
                            id = id,
                            categoryId = "bidmas_order",
                            level = 5,
                            relativeScale = 0.88,
                            prompt = "Full BIDMAS: Brackets, then Indices, then Subtract!",
                            expression = "($a + $b)² − $sub = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "($a + $b) = ${a + b}; ${a + b}² = $sq; $sq − $sub = $ans."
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
                            relativeScale = 0.92,
                            prompt = "Full BIDMAS: Indices, then Multiply, then Subtract!",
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
                val l = rng.nextInt(2, 6) // 2..5
                val w = rng.nextInt(1, 5) // 1..4
                val vol = l * w
                MathQuestion(
                    id = id,
                    categoryId = "volume_cuboids",
                    level = 1,
                    relativeScale = (0.24 + vol * 0.02).coerceAtMost(0.60),
                    prompt = "Each small cube is 1 cm³. What is the volume?",
                    visual = QuestionVisual.CuboidVolumeDiagram(l, w, 1, showUnitCubes = true),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vol.toString(),
                    unitSuffix = "cm³",
                    explanation = "$l × $w = $vol cubes, so the volume is $vol cm³."
                )
            }
            2 -> {
                val l = rng.nextInt(2, 6) // 2..5
                val w = rng.nextInt(2, 5) // 2..4
                val h = if (targetScale < 0.55) 2 else listOf(2, 3)[rng.nextInt(2)]
                val vol = l * w * h
                val layerPhrase = if (h == 2) "both layers" else "all $h layers"
                MathQuestion(
                    id = id,
                    categoryId = "volume_cuboids",
                    level = 2,
                    relativeScale = if (h == 3) 0.66 else 0.50,
                    prompt = "Count all the 1 cm³ unit cubes in $layerPhrase!",
                    visual = QuestionVisual.CuboidVolumeDiagram(l, w, h, showUnitCubes = true),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vol.toString(),
                    unitSuffix = "cm³",
                    explanation = "Each layer has ${l * w} cubes × $h layers = $vol cm³."
                )
            }
            3 -> {
                val l = rng.nextInt(3, 10)
                val w = rng.nextInt(2, 7)
                val h = rng.nextInt(2, 7)
                val vol = l * w * h
                MathQuestion(
                    id = id,
                    categoryId = "volume_cuboids",
                    level = 3,
                    relativeScale = (0.54 + (l + w + h) * 0.015).coerceAtMost(0.86),
                    prompt = "Calculate the volume of this cuboid (L × W × H)",
                    visual = QuestionVisual.CuboidVolumeDiagram(l, w, h, showUnitCubes = false),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vol.toString(),
                    unitSuffix = "cm³",
                    explanation = "$l × $w × $h = $vol cm³."
                )
            }
            4 -> {
                if (rng.nextBoolean()) {
                    val askEdge = targetScale >= 0.62 && rng.nextFloat() < 0.35f
                    if (askEdge) {
                        val side = rng.nextInt(2, 6)
                        val vol = side * side * side
                        MathQuestion(
                            id = id,
                            categoryId = "volume_cuboids",
                            level = 4,
                            relativeScale = 0.80,
                            prompt = "A cube has a volume of $vol cm³. How long is each edge?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = side.toString(),
                            unitSuffix = "cm",
                            explanation = "$side × $side × $side = $vol cm³, so each edge is $side cm."
                        )
                    } else {
                        val side = listOf(2, 3, 4, 5, 6, 10)[rng.nextInt(6)]
                        val vol = side * side * side
                        MathQuestion(
                            id = id,
                            categoryId = "volume_cuboids",
                            level = 4,
                            relativeScale = 0.72,
                            prompt = "Find the volume of this cube (every edge is $side cm)",
                            visual = QuestionVisual.CuboidVolumeDiagram(side, side, side, showUnitCubes = false),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = vol.toString(),
                            unitSuffix = "cm³",
                            explanation = "$side × $side × $side = $vol cm³."
                        )
                    }
                } else {
                    val l = rng.nextInt(4, 11)
                    val w = rng.nextInt(2, 8)
                    val h = rng.nextInt(2, 7)
                    val vol = l * w * h
                    val boxes = listOf("gift box", "fish tank", "storage crate", "wooden brick", "lunchbox")
                    val box = boxes[rng.nextInt(boxes.size)]
                    MathQuestion(
                        id = id,
                        categoryId = "volume_cuboids",
                        level = 4,
                        relativeScale = 0.76,
                        prompt = "A cuboid $box is $l cm long, $w cm wide, and $h cm tall. What is its volume?",
                        visual = QuestionVisual.CuboidVolumeDiagram(l, w, h, showUnitCubes = false),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = vol.toString(),
                        unitSuffix = "cm³",
                        explanation = "Volume = $l × $w × $h = $vol cm³."
                    )
                }
            }
            else -> {
                val l = rng.nextInt(3, 11)
                val w = rng.nextInt(2, 7)
                val h = rng.nextInt(2, 8)
                val vol = l * w * h
                MathQuestion(
                    id = id,
                    categoryId = "volume_cuboids",
                    level = 5,
                    relativeScale = 0.88,
                    prompt = "This cuboid has a volume of $vol cm³. Find the missing height!",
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
                if (rng.nextFloat() < 0.28f) {
                    // UK Y6 Circle parts vocabulary (circumference, diameter, radius, centre)
                    val vocab = listOf(
                        Triple(
                            "What is the name for the distance all the way around the outside edge of a circle?",
                            "Circumference",
                            "The circumference is the perimeter (outside edge) of a circle."
                        ),
                        Triple(
                            "What do we call a straight line passing through the centre from one edge of a circle to the opposite edge?",
                            "Diameter",
                            "The diameter goes right across a circle through its centre."
                        ),
                        Triple(
                            "What do we call a straight line from the exact centre of a circle to its outer edge?",
                            "Radius",
                            "The radius goes from the centre to the edge — half of the diameter."
                        ),
                        Triple(
                            "What is the exact middle point inside a circle called?",
                            "Centre",
                            "Every point on the circle is the same distance from the centre."
                        )
                    )
                    val (prompt, correct, exp) = vocab[rng.nextInt(vocab.size)]
                    val r = rng.nextInt(4, 12)
                    MathQuestion(
                        id = id,
                        categoryId = "angles_triangles_circles",
                        level = 1,
                        relativeScale = 0.36,
                        prompt = prompt,
                        visual = QuestionVisual.CircleMeasureDiagram(showDiameter = correct == "Diameter", valueCm = r),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = listOf("Radius", "Diameter", "Circumference", "Centre").shuffled(rng),
                        explanation = exp
                    )
                } else {
                    val giveRadius = rng.nextBoolean()
                    val r = rng.nextInt(2, 26)
                    val d = r * 2
                    if (giveRadius) {
                        MathQuestion(
                            id = id,
                            categoryId = "angles_triangles_circles",
                            level = 1,
                            relativeScale = if (r <= 12) 0.34 else 0.48,
                            prompt = "The radius of this circle is $r cm. What is its diameter?",
                            visual = QuestionVisual.CircleMeasureDiagram(showDiameter = false, valueCm = r),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = d.toString(),
                            unitSuffix = "cm",
                            explanation = "Diameter is double the radius: $r × 2 = $d cm."
                        )
                    } else {
                        MathQuestion(
                            id = id,
                            categoryId = "angles_triangles_circles",
                            level = 1,
                            relativeScale = if (r <= 12) 0.40 else 0.54,
                            prompt = "The diameter of this circle is $d cm. What is its radius?",
                            visual = QuestionVisual.CircleMeasureDiagram(showDiameter = true, valueCm = d),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = r.toString(),
                            unitSuffix = "cm",
                            explanation = "Radius is half the diameter: $d ÷ 2 = $r cm."
                        )
                    }
                }
            }
            2 -> {
                val known = if (targetScale < 0.60) {
                    rng.nextInt(5, 32) * 5 // 25..155 in steps of 5
                } else {
                    rng.nextInt(22, 159)
                }
                val missing = 180 - known
                MathQuestion(
                    id = id,
                    categoryId = "angles_triangles_circles",
                    level = 2,
                    relativeScale = if (known % 10 == 0) 0.46 else if (known % 5 == 0) 0.58 else 0.70,
                    prompt = "Angles on a straight line add up to 180°. Find the missing angle!",
                    visual = QuestionVisual.AngleDiagram(degrees = known, showStraightLineCompanion = true),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    unitSuffix = "°",
                    explanation = "180° − ${known}° = ${missing}°."
                )
            }
            3 -> {
                val roll = rng.nextInt(10)
                when {
                    roll < 4 -> {
                        // UK Y6 Vertically opposite angles!
                        val known = rng.nextInt(6, 30) * 5 // 30..145
                        val askOpposite = rng.nextBoolean()
                        val ans = if (askOpposite) known else 180 - known
                        MathQuestion(
                            id = id,
                            categoryId = "angles_triangles_circles",
                            level = 3,
                            relativeScale = if (askOpposite) 0.56 else 0.70,
                            prompt = if (askOpposite) {
                                "Two straight lines cross like an X. One angle is ${known}°. What is the vertically opposite angle?"
                            } else {
                                "Two straight lines cross like an X. One angle is ${known}°. What is the neighbouring angle on the straight line?"
                            },
                            expression = if (askOpposite) "Opposite of ${known}° = ?" else "180° − ${known}° = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            unitSuffix = "°",
                            explanation = if (askOpposite) {
                                "Vertically opposite angles are always equal, so it is ${known}°."
                            } else {
                                "Neighbouring angles on a straight line add up to 180°: 180° − ${known}° = ${ans}°."
                            }
                        )
                    }
                    roll < 7 || targetScale < 0.58 -> {
                        val a = rng.nextInt(12, 32) * 5 // 60..155
                        val b = rng.nextInt(12, 30) * 5 // 60..145
                        val missing = 360 - a - b
                        MathQuestion(
                            id = id,
                            categoryId = "angles_triangles_circles",
                            level = 3,
                            relativeScale = 0.64,
                            prompt = "Angles around a full point add up to 360°. Two angles are ${a}° and ${b}°. Find the 3rd angle!",
                            expression = "${a}° + ${b}° + ? = 360°",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = missing.toString(),
                            unitSuffix = "°",
                            explanation = "${a}° + ${b}° = ${a + b}°, and 360° − ${a + b}° = ${missing}°."
                        )
                    }
                    else -> {
                        val a = rng.nextInt(6, 12) * 10 // 60..110
                        val b = rng.nextInt(6, 11) * 10 // 60..100
                        val c = rng.nextInt(5, 10) * 10 // 50..90
                        val missing = 360 - a - b - c
                        MathQuestion(
                            id = id,
                            categoryId = "angles_triangles_circles",
                            level = 3,
                            relativeScale = 0.76,
                            prompt = "Angles around a point add up to 360°. Three angles are ${a}°, ${b}°, and ${c}°. Find the 4th angle!",
                            expression = "${a}° + ${b}° + ${c}° + ? = 360°",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = missing.toString(),
                            unitSuffix = "°",
                            explanation = "${a}° + ${b}° + ${c}° = ${a + b + c}°, and 360° − ${a + b + c}° = ${missing}°."
                        )
                    }
                }
            }
            4 -> {
                when (rng.nextInt(10)) {
                    in 0..4 -> {
                        val a = rng.nextInt(6, 18) * 5 // 30..85
                        val b = rng.nextInt(6, 15) * 5 // 30..70
                        val c = 180 - a - b
                        MathQuestion(
                            id = id,
                            categoryId = "angles_triangles_circles",
                            level = 4,
                            relativeScale = 0.74,
                            prompt = "Angles inside a triangle always total 180°. Find the missing angle!",
                            visual = QuestionVisual.TriangleAnglesDiagram(angleA = a, angleB = b),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = c.toString(),
                            unitSuffix = "°",
                            explanation = "${a}° + ${b}° = ${a + b}°, so 180° − ${a + b}° = ${c}°."
                        )
                    }
                    in 5..6 -> {
                        val b = rng.nextInt(4, 15) * 5 // 20..70
                        val c = 90 - b
                        MathQuestion(
                            id = id,
                            categoryId = "angles_triangles_circles",
                            level = 4,
                            relativeScale = 0.72,
                            prompt = "This right-angled triangle has a 90° angle and a ${b}° angle. Find the 3rd angle!",
                            visual = QuestionVisual.TriangleAnglesDiagram(angleA = 90, angleB = b),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = c.toString(),
                            unitSuffix = "°",
                            explanation = "90° + ${b}° = ${90 + b}°, so 180° − ${90 + b}° = ${c}°."
                        )
                    }
                    in 7..8 -> {
                        val base = rng.nextInt(7, 17) * 5 // 35..80
                        val top = 180 - 2 * base
                        MathQuestion(
                            id = id,
                            categoryId = "angles_triangles_circles",
                            level = 4,
                            relativeScale = 0.82,
                            prompt = "An isosceles triangle has two equal angles of ${base}°. What is the 3rd angle?",
                            visual = QuestionVisual.TriangleAnglesDiagram(angleA = base, angleB = base),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = top.toString(),
                            unitSuffix = "°",
                            explanation = "${base}° + ${base}° = ${2 * base}°, so 180° − ${2 * base}° = ${top}°."
                        )
                    }
                    else -> {
                        // Isosceles triangle: given top angle, find each equal base angle
                        val top = rng.nextInt(2, 13) * 10 // 20..120 even so (180-top)/2 is exact
                        val base = (180 - top) / 2
                        MathQuestion(
                            id = id,
                            categoryId = "angles_triangles_circles",
                            level = 4,
                            relativeScale = 0.86,
                            prompt = "An isosceles triangle has a top angle of ${top}°. The two base angles are equal. What is EACH base angle?",
                            expression = "(180° − ${top}°) ÷ 2 = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = base.toString(),
                            unitSuffix = "°",
                            explanation = "180° − ${top}° = ${180 - top}°, split equally into 2 gives ${base}° each."
                        )
                    }
                }
            }
            else -> {
                val useRightAngles = rng.nextFloat() < 0.25f
                if (useRightAngles) {
                    val a = rng.nextInt(10, 29) * 5 // 50..140
                    val d = 180 - a
                    MathQuestion(
                        id = id,
                        categoryId = "angles_triangles_circles",
                        level = 5,
                        relativeScale = 0.82,
                        prompt = "A quadrilateral has two right angles (90° each) and a ${a}° angle. Find the 4th angle!",
                        expression = "90° + 90° + ${a}° + ? = 360°",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = d.toString(),
                        unitSuffix = "°",
                        explanation = "90° + 90° + ${a}° = ${180 + a}°, so 360° − ${180 + a}° = ${d}°."
                    )
                } else {
                    val a = rng.nextInt(12, 23) * 5 // 60..110
                    val b = rng.nextInt(14, 21) * 5 // 70..100
                    val c = rng.nextInt(12, 19) * 5 // 60..90
                    val d = 360 - a - b - c
                    MathQuestion(
                        id = id,
                        categoryId = "angles_triangles_circles",
                        level = 5,
                        relativeScale = 0.88,
                        prompt = "Angles in a 4-sided quadrilateral total 360°. Three angles are ${a}°, ${b}°, and ${c}°. Find the 4th angle!",
                        expression = "${a}° + ${b}° + ${c}° + ? = 360°",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = d.toString(),
                        unitSuffix = "°",
                        explanation = "${a}° + ${b}° + ${c}° = ${a + b + c}°, so 360° − ${a + b + c}° = ${d}°."
                    )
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
                val (title, vehicles, stops) = routes[rng.nextInt(routes.size)]
                val startH = rng.nextInt(7, 16)
                val startM = listOf(0, 5, 10, 15)[rng.nextInt(4)]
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
                val rowIdx = rng.nextInt(0, 4)
                val colIdx = rng.nextInt(1, 3)
                val vehicleName = vehicles[colIdx - 1]
                val correct = rows[rowIdx][colIdx]
                val distractors = rows.flatMap { it.drop(1) }.filter { it != correct }.distinct().shuffled(rng).take(3)
                MathQuestion(
                    id = id,
                    categoryId = "timetables_graphs",
                    level = 1,
                    relativeScale = 0.40,
                    prompt = "What time does $vehicleName reach ${stops[rowIdx]}?",
                    visual = QuestionVisual.TimetableDiagram(title, listOf("Stop", vehicles[0], vehicles[1]), rows, highlightRow = rowIdx),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (distractors + correct).shuffled(rng),
                    explanation = "Look across the ${stops[rowIdx]} row under $vehicleName: $correct."
                )
            }
            2 -> {
                val (title, vehicles, stops) = routes[rng.nextInt(routes.size)]
                val startH = rng.nextInt(8, 16)
                val crossHour = targetScale >= 0.52 && rng.nextBoolean()
                val startM = if (crossHour) listOf(35, 40, 45, 50)[rng.nextInt(4)] else listOf(0, 5, 10)[rng.nextInt(3)]
                val leg1 = listOf(9, 11, 12, 14, 15)[rng.nextInt(5)]
                val leg2 = listOf(12, 14, 15, 17, 18)[rng.nextInt(5)]
                val leg3 = listOf(11, 13, 15, 18, 20)[rng.nextInt(5)]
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
                val fromIdx = rng.nextInt(0, 3)
                val toIdx = rng.nextInt(fromIdx + 1, 4)
                val diff = mins[toIdx] - mins[fromIdx]
                MathQuestion(
                    id = id,
                    categoryId = "timetables_graphs",
                    level = 2,
                    relativeScale = if (crossHour) 0.72 else 0.56,
                    prompt = "How many minutes does $vehicleName take from ${stops[fromIdx]} to ${stops[toIdx]}?",
                    visual = QuestionVisual.TimetableDiagram(title, listOf("Stop", vehicles[0], vehicles[1]), rows),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = diff.toString(),
                    unitSuffix = "mins",
                    explanation = "From ${rows[fromIdx][colIdx]} to ${rows[toIdx][colIdx]} is $diff minutes."
                )
            }
            3 -> {
                val themes = listOf(
                    Triple("Daytime Temperature (°C)", listOf("9am", "11am", "1pm", "3pm", "5pm"), "°C"),
                    Triple("Rainfall Collected (mm)", listOf("Mon", "Tue", "Wed", "Thu", "Fri"), "mm"),
                    Triple("Pond Frogs Spotted", listOf("Apr", "May", "Jun", "Jul", "Aug"), "frogs")
                )
                val (title, xLabels, unit) = themes[rng.nextInt(themes.size)]
                val highScale = targetScale >= 0.55
                val maxY = if (highScale) 20 else 12
                val stepY = if (highScale) 4 else 2
                val vals = if (highScale) {
                    listOf(
                        rng.nextInt(2, 6) * 2,
                        rng.nextInt(4, 8) * 2,
                        rng.nextInt(6, 10) * 2,
                        rng.nextInt(5, 9) * 2,
                        rng.nextInt(3, 7) * 2
                    )
                } else {
                    List(5) { rng.nextInt(2, 12) }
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
                    relativeScale = if (highScale) 0.64 else 0.48,
                    prompt = questionPrompt,
                    visual = QuestionVisual.LineGraphDiagram(title, xLabels, vals, maxY = maxY, stepY = stepY),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    unitSuffix = unit,
                    explanation = "Reading up from ${xLabels[targetIdx]} hits $ans $unit."
                )
            }
            4 -> {
                val themes = listOf(
                    Triple("Plant Height (cm)", listOf("Mon", "Tue", "Wed", "Thu", "Fri"), "cm"),
                    Triple("Snow Depth (cm)", listOf("8am", "10am", "12pm", "2pm", "4pm"), "cm"),
                    Triple("Distance Walked (km)", listOf("Day 1", "Day 2", "Day 3", "Day 4", "Day 5"), "km")
                )
                val (title, xLabels, unit) = themes[rng.nextInt(themes.size)]
                val v0 = rng.nextInt(1, 4) * 2
                val v1 = (v0 + rng.nextInt(1, 3) * 2).coerceAtMost(24)
                val v2 = (v1 + rng.nextInt(1, 3) * 2).coerceAtMost(24)
                val v3 = (v2 + rng.nextInt(1, 3) * 2).coerceAtMost(24)
                val v4 = (v3 + rng.nextInt(1, 3) * 2).coerceAtMost(24)
                val vals = listOf(v0, v1, v2, v3, v4)
                val i1 = rng.nextInt(0, 3)
                val i2 = rng.nextInt(i1 + 1, 5)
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
                    relativeScale = 0.74,
                    prompt = actionPrompt,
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
                val mode = when {
                    targetScale < 0.42 -> 0
                    targetScale < 0.68 -> if (rng.nextBoolean()) 1 else 3
                    else -> if (rng.nextBoolean()) 2 else 3
                }
                when (mode) {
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
                            relativeScale = if (targetIdx == 0) 0.58 else 0.72,
                            prompt = "$total $groupNoun took part in the survey. How many are in ${labels[targetIdx]}?",
                            visual = QuestionVisual.PieChartDiagram("$title ($total $groupNoun)", labels, slices, showPercentLabels = false),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "${labels[targetIdx]} is $fracText of $total = $ans $groupNoun."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val total = listOf(18, 24, 30, 36, 45, 60, 90)[rng.nextInt(7)]
                            val slices = listOf(total / 3, total / 3, total / 3)
                            val labels = allLabels.take(3)
                            val targetIdx = rng.nextInt(3)
                            val ans = slices[targetIdx]
                            MathQuestion(
                                id = id,
                                categoryId = "timetables_graphs",
                                level = 5,
                                relativeScale = 0.74,
                                prompt = "This pie chart is split into 3 equal thirds ($total $groupNoun in total). How many chose ${labels[targetIdx]}?",
                                visual = QuestionVisual.PieChartDiagram("$title ($total $groupNoun)", labels, slices, showPercentLabels = false),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "Each equal slice is 1/3 of $total: $total ÷ 3 = $ans."
                            )
                        } else {
                            val total = listOf(16, 20, 24, 32, 40, 48, 60, 80)[rng.nextInt(8)]
                            val slices = listOf((total * 3) / 4, total / 4)
                            val labels = allLabels.take(2)
                            val ans = slices[0]
                            MathQuestion(
                                id = id,
                                categoryId = "timetables_graphs",
                                level = 5,
                                relativeScale = 0.78,
                                prompt = "$total $groupNoun voted. Three-quarters (3/4) chose ${labels[0]}. How many $groupNoun is that?",
                                visual = QuestionVisual.PieChartDiagram("$title ($total $groupNoun)", labels, slices, showPercentLabels = false),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "1/4 of $total = ${total / 4}, so 3/4 = 3 × ${total / 4} = $ans."
                            )
                        }
                    }
                    2 -> {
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
                            relativeScale = 0.88,
                            prompt = "$total $groupNoun are shown in this pie chart. How many are in ${allLabels[targetIdx]} ($pct%)?",
                            visual = QuestionVisual.PieChartDiagram("$title ($total $groupNoun)", allLabels, slices, showPercentLabels = true),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "$pct% of $total = $ans $groupNoun."
                        )
                    }
                    else -> {
                        // UK Y6 pie chart angles (360° circle)
                        val angleTasks = listOf(
                            Triple("1/2 (50%)", 180, listOf(180, 90, 90)),
                            Triple("1/4 (25%)", 90, listOf(90, 180, 90)),
                            Triple("1/3", 120, listOf(120, 120, 120)),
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
                            relativeScale = 0.84,
                            prompt = "A full pie chart is 360°. How many degrees is the ${labels[0]} slice if it shows $desc of the chart?",
                            visual = QuestionVisual.PieChartDiagram("$title (360°)", labels, degSlices, showPercentLabels = false),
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

    // 12. MEAN (AVERAGES)
    fun generateMeanAverages(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val mean = rng.nextInt(4, 21)
                val diff = rng.nextInt(1, minOf(7, mean))
                val a = mean - diff
                val b = mean + diff
                MathQuestion(
                    id = id,
                    categoryId = "mean_averages",
                    level = 1,
                    relativeScale = (0.30 + mean * 0.015).coerceAtMost(0.62),
                    prompt = "Find the mean average of these 2 numbers",
                    expression = "$a,  $b",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = mean.toString(),
                    explanation = "Add them ($a + $b = ${a + b}) and divide by 2: ${a + b} ÷ 2 = $mean."
                )
            }
            2 -> {
                val mean = rng.nextInt(4, 19)
                val d1 = rng.nextInt(1, minOf(5, mean))
                val d2 = rng.nextInt(1, minOf(5, mean))
                val c = mean + d1 - d2
                val nums = listOf(mean - d1, mean + d2, c).shuffled(rng)
                val sum = nums.sum()
                MathQuestion(
                    id = id,
                    categoryId = "mean_averages",
                    level = 2,
                    relativeScale = (0.46 + mean * 0.015).coerceAtMost(0.76),
                    prompt = "Find the mean of these 3 numbers",
                    expression = nums.joinToString(",  "),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = mean.toString(),
                    explanation = "Total = $sum. Divide by 3: $sum ÷ 3 = $mean."
                )
            }
            3 -> {
                val mean = rng.nextInt(5, 20)
                val maxD = minOf(6, mean - 1)
                val d1 = rng.nextInt(1, maxD + 1)
                val d2 = rng.nextInt(1, maxD + 1)
                val nums = listOf(mean - d1, mean + d1, mean - d2, mean + d2).shuffled(rng)
                val sum = nums.sum()
                MathQuestion(
                    id = id,
                    categoryId = "mean_averages",
                    level = 3,
                    relativeScale = 0.68,
                    prompt = "Calculate the mean of these 4 scores",
                    expression = nums.joinToString(",  "),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = mean.toString(),
                    explanation = "Total = $sum. Divide by 4: $sum ÷ 4 = $mean."
                )
            }
            4 -> {
                val mean = rng.nextInt(6, 20)
                val maxD = minOf(6, mean - 1)
                val d1 = rng.nextInt(1, maxD + 1)
                val d2 = rng.nextInt(1, maxD + 1)
                val nums = listOf(mean, mean - d1, mean + d1, mean - d2, mean + d2).shuffled(rng)
                val sum = nums.sum()
                MathQuestion(
                    id = id,
                    categoryId = "mean_averages",
                    level = 4,
                    relativeScale = 0.78,
                    prompt = "Find the mean of these 5 numbers",
                    expression = nums.joinToString(",  "),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = mean.toString(),
                    explanation = "Total = $sum. Divide by 5: $sum ÷ 5 = $mean."
                )
            }
            else -> {
                val fourNums = targetScale >= 0.58 && rng.nextBoolean()
                if (!fourNums) {
                    val mean = rng.nextInt(6, 21)
                    val total = mean * 3
                    val a = mean - rng.nextInt(1, minOf(6, mean))
                    val b = mean + rng.nextInt(0, 5)
                    val missing = total - a - b
                    MathQuestion(
                        id = id,
                        categoryId = "mean_averages",
                        level = 5,
                        relativeScale = 0.84,
                        prompt = "The mean of 3 numbers is $mean. Two of them are $a and $b. What is the 3rd number?",
                        expression = "Mean($a, $b, ?) = $mean",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = missing.toString(),
                        explanation = "Total must be 3 × $mean = $total. $total − ($a + $b) = $missing."
                    )
                } else {
                    val mean = rng.nextInt(7, 19)
                    val total = mean * 4
                    val a = mean - rng.nextInt(1, minOf(5, mean))
                    val b = mean + rng.nextInt(1, 5)
                    val c = mean + rng.nextInt(-3, 4)
                    val missing = total - a - b - c
                    MathQuestion(
                        id = id,
                        categoryId = "mean_averages",
                        level = 5,
                        relativeScale = 0.92,
                        prompt = "The mean of 4 numbers is $mean. Three of them are $a, $b, and $c. What is the 4th number?",
                        expression = "Mean($a, $b, $c, ?) = $mean",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = missing.toString(),
                        explanation = "Total must be 4 × $mean = $total. $total − ($a + $b + $c) = $missing."
                    )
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
