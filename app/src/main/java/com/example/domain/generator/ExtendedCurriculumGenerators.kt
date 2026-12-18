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
                val n = rng.nextInt(1, 7)
                val ans = n * 2
                val useMirror = rng.nextBoolean()
                if (useMirror) {
                    MathQuestion(
                        id = id,
                        categoryId = "doubles_halves",
                        level = 1,
                        relativeScale = (0.16 + n * 0.11).coerceAtMost(0.82),
                        prompt = "Double $n! How many lily pads altogether?",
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
                        relativeScale = (0.18 + n * 0.11).coerceAtMost(0.84),
                        prompt = "Two equal groups of $n $noun! What is double $n?",
                        visual = QuestionVisual.DotCluster(listOf(n, n), styleIdx),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Double $n is $n + $n = $ans."
                    )
                }
            }
            2 -> {
                val n = if (targetScale < 0.45) rng.nextInt(3, 9) else rng.nextInt(5, 13)
                val ans = n * 2
                val scale = if (n == 5 || n == 10) 0.28 else (0.40 + (n - 3) * 0.055).coerceAtMost(0.90)
                val exprMode = rng.nextBoolean()
                MathQuestion(
                    id = id,
                    categoryId = "doubles_halves",
                    level = 2,
                    relativeScale = scale,
                    prompt = if (exprMode) "What is double $n?" else "Work out this double!",
                    expression = if (exprMode) "Double $n = ?" else "$n + $n = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "Double $n is $n + $n = $ans."
                )
            }
            3 -> {
                val half = if (targetScale < 0.45) rng.nextInt(2, 8) else rng.nextInt(4, 13)
                val total = half * 2
                val scale = if (total == 10 || total == 20) 0.28 else (0.38 + half * 0.045).coerceAtMost(0.88)
                val showVisual = half <= 6 && rng.nextBoolean()
                val prompt = when {
                    showVisual -> "Share $total equally into two halves. How many in one half?"
                    rng.nextBoolean() -> "What is half of $total?"
                    else -> "Share $total lily pads equally between 2 frogs. How many each?"
                }
                MathQuestion(
                    id = id,
                    categoryId = "doubles_halves",
                    level = 3,
                    relativeScale = scale,
                    prompt = prompt,
                    visual = if (showVisual) QuestionVisual.DoublesMirrorDiagram(countPerSide = half, isHalving = true) else null,
                    expression = "Half of $total = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = half.toString(),
                    explanation = "Half of $total is $half because $half + $half = $total."
                )
            }
            4 -> {
                val n = when {
                    targetScale < 0.35 -> listOf(10, 12, 13, 14, 20, 21, 22, 23, 24, 30, 31, 32, 33, 34, 40, 41, 42, 43, 44)[rng.nextInt(19)]
                    else -> rng.nextInt(11, 50)
                }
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
                val askHalf = targetScale >= 0.45 && rng.nextBoolean() || targetScale >= 0.70
                if (askHalf) {
                    val half = rng.nextInt(26, 100)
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
                    val n = rng.nextInt(52, 200)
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
        val items = listOf("parcel", "bag of flour", "melon", "box of apples", "pumpkin", "cake")
        val item = items[rng.nextInt(items.size)]
        return when (level) {
            1 -> {
                val maxG = listOf(600, 800, 1000)[rng.nextInt(3)]
                val steps = maxG / 100
                val value = rng.nextInt(1, steps) * 100
                MathQuestion(
                    id = id,
                    categoryId = "mass_scales",
                    level = 1,
                    relativeScale = 0.35,
                    prompt = "Read the weight of the $item on the scale",
                    visual = QuestionVisual.DialScaleDiagram(maxGrams = maxG, stepGrams = 100, pointerGrams = value),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    unitSuffix = "g",
                    explanation = "The pointer points straight to ${value}g."
                )
            }
            2 -> {
                val use1000 = targetScale >= 0.50 && rng.nextBoolean()
                val maxG = if (use1000) 1000 else 500
                val steps = maxG / 50
                val value = rng.nextInt(1, steps) * 50
                MathQuestion(
                    id = id,
                    categoryId = "mass_scales",
                    level = 2,
                    relativeScale = if (value % 100 == 0) 0.38 else 0.72,
                    prompt = "How heavy is the $item (in grams)?",
                    visual = QuestionVisual.DialScaleDiagram(maxGrams = maxG, stepGrams = 50, pointerGrams = value),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    unitSuffix = "g",
                    explanation = "Each mark is 50g, so the pointer shows ${value}g."
                )
            }
            3 -> {
                val maxG = if (rng.nextBoolean()) 400 else 500
                val steps = maxG / 25
                val value = rng.nextInt(1, steps) * 25
                MathQuestion(
                    id = id,
                    categoryId = "mass_scales",
                    level = 3,
                    relativeScale = if (value % 100 == 0) 0.42 else if (value % 50 == 0) 0.62 else 0.84,
                    prompt = "Look closely at the marks! What weight is shown?",
                    visual = QuestionVisual.DialScaleDiagram(maxGrams = maxG, stepGrams = 25, pointerGrams = value),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    unitSuffix = "g",
                    explanation = "Each small division is 25g, so the needle points to ${value}g."
                )
            }
            4 -> {
                val kgToG = rng.nextBoolean()
                if (kgToG) {
                    val kgPairs = listOf(
                        "0.25" to 250, "0.5" to 500, "0.75" to 750, "1.2" to 1200, "1.25" to 1250,
                        "1.5" to 1500, "1.75" to 1750, "2" to 2000, "2.25" to 2250, "2.5" to 2500,
                        "2.75" to 2750, "3" to 3000, "3.2" to 3200, "3.5" to 3500, "4" to 4000,
                        "4.5" to 4500, "5" to 5000, "6" to 6000, "7.5" to 7500
                    )
                    val (kgStr, grams) = kgPairs[rng.nextInt(kgPairs.size)]
                    MathQuestion(
                        id = id,
                        categoryId = "mass_scales",
                        level = 4,
                        relativeScale = if (grams % 1000 == 0) 0.42 else if (grams % 500 == 0) 0.65 else 0.82,
                        prompt = "Convert kilograms into grams",
                        expression = "$kgStr kg = ? g",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = grams.toString(),
                        unitSuffix = "g",
                        explanation = "1 kg = 1,000 g, so $kgStr kg = $grams g."
                    )
                } else {
                    val halfKg = rng.nextInt(2, 15)
                    val grams = halfKg * 500
                    val kgStr = if (grams % 1000 == 0) "${grams / 1000}" else "${grams / 1000}.5"
                    MathQuestion(
                        id = id,
                        categoryId = "mass_scales",
                        level = 4,
                        relativeScale = if (grams % 1000 == 0) 0.48 else 0.78,
                        prompt = "Convert grams into kilograms",
                        expression = "$grams g = ? kg",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = kgStr,
                        allowDecimal = grams % 1000 != 0,
                        unitSuffix = "kg",
                        explanation = "Divide by 1,000: $grams g = $kgStr kg."
                    )
                }
            }
            else -> {
                when (rng.nextInt(4)) {
                    0 -> {
                        val bag1 = rng.nextInt(3, 13) * 100
                        val bag2 = rng.nextInt(2, 11) * 50
                        val total = bag1 + bag2
                        MathQuestion(
                            id = id,
                            categoryId = "mass_scales",
                            level = 5,
                            relativeScale = 0.74,
                            prompt = "A bag of flour weighs ${bag1}g and a box of raisins weighs ${bag2}g. What is their total mass?",
                            expression = "${bag1}g + ${bag2}g = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = total.toString(),
                            unitSuffix = "g",
                            explanation = "$bag1 + $bag2 = ${total}g."
                        )
                    }
                    1 -> {
                        val totalKg = rng.nextInt(1, 4)
                        val used = rng.nextInt(3, 15) * 50
                        val left = totalKg * 1000 - used
                        MathQuestion(
                            id = id,
                            categoryId = "mass_scales",
                            level = 5,
                            relativeScale = 0.84,
                            prompt = "A $totalKg kg bag of sugar has ${used}g used for baking. How many grams are left?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = left.toString(),
                            unitSuffix = "g",
                            explanation = "$totalKg kg = ${totalKg * 1000}g. ${totalKg * 1000} − $used = ${left}g."
                        )
                    }
                    2 -> {
                        val count = rng.nextInt(3, 8)
                        val eachG = listOf(120, 125, 150, 200, 250)[rng.nextInt(5)]
                        val total = count * eachG
                        MathQuestion(
                            id = id,
                            categoryId = "mass_scales",
                            level = 5,
                            relativeScale = 0.80,
                            prompt = "$count identical apples each weigh ${eachG}g. What is their total mass?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = total.toString(),
                            unitSuffix = "g",
                            explanation = "$count × ${eachG}g = ${total}g."
                        )
                    }
                    else -> {
                        val kgTenths = rng.nextInt(11, 29).let { if (it % 10 == 0) it + 2 else it }
                        val extraG = rng.nextInt(3, 10) * 50
                        val totalG = kgTenths * 100 + extraG
                        val kgStr = "${kgTenths / 10}.${kgTenths % 10}"
                        MathQuestion(
                            id = id,
                            categoryId = "mass_scales",
                            level = 5,
                            relativeScale = 0.88,
                            prompt = "A pumpkin weighs $kgStr kg and a melon weighs ${extraG}g. What is their combined mass in grams?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = totalG.toString(),
                            unitSuffix = "g",
                            explanation = "$kgStr kg = ${kgTenths * 100}g, plus ${extraG}g = ${totalG}g."
                        )
                    }
                }
            }
        }
    }

    fun generateSymmetry3D(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                // Varied shapes & valid/invalid orientations, with neutral line colour (no Yes/No colour spoiler!)
                val cases = listOf(
                    Triple(ShapeType.SQUARE, 0, true),
                    Triple(ShapeType.SQUARE, 1, true),
                    Triple(ShapeType.SQUARE, 2, true),
                    Triple(ShapeType.SQUARE, 0, false),
                    Triple(ShapeType.SQUARE, 1, false),
                    Triple(ShapeType.RECTANGLE, 0, true),
                    Triple(ShapeType.RECTANGLE, 1, true),
                    Triple(ShapeType.RECTANGLE, 2, false), // classic KS2 diagonal-of-rectangle misconception!
                    Triple(ShapeType.RECTANGLE, 0, false),
                    Triple(ShapeType.TRIANGLE, 0, true),
                    Triple(ShapeType.TRIANGLE, 0, false),
                    Triple(ShapeType.TRIANGLE, 1, false),
                    Triple(ShapeType.PENTAGON, 0, true),
                    Triple(ShapeType.PENTAGON, 0, false),
                    Triple(ShapeType.HEXAGON, 0, true),
                    Triple(ShapeType.HEXAGON, 1, true),
                    Triple(ShapeType.HEXAGON, 0, false),
                    Triple(ShapeType.OCTAGON, 0, true),
                    Triple(ShapeType.OCTAGON, 1, true),
                    Triple(ShapeType.OCTAGON, 0, false),
                    Triple(ShapeType.CIRCLE, 0, true),
                    Triple(ShapeType.CIRCLE, 1, true),
                    Triple(ShapeType.CIRCLE, 0, false),
                    Triple(ShapeType.CIRCLE, 1, false)
                )
                val (shape, orientation, isSym) = cases[rng.nextInt(cases.size)]
                val correct = if (isSym) "Yes" else "No"
                MathQuestion(
                    id = id,
                    categoryId = "symmetry_3d",
                    level = 1,
                    relativeScale = if (shape == ShapeType.RECTANGLE && orientation == 2) 0.76 else if (isSym) 0.36 else 0.56,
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
                val countSpecs = listOf(
                    Triple(ShapeType.RECTANGLE, "this rectangle", 2),
                    Triple(ShapeType.TRIANGLE, "an equilateral triangle", 3),
                    Triple(ShapeType.SQUARE, "a square", 4),
                    Triple(ShapeType.PENTAGON, "a regular pentagon", 5),
                    Triple(ShapeType.HEXAGON, "a regular hexagon", 6),
                    Triple(ShapeType.OCTAGON, "a regular octagon", 8)
                )
                if (rng.nextBoolean()) {
                    val (shape, label, lines) = countSpecs[rng.nextInt(countSpecs.size)]
                    MathQuestion(
                        id = id,
                        categoryId = "symmetry_3d",
                        level = 2,
                        relativeScale = (0.45 + lines * 0.055).coerceAtMost(0.88),
                        prompt = "How many lines of symmetry does $label have?",
                        visual = QuestionVisual.SymmetryDiagram(shape, showMirrorLine = false, isSymmetricLine = true),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = lines.toString(),
                        explanation = "${label.replaceFirstChar { it.uppercase() }} has $lines lines of symmetry."
                    )
                } else {
                    val quizBank = listOf(
                        Triple("Which shape has exactly 2 lines of symmetry?", "Rectangle", listOf("Rectangle", "Square", "Equilateral triangle", "Regular pentagon")),
                        Triple("Which shape has exactly 4 lines of symmetry?", "Square", listOf("Square", "Rectangle", "Regular hexagon", "Equilateral triangle")),
                        Triple("Which shape has exactly 3 lines of symmetry?", "Equilateral triangle", listOf("Equilateral triangle", "Square", "Rectangle", "Regular pentagon")),
                        Triple("Which shape has exactly 5 lines of symmetry?", "Regular pentagon", listOf("Regular pentagon", "Square", "Regular hexagon", "Regular octagon")),
                        Triple("Which shape has exactly 6 lines of symmetry?", "Regular hexagon", listOf("Regular hexagon", "Regular pentagon", "Regular octagon", "Square")),
                        Triple("Which shape has exactly 8 lines of symmetry?", "Regular octagon", listOf("Regular octagon", "Regular hexagon", "Square", "Rectangle")),
                        Triple("Which shape has the MOST lines of symmetry?", "Circle", listOf("Circle", "Square", "Rectangle", "Equilateral triangle")),
                        Triple("Which shape has MORE lines of symmetry than a rectangle?", "Square", listOf("Square", "Scalene triangle", "Parallelogram", "Trapezium")),
                        Triple("Which shape has 0 lines of symmetry?", "Scalene triangle", listOf("Scalene triangle", "Square", "Rectangle", "Equilateral triangle")),
                        Triple("How many lines of symmetry does a regular decagon (10 sides) have?", "10", listOf("10", "5", "8", "20"))
                    )
                    val (prompt, correct, opts) = quizBank[rng.nextInt(quizBank.size)]
                    MathQuestion(
                        id = id,
                        categoryId = "symmetry_3d",
                        level = 2,
                        relativeScale = 0.68,
                        prompt = prompt,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = opts.shuffled(rng),
                        explanation = "$correct is the right answer."
                    )
                }
            }
            3 -> {
                val solids = Solid3DType.entries
                if (rng.nextInt(3) != 0) {
                    val target = solids[rng.nextInt(solids.size)]
                    val distractors = solids.filter { it != target }.shuffled(rng).take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "symmetry_3d",
                        level = 3,
                        relativeScale = if (target == Solid3DType.CUBE || target == Solid3DType.CONE || target == Solid3DType.SPHERE) 0.40 else 0.72,
                        prompt = "What is the name of this 3D shape?",
                        visual = QuestionVisual.Solid3DDiagram(target),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = target.displayName,
                        choices = (distractors + target).map { it.displayName }.shuffled(rng),
                        explanation = "This 3D solid is a ${target.displayName}."
                    )
                } else {
                    val clues = listOf(
                        Triple("Which 3D shape has 6 identical square faces?", "Cube", "A cube has 6 equal square faces."),
                        Triple("Which 3D shape is shaped like a football with 1 curved surface?", "Sphere", "A sphere is completely round with 1 curved surface."),
                        Triple("Which 3D shape has 2 circular ends and 1 curved surface (like a tin can)?", "Cylinder", "A cylinder has 2 flat circular faces and 1 curved surface."),
                        Triple("Which 3D shape has 1 circular base tapering to a single point?", "Cone", "A cone has 1 circular face and comes to a point."),
                        Triple("Which 3D shape is shaped like a cereal box with rectangular faces?", "Cuboid", "A cuboid has 6 rectangular faces."),
                        Triple("Which 3D shape has 2 triangular ends joined by 3 rectangular faces?", "Triangular Prism", "A triangular prism has 2 triangles and 3 rectangles."),
                        Triple("Which 3D shape has a square base and 4 triangular faces meeting at a point?", "Square Pyramid", "A square pyramid has 1 square base and 4 triangular faces."),
                        Triple("Which 3D shape is made of 4 triangular faces?", "Triangular Pyramid", "A triangular pyramid (tetrahedron) has 4 triangular faces.")
                    )
                    val (prompt, correct, exp) = clues[rng.nextInt(clues.size)]
                    val distractors = solids.map { it.displayName }.filter { it != correct }.shuffled(rng).take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "symmetry_3d",
                        level = 3,
                        relativeScale = 0.65,
                        prompt = prompt,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = exp
                    )
                }
            }
            4 -> {
                val polyhedra = listOf(
                    Solid3DType.CUBE, Solid3DType.CUBOID, Solid3DType.SQUARE_PYRAMID,
                    Solid3DType.TETRAHEDRON, Solid3DType.TRIANGULAR_PRISM
                )
                if (rng.nextInt(3) != 0) {
                    val target = polyhedra[rng.nextInt(polyhedra.size)]
                    val askFaces = rng.nextBoolean()
                    val ans = if (askFaces) target.faces else target.vertices
                    val prop = if (askFaces) "faces" else "vertices (corners)"
                    MathQuestion(
                        id = id,
                        categoryId = "symmetry_3d",
                        level = 4,
                        relativeScale = if (target == Solid3DType.CUBE) 0.55 else 0.78,
                        prompt = "How many $prop does a ${target.displayName.lowercase()} have?",
                        visual = QuestionVisual.Solid3DDiagram(target),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "A ${target.displayName.lowercase()} has ${target.faces} faces, ${target.edges} edges, and ${target.vertices} vertices."
                    )
                } else {
                    val faceQuestions = listOf(
                        Triple("What 2D shape are all 6 faces of a cube?", "Square", listOf("Square", "Triangle", "Circle", "Pentagon")),
                        Triple("What 2D shape is the base of a square pyramid?", "Square", listOf("Square", "Triangle", "Circle", "Hexagon")),
                        Triple("What 2D shape are the two flat ends of a cylinder?", "Circle", listOf("Circle", "Square", "Triangle", "Oval")),
                        Triple("What 2D shape are the two ends of a triangular prism?", "Triangle", listOf("Triangle", "Square", "Circle", "Pentagon")),
                        Triple("Which 3D solid has 5 faces and 5 vertices?", "Square Pyramid", listOf("Square Pyramid", "Cube", "Triangular Prism", "Triangular Pyramid")),
                        Triple("Which 3D solid has 5 faces and 6 vertices?", "Triangular Prism", listOf("Triangular Prism", "Square Pyramid", "Cube", "Triangular Pyramid")),
                        Triple("Which 3D solid has 4 faces and 4 vertices?", "Triangular Pyramid", listOf("Triangular Pyramid", "Square Pyramid", "Cube", "Triangular Prism")),
                        Triple("How many triangular faces does a square pyramid have?", "4", listOf("4", "3", "5", "6")),
                        Triple("How many rectangular faces does a triangular prism have?", "3", listOf("3", "2", "4", "5")),
                        Triple("How many triangular faces does a triangular prism have?", "2", listOf("2", "3", "4", "1"))
                    )
                    val (prompt, correct, opts) = faceQuestions[rng.nextInt(faceQuestions.size)]
                    MathQuestion(
                        id = id,
                        categoryId = "symmetry_3d",
                        level = 4,
                        relativeScale = 0.76,
                        prompt = prompt,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = opts.shuffled(rng),
                        explanation = "$correct is the right answer."
                    )
                }
            }
            else -> {
                val polyhedra = listOf(
                    Solid3DType.CUBE, Solid3DType.CUBOID, Solid3DType.SQUARE_PYRAMID,
                    Solid3DType.TETRAHEDRON, Solid3DType.TRIANGULAR_PRISM
                )
                when (rng.nextInt(3)) {
                    0 -> {
                        val target = polyhedra[rng.nextInt(polyhedra.size)]
                        MathQuestion(
                            id = id,
                            categoryId = "symmetry_3d",
                            level = 5,
                            relativeScale = 0.84,
                            prompt = "How many edges does a ${target.displayName.lowercase()} have?",
                            visual = QuestionVisual.Solid3DDiagram(target),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = target.edges.toString(),
                            explanation = "A ${target.displayName.lowercase()} has ${target.edges} edges."
                        )
                    }
                    1 -> {
                        val target = polyhedra[rng.nextInt(polyhedra.size)]
                        val total = target.faces + target.vertices
                        MathQuestion(
                            id = id,
                            categoryId = "symmetry_3d",
                            level = 5,
                            relativeScale = 0.88,
                            prompt = "Add the number of faces and vertices on a ${target.displayName.lowercase()}!",
                            visual = QuestionVisual.Solid3DDiagram(target),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = total.toString(),
                            explanation = "A ${target.displayName.lowercase()} has ${target.faces} faces + ${target.vertices} vertices = $total."
                        )
                    }
                    else -> {
                        val propBank = listOf(
                            Triple("Which 3D solid has 9 edges and 5 faces?", "Triangular Prism", listOf("Triangular Prism", "Square Pyramid", "Cube", "Triangular Pyramid")),
                            Triple("Which 3D solid has 8 edges and 5 vertices?", "Square Pyramid", listOf("Square Pyramid", "Triangular Prism", "Cube", "Triangular Pyramid")),
                            Triple("Which 3D solid has 6 edges and 4 vertices?", "Triangular Pyramid", listOf("Triangular Pyramid", "Square Pyramid", "Triangular Prism", "Cube")),
                            Triple("Which 3D solid has 12 edges and 8 vertices?", "Cuboid", listOf("Cuboid", "Triangular Prism", "Square Pyramid", "Triangular Pyramid")),
                            Triple("How many MORE edges does a cube have than a square pyramid?", "4", listOf("4", "2", "3", "6")),
                            Triple("How many MORE edges does a cube have than a triangular prism?", "3", listOf("3", "2", "4", "6")),
                            Triple("How many MORE edges does a triangular prism have than a triangular pyramid?", "3", listOf("3", "2", "4", "5")),
                            Triple("Which 3D solid has 0 vertices and 0 straight edges?", "Sphere", listOf("Sphere", "Cone", "Cube", "Triangular Pyramid"))
                        )
                        val (prompt, correct, opts) = propBank[rng.nextInt(propBank.size)]
                        MathQuestion(
                            id = id,
                            categoryId = "symmetry_3d",
                            level = 5,
                            relativeScale = 0.86,
                            prompt = prompt,
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = opts.shuffled(rng),
                            explanation = "$correct matches those 3D properties."
                        )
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
                val a = rng.nextInt(3, 10)
                val b = rng.nextInt(2, 9)
                val ans = a + b
                val (prompt, unitWord) = when (rng.nextInt(5)) {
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
                    relativeScale = ArithmeticGenerators.computeAdditionScale(a, b),
                    prompt = prompt,
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$a + $b = $ans $unitWord."
                )
            }
            2 -> {
                val start = rng.nextInt(12, 32)
                val taken = rng.nextInt(4, minOf(14, start - 2))
                val ans = start - taken
                val (prompt, unitWord) = when (rng.nextInt(5)) {
                    0 -> "A baker made $start scones and sold $taken of them. How many scones are left?" to "scones"
                    1 -> "$child had $start football cards and gave $taken to a friend. How many cards are left?" to "cards"
                    2 -> "There were $start ducks on the pond and $taken flew away. How many ducks stayed?" to "ducks"
                    3 -> "A book has $start pages. $child has read $taken pages. How many pages are left to read?" to "pages"
                    else -> "A florist had $start tulips and put $taken into a bouquet. How many tulips remain?" to "tulips"
                }
                MathQuestion(
                    id = id,
                    categoryId = "word_problems",
                    level = 2,
                    relativeScale = ArithmeticGenerators.computeSubtractionScale(start, taken),
                    prompt = prompt,
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$start − $taken = $ans $unitWord left."
                )
            }
            3 -> {
                val groups = rng.nextInt(3, 10)
                val perGroup = listOf(2, 3, 4, 5, 6, 8)[rng.nextInt(6)]
                val total = groups * perGroup
                val askDivide = rng.nextBoolean()
                if (askDivide) {
                    val (prompt, unitWord) = when (rng.nextInt(4)) {
                        0 -> "$child shares $total strawberries equally between $groups friends. How many does each friend get?" to "strawberries"
                        1 -> "A teacher puts $total paintbrushes equally into $groups pots. How many brushes in each pot?" to "paintbrushes"
                        2 -> "$total cupcakes are packed equally into $groups boxes. How many cupcakes are in each box?" to "cupcakes"
                        else -> "$total marbles are shared fairly between $groups bags. How many marbles in each bag?" to "marbles"
                    }
                    MathQuestion(
                        id = id,
                        categoryId = "word_problems",
                        level = 3,
                        relativeScale = ArithmeticGenerators.computeMultiplicationScale(groups, perGroup),
                        prompt = prompt,
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = perGroup.toString(),
                        explanation = "$total ÷ $groups = $perGroup $unitWord each."
                    )
                } else {
                    val (prompt, unitWord) = when (rng.nextInt(4)) {
                        0 -> "There are $groups packets of pencils with $perGroup pencils in each packet. How many pencils in total?" to "pencils"
                        1 -> "$child buys $groups boxes of eggs with $perGroup eggs in each box. How many eggs altogether?" to "eggs"
                        2 -> "A spider trail has $groups logs with $perGroup frogs sitting on each log. How many frogs in total?" to "frogs"
                        else -> "A school team has $groups tables with $perGroup pupils at each table. How many pupils altogether?" to "pupils"
                    }
                    MathQuestion(
                        id = id,
                        categoryId = "word_problems",
                        level = 3,
                        relativeScale = ArithmeticGenerators.computeMultiplicationScale(groups, perGroup),
                        prompt = prompt,
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = total.toString(),
                        explanation = "$groups × $perGroup = $total $unitWord."
                    )
                }
            }
            4 -> {
                when (rng.nextInt(4)) {
                    0 -> {
                        val startBus = rng.nextInt(18, 42)
                        val off = rng.nextInt(5, 15)
                        val on = rng.nextInt(4, 14)
                        val ans = startBus - off + on
                        MathQuestion(
                            id = id,
                            categoryId = "word_problems",
                            level = 4,
                            relativeScale = 0.74,
                            prompt = "A London bus has $startBus passengers. At the stop, $off get off and $on get on. How many are on the bus now?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "$startBus − $off = ${startBus - off}, then ${startBus - off} + $on = $ans passengers."
                        )
                    }
                    1 -> {
                        val packs = rng.nextInt(3, 8)
                        val perPack = rng.nextInt(4, 9)
                        val extra = rng.nextInt(3, 14)
                        val ans = packs * perPack + extra
                        MathQuestion(
                            id = id,
                            categoryId = "word_problems",
                            level = 4,
                            relativeScale = 0.76,
                            prompt = "$child has $packs packs of $perPack stickers, plus $extra loose stickers. How many stickers in total?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "$packs × $perPack = ${packs * perPack}, then ${packs * perPack} + $extra = $ans stickers."
                        )
                    }
                    2 -> {
                        val baked = rng.nextInt(30, 56)
                        val eaten = rng.nextInt(4, 12)
                        val given = rng.nextInt(5, 14)
                        val ans = baked - eaten - given
                        MathQuestion(
                            id = id,
                            categoryId = "word_problems",
                            level = 4,
                            relativeScale = 0.78,
                            prompt = "A café bakes $baked muffins. They sell $eaten in the morning and $given at lunch. How many muffins are left?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "$baked − $eaten = ${baked - eaten}, then ${baked - eaten} − $given = $ans muffins."
                        )
                    }
                    else -> {
                        val teams = rng.nextInt(3, 7)
                        val perTeam = rng.nextInt(4, 9)
                        val leftEarly = rng.nextInt(2, 7)
                        val ans = teams * perTeam - leftEarly
                        MathQuestion(
                            id = id,
                            categoryId = "word_problems",
                            level = 4,
                            relativeScale = 0.80,
                            prompt = "There are $teams sports teams with $perTeam children in each. If $leftEarly children go home early, how many are left?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "$teams × $perTeam = ${teams * perTeam}, minus $leftEarly = $ans children."
                        )
                    }
                }
            }
            else -> {
                when (rng.nextInt(4)) {
                    0 -> {
                        val itemCost = rng.nextInt(3, 9)
                        val qty = rng.nextInt(3, 8)
                        val paid = ((itemCost * qty) / 10 + 2) * 10
                        val change = paid - (itemCost * qty)
                        MathQuestion(
                            id = id,
                            categoryId = "word_problems",
                            level = 5,
                            relativeScale = 0.86,
                            prompt = "$child buys $qty comic books at £$itemCost each and pays with £$paid. How many pounds change is left?",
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
                            relativeScale = 0.88,
                            prompt = "Zoo tickets cost £$adultCost for an adult and £$childCost for a child. How many pounds for $adults adults and $kids children?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = total.toString(),
                            unitSuffix = "pounds",
                            explanation = "$adults × £$adultCost = £${adultCost * adults}, $kids × £$childCost = £${childCost * kids}, total = £$total."
                        )
                    }
                    2 -> {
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
                            relativeScale = 0.90,
                            prompt = "$child has $boxes bags of $perBox sweets and $adjustedExtra extra sweets, then shares ALL of them equally between $shareFriends friends. How many sweets each?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = each.toString(),
                            explanation = "$boxes × $perBox + $adjustedExtra = $total sweets. $total ÷ $shareFriends = $each each."
                        )
                    }
                    else -> {
                        val perBus = listOf(10, 12, 15, 20, 25)[rng.nextInt(5)]
                        val fullBuses = rng.nextInt(3, 7)
                        val remainder = rng.nextInt(2, perBus - 1)
                        val pupils = fullBuses * perBus + remainder
                        val needed = fullBuses + 1
                        MathQuestion(
                            id = id,
                            categoryId = "word_problems",
                            level = 5,
                            relativeScale = 0.92,
                            prompt = "$pupils pupils are going on a school trip. Each minibus holds $perBus pupils. How many minibuses are needed so EVERYONE has a seat?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = needed.toString(),
                            explanation = "$fullBuses minibuses hold ${fullBuses * perBus} pupils, leaving $remainder extra, so $needed minibuses are needed."
                        )
                    }
                }
            }
        }
    }

    fun generateRomanNumerals(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val (num, maxClamp) = when (level) {
            1 -> rng.nextInt(1, 13) to 15
            2 -> rng.nextInt(13, 31) to 35
            3 -> rng.nextInt(31, 61) to 70
            4 -> rng.nextInt(61, 101) to 110
            else -> {
                val specialYears = listOf(1066, 1666, 1900, 1945, 1969, 1999, 2000, 2012, 2020, 2024, 2025, 2026)
                val v = if (rng.nextInt(4) == 0) {
                    specialYears[rng.nextInt(specialYears.size)]
                } else {
                    rng.nextInt(21, 200) * 5 // 105..995 in steps of 5
                }
                v to 2100
            }
        }
        val roman = intToRoman(num)
        val hasSubtractive = roman.contains("IV") || roman.contains("IX") ||
            roman.contains("XL") || roman.contains("XC") || roman.contains("CD") || roman.contains("CM")
        val scale = (0.35 + (if (hasSubtractive) 0.32 else 0.0) + (roman.length * 0.045)).coerceIn(0.20, 0.95)

        val askToRoman = rng.nextInt(3) == 0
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
                val temp = rng.nextInt(-9, 14)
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
                val askColder = rng.nextBoolean()
                if (targetScale < 0.45) {
                    val a = rng.nextInt(-9, 5)
                    val b = rng.nextInt(-10, 9).let { if (it == a) it + 3 else it }
                    val ans = if (askColder) minOf(a, b) else maxOf(a, b)
                    val correct = "${ans}°C"
                    val other = "${if (ans == a) b else a}°C"
                    MathQuestion(
                        id = id,
                        categoryId = "negative_temp",
                        level = 2,
                        relativeScale = if (a < 0 && b < 0) 0.65 else 0.40,
                        prompt = if (askColder) "Which temperature is COLDER?" else "Which temperature is WARMER?",
                        expression = "${a}°C   or   ${b}°C",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = listOf(correct, other).shuffled(rng),
                        explanation = "$correct is ${if (askColder) "lower (colder)" else "higher (warmer)"} than $other."
                    )
                } else {
                    val temps = (-12..9).shuffled(rng).take(4)
                    val ans = if (askColder) temps.min() else temps.max()
                    val correct = "${ans}°C"
                    MathQuestion(
                        id = id,
                        categoryId = "negative_temp",
                        level = 2,
                        relativeScale = 0.78,
                        prompt = if (askColder) "Which of these temperatures is the COLDEST?" else "Which of these temperatures is the WARMEST?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = temps.map { "${it}°C" }.shuffled(rng),
                        explanation = "$correct is the ${if (askColder) "lowest (coldest)" else "highest (warmest)"} temperature."
                    )
                }
            }
            3 -> {
                val warmUp = rng.nextBoolean()
                if (warmUp) {
                    val start = rng.nextInt(-8, -1)
                    val rise = rng.nextInt(abs(start) + 1, abs(start) + 9)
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
                        relativeScale = 0.74,
                        prompt = "It is ${start}°C at dawn. By midday it warms up by ${rise}°C. What is the new temperature?",
                        visual = QuestionVisual.ThermometerDiagram(minTemp = -10, maxTemp = 12, currentTemp = start),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = "$start + $rise = $ans, so it becomes $correct."
                    )
                } else {
                    val start = rng.nextInt(2, 9)
                    val drop = rng.nextInt(start + 1, start + 9)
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
                        relativeScale = 0.78,
                        prompt = "It is ${start}°C in the afternoon. Overnight it drops by ${drop}°C. What is the new temperature?",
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
                val bothNeg = targetScale >= 0.72 && rng.nextBoolean()
                val low = if (bothNeg) rng.nextInt(-15, -5) else rng.nextInt(-10, -1)
                val high = if (bothNeg) rng.nextInt(low + 3, 0) else rng.nextInt(2, 14)
                val diff = high - low
                val explanation = if (bothNeg) {
                    "Counting up from ${low}°C to ${high}°C is a difference of ${diff}°C."
                } else {
                    "From $low to 0 is ${abs(low)}, plus $high above zero makes ${diff}°C difference."
                }
                MathQuestion(
                    id = id,
                    categoryId = "negative_temp",
                    level = 4,
                    relativeScale = if (bothNeg) 0.88 else 0.78,
                    prompt = "$p1 is ${low}°C and $p2 is ${high}°C. What is the difference in temperature?",
                    expression = "${low}°C  to  ${high}°C",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = diff.toString(),
                    unitSuffix = "°C",
                    explanation = explanation
                )
            }
            else -> {
                val subtractMode = rng.nextBoolean()
                if (subtractMode) {
                    val start = rng.nextInt(-6, 9)
                    val sub = rng.nextInt(abs(start).coerceAtLeast(3) + 2, 18)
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
                        relativeScale = 0.90,
                        prompt = "Subtract across zero",
                        expression = "$start − $sub = ?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = "Starting at $start and counting back $sub lands on $ans."
                    )
                } else {
                    val start = rng.nextInt(-14, -2)
                    val add = rng.nextInt(4, 20)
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
                        relativeScale = 0.86,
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
                if (rng.nextFloat() < 0.36f) {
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
                        relativeScale = 0.78,
                        prompt = "Three corners of a rectangle are ${shown.joinToString(", ") { "(${it.first}, ${it.second})" }}. What is the missing 4th corner?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = "Match the x-coordinates ($x1 and $x2) and y-coordinates ($y1 and $y2): the missing corner is $correct."
                    )
                } else {
                    val moveRight = rng.nextBoolean()
                    val moveUp = rng.nextBoolean()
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
                        relativeScale = if (moveRight && moveUp) 0.65 else 0.80,
                        prompt = "Translate the star $dxMag $hDir and $dyMag $vDir. Where does it land?",
                        visual = QuestionVisual.CoordinateGridDiagram(minCoord = 0, maxCoord = 6, pointX = x, pointY = y),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (choices + correct).shuffled(rng),
                        explanation = "Moving $dxMag $hDir and $dyMag $vDir from ($x, $y) lands on $correct."
                    )
                }
            }
            4 -> {
                val coords = listOf(-3, -2, -1, 1, 2, 3)
                val x = coords[rng.nextInt(coords.size)]
                val y = coords[rng.nextInt(coords.size)].let { if (it == x) -it else it }
                val correct = "($x, $y)"
                val choices = linkedSetOf(
                    "($y, $x)",
                    "(${-x}, $y)",
                    "($x, ${-y})",
                    "(${-x}, ${-y})"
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
                if (rng.nextFloat() < 0.36f) {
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
                        "($mx, ${my - 1})"
                    ).filter { it != correct && it !in shownStrs }.take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "coordinates_grids",
                        level = 5,
                        relativeScale = 0.92,
                        prompt = "Three corners of a rectangle on a 4-quadrant grid are ${shown.joinToString(", ") { "(${it.first}, ${it.second})" }}. Find the missing 4th corner!",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = "The rectangle uses x = $x1, $x2 and y = $y1, $y2, so the missing corner is $correct."
                    )
                } else {
                    val coords = listOf(-3, -2, -1, 1, 2, 3)
                    val x = coords[rng.nextInt(coords.size)]
                    val y = coords[rng.nextInt(coords.size)]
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
