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
                val n = rng.nextInt(2, 7)
                val ans = n * n
                MathQuestion(
                    id = id,
                    categoryId = "squares_cubes",
                    level = 1,
                    relativeScale = (0.22 + (n - 2) * 0.12).coerceAtMost(0.75),
                    prompt = "Count the squares in this ${n}×${n} grid! What is ${n}²?",
                    expression = "${n}² = ?",
                    visual = QuestionVisual.SquareGridDiagram(sideLength = n),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "${n}² means $n × $n = $ans."
                )
            }
            2 -> {
                val n = rng.nextInt(6, 13)
                val ans = n * n
                MathQuestion(
                    id = id,
                    categoryId = "squares_cubes",
                    level = 2,
                    relativeScale = (0.45 + (n - 6) * 0.07).coerceAtMost(0.90),
                    prompt = "Work out the square number",
                    expression = "${n}² = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "${n}² = $n × $n = $ans."
                )
            }
            3 -> {
                val root = rng.nextInt(3, 13)
                val sq = root * root
                MathQuestion(
                    id = id,
                    categoryId = "squares_cubes",
                    level = 3,
                    relativeScale = (0.42 + root * 0.04).coerceAtMost(0.88),
                    prompt = "What is the square root of $sq?",
                    expression = "√$sq = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = root.toString(),
                    explanation = "$root × $root = $sq, so √$sq = $root."
                )
            }
            4 -> {
                val base = listOf(2, 3, 4, 5, 10)[rng.nextInt(5)]
                val ans = base * base * base
                MathQuestion(
                    id = id,
                    categoryId = "squares_cubes",
                    level = 4,
                    relativeScale = if (base == 2 || base == 10) 0.55 else 0.82,
                    prompt = "Work out this cube number!",
                    expression = "${base}³ = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "${base}³ = $base × $base × $base = $ans."
                )
            }
            else -> {
                val addMode = rng.nextBoolean()
                if (addMode) {
                    val a = rng.nextInt(3, 9)
                    val b = listOf(2, 3, 4)[rng.nextInt(3)]
                    val finalAns = a * a + b * b * b
                    MathQuestion(
                        id = id,
                        categoryId = "squares_cubes",
                        level = 5,
                        relativeScale = 0.88,
                        prompt = "Solve using squares and cubes",
                        expression = "${a}² + ${b}³ = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = finalAns.toString(),
                        explanation = "${a}² = ${a * a} and ${b}³ = ${b * b * b}, total = $finalAns."
                    )
                } else {
                    val a = rng.nextInt(5, 11)
                    val b = rng.nextInt(2, a)
                    val finalAns = a * a - b * b
                    MathQuestion(
                        id = id,
                        categoryId = "squares_cubes",
                        level = 5,
                        relativeScale = 0.86,
                        prompt = "Subtract the square numbers",
                        expression = "${a}² − ${b}² = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = finalAns.toString(),
                        explanation = "${a}² = ${a * a} and ${b}² = ${b * b}, difference = $finalAns."
                    )
                }
            }
        }
    }

    // 8. ORDER OF OPERATIONS (BIDMAS)
    fun generateBidmasOrder(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val a = rng.nextInt(2, 8)
                val b = rng.nextInt(2, 8)
                val c = rng.nextInt(2, 6)
                val ans = (a + b) * c
                MathQuestion(
                    id = id,
                    categoryId = "bidmas_order",
                    level = 1,
                    relativeScale = 0.42,
                    prompt = "Solve the brackets first!",
                    expression = "($a + $b) × $c = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "First ($a + $b) = ${a + b}, then ${a + b} × $c = $ans."
                )
            }
            2 -> {
                val a = rng.nextInt(3, 15)
                val b = rng.nextInt(2, 7)
                val c = rng.nextInt(2, 7)
                val ans = a + b * c
                MathQuestion(
                    id = id,
                    categoryId = "bidmas_order",
                    level = 2,
                    relativeScale = 0.58,
                    prompt = "Remember BIDMAS: multiply before adding!",
                    expression = "$a + $b × $c = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "Multiply first: $b × $c = ${b * c}, then $a + ${b * c} = $ans."
                )
            }
            3 -> {
                val d = rng.nextInt(2, 7)
                val q = rng.nextInt(2, 9)
                val n = d * q
                val extra = rng.nextInt(3, 15)
                if (targetScale > 0.55 || rng.nextBoolean()) {
                    val start = q + rng.nextInt(4, 18)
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
                val a = rng.nextInt(6, 15)
                val b = rng.nextInt(2, a - 2)
                val c = rng.nextInt(2, 6)
                val d = rng.nextInt(2, 10)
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
            else -> {
                val base = rng.nextInt(2, 6)
                val mult = rng.nextInt(2, 5)
                val add = rng.nextInt(3, 12)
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
        }
    }

    // 9. VOLUME OF CUBOIDS
    fun generateVolumeCuboids(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val l = rng.nextInt(2, 5)
                val w = rng.nextInt(2, 4)
                val vol = l * w
                MathQuestion(
                    id = id,
                    categoryId = "volume_cuboids",
                    level = 1,
                    relativeScale = 0.34,
                    prompt = "Each small cube is 1 cm³. What is the volume?",
                    visual = QuestionVisual.CuboidVolumeDiagram(l, w, 1, showUnitCubes = true),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vol.toString(),
                    unitSuffix = "cm³",
                    explanation = "$l × $w = $vol cubes, so the volume is $vol cm³."
                )
            }
            2 -> {
                val l = rng.nextInt(2, 5)
                val w = rng.nextInt(2, 4)
                val h = 2
                val vol = l * w * h
                MathQuestion(
                    id = id,
                    categoryId = "volume_cuboids",
                    level = 2,
                    relativeScale = 0.52,
                    prompt = "Count all the 1 cm³ unit cubes in both layers!",
                    visual = QuestionVisual.CuboidVolumeDiagram(l, w, h, showUnitCubes = true),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vol.toString(),
                    unitSuffix = "cm³",
                    explanation = "Each layer has ${l * w} cubes × $h layers = $vol cm³."
                )
            }
            3 -> {
                val l = rng.nextInt(3, 8)
                val w = rng.nextInt(2, 5)
                val h = rng.nextInt(2, 5)
                val vol = l * w * h
                MathQuestion(
                    id = id,
                    categoryId = "volume_cuboids",
                    level = 3,
                    relativeScale = 0.64,
                    prompt = "Calculate the volume of this cuboid (L × W × H)",
                    visual = QuestionVisual.CuboidVolumeDiagram(l, w, h, showUnitCubes = false),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vol.toString(),
                    unitSuffix = "cm³",
                    explanation = "$l × $w × $h = $vol cm³."
                )
            }
            4 -> {
                val side = rng.nextInt(3, 7)
                val vol = side * side * side
                MathQuestion(
                    id = id,
                    categoryId = "volume_cuboids",
                    level = 4,
                    relativeScale = 0.74,
                    prompt = "Find the volume of this cube (every edge is $side cm)",
                    visual = QuestionVisual.CuboidVolumeDiagram(side, side, side, showUnitCubes = false),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = vol.toString(),
                    unitSuffix = "cm³",
                    explanation = "$side × $side × $side = $vol cm³."
                )
            }
            else -> {
                val l = rng.nextInt(4, 9)
                val w = rng.nextInt(2, 6)
                val h = rng.nextInt(2, 7)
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
                val giveRadius = rng.nextBoolean()
                val r = rng.nextInt(3, 18)
                val d = r * 2
                if (giveRadius) {
                    MathQuestion(
                        id = id,
                        categoryId = "angles_triangles_circles",
                        level = 1,
                        relativeScale = 0.36,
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
                        relativeScale = 0.42,
                        prompt = "The diameter of this circle is $d cm. What is its radius?",
                        visual = QuestionVisual.CircleMeasureDiagram(showDiameter = true, valueCm = d),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = r.toString(),
                        unitSuffix = "cm",
                        explanation = "Radius is half the diameter: $d ÷ 2 = $r cm."
                    )
                }
            }
            2 -> {
                val known = rng.nextInt(3, 15) * 10 + if (targetScale > 0.5) 5 else 0
                val missing = 180 - known
                MathQuestion(
                    id = id,
                    categoryId = "angles_triangles_circles",
                    level = 2,
                    relativeScale = 0.54,
                    prompt = "Angles on a straight line add up to 180°. Find the missing angle!",
                    visual = QuestionVisual.AngleDiagram(degrees = known, showStraightLineCompanion = true),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    unitSuffix = "°",
                    explanation = "180° − ${known}° = ${missing}°."
                )
            }
            3 -> {
                val a = rng.nextInt(7, 16) * 10
                val b = rng.nextInt(6, 14) * 10
                val missing = 360 - a - b
                MathQuestion(
                    id = id,
                    categoryId = "angles_triangles_circles",
                    level = 3,
                    relativeScale = 0.66,
                    prompt = "Angles around a full point add up to 360°. Two angles are ${a}° and ${b}°. Find the 3rd angle!",
                    expression = "${a}° + ${b}° + ? = 360°",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    unitSuffix = "°",
                    explanation = "${a}° + ${b}° = ${a + b}°, and 360° − ${a + b}° = ${missing}°."
                )
            }
            4 -> {
                val a = rng.nextInt(3, 9) * 10 + if (targetScale > 0.55) 5 else 0
                val b = rng.nextInt(3, 8) * 10
                val c = 180 - a - b
                MathQuestion(
                    id = id,
                    categoryId = "angles_triangles_circles",
                    level = 4,
                    relativeScale = 0.76,
                    prompt = "Angles inside a triangle always total 180°. Find the missing angle!",
                    visual = QuestionVisual.TriangleAnglesDiagram(angleA = a, angleB = b),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = c.toString(),
                    unitSuffix = "°",
                    explanation = "${a}° + ${b}° = ${a + b}°, so 180° − ${a + b}° = ${c}°."
                )
            }
            else -> {
                val a = rng.nextInt(6, 12) * 10
                val b = rng.nextInt(7, 11) * 10
                val c = rng.nextInt(6, 10) * 10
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

    // 11. TIMETABLES, LINE GRAPHS & PIE CHARTS
    fun generateTimetablesGraphs(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val stops = listOf("Town", "Park", "School", "Station")
        return when (level) {
            1 -> {
                val startH = rng.nextInt(8, 12)
                val rows = listOf(
                    listOf("Town", formatHm(startH, 0), formatHm(startH, 30)),
                    listOf("Park", formatHm(startH, 12), formatHm(startH, 42)),
                    listOf("School", formatHm(startH, 25), formatHm(startH, 55)),
                    listOf("Station", formatHm(startH, 40), formatHm(startH + 1, 10))
                )
                val rowIdx = rng.nextInt(1, 4)
                val busCol = rng.nextInt(1, 3)
                val busName = if (busCol == 1) "Bus A" else "Bus B"
                val correct = rows[rowIdx][busCol]
                val distractors = rows.flatMap { it.drop(1) }.filter { it != correct }.distinct().shuffled(rng).take(3)
                MathQuestion(
                    id = id,
                    categoryId = "timetables_graphs",
                    level = 1,
                    relativeScale = 0.42,
                    prompt = "What time does $busName arrive at ${stops[rowIdx]}?",
                    visual = QuestionVisual.TimetableDiagram("Village Bus Timetable", listOf("Stop", "Bus A", "Bus B"), rows, highlightRow = rowIdx),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (distractors + correct).shuffled(rng),
                    explanation = "Look across the ${stops[rowIdx]} row under $busName: $correct."
                )
            }
            2 -> {
                val startH = rng.nextInt(9, 14)
                val leg1 = listOf(10, 12, 15)[rng.nextInt(3)]
                val leg2 = listOf(13, 15, 18)[rng.nextInt(3)]
                val leg3 = listOf(12, 15, 20)[rng.nextInt(3)]
                val mins = listOf(0, leg1, leg1 + leg2, leg1 + leg2 + leg3)
                val rows = stops.indices.map { i ->
                    listOf(stops[i], formatHm(startH, mins[i]), formatHm(startH + 1, mins[i]))
                }
                val fromIdx = rng.nextInt(0, 2)
                val toIdx = rng.nextInt(fromIdx + 1, 4)
                val diff = mins[toIdx] - mins[fromIdx]
                MathQuestion(
                    id = id,
                    categoryId = "timetables_graphs",
                    level = 2,
                    relativeScale = 0.62,
                    prompt = "How many minutes does Bus A take from ${stops[fromIdx]} to ${stops[toIdx]}?",
                    visual = QuestionVisual.TimetableDiagram("Bus Timetable", listOf("Stop", "Bus A", "Bus B"), rows),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = diff.toString(),
                    unitSuffix = "mins",
                    explanation = "From ${rows[fromIdx][1]} to ${rows[toIdx][1]} is $diff minutes."
                )
            }
            3 -> {
                val xLabels = listOf("9am", "11am", "1pm", "3pm", "5pm")
                val vals = listOf(
                    rng.nextInt(3, 6) * 2,
                    rng.nextInt(5, 8) * 2,
                    rng.nextInt(7, 10) * 2,
                    rng.nextInt(6, 9) * 2,
                    rng.nextInt(4, 7) * 2
                )
                val targetIdx = rng.nextInt(xLabels.size)
                val ans = vals[targetIdx]
                MathQuestion(
                    id = id,
                    categoryId = "timetables_graphs",
                    level = 3,
                    relativeScale = 0.56,
                    prompt = "What was the temperature (°C) at ${xLabels[targetIdx]}?",
                    visual = QuestionVisual.LineGraphDiagram("Daytime Temperature (°C)", xLabels, vals, maxY = 20, stepY = 4),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    unitSuffix = "°C",
                    explanation = "Reading up from ${xLabels[targetIdx]} hits $ans°C."
                )
            }
            4 -> {
                val xLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri")
                val v0 = rng.nextInt(2, 5) * 2
                val v1 = v0 + rng.nextInt(1, 4) * 2
                val v2 = v1 + rng.nextInt(1, 3) * 2
                val v3 = v2 + rng.nextInt(1, 3) * 2
                val v4 = (v3 + rng.nextInt(1, 3) * 2).coerceAtMost(24)
                val vals = listOf(v0, v1, v2, v3, v4)
                val i1 = 0
                val i2 = rng.nextInt(2, 5)
                val diff = vals[i2] - vals[i1]
                MathQuestion(
                    id = id,
                    categoryId = "timetables_graphs",
                    level = 4,
                    relativeScale = 0.74,
                    prompt = "How many cm did the bean plant grow from ${xLabels[i1]} to ${xLabels[i2]}?",
                    visual = QuestionVisual.LineGraphDiagram("Plant Height (cm)", xLabels, vals, maxY = 24, stepY = 4),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = diff.toString(),
                    unitSuffix = "cm",
                    explanation = "${vals[i2]} cm − ${vals[i1]} cm = $diff cm of growth."
                )
            }
            else -> {
                val total = listOf(20, 24, 32, 40, 48, 60)[rng.nextInt(6)]
                val slices = listOf(total / 2, total / 4, total / 4)
                val labels = listOf("Football", "Swim", "Dance")
                val askQuarter = targetScale > 0.45
                val targetIdx = if (askQuarter) 1 else 0
                val ans = slices[targetIdx]
                MathQuestion(
                    id = id,
                    categoryId = "timetables_graphs",
                    level = 5,
                    relativeScale = if (askQuarter) 0.82 else 0.62,
                    prompt = "$total children voted for their favourite club. How many chose ${labels[targetIdx]}?",
                    visual = QuestionVisual.PieChartDiagram("Favourite Club ($total pupils)", labels, slices),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = if (askQuarter) "${labels[targetIdx]} is 1/4 of $total = $ans pupils."
                    else "${labels[targetIdx]} is 1/2 of $total = $ans pupils."
                )
            }
        }
    }

    // 12. MEAN (AVERAGES)
    fun generateMeanAverages(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val mean = rng.nextInt(4, 15)
                val diff = rng.nextInt(1, 5)
                val a = mean - diff
                val b = mean + diff
                MathQuestion(
                    id = id,
                    categoryId = "mean_averages",
                    level = 1,
                    relativeScale = 0.36,
                    prompt = "Find the mean average of these 2 numbers",
                    expression = "$a,  $b",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = mean.toString(),
                    explanation = "Add them ($a + $b = ${a + b}) and divide by 2: ${(a + b)} ÷ 2 = $mean."
                )
            }
            2 -> {
                val mean = rng.nextInt(4, 14)
                val d1 = rng.nextInt(1, 4)
                val d2 = rng.nextInt(1, 4)
                val nums = listOf(mean - d1, mean + d2, mean + d1 - d2).shuffled(rng)
                val sum = nums.sum()
                MathQuestion(
                    id = id,
                    categoryId = "mean_averages",
                    level = 2,
                    relativeScale = 0.54,
                    prompt = "Find the mean of these 3 numbers",
                    expression = nums.joinToString(",  "),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = mean.toString(),
                    explanation = "Total = $sum. Divide by 3: $sum ÷ 3 = $mean."
                )
            }
            3 -> {
                val mean = rng.nextInt(5, 15)
                val d1 = rng.nextInt(1, 5)
                val d2 = rng.nextInt(1, 4)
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
                val mean = rng.nextInt(6, 16)
                val d1 = rng.nextInt(1, 5)
                val d2 = rng.nextInt(1, 4)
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
                val mean = rng.nextInt(7, 16)
                val total = mean * 3
                val a = mean - rng.nextInt(1, 5)
                val b = mean + rng.nextInt(0, 4)
                val missing = total - a - b
                MathQuestion(
                    id = id,
                    categoryId = "mean_averages",
                    level = 5,
                    relativeScale = 0.88,
                    prompt = "The mean of 3 numbers is $mean. Two of them are $a and $b. What is the 3rd number?",
                    expression = "Mean($a, $b, ?) = $mean",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = missing.toString(),
                    explanation = "Total must be 3 × $mean = $total. $total − ($a + $b) = $missing."
                )
            }
        }
    }

    private fun formatHm(hour: Int, totalMinutes: Int): String {
        val h = hour + totalMinutes / 60
        val m = totalMinutes % 60
        return "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
    }
}
