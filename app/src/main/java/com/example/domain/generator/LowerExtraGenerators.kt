package com.example.domain.generator

import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import com.example.domain.model.QuestionVisual
import java.util.UUID
import kotlin.random.Random

/**
 * Dynamic question generators for 6 UK Primary curriculum categories:
 * Calendar & Months, Capacity & Jugs, Turns & Compass, Patterns & Sequences,
 * Factors/Multiples/Primes, and ×/÷ by 10, 100 & 1,000.
 */
object LowerExtraGenerators {

    // 1. CALENDAR & MONTHS
    fun generateCalendarDates(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        val months = listOf(
            "January" to 31, "February" to 28, "March" to 31, "April" to 30,
            "May" to 31, "June" to 30, "July" to 31, "August" to 31,
            "September" to 30, "October" to 31, "November" to 30, "December" to 31
        )
        return when (level) {
            1 -> {
                val idx = rng.nextInt(days.size)
                val askBefore = targetScale > 0.55
                val targetIdx = if (askBefore) (idx + 6) % 7 else (idx + 1) % 7
                val correct = days[targetIdx]
                val distractors = days.filter { it != correct }.shuffled(rng).take(3)
                MathQuestion(
                    id = id,
                    categoryId = "calendar_dates",
                    level = 1,
                    relativeScale = if (askBefore) 0.62 else 0.30,
                    prompt = if (askBefore) "Which day comes just BEFORE ${days[idx]}?" else "Which day comes right AFTER ${days[idx]}?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct,
                    choices = (distractors + correct).shuffled(rng),
                    explanation = if (askBefore) "$correct comes before ${days[idx]}." else "$correct comes after ${days[idx]}."
                )
            }
            2 -> {
                if (rng.nextBoolean()) {
                    val idx = rng.nextInt(months.size)
                    val nextIdx = (idx + 1) % 12
                    val correct = months[nextIdx].first
                    val distractors = months.map { it.first }.filter { it != correct }.shuffled(rng).take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "calendar_dates",
                        level = 2,
                        relativeScale = 0.45,
                        prompt = "Which month comes right after ${months[idx].first}?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = "$correct follows ${months[idx].first}."
                    )
                } else {
                    val askWeeks = targetScale > 0.55
                    if (askWeeks) {
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 2,
                            relativeScale = 0.58,
                            prompt = "How many days are there in 1 full week?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = "7",
                            unitSuffix = "days",
                            explanation = "Every week has 7 days (Monday to Sunday)."
                        )
                    } else {
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 2,
                            relativeScale = 0.35,
                            prompt = "How many months are there in 1 year?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = "12",
                            unitSuffix = "months",
                            explanation = "There are 12 months in a year, from January to December."
                        )
                    }
                }
            }
            3 -> {
                val month = months[rng.nextInt(months.size)]
                val startDow = rng.nextInt(7)
                val targetDay = rng.nextInt(4, 21)
                val askOneWeekLater = targetScale > 0.55
                if (askOneWeekLater) {
                    val ans = targetDay + 7
                    MathQuestion(
                        id = id,
                        categoryId = "calendar_dates",
                        level = 3,
                        relativeScale = 0.65,
                        prompt = "What date is exactly 1 week after the ${ordinal(targetDay)}?",
                        visual = QuestionVisual.CalendarDiagram(month.first, startDow, month.second, targetDay),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Adding 1 week (7 days) to $targetDay gives the ${ordinal(ans)}."
                    )
                } else {
                    val dowIdx = (startDow + targetDay - 1) % 7
                    val correct = days[dowIdx]
                    val distractors = days.filter { it != correct }.shuffled(rng).take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "calendar_dates",
                        level = 3,
                        relativeScale = 0.42,
                        prompt = "Look at the calendar. What day of the week is the ${ordinal(targetDay)}?",
                        visual = QuestionVisual.CalendarDiagram(month.first, startDow, month.second, targetDay),
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct,
                        choices = (distractors + correct).shuffled(rng),
                        explanation = "Looking up from $targetDay on the calendar shows $correct."
                    )
                }
            }
            4 -> {
                val month = months[rng.nextInt(months.size)]
                val askLeap = month.first == "February" && targetScale > 0.65
                val ans = if (askLeap) 29 else month.second
                val choices = listOf("28", "29", "30", "31")
                MathQuestion(
                    id = id,
                    categoryId = "calendar_dates",
                    level = 4,
                    relativeScale = if (askLeap) 0.78 else 0.58,
                    prompt = if (askLeap) "How many days does February have in a LEAP year?"
                    else "How many days are there in ${month.first}?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = ans.toString(),
                    choices = choices,
                    explanation = if (askLeap) "February has 29 days in a leap year."
                    else "${month.first} has $ans days."
                )
            }
            else -> {
                if (rng.nextBoolean()) {
                    val weeks = rng.nextInt(3, 10)
                    val ans = weeks * 7
                    MathQuestion(
                        id = id,
                        categoryId = "calendar_dates",
                        level = 5,
                        relativeScale = (0.45 + weeks * 0.05).coerceAtMost(0.92),
                        prompt = "How many days are there in $weeks weeks?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        unitSuffix = "days",
                        explanation = "$weeks × 7 days = $ans days."
                    )
                } else {
                    val month = months.filter { it.second >= 30 }[rng.nextInt(11)]
                    val startDay = rng.nextInt(4, 15)
                    val gap = rng.nextInt(9, 16)
                    val endDay = startDay + gap
                    MathQuestion(
                        id = id,
                        categoryId = "calendar_dates",
                        level = 5,
                        relativeScale = 0.72,
                        prompt = "A holiday starts on ${ordinal(startDay)} ${month.first} and ends on ${ordinal(endDay)} ${month.first}. How many days later is that?",
                        visual = QuestionVisual.CalendarDiagram(month.first, rng.nextInt(7), month.second, startDay),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = gap.toString(),
                        unitSuffix = "days",
                        explanation = "$endDay − $startDay = $gap days."
                    )
                }
            }
        }
    }

    // 2. CAPACITY & JUGS
    fun generateCapacityJugs(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val ml = rng.nextInt(1, 6) * 100
                MathQuestion(
                    id = id,
                    categoryId = "capacity_jugs",
                    level = 1,
                    relativeScale = 0.28,
                    prompt = "How much water is in the measuring jug?",
                    visual = QuestionVisual.BeakerDiagram(maxMl = 500, stepMl = 100, filledMl = ml),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ml.toString(),
                    unitSuffix = "ml",
                    explanation = "The water level lines up with $ml ml."
                )
            }
            2 -> {
                val maxMl = if (targetScale > 0.55) 1000 else 500
                val step = if (maxMl == 1000) 200 else 100
                val halfStep = step / 2
                val ticks = rng.nextInt(1, maxMl / halfStep)
                val ml = ticks * halfStep
                MathQuestion(
                    id = id,
                    categoryId = "capacity_jugs",
                    level = 2,
                    relativeScale = if (ml % step != 0) 0.62 else 0.36,
                    prompt = "Read the measuring jug carefully!",
                    visual = QuestionVisual.BeakerDiagram(maxMl = maxMl, stepMl = step, filledMl = ml),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ml.toString(),
                    unitSuffix = "ml",
                    explanation = "The liquid reaches $ml ml on the scale."
                )
            }
            3 -> {
                val ml = rng.nextInt(2, 19) * 25
                MathQuestion(
                    id = id,
                    categoryId = "capacity_jugs",
                    level = 3,
                    relativeScale = if (ml % 100 == 0) 0.40 else if (ml % 50 == 0) 0.60 else 0.80,
                    prompt = "What volume (in ml) is shown in this jug?",
                    visual = QuestionVisual.BeakerDiagram(maxMl = 500, stepMl = 100, filledMl = ml),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ml.toString(),
                    unitSuffix = "ml",
                    explanation = "Each small step is 25 ml, so the jug holds $ml ml."
                )
            }
            4 -> {
                val toMl = rng.nextBoolean()
                if (toMl) {
                    val litresList = listOf("1.5" to 1500, "2.5" to 2500, "0.5" to 500, "3" to 3000, "1.25" to 1250, "4" to 4000)
                    val (lStr, ml) = litresList[rng.nextInt(litresList.size)]
                    MathQuestion(
                        id = id,
                        categoryId = "capacity_jugs",
                        level = 4,
                        relativeScale = if (lStr.contains(".")) 0.72 else 0.42,
                        prompt = "Convert litres to millilitres",
                        expression = "$lStr litres = ? ml",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ml.toString(),
                        unitSuffix = "ml",
                        explanation = "1 litre = 1,000 ml, so $lStr litres = $ml ml."
                    )
                } else {
                    val litres = rng.nextInt(2, 9)
                    val ml = litres * 1000
                    MathQuestion(
                        id = id,
                        categoryId = "capacity_jugs",
                        level = 4,
                        relativeScale = 0.48,
                        prompt = "Convert millilitres to litres",
                        expression = "$ml ml = ? litres",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = litres.toString(),
                        unitSuffix = "l",
                        explanation = "Divide by 1,000: $ml ml = $litres litres."
                    )
                }
            }
            else -> {
                val startMl = listOf(600, 750, 800, 900, 1000)[rng.nextInt(5)]
                val pourMl = listOf(150, 225, 250, 350, 420)[rng.nextInt(5)]
                val left = startMl - pourMl
                MathQuestion(
                    id = id,
                    categoryId = "capacity_jugs",
                    level = 5,
                    relativeScale = 0.76,
                    prompt = "A jug holds $startMl ml of juice. You pour out $pourMl ml into a glass. How much is left?",
                    visual = QuestionVisual.BeakerDiagram(maxMl = 1000, stepMl = 200, filledMl = startMl),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = left.toString(),
                    unitSuffix = "ml",
                    explanation = "$startMl ml − $pourMl ml = $left ml remaining."
                )
            }
        }
    }

    // 3. TURNS & COMPASS
    fun generateTurnsCompass(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        val fourDirs = listOf(0 to "North", 90 to "East", 180 to "South", 270 to "West")
        val eightDirs = listOf(
            0 to "N", 45 to "NE", 90 to "E", 135 to "SE",
            180 to "S", 225 to "SW", 270 to "W", 315 to "NW"
        )
        return when (level) {
            1 -> {
                val easyTurns = listOf(
                    Triple(90, "Quarter turn", "A quarter turn is 1 of 4 equal turns (a right angle, 90°)."),
                    Triple(180, "Half turn", "A half turn turns you to face the opposite way (180°).")
                )
                val harderTurns = listOf(
                    Triple(270, "Three-quarter turn", "A three-quarter turn is 3 quarter turns (270°)."),
                    Triple(360, "Full turn", "A full turn brings you right back to the start (360°).")
                )
                val pool = if (targetScale < 0.45) easyTurns else easyTurns + harderTurns
                val (deg, label, exp) = pool[rng.nextInt(pool.size)]
                val choices = listOf("Quarter turn", "Half turn", "Three-quarter turn", "Full turn")
                MathQuestion(
                    id = id,
                    categoryId = "turns_compass",
                    level = 1,
                    relativeScale = if (deg == 90 || deg == 180) 0.28 else 0.58,
                    prompt = "What size turn is shown on the compass?",
                    visual = QuestionVisual.CompassDiagram(showEightPoints = false, startDirectionDeg = 0, turnDeg = deg, showTurnArc = true),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = label,
                    choices = choices.shuffled(rng),
                    explanation = exp
                )
            }
            2 -> {
                val start = fourDirs[rng.nextInt(4)]
                val cw = if (targetScale < 0.48) true else rng.nextBoolean()
                val delta = if (cw) 90 else -90
                val endDeg = (start.first + delta + 360) % 360
                val ans = fourDirs.first { it.first == endDeg }.second
                val dirWord = if (cw) "clockwise" else "anticlockwise"
                MathQuestion(
                    id = id,
                    categoryId = "turns_compass",
                    level = 2,
                    relativeScale = if (cw) 0.36 else 0.60,
                    prompt = "You face ${start.second} and make a quarter turn $dirWord. Which way do you face now?",
                    visual = QuestionVisual.CompassDiagram(showEightPoints = false, startDirectionDeg = start.first, turnDeg = delta, showTurnArc = true),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = ans,
                    choices = fourDirs.map { it.second },
                    explanation = "A quarter turn $dirWord from ${start.second} faces $ans."
                )
            }
            3 -> {
                val start = fourDirs[rng.nextInt(4)]
                val cw = if (targetScale < 0.45) true else rng.nextBoolean()
                val steps = if (targetScale > 0.55) 3 else 2
                val delta = (if (cw) 90 else -90) * steps
                val endDeg = ((start.first + delta) % 360 + 360) % 360
                val ans = fourDirs.first { it.first == endDeg }.second
                val turnWord = if (steps == 2) "half turn" else "three-quarter turn"
                val dirWord = if (cw) "clockwise" else "anticlockwise"
                MathQuestion(
                    id = id,
                    categoryId = "turns_compass",
                    level = 3,
                    relativeScale = if (steps == 3) 0.72 else 0.46,
                    prompt = "Start facing ${start.second}. Turn a $turnWord $dirWord. Where are you facing?",
                    visual = QuestionVisual.CompassDiagram(showEightPoints = false, startDirectionDeg = start.first, turnDeg = 0, showTurnArc = false),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = ans,
                    choices = fourDirs.map { it.second },
                    explanation = "Turning a $turnWord $dirWord from ${start.second} ends at $ans."
                )
            }
            4 -> {
                val easierMode = targetScale < 0.50
                val start = if (easierMode) {
                    eightDirs[rng.nextInt(4) * 2] // Start on N, E, S, W first
                } else {
                    eightDirs[rng.nextInt(8)]
                }
                val cw = if (easierMode) true else rng.nextBoolean()
                val stepDeg = if (easierMode) 90 else listOf(45, 90)[rng.nextInt(2)]
                val delta = if (cw) stepDeg else -stepDeg
                val endDeg = ((start.first + delta) % 360 + 360) % 360
                val ans = eightDirs.first { it.first == endDeg }.second
                val distractors = eightDirs.map { it.second }.filter { it != ans }.shuffled(rng).take(3)
                val dirWord = if (cw) "clockwise" else "anticlockwise"
                val turnPhrase = if (stepDeg == 90) "90° (a right-angle turn)" else "${stepDeg}°"
                MathQuestion(
                    id = id,
                    categoryId = "turns_compass",
                    level = 4,
                    relativeScale = if (easierMode) 0.48 else 0.78,
                    prompt = "You face ${start.second} on the 8-point compass and turn $turnPhrase $dirWord. Which point do you face?",
                    visual = QuestionVisual.CompassDiagram(
                        showEightPoints = true,
                        startDirectionDeg = start.first,
                        turnDeg = if (easierMode) delta else 0,
                        showTurnArc = easierMode
                    ),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = ans,
                    choices = (distractors + ans).shuffled(rng),
                    explanation = "Each step on an 8-point compass is 45°. Turning ${stepDeg}° $dirWord from ${start.second} reaches $ans."
                )
            }
            else -> {
                val easierDegrees = targetScale < 0.50
                val startIdx = if (easierDegrees) rng.nextInt(4) * 2 else rng.nextInt(8)
                val stepCount = if (easierDegrees) {
                    listOf(2, 4)[rng.nextInt(2)] // 90° or 180° first
                } else {
                    rng.nextInt(1, 7)
                }
                val deg = stepCount * 45
                val endIdx = (startIdx + stepCount) % 8
                val startName = eightDirs[startIdx].second
                val endName = eightDirs[endIdx].second
                MathQuestion(
                    id = id,
                    categoryId = "turns_compass",
                    level = 5,
                    relativeScale = (0.48 + stepCount * 0.07).coerceAtMost(0.95),
                    prompt = "How many degrees clockwise do you turn to go from $startName to $endName?",
                    visual = QuestionVisual.CompassDiagram(showEightPoints = true, startDirectionDeg = eightDirs[startIdx].first, turnDeg = deg, showTurnArc = true),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = deg.toString(),
                    unitSuffix = "°",
                    explanation = "$stepCount steps × 45° = ${deg}° clockwise."
                )
            }
        }
    }

    // 4. NUMBER PATTERNS & SEQUENCES
    fun generateNumberSequences(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val step = listOf(2, 5, 10)[rng.nextInt(3)]
                val start = rng.nextInt(1, 6) * step
                val seq = (0..4).map { start + it * step }
                val ans = seq.last()
                val items = seq.dropLast(1).map { it.toString() } + "?"
                MathQuestion(
                    id = id,
                    categoryId = "number_sequences",
                    level = 1,
                    relativeScale = when (step) { 10 -> 0.25; 5 -> 0.42; else -> 0.55 },
                    prompt = "What comes next in this pattern?",
                    visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "The pattern adds $step each time, so ${seq[3]} + $step = $ans."
                )
            }
            2 -> {
                val step = listOf(2, 5, 10)[rng.nextInt(3)]
                val start = rng.nextInt(6, 12) * step
                val seq = (0..4).map { start - it * step }
                val ans = seq.last()
                val items = seq.dropLast(1).map { it.toString() } + "?"
                MathQuestion(
                    id = id,
                    categoryId = "number_sequences",
                    level = 2,
                    relativeScale = 0.52,
                    prompt = "Count backwards! What is the next number?",
                    visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "Subtract $step each time: ${seq[3]} − $step = $ans."
                )
            }
            3 -> {
                val step = listOf(3, 4, 6, 7, 8, 9)[rng.nextInt(6)]
                val start = rng.nextInt(2, 16)
                val seq = (0..4).map { start + it * step }
                val missingIdx = rng.nextInt(1, 4)
                val ans = seq[missingIdx]
                val items = seq.mapIndexed { idx, v -> if (idx == missingIdx) "?" else v.toString() }
                MathQuestion(
                    id = id,
                    categoryId = "number_sequences",
                    level = 3,
                    relativeScale = (0.48 + step * 0.04).coerceAtMost(0.88),
                    prompt = "Find the missing number in the sequence!",
                    visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = missingIdx),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "Each step adds $step, so the missing number is $ans."
                )
            }
            4 -> {
                if (rng.nextBoolean()) {
                    val start = listOf(2, 3, 4, 5, 6)[rng.nextInt(5)]
                    val seq = listOf(start, start * 2, start * 4, start * 8, start * 16)
                    val ans = seq[4]
                    val items = seq.dropLast(1).map { it.toString() } + "?"
                    MathQuestion(
                        id = id,
                        categoryId = "number_sequences",
                        level = 4,
                        relativeScale = 0.72,
                        prompt = "Spot the doubling rule! What comes next?",
                        visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Each number doubles (× 2): ${seq[3]} × 2 = $ans."
                    )
                } else {
                    val step = listOf(25, 50, 100)[rng.nextInt(3)]
                    val start = rng.nextInt(1, 5) * step
                    val seq = (0..4).map { start + it * step }
                    val missingIdx = rng.nextInt(2, 5)
                    val ans = seq[missingIdx]
                    val items = seq.mapIndexed { idx, v -> if (idx == missingIdx) "?" else v.toString() }
                    MathQuestion(
                        id = id,
                        categoryId = "number_sequences",
                        level = 4,
                        relativeScale = 0.62,
                        prompt = "Fill the gap in this big-step sequence!",
                        visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = missingIdx),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "The sequence goes up in steps of $step, giving $ans."
                    )
                }
            }
            else -> {
                // Triangular / growing difference pattern: +1, +2, +3, +4 or +2, +4, +6, +8
                val mult = if (targetScale > 0.6) 2 else 1
                val start = rng.nextInt(1, 7)
                val seq = mutableListOf(start)
                for (i in 1..4) seq += seq.last() + i * mult
                val ans = seq.last()
                val items = seq.dropLast(1).map { it.toString() } + "?"
                MathQuestion(
                    id = id,
                    categoryId = "number_sequences",
                    level = 5,
                    relativeScale = 0.86,
                    prompt = "The gap grows every step! What comes next?",
                    visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "The jumps grow by +${mult} each time (+${mult}, +${2 * mult}, +${3 * mult}, +${4 * mult}), giving $ans."
                )
            }
        }
    }

    // 5. FACTORS, MULTIPLES & PRIMES
    fun generateFactorsPrimes(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val base = listOf(3, 4, 6, 7, 8, 9)[rng.nextInt(6)]
                val correct = base * rng.nextInt(3, 11)
                val distractors = mutableSetOf<Int>()
                while (distractors.size < 3) {
                    val cand = rng.nextInt(base * 2, base * 11)
                    if (cand % base != 0) distractors += cand
                }
                MathQuestion(
                    id = id,
                    categoryId = "factors_primes",
                    level = 1,
                    relativeScale = 0.38,
                    prompt = "Which of these numbers is a multiple of $base?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct.toString(),
                    choices = (distractors + correct).shuffled(rng).map { it.toString() },
                    explanation = "$correct is in the ${base}× table ($base × ${correct / base} = $correct)."
                )
            }
            2 -> {
                val targets = listOf(12, 16, 18, 20, 24, 30, 36)
                val n = targets[rng.nextInt(targets.size)]
                val factors = (2 until n).filter { n % it == 0 }
                val correct = factors[rng.nextInt(factors.size)]
                val nonFactors = (2..15).filter { n % it != 0 }.shuffled(rng).take(3)
                MathQuestion(
                    id = id,
                    categoryId = "factors_primes",
                    level = 2,
                    relativeScale = 0.52,
                    prompt = "Which number is a factor of $n?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct.toString(),
                    choices = (nonFactors + correct).shuffled(rng).map { it.toString() },
                    explanation = "$correct divides $n exactly with no remainder ($correct × ${n / correct} = $n)."
                )
            }
            3 -> {
                val pairs = listOf(
                    Triple(12, 18, 6), Triple(16, 24, 8), Triple(15, 25, 5),
                    Triple(14, 21, 7), Triple(18, 27, 9), Triple(20, 30, 10), Triple(24, 36, 12)
                )
                val (a, b, hcf) = pairs[rng.nextInt(pairs.size)]
                MathQuestion(
                    id = id,
                    categoryId = "factors_primes",
                    level = 3,
                    relativeScale = 0.68,
                    prompt = "What is the Highest Common Factor (HCF) of $a and $b?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = hcf.toString(),
                    explanation = "$hcf is the biggest number that divides both $a and $b."
                )
            }
            4 -> {
                val pairs = listOf(
                    Triple(3, 4, 12), Triple(4, 6, 12), Triple(3, 5, 15),
                    Triple(4, 5, 20), Triple(6, 8, 24), Triple(6, 9, 18), Triple(5, 6, 30)
                )
                val (a, b, lcm) = pairs[rng.nextInt(pairs.size)]
                MathQuestion(
                    id = id,
                    categoryId = "factors_primes",
                    level = 4,
                    relativeScale = 0.76,
                    prompt = "What is the Lowest Common Multiple (LCM) of $a and $b?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = lcm.toString(),
                    explanation = "$lcm is the smallest number in both the ${a}× and ${b}× tables."
                )
            }
            else -> {
                val primes = listOf(11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47)
                val composites = listOf(15, 21, 27, 33, 35, 39, 45, 49, 51, 57)
                val correct = primes[rng.nextInt(primes.size)]
                val distractors = composites.shuffled(rng).take(3)
                MathQuestion(
                    id = id,
                    categoryId = "factors_primes",
                    level = 5,
                    relativeScale = if (correct > 30) 0.88 else 0.68,
                    prompt = "Which of these is a PRIME number?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct.toString(),
                    choices = (distractors + correct).shuffled(rng).map { it.toString() },
                    explanation = "$correct only has two factors: 1 and itself."
                )
            }
        }
    }

    // 6. MULTIPLY & DIVIDE BY 10, 100, 1000
    fun generatePowersOfTen(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val mult = if (targetScale > 0.5) 100 else 10
                val n = rng.nextInt(4, 89)
                val ans = n * mult
                MathQuestion(
                    id = id,
                    categoryId = "powers_of_ten",
                    level = 1,
                    relativeScale = if (mult == 10) 0.30 else 0.48,
                    prompt = "Shift the digits to multiply!",
                    expression = "$n × $mult = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "Multiplying by $mult moves digits left, giving $ans."
                )
            }
            2 -> {
                val div = if (targetScale > 0.5) 100 else 10
                val ans = rng.nextInt(3, 85)
                val n = ans * div
                MathQuestion(
                    id = id,
                    categoryId = "powers_of_ten",
                    level = 2,
                    relativeScale = if (div == 10) 0.38 else 0.56,
                    prompt = "Shift the digits to divide!",
                    expression = "$n ÷ $div = ?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$n ÷ $div = $ans."
                )
            }
            3 -> {
                val multiply = rng.nextBoolean()
                val base = rng.nextInt(2, 65)
                if (multiply) {
                    val ans = base * 1000
                    MathQuestion(
                        id = id,
                        categoryId = "powers_of_ten",
                        level = 3,
                        relativeScale = 0.58,
                        prompt = "Multiply by 1,000",
                        expression = "$base × 1000 = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "$base × 1,000 shifts digits 3 places left to make $ans."
                    )
                } else {
                    val n = base * 1000
                    MathQuestion(
                        id = id,
                        categoryId = "powers_of_ten",
                        level = 3,
                        relativeScale = 0.62,
                        prompt = "Divide by 1,000",
                        expression = "$n ÷ 1000 = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = base.toString(),
                        explanation = "$n ÷ 1,000 = $base."
                    )
                }
            }
            4 -> {
                val by100 = targetScale > 0.5
                if (!by100) {
                    val tenths = rng.nextInt(12, 98).let { if (it % 10 == 0) it + 3 else it }
                    val decStr = "${tenths / 10}.${tenths % 10}"
                    MathQuestion(
                        id = id,
                        categoryId = "powers_of_ten",
                        level = 4,
                        relativeScale = 0.66,
                        prompt = "Multiply the decimal by 10",
                        expression = "$decStr × 10 = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = tenths.toString(),
                        explanation = "Shifting $decStr one place left gives $tenths."
                    )
                } else {
                    val hundredths = rng.nextInt(15, 485).let { if (it % 10 == 0) it + 5 else it }
                    val decStr = "${hundredths / 100}.${(hundredths % 100).toString().padStart(2, '0')}"
                    MathQuestion(
                        id = id,
                        categoryId = "powers_of_ten",
                        level = 4,
                        relativeScale = 0.78,
                        prompt = "Multiply the decimal by 100",
                        expression = "$decStr × 100 = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = hundredths.toString(),
                        explanation = "Shifting $decStr two places left gives $hundredths."
                    )
                }
            }
            else -> {
                val by100 = targetScale > 0.55
                if (!by100) {
                    val n = rng.nextInt(12, 95).let { if (it % 10 == 0) it + 4 else it }
                    val ans = "${n / 10}.${n % 10}"
                    MathQuestion(
                        id = id,
                        categoryId = "powers_of_ten",
                        level = 5,
                        relativeScale = 0.76,
                        prompt = "Divide by 10 (use a decimal point)",
                        expression = "$n ÷ 10 = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans,
                        allowDecimal = true,
                        explanation = "$n ÷ 10 shifts digits 1 place right to make $ans."
                    )
                } else {
                    val n = rng.nextInt(11, 99).let { if (it % 10 == 0) it + 7 else it }
                    val ans = "0.${n.toString().padStart(2, '0')}"
                    MathQuestion(
                        id = id,
                        categoryId = "powers_of_ten",
                        level = 5,
                        relativeScale = 0.88,
                        prompt = "Divide by 100 (use a decimal point)",
                        expression = "$n ÷ 100 = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans,
                        allowDecimal = true,
                        explanation = "$n ÷ 100 shifts digits 2 places right to make $ans."
                    )
                }
            }
        }
    }

    private fun ordinal(day: Int): String = when {
        day in 11..13 -> "${day}th"
        day % 10 == 1 -> "${day}st"
        day % 10 == 2 -> "${day}nd"
        day % 10 == 3 -> "${day}rd"
        else -> "${day}th"
    }
}
