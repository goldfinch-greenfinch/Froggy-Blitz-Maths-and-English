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
                val tens = rng.nextInt(1, 4)
                val ones = rng.nextInt(0, 10)
                val value = tens * 10 + ones
                val tensLabel = if (tens == 1) "1 ten" else "$tens tens"
                val onesLabel = if (ones == 1) "1 one" else "$ones ones"
                MathQuestion(
                    id = id,
                    categoryId = "place_value",
                    level = 1,
                    relativeScale = (0.18 + (tens * 0.12) + (ones * 0.04)).coerceIn(0.15, 0.90),
                    prompt = "What number do the tens and ones show?",
                    visual = QuestionVisual.BaseTenBlocks(hundreds = 0, tens = tens, ones = ones),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    explanation = "$tensLabel and $onesLabel make $value."
                )
            }
            2 -> {
                val tens = rng.nextInt(4, 10)
                val ones = rng.nextInt(0, 10)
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
                    relativeScale = if (ones == 0) 0.30 else (0.45 + ones * 0.05).coerceAtMost(0.92),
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
                    prompt = "What is the value of the digit $digit in $num?",
                    expression = "$num",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "In $num, the digit $digit is in the $colName column, so it is worth $ans."
                )
            }
            4 -> {
                val a = rng.nextInt(105, 945)
                val b = when {
                    rng.nextInt(7) == 0 -> a // ~14% equal
                    targetScale >= 0.68 -> {
                        // Close or digit-swapped comparison for genuine KS2 challenge
                        val h = a / 100
                        val t = (a / 10) % 10
                        val o = a % 10
                        if (t != o && rng.nextBoolean()) {
                            h * 100 + o * 10 + t
                        } else {
                            (a + rng.nextInt(-18, 19).let { if (it == 0) 6 else it }).coerceIn(10, 999)
                        }
                    }
                    else -> {
                        val diff = rng.nextInt(-180, 181).let { if (it == 0) 45 else it }
                        (a + diff).coerceIn(10, 999)
                    }
                }
                val correct = when {
                    a < b -> "<"
                    a > b -> ">"
                    else -> "="
                }
                val close = abs(a - b) <= 20
                MathQuestion(
                    id = id,
                    categoryId = "place_value",
                    level = 4,
                    relativeScale = if (close) 0.80 else 0.46,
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
                    prompt = "Round $n to the nearest $roundToLabel",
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
                val useClue = rng.nextInt(3) == 0
                if (useClue) {
                    val clues = listOf(
                        Triple("Which shape has 3 straight sides?", "Triangle", "A triangle has 3 straight sides and 3 corners."),
                        Triple("Which shape is completely round with 1 curved side?", "Circle", "A circle is round with 1 curved edge and no corners."),
                        Triple("Which shape has 4 equal sides?", "Square", "A square has 4 sides that are all the same length."),
                        Triple("Which shape has 2 long sides and 2 short sides?", "Rectangle", "A rectangle has 2 pairs of opposite equal sides."),
                        Triple("Which shape has 5 straight sides?", "Pentagon", "A pentagon has 5 straight sides."),
                        Triple("Which shape has 6 straight sides?", "Hexagon", "A hexagon has 6 straight sides.")
                    )
                    val pool = if (targetScale < 0.55) clues.take(4) else clues
                    val (prompt, correct, exp) = pool[rng.nextInt(pool.size)]
                    val distractors = allL1Shapes.map { it.displayName }.filter { it != correct }.shuffled(rng).take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "shapes_geometry",
                        level = 1,
                        relativeScale = 0.52,
                        prompt = prompt,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = exp
                    )
                } else {
                    val pool = if (targetScale < 0.58) baseShapes else allL1Shapes
                    val target = pool[rng.nextInt(pool.size)]
                    val distractors = allL1Shapes.filter { it != target }.shuffled(rng).take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "shapes_geometry",
                        level = 1,
                        relativeScale = if (target == ShapeType.CIRCLE || target == ShapeType.TRIANGLE) 0.28 else 0.48,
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
                val target = polygons[rng.nextInt(polygons.size)]
                when (rng.nextInt(3)) {
                    0 -> {
                        val distractors = polygons.filter { it != target }.shuffled(rng).take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 2,
                            relativeScale = if (target.sides >= 5) 0.72 else 0.42,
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
                            relativeScale = (0.35 + target.sides * 0.06).coerceAtMost(0.88),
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
                            relativeScale = (0.38 + target.sides * 0.06).coerceAtMost(0.90),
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
                val useNumberPrompt = targetScale >= 0.50 && rng.nextBoolean()
                val angleChoice = rng.nextInt(if (includeStraight) 4 else 3)
                val (deg, label, scale) = when (angleChoice) {
                    0 -> Triple(90, "Right angle", 0.35)
                    1 -> Triple(rng.nextInt(20, 80), "Acute angle", 0.62)
                    2 -> Triple(rng.nextInt(102, 168), "Obtuse angle", 0.72)
                    else -> Triple(180, "Straight angle", 0.78)
                }
                val choices = if (includeStraight) {
                    listOf("Acute angle", "Right angle", "Obtuse angle", "Straight angle")
                } else {
                    listOf("Acute angle", "Right angle", "Obtuse angle")
                }
                if (useNumberPrompt) {
                    MathQuestion(
                        id = id,
                        categoryId = "shapes_geometry",
                        level = 3,
                        relativeScale = (scale + 0.08).coerceAtMost(0.92),
                        prompt = "An angle measures ${deg}°. What type of angle is it?",
                        expression = "${deg}°",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = label,
                        choices = choices,
                        explanation = "A $deg° angle is a ${label.lowercase()}."
                    )
                } else {
                    MathQuestion(
                        id = id,
                        categoryId = "shapes_geometry",
                        level = 3,
                        relativeScale = scale,
                        prompt = "What type of angle is this?",
                        visual = QuestionVisual.AngleDiagram(degrees = deg),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = label,
                        choices = choices,
                        explanation = "A $deg° angle is a ${label.lowercase()}."
                    )
                }
            }
            4 -> {
                when (rng.nextInt(3)) {
                    0 -> {
                        val s = rng.nextInt(3, 15)
                        val perimeter = s * 4
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 4,
                            relativeScale = (0.38 + s * 0.03).coerceAtMost(0.82),
                            prompt = "Each side of this square is $s cm. What is its perimeter?",
                            visual = QuestionVisual.ShapeDiagram(
                                shapeType = ShapeType.SQUARE,
                                widthLabel = "$s cm"
                            ),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = perimeter.toString(),
                            unitSuffix = "cm",
                            explanation = "Perimeter of a square = 4 × $s = $perimeter cm."
                        )
                    }
                    1 -> {
                        val poly = listOf(ShapeType.TRIANGLE, ShapeType.PENTAGON, ShapeType.HEXAGON)[rng.nextInt(3)]
                        val s = rng.nextInt(3, 12)
                        val perimeter = s * poly.sides
                        val polyLabel = if (poly == ShapeType.TRIANGLE) "equilateral triangle" else "regular ${poly.displayName.lowercase()}"
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 4,
                            relativeScale = (0.50 + poly.sides * 0.05).coerceAtMost(0.90),
                            prompt = "Every side of this $polyLabel is $s cm. What is its perimeter?",
                            visual = QuestionVisual.ShapeDiagram(
                                shapeType = poly,
                                widthLabel = "$s cm"
                            ),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = perimeter.toString(),
                            unitSuffix = "cm",
                            explanation = "${poly.sides} equal sides × $s cm = $perimeter cm."
                        )
                    }
                    else -> {
                        val w = rng.nextInt(4, 14)
                        val h = rng.nextInt(2, 10).let { if (it == w) it + 1 else it }
                        val perimeter = 2 * (w + h)
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 4,
                            relativeScale = (0.48 + (w + h) * 0.02).coerceAtMost(0.92),
                            prompt = "What is the perimeter of this rectangle?",
                            visual = QuestionVisual.ShapeDiagram(
                                shapeType = ShapeType.RECTANGLE,
                                widthLabel = "$w cm",
                                heightLabel = "$h cm"
                            ),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = perimeter.toString(),
                            unitSuffix = "cm",
                            explanation = "Perimeter = $w + $h + $w + $h = $perimeter cm."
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
                                prompt = "Each side of this square is $s cm. What is its area?",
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
                                prompt = "Calculate the area of this rectangle!",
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
                        val w = rng.nextInt(4, 13)
                        val h = rng.nextInt(3, 10).let { if (it == w) it + 1 else it }
                        val area = w * h
                        MathQuestion(
                            id = id,
                            categoryId = "shapes_geometry",
                            level = 5,
                            relativeScale = 0.90,
                            prompt = "This rectangle has an area of $area cm² and width $w cm. What is its height?",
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
                }
            }
        }
    }

    fun generateMeasurementLength(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val objects = listOf("pencil", "caterpillar", "crayon", "ribbon", "paintbrush", "leaf", "twig", "feather")
        val obj = objects[rng.nextInt(objects.size)]
        return when (level) {
            1 -> {
                val len = rng.nextInt(2, 12)
                MathQuestion(
                    id = id,
                    categoryId = "measurement_length",
                    level = 1,
                    relativeScale = (0.20 + len * 0.05).coerceAtMost(0.75),
                    prompt = "How long is the $obj?",
                    visual = QuestionVisual.RulerDiagram(maxCm = 12, startCm = 0f, endCm = len.toFloat(), objectLabel = obj),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = len.toString(),
                    unitSuffix = "cm",
                    explanation = "The $obj starts at 0 cm and reaches $len cm."
                )
            }
            2 -> {
                val askMm = targetScale >= 0.55 && rng.nextBoolean()
                if (askMm) {
                    val whole = rng.nextInt(2, 11)
                    val half = rng.nextBoolean()
                    val endVal = whole + if (half) 0.5f else 0f
                    val mm = whole * 10 + if (half) 5 else 0
                    val cmText = if (half) "$whole.5 cm" else "$whole cm"
                    MathQuestion(
                        id = id,
                        categoryId = "measurement_length",
                        level = 2,
                        relativeScale = if (half) 0.80 else 0.58,
                        prompt = "Measure the $obj in millimetres (mm)! (1 cm = 10 mm)",
                        visual = QuestionVisual.RulerDiagram(maxCm = 12, startCm = 0f, endCm = endVal, objectLabel = obj),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = mm.toString(),
                        unitSuffix = "mm",
                        explanation = "The $obj reaches $cmText, which is $mm mm."
                    )
                } else {
                    val whole = rng.nextInt(1, 11)
                    val half = if (targetScale >= 0.30) true else rng.nextBoolean()
                    val endVal = whole + if (half) 0.5f else 0f
                    val ansStr = if (half) "$whole.5" else "$whole"
                    MathQuestion(
                        id = id,
                        categoryId = "measurement_length",
                        level = 2,
                        relativeScale = if (half) 0.68 else 0.36,
                        prompt = "Measure the $obj carefully in cm!",
                        visual = QuestionVisual.RulerDiagram(maxCm = 12, startCm = 0f, endCm = endVal, objectLabel = obj),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ansStr,
                        allowDecimal = true,
                        unitSuffix = "cm",
                        explanation = "The $obj measures $ansStr cm on the ruler."
                    )
                }
            }
            3 -> {
                val useHalf = targetScale >= 0.72 && rng.nextBoolean()
                val start = rng.nextInt(1, 6)
                val maxLen = (12 - start).coerceAtMost(7)
                val wholeLen = rng.nextInt(2, maxLen + 1)
                val endFloat = start + wholeLen + if (useHalf && start + wholeLen < 12) 0.5f else 0f
                val actualHalf = endFloat != (start + wholeLen).toFloat()
                val ansStr = if (actualHalf) "$wholeLen.5" else "$wholeLen"
                val endLabel = if (actualHalf) "${start + wholeLen}.5 cm" else "${start + wholeLen} cm"
                MathQuestion(
                    id = id,
                    categoryId = "measurement_length",
                    level = 3,
                    relativeScale = (0.52 + start * 0.06 + if (actualHalf) 0.14 else 0.0).coerceAtMost(0.94),
                    prompt = "Look closely! How long is the $obj?",
                    visual = QuestionVisual.RulerDiagram(maxCm = 12, startCm = start.toFloat(), endCm = endFloat, objectLabel = obj),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ansStr,
                    allowDecimal = actualHalf,
                    unitSuffix = "cm",
                    explanation = "It goes from $start cm to $endLabel, so $endLabel − $start cm = $ansStr cm."
                )
            }
            4 -> {
                // Clean length unit conversions (cm <-> mm and m <-> cm), no longer duplicating Capacity Jugs!
                when (rng.nextInt(4)) {
                    0 -> {
                        val cm = rng.nextInt(2, 26)
                        val mm = cm * 10
                        MathQuestion(
                            id = id,
                            categoryId = "measurement_length",
                            level = 4,
                            relativeScale = 0.48,
                            prompt = "Convert centimetres into millimetres",
                            expression = "$cm cm = ? mm",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = mm.toString(),
                            unitSuffix = "mm",
                            explanation = "1 cm = 10 mm, so $cm cm = $mm mm."
                        )
                    }
                    1 -> {
                        val cm = rng.nextInt(2, 25)
                        val mm = cm * 10
                        MathQuestion(
                            id = id,
                            categoryId = "measurement_length",
                            level = 4,
                            relativeScale = 0.56,
                            prompt = "Convert millimetres into centimetres",
                            expression = "$mm mm = ? cm",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = cm.toString(),
                            unitSuffix = "cm",
                            explanation = "Divide by 10: $mm mm = $cm cm."
                        )
                    }
                    2 -> {
                        val metres = rng.nextInt(2, 13)
                        val cm = metres * 100
                        MathQuestion(
                            id = id,
                            categoryId = "measurement_length",
                            level = 4,
                            relativeScale = 0.50,
                            prompt = "Convert metres into centimetres",
                            expression = "$metres m = ? cm",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = cm.toString(),
                            unitSuffix = "cm",
                            explanation = "1 m = 100 cm, so $metres m = $cm cm."
                        )
                    }
                    else -> {
                        val metres = rng.nextInt(2, 12)
                        val cm = metres * 100
                        MathQuestion(
                            id = id,
                            categoryId = "measurement_length",
                            level = 4,
                            relativeScale = 0.62,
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
            else -> {
                when (rng.nextInt(3)) {
                    0 -> {
                        // km -> m with rich decimal steps (0.5, 1.25, 1.5, 2.75, 3.2, etc.)
                        val quarterSteps = listOf(2, 3, 5, 6, 7, 9, 10, 11, 13, 14, 15, 18, 22, 25)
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
                            relativeScale = 0.80,
                            prompt = "Convert $kmStr km into metres",
                            expression = "$kmStr km = ? m",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = m.toString(),
                            unitSuffix = "m",
                            explanation = "1 km = 1,000 m, so $kmStr km = $m m."
                        )
                    }
                    1 -> {
                        // Decimal metres -> cm
                        val cm = rng.nextInt(11, 69).let { if (it % 10 == 0) it + 5 else it } * 10
                        val mStr = formatDecimalClean(cm, 100)
                        MathQuestion(
                            id = id,
                            categoryId = "measurement_length",
                            level = 5,
                            relativeScale = 0.72,
                            prompt = "Convert $mStr m into centimetres",
                            expression = "$mStr m = ? cm",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = cm.toString(),
                            unitSuffix = "cm",
                            explanation = "1 m = 100 cm, so $mStr m = $cm cm."
                        )
                    }
                    else -> {
                        // Mixed-unit length word problem
                        val totalMetres = rng.nextInt(2, 5)
                        val cutCm = rng.nextInt(4, 15) * 10 + listOf(0, 5)[rng.nextInt(2)]
                        val leftCm = totalMetres * 100 - cutCm
                        val item = listOf("ribbon", "rope", "string", "plank of wood")[rng.nextInt(4)]
                        MathQuestion(
                            id = id,
                            categoryId = "measurement_length",
                            level = 5,
                            relativeScale = 0.88,
                            prompt = "A $item is $totalMetres m long. You cut off $cutCm cm. How many cm are left?",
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
                val half = when {
                    targetScale < 0.35 -> rng.nextInt(4) == 0
                    targetScale > 0.65 -> rng.nextInt(4) != 0
                    else -> rng.nextBoolean()
                }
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
                    relativeScale = if (half) 0.58 else 0.25,
                    prompt = "What time does the clock show?",
                    visual = QuestionVisual.AnalogueClock(hour = hour, minute = min),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = choices,
                    explanation = "The clock shows $correct."
                )
            }
            2 -> {
                val quarterTo = when {
                    targetScale < 0.38 -> rng.nextInt(4) == 0
                    targetScale > 0.62 -> rng.nextInt(4) != 0
                    else -> rng.nextBoolean()
                }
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
                    relativeScale = if (quarterTo) 0.78 else 0.50,
                    prompt = "Read the clock!",
                    visual = QuestionVisual.AnalogueClock(hour = hour, minute = min),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = choices,
                    explanation = "The minute hand points to ${if (quarterTo) "9" else "3"}, which is $correct."
                )
            }
            3 -> {
                val min = listOf(5, 10, 20, 25, 35, 40, 50, 55)[rng.nextInt(8)]
                val correct = formatDigital(hour, min)
                val wrong1 = formatDigital(hour, (min + 5) % 60)
                val wrong2 = formatDigital(hour, (min + 55) % 60)
                val wrong3 = formatDigital((hour % 12) + 1, min)
                MathQuestion(
                    id = id,
                    categoryId = "time_clocks",
                    level = 3,
                    relativeScale = if (min > 30) 0.80 else 0.55,
                    prompt = "Match the analogue clock to digital time",
                    visual = QuestionVisual.AnalogueClock(hour = hour, minute = min),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = linkedSetOf(correct, wrong1, wrong2, wrong3).shuffled(rng),
                    explanation = "The clock shows $correct."
                )
            }
            4 -> {
                val useRomanClock = rng.nextFloat() < 0.42f
                if (useRomanClock) {
                    val min = rng.nextInt(0, 12) * 5
                    val correct = formatDigital(hour, min)
                    val w1 = formatDigital(hour, (min + 5) % 60)
                    val w2 = formatDigital(hour, (min + 55) % 60)
                    val w3 = formatDigital((hour % 12) + 1, min)
                    MathQuestion(
                        id = id,
                        categoryId = "time_clocks",
                        level = 4,
                        relativeScale = 0.78,
                        prompt = "Read the time on this Roman numeral clock!",
                        visual = QuestionVisual.AnalogueClock(hour = hour, minute = min, useRomanNumerals = true),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = linkedSetOf(correct, w1, w2, w3).shuffled(rng),
                        explanation = "Reading the Roman numerals (I to XII) shows $correct."
                    )
                } else {
                    val min = rng.nextInt(1, 59).let { if (it % 5 == 0) it + 1 else it }
                    val correct = formatDigital(hour, min)
                    val w1 = formatDigital(hour, (min + 2) % 60)
                    val w2 = formatDigital(hour, (min + 58) % 60)
                    val w3 = formatDigital(hour, (min + 5) % 60)
                    MathQuestion(
                        id = id,
                        categoryId = "time_clocks",
                        level = 4,
                        relativeScale = 0.85,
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
                when (rng.nextInt(4)) {
                    0 -> {
                        // 12h pm -> 24h
                        val pmHour = rng.nextInt(1, 12)
                        val min = rng.nextInt(0, 12) * 5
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
                            relativeScale = if (min == 0) 0.55 else 0.78,
                            prompt = "Write ${formatDigital(pmHour, min)} pm in 24-hour time",
                            visual = QuestionVisual.AnalogueClock(hour = pmHour, minute = min),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "For afternoon (pm) times, add 12 to the hour: $pmHour + 12 = $h24, giving $correct."
                        )
                    }
                    1 -> {
                        // 24h -> 12h pm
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
                            relativeScale = 0.76,
                            prompt = "What is $time24 in 12-hour clock time?",
                            expression = time24,
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "Subtract 12 from $h24: $h24 − 12 = $pmHour, so $time24 is $correct."
                        )
                    }
                    2 -> {
                        // Duration problem (minutes elapsed, crossing hour boundary at higher scale)
                        val startH = rng.nextInt(1, 11)
                        val startM = listOf(10, 15, 20, 25, 30, 35, 40, 45, 50)[rng.nextInt(9)]
                        val duration = listOf(15, 20, 25, 30, 35, 40, 45, 50, 55)[rng.nextInt(9)]
                        val totalM = startH * 60 + startM + duration
                        val endH = ((totalM / 60 - 1) % 12) + 1
                        val endM = totalM % 60
                        val event = listOf("football match", "music lesson", "bus journey", "science club", "film")[rng.nextInt(5)]
                        MathQuestion(
                            id = id,
                            categoryId = "time_clocks",
                            level = 5,
                            relativeScale = if (startM + duration >= 60) 0.90 else 0.70,
                            prompt = "A $event starts at ${formatDigital(startH, startM)} and finishes at ${formatDigital(endH, endM)}. How many minutes long is it?",
                            visual = QuestionVisual.AnalogueClock(hour = startH, minute = startM),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = duration.toString(),
                            unitSuffix = "mins",
                            explanation = "From ${formatDigital(startH, startM)} to ${formatDigital(endH, endM)} is $duration minutes."
                        )
                    }
                    else -> {
                        // UK Y4 statutory time unit conversions (secs <-> mins, mins <-> hours, hours <-> days)
                        when (rng.nextInt(4)) {
                            0 -> {
                                val mins = rng.nextInt(2, 9)
                                val secs = mins * 60
                                MathQuestion(
                                    id = id,
                                    categoryId = "time_clocks",
                                    level = 5,
                                    relativeScale = 0.68,
                                    prompt = "Convert minutes to seconds (1 minute = 60 seconds)",
                                    expression = "$mins mins = ? secs",
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = secs.toString(),
                                    unitSuffix = "secs",
                                    explanation = "$mins × 60 = $secs seconds."
                                )
                            }
                            1 -> {
                                val mins = rng.nextInt(2, 10)
                                val secs = mins * 60
                                MathQuestion(
                                    id = id,
                                    categoryId = "time_clocks",
                                    level = 5,
                                    relativeScale = 0.72,
                                    prompt = "Convert seconds to minutes",
                                    expression = "$secs secs = ? mins",
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = mins.toString(),
                                    unitSuffix = "mins",
                                    explanation = "$secs ÷ 60 = $mins minutes."
                                )
                            }
                            2 -> {
                                val hrs = rng.nextInt(1, 5)
                                val extraMins = listOf(10, 15, 20, 25, 30, 40, 45)[rng.nextInt(7)]
                                val totalMins = hrs * 60 + extraMins
                                val hrWord = if (hrs == 1) "hour" else "hours"
                                MathQuestion(
                                    id = id,
                                    categoryId = "time_clocks",
                                    level = 5,
                                    relativeScale = 0.80,
                                    prompt = "How many minutes altogether in $hrs $hrWord and $extraMins minutes?",
                                    expression = "$hrs hr $extraMins min = ? mins",
                                    inputMode = InputMode.NUMBER_PAD,
                                    correctAnswer = totalMins.toString(),
                                    unitSuffix = "mins",
                                    explanation = "$hrs × 60 = ${hrs * 60} mins, plus $extraMins = $totalMins mins."
                                )
                            }
                            else -> {
                                val days = rng.nextInt(2, 6)
                                val hours = days * 24
                                MathQuestion(
                                    id = id,
                                    categoryId = "time_clocks",
                                    level = 5,
                                    relativeScale = 0.78,
                                    prompt = "How many hours are there in $days full days? (1 day = 24 hours)",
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
                val pool = if (targetScale < 0.42) listOf(1, 2, 5) else listOf(1, 2, 5, 10)
                val count = rng.nextInt(2, 5)
                val coins = List(count) { pool[rng.nextInt(pool.size)] }.sortedDescending()
                val total = coins.sum()
                MathQuestion(
                    id = id,
                    categoryId = "uk_money",
                    level = 1,
                    relativeScale = (0.20 + count * 0.14).coerceAtMost(0.80),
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
                val pool = listOf(5, 10, 20, 50)
                var coins: List<Int>
                var total: Int
                var tries = 0
                do {
                    val count = rng.nextInt(3, 5)
                    coins = List(count) { pool[rng.nextInt(pool.size)] }.sortedDescending()
                    total = coins.sum()
                    tries++
                } while (total > 95 && tries < 25)
                if (total > 95) {
                    coins = listOf(50, 20, 10, 5)
                    total = 85
                }
                MathQuestion(
                    id = id,
                    categoryId = "uk_money",
                    level = 2,
                    relativeScale = if (total % 10 == 0) 0.48 else 0.72,
                    prompt = "Count all the UK coins (in pence)!",
                    visual = QuestionVisual.UkCoinsDiagram(coins),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = total.toString(),
                    unitSuffix = "p",
                    explanation = "The coins add up to ${total}p."
                )
            }
            3 -> {
                val useBanknotes = rng.nextFloat() < 0.42f
                if (useBanknotes) {
                    val noteChoices = listOf(
                        listOf(5) to "a £5 note",
                        listOf(10) to "a £10 note",
                        listOf(20) to "a £20 note",
                        listOf(10, 5) to "a £10 note and a £5 note",
                        listOf(20, 5) to "a £20 note and a £5 note",
                        listOf(20, 10) to "a £20 note and a £10 note"
                    )
                    val (notes, noteDesc) = noteChoices[rng.nextInt(noteChoices.size)]
                    val extraCoins = List(rng.nextInt(2, 4)) { listOf(10, 20, 50, 100)[rng.nextInt(4)] }.sortedDescending()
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
                        relativeScale = 0.74,
                        prompt = "You have $noteDesc plus these coins. How much money altogether?",
                        visual = QuestionVisual.UkCoinsDiagram(extraCoins),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = "Notes = £${notes.sum()}.00 plus ${formatPounds(extraCoins.sum())} in coins = $correct."
                    )
                } else {
                    val poundCoins = when (rng.nextInt(3)) {
                        0 -> listOf(100)
                        1 -> listOf(200)
                        else -> listOf(200, 100)
                    }
                    val extraCount = if (poundCoins.size == 2) rng.nextInt(1, 3) else rng.nextInt(2, 4)
                    val extra = List(extraCount) { listOf(5, 10, 20, 50)[rng.nextInt(4)] }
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
                        relativeScale = 0.68,
                        prompt = "What is the total amount of money?",
                        visual = QuestionVisual.UkCoinsDiagram(coins),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = "All the coins together make $correct."
                    )
                }
            }
            4 -> {
                val items = listOf("sticker", "apple", "pencil", "badge", "notebook", "rubber", "bookmark", "lollipop")
                val item = items[rng.nextInt(items.size)]
                val cost = if (targetScale < 0.42) {
                    rng.nextInt(3, 18) * 5
                } else {
                    rng.nextInt(12, 89)
                }
                val change = 100 - cost
                MathQuestion(
                    id = id,
                    categoryId = "uk_money",
                    level = 4,
                    relativeScale = if (cost % 10 == 0) 0.40 else if (cost % 5 == 0) 0.58 else 0.82,
                    prompt = "A $item costs ${cost}p. You pay with £1. How much change?",
                    visual = QuestionVisual.UkCoinsDiagram(listOf(100)),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = change.toString(),
                    unitSuffix = "p",
                    explanation = "£1 is 100p. 100p − ${cost}p = ${change}p."
                )
            }
            else -> {
                val items = listOf("book", "board game", "football", "water bottle", "puzzle", "art set", "racket", "backpack")
                val multiItem = rng.nextFloat() < 0.42f
                if (multiItem) {
                    val picked = items.shuffled(rng).take(2)
                    val p1 = rng.nextInt(30, 140) * 5 // £1.50 .. £6.95
                    val p2 = rng.nextInt(25, 130) * 5 // £1.25 .. £6.45
                    val total = p1 + p2
                    val askChangeFrom20 = targetScale >= 0.62 && rng.nextBoolean()
                    val ansPence = if (askChangeFrom20) 2000 - total else total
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
                        relativeScale = if (askChangeFrom20) 0.92 else 0.80,
                        prompt = if (askChangeFrom20) {
                            "You buy a ${picked[0]} (${formatPounds(p1)}) and a ${picked[1]} (${formatPounds(p2)}) and pay with £20. What is your change?"
                        } else {
                            "You buy a ${picked[0]} (${formatPounds(p1)}) and a ${picked[1]} (${formatPounds(p2)}). What is the total cost?"
                        },
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = if (askChangeFrom20) {
                            "Total is ${formatPounds(p1)} + ${formatPounds(p2)} = ${formatPounds(total)}. £20.00 − ${formatPounds(total)} = $correct."
                        } else {
                            "${formatPounds(p1)} + ${formatPounds(p2)} = $correct."
                        }
                    )
                } else {
                    val item = items[rng.nextInt(items.size)]
                    val paidPounds = when {
                        targetScale < 0.45 -> 5
                        targetScale < 0.78 -> 10
                        else -> 20
                    }
                    val costPence = if (targetScale < 0.65) {
                        rng.nextInt(25, paidPounds * 20 - 8) * 5
                    } else {
                        rng.nextInt(125, paidPounds * 100 - 45)
                    }
                    val changePence = paidPounds * 100 - costPence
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
                        relativeScale = if (costPence % 50 == 0) 0.55 else 0.88,
                        prompt = "A $item costs ${formatPounds(costPence)}. You pay with £$paidPounds. What is your change?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = "£$paidPounds.00 − ${formatPounds(costPence)} = $correct."
                    )
                }
            }
        }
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
