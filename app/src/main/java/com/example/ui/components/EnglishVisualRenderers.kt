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
                        text = if (isSpeaking) "Listening" else "Listen",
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
    actionCue: String? = null,
    modifier: Modifier = Modifier
) {
    val showExternalCue = !actionCue.isNullOrBlank() &&
        visual !is EnglishVisual.HighlightQuoteCard &&
        visual !is EnglishVisual.ReadingPassageCard

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showExternalCue && actionCue != null) {
            EnglishActionCuePill(cue = actionCue)
        }
        when (visual) {
            is EnglishVisual.PhonicsSoundButtons -> PhonicsSoundButtonsView(visual)
            is EnglishVisual.WordPartsDiagram -> WordPartsDiagramView(visual)
            is EnglishVisual.SyllableBeatsDiagram -> SyllableBeatsDiagramView(visual)
            is EnglishVisual.ReadingPassageCard -> ReadingPassageCardView(visual)
            is EnglishVisual.ClozeSentenceCard -> ClozeSentenceCardView(visual, selectedPreview)
            is EnglishVisual.MissingLettersWordCard -> MissingLettersWordCardView(visual, selectedPreview)
            is EnglishVisual.HighlightQuoteCard -> HighlightQuoteCardView(visual, actionCue)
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
                    val vowelIdx = if (visual.highlightIndex in 0 until segCount - 1) {
                        visual.highlightIndex
                    } else {
                        (segCount - 3).coerceAtLeast(0)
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

        // Animated pond lily-pad stepping beats with ripples!
        val beatTransition = rememberInfiniteTransition(label = "syllable_lily_beats")
        val beatPhase by beatTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "syllable_beat_phase"
        )
        Canvas(
            modifier = Modifier
                .width(164.dp)
                .height(38.dp)
        ) {
            val padCount = 4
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

            val annotated = buildHighlightedText(
                fullText = visual.passage,
                highlight = visual.highlightWord,
                highlightBg = SunnyAmber.copy(alpha = 0.38f),
                highlightFg = titleColor
            )

            Text(
                text = annotated,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 22.sp,
                    lineHeight = 32.sp,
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
    selectedPreview: String?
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
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isGap) BerryPlumSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(
                        width = if (isGap) 2.6.dp else 1.5.dp,
                        color = if (isGap) BerryPlum.copy(alpha = gapPulse) else MaterialTheme.colorScheme.outline
                    ),
                    shadowElevation = if (isGap) 3.dp else 0.dp,
                    modifier = Modifier.widthIn(min = if (isGap) gapMinWidth else regularMinWidth)
                ) {
                    Text(
                        text = shownText,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = fontSize),
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isGap) BerryPlumOnSoft else MaterialTheme.colorScheme.onSurface,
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
