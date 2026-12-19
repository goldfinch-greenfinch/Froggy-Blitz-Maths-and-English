package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.gamification.ChorusFrogPad
import com.example.domain.gamification.ChorusTapOutcome
import com.example.domain.gamification.CroakChorusEngine
import com.example.domain.gamification.CroakChorusResult
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.FrogGold
import com.example.ui.theme.GentleCoral
import com.example.ui.theme.GentleCoralOnSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class CroakChorusPhase {
    READY,
    WATCHING,
    PLAYER_TURN,
    ROUND_CLEAR,
    FINISHED
}

private val ChorusViolet = Color(0xFF7B4FD6)
private val ChorusVioletSoft = Color(0xFFEDE6FC)
private val ChorusVioletOnSoft = Color(0xFF47218C)

/**
 * Interactive Croak Chorus musical memory mini-game!
 * Four singing pond amphibians light up and croak a melody around a twilight firefly pond;
 * repeat the sequence to clear escalating rounds, earn Stars, and beat your personal high score!
 */
@Composable
fun CroakChorusEncounterOverlay(
    encounter: WorldEncounter.CroakChorus,
    onChorusPadSound: (Int) -> Unit,
    onRoundClearSound: (Int) -> Unit,
    onWrongSound: () -> Unit,
    onFinish: (CroakChorusResult) -> Unit,
    onContinue: () -> Unit
) {
    var phase by remember {
        mutableStateOf(if (encounter.isFinished) CroakChorusPhase.FINISHED else CroakChorusPhase.READY)
    }
    var sequence by remember { mutableStateOf<List<Int>>(emptyList()) }
    var currentInputIndex by remember { mutableIntStateOf(0) }
    var roundsCleared by remember { mutableIntStateOf(encounter.roundsCleared) }
    var liveStars by remember { mutableIntStateOf(encounter.starsEarned) }
    var totalCorrectNotes by remember { mutableIntStateOf(encounter.totalCorrectNotes) }
    var litPadIndex by remember { mutableStateOf<Int?>(null) }
    var wrongPadIndex by remember { mutableStateOf<Int?>(null) }
    var playbackTrigger by remember { mutableIntStateOf(0) }
    var hasReportedFinish by remember { mutableStateOf(encounter.isFinished) }
    val scope = rememberCoroutineScope()

    val ambient = rememberInfiniteTransition(label = "croak_chorus_ambient")
    val fireflyPhase by ambient.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "firefly_glow"
    )

    LaunchedEffect(encounter.isFinished) {
        if (encounter.isFinished) {
            phase = CroakChorusPhase.FINISHED
            hasReportedFinish = true
        }
    }

    // Plays the frog chorus sequence visually & musically whenever entering WATCHING
    LaunchedEffect(phase, playbackTrigger) {
        if (phase != CroakChorusPhase.WATCHING || sequence.isEmpty()) return@LaunchedEffect
        litPadIndex = null
        wrongPadIndex = null
        delay(380L)
        val stepMs = CroakChorusEngine.playbackStepDelayMs(roundsCleared + 1)
        val litMs = (stepMs * 0.65f).toLong().coerceAtLeast(165L)
        val gapMs = (stepMs - litMs).coerceAtLeast(75L)

        for (padIdx in sequence) {
            litPadIndex = padIdx
            onChorusPadSound(padIdx)
            delay(litMs)
            litPadIndex = null
            delay(gapMs)
        }
        currentInputIndex = 0
        phase = CroakChorusPhase.PLAYER_TURN
    }

    val displayStars = if (encounter.isFinished) encounter.starsEarned else liveStars
    val displayRounds = if (encounter.isFinished) encounter.roundsCleared else roundsCleared
    val displayBest = maxOf(encounter.bestScore, displayStars)

    fun handlePadTap(padIndex: Int) {
        if (phase != CroakChorusPhase.PLAYER_TURN) return

        val outcome = CroakChorusEngine.evaluateTap(
            sequence = sequence,
            currentInputIndex = currentInputIndex,
            tappedPadIndex = padIndex,
            roundsClearedSoFar = roundsCleared,
            starsEarnedSoFar = liveStars
        )

        when (outcome) {
            is ChorusTapOutcome.CorrectStep -> {
                onChorusPadSound(padIndex)
                totalCorrectNotes += 1
                currentInputIndex = outcome.nextInputIndex
                scope.launch {
                    litPadIndex = padIndex
                    delay(200L)
                    if (litPadIndex == padIndex) litPadIndex = null
                }
            }
            is ChorusTapOutcome.RoundCleared -> {
                onChorusPadSound(padIndex)
                totalCorrectNotes += 1
                roundsCleared = outcome.roundNumber
                liveStars = outcome.totalStarsSoFar
                phase = CroakChorusPhase.ROUND_CLEAR
                scope.launch {
                    litPadIndex = padIndex
                    delay(220L)
                    litPadIndex = null
                    onRoundClearSound(outcome.roundNumber)
                    delay(760L)
                    sequence = CroakChorusEngine.appendNextStep(sequence)
                    currentInputIndex = 0
                    playbackTrigger += 1
                    phase = CroakChorusPhase.WATCHING
                }
            }
            is ChorusTapOutcome.WrongPad -> {
                onWrongSound()
                wrongPadIndex = padIndex
                phase = CroakChorusPhase.FINISHED
                if (!hasReportedFinish) {
                    hasReportedFinish = true
                    val result = CroakChorusEngine.calculateResult(
                        totalStars = liveStars,
                        roundsCleared = roundsCleared,
                        totalCorrectNotes = totalCorrectNotes
                    )
                    onFinish(result)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF140D2A).copy(alpha = 0.84f))
            .safeDrawingPadding()
            .testTag("croak_chorus_encounter_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(3.dp, ChorusViolet),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ChorusVioletSoft,
                    border = BorderStroke(1.3.dp, ChorusViolet)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = ChorusVioletOnSoft,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.croak_chorus_badge),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = ChorusVioletOnSoft
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.croak_chorus_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Round + Best + Live Stars HUD Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val currentRound = displayRounds + 1
                    val liveTempo = CroakChorusEngine.tempoMultiplierForRound(currentRound)
                    val roundLabel = if (currentRound >= 2 && liveTempo >= 1.1f) {
                        "Round $currentRound • ${String.format(Locale.US, "%.1f", liveTempo)}×"
                    } else {
                        "Round $currentRound"
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ChorusVioletSoft,
                        border = BorderStroke(1.4.dp, ChorusViolet),
                        modifier = Modifier.testTag("croak_chorus_round_chip")
                    ) {
                        Text(
                            text = roundLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = ChorusVioletOnSoft,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    if (displayBest > 0) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF3F0FF),
                            border = BorderStroke(1.2.dp, ChorusViolet.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = ChorusVioletOnSoft,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = stringResource(R.string.mini_game_best_label, "$displayBest ★"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ChorusVioletOnSoft
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFF5D6),
                        border = BorderStroke(1.4.dp, FrogGold),
                        modifier = Modifier.testTag("croak_chorus_score_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = SunnyAmberOnSoft,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "+$displayStars ★",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = SunnyAmberOnSoft
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Twilight Firefly Pond Stage with 2×2 Singing Amphibian Lily Pads
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF152546),
                    border = BorderStroke(2.5.dp, Color(0xFF9E7BFF).copy(alpha = 0.72f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("croak_chorus_stage")
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Animated twilight pond + fireflies canvas backdrop
                        Canvas(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(24.dp))
                        ) {
                            drawTwilightChorusBackdrop(fireflyPhase = fireflyPhase)
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Live Turn / Sequence Status Pill
                            val statusText = when (phase) {
                                CroakChorusPhase.READY -> stringResource(R.string.croak_chorus_intro_hint)
                                CroakChorusPhase.WATCHING -> stringResource(R.string.croak_chorus_watch_listen)
                                CroakChorusPhase.PLAYER_TURN ->
                                    "${stringResource(R.string.croak_chorus_your_turn)} ($currentInputIndex/${sequence.size})"
                                CroakChorusPhase.ROUND_CLEAR -> stringResource(R.string.croak_chorus_round_clear)
                                CroakChorusPhase.FINISHED -> if (displayRounds > 0) {
                                    "Cleared $displayRounds ${if (displayRounds == 1) "melody" else "melodies"}!"
                                } else {
                                    "Chorus complete!"
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF0B142C).copy(alpha = 0.80f),
                                border = BorderStroke(
                                    1.3.dp,
                                    when (phase) {
                                        CroakChorusPhase.PLAYER_TURN -> FrogGold
                                        CroakChorusPhase.ROUND_CLEAR -> Color(0xFF7CF7B5)
                                        else -> Color(0xFFB39DFF)
                                    }
                                )
                            ) {
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }

                            // Glowing melody progress beads during WATCHING / PLAYER_TURN / ROUND_CLEAR
                            if (sequence.isNotEmpty() && phase != CroakChorusPhase.READY && phase != CroakChorusPhase.FINISHED) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    sequence.forEachIndexed { idx, _ ->
                                        val done = phase == CroakChorusPhase.ROUND_CLEAR ||
                                            (phase == CroakChorusPhase.PLAYER_TURN && idx < currentInputIndex)
                                        val isCurrent = phase == CroakChorusPhase.PLAYER_TURN && idx == currentInputIndex
                                        Box(
                                            modifier = Modifier
                                                .size(if (isCurrent) 10.dp else 8.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        done -> FrogGold
                                                        isCurrent -> Color(0xFFA7F3D0)
                                                        else -> Color.White.copy(alpha = 0.28f)
                                                    }
                                                )
                                        )
                                    }
                                }
                            }

                            // 2×2 Amphibian Chorus Pad Grid
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ChorusFrogPadTile(
                                    pad = ChorusFrogPad.EMERALD_TREE,
                                    isLit = litPadIndex == 0,
                                    isWrong = wrongPadIndex == 0,
                                    enabled = phase == CroakChorusPhase.PLAYER_TURN,
                                    onTap = { handlePadTap(0) },
                                    modifier = Modifier.weight(1f)
                                )
                                ChorusFrogPadTile(
                                    pad = ChorusFrogPad.SUNNY_TOAD,
                                    isLit = litPadIndex == 1,
                                    isWrong = wrongPadIndex == 1,
                                    enabled = phase == CroakChorusPhase.PLAYER_TURN,
                                    onTap = { handlePadTap(1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ChorusFrogPadTile(
                                    pad = ChorusFrogPad.SKY_GLASS,
                                    isLit = litPadIndex == 2,
                                    isWrong = wrongPadIndex == 2,
                                    enabled = phase == CroakChorusPhase.PLAYER_TURN,
                                    onTap = { handlePadTap(2) },
                                    modifier = Modifier.weight(1f)
                                )
                                ChorusFrogPadTile(
                                    pad = ChorusFrogPad.BERRY_DART,
                                    isLit = litPadIndex == 3,
                                    isWrong = wrongPadIndex == 3,
                                    enabled = phase == CroakChorusPhase.PLAYER_TURN,
                                    onTap = { handlePadTap(3) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Finish summary banner
                AnimatedVisibility(
                    visible = phase == CroakChorusPhase.FINISHED,
                    enter = fadeIn(tween(240)) + scaleIn(spring(dampingRatio = 0.72f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (displayStars > 0) Color(0xFFFFF5D6) else Color(0xFFFFECE9),
                            border = BorderStroke(2.dp, if (displayStars > 0) FrogGold else GentleCoral),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("croak_chorus_result_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (encounter.isNewHighScore) {
                                    NewHighScoreBadge(modifier = Modifier.testTag("croak_chorus_new_high_badge"))
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                                Text(
                                    text = if (displayStars > 0) {
                                        stringResource(R.string.croak_chorus_finished_great)
                                    } else {
                                        stringResource(R.string.croak_chorus_finished_try)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (displayStars > 0) SunnyAmberOnSoft else GentleCoralOnSoft,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$displayRounds ${if (displayRounds == 1) "round" else "rounds"} cleared  •  +$displayStars Gold Stars!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkCharcoal,
                                    textAlign = TextAlign.Center
                                )
                                if (displayBest > 0) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = stringResource(R.string.mini_game_best_label, "$displayBest ★"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ChorusVioletOnSoft
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (phase) {
                    CroakChorusPhase.READY -> {
                        Button(
                            onClick = {
                                sequence = CroakChorusEngine.createInitialSequence()
                                currentInputIndex = 0
                                roundsCleared = 0
                                liveStars = 0
                                totalCorrectNotes = 0
                                wrongPadIndex = null
                                playbackTrigger += 1
                                phase = CroakChorusPhase.WATCHING
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ChorusViolet),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("croak_chorus_start_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.croak_chorus_start_cta),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                    CroakChorusPhase.WATCHING,
                    CroakChorusPhase.PLAYER_TURN,
                    CroakChorusPhase.ROUND_CLEAR -> {
                        Text(
                            text = if (phase == CroakChorusPhase.PLAYER_TURN) {
                                "Tap the frogs in order! Next bonus: +${CroakChorusEngine.starsForRoundCleared(roundsCleared + 1)} ★"
                            } else {
                                "Watch the glowing lily pads closely…"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ChorusViolet,
                            textAlign = TextAlign.Center
                        )
                    }
                    CroakChorusPhase.FINISHED -> {
                        Button(
                            onClick = onContinue,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("croak_chorus_continue_button")
                        ) {
                            Text(
                                text = stringResource(R.string.croak_chorus_continue),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChorusFrogPadTile(
    pad: ChorusFrogPad,
    isLit: Boolean,
    isWrong: Boolean,
    enabled: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isLit) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.55f),
        label = "chorus_pad_scale_${pad.padIndex}"
    )
    val baseColor = Color(pad.baseColorHex)
    val glowColor = Color(pad.glowColorHex)
    val bellyColor = Color(pad.bellyColorHex)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = when {
            isWrong -> GentleCoral
            isLit -> glowColor
            else -> baseColor.copy(alpha = 0.36f)
        },
        border = BorderStroke(
            width = if (isLit || isWrong) 3.dp else 1.8.dp,
            color = when {
                isWrong -> Color.White
                isLit -> Color.White
                else -> glowColor.copy(alpha = 0.72f)
            }
        ),
        modifier = modifier
            .scale(scale)
            .heightIn(min = 104.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = "${pad.frogName} frog (${pad.noteLabel})",
                onClick = onTap
            )
            .testTag("croak_chorus_pad_${pad.padIndex}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(62.dp)) {
                drawSingingChorusFrog(
                    baseColor = baseColor,
                    glowColor = glowColor,
                    bellyColor = bellyColor,
                    isSinging = isLit,
                    isWrong = isWrong
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = pad.frogName,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isLit) InkCharcoal else Color.White
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isLit) InkCharcoal.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = pad.noteLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isLit) InkCharcoal else Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawTwilightChorusBackdrop(fireflyPhase: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF17184A),
                Color(0xFF132A54),
                Color(0xFF093A4A)
            )
        )
    )

    // Glowing crescent moon in top-right twilight sky
    val moonC = Offset(size.width * 0.88f, size.height * 0.11f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF5B8).copy(alpha = 0.30f), Color.Transparent),
            center = moonC,
            radius = 28.dp.toPx()
        ),
        radius = 28.dp.toPx(),
        center = moonC
    )
    drawCircle(Color(0xFFFFF6C7), 10.dp.toPx(), moonC)
    drawCircle(Color(0xFF17184A), 8.5.dp.toPx(), Offset(moonC.x + 4.dp.toPx(), moonC.y - 2.dp.toPx()))

    // Twinkling twilight stars
    listOf(
        Offset(0.10f, 0.10f),
        Offset(0.24f, 0.06f),
        Offset(0.72f, 0.08f),
        Offset(0.45f, 0.06f)
    ).forEachIndexed { idx, frac ->
        val tw = 0.45f + 0.55f * ((sin(fireflyPhase * 1.6f + idx * 1.4f) + 1f) * 0.5f)
        drawFourPointSparkle(
            center = Offset(frac.x * size.width, frac.y * size.height),
            r = 4.dp.toPx() * tw,
            color = Color(0xFFE0E7FF).copy(alpha = 0.72f * tw)
        )
    }

    // Subtle shimmering moonlight water pool reflection
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFB8A6FF).copy(alpha = 0.18f), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.52f),
            radius = size.minDimension * 0.46f
        ),
        radius = size.minDimension * 0.46f,
        center = Offset(size.width * 0.5f, size.height * 0.52f)
    )

    // Silhouetted twilight pond reeds framing left and right edges
    val reedCol = Color(0xFF071B2A).copy(alpha = 0.55f)
    val sway = sin(fireflyPhase * 0.7f) * 3.dp.toPx()
    listOf(0.03f, 0.06f, 0.94f, 0.97f).forEachIndexed { i, xFrac ->
        val bx = size.width * xFrac
        val topY = size.height * (0.28f + (i % 2) * 0.16f)
        val path = Path().apply {
            moveTo(bx, size.height)
            quadraticTo(bx + sway * 0.4f, (size.height + topY) * 0.5f, bx + sway, topY)
        }
        drawPath(path, reedCol, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
    }

    // Floating golden fireflies with soft luminous trails
    val anchors = listOf(
        Offset(0.12f, 0.22f),
        Offset(0.88f, 0.20f),
        Offset(0.20f, 0.80f),
        Offset(0.84f, 0.78f),
        Offset(0.50f, 0.52f),
        Offset(0.08f, 0.54f)
    )
    anchors.forEachIndexed { i, frac ->
        val driftX = cos(fireflyPhase + i * 1.3f) * 8.dp.toPx()
        val driftY = sin(fireflyPhase * 1.2f + i * 0.9f) * 6.dp.toPx()
        val pulse = 0.45f + 0.55f * ((sin(fireflyPhase * 2f + i * 1.7f) + 1f) * 0.5f)
        val pos = Offset(frac.x * size.width + driftX, frac.y * size.height + driftY)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(FrogGold.copy(alpha = 0.42f * pulse), Color.Transparent),
                center = pos,
                radius = 10.dp.toPx()
            ),
            radius = 10.dp.toPx(),
            center = pos
        )
        drawCircle(color = Color(0xFFFFF8C4).copy(alpha = 0.95f * pulse), radius = 2.6.dp.toPx(), center = pos)
    }
}

private fun DrawScope.drawSingingChorusFrog(
    baseColor: Color,
    glowColor: Color,
    bellyColor: Color,
    isSinging: Boolean,
    isWrong: Boolean = false
) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.32f

    // Sonic soundwave rings radiating out while singing!
    if (isSinging) {
        drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = r * 1.54f,
            center = Offset(cx, cy - r * 0.05f),
            style = Stroke(width = 2.2.dp.toPx())
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.30f),
            radius = r * 1.82f,
            center = Offset(cx, cy - r * 0.05f),
            style = Stroke(width = 1.4.dp.toPx())
        )
    }

    // Glowing notched lily pad stage base
    drawOval(
        color = Color(0xFF06291D).copy(alpha = 0.35f),
        topLeft = Offset(cx - r * 1.40f, cy + r * 0.36f),
        size = Size(r * 2.80f, r * 0.94f)
    )
    drawOval(
        brush = Brush.horizontalGradient(
            colors = if (isSinging) listOf(Color(0xFF39D98A), Color(0xFF7CF7B5), Color(0xFF39D98A))
            else listOf(Color(0xFF176B45), Color(0xFF289662), Color(0xFF176B45)),
            startX = cx - r * 1.38f,
            endX = cx + r * 1.38f
        ),
        topLeft = Offset(cx - r * 1.38f, cy + r * 0.28f),
        size = Size(r * 2.76f, r * 0.92f)
    )

    // Plump 3D-shaded amphibian body
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(glowColor, baseColor),
            center = Offset(cx - r * 0.22f, cy - r * 0.30f),
            radius = r * 1.35f
        ),
        topLeft = Offset(cx - r * 0.95f, cy - r * 0.65f),
        size = Size(r * 1.90f, r * 1.48f)
    )
    drawOval(
        color = InkCharcoal.copy(alpha = 0.35f),
        topLeft = Offset(cx - r * 0.95f, cy - r * 0.65f),
        size = Size(r * 1.90f, r * 1.48f),
        style = Stroke(1.3.dp.toPx())
    )

    // Puffed glowing vocal sac when singing!
    val sacRadius = if (isSinging) r * 0.60f else r * 0.38f
    drawCircle(
        brush = Brush.radialGradient(
            colors = if (isSinging) listOf(Color.White, glowColor, bellyColor) else listOf(Color.White.copy(alpha = 0.7f), bellyColor),
            center = Offset(cx - sacRadius * 0.25f, cy + r * 0.20f),
            radius = sacRadius * 1.25f
        ),
        radius = sacRadius,
        center = Offset(cx, cy + r * 0.26f)
    )
    if (isSinging) {
        drawCircle(
            color = Color.White.copy(alpha = 0.75f),
            radius = sacRadius * 0.24f,
            center = Offset(cx - sacRadius * 0.32f, cy + r * 0.14f)
        )
    }

    // Rosy cheeks
    drawCircle(Color(0xFFFF85A2).copy(alpha = 0.55f), r * 0.16f, Offset(cx - r * 0.58f, cy - r * 0.04f))
    drawCircle(Color(0xFFFF85A2).copy(alpha = 0.55f), r * 0.16f, Offset(cx + r * 0.58f, cy - r * 0.04f))

    // Cute bulbous frog eyes
    val eyeY = cy - r * 0.58f
    val eyeDx = r * 0.46f
    drawCircle(baseColor, r * 0.35f, Offset(cx - eyeDx, eyeY))
    drawCircle(baseColor, r * 0.35f, Offset(cx + eyeDx, eyeY))
    drawCircle(Color.White, r * 0.25f, Offset(cx - eyeDx, eyeY))
    drawCircle(Color.White, r * 0.25f, Offset(cx + eyeDx, eyeY))
    if (isWrong) {
        // Cute "> <" oops eyes!
        listOf(-1f, 1f).forEach { dir ->
            val ex = cx + dir * eyeDx
            drawLine(InkCharcoal, Offset(ex - r * 0.11f, eyeY - r * 0.10f), Offset(ex + r * 0.11f, eyeY + r * 0.10f), 1.8.dp.toPx(), StrokeCap.Round)
            drawLine(InkCharcoal, Offset(ex + r * 0.11f, eyeY - r * 0.10f), Offset(ex - r * 0.11f, eyeY + r * 0.10f), 1.8.dp.toPx(), StrokeCap.Round)
        }
    } else {
        drawCircle(InkCharcoal, r * 0.13f, Offset(cx - eyeDx, eyeY))
        drawCircle(InkCharcoal, r * 0.13f, Offset(cx + eyeDx, eyeY))
        drawCircle(Color.White, r * 0.055f, Offset(cx - eyeDx - r * 0.05f, eyeY - r * 0.05f))
        drawCircle(Color.White, r * 0.055f, Offset(cx + eyeDx - r * 0.05f, eyeY - r * 0.05f))
    }

    // Open singing mouth ("O"), oops wiggle, or happy smile
    if (isSinging) {
        drawCircle(
            color = Color(0xFF5A1A2E),
            radius = r * 0.21f,
            center = Offset(cx, cy - r * 0.08f)
        )
        drawCircle(
            color = Color(0xFFFF7A9B),
            radius = r * 0.10f,
            center = Offset(cx, cy - r * 0.01f)
        )
        // Little floating musical eighth note (♪) rising from the frog!
        val noteBase = Offset(cx + r * 1.12f, cy - r * 0.85f)
        drawCircle(Color.White, r * 0.14f, noteBase)
        drawLine(Color.White, Offset(noteBase.x + r * 0.11f, noteBase.y), Offset(noteBase.x + r * 0.11f, noteBase.y - r * 0.56f), 2.dp.toPx(), StrokeCap.Round)
        drawLine(Color.White, Offset(noteBase.x + r * 0.11f, noteBase.y - r * 0.56f), Offset(noteBase.x + r * 0.36f, noteBase.y - r * 0.42f), 2.dp.toPx(), StrokeCap.Round)
    } else if (isWrong) {
        drawArc(
            color = InkCharcoal,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.32f, cy - r * 0.12f),
            size = Size(r * 0.64f, r * 0.28f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    } else {
        drawArc(
            color = InkCharcoal,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.38f, cy - r * 0.28f),
            size = Size(r * 0.76f, r * 0.36f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
