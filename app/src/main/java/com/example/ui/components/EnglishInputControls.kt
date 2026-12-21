package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontFamily
import com.example.domain.generator.english.EnglishGenHelpers
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumOnSoft
import com.example.ui.theme.BerryPlumSoft
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanOnSoft
import com.example.ui.theme.SkyCeruleanSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldOnSoft
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.viewmodel.AnswerFeedback

/**
 * Interactive letter-tile scramble & audio-spelling pad.
 * Tracks tile selections by index into [tilePool] so repeated letters work reliably.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LetterTileScramblePad(
    tilePool: List<String>,
    selectedIndices: List<Int>,
    targetSlotCount: Int,
    feedback: AnswerFeedback,
    onTapBankTile: (Int) -> Unit,
    onRemoveSlotAt: (Int) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false
) {
    val slotCount = targetSlotCount.coerceAtLeast(1)
    val selectedSet = selectedIndices.toSet()
    val isInteractive = feedback is AnswerFeedback.Idle
    val haptics = rememberFroggyHaptics()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compactMode) 7.dp else 10.dp)
    ) {
        // Answer slot tray
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("letter_answer_tray")
        ) {
            repeat(slotCount) { slotPos ->
                val bankIdx = selectedIndices.getOrNull(slotPos)
                val letter = bankIdx?.let { tilePool.getOrNull(it) }
                val borderColor = when {
                    feedback is AnswerFeedback.Correct -> SproutEmerald
                    feedback is AnswerFeedback.Incorrect -> GentleCoral
                    letter != null -> BerryPlum
                    else -> MaterialTheme.colorScheme.outline
                }
                val bgColor = when {
                    feedback is AnswerFeedback.Correct -> SproutEmeraldSoft
                    letter != null -> BerryPlumSoft
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                }

                val slotWidth = when {
                    slotCount >= 9 -> 40.dp
                    slotCount >= 7 -> 44.dp
                    else -> if (compactMode) 48.dp else 52.dp
                }
                val slotHeight = when {
                    compactMode -> 48.dp
                    slotCount >= 9 -> 54.dp
                    else -> 58.dp
                }
                val slotFontSize = when {
                    slotCount >= 9 -> 24.sp
                    slotCount >= 7 -> 27.sp
                    compactMode -> 28.sp
                    else -> 32.sp
                }

                Surface(
                    onClick = {
                        if (isInteractive && letter != null) {
                            haptics.tileSnap()
                            onRemoveSlotAt(slotPos)
                        }
                    },
                    enabled = isInteractive && letter != null,
                    shape = RoundedCornerShape(14.dp),
                    color = bgColor,
                    border = BorderStroke(2.dp, borderColor),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(width = slotWidth, height = slotHeight)
                        .testTag("letter_slot_$slotPos")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = letter ?: "",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = slotFontSize
                            ),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (feedback is AnswerFeedback.Correct) SproutEmeraldOnSoft else BerryPlumOnSoft
                        )
                    }
                }
            }
        }

        // Letter tile bank
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("letter_tile_bank")
        ) {
            tilePool.forEachIndexed { idx, letter ->
                val isUsed = idx in selectedSet
                val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                val faceColor = if (isUsed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                val lipColor = if (isDark) Color(0xFF1F382E) else BerryPlum.copy(alpha = 0.24f)
                val outlineColor = if (isUsed) MaterialTheme.colorScheme.outline.copy(alpha = 0.35f) else BerryPlum.copy(alpha = 0.52f)
                Surface(
                    onClick = {
                        if (isInteractive && !isUsed) {
                            haptics.tileSnap()
                            onTapBankTile(idx)
                        }
                    },
                    enabled = isInteractive && !isUsed,
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .size(width = if (compactMode) 50.dp else 54.dp, height = if (compactMode) 52.dp else 60.dp)
                        .alpha(if (isUsed) 0.32f else 1f)
                        .drawBehind {
                            drawTactilePondKeycap(
                                topColor = faceColor,
                                bottomLipColor = if (isUsed) faceColor else lipColor,
                                borderColor = outlineColor,
                                cornerRadiusPx = 16.dp.toPx(),
                                lipDepthPx = if (isUsed) 0f else 3.5.dp.toPx()
                            )
                        }
                        .testTag("letter_tile_$idx")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(bottom = if (isUsed) 0.dp else 3.dp)
                    ) {
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 29.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Control row: Clear, Backspace, Check
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onClear,
                enabled = isInteractive && selectedIndices.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(0.85f)
                    .height(50.dp)
                    .testTag("english_clear_tiles")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear letters",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                onClick = onBackspace,
                enabled = isInteractive && selectedIndices.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(0.75f)
                    .height(52.dp)
                    .testTag("english_backspace_tile")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Remove last letter",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onSubmit,
                enabled = isInteractive && selectedIndices.size >= slotCount,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BerryPlum),
                modifier = Modifier
                    .weight(1.2f)
                    .height(52.dp)
                    .testTag("english_check_tiles")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Check",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Interactive word / clause / story-sequence ordering builder.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceOrderBuilderPad(
    tilePool: List<String>,
    selectedIndices: List<Int>,
    feedback: AnswerFeedback,
    onTapBankTile: (Int) -> Unit,
    onRemoveSlotAt: (Int) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit = {
        if (selectedIndices.isNotEmpty()) onRemoveSlotAt(selectedIndices.lastIndex)
    },
    onSubmit: () -> Unit,
    submitLabel: String = "Check Order",
    modifier: Modifier = Modifier,
    compactMode: Boolean = false
) {
    val selectedSet = selectedIndices.toSet()
    val isInteractive = feedback is AnswerFeedback.Idle
    val isLongChips = tilePool.any { it.length > 22 }
    val haptics = rememberFroggyHaptics()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compactMode) 7.dp else 10.dp)
    ) {
        // Ordered sentence tray
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = when (feedback) {
                is AnswerFeedback.Correct -> SproutEmeraldSoft
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            },
            border = BorderStroke(
                2.dp,
                when (feedback) {
                    is AnswerFeedback.Correct -> SproutEmerald
                    is AnswerFeedback.Incorrect -> GentleCoral
                    AnswerFeedback.Idle -> BerryPlum.copy(alpha = 0.5f)
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .testTag("sentence_builder_tray")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .lilyPadCornerWatermark(
                        tint = if (feedback is AnswerFeedback.Correct) SproutEmerald else BerryPlum,
                        alpha = 0.06f,
                        topRight = true,
                        scaleFraction = 0.42f
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                if (selectedIndices.isEmpty()) {
                    Text(
                        text = "Tap the tiles below in the right order...",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        selectedIndices.forEachIndexed { slotPos, bankIdx ->
                            val chipText = tilePool.getOrNull(bankIdx).orEmpty()
                            Surface(
                                onClick = {
                                    if (isInteractive) {
                                        haptics.tileSnap()
                                        onRemoveSlotAt(slotPos)
                                    }
                                },
                                enabled = isInteractive,
                                shape = RoundedCornerShape(14.dp),
                                color = BerryPlum,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sentence_slot_$slotPos")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isLongChips) {
                                        Text(
                                            text = "${slotPos + 1}.",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                    Text(
                                        text = chipText,
                                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 21.sp, lineHeight = 27.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bank of shuffled words or story steps
        if (isLongChips) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sentence_tile_bank"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tilePool.forEachIndexed { idx, stepText ->
                    val isUsed = idx in selectedSet
                    Surface(
                        onClick = {
                            if (isInteractive && !isUsed) {
                                haptics.tileSnap()
                                onTapBankTile(idx)
                            }
                        },
                        enabled = isInteractive && !isUsed,
                        shape = RoundedCornerShape(16.dp),
                        color = if (isUsed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.8.dp,
                            if (isUsed) MaterialTheme.colorScheme.outline.copy(alpha = 0.3f) else SkyCerulean.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .alpha(if (isUsed) 0.35f else 1f)
                            .testTag("sentence_tile_$idx")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = stepText,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp, lineHeight = 27.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sentence_tile_bank")
            ) {
                tilePool.forEachIndexed { idx, word ->
                    val isUsed = idx in selectedSet
                    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                    val faceColor = if (isUsed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                    val lipColor = if (isDark) Color(0xFF1F382E) else SkyCerulean.copy(alpha = 0.25f)
                    val outlineColor = if (isUsed) MaterialTheme.colorScheme.outline.copy(alpha = 0.3f) else SkyCerulean.copy(alpha = 0.58f)
                    Surface(
                        onClick = {
                            if (isInteractive && !isUsed) {
                                haptics.tileSnap()
                                onTapBankTile(idx)
                            }
                        },
                        enabled = isInteractive && !isUsed,
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .heightIn(min = 54.dp)
                            .alpha(if (isUsed) 0.3f else 1f)
                            .drawBehind {
                                drawTactilePondKeycap(
                                    topColor = faceColor,
                                    bottomLipColor = if (isUsed) faceColor else lipColor,
                                    borderColor = outlineColor,
                                    cornerRadiusPx = 16.dp.toPx(),
                                    lipDepthPx = if (isUsed) 0f else 3.5.dp.toPx()
                                )
                            }
                            .testTag("sentence_tile_$idx")
                    ) {
                        Box(
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = if (isUsed) 10.dp else 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = word,
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 23.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Clear + Backspace + Check row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onClear,
                enabled = isInteractive && selectedIndices.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(0.85f)
                    .height(50.dp)
                    .testTag("sentence_clear_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear order",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                onClick = onBackspace,
                enabled = isInteractive && selectedIndices.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(0.70f)
                    .height(50.dp)
                    .testTag("sentence_backspace_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Undo last word",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onSubmit,
                enabled = isInteractive && selectedIndices.size == tilePool.size && tilePool.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BerryPlum),
                modifier = Modifier
                    .weight(1.35f)
                    .height(50.dp)
                    .testTag("sentence_check_button")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = submitLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Interactive sentence where every word is a 48dp+ tappable chip.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TapWordSentencePad(
    sentenceTokens: List<String>,
    selectedWord: String,
    feedback: AnswerFeedback,
    onTapWord: (String) -> Unit,
    actionCue: String? = null,
    modifier: Modifier = Modifier
) {
    val isInteractive = feedback is AnswerFeedback.Idle
    val haptics = rememberFroggyHaptics()
    var pendingIdx by remember(sentenceTokens, feedback) { mutableStateOf<Int?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EnglishActionCuePill(
            cue = actionCue?.takeIf { it.isNotBlank() } ?: "Tap the MATCHING word"
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tap_word_sentence_pad")
        ) {
            sentenceTokens.forEachIndexed { idx, rawToken ->
                val cleaned = EnglishGenHelpers.cleanToken(rawToken)
                val isPending = isInteractive && pendingIdx == idx
                val isSelected = isPending || (selectedWord.isNotBlank() && cleaned.equals(selectedWord, ignoreCase = true))
                val bg = when {
                    isSelected && feedback is AnswerFeedback.Correct -> SproutEmeraldSoft
                    isSelected -> BerryPlumSoft
                    else -> MaterialTheme.colorScheme.surface
                }
                val border = when {
                    isSelected && feedback is AnswerFeedback.Correct -> SproutEmerald
                    isSelected -> BerryPlum
                    else -> BerryPlum.copy(alpha = 0.40f)
                }

                Surface(
                    onClick = {
                        if (isInteractive) {
                            haptics.tileSnap()
                            pendingIdx = idx
                        }
                    },
                    enabled = isInteractive,
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(if (isSelected) 2.2.dp else 1.4.dp, border),
                    shadowElevation = if (isSelected) 3.dp else 1.dp,
                    modifier = Modifier
                        .heightIn(min = 50.dp)
                        .testTag("tap_word_$idx")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = rawToken,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) BerryPlumOnSoft else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        if (isInteractive) {
            val chosenToken = pendingIdx?.let { sentenceTokens.getOrNull(it) }
            Button(
                onClick = {
                    if (chosenToken != null) {
                        haptics.confirm()
                        onTapWord(chosenToken)
                    }
                },
                enabled = chosenToken != null,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BerryPlum),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("tap_word_confirm_button")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (chosenToken != null) "Confirm \"$chosenToken\"" else "Tap a word above",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Interactive punctuation placement pad: interleaves sentence tokens with clickable glowing gap pills.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PunctuationDropPad(
    sentenceTokens: List<String>,
    markToPlace: String,
    feedback: AnswerFeedback,
    onTapGapAfterToken: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isInteractive = feedback is AnswerFeedback.Idle
    val haptics = rememberFroggyHaptics()
    var previewGapIdx by remember(sentenceTokens, feedback) { mutableStateOf<Int?>(null) }
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EnglishActionCuePill(cue = "Tap GAP to place  $markToPlace")

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("punctuation_drop_pad")
        ) {
            sentenceTokens.forEachIndexed { idx, token ->
                // Word chip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.heightIn(min = 50.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = token,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Clean neutral "+" insertion gap; previews the target mark only when selected!
                if (idx < sentenceTokens.lastIndex) {
                    val isPreview = isInteractive && previewGapIdx == idx
                    Surface(
                        onClick = {
                            if (isInteractive) {
                                haptics.tileSnap()
                                previewGapIdx = idx
                            }
                        },
                        enabled = isInteractive,
                        shape = RoundedCornerShape(14.dp),
                        color = if (isPreview) BerryPlum else BerryPlumSoft,
                        border = BorderStroke(if (isPreview) 2.2.dp else 1.5.dp, BerryPlum.copy(alpha = if (isPreview) 1f else 0.55f)),
                        shadowElevation = if (isPreview) 3.dp else 1.dp,
                        modifier = Modifier
                            .widthIn(min = 48.dp)
                            .heightIn(min = 48.dp)
                            .testTag("punctuation_gap_$idx")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isPreview) markToPlace else "+",
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = if (isPreview) 26.sp else 20.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isPreview) Color.White else BerryPlumOnSoft.copy(alpha = 0.72f)
                            )
                        }
                    }
                }
            }
        }

        if (isInteractive) {
            val chosenGap = previewGapIdx
            Button(
                onClick = {
                    if (chosenGap != null) {
                        haptics.confirm()
                        onTapGapAfterToken(chosenGap)
                    }
                },
                enabled = chosenGap != null,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BerryPlum),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("punctuation_confirm_button")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (chosenGap != null) "Place \"$markToPlace\" after \"${sentenceTokens.getOrElse(chosenGap) { "" }}\"" else "Tap a + spot above",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Tactile letter / digraph / phoneme chunk selector for MISSING_LETTERS.
 */
@Composable
fun MissingLettersChoicePad(
    choices: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false,
    eliminatedChoiceIndices: Set<Int> = emptySet()
) {
    val haptics = rememberFroggyHaptics()
    val useSingleRow = choices.size <= 4 && choices.all { it.length <= 3 }
    if (useSingleRow) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            choices.forEachIndexed { idx, chunk ->
                val isEliminated = idx in eliminatedChoiceIndices
                val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                val faceColor = if (isEliminated) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                val lipColor = if (isEliminated) faceColor else if (isDark) Color(0xFF1F382E) else BerryPlum.copy(alpha = 0.24f)
                Surface(
                    onClick = {
                        haptics.tap()
                        onSelect(chunk)
                    },
                    enabled = !isEliminated,
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(if (compactMode) 60.dp else 72.dp)
                        .alpha(if (isEliminated) 0.30f else 1f)
                        .drawBehind {
                            drawTactilePondKeycap(
                                topColor = faceColor,
                                bottomLipColor = lipColor,
                                borderColor = BerryPlum.copy(alpha = if (isEliminated) 0.18f else 0.55f),
                                cornerRadiusPx = 20.dp.toPx(),
                                lipDepthPx = if (isEliminated) 0f else 4.dp.toPx()
                            )
                        }
                        .testTag("missing_letter_choice_$chunk")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(bottom = 3.dp)
                    ) {
                        Text(
                            text = chunk,
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = if (compactMode) 27.sp else 30.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isEliminated) MaterialTheme.colorScheme.onSurfaceVariant else BerryPlum
                        )
                    }
                }
            }
        }
    } else {
        ResponsiveChoiceCards(
            choices = choices,
            accentColor = BerryPlum,
            onSelect = onSelect,
            modifier = modifier,
            compactMode = compactMode,
            eliminatedChoiceIndices = eliminatedChoiceIndices
        )
    }
}

/**
 * Responsive multiple-choice cards: 2-column grid for crisp short answers,
 * or full-width stacked tactile cards when options are longer phrases/sentences.
 */
@Composable
fun ResponsiveChoiceCards(
    choices: List<String>,
    onSelect: (String) -> Unit,
    accentColor: Color = MaterialTheme.colorScheme.secondary,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false,
    eliminatedChoiceIndices: Set<Int> = emptySet()
) {
    val haptics = rememberFroggyHaptics()
    val maxLen = choices.maxOfOrNull { it.length } ?: 0
    val useStackedLayout = maxLen > 16 || (choices.size == 3 && maxLen > 9)
    val looksLikeRoman = choices.isNotEmpty() && choices.all { s ->
        s.length in 2..15 && s.all { it in "IVXLCDM" }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compactMode) 7.dp else 9.dp)
    ) {
        if (useStackedLayout) {
            choices.forEachIndexed { idx, option ->
                val isEliminated = idx in eliminatedChoiceIndices
                val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                val faceColor = if (isEliminated) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                val lipColor = if (isEliminated) faceColor else if (isDark) Color(0xFF1B332A) else accentColor.copy(alpha = 0.22f)
                Surface(
                    onClick = {
                        haptics.tap()
                        onSelect(option)
                    },
                    enabled = !isEliminated,
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = if (compactMode) 50.dp else 58.dp)
                        .alpha(if (isEliminated) 0.30f else 1f)
                        .drawBehind {
                            drawTactilePondKeycap(
                                topColor = faceColor,
                                bottomLipColor = lipColor,
                                borderColor = accentColor.copy(alpha = if (isEliminated) 0.16f else 0.48f),
                                cornerRadiusPx = 18.dp.toPx(),
                                lipDepthPx = if (isEliminated) 0f else 3.5.dp.toPx()
                            )
                        }
                        .testTag("choice_$option")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .lilyPadCornerWatermark(tint = accentColor, alpha = 0.055f, topRight = true, scaleFraction = 0.42f)
                            .padding(
                                start = 14.dp,
                                end = 14.dp,
                                top = if (compactMode) 8.dp else 11.dp,
                                bottom = if (compactMode) 11.dp else 14.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = accentColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = ('A' + idx).toString(),
                                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accentColor
                                )
                            }
                        }
                        Text(
                            text = option,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = if (compactMode) 18.sp else 21.sp,
                                lineHeight = if (compactMode) 24.sp else 28.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            val chunkSize = if (choices.size == 3) 3 else 2
            val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            val indexedChoices = choices.mapIndexed { idx, opt -> idx to opt }
            indexedChoices.chunked(chunkSize).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { (idx, option) ->
                        val isEliminated = idx in eliminatedChoiceIndices
                        val faceColor = if (isEliminated) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                        val lipColor = if (isEliminated) faceColor else if (isDark) Color(0xFF1B332A) else accentColor.copy(alpha = 0.24f)
                        Surface(
                            onClick = {
                                haptics.tap()
                                onSelect(option)
                            },
                            enabled = !isEliminated,
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = if (compactMode) 58.dp else 70.dp)
                                .alpha(if (isEliminated) 0.30f else 1f)
                                .drawBehind {
                                    drawTactilePondKeycap(
                                        topColor = faceColor,
                                        bottomLipColor = lipColor,
                                        borderColor = accentColor.copy(alpha = if (isEliminated) 0.16f else 0.48f),
                                        cornerRadiusPx = 20.dp.toPx(),
                                        lipDepthPx = if (isEliminated) 0f else 4.dp.toPx()
                                    )
                                }
                                .testTag("choice_$option")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .lilyPadCornerWatermark(tint = accentColor, alpha = 0.05f, topRight = true, scaleFraction = 0.36f)
                                    .padding(start = 10.dp, end = 10.dp, top = 11.dp, bottom = 14.dp)
                            ) {
                                val optionStyle = when {
                                    option.length <= 3 -> MaterialTheme.typography.headlineMedium.copy(
                                        fontSize = 32.sp,
                                        lineHeight = 36.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    option.length <= 10 -> MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = 26.sp,
                                        lineHeight = 31.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    else -> MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 22.sp,
                                        lineHeight = 27.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = option,
                                    style = if (looksLikeRoman) optionStyle.copy(fontFamily = FontFamily.Monospace, letterSpacing = 1.sp) else optionStyle,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
