package com.example.domain.generator.english

import com.example.domain.model.MathQuestion
import kotlin.random.Random

/**
 * Dispatcher across all 40 UK Primary English curriculum categories (EYFS, KS1 & KS2)
 * and 5 difficulty levels per category (200 progressive English tiers).
 */
object EnglishQuestionGenerator {

    fun generate(
        categoryId: String,
        level: Int,
        targetScale: Double = 0.5,
        rng: Random = Random.Default
    ): MathQuestion {
        val clampedLevel = level.coerceIn(1, 5)
        val clampedScale = targetScale.coerceIn(0.05, 0.98)

        return when (categoryId) {
            // Strand 1: Phonics & Word Reading
            "eng_letter_sounds" -> EnglishPhonicsGenerators.generateLetterSounds(clampedLevel, clampedScale, rng)
            "eng_digraphs_trigraphs" -> EnglishPhonicsGenerators.generateDigraphsTrigraphs(clampedLevel, clampedScale, rng)
            "eng_syllables_compounds" -> EnglishPhonicsGenerators.generateSyllablesCompounds(clampedLevel, clampedScale, rng)
            "eng_common_exceptions" -> EnglishPhonicsGenerators.generateCommonExceptions(clampedLevel, clampedScale, rng)
            "eng_alphabet_order" -> EnglishPhonicsGenerators.generateAlphabetOrder(clampedLevel, clampedScale, rng)
            "eng_phonics_screening" -> EnglishExtendedPhonicsSpellingGenerators.generatePhonicsScreening(clampedLevel, clampedScale, rng)

            // Strand 2: Spelling Rules & Statutory Word Lists
            "eng_plurals_inflections" -> EnglishSpellingGenerators.generatePluralsInflections(clampedLevel, clampedScale, rng)
            "eng_ks1_spelling_patterns" -> EnglishExtendedPhonicsSpellingGenerators.generateKs1SpellingPatterns(clampedLevel, clampedScale, rng)
            "eng_prefixes" -> EnglishSpellingGenerators.generatePrefixes(clampedLevel, clampedScale, rng)
            "eng_suffixes" -> EnglishSpellingGenerators.generateSuffixes(clampedLevel, clampedScale, rng)
            "eng_homophones" -> EnglishSpellingGenerators.generateHomophones(clampedLevel, clampedScale, rng)
            "eng_silent_letters" -> EnglishSpellingGenerators.generateSilentLetters(clampedLevel, clampedScale, rng)
            "eng_ks2_spelling_patterns" -> EnglishExtendedPhonicsSpellingGenerators.generateKs2SpellingPatterns(clampedLevel, clampedScale, rng)
            "eng_statutory_y34" -> EnglishSpellingGenerators.generateStatutoryY34(clampedLevel, clampedScale, rng)
            "eng_statutory_y56" -> EnglishSpellingGenerators.generateStatutoryY56(clampedLevel, clampedScale, rng)

            // Strand 3: Word Classes & Vocabulary
            "eng_nouns_verbs_adj" -> EnglishVocabularyGenerators.generateNounsVerbsAdj(clampedLevel, clampedScale, rng)
            "eng_adverbs_prepositions" -> EnglishVocabularyGenerators.generateAdverbsPrepositions(clampedLevel, clampedScale, rng)
            "eng_pronouns_determiners" -> EnglishVocabularyGenerators.generatePronounsDeterminers(clampedLevel, clampedScale, rng)
            "eng_synonyms_antonyms" -> EnglishVocabularyGenerators.generateSynonymsAntonyms(clampedLevel, clampedScale, rng)
            "eng_word_families" -> EnglishVocabularyGenerators.generateWordFamilies(clampedLevel, clampedScale, rng)
            "eng_figurative_language" -> EnglishVocabularyGenerators.generateFigurativeLanguage(clampedLevel, clampedScale, rng)
            "eng_formal_informal" -> EnglishVocabularyGenerators.generateFormalInformal(clampedLevel, clampedScale, rng)

            // Strand 4: Grammar & Sentence Structure
            "eng_sentence_types" -> EnglishGrammarGenerators.generateSentenceTypes(clampedLevel, clampedScale, rng)
            "eng_tenses" -> EnglishGrammarGenerators.generateTenses(clampedLevel, clampedScale, rng)
            "eng_noun_phrases" -> EnglishExtendedGrammarReadingGenerators.generateNounPhrases(clampedLevel, clampedScale, rng)
            "eng_conjunctions" -> EnglishGrammarGenerators.generateConjunctions(clampedLevel, clampedScale, rng)
            "eng_cohesion_paragraphs" -> EnglishExtendedGrammarReadingGenerators.generateCohesionParagraphs(clampedLevel, clampedScale, rng)
            "eng_modal_verbs" -> EnglishGrammarGenerators.generateModalVerbs(clampedLevel, clampedScale, rng)
            "eng_subject_object" -> EnglishGrammarGenerators.generateSubjectObject(clampedLevel, clampedScale, rng)
            "eng_active_passive" -> EnglishGrammarGenerators.generateActivePassive(clampedLevel, clampedScale, rng)

            // Strand 5: Punctuation
            "eng_capitals_stops" -> EnglishPunctuationGenerators.generateCapitalsStops(clampedLevel, clampedScale, rng)
            "eng_commas" -> EnglishPunctuationGenerators.generateCommas(clampedLevel, clampedScale, rng)
            "eng_apostrophes" -> EnglishPunctuationGenerators.generateApostrophes(clampedLevel, clampedScale, rng)
            "eng_direct_speech" -> EnglishPunctuationGenerators.generateDirectSpeech(clampedLevel, clampedScale, rng)
            "eng_advanced_punctuation" -> EnglishPunctuationGenerators.generateAdvancedPunctuation(clampedLevel, clampedScale, rng)

            // Strand 6: Reading Comprehension
            "eng_reading_retrieval" -> EnglishReadingGenerators.generateReadingRetrieval(clampedLevel, clampedScale, rng)
            "eng_reading_vocab" -> EnglishReadingGenerators.generateReadingVocab(clampedLevel, clampedScale, rng)
            "eng_poetry_drama" -> EnglishExtendedGrammarReadingGenerators.generatePoetryDrama(clampedLevel, clampedScale, rng)
            "eng_reading_inference" -> EnglishReadingGenerators.generateReadingInference(clampedLevel, clampedScale, rng)
            "eng_reading_summary" -> EnglishReadingGenerators.generateReadingSummary(clampedLevel, clampedScale, rng)

            else -> EnglishPhonicsGenerators.generateLetterSounds(clampedLevel, clampedScale, rng)
        }
    }
}
