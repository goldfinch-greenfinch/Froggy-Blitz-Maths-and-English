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
        val seasons = listOf("Spring", "Summer", "Autumn", "Winter")
        val monthSeasons = mapOf(
            "March" to "Spring", "April" to "Spring", "May" to "Spring",
            "June" to "Summer", "July" to "Summer", "August" to "Summer",
            "September" to "Autumn", "October" to "Autumn", "November" to "Autumn",
            "December" to "Winter", "January" to "Winter", "February" to "Winter"
        )

        return when (level) {
            1 -> {
                val idx = rng.nextInt(days.size)
                val mode = when {
                    targetScale < 0.38 -> if (rng.nextFloat() < 0.7f) 0 else 2
                    targetScale < 0.68 -> rng.nextInt(3)
                    else -> rng.nextInt(1, 4)
                }
                when (mode) {
                    0 -> {
                        val correct = days[(idx + 1) % 7]
                        val distractors = days.filter { it != correct }.shuffled(rng).take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 1,
                            relativeScale = 0.28,
                            prompt = "Which day comes right AFTER ${days[idx]}?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "$correct comes right after ${days[idx]}."
                        )
                    }
                    1 -> {
                        val correct = days[(idx + 6) % 7]
                        val distractors = days.filter { it != correct }.shuffled(rng).take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 1,
                            relativeScale = 0.56,
                            prompt = "Which day comes just BEFORE ${days[idx]}?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "$correct comes just before ${days[idx]}."
                        )
                    }
                    2 -> {
                        val nextTwo = days[(idx + 2) % 7]
                        val correct = days[(idx + 1) % 7]
                        val distractors = days.filter { it != correct }.shuffled(rng).take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 1,
                            relativeScale = 0.44,
                            prompt = "Which day sits right between ${days[idx]} and $nextTwo?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "${days[idx]}, $correct, $nextTwo."
                        )
                    }
                    else -> {
                        val correct = days[(idx + 2) % 7]
                        val distractors = days.filter { it != correct }.shuffled(rng).take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 1,
                            relativeScale = 0.72,
                            prompt = "Today is ${days[idx]}. What day will it be in 2 days' time?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "2 days after ${days[idx]} is $correct."
                        )
                    }
                }
            }
            2 -> {
                val roll = rng.nextInt(100)
                when {
                    roll < 34 -> {
                        // UK Seasons by month
                        val monthName = months[rng.nextInt(months.size)].first
                        val correct = monthSeasons.getValue(monthName)
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 2,
                            relativeScale = 0.54,
                            prompt = "Which UK season is $monthName in?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = seasons.shuffled(rng),
                            explanation = "In the UK, $monthName is in $correct."
                        )
                    }
                    roll < 54 -> {
                        // Next or previous season
                        val sIdx = rng.nextInt(seasons.size)
                        val askBefore = targetScale > 0.55 && rng.nextBoolean()
                        val correct = seasons[(sIdx + if (askBefore) 3 else 1) % 4]
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 2,
                            relativeScale = if (askBefore) 0.56 else 0.36,
                            prompt = if (askBefore) "Which season comes just BEFORE ${seasons[sIdx]}?"
                            else "Which season comes right AFTER ${seasons[sIdx]}?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = seasons.shuffled(rng),
                            explanation = "The UK seasons go Spring → Summer → Autumn → Winter, so the answer is $correct."
                        )
                    }
                    roll < 90 -> {
                        // Month after or before
                        val idx = rng.nextInt(months.size)
                        val askBefore = targetScale > 0.50 && rng.nextBoolean()
                        val targetIdx = if (askBefore) (idx + 11) % 12 else (idx + 1) % 12
                        val correct = months[targetIdx].first
                        val distractors = months.map { it.first }.filter { it != correct }.shuffled(rng).take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 2,
                            relativeScale = if (askBefore) 0.64 else 0.44,
                            prompt = if (askBefore) "Which month comes just BEFORE ${months[idx].first}?"
                            else "Which month comes right AFTER ${months[idx].first}?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = if (askBefore) "$correct comes before ${months[idx].first}."
                            else "$correct follows ${months[idx].first}."
                        )
                    }
                    else -> {
                        when (rng.nextInt(3)) {
                            0 -> MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 2,
                                relativeScale = 0.34,
                                prompt = "How many days are there in 1 full week?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = "7",
                                unitSuffix = "days",
                                explanation = "Every week has 7 days (Monday to Sunday)."
                            )
                            1 -> MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 2,
                                relativeScale = 0.38,
                                prompt = "How many months are there in 1 year?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = "12",
                                unitSuffix = "months",
                                explanation = "There are 12 months in a year, from January to December."
                            )
                            else -> MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 2,
                                relativeScale = 0.32,
                                prompt = "How many seasons are there in 1 year?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = "4",
                                unitSuffix = "seasons",
                                explanation = "There are 4 seasons: Spring, Summer, Autumn, and Winter."
                            )
                        }
                    }
                }
            }
            3 -> {
                val month = months[rng.nextInt(months.size)]
                val startDow = rng.nextInt(7)
                val mode = when {
                    targetScale < 0.45 -> 0
                    targetScale < 0.72 -> if (rng.nextBoolean()) 0 else 1
                    else -> rng.nextInt(3)
                }
                when (mode) {
                    0 -> {
                        val targetDay = rng.nextInt(1, month.second + 1)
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
                    1 -> {
                        val targetDay = rng.nextInt(1, month.second - 6)
                        val ans = targetDay + 7
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 3,
                            relativeScale = 0.64,
                            prompt = "What date is exactly 1 week AFTER the ${ordinal(targetDay)}?",
                            visual = QuestionVisual.CalendarDiagram(month.first, startDow, month.second, targetDay),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Adding 1 week (7 days) to $targetDay gives the ${ordinal(ans)}."
                        )
                    }
                    else -> {
                        val targetDay = rng.nextInt(8, month.second + 1)
                        val ans = targetDay - 7
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 3,
                            relativeScale = 0.72,
                            prompt = "What date was exactly 1 week BEFORE the ${ordinal(targetDay)}?",
                            visual = QuestionVisual.CalendarDiagram(month.first, startDow, month.second, targetDay),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Subtracting 1 week (7 days) from $targetDay gives the ${ordinal(ans)}."
                        )
                    }
                }
            }
            4 -> {
                val roll = rng.nextInt(100)
                when {
                    roll < 52 -> {
                        val month = months[rng.nextInt(months.size)]
                        val askLeap = month.first == "February" && targetScale > 0.55 && rng.nextBoolean()
                        val ans = if (askLeap) 29 else month.second
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 4,
                            relativeScale = if (askLeap) 0.76 else 0.54,
                            prompt = if (askLeap) "How many days does February have in a LEAP year?"
                            else "How many days are there in ${month.first}?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans.toString(),
                            choices = listOf("28", "29", "30", "31"),
                            explanation = if (askLeap) "February has 29 days in a leap year."
                            else "${month.first} has $ans days."
                        )
                    }
                    roll < 86 -> {
                        val askThirty = rng.nextBoolean()
                        val thirtyMonths = months.filter { it.second == 30 }.map { it.first }
                        val thirtyOneMonths = months.filter { it.second == 31 }.map { it.first }
                        val correct = if (askThirty) thirtyMonths[rng.nextInt(thirtyMonths.size)]
                        else thirtyOneMonths[rng.nextInt(thirtyOneMonths.size)]
                        val pool = if (askThirty) months.filter { it.second != 30 }.map { it.first }
                        else months.filter { it.second != 31 }.map { it.first }
                        val distractors = pool.shuffled(rng).take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 4,
                            relativeScale = 0.68,
                            prompt = if (askThirty) "Which of these months has exactly 30 days?"
                            else "Which of these months has 31 days?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = if (askThirty) "30 days hath September, April, June, and November — so $correct has 30 days."
                            else "$correct has 31 days."
                        )
                    }
                    else -> {
                        val leapYear = rng.nextBoolean()
                        val ans = if (leapYear) 366 else 365
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 4,
                            relativeScale = if (leapYear) 0.80 else 0.62,
                            prompt = if (leapYear) "How many days are in a LEAP year?"
                            else "How many days are in a normal (non-leap) year?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans.toString(),
                            choices = listOf("360", "364", "365", "366"),
                            explanation = if (leapYear) "A leap year has an extra day in February, making 366 days."
                            else "A normal year has 365 days."
                        )
                    }
                }
            }
            else -> {
                val mode = when {
                    targetScale < 0.45 -> rng.nextInt(2)
                    else -> rng.nextInt(4)
                }
                when (mode) {
                    0 -> {
                        val weeks = rng.nextInt(2, 13)
                        val ans = weeks * 7
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 5,
                            relativeScale = (0.42 + weeks * 0.04).coerceAtMost(0.90),
                            prompt = "How many days are there in $weeks weeks?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            unitSuffix = "days",
                            explanation = "$weeks × 7 days = $ans days."
                        )
                    }
                    1 -> {
                        val weeks = rng.nextInt(2, 13)
                        val totalDays = weeks * 7
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 5,
                            relativeScale = (0.48 + weeks * 0.035).coerceAtMost(0.90),
                            prompt = "How many full weeks is $totalDays days?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = weeks.toString(),
                            unitSuffix = "weeks",
                            explanation = "$totalDays ÷ 7 = $weeks weeks."
                        )
                    }
                    2 -> {
                        val weeks = rng.nextInt(2, 8)
                        val extraDays = rng.nextInt(1, 7)
                        val ans = weeks * 7 + extraDays
                        val dayWord = if (extraDays == 1) "day" else "days"
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 5,
                            relativeScale = 0.78,
                            prompt = "How many days altogether in $weeks weeks and $extraDays $dayWord?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            unitSuffix = "days",
                            explanation = "$weeks × 7 = ${weeks * 7}, plus $extraDays = $ans days."
                        )
                    }
                    else -> {
                        val longMonths = months.filter { it.second >= 30 }
                        val month = longMonths[rng.nextInt(longMonths.size)]
                        val startDay = rng.nextInt(2, 16)
                        val gap = rng.nextInt(6, month.second - startDay + 1)
                        val endDay = startDay + gap
                        val events = listOf("A holiday", "A school camp", "A book festival", "A frog-watching trip")
                        val event = events[rng.nextInt(events.size)]
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 5,
                            relativeScale = 0.74,
                            prompt = "$event starts on ${ordinal(startDay)} ${month.first} and ends on ${ordinal(endDay)} ${month.first}. How many days later is that?",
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
    }

    // 2. CAPACITY & JUGS
    fun generateCapacityJugs(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val maxMl = if (targetScale < 0.45) {
                    listOf(500, 600)[rng.nextInt(2)]
                } else {
                    listOf(500, 600, 800, 1000)[rng.nextInt(4)]
                }
                val ml = rng.nextInt(1, maxMl / 100 + 1) * 100
                val prompts = listOf(
                    "How much water is in the measuring jug?",
                    "How many millilitres of liquid are in this jug?",
                    "Read the volume shown on the measuring jug."
                )
                MathQuestion(
                    id = id,
                    categoryId = "capacity_jugs",
                    level = 1,
                    relativeScale = (0.22 + (maxMl / 1000.0) * 0.28).coerceAtMost(0.55),
                    prompt = prompts[rng.nextInt(prompts.size)],
                    visual = QuestionVisual.BeakerDiagram(maxMl = maxMl, stepMl = 100, filledMl = ml, minorStepMl = 100),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ml.toString(),
                    unitSuffix = "ml",
                    explanation = "The water level lines up with $ml ml."
                )
            }
            2 -> {
                val maxMl = if (targetScale < 0.50) {
                    listOf(400, 500)[rng.nextInt(2)]
                } else {
                    listOf(500, 600, 700)[rng.nextInt(3)]
                }
                val maxTicks = maxMl / 50
                val ticks = if (rng.nextFloat() < 0.72f) {
                    val oddTicks = (1..maxTicks).filter { it % 2 == 1 }
                    oddTicks[rng.nextInt(oddTicks.size)]
                } else {
                    rng.nextInt(1, maxTicks + 1)
                }
                val ml = ticks * 50
                MathQuestion(
                    id = id,
                    categoryId = "capacity_jugs",
                    level = 2,
                    relativeScale = if (ml % 100 != 0) 0.60 else 0.36,
                    prompt = "Each unlabelled mark is halfway between 100s (50 ml). How much liquid is in the jug?",
                    visual = QuestionVisual.BeakerDiagram(maxMl = maxMl, stepMl = 100, filledMl = ml, minorStepMl = 50),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ml.toString(),
                    unitSuffix = "ml",
                    explanation = "Halfway marks go up in 50 ml steps, so the liquid reaches $ml ml."
                )
            }
            3 -> {
                val maxMl = listOf(300, 400, 500)[rng.nextInt(3)]
                val maxTicks = maxMl / 25
                val ticks = if (rng.nextFloat() < 0.75f) {
                    val quarterTicks = (1 until maxTicks).filter { it % 4 != 0 }
                    quarterTicks[rng.nextInt(quarterTicks.size)]
                } else {
                    rng.nextInt(2, maxTicks)
                }
                val ml = ticks * 25
                MathQuestion(
                    id = id,
                    categoryId = "capacity_jugs",
                    level = 3,
                    relativeScale = when {
                        ml % 100 == 0 -> 0.42
                        ml % 50 == 0 -> 0.60
                        else -> 0.80
                    },
                    prompt = "What volume (in ml) is shown in this jug?",
                    visual = QuestionVisual.BeakerDiagram(maxMl = maxMl, stepMl = 100, filledMl = ml, minorStepMl = 25),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ml.toString(),
                    unitSuffix = "ml",
                    explanation = "Each small tick is 25 ml (4 steps per 100 ml), so the jug holds $ml ml."
                )
            }
            4 -> {
                val toMl = rng.nextBoolean()
                if (toMl) {
                    val easyLitres = listOf(
                        "1" to 1000, "2" to 2000, "3" to 3000, "4" to 4000, "5" to 5000,
                        "6" to 6000, "7" to 7000, "8" to 8000, "0.5" to 500, "1.5" to 1500, "2.5" to 2500
                    )
                    val trickyLitres = listOf(
                        "0.25" to 250, "0.75" to 750, "1.25" to 1250, "1.75" to 1750,
                        "2.25" to 2250, "3.5" to 3500, "4.5" to 4500, "0.2" to 200,
                        "0.4" to 400, "0.6" to 600, "0.8" to 800, "1.2" to 1200,
                        "1.8" to 1800, "2.4" to 2400
                    )
                    val pool = if (targetScale < 0.48) easyLitres else easyLitres + trickyLitres
                    val (lStr, ml) = pool[rng.nextInt(pool.size)]
                    val unitWord = if (lStr == "1") "litre" else "litres"
                    MathQuestion(
                        id = id,
                        categoryId = "capacity_jugs",
                        level = 4,
                        relativeScale = if (lStr.contains(".")) 0.72 else 0.42,
                        prompt = "Convert litres to millilitres",
                        expression = "$lStr $unitWord = ? ml",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ml.toString(),
                        unitSuffix = "ml",
                        explanation = "1 litre = 1,000 ml, so $lStr $unitWord = $ml ml."
                    )
                } else {
                    val useDecimal = targetScale >= 0.55 && rng.nextBoolean()
                    if (!useDecimal) {
                        val litres = rng.nextInt(1, 10)
                        val ml = litres * 1000
                        MathQuestion(
                            id = id,
                            categoryId = "capacity_jugs",
                            level = 4,
                            relativeScale = 0.46,
                            prompt = "Convert millilitres to litres",
                            expression = "$ml ml = ? litres",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = litres.toString(),
                            unitSuffix = "l",
                            explanation = "Divide by 1,000: $ml ml = $litres ${if (litres == 1) "litre" else "litres"}."
                        )
                    } else {
                        val decPairs = listOf(
                            500 to "0.5", 1500 to "1.5", 2500 to "2.5", 3500 to "3.5", 4500 to "4.5",
                            250 to "0.25", 750 to "0.75", 1250 to "1.25", 1750 to "1.75",
                            1200 to "1.2", 1800 to "1.8", 2400 to "2.4"
                        )
                        val (ml, lStr) = decPairs[rng.nextInt(decPairs.size)]
                        MathQuestion(
                            id = id,
                            categoryId = "capacity_jugs",
                            level = 4,
                            relativeScale = 0.78,
                            prompt = "Convert millilitres to litres (use a decimal point)",
                            expression = "$ml ml = ? litres",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = lStr,
                            allowDecimal = true,
                            unitSuffix = "l",
                            explanation = "$ml ÷ 1,000 = $lStr litres."
                        )
                    }
                }
            }
            else -> {
                val mode = rng.nextInt(4)
                val drinks = listOf("apple juice", "lemonade", "water", "orange squash")
                val drink = drinks[rng.nextInt(drinks.size)]
                when (mode) {
                    0 -> {
                        val startMl = rng.nextInt(10, 21) * 50 // 500..1000 in 50ml steps
                        val maxPourSteps = (startMl - 100) / 50
                        val pourMl = rng.nextInt(2, maxPourSteps + 1) * 50
                        val left = startMl - pourMl
                        MathQuestion(
                            id = id,
                            categoryId = "capacity_jugs",
                            level = 5,
                            relativeScale = 0.74,
                            prompt = "A jug holds $startMl ml of $drink. You pour out $pourMl ml into a glass. How much is left?",
                            visual = QuestionVisual.BeakerDiagram(maxMl = 1000, stepMl = 200, filledMl = startMl, minorStepMl = 50),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = left.toString(),
                            unitSuffix = "ml",
                            explanation = "$startMl ml − $pourMl ml = $left ml remaining."
                        )
                    }
                    1 -> {
                        val startMl = rng.nextInt(3, 13) * 50 // 150..600
                        val maxAddSteps = (1000 - startMl) / 50
                        val addMl = rng.nextInt(2, maxAddSteps + 1) * 50
                        val total = startMl + addMl
                        MathQuestion(
                            id = id,
                            categoryId = "capacity_jugs",
                            level = 5,
                            relativeScale = 0.70,
                            prompt = "A jug has $startMl ml of $drink. You pour in $addMl ml more. How much is in the jug now?",
                            visual = QuestionVisual.BeakerDiagram(maxMl = 1000, stepMl = 200, filledMl = startMl, minorStepMl = 50),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = total.toString(),
                            unitSuffix = "ml",
                            explanation = "$startMl ml + $addMl ml = $total ml."
                        )
                    }
                    2 -> {
                        val startMl = rng.nextInt(3, 19) * 50 // 150..900
                        val needed = 1000 - startMl
                        MathQuestion(
                            id = id,
                            categoryId = "capacity_jugs",
                            level = 5,
                            relativeScale = 0.78,
                            prompt = "This 1-litre jug holds $startMl ml of $drink. How many more ml are needed to fill it to 1 litre?",
                            visual = QuestionVisual.BeakerDiagram(maxMl = 1000, stepMl = 200, filledMl = startMl, minorStepMl = 50),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = needed.toString(),
                            unitSuffix = "ml",
                            explanation = "1 litre = 1,000 ml. 1,000 ml − $startMl ml = $needed ml."
                        )
                    }
                    else -> {
                        val options = listOf(
                            Triple(2, 150, 300), Triple(2, 250, 500), Triple(2, 350, 700), Triple(2, 450, 900),
                            Triple(3, 150, 450), Triple(3, 200, 600), Triple(3, 250, 750), Triple(3, 300, 900),
                            Triple(4, 150, 600), Triple(4, 200, 800), Triple(4, 250, 1000),
                            Triple(5, 100, 500), Triple(5, 150, 750), Triple(5, 200, 1000)
                        )
                        val (cups, perCup, totalMl) = options[rng.nextInt(options.size)]
                        MathQuestion(
                            id = id,
                            categoryId = "capacity_jugs",
                            level = 5,
                            relativeScale = 0.84,
                            prompt = "$totalMl ml of $drink is shared equally into $cups glasses. How many ml go in each glass?",
                            visual = QuestionVisual.BeakerDiagram(maxMl = 1000, stepMl = 200, filledMl = totalMl, minorStepMl = 50),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = perCup.toString(),
                            unitSuffix = "ml",
                            explanation = "$totalMl ml ÷ $cups = $perCup ml in each glass."
                        )
                    }
                }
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
                val pool = if (targetScale < 0.42) easyTurns else easyTurns + harderTurns
                val (deg, label, exp) = pool[rng.nextInt(pool.size)]
                val startDeg = fourDirs[rng.nextInt(4)].first
                val cw = if (deg == 360 || targetScale < 0.35) true else rng.nextBoolean()
                val signedDeg = if (cw) deg else -deg
                val choices = listOf("Quarter turn", "Half turn", "Three-quarter turn", "Full turn")
                MathQuestion(
                    id = id,
                    categoryId = "turns_compass",
                    level = 1,
                    relativeScale = if (deg == 90 || deg == 180) 0.30 else 0.58,
                    prompt = "What size turn is shown on the compass?",
                    visual = QuestionVisual.CompassDiagram(
                        showEightPoints = false,
                        startDirectionDeg = startDeg,
                        turnDeg = signedDeg,
                        showTurnArc = true
                    ),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = label,
                    choices = choices.shuffled(rng),
                    explanation = exp
                )
            }
            2 -> {
                val start = fourDirs[rng.nextInt(4)]
                val mode = when {
                    targetScale < 0.42 -> if (rng.nextFloat() < 0.6f) 0 else 2
                    else -> rng.nextInt(3)
                }
                when (mode) {
                    0 -> {
                        val endDeg = (start.first + 90) % 360
                        val ans = fourDirs.first { it.first == endDeg }.second
                        MathQuestion(
                            id = id,
                            categoryId = "turns_compass",
                            level = 2,
                            relativeScale = 0.36,
                            prompt = "You face ${start.second} and make a quarter turn clockwise. Which way do you face now?",
                            visual = QuestionVisual.CompassDiagram(showEightPoints = false, startDirectionDeg = start.first, turnDeg = 90, showTurnArc = true),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = fourDirs.map { it.second },
                            explanation = "A quarter turn clockwise from ${start.second} faces $ans."
                        )
                    }
                    1 -> {
                        val endDeg = (start.first + 270) % 360
                        val ans = fourDirs.first { it.first == endDeg }.second
                        MathQuestion(
                            id = id,
                            categoryId = "turns_compass",
                            level = 2,
                            relativeScale = 0.58,
                            prompt = "You face ${start.second} and make a quarter turn anticlockwise. Which way do you face now?",
                            visual = QuestionVisual.CompassDiagram(showEightPoints = false, startDirectionDeg = start.first, turnDeg = -90, showTurnArc = true),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = fourDirs.map { it.second },
                            explanation = "A quarter turn anticlockwise from ${start.second} faces $ans."
                        )
                    }
                    else -> {
                        val endDeg = (start.first + 180) % 360
                        val ans = fourDirs.first { it.first == endDeg }.second
                        val askOpposite = rng.nextBoolean()
                        MathQuestion(
                            id = id,
                            categoryId = "turns_compass",
                            level = 2,
                            relativeScale = 0.42,
                            prompt = if (askOpposite) "Which compass point is directly OPPOSITE to ${start.second}?"
                            else "You face ${start.second} and make a half turn. Which way do you face now?",
                            visual = QuestionVisual.CompassDiagram(
                                showEightPoints = false,
                                startDirectionDeg = start.first,
                                turnDeg = if (askOpposite) 0 else 180,
                                showTurnArc = !askOpposite
                            ),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = fourDirs.map { it.second },
                            explanation = "Directly opposite ${start.second} (a half turn) is $ans."
                        )
                    }
                }
            }
            3 -> {
                val start = fourDirs[rng.nextInt(4)]
                val cw = rng.nextBoolean()
                val steps = when {
                    targetScale < 0.42 -> listOf(1, 2)[rng.nextInt(2)]
                    else -> listOf(1, 2, 3)[rng.nextInt(3)]
                }
                val delta = (if (cw) 90 else -90) * steps
                val endDeg = ((start.first + delta) % 360 + 360) % 360
                val ans = fourDirs.first { it.first == endDeg }.second
                val turnWord = when (steps) {
                    1 -> "quarter turn"
                    2 -> "half turn"
                    else -> "three-quarter turn"
                }
                val dirWord = if (cw) "clockwise" else "anticlockwise"
                MathQuestion(
                    id = id,
                    categoryId = "turns_compass",
                    level = 3,
                    relativeScale = when (steps) { 1 -> 0.44; 2 -> 0.56; else -> 0.74 },
                    prompt = "Start facing ${start.second}. Turn a $turnWord $dirWord. Where are you facing?",
                    visual = QuestionVisual.CompassDiagram(showEightPoints = false, startDirectionDeg = start.first, turnDeg = 0, showTurnArc = false),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = ans,
                    choices = fourDirs.map { it.second },
                    explanation = "Turning a $turnWord $dirWord from ${start.second} ends at $ans."
                )
            }
            4 -> {
                val easierMode = targetScale < 0.48
                val start = eightDirs[rng.nextInt(8)]
                val cw = if (easierMode) rng.nextFloat() < 0.7f else rng.nextBoolean()
                val stepDeg = if (easierMode) listOf(45, 90)[rng.nextInt(2)] else listOf(45, 90, 135)[rng.nextInt(3)]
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
                    relativeScale = if (easierMode) 0.50 else 0.78,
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
                val easierDegrees = targetScale < 0.48
                val startIdx = rng.nextInt(8)
                val stepCount = if (easierDegrees) {
                    listOf(1, 2, 3, 4)[rng.nextInt(4)]
                } else {
                    rng.nextInt(1, 8)
                }
                val cw = if (easierDegrees) true else rng.nextBoolean()
                val deg = stepCount * 45
                val endIdx = if (cw) (startIdx + stepCount) % 8 else (startIdx + 8 - stepCount) % 8
                val startName = eightDirs[startIdx].second
                val endName = eightDirs[endIdx].second
                val dirWord = if (cw) "clockwise" else "anticlockwise"
                val signedDeg = if (cw) deg else -deg
                MathQuestion(
                    id = id,
                    categoryId = "turns_compass",
                    level = 5,
                    relativeScale = (0.48 + stepCount * 0.065 + if (cw) 0.0 else 0.06).coerceAtMost(0.95),
                    prompt = "How many degrees $dirWord do you turn to go from $startName to $endName?",
                    visual = QuestionVisual.CompassDiagram(
                        showEightPoints = true,
                        startDirectionDeg = eightDirs[startIdx].first,
                        turnDeg = signedDeg,
                        showTurnArc = true
                    ),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = deg.toString(),
                    unitSuffix = "°",
                    explanation = "$stepCount steps × 45° = ${deg}° $dirWord."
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
                val offMultiple = targetScale >= 0.65 && rng.nextBoolean()
                val start = if (offMultiple) {
                    rng.nextInt(1, 20)
                } else {
                    rng.nextInt(1, 11) * step
                }
                val seq = (0..4).map { start + it * step }
                val ans = seq.last()
                val items = seq.dropLast(1).map { it.toString() } + "?"
                MathQuestion(
                    id = id,
                    categoryId = "number_sequences",
                    level = 1,
                    relativeScale = when {
                        offMultiple -> 0.68
                        step == 10 -> 0.25
                        step == 5 -> 0.42
                        else -> 0.55
                    },
                    prompt = "What comes next in this pattern?",
                    visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "The pattern adds $step each time, so ${seq[3]} + $step = $ans."
                )
            }
            2 -> {
                val step = if (targetScale < 0.60) {
                    listOf(2, 5, 10)[rng.nextInt(3)]
                } else {
                    listOf(2, 3, 4, 5, 10)[rng.nextInt(5)]
                }
                val start = rng.nextInt(5, 15) * step
                val seq = (0..4).map { start - it * step }
                val ans = seq.last()
                val items = seq.dropLast(1).map { it.toString() } + "?"
                MathQuestion(
                    id = id,
                    categoryId = "number_sequences",
                    level = 2,
                    relativeScale = if (step == 3 || step == 4) 0.68 else 0.50,
                    prompt = "Count backwards! What is the next number?",
                    visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "Subtract $step each time: ${seq[3]} − $step = $ans."
                )
            }
            3 -> {
                val step = listOf(3, 4, 6, 7, 8, 9)[rng.nextInt(6)]
                val descending = targetScale >= 0.62 && rng.nextBoolean()
                val seq = if (descending) {
                    val start = step * 5 + rng.nextInt(2, 22)
                    (0..4).map { start - it * step }
                } else {
                    val start = rng.nextInt(2, 26)
                    (0..4).map { start + it * step }
                }
                val missingIdx = rng.nextInt(1, 4)
                val ans = seq[missingIdx]
                val items = seq.mapIndexed { idx, v -> if (idx == missingIdx) "?" else v.toString() }
                MathQuestion(
                    id = id,
                    categoryId = "number_sequences",
                    level = 3,
                    relativeScale = (0.48 + step * 0.04 + if (descending) 0.08 else 0.0).coerceAtMost(0.90),
                    prompt = "Find the missing number in the sequence!",
                    visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = missingIdx),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = if (descending) "Each step subtracts $step, so the missing number is $ans."
                    else "Each step adds $step, so the missing number is $ans."
                )
            }
            4 -> {
                when (rng.nextInt(3)) {
                    0 -> {
                        val start = rng.nextInt(1, 13)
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
                    }
                    1 -> {
                        val endVal = rng.nextInt(2, 13)
                        val seq = listOf(endVal * 16, endVal * 8, endVal * 4, endVal * 2, endVal)
                        val ans = seq[4]
                        val items = seq.dropLast(1).map { it.toString() } + "?"
                        MathQuestion(
                            id = id,
                            categoryId = "number_sequences",
                            level = 4,
                            relativeScale = 0.76,
                            prompt = "Spot the halving rule! What comes next?",
                            visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Each number halves (÷ 2): ${seq[3]} ÷ 2 = $ans."
                        )
                    }
                    else -> {
                        val step = listOf(25, 50, 100, 200, 250)[rng.nextInt(5)]
                        val start = rng.nextInt(1, 7) * step
                        val seq = (0..4).map { start + it * step }
                        val missingIdx = rng.nextInt(1, 5)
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
            }
            else -> {
                when (rng.nextInt(3)) {
                    0 -> {
                        // Growing difference pattern: +m, +2m, +3m, +4m
                        val mult = if (targetScale < 0.45) 1 else rng.nextInt(1, 4)
                        val start = rng.nextInt(1, 21)
                        val seq = mutableListOf(start)
                        for (i in 1..4) seq += seq.last() + i * mult
                        val ans = seq.last()
                        val items = seq.dropLast(1).map { it.toString() } + "?"
                        MathQuestion(
                            id = id,
                            categoryId = "number_sequences",
                            level = 5,
                            relativeScale = (0.76 + mult * 0.05).coerceAtMost(0.94),
                            prompt = "The gap grows every step! What comes next?",
                            visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "The jumps grow by +$mult each time (+$mult, +${2 * mult}, +${3 * mult}, +${4 * mult}), giving $ans."
                        )
                    }
                    1 -> {
                        // Fibonacci-style: add previous two numbers
                        val a = rng.nextInt(1, 8)
                        val b = rng.nextInt(1, 9)
                        val c = a + b
                        val d = b + c
                        val ans = c + d
                        val items = listOf(a, b, c, d).map { it.toString() } + "?"
                        MathQuestion(
                            id = id,
                            categoryId = "number_sequences",
                            level = 5,
                            relativeScale = 0.86,
                            prompt = "Each number is the sum of the two before it. What comes next?",
                            visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Add the last two terms: $c + $d = $ans."
                        )
                    }
                    else -> {
                        // Multiply by 2 then add 1
                        val start = rng.nextInt(1, 8)
                        val seq = mutableListOf(start)
                        repeat(4) { seq += seq.last() * 2 + 1 }
                        val ans = seq.last()
                        val items = seq.dropLast(1).map { it.toString() } + "?"
                        MathQuestion(
                            id = id,
                            categoryId = "number_sequences",
                            level = 5,
                            relativeScale = 0.90,
                            prompt = "Rule: double and add 1! What comes next?",
                            visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Double ${seq[3]} (= ${seq[3] * 2}) and add 1 to get $ans."
                        )
                    }
                }
            }
        }
    }

    // 5. FACTORS, MULTIPLES & PRIMES
    fun generateFactorsPrimes(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (level) {
            1 -> {
                val base = listOf(3, 4, 6, 7, 8, 9, 11, 12)[rng.nextInt(8)]
                val correct = base * rng.nextInt(2, 13)
                val distractors = mutableSetOf<Int>()
                while (distractors.size < 3) {
                    val cand = rng.nextInt(base * 2, base * 12 + 5)
                    if (cand % base != 0) distractors += cand
                }
                MathQuestion(
                    id = id,
                    categoryId = "factors_primes",
                    level = 1,
                    relativeScale = if (base in listOf(3, 4, 11)) 0.35 else 0.52,
                    prompt = "Which of these numbers is a multiple of $base?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct.toString(),
                    choices = (distractors + correct).shuffled(rng).map { it.toString() },
                    explanation = "$correct is in the ${base}× table ($base × ${correct / base} = $correct)."
                )
            }
            2 -> {
                val targets = listOf(
                    12, 14, 15, 16, 18, 20, 21, 24, 27, 28, 30,
                    32, 35, 36, 40, 42, 45, 48, 50, 54, 56, 60
                )
                val n = targets[rng.nextInt(targets.size)]
                val factors = (2 until n).filter { n % it == 0 }
                val askNotFactor = targetScale >= 0.65 && factors.size >= 3 && rng.nextFloat() < 0.35f
                if (askNotFactor) {
                    val pickedFactors = factors.shuffled(rng).take(3)
                    val nonFactors = (3..15).filter { n % it != 0 && it < n }
                    val correct = nonFactors[rng.nextInt(nonFactors.size)]
                    MathQuestion(
                        id = id,
                        categoryId = "factors_primes",
                        level = 2,
                        relativeScale = 0.68,
                        prompt = "Which number is NOT a factor of $n?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct.toString(),
                        choices = (pickedFactors + correct).shuffled(rng).map { it.toString() },
                        explanation = "$correct does not divide $n evenly (there is a remainder)."
                    )
                } else {
                    val correct = factors[rng.nextInt(factors.size)]
                    val nonFactors = (2..18).filter { n % it != 0 && it < n }.shuffled(rng).take(3)
                    MathQuestion(
                        id = id,
                        categoryId = "factors_primes",
                        level = 2,
                        relativeScale = 0.50,
                        prompt = "Which number is a factor of $n?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct.toString(),
                        choices = (nonFactors + correct).shuffled(rng).map { it.toString() },
                        explanation = "$correct divides $n exactly with no remainder ($correct × ${n / correct} = $n)."
                    )
                }
            }
            3 -> {
                val coprimePairs = listOf(
                    2 to 3, 2 to 5, 3 to 4, 3 to 5, 4 to 5, 2 to 7, 3 to 7, 5 to 6
                )
                val hcfRange = if (targetScale < 0.48) (2..8) else (3..15)
                var a = 12
                var b = 18
                var hcf = 6
                repeat(20) {
                    val candHcf = rng.nextInt(hcfRange.first, hcfRange.last + 1)
                    val (m1, m2) = coprimePairs[rng.nextInt(coprimePairs.size)]
                    val ca = candHcf * m1
                    val cb = candHcf * m2
                    if (cb <= 96) {
                        a = ca
                        b = cb
                        hcf = candHcf
                        return@repeat
                    }
                }
                MathQuestion(
                    id = id,
                    categoryId = "factors_primes",
                    level = 3,
                    relativeScale = (0.55 + hcf * 0.025).coerceAtMost(0.88),
                    prompt = "What is the Highest Common Factor (HCF) of $a and $b?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = hcf.toString(),
                    explanation = "$hcf is the biggest number that divides both $a and $b ($hcf × ${a / hcf} = $a, $hcf × ${b / hcf} = $b)."
                )
            }
            4 -> {
                val easyPairs = listOf(
                    3 to 4, 4 to 6, 3 to 5, 4 to 5, 2 to 7, 3 to 7, 5 to 6, 4 to 10, 6 to 9, 6 to 8
                )
                val harderPairs = listOf(
                    3 to 8, 4 to 7, 4 to 9, 5 to 7, 5 to 8, 5 to 9, 6 to 7, 6 to 10,
                    6 to 15, 8 to 10, 8 to 12, 9 to 12, 9 to 15, 10 to 12, 12 to 15, 4 to 14
                )
                val pool = if (targetScale < 0.48) easyPairs else easyPairs + harderPairs
                val (a, b) = pool[rng.nextInt(pool.size)]
                val lcm = (a * b) / gcd(a, b)
                MathQuestion(
                    id = id,
                    categoryId = "factors_primes",
                    level = 4,
                    relativeScale = (0.55 + lcm * 0.006).coerceAtMost(0.90),
                    prompt = "What is the Lowest Common Multiple (LCM) of $a and $b?",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = lcm.toString(),
                    explanation = "$lcm is the smallest number in both the ${a}× and ${b}× tables."
                )
            }
            else -> {
                val easyPrimes = listOf(2, 3, 5, 7, 11, 13, 17, 19, 23, 29)
                val hardPrimes = listOf(31, 37, 41, 43, 47, 53, 59, 61, 67, 71, 73, 79, 83, 89, 97)
                val easyComposites = listOf(9, 15, 21, 25, 27, 33, 35, 39, 45, 49)
                val hardComposites = listOf(51, 55, 57, 63, 65, 69, 75, 77, 81, 85, 87, 91, 93, 95)

                val primePool = if (targetScale < 0.45) easyPrimes else easyPrimes + hardPrimes
                val compPool = if (targetScale < 0.45) easyComposites else easyComposites + hardComposites

                val roll = rng.nextInt(10)
                when {
                    roll < 4 -> {
                        // UK Y5 Prime Factors!
                        val factorComposites = listOf(
                            14 to listOf(2, 7), 15 to listOf(3, 5), 18 to listOf(2, 3),
                            21 to listOf(3, 7), 22 to listOf(2, 11), 26 to listOf(2, 13),
                            28 to listOf(2, 7), 30 to listOf(2, 3, 5), 33 to listOf(3, 11),
                            34 to listOf(2, 17), 35 to listOf(5, 7), 39 to listOf(3, 13),
                            42 to listOf(2, 3, 7), 44 to listOf(2, 11), 45 to listOf(3, 5),
                            50 to listOf(2, 5), 55 to listOf(5, 11), 60 to listOf(2, 3, 5),
                            66 to listOf(2, 3, 11), 70 to listOf(2, 5, 7)
                        )
                        val (targetN, primeFactors) = factorComposites[rng.nextInt(factorComposites.size)]
                        val correct = primeFactors[rng.nextInt(primeFactors.size)]
                        val allCandidateDistractors = (listOf(4, 6, 8, 9, 10, 12, 14, 15) + easyPrimes)
                            .filter { it !in primeFactors && it < targetN }
                            .distinct()
                            .shuffled(rng)
                            .take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "factors_primes",
                            level = 5,
                            relativeScale = 0.84,
                            prompt = "Which of these is a PRIME FACTOR of $targetN?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct.toString(),
                            choices = (allCandidateDistractors + correct).shuffled(rng).map { it.toString() },
                            explanation = "$correct is both a prime number and divides $targetN evenly ($correct × ${targetN / correct} = $targetN)."
                        )
                    }
                    roll < 7 -> {
                        val correct = primePool[rng.nextInt(primePool.size)]
                        val distractors = compPool.shuffled(rng).take(3)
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
                    else -> {
                        val correct = compPool[rng.nextInt(compPool.size)]
                        val distractors = primePool.shuffled(rng).take(3)
                        val factor = (2..correct / 2).first { correct % it == 0 }
                        MathQuestion(
                            id = id,
                            categoryId = "factors_primes",
                            level = 5,
                            relativeScale = 0.86,
                            prompt = "Which of these is NOT a prime number?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct.toString(),
                            choices = (distractors + correct).shuffled(rng).map { it.toString() },
                            explanation = "$correct is composite because $factor × ${correct / factor} = $correct."
                        )
                    }
                }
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
                val mode = when {
                    targetScale < 0.38 -> 0
                    targetScale < 0.68 -> 1
                    else -> 2
                }
                when (mode) {
                    0 -> {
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
                    }
                    1 -> {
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
                    else -> {
                        // UK Y5/Y6 decimals × 1,000
                        val thousandths = rng.nextInt(115, 3495).let { if (it % 10 == 0) it + 5 else it }
                        val decStr = "${thousandths / 1000}.${(thousandths % 1000).toString().padStart(3, '0').trimEnd('0')}"
                        MathQuestion(
                            id = id,
                            categoryId = "powers_of_ten",
                            level = 4,
                            relativeScale = 0.88,
                            prompt = "Multiply the decimal by 1,000",
                            expression = "$decStr × 1000 = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = thousandths.toString(),
                            explanation = "Shifting $decStr three places left gives $thousandths."
                        )
                    }
                }
            }
            else -> {
                val mode = when {
                    targetScale < 0.35 -> 0
                    targetScale < 0.62 -> if (rng.nextBoolean()) 0 else 1
                    else -> rng.nextInt(1, 5)
                }
                when (mode) {
                    0 -> {
                        val n = rng.nextInt(12, 98).let { if (it % 10 == 0) it + 4 else it }
                        val ans = "${n / 10}.${n % 10}"
                        MathQuestion(
                            id = id,
                            categoryId = "powers_of_ten",
                            level = 5,
                            relativeScale = 0.72,
                            prompt = "Divide by 10 (use a decimal point)",
                            expression = "$n ÷ 10 = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans,
                            allowDecimal = true,
                            explanation = "$n ÷ 10 shifts digits 1 place right to make $ans."
                        )
                    }
                    1 -> {
                        val n = rng.nextInt(11, 99).let { if (it % 10 == 0) it + 7 else it }
                        val ans = "0.${n.toString().padStart(2, '0')}"
                        MathQuestion(
                            id = id,
                            categoryId = "powers_of_ten",
                            level = 5,
                            relativeScale = 0.84,
                            prompt = "Divide by 100 (use a decimal point)",
                            expression = "$n ÷ 100 = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans,
                            allowDecimal = true,
                            explanation = "$n ÷ 100 shifts digits 2 places right to make $ans."
                        )
                    }
                    2 -> {
                        val n = rng.nextInt(112, 899).let { if (it % 10 == 0) it + 3 else it }
                        val ans = "${n / 100}.${(n % 100).toString().padStart(2, '0')}"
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
                    3 -> {
                        val tenths = rng.nextInt(12, 98).let { if (it % 10 == 0) it + 6 else it }
                        val decStr = "${tenths / 10}.${tenths % 10}"
                        val ans = "0.$tenths"
                        MathQuestion(
                            id = id,
                            categoryId = "powers_of_ten",
                            level = 5,
                            relativeScale = 0.90,
                            prompt = "Divide the decimal by 10",
                            expression = "$decStr ÷ 10 = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans,
                            allowDecimal = true,
                            explanation = "Shifting $decStr one place right gives $ans."
                        )
                    }
                    else -> {
                        // UK Y5/Y6 divide by 1,000 giving clean decimals
                        val n = rng.nextInt(12, 985).let { if (it % 10 == 0) it + 5 else it }
                        val fracStr = n.toString().padStart(3, '0').trimEnd('0')
                        val ans = "0.$fracStr"
                        MathQuestion(
                            id = id,
                            categoryId = "powers_of_ten",
                            level = 5,
                            relativeScale = 0.94,
                            prompt = "Divide by 1,000 (use a decimal point)",
                            expression = "$n ÷ 1000 = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans,
                            allowDecimal = true,
                            explanation = "$n ÷ 1,000 shifts digits 3 places right to make $ans."
                        )
                    }
                }
            }
        }
    }

    private fun gcd(a: Int, b: Int): Int {
        var x = a
        var y = b
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x
    }

    private fun ordinal(day: Int): String = when {
        day in 11..13 -> "${day}th"
        day % 10 == 1 -> "${day}st"
        day % 10 == 2 -> "${day}nd"
        day % 10 == 3 -> "${day}rd"
        else -> "${day}th"
    }
}
