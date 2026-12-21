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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.graphics.luminance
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
import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft
import kotlin.math.PI
import kotlin.math.sin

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
                            .size(20.dp)
                            .graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                            }
                    )
                    Text(
                        text = if (isSpeaking) "Speaking" else "Listen",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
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
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Slow",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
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
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Sentence",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                        fontWeight = FontWeight.Bold,
                        color = SunnyAmberOnSoft
                    )
                }
            }
        }
    }
}

/**
 * Prominent pertinent verb / action cue pill displayed right beside the question puzzle
 * (e.g., "Letter BEFORE", "Letter AFTER", "Find MISSING letter", "Needs CAPITAL letter").
 * ALL-CAPS action keywords are visually boosted so young readers can scan the task at a glance.
 */
@Composable
fun EnglishActionCuePill(
    cue: String,
    modifier: Modifier = Modifier
) {
    val styledCue = buildAnnotatedString {
        val tokens = cue.trim().split(Regex("\\s+"))
        tokens.forEachIndexed { idx, token ->
            if (idx > 0) append(" ")
            val letters = token.filter { it.isLetter() }
            val isEmphasisVerb = letters.length >= 2 && letters.all { it.isUpperCase() }
            if (isEmphasisVerb) {
                withStyle(
                    SpanStyle(
                        color = BerryPlum,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                ) {
                    append(token)
                }
            } else {
                withStyle(
                    SpanStyle(
                        color = BerryPlumOnSoft,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.5.sp
                    )
                ) {
                    append(token)
                }
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = BerryPlumSoft,
        border = BorderStroke(1.8.dp, BerryPlum.copy(alpha = 0.65f)),
        shadowElevation = 1.dp,
        modifier = modifier.testTag("english_action_cue_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            LilyPadEmblemIcon(size = 16.dp, tint = BerryPlum, showBloom = true)
            Text(
                text = styledCue,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 17.sp,
                    lineHeight = 22.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun EnglishVisualContent(
    visual: EnglishVisual,
    selectedPreview: String? = null,
    isCorrectPreview: Boolean? = null,
    actionCue: String? = null,
    promptText: String? = null,
    modifier: Modifier = Modifier
) {
    val dedupedCue = actionCue?.takeIf { cue ->
        cue.isNotBlank() && (promptText.isNullOrBlank() || !promptText.equals(cue, ignoreCase = true))
    }
    val showExternalCue = !dedupedCue.isNullOrBlank() &&
        visual !is EnglishVisual.HighlightQuoteCard &&
        visual !is EnglishVisual.ReadingPassageCard

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showExternalCue && dedupedCue != null) {
            EnglishActionCuePill(cue = dedupedCue)
        }
        when (visual) {
            is EnglishVisual.PhonicsSoundButtons -> PhonicsSoundButtonsView(visual)
            is EnglishVisual.WordPartsDiagram -> WordPartsDiagramView(visual)
            is EnglishVisual.SyllableBeatsDiagram -> SyllableBeatsDiagramView(visual)
            is EnglishVisual.ReadingPassageCard -> ReadingPassageCardView(visual)
            is EnglishVisual.ClozeSentenceCard -> ClozeSentenceCardView(visual, selectedPreview, isCorrectPreview)
            is EnglishVisual.MissingLettersWordCard -> MissingLettersWordCardView(visual, selectedPreview, isCorrectPreview)
            is EnglishVisual.HighlightQuoteCard -> HighlightQuoteCardView(visual, dedupedCue)
            is EnglishVisual.NonFictionFeatureCard -> NonFictionFeatureCardView(visual)
            is EnglishVisual.IntensityScaleCard -> IntensityScaleCardView(visual)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhonicsSoundButtonsView(visual: EnglishVisual.PhonicsSoundButtons) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_phonics")
    ) {
        if (visual.isAlienWord) {
            Surface(
                shape = RoundedCornerShape(50),
                color = BerryPlumSoft,
                border = BorderStroke(1.5.dp, BerryPlum.copy(alpha = 0.75f))
            ) {
                Text(
                    text = "Made-up Alien Word",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = BerryPlumOnSoft,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
        if (visual.isSplitDigraph && visual.segments.size >= 3) {
            // Render split digraph with a curved rainbow arc underneath connecting vowel and final 'e'
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val segCount = visual.segments.size.coerceAtLeast(3)
                val gapDp = if (maxWidth < 320.dp || segCount >= 5) 5.dp else 8.dp
                val rawTileWidth = ((maxWidth - gapDp * (segCount - 1)) / segCount).coerceAtMost(58.dp).coerceAtLeast(38.dp)
                val totalStripWidth = rawTileWidth * segCount + gapDp * (segCount - 1)
                val tileFontSize = if (rawTileWidth < 48.dp) 26.sp else 32.sp

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(gapDp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        visual.segments.forEachIndexed { idx, seg ->
                            val isHighlighted = idx == visual.highlightIndex ||
                                idx in visual.barIndices ||
                                (idx == visual.segments.lastIndex && (seg == "e" || seg == "?"))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isHighlighted) BerryPlumSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                border = BorderStroke(
                                    2.dp,
                                    if (isHighlighted) BerryPlum else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.width(rawTileWidth)
                            ) {
                                Text(
                                    text = seg,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = tileFontSize),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isHighlighted) BerryPlumOnSoft else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                    Canvas(
                        modifier = Modifier
                            .width(totalStripWidth)
                            .height(28.dp)
                    ) {
                    val segCount = visual.segments.size.coerceAtLeast(3)
                    val segWidth = size.width / segCount.toFloat()
                    val foundVowelIdx = (segCount - 2 downTo 0).firstOrNull { idx ->
                        val s = visual.segments[idx].lowercase()
                        s.length == 1 && s in listOf("a", "e", "i", "o", "u")
                    }
                    val vowelIdx = when {
                        visual.highlightIndex in 0 until segCount - 1 -> visual.highlightIndex
                        foundVowelIdx != null -> foundVowelIdx
                        else -> (segCount - 3).coerceAtLeast(0)
                    }
                    val startX = (vowelIdx + 0.5f) * segWidth
                    val endX = (segCount - 0.5f) * segWidth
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
                        color = BerryPlum.copy(alpha = 0.24f),
                        style = Stroke(width = 14f, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = path,
                        color = BerryPlum,
                        style = Stroke(width = 7f, cap = StrokeCap.Round)
                    )
                    for (i in 0 until segCount) {
                        if (i != vowelIdx && i != segCount - 1) {
                            val dotC = Offset((i + 0.5f) * segWidth, 13f)
                            drawCircle(
                                color = SproutEmerald.copy(alpha = 0.24f),
                                radius = 10.5f,
                                center = dotC
                            )
                            drawCircle(
                                color = SproutEmerald,
                                radius = 7.2f,
                                center = dotC
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.72f),
                                radius = 2.4f,
                                center = Offset(dotC.x - 2.2f, dotC.y - 2.2f)
                            )
                        }
                    }
                }
                }
            }
        } else {
            val buttonTransition = rememberInfiniteTransition(label = "phonics_dew_pulse")
            val pulse by buttonTransition.animateFloat(
                initialValue = 0f,
                targetValue = (2.0 * PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(2200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "phonics_dew_phase"
            )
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
                            modifier = Modifier.widthIn(min = 58.dp)
                        ) {
                            Text(
                                text = seg,
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 34.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isHighlighted) BerryPlumOnSoft else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        // Glossy pond dewdrop sound button (dot for 1 letter, reed bar for digraph/trigraph)
                        Canvas(
                            modifier = Modifier
                                .width(if (isMulti) 56.dp else 20.dp)
                                .height(16.dp)
                        ) {
                            val buttonColor = if (isHighlighted) BerryPlum else SproutEmerald
                            val highlightScale = if (isHighlighted) 1f + 0.08f * sin(pulse) else 1f
                            if (isMulti) {
                                val bh = size.height * 0.56f * highlightScale
                                val by = (size.height - bh) / 2f
                                if (isHighlighted) {
                                    drawRoundRect(
                                        color = buttonColor.copy(alpha = 0.24f),
                                        topLeft = Offset(0f, by - 2.dp.toPx()),
                                        size = Size(size.width, bh + 4.dp.toPx()),
                                        cornerRadius = CornerRadius(14.dp.toPx())
                                    )
                                }
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            if (isHighlighted) Color(0xFF9B8AFB) else PondLilyBright,
                                            buttonColor
                                        ),
                                        startY = by,
                                        endY = by + bh
                                    ),
                                    topLeft = Offset(2.dp.toPx(), by),
                                    size = Size(size.width - 4.dp.toPx(), bh),
                                    cornerRadius = CornerRadius(12.dp.toPx())
                                )
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.42f),
                                    topLeft = Offset(6.dp.toPx(), by + 1.5.dp.toPx()),
                                    size = Size(size.width - 12.dp.toPx(), bh * 0.30f),
                                    cornerRadius = CornerRadius(6.dp.toPx())
                                )
                            } else {
                                val r = size.height * 0.40f * highlightScale
                                val c = Offset(size.width / 2f, size.height / 2f)
                                if (isHighlighted) {
                                    drawCircle(
                                        color = buttonColor.copy(alpha = 0.25f),
                                        radius = r * 1.38f,
                                        center = c
                                    )
                                }
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            if (isHighlighted) Color(0xFFA799FF) else PondLilyBright,
                                            buttonColor
                                        ),
                                        center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                                        radius = r * 1.25f
                                    ),
                                    radius = r,
                                    center = c
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.72f),
                                    radius = r * 0.30f,
                                    center = Offset(c.x - r * 0.30f, c.y - r * 0.30f)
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
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            visual.parts.forEachIndexed { idx, (text, role) ->
                if (idx > 0) {
                    Box(
                        modifier = Modifier
                            .height(62.dp)
                            .padding(horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 28.sp),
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
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 30.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = textColor,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = role,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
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
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_syllables")
    ) {
        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = if (isDark) Color(0xFF2A2447) else BerryPlumSoft,
            border = BorderStroke(2.dp, BerryPlum.copy(alpha = if (isDark) 0.75f else 0.55f))
        ) {
            Text(
                text = visual.word,
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 38.sp, lineHeight = 46.sp),
                fontWeight = FontWeight.ExtraBold,
                color = if (isDark) Color(0xFFF5F2FF) else InkCharcoal,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 26.dp, vertical = 16.dp)
            )
        }

        // Avoid drawing a misleading fixed 4 lily pads: show exact beat count when known, or a neutral clap wave!
        val beatTransition = rememberInfiniteTransition(label = "syllable_lily_beats")
        val beatPhase by beatTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "syllable_beat_phase"
        )
        if (visual.syllableCount > 0) {
            val padCount = visual.syllableCount.coerceIn(1, 6)
            Canvas(
                modifier = Modifier
                    .width((padCount * 42).dp.coerceAtMost(260.dp))
                    .height(38.dp)
            ) {
                val stepX = size.width / padCount
                val cy = size.height / 2f
                for (i in 0 until padCount) {
                    val cx = stepX * (i + 0.5f)
                    drawCountingLilyPad(
                        center = Offset(cx, cy),
                        radius = if (i % 2 == 0) 13.dp.toPx() else 11.dp.toPx(),
                        primaryGreen = if (i % 2 == 0) SproutEmerald else PondLilyBright,
                        phase = beatPhase,
                        index = i,
                        hasBlossom = i % 2 == 0
                    )
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(50),
                color = SproutEmeraldSoft,
                border = BorderStroke(1.2.dp, SproutEmerald.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = SproutEmeraldOnSoft,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer {
                                val pulse = 0.92f + 0.14f * sin(beatPhase)
                                scaleX = pulse
                                scaleY = pulse
                            }
                    )
                    Text(
                        text = "Clap each beat as you say it aloud",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                        fontWeight = FontWeight.Bold,
                        color = SproutEmeraldOnSoft
                    )
                }
            }
        }

        if (!visual.clueEmojiLabel.isNullOrBlank()) {
            ClueBadge(text = visual.clueEmojiLabel)
        }
    }
}

@Composable
private fun ReadingPassageCardView(visual: EnglishVisual.ReadingPassageCard) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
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
                .lilyPadCornerWatermark(
                    tint = SunnyAmber,
                    alpha = 0.08f,
                    topRight = false,
                    scaleFraction = 0.30f
                )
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
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = visual.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 28.sp),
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
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                        fontWeight = FontWeight.Bold,
                        color = BerryPlumOnSoft,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                    )
                }
            }

            if (visual.showLineNumbers && visual.passage.contains('\n')) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    visual.passage.split('\n').forEachIndexed { lineIdx, line ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${lineIdx + 1}",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = BerryPlum.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .widthIn(min = 18.dp)
                                    .padding(top = 6.dp)
                            )
                            Text(
                                text = buildHighlightedText(
                                    fullText = line,
                                    highlight = visual.highlightWord,
                                    highlightBg = SunnyAmber.copy(alpha = 0.38f),
                                    highlightFg = titleColor
                                ),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 20.sp,
                                    lineHeight = 29.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = passageColor,
                                textAlign = TextAlign.Start
                            )
                        }
                    }
                }
            } else {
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
                        lineHeight = 31.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = passageColor,
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}

@Composable
private fun ClozeSentenceCardView(
    visual: EnglishVisual.ClozeSentenceCard,
    selectedPreview: String?,
    isCorrectPreview: Boolean? = null
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.5.dp, BerryPlum.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_cloze")
    ) {
        val isTrailingPunct = visual.afterBlank.isBlank() && visual.blankHint.length <= 2
        val gapDisplay = when {
            !selectedPreview.isNullOrBlank() -> " $selectedPreview "
            isTrailingPunct -> " ? "
            else -> " ${visual.blankHint} "
        }
        val gapBg = when (isCorrectPreview) {
            true -> SproutEmeraldSoft
            false -> SproutEmeraldSoft
            null -> BerryPlumSoft
        }
        val gapFg = when (isCorrectPreview) {
            true, false -> SproutEmeraldOnSoft
            null -> BerryPlumOnSoft
        }
        val annotated = buildAnnotatedString {
            append(visual.beforeBlank)
            if (visual.beforeBlank.isNotEmpty() && !visual.beforeBlank.endsWith(" ") && !isTrailingPunct) {
                append(" ")
            } else if (isTrailingPunct && visual.beforeBlank.isNotEmpty()) {
                append(" ")
            }
            withStyle(
                SpanStyle(
                    background = gapBg,
                    color = gapFg,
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
                fontSize = 26.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MissingLettersWordCardView(
    visual: EnglishVisual.MissingLettersWordCard,
    selectedPreview: String?,
    isCorrectPreview: Boolean? = null
) {
    val slotCount = visual.displaySlots.size
    val fontSize = when {
        slotCount <= 6 -> 34.sp
        slotCount <= 8 -> 30.sp
        else -> 26.sp
    }
    val regularMinWidth = when {
        slotCount <= 6 -> 50.dp
        slotCount <= 8 -> 42.dp
        else -> 36.dp
    }
    val gapMinWidth = when {
        slotCount <= 6 -> 56.dp
        slotCount <= 8 -> 48.dp
        else -> 42.dp
    }
    val hPad = if (slotCount <= 6) 12.dp else if (slotCount <= 8) 10.dp else 8.dp
    val vPad = if (slotCount <= 6) 10.dp else 8.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_missing_letters")
    ) {
        val gapTransition = rememberInfiniteTransition(label = "missing_letter_gap_pulse")
        val gapPulse by gapTransition.animateFloat(
            initialValue = 0.65f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 950, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "missing_letter_gap_alpha"
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            visual.displaySlots.forEach { slot ->
                val isGap = slot == "?" || slot == "_" || slot == "__"
                val shownText = if (isGap && !selectedPreview.isNullOrBlank()) selectedPreview else slot
                val gapBg = if (isGap && isCorrectPreview != null) SproutEmeraldSoft else if (isGap) BerryPlumSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                val gapBorder = if (isGap && isCorrectPreview != null) SproutEmerald else if (isGap) BerryPlum.copy(alpha = gapPulse) else MaterialTheme.colorScheme.outline
                val gapFg = if (isGap && isCorrectPreview != null) SproutEmeraldOnSoft else if (isGap) BerryPlumOnSoft else MaterialTheme.colorScheme.onSurface
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = gapBg,
                    border = BorderStroke(
                        width = if (isGap) 2.6.dp else 1.5.dp,
                        color = gapBorder
                    ),
                    shadowElevation = if (isGap) 3.dp else 0.dp,
                    modifier = Modifier.widthIn(min = if (isGap) gapMinWidth else regularMinWidth)
                ) {
                    Text(
                        text = shownText,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = fontSize),
                        fontWeight = FontWeight.ExtraBold,
                        color = gapFg,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = hPad, vertical = vPad)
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
private fun NonFictionFeatureCardView(visual: EnglishVisual.NonFictionFeatureCard) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = SkyCeruleanSoft.copy(alpha = 0.55f),
        border = BorderStroke(1.6.dp, SkyCerulean.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_nonfiction")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Illustrated mini open-book icon schematic
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, SkyCerulean.copy(alpha = 0.7f)),
                modifier = Modifier.size(width = 58.dp, height = 68.dp)
            ) {
                Canvas(modifier = Modifier.padding(8.dp)) {
                    val w = size.width
                    val h = size.height
                    // Header bar
                    drawRoundRect(SkyCerulean, Offset(0f, 0f), Size(w, h * 0.14f), CornerRadius(3.dp.toPx()))
                    // Text skeleton lines
                    for (r in 0..3) {
                        val y = h * (0.28f + r * 0.16f)
                        val lineW = if (r == 3) w * 0.6f else w
                        drawRoundRect(InkCharcoal.copy(alpha = 0.22f), Offset(0f, y), Size(lineW, h * 0.08f), CornerRadius(2.dp.toPx()))
                    }
                    // Highlighted "?" badge representing the mystery feature
                    drawCircle(SunnyAmber, radius = 9.dp.toPx(), center = Offset(w * 0.80f, h * 0.80f))
                }
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BerryPlumSoft,
                    border = BorderStroke(1.dp, BerryPlum.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = visual.hintTag,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = BerryPlumOnSoft,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = visual.clueText,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, lineHeight = 26.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun IntensityScaleCardView(visual: EnglishVisual.IntensityScaleCard) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = SunnyAmberSoft.copy(alpha = 0.48f),
        border = BorderStroke(1.5.dp, SunnyAmber.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_intensity")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = visual.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = SunnyAmberOnSoft
            )
            // Gradient meter bar from soft to strong
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            ) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(SkyCerulean.copy(alpha = 0.45f), SunnyAmber, BerryPlum)
                    ),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(visual.stepOne to SkyCeruleanSoft, visual.stepTwo to SunnyAmberSoft, "?" to BerryPlumSoft).forEachIndexed { idx, (word, bg) ->
                    if (idx > 0) {
                        Text("→", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bg,
                        border = BorderStroke(1.5.dp, if (idx == 2) BerryPlum else MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = word,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightQuoteCardView(
    visual: EnglishVisual.HighlightQuoteCard,
    actionCue: String? = null
) {
    val effectiveCue = actionCue?.takeIf { it.isNotBlank() } ?: visual.badgeLabel
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("english_visual_quote")
    ) {
        if (!effectiveCue.isNullOrBlank()) {
            EnglishActionCuePill(cue = effectiveCue)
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
            val textStyle = when {
                visual.text.length <= 10 -> MaterialTheme.typography.displaySmall.copy(
                    fontSize = 38.sp,
                    lineHeight = 46.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                visual.text.length <= 24 -> MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 31.sp,
                    lineHeight = 39.sp,
                    fontWeight = FontWeight.Bold
                )
                else -> MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 25.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = annotated,
                style = textStyle,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            )
        }
    }
}

@Composable
private fun ClueBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SunnyAmberSoft.copy(alpha = 0.85f),
        border = BorderStroke(1.2.dp, SunnyAmber.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 19.sp, lineHeight = 26.sp),
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Bold,
            color = SunnyAmberOnSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp)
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
