package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.domain.model.EnglishVisual
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumOnSoft
import com.example.ui.theme.BerryPlumSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanOnSoft
import com.example.ui.theme.SkyCeruleanSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldOnSoft
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UkSpeechControlBar(
    speechText: String?,
    speechSentence: String?,
    soundEnabled: Boolean,
    isSpeaking: Boolean,
    onSpeak: () -> Unit,
    onSpeakSlow: () -> Unit,
    onSpeakSentence: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (speechText.isNullOrBlank() && speechSentence.isNullOrBlank()) return

    val pulseTransition = rememberInfiniteTransition(label = "tts_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isSpeaking) 1.12f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tts_scale"
    )

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        if (!speechText.isNullOrBlank()) {
            Surface(
                onClick = onSpeak,
                shape = RoundedCornerShape(50),
                color = if (isSpeaking) BerryPlum else BerryPlumSoft,
                border = BorderStroke(1.5.dp, BerryPlum.copy(alpha = if (isSpeaking) 1f else 0.7f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tts_speak_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Filled.GraphicEq else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Listen in UK English",
                        tint = if (isSpeaking) Color.White else BerryPlumOnSoft,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                            }
                    )
                    Text(
                        text = if (isSpeaking) "Listening" else "Listen",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isSpeaking) Color.White else BerryPlumOnSoft
                    )
                }
            }

            Surface(
                onClick = onSpeakSlow,
                shape = RoundedCornerShape(50),
                color = SkyCeruleanSoft,
                border = BorderStroke(1.5.dp, SkyCerulean.copy(alpha = 0.7f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tts_slow_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Speed,
                        contentDescription = "Listen slowly",
                        tint = SkyCeruleanOnSoft,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Slow",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = SkyCeruleanOnSoft
                    )
                }
            }
        }

        if (!speechSentence.isNullOrBlank()) {
            Surface(
                onClick = onSpeakSentence,
                shape = RoundedCornerShape(50),
                color = SunnyAmberSoft,
                border = BorderStroke(1.5.dp, SunnyAmber.copy(alpha = 0.75f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tts_sentence_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.RecordVoiceOver,
                        contentDescription = "Hear word in a sentence",
                        tint = SunnyAmberOnSoft,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Sentence",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = SunnyAmberOnSoft
                    )
                }
            }
        }
    }
}

@Composable
fun EnglishVisualContent(
    visual: EnglishVisual,
    selectedPreview: String? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        when (visual) {
            is EnglishVisual.PhonicsSoundButtons -> PhonicsSoundButtonsView(visual)
            is EnglishVisual.WordPartsDiagram -> WordPartsDiagramView(visual)
            is EnglishVisual.SyllableBeatsDiagram -> SyllableBeatsDiagramView(visual)
            is EnglishVisual.ReadingPassageCard -> ReadingPassageCardView(visual)
            is EnglishVisual.ClozeSentenceCard -> ClozeSentenceCardView(visual, selectedPreview)
            is EnglishVisual.MissingLettersWordCard -> MissingLettersWordCardView(visual, selectedPreview)
            is EnglishVisual.HighlightQuoteCard -> HighlightQuoteCardView(visual)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhonicsSoundButtonsView(visual: EnglishVisual.PhonicsSoundButtons) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_phonics")
    ) {
        if (visual.isSplitDigraph && visual.segments.size >= 3) {
            // Render split digraph with a curved rainbow arc underneath connecting vowel and final 'e'
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    visual.segments.forEachIndexed { idx, seg ->
                        val isHighlighted = idx == visual.highlightIndex ||
                            idx in visual.barIndices ||
                            (idx == visual.segments.lastIndex && (seg == "e" || seg == "?"))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isHighlighted) BerryPlumSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(
                                2.dp,
                                if (isHighlighted) BerryPlum else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Text(
                                text = seg,
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isHighlighted) BerryPlumOnSoft else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                Canvas(
                    modifier = Modifier
                        .width((visual.segments.size * 56).dp)
                        .height(26.dp)
                ) {
                    val startX = size.width * 0.35f
                    val endX = size.width * 0.86f
                    val path = Path().apply {
                        moveTo(startX, 4f)
                        quadraticTo(
                            (startX + endX) / 2f,
                            size.height + 10f,
                            endX,
                            4f
                        )
                    }
                    drawPath(
                        path = path,
                        color = BerryPlum,
                        style = Stroke(width = 6f, cap = StrokeCap.Round)
                    )
                    drawCircle(
                        color = SproutEmerald,
                        radius = 6f,
                        center = Offset(size.width * 0.14f, 12f)
                    )
                }
            }
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                visual.segments.forEachIndexed { idx, seg ->
                    val isHighlighted = idx == visual.highlightIndex || idx in visual.barIndices
                    val isMulti = seg.length >= 2 || idx in visual.barIndices
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isHighlighted) BerryPlumSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(
                                2.dp,
                                if (isHighlighted) BerryPlum else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.widthIn(min = 50.dp)
                        ) {
                            Text(
                                text = seg,
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isHighlighted) BerryPlumOnSoft else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        // Sound button dot (1 letter) or bar (digraph/trigraph)
                        Canvas(
                            modifier = Modifier
                                .width(if (isMulti) 46.dp else 14.dp)
                                .height(12.dp)
                        ) {
                            val buttonColor = if (isHighlighted) BerryPlum else SproutEmerald
                            if (isMulti) {
                                drawRoundRect(
                                    color = buttonColor,
                                    topLeft = Offset(0f, size.height * 0.25f),
                                    size = Size(size.width, size.height * 0.55f),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            } else {
                                drawCircle(
                                    color = buttonColor,
                                    radius = size.height * 0.45f,
                                    center = Offset(size.width / 2f, size.height / 2f)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!visual.clueText.isNullOrBlank()) {
            ClueBadge(text = visual.clueText)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordPartsDiagramView(visual: EnglishVisual.WordPartsDiagram) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_word_parts")
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            visual.parts.forEachIndexed { idx, (text, role) ->
                if (idx > 0) {
                    Box(
                        modifier = Modifier
                            .height(54.dp)
                            .padding(horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val (bgColor, borderColor, textColor) = when {
                    role.contains("Prefix", ignoreCase = true) -> Triple(SkyCeruleanSoft, SkyCerulean, SkyCeruleanOnSoft)
                    role.contains("Suffix", ignoreCase = true) -> Triple(BerryPlumSoft, BerryPlum, BerryPlumOnSoft)
                    role.contains("Root", ignoreCase = true) -> Triple(SproutEmeraldSoft, SproutEmerald, SproutEmeraldOnSoft)
                    else -> Triple(SunnyAmberSoft, SunnyAmber, SunnyAmberOnSoft)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(2.dp, borderColor)
                    ) {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 25.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = textColor,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = role,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 15.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (!visual.resultPreview.isNullOrBlank()) {
            ClueBadge(text = visual.resultPreview)
        }
    }
}

@Composable
private fun SyllableBeatsDiagramView(visual: EnglishVisual.SyllableBeatsDiagram) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_syllables")
    ) {
        val isDark = isSystemInDarkTheme()
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = if (isDark) Color(0xFF2A2447) else BerryPlumSoft,
            border = BorderStroke(2.dp, BerryPlum.copy(alpha = if (isDark) 0.75f else 0.55f))
        ) {
            Text(
                text = visual.word,
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 34.sp, lineHeight = 40.sp),
                fontWeight = FontWeight.ExtraBold,
                color = if (isDark) Color(0xFFF5F2FF) else InkCharcoal,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(4) { i ->
                Box(
                    modifier = Modifier
                        .size(if (i % 2 == 0) 12.dp else 9.dp)
                        .background(
                            color = if (i % 2 == 0) SproutEmerald.copy(alpha = 0.7f) else SunnyAmber.copy(alpha = 0.7f),
                            shape = CircleShape
                        )
                )
            }
        }

        if (!visual.clueEmojiLabel.isNullOrBlank()) {
            ClueBadge(text = visual.clueEmojiLabel)
        }
    }
}

@Composable
private fun ReadingPassageCardView(visual: EnglishVisual.ReadingPassageCard) {
    val isDark = isSystemInDarkTheme()
    val cardBg = if (isDark) Color(0xFF26231B) else SunnyAmberSoft.copy(alpha = 0.58f)
    val titleColor = if (isDark) Color(0xFFFFF8E7) else InkCharcoal
    val passageColor = if (isDark) Color(0xFFF3F6F1) else InkCharcoal
    val bookIconTint = if (isDark) Color(0xFFC2B5FF) else BerryPlumOnSoft

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.5.dp, SunnyAmber.copy(alpha = if (isDark) 0.7f else 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_reading_passage")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = bookIconTint,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = visual.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 27.sp),
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = BerryPlumSoft,
                    border = BorderStroke(1.dp, BerryPlum.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = visual.genreTag,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                        fontWeight = FontWeight.Bold,
                        color = BerryPlumOnSoft,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            val annotated = buildHighlightedText(
                fullText = visual.passage,
                highlight = visual.highlightWord,
                highlightBg = SunnyAmber.copy(alpha = 0.38f),
                highlightFg = titleColor
            )

            Text(
                text = annotated,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 21.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = passageColor,
                textAlign = TextAlign.Start
            )
        }
    }
}

@Composable
private fun ClozeSentenceCardView(
    visual: EnglishVisual.ClozeSentenceCard,
    selectedPreview: String?
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.5.dp, BerryPlum.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_cloze")
    ) {
        val gapDisplay = if (!selectedPreview.isNullOrBlank()) " $selectedPreview " else " ${visual.blankHint} "
        val annotated = buildAnnotatedString {
            append(visual.beforeBlank)
            if (visual.beforeBlank.isNotEmpty() && !visual.beforeBlank.endsWith(" ")) {
                append(" ")
            }
            withStyle(
                SpanStyle(
                    background = BerryPlumSoft,
                    color = BerryPlumOnSoft,
                    fontWeight = FontWeight.ExtraBold
                )
            ) {
                append(gapDisplay)
            }
            if (visual.afterBlank.isNotEmpty() && !visual.afterBlank.startsWith(" ") && !visual.afterBlank.first().let { it in ".,?!;:" }) {
                append(" ")
            }
            append(visual.afterBlank)
        }

        Text(
            text = annotated,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 24.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MissingLettersWordCardView(
    visual: EnglishVisual.MissingLettersWordCard,
    selectedPreview: String?
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_missing_letters")
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            visual.displaySlots.forEach { slot ->
                val isGap = slot == "?" || slot == "_" || slot == "__"
                val shownText = if (isGap && !selectedPreview.isNullOrBlank()) selectedPreview else slot
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isGap) BerryPlumSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(
                        width = if (isGap) 2.5.dp else 1.5.dp,
                        color = if (isGap) BerryPlum else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.widthIn(min = if (isGap) 46.dp else 38.dp)
                ) {
                    Text(
                        text = shownText,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isGap) BerryPlumOnSoft else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (!visual.clueText.isNullOrBlank()) {
            ClueBadge(text = visual.clueText)
        }
    }
}

@Composable
private fun HighlightQuoteCardView(visual: EnglishVisual.HighlightQuoteCard) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_quote")
    ) {
        if (!visual.badgeLabel.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(50),
                color = BerryPlumSoft,
                border = BorderStroke(1.dp, BerryPlum.copy(alpha = 0.45f))
            ) {
                Text(
                    text = visual.badgeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = BerryPlumOnSoft,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            val annotated = buildHighlightedText(
                fullText = visual.text,
                highlight = visual.highlightedSubstring,
                highlightBg = BerryPlumSoft,
                highlightFg = BerryPlumOnSoft
            )
            Text(
                text = annotated,
                style = if (visual.text.length <= 24) {
                    MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
                } else {
                    MaterialTheme.typography.headlineSmall.copy(fontSize = 23.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                },
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            )
        }
    }
}

@Composable
private fun ClueBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SunnyAmberSoft.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, SunnyAmber.copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, lineHeight = 24.sp),
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Bold,
            color = SunnyAmberOnSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

private fun buildHighlightedText(
    fullText: String,
    highlight: String?,
    highlightBg: Color,
    highlightFg: Color
) = buildAnnotatedString {
    if (highlight.isNullOrBlank()) {
        append(fullText)
        return@buildAnnotatedString
    }
    val startIdx = fullText.indexOf(highlight, ignoreCase = true)
    if (startIdx < 0) {
        append(fullText)
        return@buildAnnotatedString
    }
    val endIdx = startIdx + highlight.length
    append(fullText.substring(0, startIdx))
    withStyle(
        SpanStyle(
            background = highlightBg,
            color = highlightFg,
            fontWeight = FontWeight.ExtraBold
        )
    ) {
        append(fullText.substring(startIdx, endIdx))
    }
    append(fullText.substring(endIdx))
}
