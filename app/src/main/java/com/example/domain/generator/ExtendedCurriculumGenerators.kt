package com.example.domain.generator

import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import com.example.domain.model.QuestionVisual
import com.example.domain.model.ShapeType
import com.example.domain.model.Solid3DType
import java.util.UUID
import kotlin.math.abs
import kotlin.random.Random

/**
 * Generators for the 7 extended UK Primary National Curriculum categories:
 * Doubles & Halves, Mass & Scales, Symmetry & 3D Shapes, Word Problems,
 * Roman Numerals, Negative Numbers & Temperature, and Coordinates & Grids.
 */
object ExtendedCurriculumGenerators {

    fun generateDoublesHalves(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val n = rng.nextInt(1, 6)
                val ans = n * 2
                MathQuestion(
                    id = id,
                    categoryId = "doubles_halves",
                    level = 1,
                    relativeScale = (0.18 + n * 0.12).coerceAtMost(0.78),
                    prompt = "Double $n! How many lily pads altogether?",
                    visual = QuestionVisual.DoublesMirrorDiagram(countPerSide = n, isHalving = false),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$n + $n = $ans."
                )
            }
            2 -> {
                val n = rng.nextInt(4, 11)
                val ans = n * 2
                val scale = if (n == 5 || n == 10) 0.25 else (0.45 + (n - 4) * 0.07).coerceAtMost(0.90)
                MathQuestion(
                    id = id,
                    categoryId = "doubles_halves",
                    level = 2,
                    relativeScale = scale,
                    prompt = "What is double $n?",
                    expression = "Double $n = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "Double $n is $n + $n = $ans."
                )
            }
            3 -> {
                val half = rng.nextInt(2, 11)
                val total = half * 2
                val scale = if (total == 10 || total == 20) 0.28 else (0.42 + half * 0.05).coerceAtMost(0.88)
                MathQuestion(
                    id = id,
                    categoryId = "doubles_halves",
                    level = 3,
                    relativeScale = scale,
                    prompt = "Share $total equally into two halves. How many in one half?",
                    visual = if (half <= 6) QuestionVisual.DoublesMirrorDiagram(countPerSide = half, isHalving = true) else null,
                    expression = "Half of $total = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = half.toString(),
                    explanation = "Half of $total is $half because $half + $half = $total."
                )
            }
            4 -> {
                val n = rng.nextInt(11, 50)
                val ans = n * 2
                val bridges = (n % 10) >= 5
                val scale = when {
                    n % 10 == 0 -> 0.25
                    bridges -> 0.85
                    else -> 0.52
                }
                MathQuestion(
                    id = id,
                    categoryId = "doubles_halves",
                    level = 4,
                    relativeScale = scale,
                    prompt = "Double this 2-digit number",
                    expression = "Double $n = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "Double ${n - n % 10} is ${(n - n % 10) * 2}, double ${n % 10} is ${(n % 10) * 2}, total = $ans."
                )
            }
            else -> {
                val askHalf = targetScale >= 0.45
                if (askHalf) {
                    val half = rng.nextInt(26, 99)
                    val total = half * 2
                    val awkward = (total / 10) % 2 == 1
                    MathQuestion(
                        id = id,
                        categoryId = "doubles_halves",
                        level = 5,
                        relativeScale = if (awkward) 0.88 else 0.62,
                        prompt = "Find half of $total",
                        expression = "Half of $total = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = half.toString(),
                        explanation = "Half of $total is $half."
                    )
                } else {
                    val n = rng.nextInt(55, 195)
                    val ans = n * 2
                    MathQuestion(
                        id = id,
                        categoryId = "doubles_halves",
                        level = 5,
                        relativeScale = if (n % 10 == 0) 0.45 else 0.82,
                        prompt = "What is double $n?",
                        expression = "Double $n = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Double $n = $ans."
                    )
                }
            }
        }
    }

    fun generateMassScales(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val value = rng.nextInt(1, 10) * 100
                MathQuestion(
                    id = id,
                    categoryId = "mass_scales",
                    level = 1,
                    relativeScale = 0.35,
                    prompt = "Read the weight on the scale",
                    visual = QuestionVisual.DialScaleDiagram(maxGrams = 1000, stepGrams = 100, pointerGrams = value),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    unitSuffix = "g",
                    explanation = "The pointer points straight to ${value}g."
                )
            }
            2 -> {
                val value = rng.nextInt(1, 10) * 50
                MathQuestion(
                    id = id,
                    categoryId = "mass_scales",
                    level = 2,
                    relativeScale = if (value % 100 == 0) 0.35 else 0.70,
                    prompt = "How heavy is the parcel (in grams)?",
                    visual = QuestionVisual.DialScaleDiagram(maxGrams = 500, stepGrams = 50, pointerGrams = value),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    unitSuffix = "g",
                    explanation = "Each mark is 50g, so the pointer shows ${value}g."
                )
            }
            3 -> {
                val value = rng.nextInt(1, 16) * 25
                MathQuestion(
                    id = id,
                    categoryId = "mass_scales",
                    level = 3,
                    relativeScale = if (value % 100 == 0) 0.42 else 0.82,
                    prompt = "Look closely at the marks! What weight is shown?",
                    visual = QuestionVisual.DialScaleDiagram(maxGrams = 400, stepGrams = 25, pointerGrams = value),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    unitSuffix = "g",
                    explanation = "Each small division is 25g, so the needle points to ${value}g."
                )
            }
            4 -> {
                val halfKg = rng.nextInt(1, 9)
                val grams = halfKg * 500
                val kgStr = if (grams % 1000 == 0) "${grams / 1000}" else "${grams / 1000}.5"
                MathQuestion(
                    id = id,
                    categoryId = "mass_scales",
                    level = 4,
                    relativeScale = if (grams % 1000 == 0) 0.45 else 0.78,
                    prompt = "Convert kilograms into grams",
                    expression = "$kgStr kg = ? g",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = grams.toString(),
                    unitSuffix = "g",
                    explanation = "1 kg = 1000 g, so $kgStr kg = $grams g."
                )
            }
            else -> {
                val bag1 = rng.nextInt(3, 12) * 100
                val bag2 = rng.nextInt(2, 9) * 50
                val total = bag1 + bag2
                MathQuestion(
                    id = id,
                    categoryId = "mass_scales",
                    level = 5,
                    relativeScale = 0.80,
                    prompt = "A bag of flour weighs ${bag1}g and a box of raisins weighs ${bag2}g. What is their total mass?",
                    expression = "${bag1}g + ${bag2}g = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = total.toString(),
                    unitSuffix = "g",
                    explanation = "$bag1 + $bag2 = ${total}g."
                )
            }
        }
    }

    fun generateSymmetry3D(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val shapes = listOf(ShapeType.SQUARE, ShapeType.RECTANGLE, ShapeType.TRIANGLE, ShapeType.HEXAGON)
                val shape = shapes[rng.nextInt(shapes.size)]
                val isSym = rng.nextBoolean()
                val correct = if (isSym) "Yes" else "No"
                MathQuestion(
                    id = id,
                    categoryId = "symmetry_3d",
                    level = 1,
                    relativeScale = if (isSym) 0.35 else 0.55,
                    prompt = "Is the dashed line a true line of symmetry?",
                    visual = QuestionVisual.SymmetryDiagram(shape, showMirrorLine = true, isSymmetricLine = isSym),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = listOf("Yes", "No"),
                    explanation = if (isSym) "Both sides match exactly when folded along the line." else "Folding along this line does not match both halves."
                )
            }
            2 -> {
                val specs = listOf(
                    Triple(ShapeType.RECTANGLE, 2, 0.50),
                    Triple(ShapeType.TRIANGLE, 3, 0.62),
                    Triple(ShapeType.SQUARE, 4, 0.55),
                    Triple(ShapeType.PENTAGON, 5, 0.75),
                    Triple(ShapeType.HEXAGON, 6, 0.80)
                )
                val (shape, lines, scale) = specs[rng.nextInt(specs.size)]
                MathQuestion(
                    id = id,
                    categoryId = "symmetry_3d",
                    level = 2,
                    relativeScale = scale,
                    prompt = "How many lines of symmetry does a regular ${shape.displayName.lowercase()} have?",
                    visual = QuestionVisual.SymmetryDiagram(shape, showMirrorLine = false, isSymmetricLine = true),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = lines.toString(),
                    explanation = "A regular ${shape.displayName.lowercase()} has $lines lines of symmetry."
                )
            }
            3 -> {
                val solids = Solid3DType.entries
                val target = solids[rng.nextInt(solids.size)]
                val distractors = solids.filter { it != target }.shuffled(rng).take(3)
                MathQuestion(
                    id = id,
                    categoryId = "symmetry_3d",
                    level = 3,
                    relativeScale = if (target == Solid3DType.CUBE || target == Solid3DType.CONE) 0.42 else 0.72,
                    prompt = "What is the name of this 3D shape?",
                    visual = QuestionVisual.Solid3DDiagram(target),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = target.displayName,
                    choices = (distractors + target).map { it.displayName }.shuffled(rng),
                    explanation = "This 3D solid is a ${target.displayName}."
                )
            }
            4 -> {
                val solids = listOf(Solid3DType.CUBE, Solid3DType.CUBOID, Solid3DType.SQUARE_PYRAMID, Solid3DType.TRIANGULAR_PRISM)
                val target = solids[rng.nextInt(solids.size)]
                val askFaces = rng.nextBoolean()
                val ans = if (askFaces) target.faces else target.vertices
                val prop = if (askFaces) "faces" else "vertices (corners)"
                MathQuestion(
                    id = id,
                    categoryId = "symmetry_3d",
                    level = 4,
                    relativeScale = if (target == Solid3DType.CUBE) 0.55 else 0.80,
                    prompt = "How many $prop does a ${target.displayName.lowercase()} have?",
                    visual = QuestionVisual.Solid3DDiagram(target),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "A ${target.displayName.lowercase()} has ${target.faces} faces, ${target.edges} edges, and ${target.vertices} vertices."
                )
            }
            else -> {
                val solids = listOf(Solid3DType.CUBE, Solid3DType.SQUARE_PYRAMID, Solid3DType.TRIANGULAR_PRISM, Solid3DType.CUBOID)
                val target = solids[rng.nextInt(solids.size)]
                MathQuestion(
                    id = id,
                    categoryId = "symmetry_3d",
                    level = 5,
                    relativeScale = 0.86,
                    prompt = "How many edges does a ${target.displayName.lowercase()} have?",
                    visual = QuestionVisual.Solid3DDiagram(target),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = target.edges.toString(),
                    explanation = "A ${target.displayName.lowercase()} has ${target.edges} edges."
                )
            }
        }
    }

    fun generateWordProblems(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val names = listOf("Maya", "Oliver", "Amira", "Noah", "Freya", "Leo")
        val child = names[rng.nextInt(names.size)]
        return when (level) {
            1 -> {
                val a = rng.nextInt(3, 9)
                val b = rng.nextInt(2, 8)
                val ans = a + b
                MathQuestion(
                    id = id,
                    categoryId = "word_problems",
                    level = 1,
                    relativeScale = ArithmeticGenerators.computeAdditionScale(a, b),
                    prompt = "$child has $a red stickers and $b blue stickers. How many stickers altogether?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$a + $b = $ans stickers."
                )
            }
            2 -> {
                val start = rng.nextInt(12, 26)
                val eaten = rng.nextInt(4, 11)
                val ans = start - eaten
                MathQuestion(
                    id = id,
                    categoryId = "word_problems",
                    level = 2,
                    relativeScale = ArithmeticGenerators.computeSubtractionScale(start, eaten),
                    prompt = "A baker made $start scones and sold $eaten of them. How many scones are left?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$start − $eaten = $ans scones left."
                )
            }
            3 -> {
                val boxes = rng.nextInt(3, 9)
                val perBox = listOf(2, 4, 5, 6, 8)[rng.nextInt(5)]
                val total = boxes * perBox
                val askDivide = rng.nextBoolean()
                if (askDivide) {
                    MathQuestion(
                        id = id,
                        categoryId = "word_problems",
                        level = 3,
                        relativeScale = ArithmeticGenerators.computeMultiplicationScale(boxes, perBox),
                        prompt = "$child shares $total strawberries equally between $boxes friends. How many does each friend get?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = perBox.toString(),
                        explanation = "$total ÷ $boxes = $perBox strawberries each."
                    )
                } else {
                    MathQuestion(
                        id = id,
                        categoryId = "word_problems",
                        level = 3,
                        relativeScale = ArithmeticGenerators.computeMultiplicationScale(boxes, perBox),
                        prompt = "There are $boxes packets of pencils with $perBox pencils in each packet. How many pencils in total?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = total.toString(),
                        explanation = "$boxes × $perBox = $total pencils."
                    )
                }
            }
            4 -> {
                val startBus = rng.nextInt(18, 36)
                val off = rng.nextInt(5, 13)
                val on = rng.nextInt(4, 12)
                val ans = startBus - off + on
                MathQuestion(
                    id = id,
                    categoryId = "word_problems",
                    level = 4,
                    relativeScale = 0.76,
                    prompt = "A London bus has $startBus passengers. At the stop, $off get off and $on get on. How many are on the bus now?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$startBus − $off = ${startBus - off}, then ${startBus - off} + $on = $ans passengers."
                )
            }
            else -> {
                val itemCost = rng.nextInt(3, 9)
                val qty = rng.nextInt(3, 7)
                val paid = ((itemCost * qty) / 10 + 2) * 10
                val change = paid - (itemCost * qty)
                MathQuestion(
                    id = id,
                    categoryId = "word_problems",
                    level = 5,
                    relativeScale = 0.88,
                    prompt = "$child buys $qty comic books at £$itemCost each and pays with £$paid. How much change is left?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = change.toString(),
                    unitSuffix = "£",
                    explanation = "$qty × £$itemCost = £${itemCost * qty}. £$paid − £${itemCost * qty} = £$change."
                )
            }
        }
    }

    fun generateRomanNumerals(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val num = when (level) {
            1 -> rng.nextInt(1, 13)
            2 -> rng.nextInt(11, 21)
            3 -> rng.nextInt(21, 51)
            4 -> rng.nextInt(51, 101)
            else -> listOf(110, 125, 150, 200, 250, 400, 500, 650, 900, 1000, 1050)[rng.nextInt(11)]
        }
        val roman = intToRoman(num)
        val hasSubtractive = roman.contains("IV") || roman.contains("IX") ||
            roman.contains("XL") || roman.contains("XC") || roman.contains("CD") || roman.contains("CM")
        val scale = (0.35 + (if (hasSubtractive) 0.35 else 0.0) + (roman.length * 0.05)).coerceIn(0.20, 0.95)

        val askToRoman = level <= 2 && targetScale > 0.6
        return if (askToRoman) {
            val distractors = linkedSetOf(
                intToRoman((num + 1).coerceAtMost(30)),
                intToRoman((num - 1).coerceAtLeast(1)),
                intToRoman((num + 2).coerceAtMost(30)),
                intToRoman((num + 4).coerceAtMost(30))
            ).filter { it != roman }.take(3)
            MathQuestion(
                id = id,
                categoryId = "roman_numerals",
                level = level,
                relativeScale = scale,
                prompt = "Which Roman numeral equals $num?",
                expression = "$num = ?",
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = roman,
                choices = (distractors + roman).shuffled(rng),
                explanation = "$num in Roman numerals is $roman."
            )
        } else {
            MathQuestion(
                id = id,
                categoryId = "roman_numerals",
                level = level,
                relativeScale = scale,
                prompt = "What number is this Roman numeral?",
                expression = roman,
                inputMode = InputMode.NUMBER_PAD,
                correctAnswer = num.toString(),
                explanation = "The Roman numeral $roman equals $num."
            )
        }
    }

    fun generateNegativeTemp(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val temp = rng.nextInt(-5, 11)
                val correct = "${temp}°C"
                val choices = linkedSetOf(
                    "${temp + 2}°C",
                    "${temp - 2}°C",
                    "${-temp}°C",
                    "${temp + 1}°C",
                    "${temp - 1}°C"
                ).filter { it != correct }.take(3)
                MathQuestion(
                    id = id,
                    categoryId = "negative_temp",
                    level = 1,
                    relativeScale = if (temp < 0) 0.65 else 0.32,
                    prompt = "What temperature does the thermometer show?",
                    visual = QuestionVisual.ThermometerDiagram(minTemp = -10, maxTemp = 15, currentTemp = temp),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (choices + correct).shuffled(rng),
                    explanation = "The red liquid reaches $correct."
                )
            }
            2 -> {
                val a = rng.nextInt(-8, 4)
                val b = rng.nextInt(-10, 8).let { if (it == a) it + 3 else it }
                val askColder = rng.nextBoolean()
                val ans = if (askColder) minOf(a, b) else maxOf(a, b)
                val correct = "${ans}°C"
                val other = "${if (ans == a) b else a}°C"
                MathQuestion(
                    id = id,
                    categoryId = "negative_temp",
                    level = 2,
                    relativeScale = if (a < 0 && b < 0) 0.78 else 0.48,
                    prompt = if (askColder) "Which temperature is COLDER?" else "Which temperature is WARMER?",
                    expression = "${a}°C   or   ${b}°C",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = listOf(correct, other).shuffled(rng),
                    explanation = "$correct is ${if (askColder) "lower (colder)" else "higher (warmer)"} than $other."
                )
            }
            3 -> {
                val start = rng.nextInt(2, 8)
                val drop = rng.nextInt(start + 1, start + 9)
                val ans = start - drop
                val correct = "${ans}°C"
                val distractors = linkedSetOf(
                    "${ans - 1}°C",
                    "${ans + 1}°C",
                    "${abs(ans)}°C",
                    "${start - drop + 2}°C",
                    "${ans - 2}°C"
                ).filter { it != correct }.take(3)
                MathQuestion(
                    id = id,
                    categoryId = "negative_temp",
                    level = 3,
                    relativeScale = 0.76,
                    prompt = "It is ${start}°C in the afternoon. Overnight it drops by ${drop}°C. What is the new temperature?",
                    visual = QuestionVisual.ThermometerDiagram(minTemp = -10, maxTemp = 12, currentTemp = start),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (distractors + correct).shuffled(rng),
                    explanation = "$start − $drop = $ans, so it becomes $correct."
                )
            }
            4 -> {
                val low = rng.nextInt(-9, -1)
                val high = rng.nextInt(2, 12)
                val diff = high - low
                MathQuestion(
                    id = id,
                    categoryId = "negative_temp",
                    level = 4,
                    relativeScale = 0.82,
                    prompt = "Scotland is ${low}°C and Cornwall is ${high}°C. What is the difference in temperature?",
                    expression = "${low}°C  to  ${high}°C",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = diff.toString(),
                    unitSuffix = "°C",
                    explanation = "From $low to 0 is ${abs(low)}, plus $high above zero makes ${diff}°C difference."
                )
            }
            else -> {
                val start = rng.nextInt(-12, -2)
                val add = rng.nextInt(4, 18)
                val ans = start + add
                val correct = ans.toString()
                val distractors = linkedSetOf(
                    (ans - 2).toString(),
                    (ans + 2).toString(),
                    (-ans).toString(),
                    (start - add).toString(),
                    (ans + 1).toString(),
                    (ans - 1).toString()
                ).filter { it != correct }.take(3)
                MathQuestion(
                    id = id,
                    categoryId = "negative_temp",
                    level = 5,
                    relativeScale = 0.88,
                    prompt = "Calculate across zero",
                    expression = "$start + $add = ?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (distractors + correct).shuffled(rng),
                    explanation = "Starting at $start and counting up $add lands on $ans."
                )
            }
        }
    }

    fun generateCoordinatesGrids(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val x = rng.nextInt(1, 6)
                val y = rng.nextInt(1, 6).let { if (it == x) ((it % 5) + 1) else it }
                val correct = "($x, $y)"
                val choices = linkedSetOf(
                    "($y, $x)",
                    "(${(x + 1).coerceAtMost(5)}, $y)",
                    "(${(x - 1).coerceAtLeast(0)}, $y)",
                    "($x, ${(y - 1).coerceAtLeast(0)})",
                    "($x, ${(y + 1).coerceAtMost(5)})"
                ).filter { it != correct }.take(3)
                MathQuestion(
                    id = id,
                    categoryId = "coordinates_grids",
                    level = 1,
                    relativeScale = 0.45,
                    prompt = "Along the corridor, up the stairs! What are the star's coordinates?",
                    visual = QuestionVisual.CoordinateGridDiagram(minCoord = 0, maxCoord = 5, pointX = x, pointY = y),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (choices + correct).shuffled(rng),
                    explanation = "Go across to x = $x, then up to y = $y, giving $correct."
                )
            }
            2 -> {
                val x = rng.nextInt(0, 7)
                val y = rng.nextInt(0, 7)
                val askX = rng.nextBoolean()
                val ans = if (askX) x else y
                MathQuestion(
                    id = id,
                    categoryId = "coordinates_grids",
                    level = 2,
                    relativeScale = if (x == 0 || y == 0) 0.72 else 0.52,
                    prompt = "What is the ${if (askX) "x-coordinate (across)" else "y-coordinate (up)"} of the star?",
                    visual = QuestionVisual.CoordinateGridDiagram(minCoord = 0, maxCoord = 6, pointX = x, pointY = y),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "The star is at ($x, $y), so its ${if (askX) "x" else "y"}-coordinate is $ans."
                )
            }
            3 -> {
                val x = rng.nextInt(1, 4)
                val y = rng.nextInt(1, 4)
                val dx = rng.nextInt(1, 3)
                val dy = rng.nextInt(1, 3)
                val nx = x + dx
                val ny = y + dy
                val correct = "($nx, $ny)"
                val choices = linkedSetOf(
                    "($ny, $nx)",
                    "(${x + dx}, $y)",
                    "($x, ${y + dy})",
                    "(${(nx + 1).coerceAtMost(6)}, $ny)",
                    "($nx, ${(ny - 1).coerceAtLeast(0)})"
                ).filter { it != correct }.take(3)
                MathQuestion(
                    id = id,
                    categoryId = "coordinates_grids",
                    level = 3,
                    relativeScale = 0.74,
                    prompt = "Translate the star $dx right and $dy up. Where does it land?",
                    visual = QuestionVisual.CoordinateGridDiagram(minCoord = 0, maxCoord = 6, pointX = x, pointY = y),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (choices + correct).shuffled(rng),
                    explanation = "($x + $dx, $y + $dy) = $correct."
                )
            }
            4 -> {
                val x = listOf(-3, -2, -1, 1, 2, 3)[rng.nextInt(6)]
                val y = listOf(-3, -2, -1, 1, 2, 3)[rng.nextInt(6)].let { if (it == x) -it else it }
                val correct = "($x, $y)"
                val choices = linkedSetOf(
                    correct,
                    "($y, $x)",
                    "(${-x}, $y)",
                    "($x, ${-y})"
                ).filter { it != correct }.take(3)
                MathQuestion(
                    id = id,
                    categoryId = "coordinates_grids",
                    level = 4,
                    relativeScale = if (x < 0 && y < 0) 0.88 else 0.74,
                    prompt = "Read the star's coordinates on the 4-quadrant grid",
                    visual = QuestionVisual.CoordinateGridDiagram(minCoord = -4, maxCoord = 4, pointX = x, pointY = y),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (choices + correct).shuffled(rng),
                    explanation = "Go horizontally to $x and vertically to $y, giving $correct."
                )
            }
            else -> {
                val x = rng.nextInt(1, 4)
                val y = rng.nextInt(1, 4)
                val reflectYAxis = rng.nextBoolean()
                val rx = if (reflectYAxis) -x else x
                val ry = if (reflectYAxis) y else -y
                val correct = "($rx, $ry)"
                val choices = linkedSetOf(
                    correct,
                    "(${-rx}, ${-ry})",
                    "(${-x}, ${-y})",
                    "($y, $x)"
                ).filter { it != correct }.take(3)
                MathQuestion(
                    id = id,
                    categoryId = "coordinates_grids",
                    level = 5,
                    relativeScale = 0.90,
                    prompt = "Reflect the star across the ${if (reflectYAxis) "y-axis (vertical)" else "x-axis (horizontal)"}. Where is the new point?",
                    visual = QuestionVisual.CoordinateGridDiagram(minCoord = -4, maxCoord = 4, pointX = x, pointY = y),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (choices + correct).shuffled(rng),
                    explanation = "Reflecting ($x, $y) across the ${if (reflectYAxis) "y-axis flips x" else "x-axis flips y"}, giving $correct."
                )
            }
        }
    }

    fun intToRoman(value: Int): String {
        val numerals = listOf(
            1000 to "M", 900 to "CM", 500 to "D", 400 to "CD",
            100 to "C", 90 to "XC", 50 to "L", 40 to "XL",
            10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I"
        )
        var rem = value
        val sb = StringBuilder()
        for ((n, sym) in numerals) {
            while (rem >= n) {
                sb.append(sym)
                rem -= n
            }
        }
        return sb.toString()
    }
}
