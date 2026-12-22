package com.example.domain.generator

import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import com.example.domain.model.QuestionVisual
import com.example.domain.model.ShapeType
import java.util.UUID
import kotlin.math.abs
import kotlin.random.Random

/**
 * Visual & measurement UK Primary curriculum generators:
 * Place Value, Shapes & Geometry, Measurement & Length, Time & Clocks, UK Money.
 */
object VisualCurriculumGenerators {

    fun generatePlaceValue(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val tens = DifficultyPhasing.phasedInt(1, 3, targetScale, rng, minSpan = 2)
                val ones = DifficultyPhasing.phasedInt(0, 9, targetScale, rng, minSpan = 4)
                val value = tens * 10 + ones
                val tensLabel = if (tens == 1) "1 ten" else "$tens tens"
                val onesLabel = if (ones == 1) "1 one" else "$ones ones"
                MathQuestion(
                    id = id,
                    categoryId = "place_value",
                    level = 1,
                    relativeScale = (0.16 + ((tens - 1) * 0.16) + (ones * 0.055)).coerceIn(0.15, 0.90),
                    prompt = "What number do the tens and ones show?",
                    visual = QuestionVisual.BaseTenBlocks(hundreds = 0, tens = tens, ones = ones),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    explanation = "$tensLabel and $onesLabel make $value."
                )
            }
            2 -> {
                val tens = DifficultyPhasing.phasedInt(4, 9, targetScale, rng, minSpan = 2)
                val ones = DifficultyPhasing.phasedInt(0, 9, targetScale, rng, minSpan = 4)
                val value = tens * 10 + ones
                val onesLabel = if (ones == 1) "1 one" else "$ones ones"
                val explanation = if (ones == 0) {
                    "$tens tens (${tens * 10}) with 0 ones equals $value."
                } else {
                    "$tens tens (${tens * 10}) plus $onesLabel equals $value."
                }
                MathQuestion(
                    id = id,
                    categoryId = "place_value",
                    level = 2,
                    relativeScale = if (ones == 0) 0.24 else (0.30 + (tens - 4) * 0.04 + ones * 0.048).coerceIn(0.24, 0.92),
                    prompt = "Count the tens rods and ones cubes!",
                    visual = QuestionVisual.BaseTenBlocks(hundreds = 0, tens = tens, ones = ones),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    explanation = explanation
                )
            }
            3 -> {
                val digits = (1..9).shuffled(rng).take(3)
                val h = digits[0]
                val t = digits[1]
                val o = digits[2]
                val num = h * 100 + t * 10 + o
                val column = when {
                    targetScale < 0.24 -> 0 // ones
                    targetScale < 0.60 -> 1 // tens
                    else -> 2 // hundreds
                }
                val digit = when (column) {
                    0 -> o
                    1 -> t
                    else -> h
                }
                val ans = when (column) {
                    0 -> o
                    1 -> t * 10
                    else -> h * 100
                }
                val colName = when (column) {
                    0 -> "ones"
                    1 -> "tens"
                    else -> "hundreds"
                }
                MathQuestion(
                    id = id,
                    categoryId = "place_value",
                    level = 3,
                    relativeScale = when (column) {
                        0 -> 0.30
                        1 -> 0.54
                        else -> 0.78
                    },
                    prompt = "Find the place value of the digit",
                    focusText = "What is the value of the digit $digit?",
                    expression = "$num",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "In $num, the digit $digit is in the $colName column, so it is worth $ans."
                )
            }
            4 -> {
                val tier = when {
                    targetScale < 0.36 -> 0
                    targetScale < 0.68 -> 1
                    else -> 2
                }
                val a: Int
                val b: Int
                when (tier) {
                    0 -> {
                        // Clearly distinct hundreds (or clean equal pair) — compare the biggest place value first
                        val h1 = rng.nextInt(1, 9)
                        a = h1 * 100 + rng.nextInt(1, 10) * 10 + rng.nextInt(0, 10)
                        b = if (rng.nextInt(8) == 0) {
                            a
                        } else {
                            val otherHundreds = (1..9).filter { abs(it - h1) >= 2 }
                            val h2 = otherHundreds[rng.nextInt(otherHundreds.size)]
                            h2 * 100 + rng.nextInt(0, 10) * 10 + rng.nextInt(0, 10)
                        }
                    }
                    1 -> {
                        // Same hundreds digit — must inspect tens column
                        val h = rng.nextInt(1, 10)
                        val t1 = rng.nextInt(1, 9)
                        val o1 = rng.nextInt(0, 10)
                        a = h * 100 + t1 * 10 + o1
                        b = if (rng.nextInt(7) == 0) {
                            a
                        } else {
                            val otherTens = (0..9).filter { abs(it - t1) >= 2 }
                            val t2 = otherTens[rng.nextInt(otherTens.size)]
                            h * 100 + t2 * 10 + rng.nextInt(0, 10)
                        }
                    }
                    else -> {
                        // Close numbers or digit-swapped place-value traps (e.g. 438 vs 483, 407 vs 470)
                        a = rng.nextInt(105, 945)
                        b = if (rng.nextInt(7) == 0) {
                            a
                        } else {
                            val h = a / 100
                            val t = (a / 10) % 10
                            val o = a % 10
                            if (t != o && rng.nextBoolean()) {
                                h * 100 + o * 10 + t
                            } else {
                                (a + rng.nextInt(-18, 19).let { if (it == 0) 6 else it }).coerceIn(10, 999)
                            }
                        }
                    }
                }
                val correct = when {
                    a < b -> "<"
                    a > b -> ">"
                    else -> "="
                }
                val itemScale = when (tier) {
                    0 -> if (a == b) 0.34 else 0.26
                    1 -> if (a == b) 0.58 else 0.54
                    else -> if (a == b) 0.78 else if (abs(a - b) <= 20) 0.88 else 0.84
                }
                MathQuestion(
                    id = id,
                    categoryId = "place_value",
                    level = 4,
                    relativeScale = itemScale,
                    prompt = "Choose the right symbol to compare",
                    expression = "$a  ?  $b",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = listOf("<", "=", ">"),
                    explanation = "$a $correct $b."
                )
            }
            else -> {
                val roundTo = when {
                    targetScale < 0.42 -> 10
                    targetScale < 0.78 -> 100
                    else -> 1000
                }
                var n = when (roundTo) {
                    10 -> rng.nextInt(11, 299)
                    100 -> rng.nextInt(111, 989)
                    else -> rng.nextInt(1150, 8850)
                }
                // Never ask to round a number that is already an exact multiple of roundTo
                if (n % roundTo == 0) {
                    n += when (roundTo) {
                        10 -> rng.nextInt(1, 9)
                        100 -> rng.nextInt(12, 88)
                        else -> rng.nextInt(120, 880)
                    }
                }
                val rem = n % roundTo
                val ans = if (rem >= roundTo / 2) n + (roundTo - rem) else n - rem
                val trickyBoundary = rem == roundTo / 2
                val roundToLabel = if (roundTo == 1000) "1,000" else roundTo.toString()
                MathQuestion(
                    id = id,
                    categoryId = "place_value",
                    level = 5,
                    relativeScale = when {
                        roundTo == 1000 -> 0.88
                        trickyBoundary -> 0.86
                        roundTo == 100 -> 0.66
                        else -> 0.48
                    },
                    prompt = "Round the number",
                    focusText = "Round to the nearest $roundToLabel",
                    expression = "$n → ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$n rounds to $ans to the nearest $roundToLabel."
                )
            }
        }
    }

    fun generateShapesGeometry(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val baseShapes = listOf(ShapeType.CIRCLE, ShapeType.TRIANGLE, ShapeType.SQUARE, ShapeType.RECTANGLE)
                val allL1Shapes = baseShapes + listOf(ShapeType.PENTAGON, ShapeType.HEXAGON)
                val useClue = targetScale >= 0.45 && rng.nextInt(3) != 0
                if (useClue) {
                    val clues = listOf(
                        Triple("Which shape is completely round with 1 curved side?", "Circle", "A circle is round with 1 curved edge and no corners."),
                        Triple("Which shape has 3 straight sides?", "Triangle", "A triangle has 3 straight sides and 3 corners."),
                        Triple("Which shape has 4 equal sides?", "Square", "A square has 4 sides that are all the same length."),
                        Triple("Which shape has 2 long sides and 2 short sides?", "Rectangle", "A rectangle has 2 pairs of opposite equal sides."),
                        Triple("Which shape has 5 straight sides?", "Pentagon", "A pentagon has 5 straight sides."),
                        Triple("Which shape has 6 straight sides?", "Hexagon", "A hexagon has 6 straight sides.")
                    )
                    val pick = DifficultyPhasing.pickOrdered(clues, targetScale, rng, minWindowSize = 3)
                    val (clue, correct, exp) = pick.value
                    val distractors = allL1Shapes.map { it.displayName }.filter { it != correct }.shuffled(rng).take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "shapes_geometry",
                        level = 1,
                        relativeScale = (0.48 + pick.scale * 0.40).coerceIn(0.46, 0.88),
                        prompt = "Identify the 2D shape from the clue",
                        focusText = clue,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = exp
                    )
                } else {
                    val pool = if (targetScale < 0.58) baseShapes else allL1Shapes
                    val pick = DifficultyPhasing.pickOrdered(pool, targetScale, rng, minWindowSize = 3)
                    val target = pick.value
                    val distractors = allL1Shapes.filter { it != target }.shuffled(rng).take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "shapes_geometry",
                        level = 1,
                        relativeScale = (0.18 + pick.scale * 0.45).coerceIn(0.18, 0.68),
                        prompt = "What is the name of this shape?",
                        visual = QuestionVisual.ShapeDiagram(target),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = target.displayName,
                        choices = (distractors + target).map { it.displayName }.shuffled(rng),
                        explanation = "This shape is a ${target.displayName}."
                    )
                }
            }
            2 -> {
                val polygons = listOf(
                    ShapeType.TRIANGLE, ShapeType.SQUARE, ShapeType.RECTANGLE,
                    ShapeType.PENTAGON, ShapeType.HEXAGON, ShapeType.OCTAGON
                )
                val pick = DifficultyPhasing.pickOrdered(polygons, targetScale, rng, minWindowSize = 3)
                val target = pick.value
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        val distractors = polygons.filter { it != target }.shuffled(rng).take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 2,
                            relativeScale = (0.24 + pick.scale * 0.42).coerceIn(0.24, 0.72),
                            prompt = "Which 2D polygon is shown here?",
                            visual = QuestionVisual.ShapeDiagram(target),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = target.displayName,
                            choices = (distractors + target).map { it.displayName }.shuffled(rng),
                            explanation = "A ${target.displayName} has ${target.sides} straight sides."
                        )
                    }
                    1 -> {
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 2,
                            relativeScale = (0.34 + target.sides * 0.055).coerceAtMost(0.84),
                            prompt = "How many straight sides does this shape have?",
                            visual = QuestionVisual.ShapeDiagram(target),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = target.sides.toString(),
                            explanation = "This ${target.displayName.lowercase()} has ${target.sides} sides."
                        )
                    }
                    else -> {
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 2,
                            relativeScale = (0.42 + target.sides * 0.058).coerceAtMost(0.92),
                            prompt = "How many corners (vertices) does this shape have?",
                            visual = QuestionVisual.ShapeDiagram(target),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = target.sides.toString(),
                            explanation = "This ${target.displayName.lowercase()} has ${target.sides} corners (vertices)."
                        )
                    }
                }
            }
            3 -> {
                val includeStraight = targetScale >= 0.62
                val includeReflex = targetScale >= 0.72
                val useNumberPrompt = targetScale >= 0.56 && (targetScale >= 0.75 || rng.nextBoolean())
                val angleChoice = when {
                    targetScale < 0.36 -> listOf(0, 0, 1, 2)[rng.nextInt(4)]
                    includeReflex -> rng.nextInt(5)
                    includeStraight -> rng.nextInt(4)
                    else -> rng.nextInt(3)
                }
                val useBoundary = useNumberPrompt && targetScale >= 0.70 && rng.nextBoolean()
                val (deg, label, scale, isReflex) = when (angleChoice) {
                    0 -> Quad4(90, "Right angle", 0.28, false)
                    1 -> Quad4(if (useBoundary) rng.nextInt(85, 90) else rng.nextInt(20, 79), "Acute angle", if (useBoundary) 0.74 else 0.50, false)
                    2 -> Quad4(
                        if (useBoundary) (if (rng.nextBoolean()) rng.nextInt(91, 96) else rng.nextInt(175, 180)) else rng.nextInt(102, 168),
                        "Obtuse angle",
                        if (useBoundary) 0.78 else 0.64,
                        false
                    )
                    3 -> Quad4(180, "Straight angle", 0.74, false)
                    else -> Quad4(if (useBoundary) rng.nextInt(181, 187) else rng.nextInt(205, 336), "Reflex angle", 0.88, true)
                }
                val choices = when {
                    includeReflex -> {
                        val allFive = listOf("Acute angle", "Right angle", "Obtuse angle", "Straight angle", "Reflex angle")
                        val order = allFive.withIndex().associate { it.value to it.index }
                        (allFive.filter { it != label }.shuffled(rng).take(3) + label).sortedBy { order[it] ?: 0 }
                    }
                    includeStraight -> listOf("Acute angle", "Right angle", "Obtuse angle", "Straight angle")
                    else -> listOf("Acute angle", "Right angle", "Obtuse angle")
                }
                val angleArticle = if (label.first().lowercaseChar() in "aeiou") "an" else "a"
                if (useNumberPrompt) {
                    MathQuestion(
                        id = id,
                        categoryId = "shapes_geometry",
                        level = 3,
                        relativeScale = (scale + 0.08).coerceAtMost(0.95),
                        prompt = "What type of angle is this?",
                        expression = "${deg}°",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = label,
                        choices = choices,
                        explanation = "A $deg° angle is $angleArticle ${label.lowercase()}."
                    )
                } else {
                    MathQuestion(
                        id = id,
                        categoryId = "shapes_geometry",
                        level = 3,
                        relativeScale = scale,
                        prompt = "What type of angle is this?",
                        visual = QuestionVisual.AngleDiagram(degrees = deg, isReflex = isReflex),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = label,
                        choices = choices,
                        explanation = "A $deg° angle is $angleArticle ${label.lowercase()}."
                    )
                }
            }
            4 -> {
                val askMissingSide = targetScale >= 0.72 && rng.nextDouble() < 0.40
                if (askMissingSide) {
                    if (rng.nextBoolean()) {
                        val s = DifficultyPhasing.phasedInt(3, 14, targetScale, rng, minSpan = 3)
                        val perimeter = s * 4
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 4,
                            relativeScale = 0.84,
                            prompt = "Find the missing side length",
                            focusText = "Perimeter = $perimeter cm. Every side of this square is equal.",
                            visual = QuestionVisual.ShapeDiagram(shapeType = ShapeType.SQUARE, widthLabel = "? cm"),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = s.toString(),
                            unitSuffix = "cm",
                            explanation = "Each side = $perimeter ÷ 4 = $s cm."
                        )
                    } else {
                        val w = DifficultyPhasing.phasedInt(4, 13, targetScale, rng, minSpan = 3)
                        val h = DifficultyPhasing.phasedInt(2, 9, targetScale, rng, minSpan = 2).let { if (it == w) it + 1 else it }
                        val perimeter = 2 * (w + h)
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 4,
                            relativeScale = 0.90,
                            prompt = "Find the missing side length",
                            focusText = "Perimeter = $perimeter cm. What is the missing height?",
                            visual = QuestionVisual.ShapeDiagram(shapeType = ShapeType.RECTANGLE, widthLabel = "$w cm", heightLabel = "? cm"),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = h.toString(),
                            unitSuffix = "cm",
                            explanation = "Half the perimeter is ${w + h} cm, so height = ${w + h} − $w = $h cm."
                        )
                    }
                } else when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        val s = DifficultyPhasing.phasedInt(3, 14, targetScale, rng, minSpan = 3)
                        val perimeter = s * 4
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 4,
                            relativeScale = (0.24 + s * 0.032).coerceAtMost(0.76),
                            prompt = "Find the perimeter of the shape",
                            focusText = "All sides of this square are equal.",
                            visual = QuestionVisual.ShapeDiagram(shapeType = ShapeType.SQUARE, widthLabel = "$s cm"),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = perimeter.toString(),
                            unitSuffix = "cm",
                            explanation = "Perimeter of a square = 4 × $s = $perimeter cm."
                        )
                    }
                    1 -> {
                        val w = DifficultyPhasing.phasedInt(4, 13, targetScale, rng, minSpan = 3)
                        val h = DifficultyPhasing.phasedInt(2, 9, targetScale, rng, minSpan = 2).let { if (it == w) it + 1 else it }
                        val perimeter = 2 * (w + h)
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 4,
                            relativeScale = (0.42 + (w + h) * 0.02).coerceAtMost(0.86),
                            prompt = "Find the perimeter of the shape",
                            visual = QuestionVisual.ShapeDiagram(shapeType = ShapeType.RECTANGLE, widthLabel = "$w cm", heightLabel = "$h cm"),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = perimeter.toString(),
                            unitSuffix = "cm",
                            explanation = "Perimeter = $w + $h + $w + $h = $perimeter cm."
                        )
                    }
                    else -> {
                        val poly = listOf(ShapeType.TRIANGLE, ShapeType.PENTAGON, ShapeType.HEXAGON)[rng.nextInt(3)]
                        val s = DifficultyPhasing.phasedInt(3, 12, targetScale, rng, minSpan = 3)
                        val perimeter = s * poly.sides
                        val polyLabel = if (poly == ShapeType.TRIANGLE) "equilateral triangle" else "regular ${poly.displayName.lowercase()}"
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 4,
                            relativeScale = (0.56 + poly.sides * 0.05).coerceAtMost(0.92),
                            prompt = "Find the perimeter of the shape",
                            focusText = "Every side of this $polyLabel is equal.",
                            visual = QuestionVisual.ShapeDiagram(shapeType = poly, widthLabel = "$s cm"),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = perimeter.toString(),
                            unitSuffix = "cm",
                            explanation = "${poly.sides} equal sides × $s cm = $perimeter cm."
                        )
                    }
                }
            }
            else -> {
                // Pure Area of Shapes (gridded, ungridded rectangles/squares, and missing side from area)
                when {
                    targetScale < 0.42 -> {
                        val cols = rng.nextInt(3, 9)
                        val rows = rng.nextInt(2, 6)
                        val area = cols * rows
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 5,
                            relativeScale = (0.40 + area * 0.01).coerceAtMost(0.75),
                            prompt = "What is the area of this rectangle (in cm²)?",
                            visual = QuestionVisual.ShapeDiagram(
                                shapeType = ShapeType.RECTANGLE,
                                widthLabel = "$cols cm",
                                heightLabel = "$rows cm",
                                showGridCols = cols,
                                showGridRows = rows
                            ),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = area.toString(),
                            unitSuffix = "cm²",
                            explanation = "Area = $cols × $rows = $area cm²."
                        )
                    }
                    targetScale < 0.76 -> {
                        if (rng.nextInt(3) == 0) {
                            val s = rng.nextInt(3, 13)
                            val area = s * s
                            MathQuestion(
                                id = id,
                                categoryId = "shapes_geometry",
                                level = 5,
                                relativeScale = (0.55 + s * 0.025).coerceAtMost(0.86),
                                prompt = "Find the area of the shape",
                                focusText = "All sides of this square are equal.",
                                visual = QuestionVisual.ShapeDiagram(
                                    shapeType = ShapeType.SQUARE,
                                    widthLabel = "$s cm"
                                ),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = area.toString(),
                                unitSuffix = "cm²",
                                explanation = "Area of a square = $s × $s = $area cm²."
                            )
                        } else {
                            val w = rng.nextInt(4, 13)
                            val h = rng.nextInt(3, 10).let { if (it == w) it + 1 else it }
                            val area = w * h
                            MathQuestion(
                                id = id,
                                categoryId = "shapes_geometry",
                                level = 5,
                                relativeScale = (0.58 + (w + h) * 0.015).coerceAtMost(0.88),
                                prompt = "Find the area of the shape",
                                visual = QuestionVisual.ShapeDiagram(
                                    shapeType = ShapeType.RECTANGLE,
                                    widthLabel = "$w cm",
                                    heightLabel = "$h cm"
                                ),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = area.toString(),
                                unitSuffix = "cm²",
                                explanation = "Area = length × width = $w × $h = $area cm²."
                            )
                        }
                    }
                    else -> {
                        when (rng.nextInt(3)) {
                            0 -> {
                                val w = rng.nextInt(4, 13)
                                val h = rng.nextInt(3, 10).let { if (it == w) it + 1 else it }
                                val area = w * h
                                MathQuestion(
                                    id = id,
                                    categoryId = "shapes_geometry",
                                    level = 5,
                                    relativeScale = 0.90,
                                    prompt = "Find the missing side length",
                                    focusText = "Area = $area cm². What is the missing height?",
                                    visual = QuestionVisual.ShapeDiagram(
                                        shapeType = ShapeType.RECTANGLE,
                                        widthLabel = "$w cm",
                                        heightLabel = "? cm"
                                    ),
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = h.toString(),
                                    unitSuffix = "cm",
                                    explanation = "Height = Area ÷ width = $area ÷ $w = $h cm."
                                )
                            }
                            1 -> {
                                val w = rng.nextInt(4, 13)
                                val h = rng.nextInt(3, 10).let { if (it == w) it + 1 else it }
                                val area = w * h
                                MathQuestion(
                                    id = id,
                                    categoryId = "shapes_geometry",
                                    level = 5,
                                    relativeScale = 0.90,
                                    prompt = "Find the missing side length",
                                    focusText = "Area = $area cm². What is the missing width?",
                                    visual = QuestionVisual.ShapeDiagram(
                                        shapeType = ShapeType.RECTANGLE,
                                        widthLabel = "? cm",
                                        heightLabel = "$h cm"
                                    ),
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = w.toString(),
                                    unitSuffix = "cm",
                                    explanation = "Width = Area ÷ height = $area ÷ $h = $w cm."
                                )
                            }
                            else -> {
                                val s = rng.nextInt(3, 13)
                                val area = s * s
                                MathQuestion(
                                    id = id,
                                    categoryId = "shapes_geometry",
                                    level = 5,
                                    relativeScale = 0.92,
                                    prompt = "Find the side length of the square",
                                    focusText = "Area = $area cm². All sides are equal.",
                                    visual = QuestionVisual.ShapeDiagram(
                                        shapeType = ShapeType.SQUARE,
                                        widthLabel = "? cm"
                                    ),
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = s.toString(),
                                    unitSuffix = "cm",
                                    explanation = "$s × $s = $area cm², so each side is $s cm."
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private data class Quad4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    fun generateMeasurementLength(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val objects = listOf("pencil", "caterpillar", "crayon", "ribbon", "paintbrush", "leaf", "twig", "feather")
        val obj = objects[rng.nextInt(objects.size)]
        return when (level) {
            1 -> {
                val len = DifficultyPhasing.phasedInt(2, 11, targetScale, rng, minSpan = 3)
                MathQuestion(
                    id = id,
                    categoryId = "measurement_length",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale((len - 2) / 9.0, targetScale),
                    prompt = "Measure the length on the ruler in cm",
                    visual = QuestionVisual.RulerDiagram(maxCm = 12, startCm = 0f, endCm = len.toFloat(), objectLabel = obj),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = len.toString(),
                    unitSuffix = "cm",
                    explanation = "The $obj starts at 0 cm and reaches $len cm."
                )
            }
            2 -> {
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        val whole = DifficultyPhasing.phasedInt(2, 9, targetScale, rng, minSpan = 4)
                        val half = rng.nextInt(3) == 0
                        val endVal = whole + if (half) 0.5f else 0f
                        val ansStr = if (half) "$whole.5" else "$whole"
                        MathQuestion(
                            id = id,
                            categoryId = "measurement_length",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(if (half) 0.28 else 0.14, targetScale),
                            prompt = "Measure the length on the ruler",
                            focusText = "Give your answer in centimetres (cm)",
                            visual = QuestionVisual.RulerDiagram(maxCm = 12, startCm = 0f, endCm = endVal, objectLabel = obj),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ansStr,
                            allowDecimal = true,
                            unitSuffix = "cm",
                            explanation = "The $obj measures $ansStr cm on the ruler."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val whole = rng.nextInt(2, 11)
                            val endVal = whole + 0.5f
                            MathQuestion(
                                id = id,
                                categoryId = "measurement_length",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Measure the length on the ruler",
                                focusText = "Give your answer in centimetres (cm)",
                                visual = QuestionVisual.RulerDiagram(maxCm = 12, startCm = 0f, endCm = endVal, objectLabel = obj),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = "$whole.5",
                                allowDecimal = true,
                                unitSuffix = "cm",
                                explanation = "The $obj measures $whole.5 cm on the ruler."
                            )
                        } else {
                            val whole = rng.nextInt(2, 11)
                            val mm = whole * 10
                            MathQuestion(
                                id = id,
                                categoryId = "measurement_length",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Measure the length on the ruler",
                                focusText = "Give your answer in millimetres (1 cm = 10 mm)",
                                visual = QuestionVisual.RulerDiagram(maxCm = 12, startCm = 0f, endCm = whole.toFloat(), objectLabel = obj),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = mm.toString(),
                                unitSuffix = "mm",
                                explanation = "The $obj reaches $whole cm, which is $mm mm."
                            )
                        }
                    }
                    else -> {
                        val whole = DifficultyPhasing.phasedInt(2, 10, targetScale, rng, minSpan = 4)
                        val endVal = whole + 0.5f
                        val mm = whole * 10 + 5
                        MathQuestion(
                            id = id,
                            categoryId = "measurement_length",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Measure the length on the ruler",
                            focusText = "Give your answer in millimetres (1 cm = 10 mm)",
                            visual = QuestionVisual.RulerDiagram(maxCm = 12, startCm = 0f, endCm = endVal, objectLabel = obj),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = mm.toString(),
                            unitSuffix = "mm",
                            explanation = "The $obj reaches $whole.5 cm, which is $mm mm."
                        )
                    }
                }
            }
            3 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val start = when (tier) {
                    0 -> rng.nextInt(1, 3)
                    1 -> rng.nextInt(2, 5)
                    else -> rng.nextInt(3, 6)
                }
                val maxLen = (12 - start).coerceAtMost(7)
                val wholeLen = rng.nextInt(2, maxLen + 1)
                val useHalf = tier == 2 && start + wholeLen < 12
                val endFloat = start + wholeLen + if (useHalf) 0.5f else 0f
                val ansStr = if (useHalf) "$wholeLen.5" else "$wholeLen"
                val endLabel = if (useHalf) "${start + wholeLen}.5 cm" else "${start + wholeLen} cm"
                val frac = when (tier) {
                    0 -> 0.18 + (start - 1) * 0.08
                    1 -> 0.50 + (start - 2) * 0.06
                    else -> 0.80 + if (useHalf) 0.14 else 0.04
                }
                MathQuestion(
                    id = id,
                    categoryId = "measurement_length",
                    level = 3,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Measure the length from a non-zero mark on the ruler",
                    visual = QuestionVisual.RulerDiagram(maxCm = 12, startCm = start.toFloat(), endCm = endFloat, objectLabel = obj),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ansStr,
                    allowDecimal = useHalf,
                    unitSuffix = "cm",
                    explanation = "It goes from $start cm to $endLabel, so $endLabel − $start cm = $ansStr cm."
                )
            }
            4 -> {
                // Clean length unit conversions (cm <-> mm and m <-> cm), phased from direct ×10/×100 to inverse ÷10/÷100
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        if (rng.nextBoolean()) {
                            val cm = DifficultyPhasing.phasedInt(2, 12, targetScale, rng, minSpan = 4)
                            val mm = cm * 10
                            MathQuestion(
                                id = id,
                                categoryId = "measurement_length",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.18, targetScale),
                                prompt = "Convert centimetres into millimetres",
                                expression = "$cm cm = ? mm",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = mm.toString(),
                                unitSuffix = "mm",
                                explanation = "1 cm = 10 mm, so $cm cm = $mm mm."
                            )
                        } else {
                            val metres = DifficultyPhasing.phasedInt(2, 9, targetScale, rng, minSpan = 4)
                            val cm = metres * 100
                            MathQuestion(
                                id = id,
                                categoryId = "measurement_length",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                                prompt = "Convert metres into centimetres",
                                expression = "$metres m = ? cm",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = cm.toString(),
                                unitSuffix = "cm",
                                explanation = "1 m = 100 cm, so $metres m = $cm cm."
                            )
                        }
                    }
                    1 -> {
                        when (rng.nextInt(3)) {
                            0 -> {
                                val cm = rng.nextInt(11, 26)
                                val mm = cm * 10
                                MathQuestion(
                                    id = id,
                                    categoryId = "measurement_length",
                                    level = 4,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.48, targetScale),
                                    prompt = "Convert centimetres into millimetres",
                                    expression = "$cm cm = ? mm",
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = mm.toString(),
                                    unitSuffix = "mm",
                                    explanation = "1 cm = 10 mm, so $cm cm = $mm mm."
                                )
                            }
                            1 -> {
                                val cm = rng.nextInt(2, 15)
                                val mm = cm * 10
                                MathQuestion(
                                    id = id,
                                    categoryId = "measurement_length",
                                    level = 4,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                    prompt = "Convert millimetres into centimetres",
                                    expression = "$mm mm = ? cm",
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = cm.toString(),
                                    unitSuffix = "cm",
                                    explanation = "Divide by 10: $mm mm = $cm cm."
                                )
                            }
                            else -> {
                                val metres = rng.nextInt(6, 13)
                                val cm = metres * 100
                                MathQuestion(
                                    id = id,
                                    categoryId = "measurement_length",
                                    level = 4,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                    prompt = "Convert metres into centimetres",
                                    expression = "$metres m = ? cm",
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = cm.toString(),
                                    unitSuffix = "cm",
                                    explanation = "1 m = 100 cm, so $metres m = $cm cm."
                                )
                            }
                        }
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val cm = DifficultyPhasing.phasedInt(12, 29, targetScale, rng, minSpan = 5)
                            val mm = cm * 10
                            MathQuestion(
                                id = id,
                                categoryId = "measurement_length",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                prompt = "Convert millimetres into centimetres",
                                expression = "$mm mm = ? cm",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = cm.toString(),
                                unitSuffix = "cm",
                                explanation = "Divide by 10: $mm mm = $cm cm."
                            )
                        } else {
                            val metres = DifficultyPhasing.phasedInt(4, 15, targetScale, rng, minSpan = 5)
                            val cm = metres * 100
                            MathQuestion(
                                id = id,
                                categoryId = "measurement_length",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Convert centimetres into metres",
                                expression = "$cm cm = ? m",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = metres.toString(),
                                unitSuffix = "m",
                                explanation = "Divide by 100: $cm cm = $metres m."
                            )
                        }
                    }
                }
            }
            else -> {
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        // Simple half-unit decimal conversions (1.5 m, 2.5 km, etc.)
                        if (rng.nextBoolean()) {
                            val whole = rng.nextInt(1, 7)
                            val cm = whole * 100 + 50
                            val mStr = "$whole.5"
                            MathQuestion(
                                id = id,
                                categoryId = "measurement_length",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                                prompt = "Convert the metric length units",
                                expression = "$mStr m = ? cm",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = cm.toString(),
                                unitSuffix = "cm",
                                explanation = "1 m = 100 cm, so $mStr m = $cm cm."
                            )
                        } else {
                            val whole = rng.nextInt(1, 6)
                            val m = whole * 1000 + 500
                            val kmStr = "$whole.5"
                            MathQuestion(
                                id = id,
                                categoryId = "measurement_length",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.26, targetScale),
                                prompt = "Convert the metric length units",
                                expression = "$kmStr km = ? m",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = m.toString(),
                                unitSuffix = "m",
                                explanation = "1 km = 1,000 m, so $kmStr km = $m m."
                            )
                        }
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val cm = rng.nextInt(11, 69).let { if (it % 10 == 0) it + 3 else it } * 10
                            val mStr = formatDecimalClean(cm, 100)
                            MathQuestion(
                                id = id,
                                categoryId = "measurement_length",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                prompt = "Convert the metric length units",
                                expression = "$mStr m = ? cm",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = cm.toString(),
                                unitSuffix = "cm",
                                explanation = "1 m = 100 cm, so $mStr m = $cm cm."
                            )
                        } else {
                            val quarterSteps = listOf(3, 5, 7, 9, 11, 13, 15, 17, 19)
                            val m = if (rng.nextBoolean()) {
                                quarterSteps[rng.nextInt(quarterSteps.size)] * 250
                            } else {
                                rng.nextInt(11, 59).let { if (it % 10 == 0) it + 3 else it } * 100
                            }
                            val kmStr = formatDecimalClean(m, 1000)
                            MathQuestion(
                                id = id,
                                categoryId = "measurement_length",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.60, targetScale),
                                prompt = "Convert the metric length units",
                                expression = "$kmStr km = ? m",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = m.toString(),
                                unitSuffix = "m",
                                explanation = "1 km = 1,000 m, so $kmStr km = $m m."
                            )
                        }
                    }
                    else -> {
                        // Mixed-unit length subtraction word problem
                        val totalMetres = DifficultyPhasing.phasedInt(2, 5, targetScale, rng, minSpan = 2)
                        val cutCm = rng.nextInt(4, 16) * 10 + listOf(0, 5)[rng.nextInt(2)]
                        val leftCm = totalMetres * 100 - cutCm
                        val item = listOf("ribbon", "rope", "string", "plank of wood")[rng.nextInt(4)]
                        MathQuestion(
                            id = id,
                            categoryId = "measurement_length",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                            prompt = "Solve the length word problem",
                            focusText = "A $item is $totalMetres m long. You cut off $cutCm cm. How many cm are left?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = leftCm.toString(),
                            unitSuffix = "cm",
                            explanation = "$totalMetres m = ${totalMetres * 100} cm. ${totalMetres * 100} − $cutCm = $leftCm cm."
                        )
                    }
                }
            }
        }
    }

    fun generateTimeClocks(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val hour = rng.nextInt(1, 13)
        return when (level) {
            1 -> {
                val half = DifficultyPhasing.pickTier2(targetScale, rng) == 1
                val min = if (half) 30 else 0
                val correct = if (half) "Half past $hour" else "$hour o'clock"
                val h2 = (hour % 12) + 1
                val h3 = ((hour + 5) % 12) + 1
                val choices = linkedSetOf(
                    correct,
                    if (half) "$hour o'clock" else "Half past $hour",
                    if (half) "Half past $h2" else "$h2 o'clock",
                    if (half) "$h3 o'clock" else "Half past $h3"
                ).take(4).shuffled(rng)
                MathQuestion(
                    id = id,
                    categoryId = "time_clocks",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(if (half) 0.78 else 0.20, targetScale),
                    prompt = "What time does the clock show?",
                    visual = QuestionVisual.AnalogueClock(hour = hour, minute = min),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = choices,
                    explanation = "The clock shows $correct."
                )
            }
            2 -> {
                val quarterTo = DifficultyPhasing.pickTier2(targetScale, rng) == 1
                val min = if (quarterTo) 45 else 15
                val nextHour = (hour % 12) + 1
                val correct = if (quarterTo) "Quarter to $nextHour" else "Quarter past $hour"
                val choices = linkedSetOf(
                    correct,
                    if (quarterTo) "Quarter past $hour" else "Quarter to $nextHour",
                    if (quarterTo) "Quarter to $hour" else "Quarter past $nextHour",
                    "Half past $hour"
                ).take(4).shuffled(rng)
                MathQuestion(
                    id = id,
                    categoryId = "time_clocks",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(if (quarterTo) 0.80 else 0.24, targetScale),
                    prompt = "Read the clock!",
                    visual = QuestionVisual.AnalogueClock(hour = hour, minute = min),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = choices,
                    explanation = "The minute hand points to ${if (quarterTo) "9" else "3"}, which is $correct."
                )
            }
            3 -> {
                val orderedMins = listOf(5, 10, 20, 25, 35, 40, 50, 55)
                val pick = DifficultyPhasing.pickOrdered(orderedMins, targetScale, rng, minWindowSize = 4)
                val min = pick.value
                val correct = formatDigital(hour, min)
                val wrong1 = formatDigital(hour, (min + 5) % 60)
                val wrong2 = formatDigital(hour, (min + 55) % 60)
                val wrong3 = formatDigital((hour % 12) + 1, min)
                MathQuestion(
                    id = id,
                    categoryId = "time_clocks",
                    level = 3,
                    relativeScale = pick.scale,
                    prompt = "Match the analogue clock to digital time",
                    visual = QuestionVisual.AnalogueClock(hour = hour, minute = min),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = linkedSetOf(correct, wrong1, wrong2, wrong3).shuffled(rng),
                    explanation = "The clock shows $correct."
                )
            }
            4 -> {
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        // Roman numeral clock at clean o'clock / quarter / half / past-the-hour 5-min marks
                        val min = listOf(0, 5, 10, 15, 20, 25, 30)[rng.nextInt(7)]
                        val correct = formatDigital(hour, min)
                        val w1 = formatDigital(hour, (min + 5) % 60)
                        val w2 = formatDigital(hour, (min + 55) % 60)
                        val w3 = formatDigital((hour % 12) + 1, min)
                        MathQuestion(
                            id = id,
                            categoryId = "time_clocks",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "Read the time on this Roman numeral clock!",
                            visual = QuestionVisual.AnalogueClock(hour = hour, minute = min, useRomanNumerals = true),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = linkedSetOf(correct, w1, w2, w3).shuffled(rng),
                            explanation = "Reading the Roman numerals (I to XII) shows $correct."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val min = rng.nextInt(0, 12) * 5
                            val correct = formatDigital(hour, min)
                            val w1 = formatDigital(hour, (min + 5) % 60)
                            val w2 = formatDigital(hour, (min + 55) % 60)
                            val w3 = formatDigital((hour % 12) + 1, min)
                            MathQuestion(
                                id = id,
                                categoryId = "time_clocks",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.50, targetScale),
                                prompt = "Read the time on this Roman numeral clock!",
                                visual = QuestionVisual.AnalogueClock(hour = hour, minute = min, useRomanNumerals = true),
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = linkedSetOf(correct, w1, w2, w3).shuffled(rng),
                                explanation = "Reading the Roman numerals (I to XII) shows $correct."
                            )
                        } else {
                            val min = rng.nextInt(1, 30).let { if (it % 5 == 0) it + 1 else it }
                            val correct = formatDigital(hour, min)
                            val w1 = formatDigital(hour, (min + 2) % 60)
                            val w2 = formatDigital(hour, (min + 58) % 60)
                            val w3 = formatDigital(hour, (min + 5) % 60)
                            MathQuestion(
                                id = id,
                                categoryId = "time_clocks",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Read the exact time to the minute!",
                                visual = QuestionVisual.AnalogueClock(hour = hour, minute = min),
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = linkedSetOf(correct, w1, w2, w3).shuffled(rng),
                                explanation = "Counting each minute tick gives $correct."
                            )
                        }
                    }
                    else -> {
                        val min = rng.nextInt(31, 59).let { if (it % 5 == 0) it + 1 else it }
                        val correct = formatDigital(hour, min)
                        val w1 = formatDigital(hour, (min + 2) % 60)
                        val w2 = formatDigital(hour, (min + 58) % 60)
                        val w3 = formatDigital((hour % 12) + 1, min)
                        MathQuestion(
                            id = id,
                            categoryId = "time_clocks",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Read the exact time to the minute!",
                            visual = QuestionVisual.AnalogueClock(hour = hour, minute = min),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = linkedSetOf(correct, w1, w2, w3).shuffled(rng),
                            explanation = "Counting each minute tick gives $correct."
                        )
                    }
                }
            }
            else -> {
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        if (rng.nextBoolean()) {
                            // 12h pm -> 24h at easy o'clock / half / quarter marks
                            val pmHour = rng.nextInt(1, 12)
                            val min = listOf(0, 15, 30)[rng.nextInt(3)]
                            val h24 = pmHour + 12
                            val correct = String.format("%02d:%02d", h24, min)
                            val distractors = linkedSetOf(
                                String.format("%02d:%02d", if (h24 > 13) h24 - 1 else h24 + 2, min),
                                String.format("%02d:%02d", if (h24 < 23) h24 + 1 else h24 - 2, min),
                                String.format("%02d:%02d", pmHour, min),
                                String.format("%02d:%02d", if (h24 + 2 <= 23) h24 + 2 else h24 - 3, min)
                            ).filter { it != correct }.take(3)
                            MathQuestion(
                                id = id,
                                categoryId = "time_clocks",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                                prompt = "Convert to 24-hour clock time",
                                focusText = "${formatDigital(pmHour, min)} pm in 24-hour time",
                                visual = QuestionVisual.AnalogueClock(hour = pmHour, minute = min),
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = (distractors + correct).shuffled(rng),
                                explanation = "For afternoon (pm) times, add 12 to the hour: $pmHour + 12 = $h24, giving $correct."
                            )
                        } else {
                            // Straightforward mins -> secs
                            val mins = rng.nextInt(2, 6)
                            val secs = mins * 60
                            MathQuestion(
                                id = id,
                                categoryId = "time_clocks",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.26, targetScale),
                                prompt = "Convert time units",
                                focusText = "1 minute = 60 seconds",
                                expression = "$mins mins = ? secs",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = secs.toString(),
                                unitSuffix = "secs",
                                explanation = "$mins × 60 = $secs seconds."
                            )
                        }
                    }
                    1 -> {
                        when (rng.nextInt(4)) {
                            0 -> {
                                val pmHour = rng.nextInt(1, 12)
                                val min = rng.nextInt(0, 12) * 5
                                val h24 = pmHour + 12
                                val time24 = String.format("%02d:%02d", h24, min)
                                val correct = "${formatDigital(pmHour, min)} pm"
                                val alt1 = if (pmHour > 1) pmHour - 1 else pmHour + 2
                                val alt2 = if (pmHour < 11) pmHour + 1 else pmHour - 2
                                val alt3 = if (pmHour + 2 <= 11) pmHour + 2 else pmHour - 3
                                val distractors = linkedSetOf(
                                    "${formatDigital(alt1, min)} pm",
                                    "${formatDigital(alt2, min)} pm",
                                    "${formatDigital(pmHour, min)} am",
                                    "${formatDigital(alt3, min)} pm"
                                ).filter { it != correct }.take(3)
                                MathQuestion(
                                    id = id,
                                    categoryId = "time_clocks",
                                    level = 5,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                    prompt = "Convert to 12-hour clock time",
                                    expression = time24,
                                    inputMode = InputMode.MULTIPLE_CHOICE,
                                    correctAnswer = correct,
                                    choices = (distractors + correct).shuffled(rng),
                                    explanation = "Subtract 12 from $h24: $h24 − 12 = $pmHour, so $time24 is $correct."
                                )
                            }
                            1 -> {
                                val mins = rng.nextInt(3, 10)
                                val secs = mins * 60
                                MathQuestion(
                                    id = id,
                                    categoryId = "time_clocks",
                                    level = 5,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.50, targetScale),
                                    prompt = "Convert time units",
                                    expression = "$secs secs = ? mins",
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = mins.toString(),
                                    unitSuffix = "mins",
                                    explanation = "$secs ÷ 60 = $mins minutes."
                                )
                            }
                            2 -> {
                                val days = rng.nextInt(2, 5)
                                val hours = days * 24
                                MathQuestion(
                                    id = id,
                                    categoryId = "time_clocks",
                                    level = 5,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                    prompt = "Convert time units",
                                    focusText = "1 day = 24 hours",
                                    expression = "$days days = ? hours",
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = hours.toString(),
                                    unitSuffix = "hrs",
                                    explanation = "$days × 24 = $hours hours."
                                )
                            }
                            else -> {
                                // Within-hour duration
                                val startH = rng.nextInt(1, 11)
                                val startM = listOf(5, 10, 15, 20)[rng.nextInt(4)]
                                val duration = listOf(15, 20, 25, 30, 35)[rng.nextInt(5)]
                                val endM = startM + duration
                                val event = listOf("football match", "music lesson", "bus journey", "science club", "film")[rng.nextInt(5)]
                                MathQuestion(
                                    id = id,
                                    categoryId = "time_clocks",
                                    level = 5,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                    prompt = "Work out the duration in minutes",
                                    focusText = "A $event starts at ${formatDigital(startH, startM)} and finishes at ${formatDigital(startH, endM)}.",
                                    visual = QuestionVisual.DualClockDiagram(startHour = startH, startMinute = startM, endHour = startH, endMinute = endM),
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = duration.toString(),
                                    unitSuffix = "mins",
                                    explanation = "From ${formatDigital(startH, startM)} to ${formatDigital(startH, endM)} is $duration minutes."
                                )
                            }
                        }
                    }
                    else -> {
                        when (rng.nextInt(3)) {
                            0 -> {
                                // Duration crossing the hour boundary
                                val startH = rng.nextInt(1, 11)
                                val startM = listOf(30, 35, 40, 45, 50)[rng.nextInt(5)]
                                val duration = listOf(25, 30, 35, 40, 45, 50, 55)[rng.nextInt(7)]
                                val totalM = startH * 60 + startM + duration
                                val endH = ((totalM / 60 - 1) % 12) + 1
                                val endM = totalM % 60
                                val event = listOf("football match", "music lesson", "bus journey", "science club", "film")[rng.nextInt(5)]
                                MathQuestion(
                                    id = id,
                                    categoryId = "time_clocks",
                                    level = 5,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                    prompt = "Work out the duration in minutes",
                                    focusText = "A $event starts at ${formatDigital(startH, startM)} and finishes at ${formatDigital(endH, endM)}.",
                                    visual = QuestionVisual.DualClockDiagram(startHour = startH, startMinute = startM, endHour = endH, endMinute = endM),
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = duration.toString(),
                                    unitSuffix = "mins",
                                    explanation = "From ${formatDigital(startH, startM)} to ${formatDigital(endH, endM)} is $duration minutes."
                                )
                            }
                            1 -> {
                                val hrs = rng.nextInt(2, 5)
                                val extraMins = listOf(10, 15, 20, 25, 35, 40, 45)[rng.nextInt(7)]
                                val totalMins = hrs * 60 + extraMins
                                MathQuestion(
                                    id = id,
                                    categoryId = "time_clocks",
                                    level = 5,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                    prompt = "Convert hours and minutes into minutes",
                                    expression = "$hrs hr $extraMins min = ? mins",
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = totalMins.toString(),
                                    unitSuffix = "mins",
                                    explanation = "$hrs × 60 = ${hrs * 60} mins, plus $extraMins = $totalMins mins."
                                )
                            }
                            else -> {
                                val days = rng.nextInt(4, 8)
                                val hours = days * 24
                                MathQuestion(
                                    id = id,
                                    categoryId = "time_clocks",
                                    level = 5,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.82, targetScale),
                                    prompt = "Convert time units",
                                    focusText = "1 day = 24 hours",
                                    expression = "$days days = ? hours",
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = hours.toString(),
                                    unitSuffix = "hrs",
                                    explanation = "$days × 24 = $hours hours."
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun generateUkMoney(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val pool = when (tier) {
                    0 -> listOf(1, 2, 5)
                    1 -> listOf(1, 2, 5, 10)
                    else -> listOf(2, 5, 10)
                }
                val count = when (tier) {
                    0 -> rng.nextInt(2, 4)
                    1 -> rng.nextInt(3, 5)
                    else -> rng.nextInt(4, 6)
                }
                val coins = if (tier == 2) {
                    (listOf(10, 5) + List(count - 2) { pool[rng.nextInt(pool.size)] }).sortedDescending()
                } else {
                    List(count) { pool[rng.nextInt(pool.size)] }.sortedDescending()
                }
                val total = coins.sum()
                val frac = when (tier) {
                    0 -> 0.16 + (count - 2) * 0.12
                    1 -> 0.50 + (count - 3) * 0.10
                    else -> 0.80 + (count - 4) * 0.10
                }
                MathQuestion(
                    id = id,
                    categoryId = "uk_money",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "How much money is here in pence?",
                    visual = QuestionVisual.UkCoinsDiagram(coins),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = total.toString(),
                    unitSuffix = "p",
                    explanation = "Adding the coins gives ${total}p."
                )
            }
            2 -> {
                // Keep L2 strictly under £1 (<= 95p) so L3 cleanly introduces Pounds & Pence!
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val pool = if (tier == 0) listOf(10, 20, 50) else listOf(5, 10, 20, 50)
                var coins: List<Int>
                var total: Int
                var tries = 0
                do {
                    val count = when (tier) {
                        0 -> rng.nextInt(2, 4)
                        1 -> rng.nextInt(3, 5)
                        else -> 4
                    }
                    coins = if (tier == 2) {
                        (listOf(5, listOf(20, 50)[rng.nextInt(2)]) + List(count - 2) { listOf(10, 20, 50)[rng.nextInt(3)] }).sortedDescending()
                    } else {
                        List(count) { pool[rng.nextInt(pool.size)] }.sortedDescending()
                    }
                    total = coins.sum()
                    tries++
                } while ((total > 95 || (tier == 2 && total % 10 == 0)) && tries < 30)
                if (total > 95) {
                    coins = if (tier == 0) listOf(50, 20, 10) else listOf(50, 20, 10, 5)
                    total = coins.sum()
                }
                val frac = when (tier) {
                    0 -> 0.20
                    1 -> if (total % 10 == 0) 0.48 else 0.58
                    else -> 0.84
                }
                MathQuestion(
                    id = id,
                    categoryId = "uk_money",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Count all the UK coins (in pence)!",
                    visual = QuestionVisual.UkCoinsDiagram(coins),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = total.toString(),
                    unitSuffix = "p",
                    explanation = "The coins add up to ${total}p."
                )
            }
            3 -> {
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        val poundCoins = listOf(listOf(100), listOf(200))[rng.nextInt(2)]
                        val extra = List(rng.nextInt(1, 3)) { listOf(10, 20, 50)[rng.nextInt(3)] }
                        val coins = (poundCoins + extra).sortedDescending()
                        val totalPence = coins.sum()
                        val correct = formatPounds(totalPence)
                        val distractors = linkedSetOf(
                            formatPounds(totalPence + 10),
                            formatPounds((totalPence - 10).coerceAtLeast(10)),
                            formatPounds(totalPence + 50),
                            formatPounds(totalPence + 20),
                            formatPounds((totalPence - 20).coerceAtLeast(10))
                        ).filter { it != correct }.take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "uk_money",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "What is the total amount of money?",
                            visual = QuestionVisual.UkCoinsDiagram(coins),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "All the coins together make $correct."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val noteChoices = listOf(listOf(5), listOf(10), listOf(20))
                            val notes = noteChoices[rng.nextInt(noteChoices.size)]
                            val extraCoins = List(2) { listOf(10, 20, 50, 100)[rng.nextInt(4)] }.sortedDescending()
                            val totalPence = notes.sum() * 100 + extraCoins.sum()
                            val correct = formatPounds(totalPence)
                            val distractors = linkedSetOf(
                                formatPounds(totalPence + 100),
                                formatPounds((totalPence - 100).coerceAtLeast(100)),
                                formatPounds(totalPence + 50),
                                formatPounds(totalPence + 20),
                                formatPounds((totalPence - 50).coerceAtLeast(100))
                            ).filter { it != correct }.take(3)
                            MathQuestion(
                                id = id,
                                categoryId = "uk_money",
                                level = 3,
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Count the UK notes and coins altogether",
                                visual = QuestionVisual.UkCoinsDiagram(coinsPence = extraCoins, notesPounds = notes),
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = (distractors + correct).shuffled(rng),
                                explanation = "Notes = £${notes.sum()}.00 plus ${formatPounds(extraCoins.sum())} in coins = $correct."
                            )
                        } else {
                            val poundCoins = listOf(200, 100)
                            val extra = List(rng.nextInt(2, 4)) { listOf(5, 10, 20, 50)[rng.nextInt(4)] }
                            val coins = (poundCoins + extra).sortedDescending()
                            val totalPence = coins.sum()
                            val correct = formatPounds(totalPence)
                            val distractors = linkedSetOf(
                                formatPounds(totalPence + 10),
                                formatPounds((totalPence - 10).coerceAtLeast(10)),
                                formatPounds(totalPence + 50),
                                formatPounds(totalPence + 20),
                                formatPounds((totalPence - 20).coerceAtLeast(10))
                            ).filter { it != correct }.take(3)
                            MathQuestion(
                                id = id,
                                categoryId = "uk_money",
                                level = 3,
                                relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                prompt = "What is the total amount of money?",
                                visual = QuestionVisual.UkCoinsDiagram(coins),
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = (distractors + correct).shuffled(rng),
                                explanation = "All the coins together make $correct."
                            )
                        }
                    }
                    else -> {
                        val noteChoices = listOf(listOf(10, 5), listOf(20, 5), listOf(20, 10))
                        val notes = noteChoices[rng.nextInt(noteChoices.size)]
                        val extraCoins = List(3) { listOf(5, 10, 20, 50, 100)[rng.nextInt(5)] }.sortedDescending()
                        val totalPence = notes.sum() * 100 + extraCoins.sum()
                        val correct = formatPounds(totalPence)
                        val distractors = linkedSetOf(
                            formatPounds(totalPence + 100),
                            formatPounds((totalPence - 100).coerceAtLeast(100)),
                            formatPounds(totalPence + 50),
                            formatPounds(totalPence + 20),
                            formatPounds((totalPence - 50).coerceAtLeast(100))
                        ).filter { it != correct }.take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "uk_money",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                            prompt = "Count the UK notes and coins altogether",
                            visual = QuestionVisual.UkCoinsDiagram(coinsPence = extraCoins, notesPounds = notes),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "Notes = £${notes.sum()}.00 plus ${formatPounds(extraCoins.sum())} in coins = $correct."
                        )
                    }
                }
            }
            4 -> {
                val items = listOf("sticker", "apple", "pencil", "badge", "notebook", "rubber", "bookmark", "lollipop")
                val item = items[rng.nextInt(items.size)]
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val cost = when (tier) {
                    0 -> rng.nextInt(1, 10) * 10
                    1 -> rng.nextInt(1, 9) * 10 + 5
                    else -> rng.nextInt(12, 89).let { if (it % 5 == 0) it + 2 else it }
                }
                val change = 100 - cost
                val frac = when (tier) {
                    0 -> 0.18
                    1 -> 0.52
                    else -> 0.86
                }
                MathQuestion(
                    id = id,
                    categoryId = "uk_money",
                    level = 4,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Work out the change in pence",
                    focusText = "${articleFor(item, capitalize = true)} $item costs ${cost}p. You pay with £1.",
                    visual = QuestionVisual.UkCoinsDiagram(listOf(100)),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = change.toString(),
                    unitSuffix = "p",
                    explanation = "£1 is 100p. 100p − ${cost}p = ${change}p."
                )
            }
            else -> {
                val items = listOf("book", "board game", "football", "water bottle", "puzzle", "art set", "racket", "backpack")
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        val item = items[rng.nextInt(items.size)]
                        val costPence = rng.nextInt(10, 46) * 10 // £1.00 .. £4.50 in 10p steps
                        val changePence = 500 - costPence
                        val correct = formatPounds(changePence)
                        val distractors = linkedSetOf(
                            formatPounds(changePence + 10),
                            formatPounds((changePence - 10).coerceAtLeast(10)),
                            formatPounds(changePence + 100),
                            formatPounds(changePence + 50),
                            formatPounds((changePence - 50).coerceAtLeast(10))
                        ).filter { it != correct }.take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "uk_money",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Work out your change",
                            focusText = "${articleFor(item, capitalize = true)} $item costs ${formatPounds(costPence)}. You pay with this £5 note.",
                            visual = QuestionVisual.UkCoinsDiagram(coinsPence = emptyList(), notesPounds = listOf(5)),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "£5.00 − ${formatPounds(costPence)} = $correct."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val item = items[rng.nextInt(items.size)]
                            val costPence = rng.nextInt(25, 190) * 5 // £1.25 .. £9.45
                            val changePence = 1000 - costPence
                            val correct = formatPounds(changePence)
                            val distractors = linkedSetOf(
                                formatPounds(changePence + 10),
                                formatPounds((changePence - 10).coerceAtLeast(5)),
                                formatPounds(changePence + 100),
                                formatPounds(changePence + 50),
                                formatPounds((changePence - 50).coerceAtLeast(5))
                            ).filter { it != correct }.take(3)
                            MathQuestion(
                                id = id,
                                categoryId = "uk_money",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                prompt = "Work out your change",
                                focusText = "${articleFor(item, capitalize = true)} $item costs ${formatPounds(costPence)}. You pay with this £10 note.",
                                visual = QuestionVisual.UkCoinsDiagram(coinsPence = emptyList(), notesPounds = listOf(10)),
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = (distractors + correct).shuffled(rng),
                                explanation = "£10.00 − ${formatPounds(costPence)} = $correct."
                            )
                        } else {
                            val picked = items.shuffled(rng).take(2)
                            val p1 = rng.nextInt(30, 140) * 5
                            val p2 = rng.nextInt(25, 130) * 5
                            val total = p1 + p2
                            val correct = formatPounds(total)
                            val distractors = linkedSetOf(
                                formatPounds(total + 100),
                                formatPounds((total - 100).coerceAtLeast(10)),
                                formatPounds(total + 50),
                                formatPounds((total - 50).coerceAtLeast(10)),
                                formatPounds(total + 20)
                            ).filter { it != correct }.take(3)
                            MathQuestion(
                                id = id,
                                categoryId = "uk_money",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Work out the total cost",
                                focusText = "You buy ${articleFor(picked[0])} ${picked[0]} (${formatPounds(p1)}) and ${articleFor(picked[1])} ${picked[1]} (${formatPounds(p2)}).",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = (distractors + correct).shuffled(rng),
                                explanation = "${formatPounds(p1)} + ${formatPounds(p2)} = $correct."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val picked = items.shuffled(rng).take(2)
                            val p1 = rng.nextInt(30, 140) * 5 // £1.50 .. £6.95
                            val p2 = rng.nextInt(25, 130) * 5 // £1.25 .. £6.45
                            val total = p1 + p2
                            val ansPence = 2000 - total
                            val correct = formatPounds(ansPence)
                            val distractors = linkedSetOf(
                                formatPounds(ansPence + 100),
                                formatPounds((ansPence - 100).coerceAtLeast(10)),
                                formatPounds(ansPence + 50),
                                formatPounds((ansPence - 50).coerceAtLeast(10)),
                                formatPounds(ansPence + 20)
                            ).filter { it != correct }.take(3)
                            MathQuestion(
                                id = id,
                                categoryId = "uk_money",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.90, targetScale),
                                prompt = "Work out your change",
                                focusText = "You buy ${articleFor(picked[0])} ${picked[0]} (${formatPounds(p1)}) and ${articleFor(picked[1])} ${picked[1]} (${formatPounds(p2)}) and pay with this £20 note.",
                                visual = QuestionVisual.UkCoinsDiagram(coinsPence = emptyList(), notesPounds = listOf(20)),
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = (distractors + correct).shuffled(rng),
                                explanation = "Total is ${formatPounds(p1)} + ${formatPounds(p2)} = ${formatPounds(total)}. £20.00 − ${formatPounds(total)} = $correct."
                            )
                        } else {
                            val item = items[rng.nextInt(items.size)]
                            val costPence = rng.nextInt(225, 1895).let { if (it % 5 == 0) it + 2 else it }
                            val changePence = 2000 - costPence
                            val correct = formatPounds(changePence)
                            val distractors = linkedSetOf(
                                formatPounds(changePence + 10),
                                formatPounds((changePence - 10).coerceAtLeast(5)),
                                formatPounds(changePence + 100),
                                formatPounds(changePence + 50),
                                formatPounds((changePence - 50).coerceAtLeast(5))
                            ).filter { it != correct }.take(3)
                            MathQuestion(
                                id = id,
                                categoryId = "uk_money",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                                prompt = "Work out your change",
                                focusText = "${articleFor(item, capitalize = true)} $item costs ${formatPounds(costPence)}. You pay with this £20 note.",
                                visual = QuestionVisual.UkCoinsDiagram(coinsPence = emptyList(), notesPounds = listOf(20)),
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = (distractors + correct).shuffled(rng),
                                explanation = "£20.00 − ${formatPounds(costPence)} = $correct."
                            )
                        }
                    }
                }
            }
        }
    }

    private fun articleFor(noun: String, capitalize: Boolean = false): String {
        val base = if (noun.firstOrNull()?.lowercaseChar()?.let { it in "aeiou" } == true) "an" else "a"
        return if (capitalize) base.replaceFirstChar { it.uppercase() } else base
    }

    private fun formatDigital(hour: Int, minute: Int): String =
        "$hour:${minute.toString().padStart(2, '0')}"

    private fun formatPounds(pence: Int): String {
        val p = pence / 100
        val rem = pence % 100
        return "£$p.${rem.toString().padStart(2, '0')}"
    }

    private fun formatDecimalClean(value: Int, divisor: Int): String {
        val whole = value / divisor
        val frac = value % divisor
        if (frac == 0) return whole.toString()
        val width = divisor.toString().length - 1
        val fracStr = frac.toString().padStart(width, '0').trimEnd('0')
        return "$whole.$fracStr"
    }
}
