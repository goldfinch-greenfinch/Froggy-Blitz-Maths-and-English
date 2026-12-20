package com.example

import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.generator.QuestionGenerator
import com.example.domain.model.EnglishVisual
import com.example.domain.model.MathQuestion
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Exhaustive audit verifying intra-level difficulty phasing across ALL 82 categories × 5 levels
 * (42 Maths + 40 English = 410 category levels).
 *
 * Ensures that within every single level:
 * 1. Actual item difficulty (`relativeScale`) increases meaningfully from low (`0.16`) to high (`0.88`) targetScale.
 * 2. Progression is monotonic across low (`0.16`) -> mid (`0.50`) -> high (`0.88`).
 * 3. Healthy question variety is preserved inside both the low and high bands as well as overall.
 * 4. Flagship Maths & English levels demonstrate genuine developmental complexity progression
 *    (smaller numbers / multiples of 10 & 5 / shorter passages / simpler structures at low scale
 *    before larger numbers / bridging / multi-step / longer passages / abstract patterns at high scale).
 */
class IntraLevelDifficultyPhasingTest {

    private fun signature(q: MathQuestion): String = buildString {
        append(q.prompt)
        append('|')
        append(q.expression)
        append('|')
        append(q.correctAnswer)
        append('|')
        append(q.sentenceTokens.joinToString(" "))
        append('|')
        append(q.visual?.toString() ?: "")
        append('|')
        append(q.englishVisual?.toString() ?: "")
    }

    @Test
    fun `all 410 maths and english levels phase difficulty upward from low to high targetScale`() {
        val rng = Random(20261220)
        val categories = CurriculumRegistry.allCategories
        assertTrue("Expected 82 categories, got ${categories.size}", categories.size == 82)

        val failures = mutableListOf<String>()
        val samplesPerBand = 60

        for (cat in categories) {
            for (lvl in 1..5) {
                val lowQs = List(samplesPerBand) { QuestionGenerator.generate(cat.id, lvl, 0.16, rng) }
                val midQs = List(samplesPerBand) { QuestionGenerator.generate(cat.id, lvl, 0.50, rng) }
                val highQs = List(samplesPerBand) { QuestionGenerator.generate(cat.id, lvl, 0.88, rng) }

                val meanLow = lowQs.map { it.relativeScale }.average()
                val meanMid = midQs.map { it.relativeScale }.average()
                val meanHigh = highQs.map { it.relativeScale }.average()
                val delta = meanHigh - meanLow

                val distinctLow = lowQs.map(::signature).distinct().size
                val distinctHigh = highQs.map(::signature).distinct().size
                val distinctAll = (lowQs + midQs + highQs).map(::signature).distinct().size

                val issues = mutableListOf<String>()
                if (delta < 0.10) {
                    issues += "delta=${"%.3f".format(delta)} (<0.10; low=${"%.3f".format(meanLow)}, mid=${"%.3f".format(meanMid)}, high=${"%.3f".format(meanHigh)})"
                }
                if (meanMid < meanLow - 0.02) {
                    issues += "non-monotonic mid<low (low=${"%.3f".format(meanLow)}, mid=${"%.3f".format(meanMid)})"
                }
                if (meanHigh < meanMid - 0.02) {
                    issues += "non-monotonic high<mid (mid=${"%.3f".format(meanMid)}, high=${"%.3f".format(meanHigh)})"
                }
                if (distinctLow < 3) {
                    issues += "distinctLow=$distinctLow (<3)"
                }
                if (distinctHigh < 3) {
                    issues += "distinctHigh=$distinctHigh (<3)"
                }
                if (distinctAll < 6) {
                    issues += "distinctAll=$distinctAll (<6)"
                }

                if (issues.isNotEmpty()) {
                    failures += "${cat.subject.name} ${cat.id} L$lvl: ${issues.joinToString("; ")}"
                }
            }
        }

        assertTrue(
            "Intra-level phasing failures across ${failures.size} of 410 levels:\n" +
                failures.joinToString("\n"),
            failures.isEmpty()
        )
    }

    @Test
    fun `developmental complexity checks across flagship maths and english levels`() {
        val rng = Random(20261221)

        // 1. English Reading Retrieval L1: shorter, simpler passages at low scale than high scale
        val retLowLengths = List(40) {
            val q = QuestionGenerator.generate("eng_reading_retrieval", 1, 0.14, rng)
            (q.englishVisual as? EnglishVisual.ReadingPassageCard)?.passage?.length ?: 0
        }
        val retHighLengths = List(40) {
            val q = QuestionGenerator.generate("eng_reading_retrieval", 1, 0.90, rng)
            (q.englishVisual as? EnglishVisual.ReadingPassageCard)?.passage?.length ?: 0
        }
        assertTrue(
            "eng_reading_retrieval L1 should have shorter passages at low scale (${retLowLengths.average()}) than high scale (${retHighLengths.average()})",
            retLowLengths.average() < retHighLengths.average()
        )

        // 2. English Reading Summary L1: 2-step sequences at low scale vs 3-step sequences at high scale
        val sumLowParts = List(40) {
            QuestionGenerator.generate("eng_reading_summary", 1, 0.12, rng).tilePool.size
        }
        val sumHighParts = List(40) {
            QuestionGenerator.generate("eng_reading_summary", 1, 0.90, rng).tilePool.size
        }
        assertTrue(
            "eng_reading_summary L1 should have fewer sequence parts at low scale (${sumLowParts.average()}) than high scale (${sumHighParts.average()})",
            sumLowParts.average() < sumHighParts.average()
        )

        // 3. English Noun Phrases L2: collective nouns precede abstract nouns
        val npLowPrompts = List(40) { QuestionGenerator.generate("eng_noun_phrases", 2, 0.12, rng).prompt }
        val npHighPrompts = List(40) { QuestionGenerator.generate("eng_noun_phrases", 2, 0.90, rng).prompt }
        val lowCollectiveShare = npLowPrompts.count { it.contains("collective", ignoreCase = true) } / 40.0
        val highAbstractShare = npHighPrompts.count { it.contains("abstract", ignoreCase = true) } / 40.0
        assertTrue(
            "eng_noun_phrases L2 low scale should focus on collective nouns (share=$lowCollectiveShare)",
            lowCollectiveShare >= 0.70
        )
        assertTrue(
            "eng_noun_phrases L2 high scale should focus on abstract nouns (share=$highAbstractShare)",
            highAbstractShare >= 0.70
        )

        // 4. English Sentence Types L1: fewer word tiles at low scale than high scale
        val sentLowWords = List(40) { QuestionGenerator.generate("eng_sentence_types", 1, 0.14, rng).tilePool.size }
        val sentHighWords = List(40) { QuestionGenerator.generate("eng_sentence_types", 1, 0.90, rng).tilePool.size }
        assertTrue(
            "eng_sentence_types L1 should build shorter sentences at low scale (${sentLowWords.average()}) than high scale (${sentHighWords.average()})",
            sentLowWords.average() < sentHighWords.average()
        )

        // 5. Maths Addition L1 (Add within 20): smaller sums at low scale than high scale
        val addLowAnswers = List(50) { QuestionGenerator.generate("add_within_20", 1, 0.14, rng).correctAnswer.toInt() }
        val addHighAnswers = List(50) { QuestionGenerator.generate("add_within_20", 1, 0.90, rng).correctAnswer.toInt() }
        assertTrue(
            "add_within_20 L1 should produce smaller sums at low scale (${addLowAnswers.average()}) than high scale (${addHighAnswers.average()})",
            addLowAnswers.average() < addHighAnswers.average()
        )

        // 6. Maths Times Tables (2, 5, 10) L1: smaller multiples / answers at low scale than high scale
        val multLowAnswers = List(50) { QuestionGenerator.generate("times_tables_2_5_10", 1, 0.14, rng).correctAnswer.toInt() }
        val multHighAnswers = List(50) { QuestionGenerator.generate("times_tables_2_5_10", 1, 0.90, rng).correctAnswer.toInt() }
        assertTrue(
            "times_tables_2_5_10 L1 should produce smaller products at low scale (${multLowAnswers.average()}) than high scale (${multHighAnswers.average()})",
            multLowAnswers.average() < multHighAnswers.average()
        )
    }
}
