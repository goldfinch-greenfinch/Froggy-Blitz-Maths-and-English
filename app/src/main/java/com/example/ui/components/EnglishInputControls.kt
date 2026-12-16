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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    modifier: Modifier = Modifier
) {
    val slotCount = targetSlotCount.coerceAtLeast(1)
    val selectedSet = selectedIndices.toSet()
    val isInteractive = feedback is AnswerFeedback.Idle

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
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

                Surface(
                    onClick = { if (isInteractive && letter != null) onRemoveSlotAt(slotPos) },
                    enabled = isInteractive && letter != null,
                    shape = RoundedCornerShape(14.dp),
                    color = bgColor,
                    border = BorderStroke(2.dp, borderColor),
                    modifier = Modifier
                        .size(width = if (slotCount >= 9) 38.dp else 46.dp, height = 50.dp)
                        .testTag("letter_slot_$slotPos")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = letter ?: "",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = if (slotCount >= 9) 22.sp else 26.sp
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
                Surface(
                    onClick = { if (isInteractive && !isUsed) onTapBankTile(idx) },
                    enabled = isInteractive && !isUsed,
                    shape = RoundedCornerShape(16.dp),
                    color = if (isUsed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        2.dp,
                        if (isUsed) MaterialTheme.colorScheme.outline.copy(alpha = 0.35f) else BerryPlum.copy(alpha = 0.55f)
                    ),
                    shadowElevation = if (isUsed) 0.dp else 2.dp,
                    modifier = Modifier
                        .size(width = 48.dp, height = 52.dp)
                        .alpha(if (isUsed) 0.3f else 1f)
                        .testTag("letter_tile_$idx")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 25.sp),
                            fontWeight = FontWeight.Bold,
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
                    .weight(0.75f)
                    .height(50.dp)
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
                    .height(50.dp)
                    .testTag("english_check_tiles")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Check",
                    style = MaterialTheme.typography.titleMedium,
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
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedSet = selectedIndices.toSet()
    val isInteractive = feedback is AnswerFeedback.Idle
    val isLongChips = tilePool.any { it.length > 22 }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                if (selectedIndices.isEmpty()) {
                    Text(
                        text = "Tap the tiles below in the right order...",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp),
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
                                onClick = { if (isInteractive) onRemoveSlotAt(slotPos) },
                                enabled = isInteractive,
                                shape = RoundedCornerShape(14.dp),
                                color = BerryPlum,
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .testTag("sentence_slot_$slotPos")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isLongChips) {
                                        Text(
                                            text = "${slotPos + 1}.",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                    Text(
                                        text = chipText,
                                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, lineHeight = 25.sp),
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
                        onClick = { if (isInteractive && !isUsed) onTapBankTile(idx) },
                        enabled = isInteractive && !isUsed,
                        shape = RoundedCornerShape(16.dp),
                        color = if (isUsed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.8.dp,
                            if (isUsed) MaterialTheme.colorScheme.outline.copy(alpha = 0.3f) else SkyCerulean.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .alpha(if (isUsed) 0.35f else 1f)
                            .testTag("sentence_tile_$idx")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = stepText,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 19.sp, lineHeight = 25.sp),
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
                    Surface(
                        onClick = { if (isInteractive && !isUsed) onTapBankTile(idx) },
                        enabled = isInteractive && !isUsed,
                        shape = RoundedCornerShape(16.dp),
                        color = if (isUsed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            2.dp,
                            if (isUsed) MaterialTheme.colorScheme.outline.copy(alpha = 0.3f) else SkyCerulean.copy(alpha = 0.6f)
                        ),
                        shadowElevation = if (isUsed) 0.dp else 2.dp,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .alpha(if (isUsed) 0.3f else 1f)
                            .testTag("sentence_tile_$idx")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = word,
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Clear + Check row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onClear,
                enabled = isInteractive && selectedIndices.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(0.9f)
                    .height(50.dp)
                    .testTag("sentence_clear_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear sentence",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onSubmit,
                enabled = isInteractive && selectedIndices.size == tilePool.size && tilePool.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BerryPlum),
                modifier = Modifier
                    .weight(1.3f)
                    .height(50.dp)
                    .testTag("sentence_check_button")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Check Order",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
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
    modifier: Modifier = Modifier
) {
    val isInteractive = feedback is AnswerFeedback.Idle
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = BerryPlumSoft,
            border = BorderStroke(1.5.dp, BerryPlum.copy(alpha = 0.55f))
        ) {
            Text(
                text = "Tap the matching word:",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                fontWeight = FontWeight.Bold,
                color = BerryPlumOnSoft,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tap_word_sentence_pad")
        ) {
            sentenceTokens.forEachIndexed { idx, rawToken ->
                val cleaned = rawToken.trim().trimEnd('.', ',', '?', '!', ';', ':', '"', '\'', '’')
                    .trimStart('"', '\'', '‘')
                val isSelected = selectedWord.isNotBlank() && cleaned.equals(selectedWord, ignoreCase = true)
                val bg = when {
                    isSelected && feedback is AnswerFeedback.Correct -> SproutEmeraldSoft
                    isSelected -> BerryPlumSoft
                    else -> MaterialTheme.colorScheme.surface
                }
                val border = when {
                    isSelected && feedback is AnswerFeedback.Correct -> SproutEmerald
                    isSelected -> BerryPlum
                    else -> BerryPlum.copy(alpha = 0.45f)
                }

                Surface(
                    onClick = { if (isInteractive) onTapWord(rawToken) },
                    enabled = isInteractive,
                    shape = RoundedCornerShape(16.dp),
                    color = bg,
                    border = BorderStroke(2.dp, border),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tap_word_$idx")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = rawToken,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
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
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = BerryPlumSoft,
            border = BorderStroke(1.5.dp, BerryPlum.copy(alpha = 0.55f))
        ) {
            Text(
                text = "Tap the gap where  $markToPlace  belongs",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                fontWeight = FontWeight.Bold,
                color = BerryPlumOnSoft,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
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
                    modifier = Modifier.heightIn(min = 46.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = token,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Glowing clickable insertion gap between tokens
                if (idx < sentenceTokens.lastIndex) {
                    Surface(
                        onClick = { if (isInteractive) onTapGapAfterToken(idx) },
                        enabled = isInteractive,
                        shape = RoundedCornerShape(14.dp),
                        color = BerryPlumSoft,
                        border = BorderStroke(2.dp, BerryPlum),
                        shadowElevation = 2.dp,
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
                                text = markToPlace,
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = BerryPlumOnSoft
                            )
                        }
                    }
                }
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
    modifier: Modifier = Modifier
) {
    val useSingleRow = choices.size <= 4 && choices.all { it.length <= 3 }
    if (useSingleRow) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            choices.forEach { chunk ->
                Surface(
                    onClick = { onSelect(chunk) },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, BerryPlum.copy(alpha = 0.6f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(62.dp)
                        .testTag("missing_letter_choice_$chunk")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = chunk,
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 25.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = BerryPlum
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
            modifier = modifier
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
    modifier: Modifier = Modifier
) {
    val maxLen = choices.maxOfOrNull { it.length } ?: 0
    val useStackedLayout = maxLen > 16

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        if (useStackedLayout) {
            choices.forEachIndexed { idx, option ->
                Surface(
                    onClick = { onSelect(option) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, accentColor.copy(alpha = 0.5f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("choice_$option")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SkyCeruleanSoft.copy(alpha = 0.8f),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = ('A' + idx).toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SkyCeruleanOnSoft
                                )
                            }
                        }
                        Text(
                            text = option,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 20.sp,
                                lineHeight = 26.sp,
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
            choices.chunked(chunkSize).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { option ->
                        Surface(
                            onClick = { onSelect(option) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(2.dp, accentColor.copy(alpha = 0.5f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 64.dp)
                                .testTag("choice_$option")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = option,
                                    style = if (option.length > 10) {
                                        MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold)
                                    },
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
