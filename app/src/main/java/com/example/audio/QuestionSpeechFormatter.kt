package com.example.audio

import com.example.domain.model.EnglishVisual
import com.example.domain.model.MathQuestion

/**
 * Formats any Maths or English [MathQuestion] into natural UK spoken English for Text-to-Speech
 * without revealing masked answers in phonics/spelling visuals.
 */
object QuestionSpeechFormatter {

    fun format(question: MathQuestion): String {
        val parts = mutableListOf<String>()

        val spokenPrompt = humanizeMathText(question.prompt)
        if (spokenPrompt.isNotBlank()) {
            parts.add(spokenPrompt)
        }

        val rawFocusText = question.focusText?.trim()
        val isReadingPassage = question.englishVisual is EnglishVisual.ReadingPassageCard
        if (!isReadingPassage && !rawFocusText.isNullOrBlank() && !question.prompt.contains(rawFocusText, ignoreCase = true)) {
            val spokenFocus = humanizeMathText(rawFocusText)
            if (spokenFocus.isNotBlank()) {
                parts.add(spokenFocus)
            }
        }

        val rawExpression = question.expression?.trim()
        if (!rawExpression.isNullOrBlank() &&
            !question.prompt.contains(rawExpression, ignoreCase = true) &&
            (rawFocusText.isNullOrBlank() || !rawFocusText.contains(rawExpression, ignoreCase = true))
        ) {
            val spokenExpr = humanizeMathExpression(rawExpression)
            if (spokenExpr.isNotBlank()) {
                parts.add(spokenExpr)
            }
        }

        when (val visual = question.englishVisual) {
            is EnglishVisual.ReadingPassageCard -> {
                if (visual.passage.isNotBlank() && !question.prompt.contains(visual.passage, ignoreCase = true)) {
                    parts.add(visual.passage.trim())
                }
                if (!rawFocusText.isNullOrBlank() && !question.prompt.contains(rawFocusText, ignoreCase = true)) {
                    val spokenFocus = humanizeMathText(rawFocusText)
                    if (spokenFocus.isNotBlank()) {
                        parts.add(spokenFocus)
                    }
                }
            }
            is EnglishVisual.ClozeSentenceCard -> {
                val cloze = buildString {
                    if (visual.beforeBlank.isNotBlank()) append(visual.beforeBlank.trim()).append(' ')
                    append("blank")
                    if (visual.afterBlank.isNotBlank()) append(' ').append(visual.afterBlank.trim())
                }.trim()
                if (cloze.isNotBlank()) {
                    parts.add(cloze)
                }
            }
            is EnglishVisual.HighlightQuoteCard -> {
                if (visual.text.isNotBlank() &&
                    !question.prompt.contains(visual.text, ignoreCase = true) &&
                    (rawFocusText.isNullOrBlank() || !rawFocusText.contains(visual.text, ignoreCase = true))
                ) {
                    parts.add(visual.text.trim())
                }
            }
            is EnglishVisual.SyllableBeatsDiagram -> {
                if (visual.word.isNotBlank() && !question.prompt.contains(visual.word, ignoreCase = true)) {
                    parts.add(visual.word.trim())
                }
            }
            is EnglishVisual.WordPartsDiagram -> {
                val visibleParts = visual.parts
                    .map { it.first.trim() }
                    .filter { it.isNotBlank() && !it.contains("?") }
                if (visibleParts.size >= 2) {
                    val joined = visibleParts.joinToString(" plus ")
                    if (!question.prompt.contains(visibleParts.first(), ignoreCase = true)) {
                        parts.add(joined)
                    }
                }
            }
            is EnglishVisual.NonFictionFeatureCard -> {
                if (visual.clueText.isNotBlank() && !question.prompt.contains(visual.clueText, ignoreCase = true)) {
                    parts.add(visual.clueText.trim())
                }
            }
            is EnglishVisual.IntensityScaleCard -> {
                if (visual.stepOne.isNotBlank() && visual.stepTwo.isNotBlank()) {
                    parts.add("${visual.stepOne.trim()}, ${visual.stepTwo.trim()}, and stronger")
                }
            }
            is EnglishVisual.PhonicsSoundButtons,
            is EnglishVisual.MissingLettersWordCard,
            null -> Unit
        }

        if (question.sentenceTokens.isNotEmpty() && question.englishVisual == null) {
            val sentence = question.sentenceTokens.joinToString(" ").trim()
            if (sentence.isNotBlank() && !question.prompt.contains(sentence, ignoreCase = true)) {
                parts.add(sentence)
            }
        }

        val speechText = question.speechText?.trim()
        if (!speechText.isNullOrBlank()) {
            val alreadyIncluded = parts.any { it.contains(speechText, ignoreCase = true) }
            if (!alreadyIncluded) {
                parts.add(speechText)
            }
        }

        return parts
            .map { it.trim().trimEnd('.') }
            .filter { it.isNotBlank() }
            .joinToString(". ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    internal fun humanizeMathExpression(expr: String): String {
        var text = expr.trim()
        text = text.replace(Regex("_+"), " blank ")
        // Replace standalone '?' placeholders in equations/sequences with "what"
        text = text.replace(Regex("(?<=\\s|^)\\?(?=\\s|$|[.,])"), " what ")
        return humanizeMathText(text)
    }

    internal fun humanizeMathText(raw: String): String {
        var text = raw.trim()
        if (text.isEmpty()) return ""

        // Blanks
        text = text.replace(Regex("_{2,}"), " blank ")

        // Units with superscripts before generic superscript replacement
        text = text.replace("cm²", " square centimetres ")
        text = text.replace("cm³", " cubic centimetres ")
        text = text.replace("m²", " square metres ")
        text = text.replace("m³", " cubic metres ")
        text = text.replace("mm²", " square millimetres ")

        // Common fractions
        text = text.replace("½", " one half ")
        text = text.replace("¼", " one quarter ")
        text = text.replace("¾", " three quarters ")
        text = text.replace("⅓", " one third ")
        text = text.replace("⅔", " two thirds ")

        // Operators and mathematical symbols
        text = text.replace("×", " times ")
        text = text.replace("÷", " divided by ")
        text = text.replace("−", " minus ")
        text = text.replace(" - ", " minus ")
        text = text.replace("+", " plus ")
        text = text.replace("=", " equals ")
        text = text.replace("≤", " is less than or equal to ")
        text = text.replace("≥", " is greater than or equal to ")
        text = text.replace("<", " is less than ")
        text = text.replace(">", " is greater than ")
        text = text.replace("²", " squared ")
        text = text.replace("³", " cubed ")
        text = text.replace("√", " square root of ")
        text = text.replace("≈", " approximately equals ")
        text = text.replace("□", " missing number ")
        text = text.replace("°", " degrees ")
        text = text.replace("%", " percent ")
        text = text.replace("↔", " to ")
        text = text.replace("→", " to ")
        text = text.replace(" : ", " to ")

        // Negative numbers like -5 when preceded by start/space/operator
        text = text.replace(Regex("(?<=^|[\\s(,])-(?=\\d)"), "minus ")

        return text.replace(Regex("\\s+"), " ").trim()
    }
}
