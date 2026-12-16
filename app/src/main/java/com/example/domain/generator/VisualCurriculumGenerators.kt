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
                val ones = rng.nextInt(1, 10)
                val value = tens * 10 + ones
                MathQuestion(
                    id = id,
                    categoryId = "place_value",
                    level = 1,
                    relativeScale = (0.2 + (tens * 0.12) + (ones * 0.04)).coerceIn(0.15, 0.90),
                    prompt = "What number do the tens and ones show?",
                    visual = QuestionVisual.BaseTenBlocks(hundreds = 0, tens = tens, ones = ones),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    explanation = "$tens tens and $ones ones make $value."
                )
            }
            2 -> {
                val tens = rng.nextInt(4, 10)
                val ones = rng.nextInt(0, 10)
                val value = tens * 10 + ones
                MathQuestion(
                    id = id,
                    categoryId = "place_value",
                    level = 2,
                    relativeScale = if (ones == 0) 0.30 else (0.45 + ones * 0.05).coerceAtMost(0.92),
                    prompt = "Count the tens rods and ones cubes!",
                    visual = QuestionVisual.BaseTenBlocks(hundreds = 0, tens = tens, ones = ones),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = value.toString(),
                    explanation = "$tens tens ($tens" + "0) plus $ones ones equals $value."
                )
            }
            3 -> {
                val digits = (1..9).shuffled(rng).take(3)
                val h = digits[0]
                val t = digits[1]
                val o = digits[2]
                val num = h * 100 + t * 10 + o
                val askHundreds = targetScale > 0.5
                val digit = if (askHundreds) h else t
                val ans = if (askHundreds) h * 100 else t * 10
                MathQuestion(
                    id = id,
                    categoryId = "place_value",
                    level = 3,
                    relativeScale = if (askHundreds) 0.72 else 0.50,
                    prompt = "What is the value of the digit $digit in $num?",
                    expression = "$num",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "In $num, the digit $digit is in the ${if (askHundreds) "hundreds" else "tens"} column, so it is worth $ans."
                )
            }
            4 -> {
                val a = rng.nextInt(25, 950)
                val diff = if (rng.nextInt(5) == 0) 0 else rng.nextInt(-80, 81).let { if (it == 0) 12 else it }
                val b = (a + diff).coerceIn(10, 999)
                val correct = when {
                    a < b -> "<"
                    a > b -> ">"
                    else -> "="
                }
                val close = abs(a - b) <= 15
                MathQuestion(
                    id = id,
                    categoryId = "place_value",
                    level = 4,
                    relativeScale = if (close) 0.78 else 0.45,
                    prompt = "Choose the right symbol to compare",
                    expression = "$a  ?  $b",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = listOf("<", "=", ">"),
                    explanation = "$a $correct $b."
                )
            }
            else -> {
                val roundTo = if (targetScale < 0.5) 10 else 100
                val n = if (roundTo == 10) rng.nextInt(12, 198) else rng.nextInt(120, 880)
                val rem = n % roundTo
                val ans = if (rem >= roundTo / 2) n + (roundTo - rem) else n - rem
                val trickyBoundary = rem == roundTo / 2
                MathQuestion(
                    id = id,
                    categoryId = "place_value",
                    level = 5,
                    relativeScale = if (trickyBoundary) 0.90 else 0.62,
                    prompt = "Round $n to the nearest $roundTo",
                    expression = "$n → ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$n rounds to $ans to the nearest $roundTo."
                )
            }
        }
    }

    fun generateShapesGeometry(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val shapes = listOf(ShapeType.CIRCLE, ShapeType.TRIANGLE, ShapeType.SQUARE, ShapeType.RECTANGLE)
                val target = shapes[rng.nextInt(shapes.size)]
                MathQuestion(
                    id = id,
                    categoryId = "shapes_geometry",
                    level = 1,
                    relativeScale = if (target == ShapeType.CIRCLE || target == ShapeType.TRIANGLE) 0.30 else 0.50,
                    prompt = "What is the name of this shape?",
                    visual = QuestionVisual.ShapeDiagram(target),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = target.displayName,
                    choices = shapes.map { it.displayName }.shuffled(rng),
                    explanation = "This shape is a ${target.displayName}."
                )
            }
            2 -> {
                val polygons = listOf(
                    ShapeType.TRIANGLE, ShapeType.SQUARE, ShapeType.PENTAGON,
                    ShapeType.HEXAGON, ShapeType.OCTAGON
                )
                val target = polygons[rng.nextInt(polygons.size)]
                val askName = rng.nextBoolean()
                if (askName) {
                    val distractors = polygons.filter { it != target }.shuffled(rng).take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "shapes_geometry",
                        level = 2,
                        relativeScale = if (target.sides >= 5) 0.72 else 0.42,
                        prompt = "Which 2D shape is shown here?",
                        visual = QuestionVisual.ShapeDiagram(target),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = target.displayName,
                        choices = (distractors + target).map { it.displayName }.shuffled(rng),
                        explanation = "A ${target.displayName} has ${target.sides} straight sides."
                    )
                } else {
                    MathQuestion(
                        id = id,
                        categoryId = "shapes_geometry",
                        level = 2,
                        relativeScale = (0.35 + target.sides * 0.06).coerceAtMost(0.88),
                        prompt = "How many sides does this ${target.displayName.lowercase()} have?",
                        visual = QuestionVisual.ShapeDiagram(target),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = target.sides.toString(),
                        explanation = "A ${target.displayName} has ${target.sides} sides."
                    )
                }
            }
            3 -> {
                val angleChoice = rng.nextInt(3)
                val (deg, label, scale) = when (angleChoice) {
                    0 -> Triple(90, "Right angle", 0.35)
                    1 -> Triple(rng.nextInt(30, 72), "Acute angle", 0.65)
                    else -> Triple(rng.nextInt(110, 155), "Obtuse angle", 0.72)
                }
                MathQuestion(
                    id = id,
                    categoryId = "shapes_geometry",
                    level = 3,
                    relativeScale = scale,
                    prompt = "What type of angle is this?",
                    visual = QuestionVisual.AngleDiagram(degrees = deg),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = label,
                    choices = listOf("Acute angle", "Right angle", "Obtuse angle"),
                    explanation = "A $deg° angle is a ${label.lowercase()}."
                )
            }
            4 -> {
                val w = rng.nextInt(3, 11)
                val h = rng.nextInt(2, 9).let { if (it == w) it + 1 else it }
                val perimeter = 2 * (w + h)
                MathQuestion(
                    id = id,
                    categoryId = "shapes_geometry",
                    level = 4,
                    relativeScale = (0.45 + (w + h) * 0.025).coerceAtMost(0.90),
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
            else -> {
                if (targetScale < 0.55) {
                    val cols = rng.nextInt(3, 8)
                    val rows = rng.nextInt(2, 6)
                    val area = cols * rows
                    MathQuestion(
                        id = id,
                        categoryId = "shapes_geometry",
                        level = 5,
                        relativeScale = (0.45 + area * 0.01).coerceAtMost(0.85),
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
                } else {
                    val known = rng.nextInt(4, 15) * 10
                    val missing = 180 - known
                    MathQuestion(
                        id = id,
                        categoryId = "shapes_geometry",
                        level = 5,
                        relativeScale = 0.82,
                        prompt = "Angles on a straight line add to 180°. Find the missing angle!",
                        visual = QuestionVisual.AngleDiagram(degrees = known, showStraightLineCompanion = true),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = missing.toString(),
                        unitSuffix = "°",
                        explanation = "180° − $known° = $missing°."
                    )
                }
            }
        }
    }

    fun generateMeasurementLength(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val objects = listOf("pencil", "caterpillar", "crayon", "ribbon", "paintbrush")
        val obj = objects[rng.nextInt(objects.size)]
        return when (level) {
            1 -> {
                val len = rng.nextInt(2, 11)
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
                val whole = rng.nextInt(2, 10)
                val half = rng.nextBoolean()
                val endVal = whole + if (half) 0.5f else 0f
                val ansStr = if (half) "$whole.5" else "$whole"
                MathQuestion(
                    id = id,
                    categoryId = "measurement_length",
                    level = 2,
                    relativeScale = if (half) 0.72 else 0.35,
                    prompt = "Measure the $obj carefully in cm!",
                    visual = QuestionVisual.RulerDiagram(maxCm = 12, startCm = 0f, endCm = endVal, objectLabel = obj),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ansStr,
                    allowDecimal = true,
                    unitSuffix = "cm",
                    explanation = "The $obj measures $ansStr cm on the ruler."
                )
            }
            3 -> {
                val start = rng.nextInt(2, 6)
                val len = rng.nextInt(3, 8)
                val end = start + len
                MathQuestion(
                    id = id,
                    categoryId = "measurement_length",
                    level = 3,
                    relativeScale = (0.55 + start * 0.06).coerceAtMost(0.92),
                    prompt = "Look closely! How long is the $obj?",
                    visual = QuestionVisual.RulerDiagram(maxCm = 14, startCm = start.toFloat(), endCm = end.toFloat(), objectLabel = obj),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = len.toString(),
                    unitSuffix = "cm",
                    explanation = "It goes from $start cm to $end cm, so $end − $start = $len cm."
                )
            }
            4 -> {
                val step = if (targetScale < 0.5) 100 else 50
                val maxMl = if (step == 100) 500 else 300
                val ticks = maxMl / step
                val filled = rng.nextInt(1, ticks) * step
                MathQuestion(
                    id = id,
                    categoryId = "measurement_length",
                    level = 4,
                    relativeScale = if (step == 50) 0.75 else 0.45,
                    prompt = "How much water is in the measuring jug?",
                    visual = QuestionVisual.BeakerDiagram(maxMl = maxMl, stepMl = step, filledMl = filled),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = filled.toString(),
                    unitSuffix = "ml",
                    explanation = "The water level reaches $filled ml."
                )
            }
            else -> {
                val mode = rng.nextInt(3)
                when (mode) {
                    0 -> {
                        val metres = rng.nextInt(2, 9)
                        val cm = metres * 100
                        MathQuestion(
                            id = id,
                            categoryId = "measurement_length",
                            level = 5,
                            relativeScale = 0.45,
                            prompt = "Convert metres into centimetres",
                            expression = "$metres m = ? cm",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = cm.toString(),
                            unitSuffix = "cm",
                            explanation = "1 m = 100 cm, so $metres m = $cm cm."
                        )
                    }
                    1 -> {
                        val cm = rng.nextInt(3, 18)
                        val mm = cm * 10
                        MathQuestion(
                            id = id,
                            categoryId = "measurement_length",
                            level = 5,
                            relativeScale = 0.55,
                            prompt = "Convert centimetres into millimetres",
                            expression = "$cm cm = ? mm",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = mm.toString(),
                            unitSuffix = "mm",
                            explanation = "1 cm = 10 mm, so $cm cm = $mm mm."
                        )
                    }
                    else -> {
                        val halfKm = rng.nextInt(1, 5)
                        val m = halfKm * 500 + 250
                        val kmStr = String.format("%.2f", m / 1000.0).trimEnd('0').trimEnd('.')
                        MathQuestion(
                            id = id,
                            categoryId = "measurement_length",
                            level = 5,
                            relativeScale = 0.85,
                            prompt = "Convert $kmStr km into metres",
                            expression = "$kmStr km = ? m",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = m.toString(),
                            unitSuffix = "m",
                            explanation = "1 km = 1000 m, so $kmStr km = $m m."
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
                val half = rng.nextBoolean()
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
                val quarterTo = rng.nextBoolean()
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
            else -> {
                val pmHour = rng.nextInt(1, 11)
                val min = listOf(0, 15, 20, 30, 45)[rng.nextInt(5)]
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
                    relativeScale = if (min == 0) 0.55 else 0.82,
                    prompt = "Write ${formatDigital(pmHour, min)} pm in 24-hour time",
                    visual = QuestionVisual.AnalogueClock(hour = pmHour, minute = min),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (distractors + correct).shuffled(rng),
                    explanation = "For afternoon (pm) times, add 12 to the hour: ${pmHour} + 12 = $h24, giving $correct."
                )
            }
        }
    }

    fun generateUkMoney(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val pool = listOf(1, 2, 5, 10)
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
                val pool = listOf(5, 10, 20, 50)
                val count = rng.nextInt(3, 5)
                val coins = List(count) { pool[rng.nextInt(pool.size)] }.sortedDescending()
                val total = coins.sum()
                MathQuestion(
                    id = id,
                    categoryId = "uk_money",
                    level = 2,
                    relativeScale = if (total % 10 == 0) 0.45 else 0.72,
                    prompt = "Count all the UK coins (in pence)!",
                    visual = QuestionVisual.UkCoinsDiagram(coins),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = total.toString(),
                    unitSuffix = "p",
                    explanation = "The coins add up to ${total}p."
                )
            }
            3 -> {
                val pounds = listOf(100, 200)[rng.nextInt(2)]
                val extra = List(rng.nextInt(2, 4)) { listOf(10, 20, 50, 5)[rng.nextInt(4)] }
                val coins = (listOf(pounds) + extra).sortedDescending()
                val totalPence = coins.sum()
                val correct = formatPounds(totalPence)
                val choices = linkedSetOf(
                    correct,
                    formatPounds(totalPence + 10),
                    formatPounds((totalPence - 10).coerceAtLeast(10)),
                    formatPounds(totalPence + 50)
                ).shuffled(rng)
                MathQuestion(
                    id = id,
                    categoryId = "uk_money",
                    level = 3,
                    relativeScale = 0.68,
                    prompt = "What is the total amount of money?",
                    visual = QuestionVisual.UkCoinsDiagram(coins),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = choices,
                    explanation = "All the coins together make $correct."
                )
            }
            4 -> {
                val cost = rng.nextInt(15, 89)
                val change = 100 - cost
                MathQuestion(
                    id = id,
                    categoryId = "uk_money",
                    level = 4,
                    relativeScale = if (cost % 10 == 0) 0.40 else 0.80,
                    prompt = "A sticker costs ${cost}p. You pay with £1. How much change?",
                    visual = QuestionVisual.UkCoinsDiagram(listOf(100)),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = change.toString(),
                    unitSuffix = "p",
                    explanation = "£1 is 100p. 100p − ${cost}p = ${change}p."
                )
            }
            else -> {
                val paidPounds = if (targetScale < 0.5) 5 else 10
                val costPence = rng.nextInt(125, paidPounds * 100 - 45)
                val changePence = paidPounds * 100 - costPence
                val correct = formatPounds(changePence)
                val choices = linkedSetOf(
                    correct,
                    formatPounds(changePence + 10),
                    formatPounds((changePence - 10).coerceAtLeast(5)),
                    formatPounds(changePence + 100)
                ).shuffled(rng)
                MathQuestion(
                    id = id,
                    categoryId = "uk_money",
                    level = 5,
                    relativeScale = if (costPence % 50 == 0) 0.55 else 0.88,
                    prompt = "A book costs ${formatPounds(costPence)}. You pay with £$paidPounds. What is your change?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = choices,
                    explanation = "£$paidPounds.00 − ${formatPounds(costPence)} = $correct."
                )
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
}
