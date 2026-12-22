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
                val n = DifficultyPhasing.phasedInt(1, 6, targetScale, rng, minSpan = 3)
                val ans = n * 2
                val useMirror = rng.nextBoolean()
                val scale = DifficultyPhasing.calibratedScale((n - 1) / 5.0, targetScale)
                if (useMirror) {
                    MathQuestion(
                        id = id,
                        categoryId = "doubles_halves",
                        level = 1,
                        relativeScale = scale,
                        prompt = "Double the lily pads! How many altogether?",
                        visual = QuestionVisual.DoublesMirrorDiagram(countPerSide = n, isHalving = false),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "$n + $n = $ans."
                    )
                } else {
                    val styleIdx = rng.nextInt(4)
                    val noun = if (styleIdx % 2 == 0) "frogspawn eggs" else "lily pads"
                    MathQuestion(
                        id = id,
                        categoryId = "doubles_halves",
                        level = 1,
                        relativeScale = scale,
                        prompt = "Find the double! How many $noun altogether?",
                        visual = QuestionVisual.DotCluster(listOf(n, n), styleIdx),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Double $n is $n + $n = $ans."
                    )
                }
            }
            2 -> {
                val orderedDoubles = listOf(2, 5, 10, 3, 4, 6, 8, 7, 9, 11, 12)
                val pick = DifficultyPhasing.pickOrdered(orderedDoubles, targetScale, rng, minWindowSize = 4)
                val n = pick.value
                val ans = n * 2
                val exprMode = rng.nextBoolean()
                MathQuestion(
                    id = id,
                    categoryId = "doubles_halves",
                    level = 2,
                    relativeScale = pick.scale,
                    prompt = "Work out the double",
                    expression = if (exprMode) "Double $n = ?" else "$n + $n = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "Double $n is $n + $n = $ans."
                )
            }
            3 -> {
                val orderedHalves = listOf(1, 2, 5, 10, 3, 4, 6, 8, 7, 9, 11, 12)
                val pick = DifficultyPhasing.pickOrdered(orderedHalves, targetScale, rng, minWindowSize = 4)
                val half = pick.value
                val total = half * 2
                val showVisual = half <= 6 && (targetScale < 0.42 || rng.nextDouble() < 0.35)
                MathQuestion(
                    id = id,
                    categoryId = "doubles_halves",
                    level = 3,
                    relativeScale = pick.scale,
                    prompt = "Find half of the number",
                    visual = if (showVisual) QuestionVisual.DoublesMirrorDiagram(countPerSide = half, isHalving = true) else null,
                    expression = "Half of $total = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = half.toString(),
                    explanation = "Half of $total is $half because $half + $half = $total."
                )
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val doHalve = rng.nextDouble() < 0.32
                if (doHalve) {
                    val halfPool = when (tier) {
                        0 -> listOf(10, 11, 12, 13, 14, 20, 21, 22, 23, 24, 30, 31, 32, 33, 34, 40, 41, 42, 43, 44)
                        1 -> listOf(15, 25, 35, 45, 16, 17, 18, 19)
                        else -> listOf(26, 27, 28, 29, 36, 37, 38, 39, 46, 47, 48, 49)
                    }
                    val half = halfPool[rng.nextInt(halfPool.size)]
                    val total = half * 2
                    val frac = when (tier) { 0 -> 0.28; 1 -> 0.56; else -> 0.88 }
                    MathQuestion(
                        id = id,
                        categoryId = "doubles_halves",
                        level = 4,
                        relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                        prompt = "Halve this 2-digit number",
                        expression = "Half of $total = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = half.toString(),
                        explanation = "Half of $total is $half because $half + $half = $total."
                    )
                } else {
                    val n = when (tier) {
                        0 -> listOf(10, 20, 30, 40, 11, 12, 13, 14, 21, 22, 23, 24, 31, 32, 33, 34, 41, 42, 43, 44)[rng.nextInt(20)]
                        1 -> listOf(15, 25, 35, 45, 50, 51, 52, 53, 54, 60, 61, 62, 63, 64, 70, 71, 72, 73, 74)[rng.nextInt(19)]
                        else -> listOf(16, 17, 18, 19, 26, 27, 28, 29, 36, 37, 38, 39, 46, 47, 48, 49, 55, 56, 57, 58, 59, 65, 66, 67, 68, 69, 75, 76, 77, 78, 79, 85, 86, 87, 88, 89, 95, 96, 97, 98, 99).let { it[rng.nextInt(it.size)] }
                    }
                    val ans = n * 2
                    val frac = when (tier) {
                        0 -> if (n % 10 == 0) 0.14 else 0.28
                        1 -> 0.54
                        else -> 0.88
                    }
                    MathQuestion(
                        id = id,
                        categoryId = "doubles_halves",
                        level = 4,
                        relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                        prompt = "Double this 2-digit number",
                        expression = "Double $n = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Double ${n - n % 10} is ${(n - n % 10) * 2}, double ${n % 10} is ${(n % 10) * 2}, total = $ans."
                    )
                }
            }
            else -> {
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        if (rng.nextBoolean()) {
                            val n = listOf(60, 70, 80, 90, 110, 120, 130, 140, 150, 62, 64, 82, 84, 122, 124)[rng.nextInt(15)]
                            val ans = n * 2
                            MathQuestion(
                                id = id,
                                categoryId = "doubles_halves",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                                prompt = "Double the number",
                                expression = "Double $n = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "Double $n = $ans."
                            )
                        } else {
                            // Even-tens halves (no carrying across tens)
                            val half = listOf(31, 32, 33, 34, 41, 42, 43, 44, 61, 62, 63, 64, 81, 82, 84)[rng.nextInt(15)]
                            val total = half * 2
                            MathQuestion(
                                id = id,
                                categoryId = "doubles_halves",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.26, targetScale),
                                prompt = "Halve the number",
                                expression = "Half of $total = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = half.toString(),
                                explanation = "Half of $total is $half."
                            )
                        }
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val n = rng.nextInt(55, 165)
                            val ans = n * 2
                            MathQuestion(
                                id = id,
                                categoryId = "doubles_halves",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Double the number",
                                expression = "Double $n = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "Double $n = $ans."
                            )
                        } else {
                            val half = rng.nextInt(26, 75)
                            val total = half * 2
                            MathQuestion(
                                id = id,
                                categoryId = "doubles_halves",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Halve the number",
                                expression = "Half of $total = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = half.toString(),
                                explanation = "Half of $total is $half."
                            )
                        }
                    }
                    else -> {
                        // Odd-tens halves (require partitioning e.g. half of 156 = 75 + 3) or tricky bridging doubles
                        if (rng.nextFloat() < 0.65f) {
                            val oddTensHalves = (26..99).filter { ((it * 2) / 10) % 2 == 1 }
                            val half = oddTensHalves[rng.nextInt(oddTensHalves.size)]
                            val total = half * 2
                            MathQuestion(
                                id = id,
                                categoryId = "doubles_halves",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.90, targetScale),
                                prompt = "Halve the number",
                                expression = "Half of $total = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = half.toString(),
                                explanation = "Half of $total is $half."
                            )
                        } else {
                            val bridgingPool = (126..199).filter { it % 10 >= 6 }
                            val n = bridgingPool[rng.nextInt(bridgingPool.size)]
                            val ans = n * 2
                            MathQuestion(
                                id = id,
                                categoryId = "doubles_halves",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                prompt = "Double the number",
                                expression = "Double $n = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "Double $n = $ans."
                            )
                        }
                    }
                }
            }
        }
    }

    fun generateMassScales(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val items = listOf("parcel", "bag of flour", "melon", "box of apples", "pumpkin", "cake")
        val item = items[rng.nextInt(items.size)]
        return when (level) {
            1 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val maxG = when (tier) {
                    0 -> 600
                    1 -> 800
                    else -> 1000
                }
                val steps = maxG / 100
                val stepIdx = DifficultyPhasing.phasedInt(1, steps - 1, targetScale, rng, minSpan = 3)
                val value = stepIdx * 100
                val frac = when (tier) {
                    0 -> 0.16 + stepIdx * 0.04
                    1 -> 0.48 + stepIdx * 0.03
                    else -> 0.78 + (stepIdx - 1) * 0.02
                }
                MathQuestion(
                    id = id,
                    categoryId = "mass_scales",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Read the mass on the scale in grams",
                    visual = QuestionVisual.DialScaleDiagram(maxGrams = maxG, stepGrams = 100, pointerGrams = value),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    unitSuffix = "g",
                    explanation = "The pointer points straight to ${value}g."
                )
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val maxG = if (tier == 2) 1000 else 500
                val value = when (tier) {
                    0 -> listOf(100, 200, 300, 400, 150, 250)[rng.nextInt(6)]
                    1 -> listOf(50, 150, 250, 350, 450)[rng.nextInt(5)]
                    else -> listOf(550, 650, 750, 850, 950, 350, 450)[rng.nextInt(7)]
                }
                val frac = when (tier) {
                    0 -> if (value % 100 == 0) 0.18 else 0.30
                    1 -> 0.54
                    else -> 0.86
                }
                MathQuestion(
                    id = id,
                    categoryId = "mass_scales",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Read the mass on the scale in grams",
                    visual = QuestionVisual.DialScaleDiagram(maxGrams = maxG, stepGrams = 50, pointerGrams = value),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    unitSuffix = "g",
                    explanation = "Each mark is 50g, so the pointer shows ${value}g."
                )
            }
            3 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val maxG = if (tier == 2) 500 else 400
                val value = when (tier) {
                    0 -> listOf(50, 100, 150, 200, 250, 300, 350)[rng.nextInt(7)]
                    1 -> listOf(25, 75, 125, 175, 225, 275, 325, 375)[rng.nextInt(8)]
                    else -> listOf(175, 225, 275, 325, 375, 425, 475)[rng.nextInt(7)]
                }
                val frac = when (tier) {
                    0 -> 0.22
                    1 -> 0.56
                    else -> 0.88
                }
                MathQuestion(
                    id = id,
                    categoryId = "mass_scales",
                    level = 3,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Look closely at the marks! What weight is shown?",
                    visual = QuestionVisual.DialScaleDiagram(maxGrams = maxG, stepGrams = 25, pointerGrams = value),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    unitSuffix = "g",
                    explanation = "Each small division is 25g, so the needle points to ${value}g."
                )
            }
            4 -> {
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        val kg = rng.nextInt(1, 9)
                        val grams = kg * 1000
                        if (rng.nextBoolean()) {
                            MathQuestion(
                                id = id,
                                categoryId = "mass_scales",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.18, targetScale),
                                prompt = "Convert kilograms into grams",
                                expression = "$kg kg = ? g",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = grams.toString(),
                                unitSuffix = "g",
                                explanation = "1 kg = 1,000 g, so $kg kg = $grams g."
                            )
                        } else {
                            MathQuestion(
                                id = id,
                                categoryId = "mass_scales",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                                prompt = "Convert grams into kilograms",
                                expression = "$grams g = ? kg",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = kg.toString(),
                                allowDecimal = false,
                                unitSuffix = "kg",
                                explanation = "Divide by 1,000: $grams g = $kg kg."
                            )
                        }
                    }
                    1 -> {
                        val halfKg = listOf(1, 3, 5, 7, 9, 11, 13, 15)[rng.nextInt(8)]
                        val grams = halfKg * 500
                        val kgStr = "${grams / 1000}.5"
                        if (rng.nextBoolean()) {
                            MathQuestion(
                                id = id,
                                categoryId = "mass_scales",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                prompt = "Convert kilograms into grams",
                                expression = "$kgStr kg = ? g",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = grams.toString(),
                                unitSuffix = "g",
                                explanation = "1 kg = 1,000 g, so $kgStr kg = $grams g."
                            )
                        } else {
                            MathQuestion(
                                id = id,
                                categoryId = "mass_scales",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Convert grams into kilograms",
                                expression = "$grams g = ? kg",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = kgStr,
                                allowDecimal = true,
                                unitSuffix = "kg",
                                explanation = "Divide by 1,000: $grams g = $kgStr kg."
                            )
                        }
                    }
                    else -> {
                        val trickyPairs = listOf(
                            "0.25" to 250, "0.75" to 750, "1.2" to 1200, "1.25" to 1250,
                            "1.75" to 1750, "2.25" to 2250, "2.75" to 2750, "3.2" to 3200,
                            "3.75" to 3750, "4.25" to 4250
                        )
                        val (kgStr, grams) = trickyPairs[rng.nextInt(trickyPairs.size)]
                        MathQuestion(
                            id = id,
                            categoryId = "mass_scales",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Convert kilograms into grams",
                            expression = "$kgStr kg = ? g",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = grams.toString(),
                            unitSuffix = "g",
                            explanation = "1 kg = 1,000 g, so $kgStr kg = $grams g."
                        )
                    }
                }
            }
            else -> {
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        val bag1 = rng.nextInt(3, 11) * 100
                        val bag2 = rng.nextInt(2, 9) * 50
                        val total = bag1 + bag2
                        MathQuestion(
                            id = id,
                            categoryId = "mass_scales",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Solve the mass word problem",
                            focusText = "A bag of flour weighs ${bag1}g and a box of raisins weighs ${bag2}g. What is their total mass?",
                            expression = "${bag1}g + ${bag2}g = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = total.toString(),
                            unitSuffix = "g",
                            explanation = "$bag1 + $bag2 = ${total}g."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val count = rng.nextInt(3, 8)
                            val eachG = listOf(120, 125, 150, 200, 250)[rng.nextInt(5)]
                            val total = count * eachG
                            MathQuestion(
                                id = id,
                                categoryId = "mass_scales",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Solve the mass word problem",
                                focusText = "$count identical apples each weigh ${eachG}g. What is their total mass?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = total.toString(),
                                unitSuffix = "g",
                                explanation = "$count × ${eachG}g = ${total}g."
                            )
                        } else {
                            val totalKg = rng.nextInt(1, 3)
                            val used = rng.nextInt(3, 12) * 50
                            val left = totalKg * 1000 - used
                            MathQuestion(
                                id = id,
                                categoryId = "mass_scales",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Solve the mass word problem",
                                focusText = "A $totalKg kg bag of sugar has ${used}g used for baking. How many grams are left?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = left.toString(),
                                unitSuffix = "g",
                                explanation = "$totalKg kg = ${totalKg * 1000}g. ${totalKg * 1000} − $used = ${left}g."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val kgTenths = rng.nextInt(11, 29).let { if (it % 10 == 0) it + 2 else it }
                            val extraG = rng.nextInt(3, 12) * 50
                            val totalG = kgTenths * 100 + extraG
                            val kgStr = "${kgTenths / 10}.${kgTenths % 10}"
                            MathQuestion(
                                id = id,
                                categoryId = "mass_scales",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Solve the mass word problem",
                                focusText = "A pumpkin weighs $kgStr kg and a melon weighs ${extraG}g. What is their combined mass in grams?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = totalG.toString(),
                                unitSuffix = "g",
                                explanation = "$kgStr kg = ${kgTenths * 100}g, plus ${extraG}g = ${totalG}g."
                            )
                        } else {
                            val totalKg = rng.nextInt(2, 5)
                            val used = rng.nextInt(7, 19) * 50 + 25
                            val left = totalKg * 1000 - used
                            MathQuestion(
                                id = id,
                                categoryId = "mass_scales",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.90, targetScale),
                                prompt = "Solve the mass word problem",
                                focusText = "A $totalKg kg bag of sugar has ${used}g used for baking. How many grams are left?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = left.toString(),
                                unitSuffix = "g",
                                explanation = "$totalKg kg = ${totalKg * 1000}g. ${totalKg * 1000} − $used = ${left}g."
                            )
                        }
                    }
                }
            }
        }
    }

    fun generateSymmetry3D(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                // Ordered from obvious vertical/horizontal symmetry -> polygon/off-centre -> tricky diagonals
                val orderedCases = listOf(
                    Triple(ShapeType.SQUARE, 0, true),
                    Triple(ShapeType.CIRCLE, 0, true),
                    Triple(ShapeType.RECTANGLE, 0, true),
                    Triple(ShapeType.TRIANGLE, 0, true),
                    Triple(ShapeType.SQUARE, 1, true),
                    Triple(ShapeType.RECTANGLE, 1, true),
                    Triple(ShapeType.CIRCLE, 1, true),
                    Triple(ShapeType.SQUARE, 0, false),
                    Triple(ShapeType.CIRCLE, 0, false),
                    Triple(ShapeType.RECTANGLE, 0, false),
                    Triple(ShapeType.TRIANGLE, 0, false),
                    Triple(ShapeType.PENTAGON, 0, true),
                    Triple(ShapeType.HEXAGON, 0, true),
                    Triple(ShapeType.OCTAGON, 0, true),
                    Triple(ShapeType.SQUARE, 1, false),
                    Triple(ShapeType.CIRCLE, 1, false),
                    Triple(ShapeType.HEXAGON, 1, true),
                    Triple(ShapeType.OCTAGON, 1, true),
                    Triple(ShapeType.PENTAGON, 0, false),
                    Triple(ShapeType.HEXAGON, 0, false),
                    Triple(ShapeType.OCTAGON, 0, false),
                    Triple(ShapeType.TRIANGLE, 1, false),
                    Triple(ShapeType.SQUARE, 2, true),
                    Triple(ShapeType.RECTANGLE, 2, false) // classic KS2 diagonal-of-rectangle misconception!
                )
                val pick = DifficultyPhasing.pickOrdered(orderedCases, targetScale, rng, minWindowSize = 6)
                val (shape, orientation, isSym) = pick.value
                val correct = if (isSym) "Yes" else "No"
                MathQuestion(
                    id = id,
                    categoryId = "symmetry_3d",
                    level = 1,
                    relativeScale = pick.scale,
                    prompt = "Is the dashed line a true line of symmetry?",
                    visual = QuestionVisual.SymmetryDiagram(
                        shapeType = shape,
                        showMirrorLine = true,
                        isSymmetricLine = isSym,
                        lineOrientation = orientation
                    ),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = listOf("Yes", "No"),
                    explanation = if (isSym) {
                        "Both halves match exactly when folded along the dashed line."
                    } else {
                        "Folding along this dashed line does not match both halves."
                    }
                )
            }
            2 -> {
                val orderedCountSpecs = listOf(
                    Triple(ShapeType.RECTANGLE, "this rectangle", 2),
                    Triple(ShapeType.TRIANGLE, "an equilateral triangle", 3),
                    Triple(ShapeType.SQUARE, "a square", 4),
                    Triple(ShapeType.PENTAGON, "a regular pentagon", 5),
                    Triple(ShapeType.HEXAGON, "a regular hexagon", 6),
                    Triple(ShapeType.OCTAGON, "a regular octagon", 8)
                )
                val orderedQuizBank = listOf(
                    Triple("Which shape has exactly 2 lines of symmetry?", "Rectangle", listOf("Rectangle", "Square", "Equilateral triangle", "Regular pentagon")),
                    Triple("Which shape has exactly 4 lines of symmetry?", "Square", listOf("Square", "Rectangle", "Regular hexagon", "Equilateral triangle")),
                    Triple("Which shape has exactly 3 lines of symmetry?", "Equilateral triangle", listOf("Equilateral triangle", "Square", "Rectangle", "Regular pentagon")),
                    Triple("Which shape has the MOST lines of symmetry?", "Circle", listOf("Circle", "Square", "Rectangle", "Equilateral triangle")),
                    Triple("Which shape has exactly 5 lines of symmetry?", "Regular pentagon", listOf("Regular pentagon", "Square", "Regular hexagon", "Regular octagon")),
                    Triple("Which shape has exactly 6 lines of symmetry?", "Regular hexagon", listOf("Regular hexagon", "Regular pentagon", "Regular octagon", "Square")),
                    Triple("Which shape has MORE lines of symmetry than a rectangle?", "Square", listOf("Square", "Scalene triangle", "Parallelogram", "Trapezium")),
                    Triple("Which shape has exactly 8 lines of symmetry?", "Regular octagon", listOf("Regular octagon", "Regular hexagon", "Square", "Rectangle")),
                    Triple("Which shape has 0 lines of symmetry?", "Scalene triangle", listOf("Scalene triangle", "Square", "Rectangle", "Equilateral triangle")),
                    Triple("How many lines of symmetry does a regular decagon (10 sides) have?", "10", listOf("10", "5", "8", "20"))
                )
                if (rng.nextBoolean()) {
                    val pick = DifficultyPhasing.pickOrdered(orderedCountSpecs, targetScale, rng, minWindowSize = 3)
                    val (shape, label, lines) = pick.value
                    MathQuestion(
                        id = id,
                        categoryId = "symmetry_3d",
                        level = 2,
                        relativeScale = pick.scale,
                        prompt = "Count the lines of symmetry",
                        focusText = "How many lines of symmetry does $label have?",
                        visual = QuestionVisual.SymmetryDiagram(shape, showMirrorLine = false, isSymmetricLine = true),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = lines.toString(),
                        explanation = "${label.replaceFirstChar { it.uppercase() }} has $lines lines of symmetry."
                    )
                } else {
                    val pick = DifficultyPhasing.pickOrdered(orderedQuizBank, targetScale, rng, minWindowSize = 4)
                    val (quizText, correct, opts) = pick.value
                    MathQuestion(
                        id = id,
                        categoryId = "symmetry_3d",
                        level = 2,
                        relativeScale = pick.scale,
                        prompt = "Answer the symmetry question",
                        focusText = quizText,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = opts.shuffled(rng),
                        explanation = "$correct is the right answer."
                    )
                }
            }
            3 -> {
                val orderedSolids = listOf(
                    Solid3DType.CUBE, Solid3DType.SPHERE, Solid3DType.CONE, Solid3DType.CYLINDER,
                    Solid3DType.CUBOID, Solid3DType.SQUARE_PYRAMID, Solid3DType.TRIANGULAR_PRISM, Solid3DType.TETRAHEDRON
                )
                val orderedClues = listOf(
                    Triple("Which 3D shape has 6 identical square faces?", "Cube", "A cube has 6 equal square faces."),
                    Triple("Which 3D shape is shaped like a football with 1 curved surface?", "Sphere", "A sphere is completely round with 1 curved surface."),
                    Triple("Which 3D shape has 2 circular ends and 1 curved surface (like a tin can)?", "Cylinder", "A cylinder has 2 flat circular faces and 1 curved surface."),
                    Triple("Which 3D shape has 1 circular base tapering to a single point?", "Cone", "A cone has 1 circular face and comes to a point."),
                    Triple("Which 3D shape is shaped like a cereal box with rectangular faces?", "Cuboid", "A cuboid has 6 rectangular faces."),
                    Triple("Which 3D shape has a square base and 4 triangular faces meeting at a point?", "Square Pyramid", "A square pyramid has 1 square base and 4 triangular faces."),
                    Triple("Which 3D shape has 2 triangular ends joined by 3 rectangular faces?", "Triangular Prism", "A triangular prism has 2 triangles and 3 rectangles."),
                    Triple("Which 3D shape is made of 4 triangular faces?", "Triangular Pyramid", "A triangular pyramid (tetrahedron) has 4 triangular faces.")
                )
                if (rng.nextInt(3) != 0) {
                    val pick = DifficultyPhasing.pickOrdered(orderedSolids, targetScale, rng, minWindowSize = 4)
                    val target = pick.value
                    val distractors = orderedSolids.filter { it != target }.shuffled(rng).take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "symmetry_3d",
                        level = 3,
                        relativeScale = pick.scale,
                        prompt = "What is the name of this 3D shape?",
                        visual = QuestionVisual.Solid3DDiagram(target),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = target.displayName,
                        choices = (distractors + target).map { it.displayName }.shuffled(rng),
                        explanation = "This 3D solid is a ${target.displayName}."
                    )
                } else {
                    val pick = DifficultyPhasing.pickOrdered(orderedClues, targetScale, rng, minWindowSize = 4)
                    val (clueText, correct, exp) = pick.value
                    val distractors = orderedSolids.map { it.displayName }.filter { it != correct }.shuffled(rng).take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "symmetry_3d",
                        level = 3,
                        relativeScale = pick.scale,
                        prompt = "Identify the 3D shape from the clue",
                        focusText = clueText,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = exp
                    )
                }
            }
            4 -> {
                val orderedPolyhedra = listOf(
                    Solid3DType.CUBE, Solid3DType.CUBOID, Solid3DType.SQUARE_PYRAMID,
                    Solid3DType.TRIANGULAR_PRISM, Solid3DType.TETRAHEDRON
                )
                val orderedFaceQuestions = listOf(
                    Triple("What 2D shape are all 6 faces of a cube?", "Square", listOf("Square", "Triangle", "Circle", "Pentagon")),
                    Triple("What 2D shape are the two flat ends of a cylinder?", "Circle", listOf("Circle", "Square", "Triangle", "Oval")),
                    Triple("What 2D shape is the base of a square pyramid?", "Square", listOf("Square", "Triangle", "Circle", "Hexagon")),
                    Triple("What 2D shape are the two ends of a triangular prism?", "Triangle", listOf("Triangle", "Square", "Circle", "Pentagon")),
                    Triple("How many triangular faces does a square pyramid have?", "4", listOf("4", "3", "5", "6")),
                    Triple("How many triangular faces does a triangular prism have?", "2", listOf("2", "3", "4", "1")),
                    Triple("How many rectangular faces does a triangular prism have?", "3", listOf("3", "2", "4", "5")),
                    Triple("Which 3D solid has 5 faces and 5 vertices?", "Square Pyramid", listOf("Square Pyramid", "Cube", "Triangular Prism", "Triangular Pyramid")),
                    Triple("Which 3D solid has 4 faces and 4 vertices?", "Triangular Pyramid", listOf("Triangular Pyramid", "Square Pyramid", "Cube", "Triangular Prism")),
                    Triple("Which 3D solid has 5 faces and 6 vertices?", "Triangular Prism", listOf("Triangular Prism", "Square Pyramid", "Cube", "Triangular Pyramid"))
                )
                if (rng.nextInt(3) != 0) {
                    val pick = DifficultyPhasing.pickOrdered(orderedPolyhedra, targetScale, rng, minWindowSize = 3)
                    val target = pick.value
                    val askFaces = if (targetScale < 0.36) true else if (targetScale > 0.72) false else rng.nextBoolean()
                    val ans = if (askFaces) target.faces else target.vertices
                    val prop = if (askFaces) "faces" else "vertices (corners)"
                    MathQuestion(
                        id = id,
                        categoryId = "symmetry_3d",
                        level = 4,
                        relativeScale = DifficultyPhasing.calibratedScale(
                            (pick.index / 4.0) * 0.65 + if (askFaces) 0.05 else 0.30,
                            targetScale
                        ),
                        prompt = "Count the 3D shape properties",
                        focusText = "How many $prop does this ${target.displayName.lowercase()} have?",
                        visual = QuestionVisual.Solid3DDiagram(target),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "A ${target.displayName.lowercase()} has ${target.faces} faces, ${target.edges} edges, and ${target.vertices} vertices."
                    )
                } else {
                    val pick = DifficultyPhasing.pickOrdered(orderedFaceQuestions, targetScale, rng, minWindowSize = 4)
                    val (quizText, correct, opts) = pick.value
                    MathQuestion(
                        id = id,
                        categoryId = "symmetry_3d",
                        level = 4,
                        relativeScale = pick.scale,
                        prompt = "Answer the 3D shapes question",
                        focusText = quizText,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = opts.shuffled(rng),
                        explanation = "$correct is the right answer."
                    )
                }
            }
            else -> {
                val orderedPolyhedra = listOf(
                    Solid3DType.CUBE, Solid3DType.CUBOID, Solid3DType.TETRAHEDRON,
                    Solid3DType.SQUARE_PYRAMID, Solid3DType.TRIANGULAR_PRISM
                )
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        val pick = DifficultyPhasing.pickOrdered(orderedPolyhedra, targetScale, rng, minWindowSize = 4)
                        val target = pick.value
                        MathQuestion(
                            id = id,
                            categoryId = "symmetry_3d",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.20 + pick.index * 0.04, targetScale),
                            prompt = "Count the edges of the 3D shape",
                            focusText = "How many edges does this ${target.displayName.lowercase()} have?",
                            visual = QuestionVisual.Solid3DDiagram(target),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = target.edges.toString(),
                            explanation = "A ${target.displayName.lowercase()} has ${target.edges} edges."
                        )
                    }
                    1 -> {
                        val propBank = listOf(
                            Triple("Which 3D solid has 0 vertices and 0 straight edges?", "Sphere", listOf("Sphere", "Cone", "Cube", "Triangular Pyramid")),
                            Triple("Which 3D solid has 12 edges and 8 vertices?", "Cuboid", listOf("Cuboid", "Triangular Prism", "Square Pyramid", "Triangular Pyramid")),
                            Triple("Which 3D solid has 6 edges and 4 vertices?", "Triangular Pyramid", listOf("Triangular Pyramid", "Square Pyramid", "Triangular Prism", "Cube")),
                            Triple("Which 3D solid has 8 edges and 5 vertices?", "Square Pyramid", listOf("Square Pyramid", "Triangular Prism", "Cube", "Triangular Pyramid")),
                            Triple("Which 3D solid has 9 edges and 5 faces?", "Triangular Prism", listOf("Triangular Prism", "Square Pyramid", "Cube", "Triangular Pyramid"))
                        )
                        val pick = DifficultyPhasing.pickOrdered(propBank, targetScale, rng, minWindowSize = 4)
                        val (propText, correct, opts) = pick.value
                        MathQuestion(
                            id = id,
                            categoryId = "symmetry_3d",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Identify the 3D shape from its properties",
                            focusText = propText,
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = opts.shuffled(rng),
                            explanation = "$correct matches those 3D properties."
                        )
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val target = orderedPolyhedra[rng.nextInt(orderedPolyhedra.size)]
                            val total = target.faces + target.vertices
                            MathQuestion(
                                id = id,
                                categoryId = "symmetry_3d",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                                prompt = "Solve the 3D shape challenge",
                                focusText = "Add the number of faces and vertices on this ${target.displayName.lowercase()}.",
                                visual = QuestionVisual.Solid3DDiagram(target),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = total.toString(),
                                explanation = "A ${target.displayName.lowercase()} has ${target.faces} faces + ${target.vertices} vertices = $total."
                            )
                        } else {
                            data class EdgeCompare(val question: String, val answer: String, val options: List<String>, val explanation: String)
                            val compareBank = listOf(
                                EdgeCompare("How many MORE edges does a cube have than a square pyramid?", "4", listOf("4", "2", "3", "6"), "A cube has 12 edges and a square pyramid has 8 edges: 12 − 8 = 4."),
                                EdgeCompare("How many MORE edges does a cube have than a triangular prism?", "3", listOf("3", "2", "4", "6"), "A cube has 12 edges and a triangular prism has 9 edges: 12 − 9 = 3."),
                                EdgeCompare("How many MORE edges does a triangular prism have than a triangular pyramid?", "3", listOf("3", "2", "4", "5"), "A triangular prism has 9 edges and a triangular pyramid has 6 edges: 9 − 6 = 3."),
                                EdgeCompare("How many MORE edges does a square pyramid have than a triangular pyramid?", "2", listOf("2", "1", "3", "4"), "A square pyramid has 8 edges and a triangular pyramid has 6 edges: 8 − 6 = 2.")
                            )
                            val item = compareBank[rng.nextInt(compareBank.size)]
                            MathQuestion(
                                id = id,
                                categoryId = "symmetry_3d",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.90, targetScale),
                                prompt = "Compare the 3D shapes",
                                focusText = item.question,
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = item.answer,
                                choices = item.options.shuffled(rng),
                                explanation = item.explanation
                            )
                        }
                    }
                }
            }
        }
    }

    fun generateWordProblems(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val names = listOf("Maya", "Oliver", "Amira", "Noah", "Freya", "Leo", "Zara", "Theo")
        val child = names[rng.nextInt(names.size)]
        return when (level) {
            1 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (a, b) = when (tier) {
                    0 -> {
                        val x = rng.nextInt(2, 6)
                        val y = rng.nextInt(2, (10 - x).coerceAtLeast(3))
                        x to y
                    }
                    1 -> rng.nextInt(4, 9) to rng.nextInt(3, 7)
                    else -> rng.nextInt(6, 10) to rng.nextInt(5, 10)
                }
                val ans = a + b
                val (storyText, unitWord) = when (rng.nextInt(5)) {
                    0 -> "$child has $a red stickers and $b blue stickers. How many stickers altogether?" to "stickers"
                    1 -> "There are $a green frogs on a log and $b more hop onto it. How many frogs are on the log now?" to "frogs"
                    2 -> "$child picks $a apples and $b pears from the garden. How many pieces of fruit in total?" to "pieces of fruit"
                    3 -> "A library shelf has $a picture books and $b comic books. How many books altogether?" to "books"
                    else -> "$child scores $a goals on Monday and $b goals on Tuesday. How many goals in total?" to "goals"
                }
                MathQuestion(
                    id = id,
                    categoryId = "word_problems",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale((ans - 4) / 15.0, targetScale),
                    prompt = "Solve the word problem",
                    focusText = storyText,
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$a + $b = $ans $unitWord."
                )
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (start, taken) = when (tier) {
                    0 -> {
                        // No bridging across 10
                        val tens = rng.nextInt(1, 3) * 10
                        val ones = rng.nextInt(4, 10)
                        val t = rng.nextInt(2, ones)
                        (tens + ones) to t
                    }
                    1 -> {
                        val s = rng.nextInt(15, 29)
                        val t = rng.nextInt(4, 10)
                        s to t
                    }
                    else -> {
                        // Bridging across a multiple of 10
                        val tens = rng.nextInt(2, 4) * 10
                        val ones = rng.nextInt(1, 5)
                        val t = rng.nextInt(ones + 2, ones + 10)
                        (tens + ones) to t
                    }
                }
                val ans = start - taken
                val (storyText, unitWord) = when (rng.nextInt(5)) {
                    0 -> "A baker made $start scones and sold $taken of them. How many scones are left?" to "scones"
                    1 -> "$child had $start football cards and gave $taken to a friend. How many cards are left?" to "cards"
                    2 -> "There were $start ducks on the pond and $taken flew away. How many ducks stayed?" to "ducks"
                    3 -> "A book has $start pages. $child has read $taken pages. How many pages are left to read?" to "pages"
                    else -> "A florist had $start tulips and put $taken into a bouquet. How many tulips remain?" to "tulips"
                }
                val frac = when (tier) {
                    0 -> 0.20
                    1 -> 0.52
                    else -> 0.86
                }
                MathQuestion(
                    id = id,
                    categoryId = "word_problems",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Solve the word problem",
                    focusText = storyText,
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$start − $taken = $ans $unitWord left."
                )
            }
            3 -> {
                val orderedTables = listOf(2, 5, 10, 3, 4, 6, 8, 7, 9)
                val pick = DifficultyPhasing.pickOrdered(orderedTables, targetScale, rng, minWindowSize = 4)
                val perGroup = pick.value
                val groups = DifficultyPhasing.phasedInt(3, 9, targetScale, rng, minSpan = 3)
                val total = groups * perGroup
                val askDivide = when {
                    targetScale < 0.34 -> rng.nextInt(4) == 0
                    targetScale > 0.68 -> rng.nextInt(4) != 0
                    else -> rng.nextBoolean()
                }
                val scale = DifficultyPhasing.calibratedScale(
                    (pick.index / 8.0) * 0.70 + if (askDivide) 0.24 else 0.04,
                    targetScale
                )
                if (askDivide) {
                    val (storyText, unitWord) = when (rng.nextInt(4)) {
                        0 -> "$child shares $total strawberries equally between $groups friends. How many does each friend get?" to "strawberries"
                        1 -> "A teacher puts $total paintbrushes equally into $groups pots. How many brushes in each pot?" to "paintbrushes"
                        2 -> "$total cupcakes are packed equally into $groups boxes. How many cupcakes are in each box?" to "cupcakes"
                        else -> "$total marbles are shared fairly between $groups bags. How many marbles in each bag?" to "marbles"
                    }
                    MathQuestion(
                        id = id,
                        categoryId = "word_problems",
                        level = 3,
                        relativeScale = scale,
                        prompt = "Solve the word problem",
                        focusText = storyText,
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = perGroup.toString(),
                        explanation = "$total ÷ $groups = $perGroup $unitWord each."
                    )
                } else {
                    val (storyText, unitWord) = when (rng.nextInt(4)) {
                        0 -> "There are $groups packets of pencils with $perGroup pencils in each packet. How many pencils in total?" to "pencils"
                        1 -> "$child buys $groups boxes of eggs with $perGroup eggs in each box. How many eggs altogether?" to "eggs"
                        2 -> "A spider trail has $groups logs with $perGroup frogs sitting on each log. How many frogs in total?" to "frogs"
                        else -> "A school team has $groups tables with $perGroup pupils at each table. How many pupils altogether?" to "pupils"
                    }
                    MathQuestion(
                        id = id,
                        categoryId = "word_problems",
                        level = 3,
                        relativeScale = scale,
                        prompt = "Solve the word problem",
                        focusText = storyText,
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = total.toString(),
                        explanation = "$groups × $perGroup = $total $unitWord."
                    )
                }
            }
            4 -> {
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        if (rng.nextBoolean()) {
                            val startBus = rng.nextInt(15, 29)
                            val off = rng.nextInt(3, 9)
                            val on = rng.nextInt(2, 9)
                            val ans = startBus - off + on
                            MathQuestion(
                                id = id,
                                categoryId = "word_problems",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                                prompt = "Solve the two-step word problem",
                                focusText = "A London bus has $startBus passengers. At the stop, $off get off and $on get on. How many are on the bus now?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "$startBus − $off = ${startBus - off}, then ${startBus - off} + $on = $ans passengers."
                            )
                        } else {
                            val baked = rng.nextInt(24, 42)
                            val eaten = rng.nextInt(3, 9)
                            val given = rng.nextInt(3, 9)
                            val ans = baked - eaten - given
                            MathQuestion(
                                id = id,
                                categoryId = "word_problems",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.26, targetScale),
                                prompt = "Solve the two-step word problem",
                                focusText = "A café bakes $baked muffins. They sell $eaten in the morning and $given at lunch. How many muffins are left?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "$baked − $eaten = ${baked - eaten}, then ${baked - eaten} − $given = $ans muffins."
                            )
                        }
                    }
                    1 -> {
                        val packs = rng.nextInt(3, 6)
                        val perPack = listOf(2, 3, 4, 5, 6)[rng.nextInt(5)]
                        val extra = rng.nextInt(3, 12)
                        val ans = packs * perPack + extra
                        MathQuestion(
                            id = id,
                            categoryId = "word_problems",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Solve the two-step word problem",
                            focusText = "$child has $packs packs of $perPack stickers, plus $extra loose stickers. How many stickers in total?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "$packs × $perPack = ${packs * perPack}, then ${packs * perPack} + $extra = $ans stickers."
                        )
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val teams = rng.nextInt(4, 8)
                            val perTeam = rng.nextInt(6, 10)
                            val leftEarly = rng.nextInt(3, 9)
                            val ans = teams * perTeam - leftEarly
                            MathQuestion(
                                id = id,
                                categoryId = "word_problems",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                                prompt = "Solve the two-step word problem",
                                focusText = "There are $teams sports teams with $perTeam children in each. If $leftEarly children go home early, how many are left?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "$teams × $perTeam = ${teams * perTeam}, minus $leftEarly = $ans children."
                            )
                        } else {
                            val packs = rng.nextInt(5, 9)
                            val perPack = rng.nextInt(6, 10)
                            val extra = rng.nextInt(7, 16)
                            val ans = packs * perPack + extra
                            MathQuestion(
                                id = id,
                                categoryId = "word_problems",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                prompt = "Solve the two-step word problem",
                                focusText = "$child has $packs packs of $perPack stickers, plus $extra loose stickers. How many stickers in total?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "$packs × $perPack = ${packs * perPack}, then ${packs * perPack} + $extra = $ans stickers."
                            )
                        }
                    }
                }
            }
            else -> {
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        val itemCost = rng.nextInt(2, 7)
                        val qty = rng.nextInt(2, 6)
                        val paid = ((itemCost * qty) / 10 + 1) * 10
                        val change = paid - (itemCost * qty)
                        MathQuestion(
                            id = id,
                            categoryId = "word_problems",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Solve the multi-step word problem",
                            focusText = "$child buys $qty comic books at £$itemCost each and pays with £$paid. How many pounds change is left?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = change.toString(),
                            unitSuffix = "pounds",
                            explanation = "$qty × £$itemCost = £${itemCost * qty}. £$paid − £${itemCost * qty} = £$change."
                        )
                    }
                    1 -> {
                        val adultCost = rng.nextInt(7, 13)
                        val childCost = rng.nextInt(3, 7)
                        val adults = rng.nextInt(2, 4)
                        val kids = rng.nextInt(2, 5)
                        val total = adultCost * adults + childCost * kids
                        MathQuestion(
                            id = id,
                            categoryId = "word_problems",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                            prompt = "Solve the multi-step word problem",
                            focusText = "Zoo tickets cost £$adultCost for an adult and £$childCost for a child. How many pounds for $adults adults and $kids children?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = total.toString(),
                            unitSuffix = "pounds",
                            explanation = "$adults × £$adultCost = £${adultCost * adults}, $kids × £$childCost = £${childCost * kids}, total = £$total."
                        )
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val boxes = rng.nextInt(3, 7)
                            val perBox = rng.nextInt(6, 11)
                            val extra = rng.nextInt(2, 8)
                            val shareFriends = listOf(2, 3, 4, 5).firstOrNull { (boxes * perBox + extra) % it == 0 } ?: 2
                            val adjustedExtra = if ((boxes * perBox + extra) % shareFriends == 0) extra else {
                                val rem = (boxes * perBox + extra) % shareFriends
                                extra + (shareFriends - rem)
                            }
                            val total = boxes * perBox + adjustedExtra
                            val each = total / shareFriends
                            MathQuestion(
                                id = id,
                                categoryId = "word_problems",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                                prompt = "Solve the multi-step word problem",
                                focusText = "$child has $boxes bags of $perBox sweets and $adjustedExtra extra sweets, then shares ALL of them equally between $shareFriends friends. How many sweets each?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = each.toString(),
                                explanation = "$boxes × $perBox + $adjustedExtra = $total sweets. $total ÷ $shareFriends = $each each."
                            )
                        } else {
                            val perBus = listOf(10, 12, 15, 20, 25)[rng.nextInt(5)]
                            val fullBuses = rng.nextInt(3, 7)
                            val remainder = rng.nextInt(2, perBus - 1)
                            val pupils = fullBuses * perBus + remainder
                            val needed = fullBuses + 1
                            MathQuestion(
                                id = id,
                                categoryId = "word_problems",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.92, targetScale),
                                prompt = "Solve the multi-step word problem",
                                focusText = "$pupils pupils are going on a school trip. Each minibus holds $perBus pupils. How many minibuses are needed so EVERYONE has a seat?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = needed.toString(),
                                explanation = "$fullBuses minibuses hold ${fullBuses * perBus} pupils, leaving $remainder extra, so $needed minibuses are needed."
                            )
                        }
                    }
                }
            }
        }
    }

    fun generateRomanNumerals(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        fun isSubtractive(r: String): Boolean =
            r.contains("IV") || r.contains("IX") || r.contains("XL") ||
                r.contains("XC") || r.contains("CD") || r.contains("CM")

        val (candidates, maxClamp) = when (level) {
            1 -> (1..12).toList() to 15
            2 -> (13..30).toList() to 35
            3 -> (31..60).toList() to 70
            4 -> (61..100).toList() to 110
            else -> {
                val specialYears = listOf(1066, 1666, 1900, 1945, 1969, 1999, 2000, 2012, 2020, 2024, 2025, 2026)
                val stepNums = (21..199).map { it * 5 }
                (stepNums + specialYears).distinct() to 2100
            }
        }
        val ordered = candidates.sortedWith(
            compareBy<Int> { if (isSubtractive(intToRoman(it))) 1 else 0 }
                .thenBy { intToRoman(it).length }
                .thenBy { it }
        )
        val pick = DifficultyPhasing.pickOrdered(ordered, targetScale, rng, minWindowSize = 5)
        val num = pick.value
        val roman = intToRoman(num)
        val scale = pick.scale

        val askToRoman = when {
            targetScale < 0.35 -> rng.nextInt(4) == 0
            targetScale > 0.68 -> rng.nextBoolean()
            else -> rng.nextInt(3) == 0
        }
        return if (askToRoman) {
            val step = if (level == 5) listOf(10, 50, 100)[rng.nextInt(3)] else 1
            val distractors = linkedSetOf(
                intToRoman((num + step).coerceAtMost(maxClamp)),
                intToRoman((num - step).coerceAtLeast(1)),
                intToRoman((num + step * 2).coerceAtMost(maxClamp)),
                intToRoman((num + step * 4).coerceAtMost(maxClamp)),
                intToRoman((num - step * 2).coerceAtLeast(1))
            ).filter { it != roman }.take(3)
            MathQuestion(
                id = id,
                categoryId = "roman_numerals",
                level = level,
                relativeScale = scale,
                prompt = "Convert the number to Roman numerals",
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
                val orderedTemps = listOf(
                    10, 5, 12, 8, 4, 2, 14, 7, 1, 0,
                    -1, -2, -3, -4, -5, -6, -7, -8, -9
                )
                val pick = DifficultyPhasing.pickOrdered(orderedTemps, targetScale, rng, minWindowSize = 5)
                val temp = pick.value
                val correct = "${temp}°C"
                // Keep distractors at least 2°C apart so the thermometer is always crisp to read
                val choices = linkedSetOf(
                    "${temp + 2}°C",
                    "${temp - 2}°C",
                    "${-temp}°C",
                    "${temp + 5}°C",
                    "${temp - 5}°C"
                ).filter { it != correct }.take(3)
                MathQuestion(
                    id = id,
                    categoryId = "negative_temp",
                    level = 1,
                    relativeScale = pick.scale,
                    prompt = "What temperature does the thermometer show?",
                    visual = QuestionVisual.ThermometerDiagram(minTemp = -10, maxTemp = 15, currentTemp = temp),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (choices + correct).shuffled(rng),
                    explanation = "The red liquid reaches $correct."
                )
            }
            2 -> {
                val askColder = rng.nextBoolean()
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        val a = rng.nextInt(-8, 0)
                        val b = rng.nextInt(1, 10)
                        val ans = if (askColder) minOf(a, b) else maxOf(a, b)
                        val correct = "${ans}°C"
                        val other = "${if (ans == a) b else a}°C"
                        MathQuestion(
                            id = id,
                            categoryId = "negative_temp",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.18, targetScale),
                            prompt = "Compare the temperatures",
                            focusText = if (askColder) "Which temperature is COLDER?" else "Which temperature is WARMER?",
                            expression = "${a}°C   or   ${b}°C",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = listOf(correct, other).shuffled(rng),
                            explanation = "$correct is ${if (askColder) "lower (colder)" else "higher (warmer)"} than $other."
                        )
                    }
                    1 -> {
                        val a = rng.nextInt(-10, -1)
                        val b = rng.nextInt(-10, -1).let { if (it == a) if (a < -2) a + 2 else a - 2 else it }
                        val ans = if (askColder) minOf(a, b) else maxOf(a, b)
                        val correct = "${ans}°C"
                        val other = "${if (ans == a) b else a}°C"
                        MathQuestion(
                            id = id,
                            categoryId = "negative_temp",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Compare the temperatures",
                            focusText = if (askColder) "Which temperature is COLDER?" else "Which temperature is WARMER?",
                            expression = "${a}°C   or   ${b}°C",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = listOf(correct, other).shuffled(rng),
                            explanation = "$correct is ${if (askColder) "lower (colder)" else "higher (warmer)"} than $other."
                        )
                    }
                    else -> {
                        val temps = (-12..9).shuffled(rng).take(4)
                        val ans = if (askColder) temps.min() else temps.max()
                        val correct = "${ans}°C"
                        MathQuestion(
                            id = id,
                            categoryId = "negative_temp",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Compare the temperatures",
                            focusText = if (askColder) "Which of these temperatures is the COLDEST?" else "Which of these temperatures is the WARMEST?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = temps.map { "${it}°C" }.shuffled(rng),
                            explanation = "$correct is the ${if (askColder) "lowest (coldest)" else "highest (warmest)"} temperature."
                        )
                    }
                }
            }
            3 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val warmUp = when (tier) {
                    0 -> true
                    1 -> rng.nextBoolean()
                    else -> false
                }
                if (warmUp) {
                    val start = if (tier == 0) rng.nextInt(-5, -1) else rng.nextInt(-8, -2)
                    val rise = rng.nextInt(abs(start) + 1, abs(start) + if (tier == 0) 6 else 10)
                    val ans = start + rise
                    val correct = "${ans}°C"
                    val distractors = linkedSetOf(
                        "${ans - 1}°C",
                        "${ans + 1}°C",
                        "${-ans}°C",
                        "${ans + 2}°C",
                        "${ans - 2}°C"
                    ).filter { it != correct }.take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "negative_temp",
                        level = 3,
                        relativeScale = DifficultyPhasing.calibratedScale(if (tier == 0) 0.22 else 0.54, targetScale),
                        prompt = "Work out the new temperature",
                        focusText = "Starts at ${start}°C and warms up by ${rise}°C. What is the new temperature?",
                        visual = QuestionVisual.ThermometerDiagram(minTemp = -10, maxTemp = 12, currentTemp = start),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = "$start + $rise = $ans, so it becomes $correct."
                    )
                } else {
                    val start = if (tier == 1) rng.nextInt(2, 6) else rng.nextInt(3, 9)
                    val drop = rng.nextInt(start + 1, start + if (tier == 1) 6 else 10)
                    val ans = start - drop
                    val correct = "${ans}°C"
                    val distractors = linkedSetOf(
                        "${ans - 1}°C",
                        "${ans + 1}°C",
                        "${abs(ans)}°C",
                        "${ans + 2}°C",
                        "${ans - 2}°C"
                    ).filter { it != correct }.take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "negative_temp",
                        level = 3,
                        relativeScale = DifficultyPhasing.calibratedScale(if (tier == 1) 0.58 else 0.88, targetScale),
                        prompt = "Work out the new temperature",
                        focusText = "Starts at ${start}°C and drops by ${drop}°C. What is the new temperature?",
                        visual = QuestionVisual.ThermometerDiagram(minTemp = -10, maxTemp = 12, currentTemp = start),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = "$start − $drop = $ans, so it becomes $correct."
                    )
                }
            }
            4 -> {
                val coldPlaces = listOf("Inverness", "Edinburgh", "Aberdeen", "Snowdonia", "Belfast", "York")
                val warmPlaces = listOf("Cornwall", "Brighton", "London", "Cardiff", "Devon", "Bristol")
                val p1 = coldPlaces[rng.nextInt(coldPlaces.size)]
                val p2 = warmPlaces[rng.nextInt(warmPlaces.size)]
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val bothNeg = tier == 2
                val low = when (tier) {
                    0 -> rng.nextInt(-5, -1)
                    1 -> rng.nextInt(-10, -3)
                    else -> rng.nextInt(-15, -5)
                }
                val high = when (tier) {
                    0 -> rng.nextInt(1, 7)
                    1 -> rng.nextInt(5, 14)
                    else -> rng.nextInt(low + 3, 0)
                }
                val diff = high - low
                val explanation = if (bothNeg) {
                    "Counting up from ${low}°C to ${high}°C is a difference of ${diff}°C."
                } else {
                    "From $low to 0 is ${abs(low)}, plus $high above zero makes ${diff}°C difference."
                }
                val frac = when (tier) {
                    0 -> 0.22
                    1 -> 0.54
                    else -> 0.88
                }
                MathQuestion(
                    id = id,
                    categoryId = "negative_temp",
                    level = 4,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Find the difference in temperature",
                    focusText = "$p1 is ${low}°C and $p2 is ${high}°C.",
                    expression = "${low}°C  to  ${high}°C",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = diff.toString(),
                    unitSuffix = "°C",
                    explanation = explanation
                )
            }
            else -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val subtractMode = when (tier) {
                    0 -> false
                    1 -> rng.nextBoolean()
                    else -> true
                }
                if (subtractMode) {
                    val start = if (tier == 1) rng.nextInt(2, 7) else rng.nextInt(-8, 6)
                    val sub = if (tier == 1) rng.nextInt(start + 1, start + 7) else rng.nextInt(abs(start).coerceAtLeast(4) + 3, 19)
                    val ans = start - sub
                    val correct = ans.toString()
                    val distractors = linkedSetOf(
                        (ans - 2).toString(),
                        (ans + 2).toString(),
                        (-ans).toString(),
                        (start + sub).toString(),
                        (ans + 1).toString(),
                        (ans - 1).toString()
                    ).filter { it != correct }.take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "negative_temp",
                        level = 5,
                        relativeScale = DifficultyPhasing.calibratedScale(if (tier == 1) 0.56 else 0.88, targetScale),
                        prompt = "Subtract across zero",
                        expression = "$start − $sub = ?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = "Starting at $start and counting back $sub lands on $ans."
                    )
                } else {
                    val start = if (tier == 0) rng.nextInt(-7, -1) else rng.nextInt(-14, -4)
                    val add = if (tier == 0) rng.nextInt(abs(start) + 1, abs(start) + 7) else rng.nextInt(4, 20)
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
                        relativeScale = DifficultyPhasing.calibratedScale(if (tier == 0) 0.22 else 0.52, targetScale),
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
    }

    fun generateCoordinatesGrids(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (x, y) = when (tier) {
                    0 -> {
                        val a = rng.nextInt(1, 4)
                        val b = rng.nextInt(1, 4).let { if (it == a) (it % 3) + 1 else it }
                        a to b
                    }
                    1 -> {
                        val a = rng.nextInt(1, 6)
                        val b = rng.nextInt(1, 6).let { if (it == a) (it % 5) + 1 else it }
                        a to b
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val v = rng.nextInt(1, 6)
                            if (rng.nextBoolean()) 0 to v else v to 0
                        } else {
                            val a = rng.nextInt(3, 6)
                            val b = rng.nextInt(2, 6).let { if (it == a) (it % 5) + 1 else it }
                            a to b
                        }
                    }
                }
                val correct = "($x, $y)"
                val choices = linkedSetOf(
                    "($y, $x)",
                    "(${(x + 1).coerceAtMost(5)}, $y)",
                    "(${(x - 1).coerceAtLeast(0)}, $y)",
                    "($x, ${(y - 1).coerceAtLeast(0)})",
                    "($x, ${(y + 1).coerceAtMost(5)})"
                ).filter { it != correct }.take(3)
                val frac = when (tier) {
                    0 -> 0.20
                    1 -> 0.52
                    else -> if (x == 0 || y == 0) 0.88 else 0.82
                }
                MathQuestion(
                    id = id,
                    categoryId = "coordinates_grids",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Along the corridor, up the stairs! What are the star's coordinates?",
                    visual = QuestionVisual.CoordinateGridDiagram(minCoord = 0, maxCoord = 5, pointX = x, pointY = y),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (choices + correct).shuffled(rng),
                    explanation = "Go across to x = $x, then up to y = $y, giving $correct."
                )
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (x, y) = when (tier) {
                    0 -> rng.nextInt(1, 5) to rng.nextInt(1, 5)
                    1 -> rng.nextInt(1, 7) to rng.nextInt(1, 7)
                    else -> {
                        if (rng.nextFloat() < 0.65f) {
                            val v = rng.nextInt(1, 7)
                            if (rng.nextBoolean()) 0 to v else v to 0
                        } else {
                            rng.nextInt(4, 7) to rng.nextInt(4, 7)
                        }
                    }
                }
                val askX = when (tier) {
                    0 -> true
                    else -> rng.nextBoolean()
                }
                val ans = if (askX) x else y
                val frac = when (tier) {
                    0 -> 0.20
                    1 -> 0.52
                    else -> 0.86
                }
                MathQuestion(
                    id = id,
                    categoryId = "coordinates_grids",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Read a coordinate on the grid",
                    focusText = "What is the ${if (askX) "x-coordinate (across)" else "y-coordinate (up)"} of the star?",
                    visual = QuestionVisual.CoordinateGridDiagram(minCoord = 0, maxCoord = 6, pointX = x, pointY = y),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "The star is at ($x, $y), so its ${if (askX) "x" else "y"}-coordinate is $ans."
                )
            }
            3 -> {
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        val x = rng.nextInt(1, 4)
                        val y = rng.nextInt(1, 4)
                        val dxMag = rng.nextInt(1, 3)
                        val dyMag = rng.nextInt(1, 3)
                        val nx = x + dxMag
                        val ny = y + dyMag
                        val correct = "($nx, $ny)"
                        val choices = linkedSetOf(
                            "($ny, $nx)",
                            "($nx, $y)",
                            "($x, $ny)",
                            "(${(nx + 1).coerceAtMost(6)}, $ny)",
                            "($nx, ${(ny - 1).coerceAtLeast(0)})"
                        ).filter { it != correct }.take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "coordinates_grids",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Translate the star on the grid",
                            focusText = "Move $dxMag right and $dyMag up. Where does it land?",
                            visual = QuestionVisual.CoordinateGridDiagram(minCoord = 0, maxCoord = 6, pointX = x, pointY = y),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (choices + correct).shuffled(rng),
                            explanation = "Moving $dxMag right and $dyMag up from ($x, $y) lands on $correct."
                        )
                    }
                    1 -> {
                        val moveRight = rng.nextBoolean()
                        val moveUp = !moveRight || rng.nextBoolean()
                        val x = if (moveRight) rng.nextInt(1, 4) else rng.nextInt(3, 6)
                        val y = if (moveUp) rng.nextInt(1, 4) else rng.nextInt(3, 6)
                        val dxMag = rng.nextInt(1, 3)
                        val dyMag = rng.nextInt(1, 3)
                        val dx = if (moveRight) dxMag else -dxMag
                        val dy = if (moveUp) dyMag else -dyMag
                        val nx = x + dx
                        val ny = y + dy
                        val correct = "($nx, $ny)"
                        val hDir = if (moveRight) "right" else "left"
                        val vDir = if (moveUp) "up" else "down"
                        val choices = linkedSetOf(
                            "($ny, $nx)",
                            "(${x + dx}, $y)",
                            "($x, ${y + dy})",
                            "(${x - dx}, ${y - dy})",
                            "(${(nx + 1).coerceAtMost(6)}, $ny)",
                            "($nx, ${(ny - 1).coerceAtLeast(0)})"
                        ).filter { it != correct }.take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "coordinates_grids",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                            prompt = "Translate the star on the grid",
                            focusText = "Move $dxMag $hDir and $dyMag $vDir. Where does it land?",
                            visual = QuestionVisual.CoordinateGridDiagram(minCoord = 0, maxCoord = 6, pointX = x, pointY = y),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (choices + correct).shuffled(rng),
                            explanation = "Moving $dxMag $hDir and $dyMag $vDir from ($x, $y) lands on $correct."
                        )
                    }
                    else -> {
                        // UK Y4/Y5 missing 4th vertex of a rectangle in the 1st quadrant
                        val x1 = rng.nextInt(1, 4)
                        val x2 = x1 + rng.nextInt(2, 4)
                        val y1 = rng.nextInt(1, 4)
                        val y2 = y1 + rng.nextInt(2, 4)
                        val corners = listOf(x1 to y1, x2 to y1, x2 to y2, x1 to y2)
                        val missingIdx = rng.nextInt(4)
                        val (mx, my) = corners[missingIdx]
                        val shown = corners.filterIndexed { i, _ -> i != missingIdx }
                        val correct = "($mx, $my)"
                        val distractors = linkedSetOf(
                            "($my, $mx)",
                            "(${mx + 1}, $my)",
                            "(${(mx - 1).coerceAtLeast(0)}, $my)",
                            "($mx, ${my + 1})",
                            "($mx, ${(my - 1).coerceAtLeast(0)})"
                        ).filter { it != correct && it !in shown.map { (sx, sy) -> "($sx, $sy)" } }.take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "coordinates_grids",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                            prompt = "Find the missing rectangle corner",
                            focusText = "Three corners of a rectangle are ${shown.joinToString(", ") { "(${it.first}, ${it.second})" }}. What is the missing 4th corner?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "Match the x-coordinates ($x1 and $x2) and y-coordinates ($y1 and $y2): the missing corner is $correct."
                        )
                    }
                }
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (x, y) = when (tier) {
                    0 -> {
                        // Q1 or Q2 (positive y, introductory negative x)
                        val px = listOf(-3, -2, -1, 1, 2, 3)[rng.nextInt(6)]
                        val pyCandidates = listOf(1, 2, 3).filter { it != px && it != -px }.ifEmpty { listOf(2) }
                        val py = pyCandidates[rng.nextInt(pyCandidates.size)]
                        px to py
                    }
                    1 -> {
                        // Mixed one-negative quadrants (Q2 or Q4)
                        if (rng.nextBoolean()) {
                            val px = listOf(-3, -2, -1)[rng.nextInt(3)]
                            val py = listOf(1, 2, 3).filter { it != -px }[rng.nextInt(2)]
                            px to py
                        } else {
                            val px = listOf(1, 2, 3)[rng.nextInt(3)]
                            val py = listOf(-3, -2, -1).filter { it != -px }[rng.nextInt(2)]
                            px to py
                        }
                    }
                    else -> {
                        // Quadrant 3 (both negative!)
                        val px = listOf(-3, -2, -1)[rng.nextInt(3)]
                        val py = listOf(-3, -2, -1).filter { it != px }[rng.nextInt(2)]
                        px to py
                    }
                }
                val correct = "($x, $y)"
                val choices = linkedSetOf(
                    "($y, $x)",
                    "(${-x}, $y)",
                    "($x, ${-y})",
                    "(${-x}, ${-y})"
                ).filter { it != correct }.take(3)
                val frac = when (tier) {
                    0 -> 0.22
                    1 -> 0.56
                    else -> 0.88
                }
                MathQuestion(
                    id = id,
                    categoryId = "coordinates_grids",
                    level = 4,
                    relativeScale = DifficultyPhasing.calibratedScale(frac, targetScale),
                    prompt = "Read the star's coordinates on the 4-quadrant grid",
                    visual = QuestionVisual.CoordinateGridDiagram(minCoord = -4, maxCoord = 4, pointX = x, pointY = y),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (choices + correct).shuffled(rng),
                    explanation = "Go horizontally to $x and vertically to $y, giving $correct."
                )
            }
            else -> {
                when (DifficultyPhasing.pickTier3(targetScale, rng)) {
                    0 -> {
                        // Reflect a Q1 point across y-axis or x-axis
                        val x = rng.nextInt(1, 4)
                        val y = rng.nextInt(1, 4)
                        val reflectYAxis = rng.nextBoolean()
                        val rx = if (reflectYAxis) -x else x
                        val ry = if (reflectYAxis) y else -y
                        val correct = "($rx, $ry)"
                        val choices = linkedSetOf(
                            "(${-rx}, ${-ry})",
                            "(${-x}, ${-y})",
                            "($x, $y)",
                            "($ry, $rx)",
                            "($y, $x)"
                        ).filter { it != correct }.take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "coordinates_grids",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "Reflect the star on the grid",
                            focusText = "Reflect across the ${if (reflectYAxis) "y-axis (vertical)" else "x-axis (horizontal)"}. Where is the new point?",
                            visual = QuestionVisual.CoordinateGridDiagram(minCoord = -4, maxCoord = 4, pointX = x, pointY = y),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (choices + correct).shuffled(rng),
                            explanation = "Reflecting ($x, $y) across the ${if (reflectYAxis) "y-axis flips x" else "x-axis flips y"}, giving $correct."
                        )
                    }
                    1 -> {
                        // Reflect a point with negative coordinate(s)
                        val x = listOf(-3, -2, -1)[rng.nextInt(3)]
                        val y = listOf(-3, -2, -1, 1, 2, 3)[rng.nextInt(6)]
                        val reflectYAxis = rng.nextBoolean()
                        val rx = if (reflectYAxis) -x else x
                        val ry = if (reflectYAxis) y else -y
                        val correct = "($rx, $ry)"
                        val choices = linkedSetOf(
                            "(${-rx}, ${-ry})",
                            "(${-x}, ${-y})",
                            "($x, $y)",
                            "($ry, $rx)",
                            "($y, $x)"
                        ).filter { it != correct }.take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "coordinates_grids",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                            prompt = "Reflect the star on the grid",
                            focusText = "Reflect across the ${if (reflectYAxis) "y-axis (vertical)" else "x-axis (horizontal)"}. Where is the new point?",
                            visual = QuestionVisual.CoordinateGridDiagram(
                                minCoord = -4,
                                maxCoord = 4,
                                pointX = x,
                                pointY = y,
                                mirrorAxis = if (reflectYAxis) "y" else "x"
                            ),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (choices + correct).shuffled(rng),
                            explanation = "Reflecting ($x, $y) across the ${if (reflectYAxis) "y-axis flips x" else "x-axis flips y"}, giving $correct."
                        )
                    }
                    else -> {
                        // UK Y6 missing 4th rectangle vertex across 4 quadrants
                        val x1 = rng.nextInt(-3, 0)
                        val x2 = rng.nextInt(1, 4)
                        val y1 = rng.nextInt(-3, 0)
                        val y2 = rng.nextInt(1, 4)
                        val corners = listOf(x1 to y1, x2 to y1, x2 to y2, x1 to y2)
                        val missingIdx = rng.nextInt(4)
                        val (mx, my) = corners[missingIdx]
                        val shown = corners.filterIndexed { i, _ -> i != missingIdx }
                        val shownStrs = shown.map { "(${it.first}, ${it.second})" }.toSet()
                        val correct = "($mx, $my)"
                        val distractors = linkedSetOf(
                            "(${-mx}, $my)",
                            "($mx, ${-my})",
                            "(${-mx}, ${-my})",
                            "($my, $mx)",
                            "(${mx + 1}, $my)",
                            "(${mx - 1}, $my)",
                            "($mx, ${my - 1})",
                            "($mx, ${my + 1})"
                        ).filter { it != correct && it !in shownStrs }.take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "coordinates_grids",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.90, targetScale),
                            prompt = "Find the missing rectangle corner",
                            focusText = "Three corners of a rectangle are ${shown.joinToString(", ") { "(${it.first}, ${it.second})" }}. Find the 4th corner!",
                            visual = QuestionVisual.CoordinateGridDiagram(
                                minCoord = -4,
                                maxCoord = 4,
                                pointX = shown.first().first,
                                pointY = shown.first().second,
                                extraPoints = shown.drop(1)
                            ),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "The rectangle uses x = $x1, $x2 and y = $y1, $y2, so the missing corner is $correct."
                        )
                    }
                }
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
