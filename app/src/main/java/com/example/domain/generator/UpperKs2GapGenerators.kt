package com.example.domain.generator

import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import com.example.domain.model.QuestionVisual
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Generators for UK Upper-KS2 (Years 4–6) National Curriculum gap categories:
 * 5. fraction_operations (Y5–Y6: mixed/improper, compare unlike, add/sub unlike & mixed, multiply, divide/simplify)
 * 6. decimal_mastery (Y4–Y6: tenths/hundredths/thousandths, order decimals, rounding decimals, complements/2dp, ×/÷ decimals)
 * 7. area_perimeter_plus (Y4–Y6: rectilinear L-shape perimeter & area, triangle area, parallelogram area, metric↔imperial)
 * 8. ratio_proportion (Y6: simplify ratios, recipes/unitary method, sharing in ratio, difference problems, scale factors)
 */
object UpperKs2GapGenerators {

    private fun gcd(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return if (x == 0) 1 else x
    }

    private fun simplify(num: Int, den: Int): Pair<Int, Int> {
        val g = gcd(num, den)
        return (num / g) to (den / g)
    }

    private fun fmtFrac(num: Int, den: Int): String {
        val (n, d) = simplify(num, den)
        return if (d == 1) "$n" else "$n/$d"
    }

    private fun fmtMixed(whole: Int, num: Int, den: Int): String {
        val extraWhole = num / den
        val rem = num % den
        val totalWhole = whole + extraWhole
        if (rem == 0) return "$totalWhole"
        val (sn, sd) = simplify(rem, den)
        return if (totalWhole == 0) "$sn/$sd" else "$totalWhole $sn/$sd"
    }

    private fun fracValue(label: String): Double? {
        val trimmed = label.trim()
        if (trimmed.contains(' ')) {
            val parts = trimmed.split(' ')
            if (parts.size == 2) {
                val w = parts[0].toIntOrNull() ?: return null
                val f = parts[1].split('/')
                if (f.size == 2) {
                    val n = f[0].toIntOrNull() ?: return null
                    val d = f[1].toIntOrNull()?.takeIf { it != 0 } ?: return null
                    return w + n.toDouble() / d.toDouble()
                }
            }
            return null
        }
        if (trimmed.contains('/')) {
            val f = trimmed.split('/')
            if (f.size == 2) {
                val n = f[0].toIntOrNull() ?: return null
                val d = f[1].toIntOrNull()?.takeIf { it != 0 } ?: return null
                return n.toDouble() / d.toDouble()
            }
            return null
        }
        return trimmed.toDoubleOrNull()
    }

    /** Builds 4 multiple-choice fraction options guaranteed never to contain mathematically equivalent fractions. */
    private fun distinctFractionChoices(correct: String, candidates: List<String>, rng: Random): List<String> {
        val result = mutableListOf(correct)
        val usedVals = mutableListOf<Double>()
        fracValue(correct)?.let { usedVals.add(it) }
        for (c in candidates.shuffled(rng)) {
            if (result.size >= 4) break
            if (c in result) continue
            val v = fracValue(c)
            if (v != null && usedVals.any { abs(it - v) < 1e-6 }) continue
            result.add(c)
            if (v != null) usedVals.add(v)
        }
        var fallbackN = 1
        val fallbackDen = 7
        while (result.size < 4) {
            val cand = "$fallbackN/$fallbackDen"
            val v = fallbackN.toDouble() / fallbackDen
            if (cand !in result && usedVals.none { abs(it - v) < 1e-6 }) {
                result.add(cand)
                usedVals.add(v)
            }
            fallbackN++
        }
        return result.shuffled(rng)
    }

    private fun fmtDec(v: Double): String {
        val rounded = (v * 1000.0).roundToInt() / 1000.0
        val s = "%.3f".format(java.util.Locale.UK, rounded).trimEnd('0').trimEnd('.')
        return if (s == "-0") "0" else s
    }

    // ==================== 5. MIXED & FRACTION ARITHMETIC ====================

    fun generateFractionOperations(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val tier = DifficultyPhasing.pickTier3(targetScale, rng)
        return when (level) {
            1 -> {
                // Improper fractions <-> Mixed numbers (UK Y5)
                // Low: friendly denominators 2,3,4 & small wholes, improper -> mixed
                // Mid: denominators 3,4,5,6 & both directions
                // High: larger denominators 5,6,8,9 & mixed -> improper emphasis
                val denPool = when (tier) {
                    0 -> listOf(2, 3, 4)
                    1 -> listOf(3, 4, 5, 6)
                    else -> listOf(5, 6, 8, 9)
                }
                val den = denPool[rng.nextInt(denPool.size)]
                val whole = when (tier) {
                    0 -> rng.nextInt(1, 3)
                    1 -> rng.nextInt(1, 4)
                    else -> rng.nextInt(2, 6)
                }
                val rem = rng.nextInt(1, den)
                val (sRem, sDen) = simplify(rem, den)
                val impNum = whole * sDen + sRem
                val toMixed = when (tier) {
                    0 -> true
                    1 -> rng.nextBoolean()
                    else -> rng.nextInt(3) == 0
                }
                val baseFrac = when (tier) {
                    0 -> 0.18
                    1 -> 0.52
                    else -> 0.86
                }
                if (toMixed) {
                    val ans = "$whole $sRem/$sDen"
                    val candidates = listOf(
                        "${whole + 1} $sRem/$sDen",
                        "${(whole - 1).coerceAtLeast(1)} $sRem/$sDen",
                        "$whole ${(sRem % sDen) + 1}/$sDen",
                        "$whole $sRem/${sDen + 1}",
                        "${whole + 2} 1/$sDen",
                        "$sRem $whole/$sDen"
                    ).filter { it != ans }
                    MathQuestion(
                        id = nextId("fop"),
                        categoryId = "fraction_operations",
                        level = 1,
                        relativeScale = DifficultyPhasing.calibratedScale(baseFrac, targetScale),
                        prompt = "Convert this improper fraction to a mixed number:",
                        expression = "$impNum/$sDen",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = distinctFractionChoices(ans, candidates, rng),
                        explanation = "$impNum ÷ $sDen = $whole remainder $sRem, so $impNum/$sDen = $ans."
                    )
                } else {
                    val ans = "$impNum/$sDen"
                    val candidates = listOf(
                        "${impNum + 1}/$sDen",
                        "${(impNum - 1).coerceAtLeast(sDen + 1)}/$sDen",
                        "${impNum + sDen}/$sDen",
                        "${whole + sRem}/$sDen",
                        "${impNum + 2}/$sDen"
                    )
                    MathQuestion(
                        id = nextId("fop"),
                        categoryId = "fraction_operations",
                        level = 1,
                        relativeScale = DifficultyPhasing.calibratedScale(baseFrac + 0.04, targetScale),
                        prompt = "Convert this mixed number to an improper fraction:",
                        expression = "$whole $sRem/$sDen",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = distinctFractionChoices(ans, candidates, rng),
                        explanation = "($whole × $sDen) + $sRem = $impNum, giving $ans."
                    )
                }
            }
            2 -> {
                // Compare & order fractions with different denominators (UK Y5/Y6)
                // Low: compare 2 benchmark fractions (< / >)
                // Mid: compare 2 medium fractions OR pick largest/smallest from friendly set
                // High: pick largest/smallest among 4 close fractions with dens 5,6,8,12
                val easyPool = listOf(1 to 2, 1 to 3, 2 to 3, 1 to 4, 3 to 4, 1 to 5, 2 to 5, 4 to 5)
                val hardPool = listOf(
                    2 to 3, 3 to 4, 2 to 5, 3 to 5, 4 to 5,
                    1 to 6, 5 to 6, 3 to 8, 5 to 8, 7 to 8,
                    5 to 12, 7 to 12, 11 to 12
                )
                val fullPool = (easyPool + hardPool).distinct()
                val useFourChoice = when (tier) {
                    0 -> false
                    1 -> rng.nextBoolean()
                    else -> true
                }
                val activePool = when (tier) {
                    0 -> easyPool
                    1 -> fullPool
                    else -> hardPool
                }
                if (useFourChoice) {
                    val chosen = mutableListOf<Pair<Int, Int>>()
                    for (pair in activePool.shuffled(rng)) {
                        val v = pair.first.toDouble() / pair.second
                        if (chosen.none { abs(it.first.toDouble() / it.second - v) < 1e-6 }) {
                            chosen.add(pair)
                        }
                        if (chosen.size == 4) break
                    }
                    val askLargest = rng.nextBoolean()
                    val best = if (askLargest) {
                        chosen.maxBy { it.first.toDouble() / it.second }
                    } else {
                        chosen.minBy { it.first.toDouble() / it.second }
                    }
                    val ans = "${best.first}/${best.second}"
                    MathQuestion(
                        id = nextId("fop"),
                        categoryId = "fraction_operations",
                        level = 2,
                        relativeScale = DifficultyPhasing.calibratedScale(if (tier == 2) 0.88 else 0.56, targetScale),
                        prompt = "Compare the fractions",
                        focusText = if (askLargest) "Which of these fractions is the LARGEST?" else "Which of these fractions is the SMALLEST?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = chosen.map { "${it.first}/${it.second}" }.shuffled(rng),
                        explanation = "Convert to a common denominator (or decimals) to compare: $ans is the ${if (askLargest) "largest" else "smallest"}."
                    )
                } else {
                    val shuffled = activePool.shuffled(rng)
                    val a = shuffled[0]
                    val b = shuffled.first { it.second != a.second && abs(it.first.toDouble() / it.second - a.first.toDouble() / a.second) > 0.02 }
                    val va = a.first.toDouble() / a.second
                    val vb = b.first.toDouble() / b.second
                    val ans = if (va > vb) ">" else "<"
                    val lcm = (a.second * b.second) / gcd(a.second, b.second)
                    val na = a.first * (lcm / a.second)
                    val nb = b.first * (lcm / b.second)
                    MathQuestion(
                        id = nextId("fop"),
                        categoryId = "fraction_operations",
                        level = 2,
                        relativeScale = DifficultyPhasing.calibratedScale(if (tier == 0) 0.20 else 0.50, targetScale),
                        prompt = "Choose the correct symbol to compare these fractions:",
                        expression = "${a.first}/${a.second}   ?   ${b.first}/${b.second}",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = listOf("<", "=", ">"),
                        explanation = "With denominator $lcm: ${a.first}/${a.second} = $na/$lcm and ${b.first}/${b.second} = $nb/$lcm, so ${a.first}/${a.second} $ans ${b.first}/${b.second}."
                    )
                }
            }
            3 -> {
                // Add & subtract unlike denominators + mixed numbers (UK Y5/Y6)
                // Low: related denominators (d2 = d1 * 2)
                // Mid: mixed number addition (same denominator) or d2 = d1 * 3
                // High: coprime unlike denominators
                when (tier) {
                    0 -> {
                        val d1 = listOf(2, 3, 4, 5)[rng.nextInt(4)]
                        val mult = 2
                        val d2 = d1 * mult
                        val n1 = rng.nextInt(1, d1)
                        val n2 = rng.nextInt(1, d2)
                        val add = rng.nextBoolean()
                        val v1 = n1 * mult
                        val swapped = !add && n2 > v1
                        val (firstStr, secondStr, resNum, op) = if (add) {
                            listOf("$n1/$d1", "$n2/$d2", "${v1 + n2}", "+")
                        } else if (v1 > n2) {
                            listOf("$n1/$d1", "$n2/$d2", "${v1 - n2}", "−")
                        } else if (swapped) {
                            listOf("$n2/$d2", "$n1/$d1", "${n2 - v1}", "−")
                        } else {
                            listOf("$n1/$d1", "$n2/$d2", "${v1 + n2}", "+")
                        }
                        val leftCommonNum = if (swapped) n2 else v1
                        val rightCommonNum = if (swapped) v1 else n2
                        val rn = resNum.toInt()
                        val ans = fmtMixed(0, rn, d2)
                        val candidates = listOf(
                            fmtMixed(0, rn + 1, d2),
                            fmtMixed(0, (rn - 1).coerceAtLeast(1), d2),
                            fmtMixed(0, rn + 2, d2),
                            fmtFrac(n1 + n2, d1 + d2)
                        )
                        MathQuestion(
                            id = nextId("fop"),
                            categoryId = "fraction_operations",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                            prompt = "Calculate and simplify your answer:",
                            expression = "$firstStr $op $secondStr = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = distinctFractionChoices(ans, candidates, rng),
                            explanation = "Use common denominator $d2: $leftCommonNum/$d2 $op $rightCommonNum/$d2 gives $rn/$d2 = $ans."
                        )
                    }
                    1 -> {
                        val den = listOf(3, 4, 5, 6, 8)[rng.nextInt(5)]
                        val w1 = rng.nextInt(1, 5)
                        val w2 = rng.nextInt(1, 4)
                        val n1 = rng.nextInt(1, den)
                        val n2 = rng.nextInt(1, den)
                        val totalN = (w1 + w2) * den + n1 + n2
                        val ans = fmtMixed(0, totalN, den)
                        val candidates = listOf(
                            fmtMixed(0, totalN + 1, den),
                            fmtMixed(0, totalN - 1, den),
                            fmtMixed(0, totalN + den, den),
                            fmtMixed(0, (totalN - den).coerceAtLeast(1), den)
                        )
                        MathQuestion(
                            id = nextId("fop"),
                            categoryId = "fraction_operations",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Add these mixed numbers:",
                            expression = "$w1 $n1/$den + $w2 $n2/$den = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = distinctFractionChoices(ans, candidates, rng),
                            explanation = "Add wholes ($w1 + $w2 = ${w1 + w2}) and fractions ($n1/$den + $n2/$den = ${n1 + n2}/$den), giving $ans."
                        )
                    }
                    else -> {
                        val pairs = listOf(2 to 3, 3 to 4, 2 to 5, 3 to 5, 4 to 5, 3 to 7)
                        val (d1, d2) = pairs[rng.nextInt(pairs.size)]
                        val n1 = rng.nextInt(1, d1)
                        val n2 = rng.nextInt(1, d2)
                        val lcm = d1 * d2
                        val add = rng.nextBoolean()
                        val aNum = n1 * d2
                        val bNum = n2 * d1
                        val (expr, rn) = if (add) {
                            "$n1/$d1 + $n2/$d2 = ?" to (aNum + bNum)
                        } else if (aNum > bNum) {
                            "$n1/$d1 − $n2/$d2 = ?" to (aNum - bNum)
                        } else {
                            "$n2/$d2 − $n1/$d1 = ?" to (bNum - aNum)
                        }
                        val ans = fmtMixed(0, rn, lcm)
                        val candidates = listOf(
                            fmtMixed(0, rn + 1, lcm),
                            fmtMixed(0, (rn - 1).coerceAtLeast(1), lcm),
                            fmtMixed(0, rn + 2, lcm),
                            fmtFrac(n1 + n2, d1 + d2)
                        )
                        MathQuestion(
                            id = nextId("fop"),
                            categoryId = "fraction_operations",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                            prompt = "Use a common denominator to solve:",
                            expression = expr,
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = distinctFractionChoices(ans, candidates, rng),
                            explanation = "Common denominator is $lcm ($aNum/$lcm and $bNum/$lcm), giving $rn/$lcm = $ans."
                        )
                    }
                }
            }
            4 -> {
                // Multiplying fractions: Low = fraction × small whole, Mid = larger whole / unit×frac, High = frac × frac
                when (tier) {
                    0 -> {
                        val den = listOf(3, 4, 5, 6)[rng.nextInt(4)]
                        val num = rng.nextInt(1, den)
                        val (sn, sd) = simplify(num, den)
                        val mult = rng.nextInt(2, 5)
                        val ans = fmtMixed(0, sn * mult, sd)
                        val candidates = listOf(
                            fmtMixed(0, sn * mult + 1, sd),
                            fmtMixed(0, (sn * mult - 1).coerceAtLeast(1), sd),
                            fmtFrac(sn, sd * mult),
                            fmtMixed(0, sn * (mult + 1), sd)
                        )
                        MathQuestion(
                            id = nextId("fop"),
                            categoryId = "fraction_operations",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                            prompt = "Multiply the fraction by the whole number:",
                            expression = "$sn/$sd × $mult = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = distinctFractionChoices(ans, candidates, rng),
                            explanation = "Multiply the numerator by $mult: ($sn × $mult)/$sd = ${sn * mult}/$sd = $ans."
                        )
                    }
                    1 -> {
                        val den = listOf(5, 6, 7, 8, 9, 10)[rng.nextInt(6)]
                        val num = rng.nextInt(1, den)
                        val (sn, sd) = simplify(num, den)
                        val mult = rng.nextInt(3, 8)
                        val ans = fmtMixed(0, sn * mult, sd)
                        val candidates = listOf(
                            fmtMixed(0, sn * mult + 1, sd),
                            fmtMixed(0, (sn * mult - 1).coerceAtLeast(1), sd),
                            fmtFrac(sn, sd * mult),
                            fmtMixed(0, sn * (mult + 1), sd)
                        )
                        MathQuestion(
                            id = nextId("fop"),
                            categoryId = "fraction_operations",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Multiply the fraction by the whole number:",
                            expression = "$sn/$sd × $mult = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = distinctFractionChoices(ans, candidates, rng),
                            explanation = "Multiply the numerator by $mult: ($sn × $mult)/$sd = ${sn * mult}/$sd = $ans."
                        )
                    }
                    else -> {
                        val d1 = listOf(3, 4, 5, 6)[rng.nextInt(4)]
                        val d2 = listOf(3, 4, 5, 6)[rng.nextInt(4)]
                        val n1 = rng.nextInt(1, d1)
                        val n2 = rng.nextInt(1, d2)
                        val (sn1, sd1) = simplify(n1, d1)
                        val (sn2, sd2) = simplify(n2, d2)
                        val prodN = sn1 * sn2
                        val prodD = sd1 * sd2
                        val ans = fmtFrac(prodN, prodD)
                        val candidates = listOf(
                            fmtFrac(sn1 + sn2, sd1 + sd2),
                            fmtFrac(prodN + 1, prodD),
                            fmtFrac(prodN, prodD + 2),
                            fmtFrac(sn1 * sd2, sd1 * sn2)
                        )
                        MathQuestion(
                            id = nextId("fop"),
                            categoryId = "fraction_operations",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Multiply these two fractions (in simplest form):",
                            expression = "$sn1/$sd1 × $sn2/$sd2 = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = distinctFractionChoices(ans, candidates, rng),
                            explanation = "Multiply tops ($sn1 × $sn2 = $prodN) and bottoms ($sd1 × $sd2 = $prodD), which simplifies to $ans."
                        )
                    }
                }
            }
            else -> {
                // Y6: Low = simplify to lowest terms, Mid = divide fraction by whole, High = find the whole from a fraction
                when (tier) {
                    0 -> {
                        val basePairs = listOf(1 to 2, 1 to 3, 2 to 3, 1 to 4, 3 to 4, 2 to 5, 3 to 5, 4 to 5, 5 to 6, 3 to 7, 5 to 8)
                        val (bn, bd) = basePairs[rng.nextInt(basePairs.size)]
                        val factor = rng.nextInt(2, 7)
                        val bigN = bn * factor
                        val bigD = bd * factor
                        val ans = "$bn/$bd"
                        val candidates = listOf(
                            "$bn/${bd + 1}",
                            "${(bn + 1).coerceAtMost(bd - 1).coerceAtLeast(1)}/$bd",
                            "${bn + 1}/${bd + 2}",
                            "$bn/${bd + 2}",
                            "1/${bd + 1}"
                        )
                        MathQuestion(
                            id = nextId("fop"),
                            categoryId = "fraction_operations",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                            prompt = "Simplify this fraction to its lowest terms:",
                            expression = "$bigN/$bigD",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = distinctFractionChoices(ans, candidates, rng),
                            explanation = "Divide top and bottom by their highest common factor ($factor): $bigN ÷ $factor = $bn and $bigD ÷ $factor = $bd → $ans."
                        )
                    }
                    1 -> {
                        val d = listOf(2, 3, 4, 5, 6)[rng.nextInt(5)]
                        val n = rng.nextInt(1, d)
                        val (sn, sd) = simplify(n, d)
                        val divisor = rng.nextInt(2, 6)
                        val ans = fmtFrac(sn, sd * divisor)
                        val candidates = listOf(
                            fmtFrac(sn * divisor, sd),
                            fmtFrac(sn, sd + divisor),
                            fmtFrac(sn + 1, sd * divisor),
                            fmtFrac(sn, sd * (divisor + 1))
                        )
                        MathQuestion(
                            id = nextId("fop"),
                            categoryId = "fraction_operations",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Divide this fraction by the whole number (simplest form):",
                            expression = "$sn/$sd ÷ $divisor = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = distinctFractionChoices(ans, candidates, rng),
                            explanation = "Dividing by $divisor splits each part into $divisor smaller pieces: $sn/($sd × $divisor) = $ans."
                        )
                    }
                    else -> {
                        // Find the whole from a known fraction (UK SATs staple)
                        val d = listOf(3, 4, 5, 6, 7, 8)[rng.nextInt(6)]
                        val n = rng.nextInt(2, d)
                        val (sn, sd) = simplify(n, d)
                        val unitPart = rng.nextInt(3, 14)
                        val given = sn * unitPart
                        val whole = sd * unitPart
                        MathQuestion(
                            id = nextId("fop"),
                            categoryId = "fraction_operations",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                            prompt = "Find the whole number from the fraction",
                            focusText = "$sn/$sd of a mystery number is $given. What is the whole number?",
                            expression = "$sn/$sd of ? = $given",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = whole.toString(),
                            explanation = "1/$sd is $given ÷ $sn = $unitPart, so the whole ($sd/$sd) is $unitPart × $sd = $whole."
                        )
                    }
                }
            }
        }
    }

    // ==================== 6. DECIMAL PLACE VALUE & OPS ====================

    fun generateDecimalMastery(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val tier = DifficultyPhasing.pickTier3(targetScale, rng)
        return when (level) {
            1 -> {
                // Low: tenths/hundredths digit value OR 2-digit n/100 -> 0.nn
                // Mid: single-digit n/100 -> 0.0n (zero placeholder) OR hundredths/thousandths digit value
                // High: thousandths digit value OR n/1000 -> 0.00n / 0.0nn
                when (tier) {
                    0 -> {
                        if (rng.nextBoolean()) {
                            val digits = (1..9).shuffled(rng).take(3)
                            val numStr = "${digits[0]}.${digits[1]}${digits[2]}"
                            val pos = rng.nextInt(1, 3)
                            val d = digits[pos]
                            val ans = if (pos == 1) "0.$d" else "0.0$d"
                            val placeName = if (pos == 1) "tenths" else "hundredths"
                            val choices = listOf("$d", "0.$d", "0.0$d", "0.00$d").shuffled(rng)
                            MathQuestion(
                                id = nextId("decm"),
                                categoryId = "decimal_mastery",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.18, targetScale),
                                prompt = "Find the place value of the digit",
                                focusText = "What is the value of the digit $d?",
                                expression = numStr,
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = ans,
                                choices = choices,
                                explanation = "The digit $d is in the $placeName column, so its value is $ans."
                            )
                        } else {
                            val n = rng.nextInt(11, 99).let { if (it % 10 == 0) it + 3 else it }
                            MathQuestion(
                                id = nextId("decm"),
                                categoryId = "decimal_mastery",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                                prompt = "Write this fraction as a decimal:",
                                expression = "$n/100",
                                inputMode = InputMode.NUMBER_PAD,
                                allowDecimal = true,
                                correctAnswer = "0.$n",
                                explanation = "$n hundredths = 0.$n."
                            )
                        }
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val digits = (1..9).shuffled(rng).take(4)
                            val numStr = "${digits[0]}.${digits[1]}${digits[2]}${digits[3]}"
                            val pos = rng.nextInt(2, 4)
                            val d = digits[pos]
                            val ans = if (pos == 2) "0.0$d" else "0.00$d"
                            val placeName = if (pos == 2) "hundredths" else "thousandths"
                            val choices = listOf("$d", "0.$d", "0.0$d", "0.00$d").shuffled(rng)
                            MathQuestion(
                                id = nextId("decm"),
                                categoryId = "decimal_mastery",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                prompt = "Find the place value of the digit",
                                focusText = "What is the value of the digit $d?",
                                expression = numStr,
                                inputMode = InputMode.MULTIPLE_CHOICE,
                                correctAnswer = ans,
                                choices = choices,
                                explanation = "The digit $d is in the $placeName column, so its value is $ans."
                            )
                        } else {
                            val n = rng.nextInt(1, 10)
                            MathQuestion(
                                id = nextId("decm"),
                                categoryId = "decimal_mastery",
                                level = 1,
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Write this fraction as a decimal:",
                                expression = "$n/100",
                                inputMode = InputMode.NUMBER_PAD,
                                allowDecimal = true,
                                correctAnswer = "0.0$n",
                                explanation = "$n hundredths is 0.0$n (2 decimal places)."
                            )
                        }
                    }
                    else -> {
                        val n = rng.nextInt(1, 99).let { if (it % 10 == 0) it + 4 else it }
                        val dec = if (n < 10) "0.00$n" else "0.0$n"
                        MathQuestion(
                            id = nextId("decm"),
                            categoryId = "decimal_mastery",
                            level = 1,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Write this fraction as a decimal:",
                            expression = "$n/1000",
                            inputMode = InputMode.NUMBER_PAD,
                            allowDecimal = true,
                            correctAnswer = dec,
                            explanation = "$n thousandths = $dec (3 decimal places)."
                        )
                    }
                }
            }
            2 -> {
                // Comparing & ordering decimals: Low = distinct tenths (1dp), Mid = mixed 1dp/2dp, High = 2dp/3dp zero-placeholder traps
                val w = rng.nextInt(0, 6)
                val set = when (tier) {
                    0 -> {
                        val tenths = (1..9).shuffled(rng).take(4)
                        tenths.map { "$w.$it" }
                    }
                    1 -> {
                        val d1 = rng.nextInt(1, 9)
                        val d2 = ((d1 + rng.nextInt(1, 6)) % 9) + 1
                        listOf("$w.$d1", "$w.${d1}${d2}", "$w.0${d2}", "$w.$d2")
                            .distinctBy { it.toDouble() }
                            .let { list ->
                                val m = list.toMutableList()
                                var extra = 1
                                while (m.size < 4) {
                                    val cand = "$w.${d2}$extra"
                                    if (m.none { abs(it.toDouble() - cand.toDouble()) < 1e-6 }) m.add(cand)
                                    extra++
                                }
                                m
                            }
                    }
                    else -> {
                        val d1 = rng.nextInt(1, 9)
                        val d2 = ((d1 + rng.nextInt(1, 6)) % 9) + 1
                        listOf("$w.$d1", "$w.${d1}${d2}", "$w.0${d1}${d2}", "$w.${d2}${d1}")
                            .distinctBy { it.toDouble() }
                            .let { list ->
                                val m = list.toMutableList()
                                var extra = 1
                                while (m.size < 4) {
                                    val cand = "$w.${d1}0$extra"
                                    if (m.none { abs(it.toDouble() - cand.toDouble()) < 1e-6 }) m.add(cand)
                                    extra++
                                }
                                m
                            }
                    }
                }
                val askLargest = rng.nextBoolean()
                val best = if (askLargest) set.maxBy { it.toDouble() } else set.minBy { it.toDouble() }
                val baseFrac = when (tier) {
                    0 -> 0.20
                    1 -> 0.54
                    else -> 0.86
                }
                MathQuestion(
                    id = nextId("decm"),
                    categoryId = "decimal_mastery",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(baseFrac, targetScale),
                    prompt = "Compare the decimals",
                    focusText = if (askLargest) "Which decimal is the LARGEST?" else "Which decimal is the SMALLEST?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = best,
                    choices = set.shuffled(rng),
                    explanation = "Compare tenths first, then hundredths, then thousandths: $best is the ${if (askLargest) "largest" else "smallest"}."
                )
            }
            3 -> {
                // Rounding decimals: Low = 1dp to whole, Mid = 2dp to whole, High = 2dp to 1dp
                when (tier) {
                    0 -> {
                        val whole = rng.nextInt(1, 16)
                        val tenth = rng.nextInt(1, 10)
                        val display = "$whole.$tenth"
                        val ans = if (tenth >= 5) whole + 1 else whole
                        MathQuestion(
                            id = nextId("decm"),
                            categoryId = "decimal_mastery",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                            prompt = "Round the decimal",
                            focusText = "Round to the nearest WHOLE number",
                            expression = display,
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "The tenths digit is $tenth (${if (tenth >= 5) "5 or more → round up" else "less than 5 → round down"}), so $display rounds to $ans."
                        )
                    }
                    1 -> {
                        val whole = rng.nextInt(5, 28)
                        val tenth = rng.nextInt(1, 10)
                        val hundredth = rng.nextInt(1, 10)
                        val display = "$whole.$tenth$hundredth"
                        val ans = if (tenth >= 5) whole + 1 else whole
                        MathQuestion(
                            id = nextId("decm"),
                            categoryId = "decimal_mastery",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Round the decimal",
                            focusText = "Round to the nearest WHOLE number",
                            expression = display,
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Look at the tenths digit ($tenth): ${if (tenth >= 5) "5 or more → round up" else "less than 5 → round down"}, so $display rounds to $ans."
                        )
                    }
                    else -> {
                        val whole = rng.nextInt(1, 18)
                        val tenth = rng.nextInt(0, 9)
                        val hundredth = rng.nextInt(1, 10)
                        val display = "$whole.$tenth$hundredth"
                        val newTenth = if (hundredth >= 5) tenth + 1 else tenth
                        val ans = "$whole.$newTenth"
                        MathQuestion(
                            id = nextId("decm"),
                            categoryId = "decimal_mastery",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Round the decimal",
                            focusText = "Round to 1 decimal place (nearest tenth)",
                            expression = display,
                            inputMode = InputMode.NUMBER_PAD,
                            allowDecimal = true,
                            correctAnswer = ans,
                            explanation = "Look at the hundredths digit ($hundredth). It is ${if (hundredth >= 5) "5 or more, so round up" else "under 5, so keep $tenth"} → $ans."
                        )
                    }
                }
            }
            4 -> {
                // Complements to 1 & 2 d.p. decimal addition/subtraction (UK Y5)
                // Low: friendly complements to 1 (multiples of 0.05)
                // Mid: arbitrary hundredths complements to 1
                // High: 2 d.p. addition & subtraction
                when (tier) {
                    0 -> {
                        val hundredths = rng.nextInt(1, 19) * 5
                        val a = hundredths / 100.0
                        val ans = (100 - hundredths) / 100.0
                        MathQuestion(
                            id = nextId("decm"),
                            categoryId = "decimal_mastery",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                            prompt = "Find the decimal complement to 1",
                            expression = "${fmtDec(a)} + ? = 1",
                            inputMode = InputMode.NUMBER_PAD,
                            allowDecimal = true,
                            correctAnswer = fmtDec(ans),
                            explanation = "100 hundredths − $hundredths hundredths = ${100 - hundredths} hundredths = ${fmtDec(ans)}."
                        )
                    }
                    1 -> {
                        val hundredths = rng.nextInt(11, 95).let { if (it % 5 == 0) it + 2 else it }
                        val a = hundredths / 100.0
                        val ans = (100 - hundredths) / 100.0
                        MathQuestion(
                            id = nextId("decm"),
                            categoryId = "decimal_mastery",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Find the decimal complement to 1",
                            expression = "${fmtDec(a)} + ? = 1",
                            inputMode = InputMode.NUMBER_PAD,
                            allowDecimal = true,
                            correctAnswer = fmtDec(ans),
                            explanation = "100 hundredths − $hundredths hundredths = ${100 - hundredths} hundredths = ${fmtDec(ans)}."
                        )
                    }
                    else -> {
                        val aH = rng.nextInt(125, 895).let { if (it % 10 == 0) it + rng.nextInt(1, 9) else it }
                        val bH = rng.nextInt(115, 485).let { if (it % 10 == 0) it + rng.nextInt(1, 9) else it }
                        val add = rng.nextBoolean() || aH <= bH
                        val resH = if (add) aH + bH else aH - bH
                        val op = if (add) "+" else "−"
                        MathQuestion(
                            id = nextId("decm"),
                            categoryId = "decimal_mastery",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Work out this decimal calculation:",
                            expression = "${fmtDec(aH / 100.0)} $op ${fmtDec(bH / 100.0)} = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            allowDecimal = true,
                            correctAnswer = fmtDec(resH / 100.0),
                            explanation = "Line up the decimal points: ${fmtDec(aH / 100.0)} $op ${fmtDec(bH / 100.0)} = ${fmtDec(resH / 100.0)}."
                        )
                    }
                }
            }
            else -> {
                // Multiply & divide decimals by whole numbers (UK Y6)
                // Low: 1dp × small whole (2..5)
                // Mid: 1dp ÷ small whole (2..5) OR 1dp × larger whole (6..9)
                // High: 2dp × whole OR 1dp ÷ larger whole (6..9)
                when (tier) {
                    0 -> {
                        val m = rng.nextInt(2, 6)
                        val tenths = rng.nextInt(3, 29).let { if (it % 10 == 0) it + 3 else it }
                        val a = tenths / 10.0
                        val ans = (tenths * m) / 10.0
                        MathQuestion(
                            id = nextId("decm"),
                            categoryId = "decimal_mastery",
                            level = 5,
                            relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                            prompt = "Multiply the decimal",
                            expression = "${fmtDec(a)} × $m = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            allowDecimal = true,
                            correctAnswer = fmtDec(ans),
                            explanation = "$tenths × $m = ${tenths * m}, then put 1 decimal place back → ${fmtDec(ans)}."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val m = rng.nextInt(6, 10)
                            val tenths = rng.nextInt(12, 49).let { if (it % 10 == 0) it + 3 else it }
                            val a = tenths / 10.0
                            val ans = (tenths * m) / 10.0
                            MathQuestion(
                                id = nextId("decm"),
                                categoryId = "decimal_mastery",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Multiply the decimal",
                                expression = "${fmtDec(a)} × $m = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                allowDecimal = true,
                                correctAnswer = fmtDec(ans),
                                explanation = "$tenths × $m = ${tenths * m}, then put 1 decimal place back → ${fmtDec(ans)}."
                            )
                        } else {
                            val divisor = rng.nextInt(2, 6)
                            val qTenths = rng.nextInt(4, 29).let { if (it % 10 == 0) it + 3 else it }
                            val dividendTenths = qTenths * divisor
                            val dividend = dividendTenths / 10.0
                            val ans = qTenths / 10.0
                            MathQuestion(
                                id = nextId("decm"),
                                categoryId = "decimal_mastery",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Divide the decimal",
                                expression = "${fmtDec(dividend)} ÷ $divisor = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                allowDecimal = true,
                                correctAnswer = fmtDec(ans),
                                explanation = "$dividendTenths tenths ÷ $divisor = $qTenths tenths = ${fmtDec(ans)}."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val hundredths = rng.nextInt(105, 395).let { if (it % 10 == 0) it + 4 else it }
                            val mSmall = rng.nextInt(2, 6)
                            val a = hundredths / 100.0
                            val ans = (hundredths * mSmall) / 100.0
                            MathQuestion(
                                id = nextId("decm"),
                                categoryId = "decimal_mastery",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                                prompt = "Multiply the decimal",
                                expression = "${fmtDec(a)} × $mSmall = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                allowDecimal = true,
                                correctAnswer = fmtDec(ans),
                                explanation = "$hundredths × $mSmall = ${hundredths * mSmall}, then place 2 decimal places → ${fmtDec(ans)}."
                            )
                        } else {
                            val divisor = rng.nextInt(6, 10)
                            val qTenths = rng.nextInt(12, 39).let { if (it % 10 == 0) it + 3 else it }
                            val dividendTenths = qTenths * divisor
                            val dividend = dividendTenths / 10.0
                            val ans = qTenths / 10.0
                            MathQuestion(
                                id = nextId("decm"),
                                categoryId = "decimal_mastery",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Divide the decimal",
                                expression = "${fmtDec(dividend)} ÷ $divisor = ?",
                                inputMode = InputMode.NUMBER_PAD,
                                allowDecimal = true,
                                correctAnswer = fmtDec(ans),
                                explanation = "$dividendTenths tenths ÷ $divisor = $qTenths tenths = ${fmtDec(ans)}."
                            )
                        }
                    }
                }
            }
        }
    }

    // ==================== 7. COMPOSITE AREA, TRIANGLES & UNITS ====================

    fun generateAreaPerimeterPlus(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val tier = DifficultyPhasing.pickTier3(targetScale, rng)
        return when (level) {
            1 -> {
                // Rectilinear L-shape perimeter: Low = small & all dims shown, Mid = medium & shown, High = larger & hidden inner dims
                val totalW = when (tier) {
                    0 -> rng.nextInt(6, 10)
                    1 -> rng.nextInt(9, 13)
                    else -> rng.nextInt(10, 15)
                }
                val totalH = when (tier) {
                    0 -> rng.nextInt(5, 9)
                    1 -> rng.nextInt(7, 11)
                    else -> rng.nextInt(8, 13)
                }
                val cutW = rng.nextInt(2, (totalW - 2).coerceAtLeast(3))
                val cutH = rng.nextInt(2, (totalH - 2).coerceAtLeast(3))
                val perim = 2 * (totalW + totalH)
                val hideInner = tier == 2
                val baseFrac = when (tier) {
                    0 -> 0.20
                    1 -> 0.52
                    else -> 0.86
                }
                MathQuestion(
                    id = nextId("ap"),
                    categoryId = "area_perimeter_plus",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(baseFrac, targetScale),
                    prompt = "Find the total PERIMETER of this rectilinear L-shape:",
                    visual = QuestionVisual.RectilinearLShapeDiagram(
                        totalWidth = totalW,
                        totalHeight = totalH,
                        cutWidth = cutW,
                        cutHeight = cutH,
                        hideInnerDims = hideInner,
                        emphasisePerimeter = true
                    ),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = perim.toString(),
                    unitSuffix = "cm",
                    explanation = "Add all 6 sides: $totalW + $totalH + ${totalW - cutW} + $cutH + $cutW + ${totalH - cutH} = $perim cm."
                )
            }
            2 -> {
                // Rectilinear L-shape area: Low = small & shown, Mid = medium & shown, High = larger & hidden inner dims
                val totalW = when (tier) {
                    0 -> rng.nextInt(6, 9)
                    1 -> rng.nextInt(8, 11)
                    else -> rng.nextInt(9, 13)
                }
                val totalH = when (tier) {
                    0 -> rng.nextInt(5, 9)
                    1 -> rng.nextInt(7, 10)
                    else -> rng.nextInt(8, 12)
                }
                val cutW = rng.nextInt(2, (totalW - 2).coerceAtLeast(3))
                val cutH = rng.nextInt(2, (totalH - 2).coerceAtLeast(3))
                val area = totalW * totalH - cutW * cutH
                val hideInner = tier == 2
                val baseFrac = when (tier) {
                    0 -> 0.20
                    1 -> 0.54
                    else -> 0.86
                }
                MathQuestion(
                    id = nextId("ap"),
                    categoryId = "area_perimeter_plus",
                    level = 2,
                    relativeScale = DifficultyPhasing.calibratedScale(baseFrac, targetScale),
                    prompt = "Find the total AREA of this rectilinear L-shape:",
                    visual = QuestionVisual.RectilinearLShapeDiagram(
                        totalWidth = totalW,
                        totalHeight = totalH,
                        cutWidth = cutW,
                        cutHeight = cutH,
                        hideInnerDims = hideInner,
                        emphasiseArea = true
                    ),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = area.toString(),
                    unitSuffix = "cm²",
                    explanation = "Full rectangle ($totalW × $totalH = ${totalW * totalH}) minus cut-out ($cutW × $cutH = ${cutW * cutH}) = $area cm²."
                )
            }
            3 -> {
                // Area of triangles = ½ × base × height: Low = right-angled small even base, Mid = medium, High = non-right larger dims
                val (base, height, isRight, baseFrac) = when (tier) {
                    0 -> {
                        val b = listOf(4, 6, 8, 10)[rng.nextInt(4)]
                        val h = rng.nextInt(3, 7)
                        listOf(b, h, 1, 20)
                    }
                    1 -> {
                        val b = rng.nextInt(6, 12)
                        val h = if (b % 2 == 0) rng.nextInt(4, 10) else rng.nextInt(2, 5) * 2
                        listOf(b, h, if (rng.nextBoolean()) 1 else 0, 54)
                    }
                    else -> {
                        val b = rng.nextInt(9, 15)
                        val h = if (b % 2 == 0) rng.nextInt(6, 12) else rng.nextInt(3, 7) * 2
                        listOf(b, h, 0, 86)
                    }
                }
                val area = (base * height) / 2
                MathQuestion(
                    id = nextId("ap"),
                    categoryId = "area_perimeter_plus",
                    level = 3,
                    relativeScale = DifficultyPhasing.calibratedScale(baseFrac / 100.0, targetScale),
                    prompt = "Find the AREA of this triangle:",
                    visual = QuestionVisual.TriangleAreaDiagram(base = base, height = height, isRightAngled = isRight == 1),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = area.toString(),
                    unitSuffix = "cm²",
                    explanation = "Area of a triangle = ½ × base × height = ½ × $base × $height = $area cm²."
                )
            }
            4 -> {
                // Area of parallelograms + same area different perimeter:
                // Low = parallelogram without slant distractor (small), Mid = same-area diff-perimeter or medium parallelogram, High = parallelogram WITH slant-side distractor
                when (tier) {
                    0 -> {
                        val base = rng.nextInt(4, 10)
                        val height = rng.nextInt(3, 8)
                        val area = base * height
                        MathQuestion(
                            id = nextId("ap"),
                            categoryId = "area_perimeter_plus",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                            prompt = "Find the AREA of this parallelogram (use perpendicular height):",
                            visual = QuestionVisual.ParallelogramAreaDiagram(base = base, height = height, slantSide = null),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = area.toString(),
                            unitSuffix = "cm²",
                            explanation = "Area of a parallelogram = base × perpendicular height = $base × $height = $area cm²."
                        )
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val pairs = listOf(
                                Triple(24, 6 to 4, 8 to 3),
                                Triple(24, 12 to 2, 6 to 4),
                                Triple(36, 9 to 4, 12 to 3),
                                Triple(36, 6 to 6, 9 to 4),
                                Triple(18, 6 to 3, 9 to 2),
                                Triple(20, 5 to 4, 10 to 2)
                            )
                            val (area, r1, r2) = pairs[rng.nextInt(pairs.size)]
                            val p2 = 2 * (r2.first + r2.second)
                            MathQuestion(
                                id = nextId("ap"),
                                categoryId = "area_perimeter_plus",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Compare area and perimeter",
                                focusText = "Two rectangles both have an area of $area cm². Rectangle A is ${r1.first} cm × ${r1.second} cm. Rectangle B is ${r2.first} cm × ${r2.second} cm. What is the PERIMETER of Rectangle B?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = p2.toString(),
                                unitSuffix = "cm",
                                explanation = "Shapes with the same area can have different perimeters! Perimeter of B = 2 × (${r2.first} + ${r2.second}) = $p2 cm."
                            )
                        } else {
                            val base = rng.nextInt(7, 13)
                            val height = rng.nextInt(5, 10)
                            val area = base * height
                            MathQuestion(
                                id = nextId("ap"),
                                categoryId = "area_perimeter_plus",
                                level = 4,
                                relativeScale = DifficultyPhasing.calibratedScale(0.52, targetScale),
                                prompt = "Find the AREA of this parallelogram (use perpendicular height):",
                                visual = QuestionVisual.ParallelogramAreaDiagram(base = base, height = height, slantSide = null),
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = area.toString(),
                                unitSuffix = "cm²",
                                explanation = "Area of a parallelogram = base × perpendicular height = $base × $height = $area cm²."
                            )
                        }
                    }
                    else -> {
                        val base = rng.nextInt(6, 14)
                        val height = rng.nextInt(4, 11)
                        val slant = height + rng.nextInt(1, 4)
                        val area = base * height
                        MathQuestion(
                            id = nextId("ap"),
                            categoryId = "area_perimeter_plus",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Find the AREA of this parallelogram (use perpendicular height):",
                            visual = QuestionVisual.ParallelogramAreaDiagram(base = base, height = height, slantSide = slant),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = area.toString(),
                            unitSuffix = "cm²",
                            explanation = "Area of a parallelogram = base × perpendicular height = $base × $height = $area cm² (ignore the slanted side!)."
                        )
                    }
                }
            }
            else -> {
                // Metric <-> Imperial approximate conversions (UK Y5/Y6 statutory)
                // Low: feet -> inches OR simple miles -> km
                // Mid: inches -> cm (×2.5) OR larger miles -> km
                // High: reverse km -> miles OR kg -> lb (×2.2)
                when (tier) {
                    0 -> {
                        if (rng.nextBoolean()) {
                            val feet = rng.nextInt(2, 10)
                            val inches = feet * 12
                            MathQuestion(
                                id = nextId("ap"),
                                categoryId = "area_perimeter_plus",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.18, targetScale),
                                prompt = "Convert between imperial units",
                                focusText = "12 inches = 1 foot",
                                expression = "$feet ft = ? inches",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = inches.toString(),
                                unitSuffix = "in",
                                explanation = "$feet × 12 = $inches inches."
                            )
                        } else {
                            val mult = rng.nextInt(2, 7)
                            val miles = mult * 5
                            val km = mult * 8
                            MathQuestion(
                                id = nextId("ap"),
                                categoryId = "area_perimeter_plus",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                                prompt = "Convert between metric and imperial units",
                                focusText = "Rule: 5 miles ≈ 8 km (≈ means 'about')",
                                expression = "$miles miles ≈ ? km",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = km.toString(),
                                unitSuffix = "km",
                                explanation = "$miles ÷ 5 = $mult groups, and $mult × 8 = $km km."
                            )
                        }
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val inches = listOf(2, 4, 6, 8, 10, 12, 14, 16, 20)[rng.nextInt(9)]
                            val cm = (inches * 2.5).roundToInt()
                            MathQuestion(
                                id = nextId("ap"),
                                categoryId = "area_perimeter_plus",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Convert between metric and imperial units",
                                focusText = "Rule: 1 inch ≈ 2.5 cm (≈ means 'about')",
                                expression = "$inches inches ≈ ? cm",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = cm.toString(),
                                unitSuffix = "cm",
                                explanation = "$inches × 2.5 = $cm cm."
                            )
                        } else {
                            val mult = rng.nextInt(6, 13)
                            val miles = mult * 5
                            val km = mult * 8
                            MathQuestion(
                                id = nextId("ap"),
                                categoryId = "area_perimeter_plus",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Convert between metric and imperial units",
                                focusText = "Use 5 miles ≈ 8 km",
                                expression = "$miles miles ≈ ? km",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = km.toString(),
                                unitSuffix = "km",
                                explanation = "$miles ÷ 5 = $mult groups, and $mult × 8 = $km km."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val mult = rng.nextInt(3, 13)
                            val miles = mult * 5
                            val km = mult * 8
                            MathQuestion(
                                id = nextId("ap"),
                                categoryId = "area_perimeter_plus",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.84, targetScale),
                                prompt = "Convert between metric and imperial units",
                                focusText = "Use 5 miles ≈ 8 km",
                                expression = "$km km ≈ ? miles",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = miles.toString(),
                                unitSuffix = "miles",
                                explanation = "$km ÷ 8 = $mult groups, and $mult × 5 = $miles miles."
                            )
                        } else {
                            val kg = listOf(5, 10, 15, 20, 25, 30)[rng.nextInt(6)]
                            val lb = (kg * 2.2).roundToInt()
                            MathQuestion(
                                id = nextId("ap"),
                                categoryId = "area_perimeter_plus",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Convert between metric and imperial units",
                                focusText = "Use 1 kg ≈ 2.2 pounds (lb)",
                                expression = "$kg kg ≈ ? lb",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = lb.toString(),
                                unitSuffix = "lb",
                                explanation = "$kg × 2.2 = $lb lb."
                            )
                        }
                    }
                }
            }
        }
    }

    // ==================== 8. RATIO, PROPORTION & SCALE (Y6) ====================

    fun generateRatioProportion(level: Int, targetScale: Double, rng: Random): MathQuestion {
        val tier = DifficultyPhasing.pickTier3(targetScale, rng)
        return when (level) {
            1 -> {
                // Simplifying ratios: Low = friendly pairs & factor 2..3 direct, Mid = medium pairs & factor 3..5, High = harder pairs & factor 4..8 word problem
                val basePairs = when (tier) {
                    0 -> listOf(1 to 2, 1 to 3, 2 to 3, 1 to 4, 3 to 4)
                    1 -> listOf(2 to 3, 3 to 4, 2 to 5, 3 to 5, 4 to 5)
                    else -> listOf(3 to 5, 4 to 5, 3 to 7, 5 to 6, 2 to 7)
                }
                val (a, b) = basePairs[rng.nextInt(basePairs.size)]
                val factor = when (tier) {
                    0 -> rng.nextInt(2, 4)
                    1 -> rng.nextInt(3, 6)
                    else -> rng.nextInt(4, 9)
                }
                val bigA = a * factor
                val bigB = b * factor
                val ans = "$a:$b"
                val distractors = listOf(
                    "$b:$a",
                    "$a:${b + 1}",
                    "${a + 1}:$b",
                    "${a + 1}:${b + 2}",
                    "$a:${b + 2}"
                ).filter { c ->
                    val p = c.split(':').map { it.toInt() }
                    val (sa, sb) = simplify(p[0], p[1])
                    "$sa:$sb" != ans
                }.distinct().take(3)
                val choices = (distractors + ans).shuffled(rng)
                val useWord = when (tier) {
                    0 -> false
                    1 -> rng.nextBoolean()
                    else -> rng.nextInt(3) != 0
                }
                val focus = if (useWord) {
                    "A pond has $bigA green frogs and $bigB golden frogs. Find the ratio of green to golden frogs in simplest form."
                } else {
                    null
                }
                val baseFrac = when (tier) {
                    0 -> 0.20
                    1 -> 0.54
                    else -> 0.86
                }
                MathQuestion(
                    id = nextId("rat"),
                    categoryId = "ratio_proportion",
                    level = 1,
                    relativeScale = DifficultyPhasing.calibratedScale(baseFrac, targetScale),
                    prompt = "Write the ratio in its simplest form",
                    focusText = focus,
                    expression = "$bigA : $bigB",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = ans,
                    choices = choices,
                    explanation = "Divide both parts by their highest common factor ($factor): $bigA ÷ $factor = $a and $bigB ÷ $factor = $b → $ans."
                )
            }
            2 -> {
                // Direct proportion & recipe scaling (Unitary Method)
                // Low: simple unit cost small numbers
                // Mid: recipe scaling with friendly serves (2,4,5) & round amounts
                // High: harder recipe scaling (serves 3,6) or larger unit cost
                when (tier) {
                    0 -> {
                        val baseQty = rng.nextInt(2, 5)
                        val unitCost = rng.nextInt(2, 6)
                        val targetQty = rng.nextInt(3, 8).let { if (it == baseQty) it + 2 else it }
                        val givenCost = baseQty * unitCost
                        val ans = targetQty * unitCost
                        val item = listOf("notebooks", "pencils", "tickets", "stickers", "badges")[rng.nextInt(5)]
                        MathQuestion(
                            id = nextId("rat"),
                            categoryId = "ratio_proportion",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                            prompt = "Solve the proportion problem",
                            focusText = "$baseQty $item cost £$givenCost. How many pounds do $targetQty $item cost?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            unitPrefix = "£",
                            explanation = "1 item costs £$givenCost ÷ $baseQty = £$unitCost. So $targetQty cost $targetQty × £$unitCost = £$ans."
                        )
                    }
                    1 -> {
                        val baseServes = listOf(2, 4, 5)[rng.nextInt(3)]
                        val perOne = listOf(10, 20, 25, 50)[rng.nextInt(4)]
                        val targetServes = (baseServes + rng.nextInt(1, 5)).let { if (it == baseServes) it + 2 else it }
                        val givenAmount = baseServes * perOne
                        val ans = targetServes * perOne
                        val items = listOf("flour" to "g", "sugar" to "g", "milk" to "ml", "oats" to "g")
                        val (ingredient, unit) = items[rng.nextInt(items.size)]
                        MathQuestion(
                            id = nextId("rat"),
                            categoryId = "ratio_proportion",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Scale the recipe",
                            focusText = "A recipe for $baseServes people uses $givenAmount $unit of $ingredient. How much $ingredient is needed for $targetServes people?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            unitSuffix = unit,
                            explanation = "For 1 person: $givenAmount ÷ $baseServes = $perOne $unit. For $targetServes people: $perOne × $targetServes = $ans $unit."
                        )
                    }
                    else -> {
                        val baseServes = listOf(3, 6, 4)[rng.nextInt(3)]
                        val perOne = listOf(15, 25, 30, 40, 60)[rng.nextInt(5)]
                        val targetServes = (baseServes + rng.nextInt(2, 7)).let { if (it == baseServes) it + 2 else it }
                        val givenAmount = baseServes * perOne
                        val ans = targetServes * perOne
                        val items = listOf("flour" to "g", "sugar" to "g", "milk" to "ml", "oats" to "g")
                        val (ingredient, unit) = items[rng.nextInt(items.size)]
                        MathQuestion(
                            id = nextId("rat"),
                            categoryId = "ratio_proportion",
                            level = 2,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Scale the recipe",
                            focusText = "A recipe for $baseServes people uses $givenAmount $unit of $ingredient. How much $ingredient is needed for $targetServes people?",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            unitSuffix = unit,
                            explanation = "For 1 person: $givenAmount ÷ $baseServes = $perOne $unit. For $targetServes people: $perOne × $targetServes = $ans $unit."
                        )
                    }
                }
            }
            3 -> {
                // Sharing a total in a ratio: Low = 2-part small, Mid = 2-part larger, High = 3-part ratio
                when (tier) {
                    0 -> {
                        val a = rng.nextInt(1, 4)
                        val b = rng.nextInt(a + 1, 6)
                        val partValue = rng.nextInt(2, 8)
                        val total = (a + b) * partValue
                        val askLarger = rng.nextBoolean()
                        val ans = if (askLarger) b * partValue else a * partValue
                        MathQuestion(
                            id = nextId("rat"),
                            categoryId = "ratio_proportion",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                            prompt = "Share an amount in a ratio",
                            focusText = "Find the ${if (askLarger) "LARGER" else "SMALLER"} share",
                            expression = "Share $total in ratio $a : $b",
                            visual = QuestionVisual.BarModelDiagram(
                                totalLabel = total.toString(),
                                leftParts = a,
                                rightParts = b,
                                leftLabel = if (!askLarger) "?" else "A",
                                rightLabel = if (askLarger) "?" else "B"
                            ),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Total parts = $a + $b = ${a + b}. 1 part = $total ÷ ${a + b} = $partValue. Answer = ${if (askLarger) b else a} × $partValue = $ans."
                        )
                    }
                    1 -> {
                        val a = rng.nextInt(2, 6)
                        val b = rng.nextInt(a + 1, 9)
                        val partValue = rng.nextInt(5, 15)
                        val total = (a + b) * partValue
                        val askLarger = rng.nextBoolean()
                        val ans = if (askLarger) b * partValue else a * partValue
                        MathQuestion(
                            id = nextId("rat"),
                            categoryId = "ratio_proportion",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Share an amount in a ratio",
                            focusText = "Find the ${if (askLarger) "LARGER" else "SMALLER"} share",
                            expression = "Share $total in ratio $a : $b",
                            visual = QuestionVisual.BarModelDiagram(
                                totalLabel = total.toString(),
                                leftParts = a,
                                rightParts = b,
                                leftLabel = if (!askLarger) "?" else "A",
                                rightLabel = if (askLarger) "?" else "B"
                            ),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Total parts = $a + $b = ${a + b}. 1 part = $total ÷ ${a + b} = $partValue. Answer = ${if (askLarger) b else a} × $partValue = $ans."
                        )
                    }
                    else -> {
                        val triples = listOf(Triple(1, 2, 3), Triple(1, 2, 5), Triple(2, 3, 5), Triple(1, 3, 4), Triple(2, 3, 4))
                        val (a, b, c) = triples[rng.nextInt(triples.size)]
                        val sum = a + b + c
                        val partVal = rng.nextInt(3, 12)
                        val total = sum * partVal
                        val pick = rng.nextInt(3)
                        val (label, mult) = listOf("smallest" to a, "middle" to b, "largest" to c)[pick]
                        val ans = mult * partVal
                        MathQuestion(
                            id = nextId("rat"),
                            categoryId = "ratio_proportion",
                            level = 3,
                            relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                            prompt = "Share an amount in a ratio",
                            focusText = "Find the $label share of beads",
                            expression = "Share $total in ratio $a : $b : $c",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Total parts = $a + $b + $c = $sum. 1 part = $total ÷ $sum = $partVal. $mult × $partVal = $ans."
                        )
                    }
                }
            }
            4 -> {
                // Given one part OR difference between parts (UK Y6 SATs staple)
                // Low = given 1 part find other part, Mid = given 1 part find total, High = given difference between parts
                val a = rng.nextInt(2, 6)
                val b = a + rng.nextInt(1, 5)
                when (tier) {
                    0 -> {
                        val partVal = rng.nextInt(3, 9)
                        val givenA = a * partVal
                        val ans = b * partVal
                        MathQuestion(
                            id = nextId("rat"),
                            categoryId = "ratio_proportion",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.20, targetScale),
                            prompt = "Solve the ratio problem",
                            focusText = "There are $givenA blue counters. How many GREEN counters are there?",
                            expression = "Blue : Green = $a : $b",
                            visual = QuestionVisual.BarModelDiagram(
                                totalLabel = "?",
                                leftParts = a,
                                rightParts = b,
                                leftLabel = "Blue ($givenA)",
                                rightLabel = "Green (?)"
                            ),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "$a parts = $givenA, so 1 part = $partVal. Green = $b × $partVal = $ans."
                        )
                    }
                    1 -> {
                        val partVal = rng.nextInt(4, 13)
                        val givenA = a * partVal
                        val ans = (a + b) * partVal
                        MathQuestion(
                            id = nextId("rat"),
                            categoryId = "ratio_proportion",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                            prompt = "Solve the ratio problem",
                            focusText = "There are $givenA blue counters. How many counters are there ALTOGETHER?",
                            expression = "Blue : Green = $a : $b",
                            visual = QuestionVisual.BarModelDiagram(
                                totalLabel = "?",
                                leftParts = a,
                                rightParts = b,
                                leftLabel = "Blue ($givenA)",
                                rightLabel = "Green"
                            ),
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "$a parts = $givenA, so 1 part = $partVal. Total = ${a + b} × $partVal = $ans."
                        )
                    }
                    else -> {
                        val partVal = rng.nextInt(3, 13)
                        val diffParts = b - a
                        val diffVal = diffParts * partVal
                        val askFirst = rng.nextBoolean()
                        val ans = if (askFirst) a * partVal else b * partVal
                        MathQuestion(
                            id = nextId("rat"),
                            categoryId = "ratio_proportion",
                            level = 4,
                            relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                            prompt = "Solve the ratio problem",
                            focusText = "Leo gets $diffVal MORE stickers than Maya. How many stickers does ${if (askFirst) "Maya" else "Leo"} get?",
                            expression = "Maya : Leo = $a : $b",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            explanation = "Difference in parts = $b − $a = $diffParts parts = $diffVal, so 1 part = $partVal. ${if (askFirst) "Maya gets $a × $partVal = $ans" else "Leo gets $b × $partVal = $ans"}."
                        )
                    }
                }
            }
            else -> {
                // Scale factors, similar shapes & map scales (UK Y6)
                // Low = find new length OR simple map real distance
                // Mid = find scale factor OR harder map real distance
                // High = find new perimeter after enlargement OR reverse map distance (km -> cm)
                when (tier) {
                    0 -> {
                        if (rng.nextBoolean()) {
                            val h = rng.nextInt(2, 7)
                            val w = h + rng.nextInt(1, 6)
                            val sf = rng.nextInt(2, 6)
                            val ans = w * sf
                            MathQuestion(
                                id = nextId("rat"),
                                categoryId = "ratio_proportion",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.18, targetScale),
                                prompt = "Use scale factors",
                                focusText = "A rectangle is $w cm long and $h cm wide. Make every side $sf times bigger (scale factor $sf). What is its NEW LENGTH?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                unitSuffix = "cm",
                                explanation = "$w cm × $sf = $ans cm."
                            )
                        } else {
                            val kmPerCm = listOf(2, 5, 10)[rng.nextInt(3)]
                            val mapCm = rng.nextInt(3, 11)
                            val realKm = mapCm * kmPerCm
                            MathQuestion(
                                id = nextId("rat"),
                                categoryId = "ratio_proportion",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.24, targetScale),
                                prompt = "Use the map scale",
                                focusText = "On a map, 1 cm represents $kmPerCm km. Two towns are $mapCm cm apart on the map. What is the real distance in km?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = realKm.toString(),
                                unitSuffix = "km",
                                explanation = "$mapCm × $kmPerCm = $realKm km."
                            )
                        }
                    }
                    1 -> {
                        if (rng.nextBoolean()) {
                            val orig = rng.nextInt(3, 12)
                            val sf = rng.nextInt(2, 8)
                            val enlarged = orig * sf
                            MathQuestion(
                                id = nextId("rat"),
                                categoryId = "ratio_proportion",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.54, targetScale),
                                prompt = "Find the scale factor",
                                focusText = "A triangle base grows from $orig cm to $enlarged cm (same shape). How many times bigger is it (scale factor)?",
                                expression = "$orig cm → $enlarged cm",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = sf.toString(),
                                explanation = "Scale factor = $enlarged ÷ $orig = $sf."
                            )
                        } else {
                            val kmPerCm = listOf(4, 20, 25)[rng.nextInt(3)]
                            val mapCm = rng.nextInt(3, 13)
                            val realKm = mapCm * kmPerCm
                            MathQuestion(
                                id = nextId("rat"),
                                categoryId = "ratio_proportion",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.56, targetScale),
                                prompt = "Use the map scale",
                                focusText = "On a map, 1 cm represents $kmPerCm km. Two towns are $mapCm cm apart on the map. What is the real distance in km?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = realKm.toString(),
                                unitSuffix = "km",
                                explanation = "$mapCm × $kmPerCm = $realKm km."
                            )
                        }
                    }
                    else -> {
                        if (rng.nextBoolean()) {
                            val w = rng.nextInt(3, 10)
                            val h = rng.nextInt(2, 8)
                            val sf = rng.nextInt(2, 6)
                            val ans = 2 * (w * sf + h * sf)
                            MathQuestion(
                                id = nextId("rat"),
                                categoryId = "ratio_proportion",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.86, targetScale),
                                prompt = "Use scale factors",
                                focusText = "A rectangle is $w cm long and $h cm wide. It is enlarged by scale factor $sf. What is its NEW PERIMETER?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = ans.toString(),
                                unitSuffix = "cm",
                                explanation = "New sides are ${w * sf} cm and ${h * sf} cm. Perimeter = 2 × (${w * sf} + ${h * sf}) = $ans cm."
                            )
                        } else {
                            val kmPerCm = listOf(2, 4, 5, 10, 20, 25)[rng.nextInt(6)]
                            val mapCm = rng.nextInt(3, 13)
                            val realKm = mapCm * kmPerCm
                            MathQuestion(
                                id = nextId("rat"),
                                categoryId = "ratio_proportion",
                                level = 5,
                                relativeScale = DifficultyPhasing.calibratedScale(0.88, targetScale),
                                prompt = "Use the map scale",
                                focusText = "On a map, 1 cm represents $kmPerCm km. Two towns are $realKm km apart. How many cm apart are they on the map?",
                                inputMode = InputMode.NUMBER_PAD,
                                correctAnswer = mapCm.toString(),
                                unitSuffix = "cm",
                                explanation = "$realKm ÷ $kmPerCm = $mapCm cm."
                            )
                        }
                    }
                }
            }
        }
    }
}
