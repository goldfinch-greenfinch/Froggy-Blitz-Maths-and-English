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
        return when (level) {
            1 -> {
                // Improper fractions <-> Mixed numbers (UK Y5)
                val den = listOf(2, 3, 4, 5, 6, 8)[rng.nextInt(6)]
                val whole = rng.nextInt(1, 5)
                val rem = rng.nextInt(1, den)
                val (sRem, sDen) = simplify(rem, den)
                val impNum = whole * sDen + sRem
                val toMixed = rng.nextBoolean()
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
                        relativeScale = 0.42,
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
                        relativeScale = 0.48,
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
                val pool = listOf(
                    1 to 2, 1 to 3, 2 to 3, 1 to 4, 3 to 4,
                    1 to 5, 2 to 5, 3 to 5, 4 to 5,
                    1 to 6, 5 to 6, 3 to 8, 5 to 8, 7 to 8,
                    5 to 12, 7 to 12, 11 to 12
                )
                if (rng.nextBoolean()) {
                    // Pick 4 fractions with strictly distinct values
                    val chosen = mutableListOf<Pair<Int, Int>>()
                    for (pair in pool.shuffled(rng)) {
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
                        relativeScale = 0.58,
                        prompt = if (askLargest) "Which of these fractions is the LARGEST?" else "Which of these fractions is the SMALLEST?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = chosen.map { "${it.first}/${it.second}" }.shuffled(rng),
                        explanation = "Convert to a common denominator (or decimals) to compare: $ans is the ${if (askLargest) "largest" else "smallest"}."
                    )
                } else {
                    val shuffled = pool.shuffled(rng)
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
                        relativeScale = 0.52,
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
                val variant = rng.nextInt(3)
                if (variant == 0) {
                    // One denominator is a multiple of the other
                    val d1 = listOf(2, 3, 4, 5, 6)[rng.nextInt(5)]
                    val mult = if (d1 <= 4) listOf(2, 3)[rng.nextInt(2)] else 2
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
                        relativeScale = 0.62,
                        prompt = "Calculate and simplify your answer:",
                        expression = "$firstStr $op $secondStr = ?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = distinctFractionChoices(ans, candidates, rng),
                        explanation = "Use common denominator $d2: $leftCommonNum/$d2 $op $rightCommonNum/$d2 gives $rn/$d2 = $ans."
                    )
                } else if (variant == 1) {
                    // Coprime unlike denominators (Y6)
                    val pairs = listOf(2 to 3, 3 to 4, 2 to 5, 3 to 5, 4 to 5)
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
                        relativeScale = 0.78,
                        prompt = "Use a common denominator to solve:",
                        expression = expr,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = distinctFractionChoices(ans, candidates, rng),
                        explanation = "Common denominator is $lcm ($aNum/$lcm and $bNum/$lcm), giving $rn/$lcm = $ans."
                    )
                } else {
                    // Mixed number addition/subtraction (same denominator)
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
                        relativeScale = 0.70,
                        prompt = "Add these mixed numbers:",
                        expression = "$w1 $n1/$den + $w2 $n2/$den = ?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = distinctFractionChoices(ans, candidates, rng),
                        explanation = "Add wholes ($w1 + $w2 = ${w1 + w2}) and fractions ($n1/$den + $n2/$den = ${n1 + n2}/$den), giving $ans."
                    )
                }
            }
            4 -> {
                // Multiplying fractions (Y5 fraction × whole, Y6 fraction × fraction)
                if (rng.nextBoolean()) {
                    val den = listOf(3, 4, 5, 6, 7, 8, 9, 10)[rng.nextInt(8)]
                    val num = rng.nextInt(1, den)
                    val (sn, sd) = simplify(num, den)
                    val mult = rng.nextInt(2, 7)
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
                        relativeScale = 0.62,
                        prompt = "Multiply the fraction by the whole number:",
                        expression = "$sn/$sd × $mult = ?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = distinctFractionChoices(ans, candidates, rng),
                        explanation = "Multiply the numerator by $mult: ($sn × $mult)/$sd = ${sn * mult}/$sd = $ans."
                    )
                } else {
                    val d1 = listOf(2, 3, 4, 5, 6)[rng.nextInt(5)]
                    val d2 = listOf(2, 3, 4, 5, 6)[rng.nextInt(5)]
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
                        relativeScale = 0.74,
                        prompt = "Multiply these two fractions (in simplest form):",
                        expression = "$sn1/$sd1 × $sn2/$sd2 = ?",
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = distinctFractionChoices(ans, candidates, rng),
                        explanation = "Multiply tops ($sn1 × $sn2 = $prodN) and bottoms ($sd1 × $sd2 = $prodD), which simplifies to $ans."
                    )
                }
            }
            else -> {
                // Y6: Divide fraction by whole number, simplify to lowest terms, or find the whole
                val variant = rng.nextInt(3)
                when (variant) {
                    0 -> {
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
                            relativeScale = 0.76,
                            prompt = "Divide this fraction by the whole number (simplest form):",
                            expression = "$sn/$sd ÷ $divisor = ?",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = distinctFractionChoices(ans, candidates, rng),
                            explanation = "Dividing by $divisor splits each part into $divisor smaller pieces: $sn/($sd × $divisor) = $ans."
                        )
                    }
                    1 -> {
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
                            relativeScale = 0.65,
                            prompt = "Simplify this fraction to its lowest terms:",
                            expression = "$bigN/$bigD",
                            inputMode = InputMode.MULTIPLE_CHOICE,
                            correctAnswer = ans,
                            choices = distinctFractionChoices(ans, candidates, rng),
                            explanation = "Divide top and bottom by their highest common factor ($factor): $bigN ÷ $factor = $bn and $bigD ÷ $factor = $bd → $ans."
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
                            relativeScale = 0.86,
                            prompt = "$sn/$sd of a mystery number is $given. What is the whole number?",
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
        return when (level) {
            1 -> {
                if (rng.nextBoolean()) {
                    // Tenths, hundredths, thousandths digit value (distinct digits!)
                    val digits = (1..9).shuffled(rng).take(4)
                    val numStr = "${digits[0]}.${digits[1]}${digits[2]}${digits[3]}"
                    val pos = rng.nextInt(1, 4) // 1=tenths, 2=hundredths, 3=thousandths
                    val d = digits[pos]
                    val ans = when (pos) {
                        1 -> "0.$d"
                        2 -> "0.0$d"
                        else -> "0.00$d"
                    }
                    val placeName = when (pos) {
                        1 -> "tenths"
                        2 -> "hundredths"
                        else -> "thousandths"
                    }
                    val choices = listOf("$d", "0.$d", "0.0$d", "0.00$d").shuffled(rng)
                    MathQuestion(
                        id = nextId("decm"),
                        categoryId = "decimal_mastery",
                        level = 1,
                        relativeScale = 0.48,
                        prompt = "What is the value of the digit $d in $numStr?",
                        expression = numStr,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                        correctAnswer = ans,
                        choices = choices,
                        explanation = "The digit $d is in the $placeName column, so its value is $ans."
                    )
                } else {
                    // Fractions (tenths/hundredths/thousandths) -> decimals
                    val type = rng.nextInt(3)
                    val (expr, ans, exp) = when (type) {
                        0 -> {
                            val n = rng.nextInt(1, 10)
                            Triple("$n/100", "0.0$n", "$n hundredths is 0.0$n (2 decimal places).")
                        }
                        1 -> {
                            val n = rng.nextInt(11, 99).let { if (it % 10 == 0) it + 3 else it }
                            Triple("$n/100", "0.$n", "$n hundredths = 0.$n.")
                        }
                        else -> {
                            val n = rng.nextInt(1, 99).let { if (it % 10 == 0) it + 4 else it }
                            val dec = if (n < 10) "0.00$n" else "0.0$n"
                            Triple("$n/1000", dec, "$n thousandths = $dec (3 decimal places).")
                        }
                    }
                    MathQuestion(
                        id = nextId("decm"),
                        categoryId = "decimal_mastery",
                        level = 1,
                        relativeScale = 0.56,
                        prompt = "Write this fraction as a decimal:",
                        expression = expr,
                        inputMode = InputMode.NUMBER_PAD,
                        allowDecimal = true,
                        correctAnswer = ans,
                        explanation = exp
                    )
                }
            }
            2 -> {
                // Comparing & ordering decimals with mixed decimal places (classic UK KS2 misconception!)
                val d1 = rng.nextInt(1, 9)
                val d2 = ((d1 + rng.nextInt(1, 6)) % 9) + 1
                val w = rng.nextInt(0, 6)
                val set = listOf(
                    "$w.$d1",
                    "$w.${d1}${d2}",
                    "$w.0${d1}${d2}",
                    "$w.${d2}${d1}"
                ).distinctBy { it.toDouble() }.let { list ->
                    val m = list.toMutableList()
                    var extra = 1
                    while (m.size < 4) {
                        val cand = "$w.${d1}0$extra"
                        if (m.none { abs(it.toDouble() - cand.toDouble()) < 1e-6 }) m.add(cand)
                        extra++
                    }
                    m
                }
                val askLargest = rng.nextBoolean()
                val best = if (askLargest) set.maxBy { it.toDouble() } else set.minBy { it.toDouble() }
                MathQuestion(
                    id = nextId("decm"),
                    categoryId = "decimal_mastery",
                    level = 2,
                    relativeScale = 0.60,
                    prompt = if (askLargest) "Which decimal is the LARGEST?" else "Which decimal is the SMALLEST?",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = best,
                    choices = set.shuffled(rng),
                    explanation = "Compare tenths first, then hundredths, then thousandths: $best is the ${if (askLargest) "largest" else "smallest"}."
                )
            }
            3 -> {
                // Rounding decimals (nearest whole number or 1 decimal place)
                val toWhole = targetScale < 0.50 || rng.nextBoolean()
                if (toWhole) {
                    val whole = rng.nextInt(1, 25)
                    val tenth = rng.nextInt(1, 10)
                    val hundredth = if (rng.nextBoolean()) rng.nextInt(1, 10) else 0
                    val display = if (hundredth == 0) "$whole.$tenth" else "$whole.$tenth$hundredth"
                    val ans = if (tenth >= 5) whole + 1 else whole
                    MathQuestion(
                        id = nextId("decm"),
                        categoryId = "decimal_mastery",
                        level = 3,
                        relativeScale = 0.50,
                        prompt = "Round $display to the nearest WHOLE number:",
                        expression = display,
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "The tenths digit is $tenth (${if (tenth >= 5) "5 or more → round up" else "less than 5 → round down"}), so $display rounds to $ans."
                    )
                } else {
                    val whole = rng.nextInt(1, 16)
                    val tenth = rng.nextInt(0, 9) // keep <= 8 so rounding up doesn't drop decimal cleanly awkwardly
                    val hundredth = rng.nextInt(1, 10)
                    val display = "$whole.$tenth$hundredth"
                    val newTenth = if (hundredth >= 5) tenth + 1 else tenth
                    val ans = "$whole.$newTenth"
                    MathQuestion(
                        id = nextId("decm"),
                        categoryId = "decimal_mastery",
                        level = 3,
                        relativeScale = 0.72,
                        prompt = "Round $display to 1 decimal place (nearest tenth):",
                        expression = display,
                        inputMode = InputMode.NUMBER_PAD,
                        allowDecimal = true,
                        correctAnswer = ans,
                        explanation = "Look at the hundredths digit ($hundredth). It is ${if (hundredth >= 5) "5 or more, so round up" else "under 5, so keep $tenth"} → $ans."
                    )
                }
            }
            4 -> {
                // Complements to 1 & 2 d.p. decimal addition/subtraction (UK Y5)
                if (rng.nextBoolean()) {
                    val hundredths = rng.nextInt(11, 95).let { if (it % 10 == 0) it + 3 else it }
                    val a = hundredths / 100.0
                    val ans = (100 - hundredths) / 100.0
                    MathQuestion(
                        id = nextId("decm"),
                        categoryId = "decimal_mastery",
                        level = 4,
                        relativeScale = 0.58,
                        prompt = "What decimal adds to ${fmtDec(a)} to make 1?",
                        expression = "${fmtDec(a)} + ? = 1",
                        inputMode = InputMode.NUMBER_PAD,
                        allowDecimal = true,
                        correctAnswer = fmtDec(ans),
                        explanation = "100 hundredths − $hundredths hundredths = ${100 - hundredths} hundredths = ${fmtDec(ans)}."
                    )
                } else {
                    val aH = rng.nextInt(125, 895)
                    val bH = rng.nextInt(115, 485)
                    val add = rng.nextBoolean() || aH <= bH
                    val resH = if (add) aH + bH else aH - bH
                    val op = if (add) "+" else "−"
                    MathQuestion(
                        id = nextId("decm"),
                        categoryId = "decimal_mastery",
                        level = 4,
                        relativeScale = 0.74,
                        prompt = "Work out this decimal calculation:",
                        expression = "${fmtDec(aH / 100.0)} $op ${fmtDec(bH / 100.0)} = ?",
                        inputMode = InputMode.NUMBER_PAD,
                        allowDecimal = true,
                        correctAnswer = fmtDec(resH / 100.0),
                        explanation = "Line up the decimal points: ${fmtDec(aH / 100.0)} $op ${fmtDec(bH / 100.0)} = ${fmtDec(resH / 100.0)}."
                    )
                }
            }
            else -> {
                // Multiply & divide decimals by whole numbers (UK Y6)
                if (rng.nextBoolean()) {
                    val useTwoDp = targetScale >= 0.65 && rng.nextBoolean()
                    val m = rng.nextInt(2, 9)
                    if (!useTwoDp) {
                        val tenths = rng.nextInt(3, 49).let { if (it % 10 == 0) it + 3 else it }
                        val a = tenths / 10.0
                        val ans = (tenths * m) / 10.0
                        MathQuestion(
                            id = nextId("decm"),
                            categoryId = "decimal_mastery",
                            level = 5,
                            relativeScale = 0.68,
                            prompt = "Multiply this decimal by $m:",
                            expression = "${fmtDec(a)} × $m = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            allowDecimal = true,
                            correctAnswer = fmtDec(ans),
                            explanation = "$tenths × $m = ${tenths * m}, then put 1 decimal place back → ${fmtDec(ans)}."
                        )
                    } else {
                        val hundredths = rng.nextInt(105, 395).let { if (it % 10 == 0) it + 4 else it }
                        val mSmall = rng.nextInt(2, 6)
                        val a = hundredths / 100.0
                        val ans = (hundredths * mSmall) / 100.0
                        MathQuestion(
                            id = nextId("decm"),
                            categoryId = "decimal_mastery",
                            level = 5,
                            relativeScale = 0.84,
                            prompt = "Multiply this 2-decimal-place number by $mSmall:",
                            expression = "${fmtDec(a)} × $mSmall = ?",
                            inputMode = InputMode.NUMBER_PAD,
                            allowDecimal = true,
                            correctAnswer = fmtDec(ans),
                            explanation = "$hundredths × $mSmall = ${hundredths * mSmall}, then place 2 decimal places → ${fmtDec(ans)}."
                        )
                    }
                } else {
                    val divisor = rng.nextInt(2, 9)
                    val qTenths = rng.nextInt(4, 39).let { if (it % 10 == 0) it + 3 else it }
                    val dividendTenths = qTenths * divisor
                    val dividend = dividendTenths / 10.0
                    val ans = qTenths / 10.0
                    MathQuestion(
                        id = nextId("decm"),
                        categoryId = "decimal_mastery",
                        level = 5,
                        relativeScale = 0.78,
                        prompt = "Divide this decimal by $divisor:",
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

    // ==================== 7. COMPOSITE AREA, TRIANGLES & UNITS ====================

    fun generateAreaPerimeterPlus(level: Int, targetScale: Double, rng: Random): MathQuestion {
        return when (level) {
            1 -> {
                // Rectilinear L-shape perimeter (UK Y4/Y5)
                val totalW = rng.nextInt(7, 15)
                val totalH = rng.nextInt(6, 13)
                val cutW = rng.nextInt(2, totalW - 2)
                val cutH = rng.nextInt(2, totalH - 2)
                val perim = 2 * (totalW + totalH)
                val hideInner = targetScale >= 0.55
                MathQuestion(
                    id = nextId("ap"),
                    categoryId = "area_perimeter_plus",
                    level = 1,
                    relativeScale = if (hideInner) 0.68 else 0.45,
                    prompt = "Find the total PERIMETER of this rectilinear L-shape:",
                    visual = QuestionVisual.RectilinearLShapeDiagram(
                        totalWidth = totalW,
                        totalHeight = totalH,
                        cutWidth = cutW,
                        cutHeight = cutH,
                        hideInnerDims = hideInner
                    ),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = perim.toString(),
                    unitSuffix = "cm",
                    explanation = "Add all 6 sides: $totalW + $totalH + ${totalW - cutW} + $cutH + $cutW + ${totalH - cutH} = $perim cm."
                )
            }
            2 -> {
                // Rectilinear L-shape area (UK Y5)
                val totalW = rng.nextInt(6, 13)
                val totalH = rng.nextInt(6, 12)
                val cutW = rng.nextInt(2, totalW - 2)
                val cutH = rng.nextInt(2, totalH - 2)
                val area = totalW * totalH - cutW * cutH
                MathQuestion(
                    id = nextId("ap"),
                    categoryId = "area_perimeter_plus",
                    level = 2,
                    relativeScale = 0.62,
                    prompt = "Find the total AREA of this rectilinear L-shape:",
                    visual = QuestionVisual.RectilinearLShapeDiagram(
                        totalWidth = totalW,
                        totalHeight = totalH,
                        cutWidth = cutW,
                        cutHeight = cutH,
                        hideInnerDims = targetScale >= 0.65
                    ),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = area.toString(),
                    unitSuffix = "cm²",
                    explanation = "Full rectangle ($totalW × $totalH = ${totalW * totalH}) minus cut-out ($cutW × $cutH = ${cutW * cutH}) = $area cm²."
                )
            }
            3 -> {
                // Area of triangles = ½ × base × height (UK Y6)
                val base = rng.nextInt(4, 15)
                val height = if (base % 2 == 0) rng.nextInt(3, 12) else rng.nextInt(2, 7) * 2
                val area = (base * height) / 2
                val isRight = rng.nextBoolean()
                MathQuestion(
                    id = nextId("ap"),
                    categoryId = "area_perimeter_plus",
                    level = 3,
                    relativeScale = if (isRight) 0.56 else 0.70,
                    prompt = "Find the AREA of this triangle:",
                    visual = QuestionVisual.TriangleAreaDiagram(base = base, height = height, isRightAngled = isRight),
                    inputMode = InputMode.NUMBER_PAD,
                    correctAnswer = area.toString(),
                    unitSuffix = "cm²",
                    explanation = "Area of a triangle = ½ × base × height = ½ × $base × $height = $area cm²."
                )
            }
            4 -> {
                // Area of parallelograms (UK Y6) + same area, different perimeter
                if (rng.nextInt(4) < 3) {
                    val base = rng.nextInt(4, 14)
                    val height = rng.nextInt(3, 11)
                    val slant = if (targetScale >= 0.50) height + rng.nextInt(1, 4) else null
                    val area = base * height
                    MathQuestion(
                        id = nextId("ap"),
                        categoryId = "area_perimeter_plus",
                        level = 4,
                        relativeScale = if (slant != null) 0.78 else 0.58,
                        prompt = "Find the AREA of this parallelogram (use perpendicular height):",
                        visual = QuestionVisual.ParallelogramAreaDiagram(base = base, height = height, slantSide = slant),
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = area.toString(),
                        unitSuffix = "cm²",
                        explanation = "Area of a parallelogram = base × perpendicular height = $base × $height = $area cm²."
                    )
                } else {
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
                        relativeScale = 0.74,
                        prompt = "Two rectangles both have an area of $area cm². Rectangle A is ${r1.first} cm × ${r1.second} cm. Rectangle B is ${r2.first} cm × ${r2.second} cm. What is the PERIMETER of Rectangle B?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = p2.toString(),
                        unitSuffix = "cm",
                        explanation = "Shapes with the same area can have different perimeters! Perimeter of B = 2 × (${r2.first} + ${r2.second}) = $p2 cm."
                    )
                }
            }
            else -> {
                // Metric <-> Imperial approximate conversions (UK Y5/Y6 statutory)
                val variant = rng.nextInt(4)
                when (variant) {
                    0 -> {
                        val mult = rng.nextInt(2, 13)
                        val miles = mult * 5
                        val km = mult * 8
                        val toKm = rng.nextBoolean()
                        MathQuestion(
                            id = nextId("ap"),
                            categoryId = "area_perimeter_plus",
                            level = 5,
                            relativeScale = 0.68,
                            prompt = if (toKm) "Use 5 miles ≈ 8 km. About how many km is $miles miles?" else "Use 5 miles ≈ 8 km. About how many miles is $km km?",
                            expression = if (toKm) "$miles miles ≈ ? km" else "$km km ≈ ? miles",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = (if (toKm) km else miles).toString(),
                            unitSuffix = if (toKm) "km" else "miles",
                            explanation = if (toKm) "$miles ÷ 5 = $mult groups, and $mult × 8 = $km km." else "$km ÷ 8 = $mult groups, and $mult × 5 = $miles miles."
                        )
                    }
                    1 -> {
                        val inches = listOf(2, 4, 6, 8, 10, 12, 14, 16, 20)[rng.nextInt(9)]
                        val cm = (inches * 2.5).roundToInt()
                        MathQuestion(
                            id = nextId("ap"),
                            categoryId = "area_perimeter_plus",
                            level = 5,
                            relativeScale = 0.72,
                            prompt = "Use 1 inch ≈ 2.5 cm. About how many cm is $inches inches?",
                            expression = "$inches inches ≈ ? cm",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = cm.toString(),
                            unitSuffix = "cm",
                            explanation = "$inches × 2.5 = $cm cm."
                        )
                    }
                    2 -> {
                        val kg = listOf(5, 10, 15, 20, 25, 30)[rng.nextInt(6)]
                        val lb = (kg * 2.2).roundToInt()
                        MathQuestion(
                            id = nextId("ap"),
                            categoryId = "area_perimeter_plus",
                            level = 5,
                            relativeScale = 0.78,
                            prompt = "Use 1 kg ≈ 2.2 pounds (lb). About how many pounds is $kg kg?",
                            expression = "$kg kg ≈ ? lb",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = lb.toString(),
                            unitSuffix = "lb",
                            explanation = "$kg × 2.2 = $lb lb."
                        )
                    }
                    else -> {
                        val feet = rng.nextInt(2, 11)
                        val inches = feet * 12
                        MathQuestion(
                            id = nextId("ap"),
                            categoryId = "area_perimeter_plus",
                            level = 5,
                            relativeScale = 0.64,
                            prompt = "There are 12 inches in 1 foot. How many inches are in $feet feet?",
                            expression = "$feet ft = ? inches",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = inches.toString(),
                            unitSuffix = "in",
                            explanation = "$feet × 12 = $inches inches."
                        )
                    }
                }
            }
        }
    }

    // ==================== 8. RATIO, PROPORTION & SCALE (Y6) ====================

    fun generateRatioProportion(level: Int, targetScale: Double, rng: Random): MathQuestion {
        return when (level) {
            1 -> {
                // Simplifying ratios & writing ratios from quantities (UK Y6)
                val basePairs = listOf(1 to 2, 1 to 3, 2 to 3, 3 to 4, 2 to 5, 3 to 5, 4 to 5, 1 to 4, 3 to 7, 5 to 6)
                val (a, b) = basePairs[rng.nextInt(basePairs.size)]
                val factor = rng.nextInt(2, 7)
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
                val prompt = if (rng.nextBoolean()) {
                    "Write the ratio $bigA:$bigB in its simplest form:"
                } else {
                    "A pond has $bigA green frogs and $bigB golden frogs. Write the ratio of green to golden frogs in simplest form:"
                }
                MathQuestion(
                    id = nextId("rat"),
                    categoryId = "ratio_proportion",
                    level = 1,
                    relativeScale = 0.45,
                    prompt = prompt,
                    expression = "$bigA : $bigB",
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = ans,
                    choices = choices,
                    explanation = "Divide both parts by their highest common factor ($factor): $bigA ÷ $factor = $a and $bigB ÷ $factor = $b → $ans."
                )
            }
            2 -> {
                // Direct proportion & recipe scaling (Unitary Method)
                val variant = rng.nextInt(2)
                if (variant == 0) {
                    val baseServes = listOf(2, 3, 4, 5, 6)[rng.nextInt(5)]
                    val perOne = listOf(15, 20, 25, 30, 40, 50, 60)[rng.nextInt(7)]
                    val targetServes = (baseServes + rng.nextInt(1, 6)).let { if (it == baseServes) it + 2 else it }
                    val givenAmount = baseServes * perOne
                    val ans = targetServes * perOne
                    val items = listOf("flour" to "g", "sugar" to "g", "milk" to "ml", "oats" to "g")
                    val (ingredient, unit) = items[rng.nextInt(items.size)]
                    MathQuestion(
                        id = nextId("rat"),
                        categoryId = "ratio_proportion",
                        level = 2,
                        relativeScale = 0.62,
                        prompt = "A recipe for $baseServes people uses $givenAmount $unit of $ingredient. How much $ingredient is needed for $targetServes people?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        unitSuffix = unit,
                        explanation = "For 1 person: $givenAmount ÷ $baseServes = $perOne $unit. For $targetServes people: $perOne × $targetServes = $ans $unit."
                    )
                } else {
                    val baseQty = rng.nextInt(2, 7)
                    val unitCost = rng.nextInt(2, 9)
                    val targetQty = rng.nextInt(3, 12).let { if (it == baseQty) it + 2 else it }
                    val givenCost = baseQty * unitCost
                    val ans = targetQty * unitCost
                    val item = listOf("notebooks", "pencils", "tickets", "stickers", "badges")[rng.nextInt(5)]
                    MathQuestion(
                        id = nextId("rat"),
                        categoryId = "ratio_proportion",
                        level = 2,
                        relativeScale = 0.56,
                        prompt = "$baseQty $item cost £$givenCost. How many pounds do $targetQty $item cost?",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        unitSuffix = "pounds",
                        explanation = "1 item costs £$givenCost ÷ $baseQty = £$unitCost. So $targetQty cost $targetQty × £$unitCost = £$ans."
                    )
                }
            }
            3 -> {
                // Sharing a total in a 2-part or 3-part ratio
                val useThreeParts = targetScale >= 0.65 && rng.nextBoolean()
                if (!useThreeParts) {
                    val a = rng.nextInt(1, 6)
                    val b = rng.nextInt(a + 1, 8)
                    val partValue = rng.nextInt(3, 15)
                    val total = (a + b) * partValue
                    val askLarger = rng.nextBoolean()
                    val ans = if (askLarger) b * partValue else a * partValue
                    MathQuestion(
                        id = nextId("rat"),
                        categoryId = "ratio_proportion",
                        level = 3,
                        relativeScale = 0.64,
                        prompt = "Share $total in the ratio $a:$b. What is the ${if (askLarger) "LARGER" else "SMALLER"} share?",
                        expression = "Share $total in ratio $a : $b",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Total parts = $a + $b = ${a + b}. 1 part = $total ÷ ${a + b} = $partValue. Answer = ${if (askLarger) b else a} × $partValue = $ans."
                    )
                } else {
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
                        relativeScale = 0.78,
                        prompt = "Share $total beads in the ratio $a:$b:$c. How many beads are in the $label share?",
                        expression = "Share $total in ratio $a : $b : $c",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Total parts = $a + $b + $c = $sum. 1 part = $total ÷ $sum = $partVal. $mult × $partVal = $ans."
                    )
                }
            }
            4 -> {
                // Given one part OR difference between parts (UK Y6 SATs staple)
                val a = rng.nextInt(2, 6)
                val b = a + rng.nextInt(1, 5)
                val partVal = rng.nextInt(3, 13)
                if (rng.nextBoolean()) {
                    val givenA = a * partVal
                    val askTotal = rng.nextBoolean()
                    val ans = if (askTotal) (a + b) * partVal else b * partVal
                    MathQuestion(
                        id = nextId("rat"),
                        categoryId = "ratio_proportion",
                        level = 4,
                        relativeScale = 0.68,
                        prompt = if (askTotal) {
                            "The ratio of blue to green counters is $a:$b. There are $givenA blue counters. How many counters are there ALTOGETHER?"
                        } else {
                            "The ratio of blue to green counters is $a:$b. There are $givenA blue counters. How many GREEN counters are there?"
                        },
                        expression = "Blue : Green = $a : $b",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "$a parts = $givenA, so 1 part = $partVal. ${if (askTotal) "Total = ${a + b} × $partVal = $ans" else "Green = $b × $partVal = $ans"}."
                    )
                } else {
                    val diffParts = b - a
                    val diffVal = diffParts * partVal
                    val askFirst = rng.nextBoolean()
                    val ans = if (askFirst) a * partVal else b * partVal
                    MathQuestion(
                        id = nextId("rat"),
                        categoryId = "ratio_proportion",
                        level = 4,
                        relativeScale = 0.84,
                        prompt = "Maya and Leo share stickers in the ratio $a:$b. Leo gets $diffVal MORE stickers than Maya. How many stickers does ${if (askFirst) "Maya" else "Leo"} get?",
                        expression = "Maya : Leo = $a : $b",
                        inputMode = InputMode.NUMBER_PAD,
                        correctAnswer = ans.toString(),
                        explanation = "Difference in parts = $b − $a = $diffParts parts = $diffVal, so 1 part = $partVal. ${if (askFirst) "Maya gets $a × $partVal = $ans" else "Leo gets $b × $partVal = $ans"}."
                    )
                }
            }
            else -> {
                // Scale factors, similar shapes & map scales (UK Y6)
                val variant = rng.nextInt(3)
                when (variant) {
                    0 -> {
                        val w = rng.nextInt(3, 10)
                        val h = rng.nextInt(2, 8)
                        val sf = rng.nextInt(2, 6)
                        val askPerim = targetScale >= 0.65 && rng.nextBoolean()
                        val ans = if (askPerim) 2 * (w * sf + h * sf) else w * sf
                        MathQuestion(
                            id = nextId("rat"),
                            categoryId = "ratio_proportion",
                            level = 5,
                            relativeScale = if (askPerim) 0.84 else 0.64,
                            prompt = if (askPerim) {
                                "A rectangle is $w cm long and $h cm wide. It is enlarged by scale factor $sf. What is its NEW PERIMETER?"
                            } else {
                                "A rectangle is $w cm long and $h cm wide. It is enlarged by scale factor $sf. What is its NEW LENGTH?"
                            },
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = ans.toString(),
                            unitSuffix = "cm",
                            explanation = if (askPerim) "New sides are ${w * sf} cm and ${h * sf} cm. Perimeter = 2 × (${w * sf} + ${h * sf}) = $ans cm." else "$w cm × $sf = $ans cm."
                        )
                    }
                    1 -> {
                        val orig = rng.nextInt(3, 12)
                        val sf = rng.nextInt(2, 8)
                        val enlarged = orig * sf
                        MathQuestion(
                            id = nextId("rat"),
                            categoryId = "ratio_proportion",
                            level = 5,
                            relativeScale = 0.72,
                            prompt = "A triangle has a base of $orig cm. After enlargement, the similar triangle has a base of $enlarged cm. What is the scale factor?",
                            expression = "$orig cm → $enlarged cm",
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = sf.toString(),
                            explanation = "Scale factor = $enlarged ÷ $orig = $sf."
                        )
                    }
                    else -> {
                        val kmPerCm = listOf(2, 4, 5, 10, 20, 25)[rng.nextInt(6)]
                        val mapCm = rng.nextInt(3, 13)
                        val realKm = mapCm * kmPerCm
                        val askReal = rng.nextBoolean()
                        MathQuestion(
                            id = nextId("rat"),
                            categoryId = "ratio_proportion",
                            level = 5,
                            relativeScale = 0.76,
                            prompt = if (askReal) {
                                "On a map, 1 cm represents $kmPerCm km. Two towns are $mapCm cm apart on the map. What is the real distance in km?"
                            } else {
                                "On a map, 1 cm represents $kmPerCm km. Two towns are $realKm km apart. How many cm apart are they on the map?"
                            },
                            inputMode = InputMode.NUMBER_PAD,
                            correctAnswer = (if (askReal) realKm else mapCm).toString(),
                            unitSuffix = if (askReal) "km" else "cm",
                            explanation = if (askReal) "$mapCm × $kmPerCm = $realKm km." else "$realKm ÷ $kmPerCm = $mapCm cm."
                        )
                    }
                }
            }
        }
    }
}
