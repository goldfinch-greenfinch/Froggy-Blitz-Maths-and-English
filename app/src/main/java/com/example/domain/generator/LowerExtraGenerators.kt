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
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val idx = rng.nextInt(days.size)
                when (tier) {
                    0 -> {
                        val correct = days[(idx + 1) % 7]
                        val distractors = days.filter { it != correct }.shuffled(rng).take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 1,
                            relativeScale = DifficultyPhasing.calibratedScale(0.18 + (if (idx == 6) 0.10 else 0.0), targetScale),
                            prompt = "Days of the week",
                            focusText = "Which day comes right AFTER ${days[idx]}?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "$correct comes right after ${days[idx]}."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val nextTwo = days[(idx + 2) % 7]
                            val correct = days[(idx + 1) % 7]
                            val distractors = days.filter { it != correct }.shuffled(rng).take(3)
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.48, targetScale),
                                prompt = "Days of the week",
                                focusText = "Which day sits right between ${days[idx]} and $nextTwo?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = (distractors + correct).shuffled(rng),
                                explanation = "${days[idx]}, $correct, $nextTwo."
                            )
                        } else {
                            val correct = days[(idx + 6) % 7]
                            val distractors = days.filter { it != correct }.shuffled(rng).take(3)
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Days of the week",
                                focusText = "Which day comes just BEFORE ${days[idx]}?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = (distractors + correct).shuffled(rng),
                                explanation = "$correct comes just before ${days[idx]}."
                            )
                        }
                    }
                    else -> {
                        val jump = if (rng.nextBoolean()) 2 else 3
                        val correct = days[(idx + jump) % 7]
                        val distractors = days.filter { it != correct }.shuffled(rng).take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 1,
                            relativeScale = DifficultyPhasing.calibratedScale(0.76 + (jump - 2) * 0.12, targetScale),
                            prompt = "Days of the week",
                            focusText = "Today is ${days[idx]}. What day will it be in $jump days' time?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = "$jump days after ${days[idx]} is $correct."
                        )
                    }
                }
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        when (rng.nextInt(3)) {
                            0 -> {
                                // Core calendar facts
                                when (rng.nextInt(3)) {
                                    0 -> MathQuestion(
                                        id = id,
                                        categoryId = "calendar_dates",
                                        level = 2,
                                        relativeScale = DifficultyPhasing.calibratedScale(0.16, targetScale),
                                        prompt = "Calendar facts",
                                        focusText = "How many days are there in 1 full week?",
                                        inputMode = InputMode.NUMBER_PAD,
                                        correctAnswer = "7",
                                        unitSuffix = "days",
                                        explanation = "Every week has 7 days (Monday to Sunday)."
                                    )
                                    1 -> MathQuestion(
                                        id = id,
                                        categoryId = "calendar_dates",
                                        level = 2,
                                        relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                                        prompt = "Calendar facts",
                                        focusText = "How many months are there in 1 year?",
                                        inputMode = InputMode.NUMBER_PAD,
                                        correctAnswer = "12",
                                        unitSuffix = "months",
                                        explanation = "There are 12 months in a year, from January to December."
                                    )
                                    else -> MathQuestion(
                                        id = id,
                                        categoryId = "calendar_dates",
                                        level = 2,
                                        relativeScale = DifficultyPhasing.calibratedScale(0.18, targetScale),
                                        prompt = "Calendar facts",
                                        focusText = "How many seasons are there in 1 year?",
                                        inputMode = InputMode.NUMBER_PAD,
                                        correctAnswer = "4",
                                        unitSuffix = "seasons",
                                        explanation = "There are 4 seasons: Spring, Summer, Autumn, and Winter."
                                    )
                                }
                            }
                            1 -> {
                                val sIdx = rng.nextInt(seasons.size)
                                val correct = seasons[(sIdx + 1) % 4]
                                MathQuestion(
                                    id = id,
                                    categoryId = "calendar_dates",
                                    level = 2,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                                    prompt = "Months and seasons",
                                    focusText = "Which season comes right AFTER ${seasons[sIdx]}?",
                                    inputMode = InputMode.MULTIPLE_CHOICE,
                                    correctAnswer = correct,
                                    choices = seasons.shuffled(rng),
                                    explanation = "The UK seasons go Spring → Summer → Autumn → Winter, so $correct comes after ${seasons[sIdx]}."
                                )
                            }
                            else -> {
                                val idx = rng.nextInt(0, 10)
                                val correct = months[idx + 1].first
                                val distractors = months.map { it.first }.filter { it != correct }.shuffled(rng).take(3)
                                MathQuestion(
                                    id = id,
                                    categoryId = "calendar_dates",
                                    level = 2,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.28, targetScale),
                                    prompt = "Months and seasons",
                                    focusText = "Which month comes right AFTER ${months[idx].first}?",
                                    inputMode = InputMode.MULTIPLE_CHOICE,
                                    correctAnswer = correct,
                                    choices = (distractors + correct).shuffled(rng),
                                    explanation = "$correct follows ${months[idx].first}."
                                )
                            }
                        }
                    }
                    1 -> {
                        if (rng.nextInt(100) < 55) {
                            val monthName = months[rng.nextInt(months.size)].first
                            val correct = monthSeasons.getValue(monthName)
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                prompt = "Months and seasons",
                                focusText = "Which UK season is $monthName in?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = seasons.shuffled(rng),
                                explanation = "In the UK, $monthName is in $correct."
                            )
                        } else {
                            val idx = rng.nextInt(months.size)
                            val askBefore = rng.nextBoolean()
                            val targetIdx = if (askBefore) (idx + 11) % 12 else (idx + 1) % 12
                            val correct = months[targetIdx].first
                            val distractors = months.map { it.first }.filter { it != correct }.shuffled(rng).take(3)
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 2,
                                relativeScale = DifficultyPhasing.calibratedScale(if (askBefore) 0.58 else 0.46, targetScale),
                                prompt = "Months and seasons",
                                focusText = if (askBefore) "Which month comes just BEFORE ${months[idx].first}?"
                                else "Which month comes right AFTER ${months[idx].first}?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct,
                                choices = (distractors + correct).shuffled(rng),
                                explanation = if (askBefore) "$correct comes before ${months[idx].first}."
                                else "$correct follows ${months[idx].first}."
                            )
                        }
                    }
                    else -> {
                        when (rng.nextInt(3)) {
                            0 -> {
                                val trickyMonths = listOf("March", "May", "September", "November", "February", "December")
                                val monthName = trickyMonths[rng.nextInt(trickyMonths.size)]
                                val correct = monthSeasons.getValue(monthName)
                                MathQuestion(
                                    id = id,
                                    categoryId = "calendar_dates",
                                    level = 2,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.78, targetScale),
                                    prompt = "Months and seasons",
                                    focusText = "Which UK season is $monthName in?",
                                    inputMode = InputMode.MULTIPLE_CHOICE,
                                    correctAnswer = correct,
                                    choices = seasons.shuffled(rng),
                                    explanation = "In the UK, $monthName is in $correct."
                                )
                            }
                            1 -> {
                                val sIdx = rng.nextInt(seasons.size)
                                val correct = seasons[(sIdx + 3) % 4]
                                MathQuestion(
                                    id = id,
                                    categoryId = "calendar_dates",
                                    level = 2,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.74, targetScale),
                                    prompt = "Months and seasons",
                                    focusText = "Which season comes just BEFORE ${seasons[sIdx]}?",
                                    inputMode = InputMode.MULTIPLE_CHOICE,
                                    correctAnswer = correct,
                                    choices = seasons.shuffled(rng),
                                    explanation = "The UK seasons go Spring → Summer → Autumn → Winter, so $correct comes before ${seasons[sIdx]}."
                                )
                            }
                            else -> {
                                val idx = rng.nextInt(months.size)
                                val correct = months[(idx + 11) % 12].first
                                val distractors = months.map { it.first }.filter { it != correct }.shuffled(rng).take(3)
                                MathQuestion(
                                    id = id,
                                    categoryId = "calendar_dates",
                                    level = 2,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                    prompt = "Months and seasons",
                                    focusText = "Which month comes just BEFORE ${months[idx].first}?",
                                    inputMode = InputMode.MULTIPLE_CHOICE,
                                    correctAnswer = correct,
                                    choices = (distractors + correct).shuffled(rng),
                                    explanation = "$correct comes just before ${months[idx].first}."
                                )
                            }
                        }
                    }
                }
            }
            3 -> {
                val month = months[rng.nextInt(months.size)]
                val startDow = rng.nextInt(7)
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val targetDay = DifficultyPhasing.phasedInt(1, 20, targetScale, rng)
                        val dowIdx = (startDow + targetDay - 1) % 7
                        val correct = days[dowIdx]
                        val distractors = days.filter { it != correct }.shuffled(rng).take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "calendar_dates",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Read the calendar",
                            focusText = "What day of the week is the ${ordinal(targetDay)}?",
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
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Read the calendar",
                            focusText = "What date is exactly 1 week AFTER the ${ordinal(targetDay)}?",
                            visual = QuestionVisual.CalendarDiagram(month.first, startDow, month.second, targetDay),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Adding 1 week (7 days) to $targetDay gives the ${ordinal(ans)}."
                        )
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val targetDay = rng.nextInt(8, month.second + 1)
                            val ans = targetDay - 7
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 3,
                                relativeScale = DifficultyPhasing.calibratedScale(0.80, targetScale),
                                prompt = "Read the calendar",
                                focusText = "What date was exactly 1 week BEFORE the ${ordinal(targetDay)}?",
                                visual = QuestionVisual.CalendarDiagram(month.first, startDow, month.second, targetDay),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "Subtracting 1 week (7 days) from $targetDay gives the ${ordinal(ans)}."
                            )
                        } else {
                            val targetDay = rng.nextInt(1, month.second - 13)
                            val ans = targetDay + 14
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 3,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Read the calendar",
                                focusText = "What date is exactly 2 weeks AFTER the ${ordinal(targetDay)}?",
                                visual = QuestionVisual.CalendarDiagram(month.first, startDow, month.second, targetDay),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "Adding 2 weeks (14 days) to $targetDay gives the ${ordinal(ans)}."
                            )
                        }
                    }
                }
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        if (rng.nextInt(5) == 0) {
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                                prompt = "Days in months and years",
                                focusText = "How many days are in a normal (non-leap) year?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = "365",
                                choices = listOf("360", "364", "365", "366"),
                                explanation = "A normal year has 365 days."
                            )
                        } else {
                            val month = months[rng.nextInt(months.size)]
                            val monthQuestion = if (month.first == "February") {
                                "How many days are there in February (in a normal non-leap year)?"
                            } else {
                                "How many days are there in ${month.first}?"
                            }
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.22 + if (month.second == 30) 0.10 else 0.0, targetScale),
                                prompt = "Days in months and years",
                                focusText = monthQuestion,
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = month.second.toString(),
                                choices = listOf("28", "29", "30", "31"),
                                explanation = if (month.first == "February") "February has 28 days in a normal year (and 29 in a leap year)." else "${month.first} has ${month.second} days."
                            )
                        }
                    }
                    1 -> {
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
                            relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                            prompt = "Days in months and years",
                            focusText = if (askThirty) "Which of these months has exactly 30 days?"
                            else "Which of these months has 31 days?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct,
                            choices = (distractors + correct).shuffled(rng),
                            explanation = if (askThirty) "30 days hath September, April, June, and November — so $correct has 30 days."
                            else "$correct has 31 days."
                        )
                    }
                    else -> {
                        when (rng.nextInt(3)) {
                            0 -> MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                prompt = "Days in months and years",
                                focusText = "How many days does February have in a LEAP year?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = "29",
                                choices = listOf("28", "29", "30", "31"),
                                explanation = "February has 29 days in a leap year."
                            )
                            1 -> MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Days in months and years",
                                focusText = "How many days are in a LEAP year?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = "366",
                                choices = listOf("360", "364", "365", "366"),
                                explanation = "A leap year has an extra day in February, making 366 days."
                            )
                            else -> {
                                val thirtyMonths = months.filter { it.second == 30 }.map { it.first }
                                val correct = thirtyMonths[rng.nextInt(thirtyMonths.size)]
                                val distractors = months.filter { it.second != 30 }.map { it.first }.shuffled(rng).take(3)
                                MathQuestion(
                                    id = id,
                                    categoryId = "calendar_dates",
                                    level = 4,
                                    relativeScale = DifficultyPhasing.calibratedScale(0.78, targetScale),
                                    prompt = "Days in months and years",
                                    focusText = "Which of these months has exactly 30 days?",
                                    inputMode = InputMode.MULTIPLE_CHOICE,
                                    correctAnswer = correct,
                                    choices = (distractors + correct).shuffled(rng),
                                    explanation = "30 days hath September, April, June, and November — so $correct has 30 days."
                                )
                            }
                        }
                    }
                }
            }
            else -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val weeks = DifficultyPhasing.phasedInt(2, 6, targetScale, rng)
                        if (rng.nextBoolean()) {
                            val ans = weeks * 7
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.18 + (weeks - 2) * 0.04, targetScale),
                                prompt = "Convert between weeks and days",
                                focusText = "How many days are there in $weeks weeks?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                unitSuffix = "days",
                                explanation = "$weeks × 7 days = $ans days."
                            )
                        } else {
                            val totalDays = weeks * 7
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.24 + (weeks - 2) * 0.04, targetScale),
                                prompt = "Convert between weeks and days",
                                focusText = "How many full weeks is $totalDays days?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = weeks.toString(),
                                unitSuffix = "weeks",
                                explanation = "$totalDays ÷ 7 = $weeks weeks."
                            )
                        }
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val weeks = rng.nextInt(5, 11)
                            val totalDays = weeks * 7
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                prompt = "Convert between weeks and days",
                                focusText = "How many full weeks is $totalDays days?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = weeks.toString(),
                                unitSuffix = "weeks",
                                explanation = "$totalDays ÷ 7 = $weeks weeks."
                            )
                        } else {
                            val longMonths = months.filter { it.second >= 30 }
                            val month = longMonths[rng.nextInt(longMonths.size)]
                            val startDay = rng.nextInt(2, 16)
                            val gap = rng.nextInt(6, 15)
                            val endDay = startDay + gap
                            val events = listOf("A holiday", "A school camp", "A book festival", "A frog-watching trip")
                            val event = events[rng.nextInt(events.size)]
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Work out the number of days",
                                focusText = "$event starts on ${ordinal(startDay)} ${month.first} and ends on ${ordinal(endDay)} ${month.first}. How many days later is that?",
                                visual = QuestionVisual.CalendarDiagram(month.first, rng.nextInt(7), month.second, startDay, highlightEndDay = endDay),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = gap.toString(),
                                unitSuffix = "days",
                                explanation = "$endDay − $startDay = $gap days."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextInt(3) < 2) {
                            val weeks = rng.nextInt(3, 10)
                            val extraDays = rng.nextInt(1, 7)
                            val ans = weeks * 7 + extraDays
                            val dayWord = if (extraDays == 1) "day" else "days"
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                prompt = "Convert between weeks and days",
                                focusText = "How many days altogether in $weeks weeks and $extraDays $dayWord?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                unitSuffix = "days",
                                explanation = "$weeks × 7 = ${weeks * 7}, plus $extraDays = $ans days."
                            )
                        } else {
                            val weeks = rng.nextInt(8, 13)
                            val ans = weeks * 7
                            MathQuestion(
                                id = id,
                                categoryId = "calendar_dates",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.78, targetScale),
                                prompt = "Convert between weeks and days",
                                focusText = "How many days are there in $weeks weeks?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                unitSuffix = "days",
                                explanation = "$weeks × 7 days = $ans days."
                            )
                        }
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
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val maxMl = when (tier) {
                    0 -> listOf(400, 500)[rng.nextInt(2)]
                    1 -> listOf(600, 800)[rng.nextInt(2)]
                    else -> listOf(800, 1000)[rng.nextInt(2)]
                }
                val maxSteps = maxMl / 100
                val ml = DifficultyPhasing.phasedInt(1, maxSteps, targetScale, rng) * 100
                val prompts = listOf(
                    "How much water is in the measuring jug?",
                    "How many millilitres of liquid are in this jug?",
                    "Read the volume shown on the measuring jug."
                )
                val fraction = (tier * 0.35 + (ml.toDouble() / 1000.0) * 0.25).coerceIn(0.10, 0.95)
                MathQuestion(
                    id = id,
                    categoryId = "capacity_jugs",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = prompts[rng.nextInt(prompts.size)],
                    visual = QuestionVisual.BeakerDiagram(maxMl = maxMl, stepMl = 100, filledMl = ml, minorStepMl = 100),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ml.toString(),
                    unitSuffix = "ml",
                    explanation = "The water level lines up with $ml ml."
                )
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val maxMl = when (tier) {
                    0 -> listOf(300, 400)[rng.nextInt(2)]
                    1 -> listOf(400, 500)[rng.nextInt(2)]
                    else -> listOf(600, 700, 800)[rng.nextInt(3)]
                }
                val maxTicks = maxMl / 50
                val ticks = when (tier) {
                    0 -> rng.nextInt(1, maxTicks)
                    else -> {
                        val oddTicks = (1..maxTicks).filter { it % 2 == 1 }
                        oddTicks[rng.nextInt(oddTicks.size)]
                    }
                }
                val ml = ticks * 50
                val fraction = when (tier) {
                    0 -> if (ml % 100 == 0) 0.16 else 0.30
                    1 -> 0.56
                    else -> 0.84
                }
                MathQuestion(
                    id = id,
                    categoryId = "capacity_jugs",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Each unlabelled mark is halfway between 100s (50 ml). How much liquid is in the jug?",
                    visual = QuestionVisual.BeakerDiagram(maxMl = maxMl, stepMl = 100, filledMl = ml, minorStepMl = 50),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ml.toString(),
                    unitSuffix = "ml",
                    explanation = "Halfway marks go up in 50 ml steps, so the liquid reaches $ml ml."
                )
            }
            3 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val maxMl = when (tier) {
                    0 -> listOf(200, 300)[rng.nextInt(2)]
                    1 -> listOf(300, 400)[rng.nextInt(2)]
                    else -> listOf(400, 500)[rng.nextInt(2)]
                }
                val maxTicks = maxMl / 25
                val ticks = when (tier) {
                    0 -> {
                        val easyTicks = (1 until maxTicks).filter { it % 2 == 0 || it <= 3 }
                        easyTicks[rng.nextInt(easyTicks.size)]
                    }
                    1 -> {
                        val quarterTicks = (1 until maxTicks).filter { it % 4 != 0 }
                        quarterTicks[rng.nextInt(quarterTicks.size)]
                    }
                    else -> {
                        val oddQuarterTicks = (3 until maxTicks).filter { it % 2 == 1 }
                        oddQuarterTicks[rng.nextInt(oddQuarterTicks.size)]
                    }
                }
                val ml = ticks * 25
                val fraction = when {
                    tier == 0 && ml % 50 == 0 -> 0.22
                    tier == 0 -> 0.34
                    tier == 1 -> 0.58
                    else -> 0.86
                }
                MathQuestion(
                    id = id,
                    categoryId = "capacity_jugs",
                    level = 3,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "What volume (in ml) is shown in this jug?",
                    visual = QuestionVisual.BeakerDiagram(maxMl = maxMl, stepMl = 100, filledMl = ml, minorStepMl = 25),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ml.toString(),
                    unitSuffix = "ml",
                    explanation = "Each small tick is 25 ml (4 steps per 100 ml), so the jug holds $ml ml."
                )
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val toMl = rng.nextBoolean()
                when (tier) {
                    0 -> {
                        val litres = rng.nextInt(1, 10)
                        val ml = litres * 1000
                        val unitWord = if (litres == 1) "litre" else "litres"
                        if (toMl) {
                            MathQuestion(
                                id = id,
                                categoryId = "capacity_jugs",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                                prompt = "Convert litres to millilitres",
                                expression = "$litres $unitWord = ? ml",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ml.toString(),
                                unitSuffix = "ml",
                                explanation = "1 litre = 1,000 ml, so $litres $unitWord = $ml ml."
                            )
                        } else {
                            MathQuestion(
                                id = id,
                                categoryId = "capacity_jugs",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.26, targetScale),
                                prompt = "Convert millilitres to litres",
                                expression = "$ml ml = ? litres",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = litres.toString(),
                                unitSuffix = "L",
                                explanation = "Divide by 1,000: $ml ml = $litres $unitWord."
                            )
                        }
                    }
                    1 -> {
                        val halfPairs = listOf(
                            "0.5" to 500, "1.5" to 1500, "2.5" to 2500, "3.5" to 3500,
                            "4.5" to 4500, "5.5" to 5500, "6.5" to 6500
                        )
                        val (lStr, ml) = halfPairs[rng.nextInt(halfPairs.size)]
                        if (toMl) {
                            MathQuestion(
                                id = id,
                                categoryId = "capacity_jugs",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                prompt = "Convert litres to millilitres",
                                expression = "$lStr litres = ? ml",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ml.toString(),
                                unitSuffix = "ml",
                                explanation = "1 litre = 1,000 ml, so $lStr litres = $ml ml."
                            )
                        } else {
                            MathQuestion(
                                id = id,
                                categoryId = "capacity_jugs",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.58, targetScale),
                                prompt = "Convert millilitres to litres (use a decimal point)",
                                expression = "$ml ml = ? litres",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = lStr,
                                allowDecimal = true,
                                unitSuffix = "L",
                                explanation = "$ml ÷ 1,000 = $lStr litres."
                            )
                        }
                    }
                    else -> {
                        val trickyPairs = listOf(
                            "0.25" to 250, "0.75" to 750, "1.25" to 1250, "1.75" to 1750,
                            "2.25" to 2250, "0.2" to 200, "0.4" to 400, "0.6" to 600,
                            "0.8" to 800, "1.2" to 1200, "1.8" to 1800, "2.4" to 2400
                        )
                        val (lStr, ml) = trickyPairs[rng.nextInt(trickyPairs.size)]
                        if (toMl) {
                            MathQuestion(
                                id = id,
                                categoryId = "capacity_jugs",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.80, targetScale),
                                prompt = "Convert litres to millilitres",
                                expression = "$lStr litres = ? ml",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ml.toString(),
                                unitSuffix = "ml",
                                explanation = "1 litre = 1,000 ml, so $lStr litres = $ml ml."
                            )
                        } else {
                            MathQuestion(
                                id = id,
                                categoryId = "capacity_jugs",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Convert millilitres to litres (use a decimal point)",
                                expression = "$ml ml = ? litres",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = lStr,
                                allowDecimal = true,
                                unitSuffix = "L",
                                explanation = "$ml ÷ 1,000 = $lStr litres."
                            )
                        }
                    }
                }
            }
            else -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val drinks = listOf("apple juice", "lemonade", "water", "orange squash")
                val drink = drinks[rng.nextInt(drinks.size)]
                when (tier) {
                    0 -> {
                        if (rng.nextBoolean()) {
                            val startMl = rng.nextInt(2, 6) * 100
                            val addMl = rng.nextInt(1, (1000 - startMl) / 100 + 1) * 100
                            val total = startMl + addMl
                            MathQuestion(
                                id = id,
                                categoryId = "capacity_jugs",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                                prompt = "Solve the capacity problem",
                                focusText = "The jug has $startMl ml of $drink. You pour in $addMl ml more. How much now?",
                                visual = QuestionVisual.BeakerDiagram(maxMl = 1000, stepMl = 200, filledMl = startMl, minorStepMl = 50, deltaMl = addMl),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = total.toString(),
                                unitSuffix = "ml",
                                explanation = "$startMl ml + $addMl ml = $total ml."
                            )
                        } else {
                            val startMl = rng.nextInt(5, 10) * 100
                            val pourMl = rng.nextInt(1, startMl / 100) * 100
                            val left = startMl - pourMl
                            MathQuestion(
                                id = id,
                                categoryId = "capacity_jugs",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.28, targetScale),
                                prompt = "Solve the capacity problem",
                                focusText = "The jug holds $startMl ml of $drink. You pour out $pourMl ml into a glass. How much is left?",
                                visual = QuestionVisual.BeakerDiagram(maxMl = 1000, stepMl = 200, filledMl = startMl, minorStepMl = 50, deltaMl = -pourMl),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = left.toString(),
                                unitSuffix = "ml",
                                explanation = "$startMl ml − $pourMl ml = $left ml remaining."
                            )
                        }
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val startMl = rng.nextInt(10, 20) * 50
                            val maxPourSteps = (startMl - 100) / 50
                            val pourMl = rng.nextInt(3, maxPourSteps + 1) * 50
                            val left = startMl - pourMl
                            MathQuestion(
                                id = id,
                                categoryId = "capacity_jugs",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Solve the capacity problem",
                                focusText = "The jug holds $startMl ml of $drink. You pour out $pourMl ml into a glass. How much is left?",
                                visual = QuestionVisual.BeakerDiagram(maxMl = 1000, stepMl = 200, filledMl = startMl, minorStepMl = 50, deltaMl = -pourMl),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = left.toString(),
                                unitSuffix = "ml",
                                explanation = "$startMl ml − $pourMl ml = $left ml remaining."
                            )
                        } else {
                            val startMl = rng.nextInt(3, 19) * 50
                            val needed = 1000 - startMl
                            MathQuestion(
                                id = id,
                                categoryId = "capacity_jugs",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.60, targetScale),
                                prompt = "Solve the capacity problem",
                                focusText = "This 1-litre jug holds $startMl ml of $drink. How many more ml are needed to fill it to 1 litre?",
                                visual = QuestionVisual.BeakerDiagram(maxMl = 1000, stepMl = 200, filledMl = startMl, minorStepMl = 50),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = needed.toString(),
                                unitSuffix = "ml",
                                explanation = "1 litre = 1,000 ml. 1,000 ml − $startMl ml = $needed ml."
                            )
                        }
                    }
                    else -> {
                        val options = listOf(
                            Triple(2, 150, 300), Triple(2, 250, 500), Triple(2, 350, 700), Triple(2, 450, 900),
                            Triple(3, 150, 450), Triple(3, 200, 600), Triple(3, 250, 750), Triple(3, 300, 900),
                            Triple(4, 150, 600), Triple(4, 200, 800), Triple(4, 250, 1000),
                            Triple(5, 100, 500), Triple(5, 150, 750), Triple(5, 200, 1000)
                        )
                        val pick = DifficultyPhasing.pickOrdered(options, targetScale, rng)
                        val (cups, perCup, totalMl) = pick.value
                        MathQuestion(
                            id = id,
                            categoryId = "capacity_jugs",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                            prompt = "Solve the capacity problem",
                            focusText = "$totalMl ml of $drink is shared equally into $cups glasses. How many ml go in each glass?",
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
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val easyTurns = listOf(
                    Triple(90, "Quarter turn", "A quarter turn is 1 of 4 equal turns (a right angle, 90°)."),
                    Triple(180, "Half turn", "A half turn turns you to face the opposite way (180°).")
                )
                val harderTurns = listOf(
                    Triple(270, "Three-quarter turn", "A three-quarter turn is 3 quarter turns (270°)."),
                    Triple(360, "Full turn", "A full turn brings you right back to the start (360°).")
                )
                val (deg, label, exp) = when (tier) {
                    0 -> easyTurns[rng.nextInt(easyTurns.size)]
                    1 -> (easyTurns + harderTurns)[rng.nextInt(4)]
                    else -> harderTurns[rng.nextInt(harderTurns.size)]
                }
                val startDeg = fourDirs[rng.nextInt(4)].first
                val cw = if (deg == 360 || tier == 0) true else rng.nextBoolean()
                val signedDeg = if (cw) deg else -deg
                val choices = listOf("Quarter turn", "Half turn", "Three-quarter turn", "Full turn")
                val fraction = when (tier) {
                    0 -> if (deg == 90) 0.18 else 0.28
                    1 -> 0.54
                    else -> if (cw) 0.78 else 0.88
                }
                MathQuestion(
                    id = id,
                    categoryId = "turns_compass",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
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
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val endDeg = (start.first + 90) % 360
                        val ans = fourDirs.first { it.first == endDeg }.second
                        MathQuestion(
                            id = id,
                            categoryId = "turns_compass",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Follow the compass turn",
                            focusText = "Start facing ${start.second}. Make a quarter turn clockwise. Which way do you face?",
                            visual = QuestionVisual.CompassDiagram(showEightPoints = false, startDirectionDeg = start.first, turnDeg = 90, showTurnArc = true),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = fourDirs.map { it.second },
                            explanation = "A quarter turn clockwise from ${start.second} faces $ans."
                        )
                    }
                    1 -> {
                        val endDeg = (start.first + 180) % 360
                        val ans = fourDirs.first { it.first == endDeg }.second
                        val askOpposite = rng.nextBoolean()
                        MathQuestion(
                            id = id,
                            categoryId = "turns_compass",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.50, targetScale),
                            prompt = "Follow the compass turn",
                            focusText = if (askOpposite) "Which compass point is directly OPPOSITE to ${start.second}?"
                            else "Start facing ${start.second}. Make a half turn. Which way do you face?",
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
                    else -> {
                        val endDeg = (start.first + 270) % 360
                        val ans = fourDirs.first { it.first == endDeg }.second
                        MathQuestion(
                            id = id,
                            categoryId = "turns_compass",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.82, targetScale),
                            prompt = "Follow the compass turn",
                            focusText = "Start facing ${start.second}. Make a quarter turn anticlockwise. Which way do you face?",
                            visual = QuestionVisual.CompassDiagram(showEightPoints = false, startDirectionDeg = start.first, turnDeg = -90, showTurnArc = true),
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = fourDirs.map { it.second },
                            explanation = "A quarter turn anticlockwise from ${start.second} faces $ans."
                        )
                    }
                }
            }
            3 -> {
                val start = fourDirs[rng.nextInt(4)]
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (steps, cw) = when (tier) {
                    0 -> listOf(1 to true, 2 to true)[rng.nextInt(2)]
                    1 -> listOf(1 to false, 2 to false, 3 to true)[rng.nextInt(3)]
                    else -> 3 to rng.nextBoolean()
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
                val fraction = when (tier) {
                    0 -> if (steps == 1) 0.20 else 0.30
                    1 -> 0.56
                    else -> if (cw) 0.80 else 0.90
                }
                MathQuestion(
                    id = id,
                    categoryId = "turns_compass",
                    level = 3,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Follow the compass turn",
                    focusText = "Start facing ${start.second}. Turn a $turnWord $dirWord. Where are you facing?",
                    visual = QuestionVisual.CompassDiagram(showEightPoints = false, startDirectionDeg = start.first, turnDeg = 0, showTurnArc = false),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = ans,
                    choices = fourDirs.map { it.second },
                    explanation = "Turning a $turnWord $dirWord from ${start.second} ends at $ans."
                )
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val start = eightDirs[rng.nextInt(8)]
                val cw = when (tier) {
                    0 -> true
                    1 -> rng.nextBoolean()
                    else -> rng.nextFloat() < 0.35f
                }
                val stepDeg = when (tier) {
                    0 -> listOf(45, 90)[rng.nextInt(2)]
                    1 -> listOf(45, 90, 135)[rng.nextInt(3)]
                    else -> listOf(90, 135, 180)[rng.nextInt(3)]
                }
                val showArc = tier == 0 || (tier == 1 && rng.nextBoolean())
                val delta = if (cw) stepDeg else -stepDeg
                val endDeg = ((start.first + delta) % 360 + 360) % 360
                val ans = eightDirs.first { it.first == endDeg }.second
                val distractors = eightDirs.map { it.second }.filter { it != ans }.shuffled(rng).take(3)
                val dirWord = if (cw) "clockwise" else "anticlockwise"
                val turnPhrase = if (stepDeg == 90) "90° (a right-angle turn)" else "${stepDeg}°"
                val fraction = when (tier) {
                    0 -> 0.24
                    1 -> 0.56
                    else -> 0.86
                }
                MathQuestion(
                    id = id,
                    categoryId = "turns_compass",
                    level = 4,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Follow the 8-point compass turn",
                    focusText = "Face ${start.second} and turn $turnPhrase $dirWord. Which point do you face?",
                    visual = QuestionVisual.CompassDiagram(
                        showEightPoints = true,
                        startDirectionDeg = start.first,
                        turnDeg = 0,
                        showTurnArc = false
                    ),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = ans,
                    choices = (distractors + ans).shuffled(rng),
                    explanation = "Each step on an 8-point compass is 45°. Turning ${stepDeg}° $dirWord from ${start.second} reaches $ans."
                )
            }
            else -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val startIdx = rng.nextInt(8)
                val stepCount = when (tier) {
                    0 -> rng.nextInt(1, 5) // 45..180
                    1 -> rng.nextInt(2, 7) // 90..270
                    else -> rng.nextInt(4, 8) // 180..315
                }
                val cw = when (tier) {
                    0 -> true
                    1 -> rng.nextBoolean()
                    else -> rng.nextFloat() < 0.35f
                }
                val deg = stepCount * 45
                val endIdx = if (cw) (startIdx + stepCount) % 8 else (startIdx + 8 - stepCount) % 8
                val startName = eightDirs[startIdx].second
                val endName = eightDirs[endIdx].second
                val dirWord = if (cw) "clockwise" else "anticlockwise"
                val signedDeg = if (cw) deg else -deg
                val fraction = ((stepCount - 1) / 6.0 * 0.65 + (if (cw) 0.0 else 0.20) + tier * 0.08).coerceIn(0.12, 0.96)
                MathQuestion(
                    id = id,
                    categoryId = "turns_compass",
                    level = 5,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Find the angle of turn on the compass",
                    focusText = "How many degrees $dirWord from $startName to $endName?",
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
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (step, offMultiple) = when (tier) {
                    0 -> listOf(10, 5)[rng.nextInt(2)] to false
                    1 -> listOf(2, 5, 10)[rng.nextInt(3)] to false
                    else -> listOf(2, 5, 10)[rng.nextInt(3)] to true
                }
                val start = if (offMultiple) {
                    var s = rng.nextInt(1, 20)
                    if (s % step == 0) s += 1
                    s
                } else {
                    DifficultyPhasing.phasedInt(1, 10, targetScale, rng) * step
                }
                val seq = (0..4).map { start + it * step }
                val ans = seq.last()
                val items = seq.dropLast(1).map { it.toString() } + "?"
                val fraction = when {
                    offMultiple -> 0.84
                    tier == 0 && step == 10 -> 0.16
                    tier == 0 -> 0.28
                    else -> 0.54
                }
                MathQuestion(
                    id = id,
                    categoryId = "number_sequences",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "What comes next in this pattern?",
                    visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "The pattern adds $step each time, so ${seq[3]} + $step = $ans."
                )
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val step = when (tier) {
                    0 -> listOf(10, 5)[rng.nextInt(2)]
                    1 -> listOf(2, 5, 10)[rng.nextInt(3)]
                    else -> listOf(3, 4)[rng.nextInt(2)]
                }
                val start = DifficultyPhasing.phasedInt(5, 14, targetScale, rng) * step
                val seq = (0..4).map { start - it * step }
                val ans = seq.last()
                val items = seq.dropLast(1).map { it.toString() } + "?"
                val fraction = when (tier) {
                    0 -> if (step == 10) 0.18 else 0.28
                    1 -> 0.52
                    else -> if (step == 3) 0.80 else 0.88
                }
                MathQuestion(
                    id = id,
                    categoryId = "number_sequences",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Count backwards! What is the next number?",
                    visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "Subtract $step each time: ${seq[3]} − $step = $ans."
                )
            }
            3 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val step = when (tier) {
                    0 -> listOf(3, 4)[rng.nextInt(2)]
                    1 -> listOf(6, 7, 8, 9)[rng.nextInt(4)]
                    else -> listOf(3, 4, 6, 7, 8, 9)[rng.nextInt(6)]
                }
                val descending = tier == 2
                val seq = if (descending) {
                    val start = step * 5 + rng.nextInt(2, 22)
                    (0..4).map { start - it * step }
                } else {
                    val start = DifficultyPhasing.phasedInt(2, 24, targetScale, rng)
                    (0..4).map { start + it * step }
                }
                val missingIdx = if (tier == 0) rng.nextInt(2, 4) else rng.nextInt(1, 4)
                val ans = seq[missingIdx]
                val items = seq.mapIndexed { idx, v -> if (idx == missingIdx) "?" else v.toString() }
                val fraction = when (tier) {
                    0 -> 0.22
                    1 -> 0.56
                    else -> 0.86
                }
                MathQuestion(
                    id = id,
                    categoryId = "number_sequences",
                    level = 3,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Find the missing number in the sequence!",
                    visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = missingIdx),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = if (descending) "Each step subtracts $step, so the missing number is $ans."
                    else "Each step adds $step, so the missing number is $ans."
                )
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val step = listOf(25, 50, 100, 200, 250)[rng.nextInt(5)]
                        val start = rng.nextInt(1, 7) * step
                        val seq = (0..4).map { start + it * step }
                        val missingIdx = rng.nextInt(2, 5)
                        val ans = seq[missingIdx]
                        val items = seq.mapIndexed { idx, v -> if (idx == missingIdx) "?" else v.toString() }
                        MathQuestion(
                            id = id,
                            categoryId = "number_sequences",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "Fill the gap in this big-step sequence!",
                            visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = missingIdx),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "The sequence goes up in steps of $step, giving $ans."
                        )
                    }
                    1 -> {
                        val start = rng.nextInt(1, 10)
                        val seq = listOf(start, start * 2, start * 4, start * 8, start * 16)
                        val ans = seq[4]
                        val items = seq.dropLast(1).map { it.toString() } + "?"
                        MathQuestion(
                            id = id,
                            categoryId = "number_sequences",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                            prompt = "Spot the doubling rule! What comes next?",
                            visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Each number doubles (× 2): ${seq[3]} × 2 = $ans."
                        )
                    }
                    else -> {
                        val endVal = rng.nextInt(2, 13)
                        val seq = listOf(endVal * 16, endVal * 8, endVal * 4, endVal * 2, endVal)
                        val ans = seq[4]
                        val items = seq.dropLast(1).map { it.toString() } + "?"
                        MathQuestion(
                            id = id,
                            categoryId = "number_sequences",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                            prompt = "Spot the halving rule! What comes next?",
                            visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Each number halves (÷ 2): ${seq[3]} ÷ 2 = $ans."
                        )
                    }
                }
            }
            else -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val start = rng.nextInt(1, 16)
                        val seq = mutableListOf(start)
                        for (i in 1..4) seq += seq.last() + i
                        val ans = seq.last()
                        val items = seq.dropLast(1).map { it.toString() } + "?"
                        MathQuestion(
                            id = id,
                            categoryId = "number_sequences",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                            prompt = "The gap grows every step! What comes next?",
                            visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "The jumps grow by +1 each time (+1, +2, +3, +4), giving $ans."
                        )
                    }
                    1 -> {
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
                            relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                            prompt = "Each number is the sum of the two before it. What comes next?",
                            visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Add the last two terms: $c + $d = $ans."
                        )
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val start = rng.nextInt(1, 8)
                            val seq = mutableListOf(start)
                            repeat(4) { seq += seq.last() * 2 + 1 }
                            val ans = seq.last()
                            val items = seq.dropLast(1).map { it.toString() } + "?"
                            MathQuestion(
                                id = id,
                                categoryId = "number_sequences",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Spot the rule — what comes next?",
                                visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "Double ${seq[3]} (= ${seq[3] * 2}) and add 1 to get $ans."
                            )
                        } else {
                            val mult = listOf(2, 3)[rng.nextInt(2)]
                            val start = rng.nextInt(2, 21)
                            val seq = mutableListOf(start)
                            for (i in 1..4) seq += seq.last() + i * mult
                            val ans = seq.last()
                            val items = seq.dropLast(1).map { it.toString() } + "?"
                            MathQuestion(
                                id = id,
                                categoryId = "number_sequences",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.82, targetScale),
                                prompt = "The gap grows every step! What comes next?",
                                visual = QuestionVisual.SequenceTilesDiagram(items = items, highlightIndex = 4),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                explanation = "The jumps grow by +$mult each time (+$mult, +${2 * mult}, +${3 * mult}, +${4 * mult}), giving $ans."
                            )
                        }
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
                val orderedBases = listOf(3, 4, 11, 6, 8, 9, 7, 12)
                val pick = DifficultyPhasing.pickOrdered(orderedBases, targetScale, rng, minWindowSize = 3)
                val base = pick.value
                val mult = DifficultyPhasing.phasedInt(2, 12, targetScale, rng)
                val correct = base * mult
                val distractors = mutableSetOf<Int>()
                while (distractors.size < 3) {
                    val cand = rng.nextInt(base * 2, base * 12 + 5)
                    if (cand % base != 0) distractors += cand
                }
                MathQuestion(
                    id = id,
                    categoryId = "factors_primes",
                    level = 1,
                    relativeScale = pick.scale,
                    prompt = "Find the multiple",
                    focusText = "Which of these numbers is a multiple of $base?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = correct.toString(),
                    choices = (distractors + correct).shuffled(rng).map { it.toString() },
                    explanation = "$correct is in the ${base}× table ($base × $mult = $correct)."
                )
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val targets = when (tier) {
                    0 -> listOf(12, 14, 15, 16, 18, 20, 21, 24)
                    1 -> listOf(24, 27, 28, 30, 32, 35, 36, 40, 42, 45, 48)
                    else -> listOf(36, 40, 42, 45, 48, 50, 54, 56, 60)
                }
                val n = targets[rng.nextInt(targets.size)]
                val factors = (2 until n).filter { n % it == 0 }
                val askNotFactor = tier == 2 && factors.size >= 3 && rng.nextFloat() < 0.70f
                if (askNotFactor) {
                    val pickedFactors = factors.shuffled(rng).take(3)
                    val nonFactors = (3..15).filter { n % it != 0 && it < n }
                    val correct = nonFactors[rng.nextInt(nonFactors.size)]
                    MathQuestion(
                        id = id,
                        categoryId = "factors_primes",
                        level = 2,
                        relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                        prompt = "Identify factors",
                        focusText = "Which number is NOT a factor of $n?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct.toString(),
                        choices = (pickedFactors + correct).shuffled(rng).map { it.toString() },
                        explanation = "$correct does not divide $n evenly (there is a remainder)."
                    )
                } else {
                    val correct = factors[rng.nextInt(factors.size)]
                    val nonFactors = (2..18).filter { n % it != 0 && it < n }.shuffled(rng).take(3)
                    val fraction = when (tier) {
                        0 -> 0.22
                        1 -> 0.54
                        else -> 0.78
                    }
                    MathQuestion(
                        id = id,
                        categoryId = "factors_primes",
                        level = 2,
                        relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                        prompt = "Identify factors",
                        focusText = "Which number is a factor of $n?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = correct.toString(),
                        choices = (nonFactors + correct).shuffled(rng).map { it.toString() },
                        explanation = "$correct divides $n exactly with no remainder ($correct × ${n / correct} = $n)."
                    )
                }
            }
            3 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val coprimePairs = when (tier) {
                    0 -> listOf(2 to 3, 2 to 5, 3 to 4, 3 to 5)
                    1 -> listOf(2 to 3, 2 to 5, 3 to 4, 3 to 5, 4 to 5, 2 to 7)
                    else -> listOf(3 to 4, 3 to 5, 4 to 5, 2 to 7, 3 to 7, 5 to 6)
                }
                val hcfRange = when (tier) {
                    0 -> 2..5
                    1 -> 4..9
                    else -> 6..15
                }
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
                val fraction = (tier * 0.34 + ((hcf - 2).coerceAtLeast(0) / 13.0) * 0.28).coerceIn(0.14, 0.94)
                MathQuestion(
                    id = id,
                    categoryId = "factors_primes",
                    level = 3,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Find the Highest Common Factor (HCF)",
                    focusText = "Largest number dividing both $a and $b exactly",
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = hcf.toString(),
                    explanation = "$hcf is the biggest number that divides both $a and $b ($hcf × ${a / hcf} = $a, $hcf × ${b / hcf} = $b)."
                )
            }
            4 -> {
                val orderedPairs = listOf(
                    3 to 4, 4 to 6, 2 to 7, 3 to 5, 6 to 9, 4 to 5, 4 to 10, 3 to 7, 6 to 8,
                    3 to 8, 8 to 12, 4 to 7, 4 to 14, 5 to 6, 6 to 10, 6 to 15,
                    5 to 7, 4 to 9, 9 to 12, 5 to 8, 8 to 10, 6 to 7, 5 to 9, 9 to 15, 10 to 12, 12 to 15
                )
                val pick = DifficultyPhasing.pickOrdered(orderedPairs, targetScale, rng)
                val (a, b) = pick.value
                val lcm = (a * b) / gcd(a, b)
                MathQuestion(
                    id = id,
                    categoryId = "factors_primes",
                    level = 4,
                    relativeScale = pick.scale,
                    prompt = "Find the Lowest Common Multiple (LCM)",
                    focusText = "Smallest number in both the ${a}× and ${b}× tables",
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
                val factorComposites = listOf(
                    14 to listOf(2, 7), 15 to listOf(3, 5), 18 to listOf(2, 3),
                    21 to listOf(3, 7), 22 to listOf(2, 11), 26 to listOf(2, 13),
                    28 to listOf(2, 7), 30 to listOf(2, 3, 5), 33 to listOf(3, 11),
                    34 to listOf(2, 17), 35 to listOf(5, 7), 39 to listOf(3, 13),
                    42 to listOf(2, 3, 7), 44 to listOf(2, 11), 45 to listOf(3, 5),
                    50 to listOf(2, 5), 55 to listOf(5, 11), 60 to listOf(2, 3, 5),
                    66 to listOf(2, 3, 11), 70 to listOf(2, 5, 7)
                )

                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val correct = easyPrimes[rng.nextInt(easyPrimes.size)]
                        val distractors = easyComposites.shuffled(rng).take(3)
                        MathQuestion(
                            id = id,
                            categoryId = "factors_primes",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Prime numbers and prime factors",
                            focusText = "Which of these is a PRIME number?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = correct.toString(),
                            choices = (distractors + correct).shuffled(rng).map { it.toString() },
                            explanation = "$correct only has two factors: 1 and itself."
                        )
                    }
                    1 -> {
                        if (rng.nextFloat() < 0.60f) {
                            val pick = DifficultyPhasing.pickOrdered(factorComposites, targetScale, rng)
                            val (targetN, primeFactors) = pick.value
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
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Prime numbers and prime factors",
                                focusText = "Which of these is a PRIME FACTOR of $targetN?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct.toString(),
                                choices = (allCandidateDistractors + correct).shuffled(rng).map { it.toString() },
                                explanation = "$correct is both a prime number and divides $targetN evenly ($correct × ${targetN / correct} = $targetN)."
                            )
                        } else {
                            val primePool = easyPrimes + hardPrimes.take(6)
                            val correct = primePool[rng.nextInt(primePool.size)]
                            val distractors = (easyComposites + hardComposites.take(5)).shuffled(rng).take(3)
                            MathQuestion(
                                id = id,
                                categoryId = "factors_primes",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.50, targetScale),
                                prompt = "Prime numbers and prime factors",
                                focusText = "Which of these is a PRIME number?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct.toString(),
                                choices = (distractors + correct).shuffled(rng).map { it.toString() },
                                explanation = "$correct only has two factors: 1 and itself."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextFloat() < 0.55f) {
                            val correct = hardComposites[rng.nextInt(hardComposites.size)]
                            val distractors = hardPrimes.shuffled(rng).take(3)
                            val factor = (2..correct / 2).first { correct % it == 0 }
                            MathQuestion(
                                id = id,
                                categoryId = "factors_primes",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Prime numbers and prime factors",
                                focusText = "Which of these is NOT a prime number?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct.toString(),
                                choices = (distractors + correct).shuffled(rng).map { it.toString() },
                                explanation = "$correct is composite because $factor × ${correct / factor} = $correct."
                            )
                        } else {
                            val pick = DifficultyPhasing.pickOrdered(factorComposites, targetScale, rng)
                            val (targetN, primeFactors) = pick.value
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
                                relativeScale = DifficultyPhasing.calibratedScale(0.82, targetScale),
                                prompt = "Prime numbers and prime factors",
                                focusText = "Which of these is a PRIME FACTOR of $targetN?",
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = correct.toString(),
                                choices = (allCandidateDistractors + correct).shuffled(rng).map { it.toString() },
                                explanation = "$correct is both a prime number and divides $targetN evenly ($correct × ${targetN / correct} = $targetN)."
                            )
                        }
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
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (mult, n) = when (tier) {
                    0 -> 10 to DifficultyPhasing.phasedInt(4, 39, targetScale, rng)
                    1 -> if (rng.nextBoolean()) 10 to rng.nextInt(25, 89) else 100 to rng.nextInt(4, 30)
                    else -> 100 to DifficultyPhasing.phasedInt(12, 89, targetScale, rng)
                }
                val ans = n * mult
                val fraction = when (tier) {
                    0 -> 0.20
                    1 -> 0.52
                    else -> 0.84
                }
                MathQuestion(
                    id = id,
                    categoryId = "powers_of_ten",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Shift the digits to multiply!",
                    expression = "$n × $mult = ?",
                    visual = QuestionVisual.PlaceValueShiftDiagram(
                        valueText = n.toString(),
                        shiftLeft = true,
                        places = if (mult == 100) 2 else 1,
                        factorLabel = "× $mult"
                    ),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "Multiplying by $mult moves digits left, giving $ans."
                )
            }
            2 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val (div, ans) = when (tier) {
                    0 -> 10 to DifficultyPhasing.phasedInt(3, 35, targetScale, rng)
                    1 -> if (rng.nextBoolean()) 10 to rng.nextInt(20, 85) else 100 to rng.nextInt(3, 30)
                    else -> 100 to DifficultyPhasing.phasedInt(12, 85, targetScale, rng)
                }
                val n = ans * div
                val fraction = when (tier) {
                    0 -> 0.20
                    1 -> 0.52
                    else -> 0.84
                }
                MathQuestion(
                    id = id,
                    categoryId = "powers_of_ten",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                    prompt = "Shift the digits to divide!",
                    expression = "$n ÷ $div = ?",
                    visual = QuestionVisual.PlaceValueShiftDiagram(
                        valueText = n.toString(),
                        shiftLeft = false,
                        places = if (div == 100) 2 else 1,
                        factorLabel = "÷ $div"
                    ),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = ans.toString(),
                    explanation = "$n ÷ $div = $ans."
                )
            }
            3 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                val multiply = when (tier) {
                    0 -> true
                    1 -> rng.nextBoolean()
                    else -> rng.nextFloat() < 0.30f
                }
                val base = DifficultyPhasing.phasedInt(2, 65, targetScale, rng)
                if (multiply) {
                    val ans = base * 1000
                    val fraction = (tier * 0.30 + (base / 65.0) * 0.25).coerceIn(0.14, 0.90)
                    MathQuestion(
                        id = id,
                        categoryId = "powers_of_ten",
                        level = 3,
                        relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                        prompt = "Multiply by 1,000",
                        expression = "$base × 1000 = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "$base × 1,000 shifts digits 3 places left to make $ans."
                    )
                } else {
                    val n = base * 1000
                    val fraction = (tier * 0.32 + (base / 65.0) * 0.26).coerceIn(0.24, 0.94)
                    MathQuestion(
                        id = id,
                        categoryId = "powers_of_ten",
                        level = 3,
                        relativeScale = DifficultyPhasing.calibratedScale(fraction, targetScale),
                        prompt = "Divide by 1,000",
                        expression = "$n ÷ 1000 = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = base.toString(),
                        explanation = "$n ÷ 1,000 = $base."
                    )
                }
            }
            4 -> {
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val tenths = rng.nextInt(12, 98).let { if (it % 10 == 0) it + 3 else it }
                        val decStr = "${tenths / 10}.${tenths % 10}"
                        MathQuestion(
                            id = id,
                            categoryId = "powers_of_ten",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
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
                            relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                            prompt = "Multiply the decimal by 100",
                            expression = "$decStr × 100 = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = hundredths.toString(),
                            explanation = "Shifting $decStr two places left gives $hundredths."
                        )
                    }
                    else -> {
                        val thousandths = rng.nextInt(115, 3495).let { if (it % 10 == 0) it + 5 else it }
                        val decStr = "${thousandths / 1000}.${(thousandths % 1000).toString().padStart(3, '0').trimEnd('0')}"
                        MathQuestion(
                            id = id,
                            categoryId = "powers_of_ten",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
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
                val tier = DifficultyPhasing.pickTier3(targetScale, rng)
                when (tier) {
                    0 -> {
                        val n = rng.nextInt(12, 98).let { if (it % 10 == 0) it + 4 else it }
                        val ans = "${n / 10}.${n % 10}"
                        MathQuestion(
                            id = id,
                            categoryId = "powers_of_ten",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.22, targetScale),
                            prompt = "Divide by 10 (use a decimal point)",
                            expression = "$n ÷ 10 = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans,
                            allowDecimal = true,
                            explanation = "$n ÷ 10 shifts digits 1 place right to make $ans."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val n = rng.nextInt(11, 99).let { if (it % 10 == 0) it + 7 else it }
                            val ans = "0.${n.toString().padStart(2, '0')}"
                            MathQuestion(
                                id = id,
                                categoryId = "powers_of_ten",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Divide by 100 (use a decimal point)",
                                expression = "$n ÷ 100 = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans,
                                allowDecimal = true,
                                explanation = "$n ÷ 100 shifts digits 2 places right to make $ans."
                            )
                        } else {
                            val n = rng.nextInt(112, 899).let { if (it % 10 == 0) it + 3 else it }
                            val ans = "${n / 100}.${(n % 100).toString().padStart(2, '0')}"
                            MathQuestion(
                                id = id,
                                categoryId = "powers_of_ten",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.60, targetScale),
                                prompt = "Divide by 100 (use a decimal point)",
                                expression = "$n ÷ 100 = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans,
                                allowDecimal = true,
                                explanation = "$n ÷ 100 shifts digits 2 places right to make $ans."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextFloat() < 0.65f) {
                            val n = rng.nextInt(12, 985).let { if (it % 10 == 0) it + 5 else it }
                            val fracStr = n.toString().padStart(3, '0').trimEnd('0')
                            val ans = "0.$fracStr"
                            MathQuestion(
                                id = id,
                                categoryId = "powers_of_ten",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.90, targetScale),
                                prompt = "Divide by 1,000 (use a decimal point)",
                                expression = "$n ÷ 1000 = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans,
                                allowDecimal = true,
                                explanation = "$n ÷ 1,000 shifts digits 3 places right to make $ans."
                            )
                        } else {
                            val tenths = rng.nextInt(12, 98).let { if (it % 10 == 0) it + 6 else it }
                            val decStr = "${tenths / 10}.${tenths % 10}"
                            val ans = "0.$tenths"
                            MathQuestion(
                                id = id,
                                categoryId = "powers_of_ten",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                prompt = "Divide the decimal by 10",
                                expression = "$decStr ÷ 10 = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans,
                                allowDecimal = true,
                                explanation = "Shifting $decStr one place right gives $ans."
                            )
                        }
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
